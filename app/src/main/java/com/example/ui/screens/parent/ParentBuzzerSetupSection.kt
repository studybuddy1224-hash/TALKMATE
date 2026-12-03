package com.example.ui.screens.parent

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class BuzzerSetupTab(val label: String) {
    DEVICE_ALERT("Hardware & Test"),
    RULES_HISTORY("LED Map & History")
}

@Composable
fun ParentBuzzerSetupSection(
    uiState: TalkMateUiState,
    requiredPermissions: Array<String>,
    onRefreshEnvironment: () -> Unit,
    onPermissionsResult: (Boolean) -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPairDevice: (String) -> Unit,
    onConnectDevice: (String, String) -> Unit,
    onReconnectLast: () -> Unit,
    onDisconnect: () -> Unit,
    onRefreshBattery: () -> Unit,
    onRefreshRssi: () -> Unit = {},
    onTestBuzzer: () -> Unit,
    onTestLed: (HardwareLedColor) -> Unit = {},
    onTestAllHardware: () -> Unit = {},
    onStopHardwareBuzzer: () -> Unit = {},
    onAllHardwareOff: () -> Unit = {},
    onSendCustomHardwareAlert: (String, HardwareLedColor, Boolean) -> Unit = { _, _, _ -> },
    onRequestHardwareStatus: () -> Unit = {},
    onPingHardware: () -> Unit = {},
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onToggleCategoryBuzzer: (String, Boolean) -> Unit,
    onToggleSymbolBuzzer: (ConfigurableSmsSymbol, Boolean) -> Unit,
    onUpdateSymbolPattern: (ConfigurableSmsSymbol, String) -> Unit,
    onUpdateSymbolLedOverride: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolBuzzerMode: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolTargetDevice: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onClearBuzzerHistory: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current
    var activeTab by rememberSaveable { mutableStateOf(BuzzerSetupTab.DEVICE_ALERT) }
    val ble = uiState.buzzerConnectionState
    val settings = uiState.settings

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        onPermissionsResult(allGranted)
        if (allGranted) onStartScan()
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshEnvironment()
    }

    LaunchedEffect(Unit) {
        onRefreshEnvironment()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_buzzer_setup_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuzzerSetupTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val (tabHolder, wrappedTab) = rememberTalkMateTapAction(
                    kind = HapticEventKind.NAVIGATION,
                    startColor = palette.accentPrimary,
                    endColor = SoftViolet,
                    onClick = { activeTab = tab }
                )
                Surface(
                    onClick = wrappedTab,
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                    border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                    shadowElevation = if (selected) 6.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .trackRootTapCoordinates(tabHolder)
                        .testTag("buzzer_tab_${tab.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) palette.textPrimary else palette.textSecondary
                        )
                    }
                }
            }
        }

        if (activeTab == BuzzerSetupTab.RULES_HISTORY) {
            ParentBuzzerRulesHistoryTab(
                uiState = uiState,
                onUpdateSettings = onUpdateSettings,
                onToggleCategoryBuzzer = onToggleCategoryBuzzer,
                onToggleSymbolBuzzer = onToggleSymbolBuzzer,
                onUpdateSymbolPattern = onUpdateSymbolPattern,
                onUpdateSymbolLedOverride = onUpdateSymbolLedOverride,
                onUpdateSymbolBuzzerMode = onUpdateSymbolBuzzerMode,
                onUpdateSymbolTargetDevice = onUpdateSymbolTargetDevice,
                onClearBuzzerHistory = onClearBuzzerHistory
            )
            return
        }

        val timeFormat = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }
        val isConnected = ble.status == BuzzerConnectionStatus.CONNECTED
        val isConnecting = ble.status == BuzzerConnectionStatus.CONNECTING

        val (statusAccent, statusIcon) = when (ble.status) {
            BuzzerConnectionStatus.CONNECTED -> EmeraldBright to Icons.Rounded.BluetoothConnected
            BuzzerConnectionStatus.CONNECTING -> ElectricCyan to Icons.AutoMirrored.Rounded.BluetoothSearching
            BuzzerConnectionStatus.PAIRING_REQUIRED -> SunnyAmber to Icons.Rounded.SettingsBluetooth
            BuzzerConnectionStatus.CONNECTION_FAILED -> WarmRose to Icons.Rounded.Warning
            BuzzerConnectionStatus.DISCONNECTED -> palette.textSecondary to Icons.Rounded.BluetoothDisabled
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Connection Status & Hardware Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = statusAccent,
                    accentEnd = ElectricBlue,
                    cornerRadius = 24.dp,
                    isHighlighted = isConnected,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pulseTransition = rememberInfiniteTransition(label = "bt_status_pulse")
                            val pulseScale by pulseTransition.animateFloat(
                                initialValue = 1f,
                                targetValue = if ((isConnected || isConnecting) && !settings.calmReducedMotion) 1.09f else 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = if (isConnecting) 700 else 1500),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "bt_pulse_scale"
                            )
                            Surface(
                                shape = CircleShape,
                                color = statusAccent.copy(alpha = 0.18f),
                                border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.60f)),
                                modifier = Modifier.scale(pulseScale)
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = ble.status.label,
                                    tint = statusAccent,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BUZZER SETUP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accentPrimary
                                )
                                Text(
                                    text = ble.status.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = statusAccent,
                                    modifier = Modifier.testTag("buzzer_status_label")
                                )
                                val subtitleText = if (ble.deviceName.isNotBlank()) {
                                    "${ble.deviceName} (${ble.deviceAddress.ifBlank { "Bluetooth" }})"
                                } else if (settings.buzzerDeviceName.isNotBlank()) {
                                    "Last device: ${settings.buzzerDeviceName}"
                                } else {
                                    stringResource(id = R.string.buzzer_connect_prompt)
                                }
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary
                                )
                            }
                        }

                        Text(
                            text = ble.statusDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        if (!ble.lastHardwareResponse.isNullOrBlank()) {
                            Text(
                                text = "ESP32 Reply: ${ble.lastHardwareResponse}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldBright
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("PROTOCOL", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                                    Text(
                                        text = if (isConnected) ble.protocolType.label else BuzzerProtocolType.NONE.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("BATTERY", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                                        Text(
                                            text = when {
                                                !isConnected -> "Unavailable"
                                                ble.capabilities.supportsBattery && ble.batteryPercent != null -> "${ble.batteryPercent}%"
                                                ble.capabilities.supportsBattery -> "Reading…"
                                                else -> "Not supported"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textPrimary
                                        )
                                    }
                                    if (isConnected && ble.capabilities.supportsBattery) {
                                        val (batHolder, wrappedBat) = rememberTalkMateTapAction(
                                            kind = HapticEventKind.BUTTON,
                                            startColor = EmeraldBright,
                                            endColor = ElectricCyan,
                                            onClick = onRefreshBattery
                                        )
                                        IconButton(
                                            onClick = wrappedBat,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .trackRootTapCoordinates(batHolder)
                                        ) {
                                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = "Refresh battery", tint = EmeraldBright)
                                        }
                                    }
                                }
                            }
                        }

                        val lastAt = maxOf(ble.lastConnectedAtMs, settings.buzzerLastConnectedAt)
                        if (lastAt > 0L) {
                            Text(
                                text = "Last connected: ${timeFormat.format(Date(lastAt))}" +
                                    if (settings.buzzerDeviceName.isNotBlank()) " • ${settings.buzzerDeviceName}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isConnected || isConnecting) {
                                val (discHolder, wrappedDisc) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = WarmRose,
                                    endColor = SunnyAmber,
                                    onClick = onDisconnect
                                )
                                OutlinedButton(
                                    onClick = wrappedDisc,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(discHolder)
                                        .testTag("buzzer_disconnect_button")
                                ) {
                                    Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Disconnect")
                                }
                            } else if (ble.deviceAddress.isNotBlank() || settings.buzzerDeviceAddress.isNotBlank()) {
                                val (reconHolder, wrappedRecon) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = ElectricCyan,
                                    endColor = EmeraldBright,
                                    onClick = onReconnectLast
                                )
                                OutlinedButton(
                                    onClick = wrappedRecon,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(reconHolder)
                                        .testTag("buzzer_reconnect_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (ble.status == BuzzerConnectionStatus.CONNECTION_FAILED) "Retry" else "Reconnect")
                                }
                            }

                            GradientActionButton(
                                text = "Test Buzzer",
                                icon = Icons.Rounded.NotificationsActive,
                                cornerRadius = 999.dp,
                                onClick = onTestBuzzer,
                                gradientColors = if (isConnected) listOf(EmeraldBright, ElectricCyan) else listOf(palette.surfaceCardElevated, palette.surfaceCard),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("buzzer_test_button")
                            )
                        }
                    }
                }
            }

            // 2. Enable / Disable External Buzzer Alerts
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = SoftViolet,
                    accentEnd = ElectricCyan,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Enable Buzzer Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Trigger connected external Bluetooth buzzer when child taps symbols.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.buzzerEnabled,
                            onCheckedChange = { enabled ->
                                haptics.performToggle()
                                onUpdateSettings { it.copy(buzzerEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("buzzer_master_enable_switch")
                        )
                    }
                }
            }

            // 3. Bluetooth Permissions, Scan, Pair & Connect
            item {
                BuzzerPairConnectCard(
                    ble = ble,
                    requiredPermissions = requiredPermissions,
                    permissionLauncher = permissionLauncher,
                    enableBtLauncher = enableBtLauncher,
                    onStartScan = onStartScan,
                    onStopScan = onStopScan,
                    onPairDevice = onPairDevice,
                    onConnectDevice = onConnectDevice
                )
            }

            // 4. ESP32 Live Hardware Telemetry, RSSI, MTU & ACK
            item {
                Esp32HardwareTelemetryCard(
                    ble = ble,
                    onRequestStatus = onRequestHardwareStatus,
                    onPing = onPingHardware,
                    onRefreshRssi = onRefreshRssi
                )
            }

            // 5. ESP32 Interactive Test Console (4 LEDs, Test All, Buzzer, Stop, All Off)
            item {
                Esp32InteractiveTestCard(
                    isConnected = isConnected,
                    isSending = ble.isSendingCommand,
                    onTestAll = onTestAllHardware,
                    onTestLed = onTestLed,
                    onTestBuzzer = onTestBuzzer,
                    onStopBuzzer = onStopHardwareBuzzer,
                    onAllOff = onAllHardwareOff,
                    onSendCustomAlert = onSendCustomHardwareAlert
                )
            }

            // 6. 4-LED Enables, Auto Alerts, Quiet Mode, SOS Priority & Test Mode
            item {
                Esp32LedAndSafetyTogglesCard(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings
                )
            }

            // 7. Hardware-Conditional Alert Settings
            item {
                BuzzerHardwareControlsCard(
                    ble = ble,
                    settings = settings,
                    isConnected = isConnected,
                    onUpdateSettings = onUpdateSettings
                )
            }

            // 8. Quiet Hours
            item {
                BuzzerQuietHoursCard(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings
                )
            }

            // 9. Connection Troubleshooting
            item {
                BuzzerTroubleshootingCard(ble = ble)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
