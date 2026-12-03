package com.example.ui.viewmodel

import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerChildBanner
import com.example.bluetooth.BuzzerCommandRequest
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerDispatchResult
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.BuzzerQuietHoursHelper
import com.example.bluetooth.Esp32CommandPayload
import com.example.bluetooth.Esp32CommandType
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.BuzzerAlertLogEntity
import com.example.data.local.CategoryBuzzerRuleEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.SavedExternalDeviceEntity
import com.example.data.local.SymbolBuzzerRuleEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.data.repository.TalkMateRepository
import com.example.data.repository.clearBuzzerAlertHistory
import com.example.data.repository.getSymbolBuzzerRuleOnce
import com.example.data.repository.recordBuzzerAlertLog
import com.example.data.repository.saveCategoryBuzzerRule
import com.example.data.repository.saveExternalDevice
import com.example.data.repository.saveSymbolBuzzerRule
import com.example.devices.ExternalDeviceCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates external BLE buzzer & ESP32 4-LED hardware alerts, rules, quiet mode/hours,
 * SOS priority alerts, connection persistence, and parent hardware diagnostics.
 */
class TalkMateBuzzerCoordinator(
    private val repository: TalkMateRepository,
    private val controller: BuzzerBleController?,
    private val scope: CoroutineScope,
    private val uiStateProvider: () -> TalkMateUiState,
    private val sessionState: MutableStateFlow<ChildSessionState>,
    private val showFeedback: (String) -> Unit,
    private val clockMs: () -> Long,
    private val minuteOfDayProvider: () -> Int
) {
    private val ruleMutationMutex = Mutex()
    private var lastPersistedConnectedAddress: String = ""
    private var lastPersistedConnectedAt: Long = 0L

    fun startObservingConnection() {
        val ble = controller ?: return
        scope.launch {
            ble.state.collect { bleState ->
                val normalizedAddr = bleState.deviceAddress.trim().uppercase()
                if (bleState.status == BuzzerConnectionStatus.CONNECTED &&
                    normalizedAddr.isNotBlank() &&
                    (normalizedAddr != lastPersistedConnectedAddress ||
                        bleState.lastConnectedAtMs > lastPersistedConnectedAt)
                ) {
                    lastPersistedConnectedAddress = normalizedAddr
                    lastPersistedConnectedAt = bleState.lastConnectedAtMs
                    val current = uiStateProvider().settings
                    val connectedTime = bleState.lastConnectedAtMs.takeIf { it > 0L } ?: clockMs()
                    val deviceName = bleState.deviceName.ifBlank { current.buzzerDeviceName.ifBlank { "TalkMate Hardware" } }
                    repository.saveParentSettings(
                        current.copy(
                            buzzerDeviceName = deviceName,
                            buzzerDeviceAddress = normalizedAddr,
                            buzzerLastConnectedAt = connectedTime
                        )
                    )
                    val isEsp = bleState.protocolType == BuzzerProtocolType.TALKMATE_ESP32 ||
                        bleState.protocolType == BuzzerProtocolType.CLASSIC_SPP ||
                        deviceName.contains("esp", ignoreCase = true) ||
                        deviceName.contains("talkmate", ignoreCase = true)
                    repository.saveExternalDevice(
                        SavedExternalDeviceEntity(
                            address = normalizedAddr,
                            name = deviceName,
                            categoryKey = if (isEsp) ExternalDeviceCategory.ESP32_IOT.key else ExternalDeviceCategory.COMMUNICATION.key,
                            protocolHint = bleState.protocolType.label,
                            lastConnectedAt = connectedTime,
                            batteryPercent = bleState.batteryPercent ?: bleState.hardwareStatus?.batteryPercent,
                            rssiDbm = bleState.rssiDbm,
                            isPreferredTarget = current.preferredTargetDeviceAddress.trim().equals(normalizedAddr, ignoreCase = true)
                        )
                    )
                    if (bleState.protocolType == BuzzerProtocolType.TALKMATE_ESP32) {
                        syncConfigToConnectedEsp32(current)
                    }
                }
            }
        }
    }

    fun triggerForSymbol(
        symbolId: String,
        symbolLabel: String,
        categoryKey: String
    ) {
        val state = uiStateProvider()
        val settings = state.settings
        if (!state.isSymbolHardwareTriggerActive(symbolId, categoryKey)) return

        val pattern = state.resolvedSymbolBuzzerPattern(symbolId)
        val ledColor = state.resolvedSymbolLedColor(symbolId, categoryKey)
        val quietHoursActive = BuzzerQuietHoursHelper.isWithinQuietHours(
            currentMinuteOfDay = minuteOfDayProvider(),
            enabled = settings.buzzerQuietHoursEnabled,
            startMinutes = settings.buzzerQuietStartMinutes,
            endMinutes = settings.buzzerQuietEndMinutes
        )
        val buzzerMode = state.resolvedSymbolBuzzerMode(symbolId)
        val isEsp32Connected = state.buzzerConnectionState.protocolType == BuzzerProtocolType.TALKMATE_ESP32

        val shouldSoundBuzzer = settings.buzzerEnabled &&
            !settings.hardwareQuietModeEnabled &&
            !quietHoursActive &&
            buzzerMode != "OFF"

        if (!shouldSoundBuzzer && (!isEsp32Connected || ledColor == HardwareLedColor.NONE)) {
            val status = if (quietHoursActive) "QUIET_HOURS" else "SILENCED"
            val reason = when {
                quietHoursActive -> "Suppressed during configured Quiet Hours."
                settings.hardwareQuietModeEnabled -> "Buzzer silenced by Quiet Mode."
                buzzerMode == "OFF" -> "Buzzer disabled for this symbol."
                else -> "External buzzer disabled."
            }
            recordLogAsync(symbolId, symbolLabel, categoryKey, state.buzzerConnectionState.deviceName.ifBlank { settings.buzzerDeviceName }, pattern.key, status, reason)
            return
        }

        val ble = controller
        val bleState = ble?.state?.value
        if (ble == null || bleState == null || bleState.status != BuzzerConnectionStatus.CONNECTED) {
            recordLogAsync(
                symbolId = symbolId,
                symbolLabel = symbolLabel,
                categoryKey = categoryKey,
                deviceName = settings.buzzerDeviceName,
                pattern = pattern.key,
                status = "SKIPPED_DISCONNECTED",
                detail = "ESP32 / Bluetooth hardware not connected."
            )
            return
        }

        val effectiveTarget = state.resolvedSymbolTargetAddress(symbolId)
        if (effectiveTarget.isNotBlank() && !effectiveTarget.equals(bleState.deviceAddress, ignoreCase = true)) {
            recordLogAsync(
                symbolId = symbolId,
                symbolLabel = symbolLabel,
                categoryKey = categoryKey,
                deviceName = bleState.deviceName,
                pattern = pattern.key,
                status = "SKIPPED_OTHER_TARGET",
                detail = "Symbol routed to $effectiveTarget; active device is ${bleState.deviceAddress}."
            )
            return
        }

        scope.launch {
            try {
                val result = ble.sendBuzzerAlert(
                    BuzzerCommandRequest(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        pattern = pattern,
                        volumePercent = settings.buzzerVolume,
                        durationMs = settings.buzzerDurationMs,
                        isTest = false,
                        commandType = Esp32CommandType.ALERT,
                        ledColor = ledColor,
                        buzzerActive = shouldSoundBuzzer,
                        sosPriority = false
                    )
                )
                repository.recordBuzzerAlertLog(
                    BuzzerAlertLogEntity(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        categoryKey = categoryKey,
                        deviceName = bleState.deviceName,
                        pattern = if (ledColor != HardwareLedColor.NONE) "${pattern.key}/${ledColor.key}" else pattern.key,
                        status = if (result.success) "TRIGGERED" else "FAILED",
                        detail = result.detail,
                        createdAt = clockMs()
                    )
                )
                if (result.success) {
                    val isClassicSpp = result.protocolUsed == BuzzerProtocolType.CLASSIC_SPP ||
                        bleState.protocolType == BuzzerProtocolType.CLASSIC_SPP
                    val bannerMsg = when {
                        isClassicSpp -> "ESP32 Buzzer alerted"
                        ledColor != HardwareLedColor.NONE && shouldSoundBuzzer ->
                            "${ledColor.label} + Buzzer alerted"
                        ledColor != HardwareLedColor.NONE ->
                            "${ledColor.label} lit (Quiet)"
                        else -> "Buzzer alerted"
                    }
                    sessionState.update {
                        it.copy(
                            autoBuzzerBanner = BuzzerChildBanner(
                                symbolId = symbolId,
                                symbolLabel = symbolLabel,
                                messageText = bannerMsg,
                                ledColor = ledColor,
                                timestampMs = clockMs()
                            )
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                recordLogAsync(
                    symbolId, symbolLabel, categoryKey, bleState.deviceName,
                    pattern.key, "FAILED", e.message ?: "Unexpected hardware transmission error."
                )
            }
        }
    }

    fun triggerSosHardwareAlert() {
        val state = uiStateProvider()
        val settings = state.settings
        val ble = controller
        val bleState = ble?.state?.value
        val sosPriority = settings.sosPriorityModeEnabled
        val quietHours = BuzzerQuietHoursHelper.isWithinQuietHours(
            currentMinuteOfDay = minuteOfDayProvider(),
            enabled = settings.buzzerQuietHoursEnabled,
            startMinutes = settings.buzzerQuietStartMinutes,
            endMinutes = settings.buzzerQuietEndMinutes
        )
        val shouldBuzz = sosPriority || (settings.buzzerEnabled && !settings.hardwareQuietModeEnabled && !quietHours)
        val redEnabled = sosPriority || settings.ledRedEnabled
        val led = if (redEnabled) HardwareLedColor.RED else HardwareLedColor.NONE

        if (ble == null || bleState == null || bleState.status != BuzzerConnectionStatus.CONNECTED) {
            recordLogAsync(
                symbolId = "sos",
                symbolLabel = "SOS Emergency",
                categoryKey = "HELP",
                deviceName = settings.buzzerDeviceName,
                pattern = "URGENT_BEACON/RED",
                status = "SKIPPED_DISCONNECTED",
                detail = "SOS sent cleanly; ESP32 hardware offline."
            )
            return
        }

        scope.launch {
            try {
                val result = ble.sendBuzzerAlert(
                    BuzzerCommandRequest(
                        symbolId = "sos",
                        symbolLabel = "SOS Emergency",
                        pattern = BuzzerAlertPattern.URGENT_BEACON,
                        volumePercent = 100,
                        durationMs = maxOf(settings.buzzerDurationMs, 2400),
                        isTest = false,
                        commandType = Esp32CommandType.ALERT,
                        ledColor = led,
                        buzzerActive = shouldBuzz,
                        sosPriority = sosPriority
                    )
                )
                repository.recordBuzzerAlertLog(
                    BuzzerAlertLogEntity(
                        symbolId = "sos",
                        symbolLabel = "SOS Emergency",
                        categoryKey = "HELP",
                        deviceName = bleState.deviceName,
                        pattern = "URGENT_BEACON/RED",
                        status = if (result.success) "SOS_TRIGGERED" else "FAILED",
                        detail = result.detail,
                        createdAt = clockMs()
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                recordLogAsync(
                    "sos", "SOS Emergency", "HELP", bleState.deviceName,
                    "URGENT_BEACON/RED", "FAILED", e.message ?: "SOS hardware transmission failed."
                )
            }
        }
    }

    fun testBuzzerAlert() {
        val state = uiStateProvider()
        val settings = state.settings
        val pattern = BuzzerAlertPattern.fromKey(settings.buzzerDefaultPattern)
        runConnectedAction("parent_test", "Test Buzzer", "SYSTEM", "${pattern.key}/BUZZER") { ble ->
            ble.sendBuzzerAlert(
                BuzzerCommandRequest(
                    symbolId = "parent_test",
                    symbolLabel = "Parent Test Buzzer",
                    pattern = pattern,
                    volumePercent = settings.buzzerVolume,
                    durationMs = settings.buzzerDurationMs,
                    isTest = true,
                    commandType = Esp32CommandType.TEST_BUZZER,
                    ledColor = HardwareLedColor.NONE,
                    buzzerActive = true,
                    sosPriority = false
                )
            )
        }
    }

    fun testLed(color: HardwareLedColor) {
        val dur = uiStateProvider().settings.buzzerDurationMs.coerceIn(600, 3000)
        runConnectedAction("test_led_${color.key.lowercase()}", "Test ${color.label}", "SYSTEM", "TEST_LED/${color.key}") { ble ->
            ble.testLed(color = color, durationMs = dur)
        }
    }

    fun testAllHardware() {
        val s = uiStateProvider().settings
        val pattern = BuzzerAlertPattern.fromKey(s.buzzerDefaultPattern)
        runConnectedAction("test_all", "Test All Hardware", "SYSTEM", "TEST_ALL") { ble ->
            ble.testAllHardware(pattern = pattern, volumePercent = s.buzzerVolume, durationMs = s.buzzerDurationMs)
        }
    }

    fun stopHardwareBuzzer() {
        runConnectedAction("stop_buzzer", "Stop Buzzer", "SYSTEM", "STOP_BUZZER") { ble ->
            ble.stopHardwareBuzzer()
        }
    }

    fun allHardwareOff() {
        runConnectedAction("all_off", "All Hardware Off", "SYSTEM", "ALL_OFF") { ble ->
            ble.allHardwareOff()
        }
    }

    fun sendCustomTestAlert(symbolLabel: String, ledColor: HardwareLedColor, includeBuzzer: Boolean) {
        val s = uiStateProvider().settings
        val pattern = BuzzerAlertPattern.fromKey(s.buzzerDefaultPattern)
        val cleanId = "test_${symbolLabel.lowercase().replace(Regex("[^a-z0-9]"), "_").take(20)}"
        runConnectedAction(cleanId, "Test Alert: $symbolLabel", "SYSTEM", "${pattern.key}/${ledColor.key}") { ble ->
            ble.sendEsp32Command(
                Esp32CommandPayload(
                    type = Esp32CommandType.ALERT,
                    symbolId = cleanId,
                    led = ledColor,
                    buzzer = includeBuzzer,
                    pattern = pattern,
                    volumePercent = s.buzzerVolume,
                    durationMs = s.buzzerDurationMs,
                    sosPriority = false
                )
            )
        }
    }

    fun requestHardwareStatus() {
        val ble = controller ?: return
        if (ble.state.value.status != BuzzerConnectionStatus.CONNECTED) {
            showFeedback("Connect to your TalkMate ESP32 first.")
            return
        }
        scope.launch {
            val res = ble.requestHardwareStatus()
            showFeedback(res.detail)
        }
    }

    fun pingHardware() {
        val ble = controller ?: return
        if (ble.state.value.status != BuzzerConnectionStatus.CONNECTED) {
            showFeedback("Connect to your TalkMate ESP32 first.")
            return
        }
        scope.launch {
            val res = ble.pingHardware()
            showFeedback(res.detail)
        }
    }

    fun refreshSignalStrength() {
        controller?.refreshSignalStrength()
    }

    fun syncConfigToConnectedEsp32(settings: ParentSettingsEntity) {
        val ble = controller ?: return
        val st = ble.state.value
        if (st.status != BuzzerConnectionStatus.CONNECTED || st.protocolType != BuzzerProtocolType.TALKMATE_ESP32) return
        var mask = 0
        if (settings.ledYellowEnabled) mask = mask or 1
        if (settings.ledGreenEnabled) mask = mask or 2
        if (settings.ledBlueEnabled) mask = mask or 4
        if (settings.ledRedEnabled) mask = mask or 8
        scope.launch {
            ble.sendConfiguration(
                quietMode = settings.hardwareQuietModeEnabled,
                buzzerEnabled = settings.buzzerEnabled,
                ledMask = mask
            )
        }
    }

    private inline fun runConnectedAction(
        symbolId: String,
        symbolLabel: String,
        categoryKey: String,
        patternTag: String,
        crossinline block: suspend (BuzzerBleController) -> BuzzerDispatchResult
    ) {
        val ble = controller
        val bleState = ble?.state?.value
        if (ble == null || bleState == null || bleState.status != BuzzerConnectionStatus.CONNECTED) {
            showFeedback("Connect a TalkMate ESP32 or compatible Bluetooth buzzer first.")
            return
        }
        scope.launch {
            try {
                val result = block(ble)
                repository.recordBuzzerAlertLog(
                    BuzzerAlertLogEntity(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        categoryKey = categoryKey,
                        deviceName = bleState.deviceName,
                        pattern = patternTag,
                        status = if (result.success) "TEST_TRIGGERED" else "FAILED",
                        detail = result.detail,
                        createdAt = clockMs()
                    )
                )
                showFeedback(result.detail)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showFeedback("Hardware command failed: ${e.message ?: "BLE write error"}")
            }
        }
    }

    fun toggleCategoryRule(categoryKey: String, enabled: Boolean) {
        scope.launch {
            if (!enabled && uiStateProvider().settings.buzzerAllSymbolsEnabled) {
                repository.saveParentSettings(uiStateProvider().settings.copy(buzzerAllSymbolsEnabled = false))
            }
            repository.saveCategoryBuzzerRule(CategoryBuzzerRuleEntity(categoryKey = categoryKey, enabled = enabled))
            val title = SymbolSmsMessageBuilder.categoryTitle(categoryKey)
            showFeedback("$title hardware alerts ${if (enabled) "enabled" else "paused"}.")
        }
    }

    private suspend fun mutateSymbolRule(
        symbol: ConfigurableSmsSymbol,
        transform: (SymbolBuzzerRuleEntity) -> SymbolBuzzerRuleEntity
    ) {
        ruleMutationMutex.withLock {
            val base = repository.getSymbolBuzzerRuleOnce(symbol.symbolId)
                ?: uiStateProvider().symbolBuzzerRuleFor(symbol.symbolId)
                ?: SymbolBuzzerRuleEntity(
                    symbolId = symbol.symbolId,
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    enabled = true
                )
            repository.saveSymbolBuzzerRule(transform(base))
        }
    }

    fun toggleSymbolRule(symbol: ConfigurableSmsSymbol, enabled: Boolean) {
        scope.launch {
            val state = uiStateProvider()
            if (!enabled && state.settings.buzzerAllSymbolsEnabled) {
                repository.saveParentSettings(state.settings.copy(buzzerAllSymbolsEnabled = false))
            }
            mutateSymbolRule(symbol) { existing ->
                existing.copy(
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    enabled = enabled
                )
            }
        }
    }

    fun updateSymbolPatternOverride(symbol: ConfigurableSmsSymbol, patternKey: String) {
        scope.launch {
            mutateSymbolRule(symbol) { existing ->
                existing.copy(
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    patternOverride = patternKey
                )
            }
            val label = if (patternKey.isBlank()) "Default" else BuzzerAlertPattern.fromKey(patternKey).label
            showFeedback("Buzzer pattern for ${symbol.label}: $label")
        }
    }

    fun updateSymbolLedOverride(symbol: ConfigurableSmsSymbol, ledKey: String) {
        scope.launch {
            mutateSymbolRule(symbol) { existing ->
                existing.copy(
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    ledOverride = ledKey
                )
            }
            val label = if (ledKey.isBlank()) "Auto Default" else HardwareLedColor.fromKey(ledKey).label
            showFeedback("LED indicator for ${symbol.label}: $label")
        }
    }

    fun updateSymbolBuzzerMode(symbol: ConfigurableSmsSymbol, mode: String) {
        val clean = when (mode.uppercase()) {
            "ON", "OFF", "AUTO" -> mode.uppercase()
            else -> "AUTO"
        }
        scope.launch {
            mutateSymbolRule(symbol) { existing ->
                existing.copy(
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    buzzerMode = clean
                )
            }
            showFeedback("Buzzer mode for ${symbol.label}: $clean")
        }
    }

    fun updateSymbolTargetDevice(symbol: ConfigurableSmsSymbol, targetAddress: String) {
        scope.launch {
            mutateSymbolRule(symbol) { existing ->
                existing.copy(
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    targetDeviceAddress = targetAddress.trim()
                )
            }
            val desc = if (targetAddress.isBlank()) "Default Connected Device" else targetAddress.trim()
            showFeedback("Target hardware for ${symbol.label}: $desc")
        }
    }

    fun clearHistory() {
        scope.launch {
            repository.clearBuzzerAlertHistory()
            showFeedback("Hardware alert history cleared.")
        }
    }

    private fun recordLogAsync(
        symbolId: String,
        symbolLabel: String,
        categoryKey: String,
        deviceName: String,
        pattern: String,
        status: String,
        detail: String
    ) {
        scope.launch {
            runCatching {
                repository.recordBuzzerAlertLog(
                    BuzzerAlertLogEntity(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        categoryKey = categoryKey,
                        deviceName = deviceName,
                        pattern = pattern,
                        status = status,
                        detail = detail,
                        createdAt = clockMs()
                    )
                )
            }
        }
    }
}
