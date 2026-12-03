package com.example

import android.Manifest
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.bluetooth.AndroidBleBuzzerController
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerCommandRequest
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerDeviceCapabilities
import com.example.bluetooth.BuzzerDispatchResult
import com.example.bluetooth.BuzzerGattProtocol
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.DefaultSymbolLedMapper
import com.example.bluetooth.Esp32BleUuids
import com.example.bluetooth.Esp32ChunkAssembler
import com.example.bluetooth.Esp32CommandPayload
import com.example.bluetooth.Esp32CommandType
import com.example.bluetooth.Esp32JsonProtocol
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.TalkMateDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.TalkMateCatalog
import com.example.data.model.TalkMateExtendedCatalog
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.speech.TalkMateTtsManager
import com.example.ui.viewmodel.TalkMateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Esp32BleHardwareTest {

    private lateinit var context: Context
    private lateinit var db: TalkMateDatabase
    private lateinit var repository: TalkMateRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, TalkMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TalkMateRepository(db.talkMateDao(), PhotoStorageHelper(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    private class FakeEsp32Controller : BuzzerBleController {
        private val _state = MutableStateFlow(BuzzerConnectionState())
        override val state: StateFlow<BuzzerConnectionState> = _state

        val sentAlerts = mutableListOf<BuzzerCommandRequest>()
        val sentEsp32Payloads = mutableListOf<Esp32CommandPayload>()
        var signalRefreshed = false

        override fun requiredPermissions(): Array<String> = emptyArray()
        override fun refreshEnvironmentStatus() {}
        override fun startScan() {
            _state.value = _state.value.copy(isScanning = true)
        }

        override fun stopScan() {
            _state.value = _state.value.copy(isScanning = false)
        }

        override fun pairDevice(address: String) {
            _state.value = _state.value.copy(status = BuzzerConnectionStatus.PAIRING_REQUIRED, deviceAddress = address)
        }

        override fun connect(address: String, displayNameHint: String) {
            _state.value = _state.value.copy(
                status = BuzzerConnectionStatus.CONNECTED,
                deviceName = displayNameHint.ifBlank { "TalkMate_ESP32" },
                deviceAddress = address,
                protocolType = BuzzerProtocolType.TALKMATE_ESP32,
                capabilities = BuzzerDeviceCapabilities(
                    supportsBattery = false,
                    supportsVolumeControl = true,
                    supportsDurationControl = true,
                    supportsPatterns = true,
                    supportsLeds = true,
                    supportsAckNotifications = true,
                    supportsStatusMonitoring = true
                ),
                batteryPercent = null,
                rssiDbm = -51,
                negotiatedMtu = 247,
                lastConnectedAtMs = 800_000L,
                statusDetail = "Connected to TalkMate_ESP32 (4 LEDs + Buzzer ready)"
            )
        }

        override fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long) {
            connect(savedAddress, savedName)
        }

        override fun disconnect() {
            _state.value = _state.value.copy(
                status = BuzzerConnectionStatus.DISCONNECTED,
                protocolType = BuzzerProtocolType.NONE,
                rssiDbm = null,
                negotiatedMtu = 23,
                hardwareStatus = null,
                latestAck = null
            )
        }

        override fun refreshBatteryLevel() {}

        override fun refreshSignalStrength() {
            signalRefreshed = true
            _state.value = _state.value.copy(rssiDbm = -47)
        }

        override suspend fun sendBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult {
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED) {
                return BuzzerDispatchResult(false, "ESP32 disconnected")
            }
            sentAlerts += request
            return BuzzerDispatchResult(true, "ESP32 ACK OK", BuzzerProtocolType.TALKMATE_ESP32, request.commandId)
        }

        override suspend fun sendEsp32Command(payload: Esp32CommandPayload): BuzzerDispatchResult {
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED) {
                return BuzzerDispatchResult(false, "ESP32 disconnected")
            }
            sentEsp32Payloads += payload
            return BuzzerDispatchResult(true, "ESP32 ACK OK (${payload.type.wireName})", BuzzerProtocolType.TALKMATE_ESP32, payload.commandId)
        }

        override suspend fun testLed(color: HardwareLedColor, durationMs: Int): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.TEST_LED, led = color, durationMs = durationMs))

        override suspend fun testAllHardware(pattern: BuzzerAlertPattern, volumePercent: Int, durationMs: Int): BuzzerDispatchResult =
            sendEsp32Command(
                Esp32CommandPayload(
                    type = Esp32CommandType.TEST_ALL,
                    led = HardwareLedColor.ALL,
                    buzzer = true,
                    pattern = pattern,
                    volumePercent = volumePercent,
                    durationMs = durationMs
                )
            )

        override suspend fun stopHardwareBuzzer(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.STOP_BUZZER))

        override suspend fun allHardwareOff(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.ALL_OFF))

        override suspend fun requestHardwareStatus(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.GET_STATUS))

        override suspend fun pingHardware(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.PING))

        override suspend fun sendConfiguration(quietMode: Boolean, buzzerEnabled: Boolean, ledMask: Int?): BuzzerDispatchResult =
            sendEsp32Command(
                Esp32CommandPayload(
                    type = Esp32CommandType.SET_CONFIGURATION,
                    configQuietMode = quietMode,
                    configBuzzerEnabled = buzzerEnabled,
                    configLedMask = ledMask
                )
            )

        override fun onPermissionsResult(granted: Boolean) {
            _state.value = _state.value.copy(permissionsGranted = granted)
        }

        override fun release() {}
    }

    @Test
    fun `esp32 protocol builds validates chunks and parses ack and status accurately`() {
        // 1. UUID contract verification (BLE GATT + Classic SPP RFCOMM)
        assertEquals("7a100001-8f4d-4b2a-9d21-6c7e8a9b0001", Esp32BleUuids.SERVICE_UUID.toString())
        assertEquals("7a100002-8f4d-4b2a-9d21-6c7e8a9b0002", Esp32BleUuids.COMMAND_CHAR_UUID.toString())
        assertEquals("7a100003-8f4d-4b2a-9d21-6c7e8a9b0003", Esp32BleUuids.STATUS_CHAR_UUID.toString())
        assertEquals("7a100004-8f4d-4b2a-9d21-6c7e8a9b0004", Esp32BleUuids.ACK_CHAR_UUID.toString())
        assertEquals("00001101-0000-1000-8000-00805f9b34fb", BuzzerGattProtocol.SPP_UUID.toString())

        // 1b. Classic SPP newline-terminated commands
        assertEquals("TEST\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.TEST_BUZZER, isTest = true))
        assertEquals("TEST\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.ALERT, isTest = true))
        assertEquals("ALERT\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.ALERT, isTest = false, buzzerActive = true))
        assertEquals("STOP\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.STOP_BUZZER))
        assertEquals("STOP\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.ALL_OFF))
        assertEquals("STOP\n", BuzzerGattProtocol.buildClassicSppCommand(Esp32CommandType.ALERT, isTest = false, buzzerActive = false))

        // 2. Symbol to LED mapping
        assertEquals(HardwareLedColor.YELLOW, DefaultSymbolLedMapper.defaultLedFor("need_hungry", "FOOD_DRINKS"))
        assertEquals(HardwareLedColor.BLUE, DefaultSymbolLedMapper.defaultLedFor("need_water", "FOOD_DRINKS"))
        assertEquals(HardwareLedColor.GREEN, DefaultSymbolLedMapper.defaultLedFor("feel_happy", "FEELINGS"))
        assertEquals(HardwareLedColor.RED, DefaultSymbolLedMapper.defaultLedFor("help_me", "HELP"))
        assertEquals(HardwareLedColor.RED, DefaultSymbolLedMapper.defaultLedFor("ctx_hosp_hurts", "HEALTH_COMFORT"))
        assertEquals(HardwareLedColor.RED, DefaultSymbolLedMapper.defaultLedFor("sos", "HELP"))

        // 3. Build & validate all command types
        val alertPayload = Esp32CommandPayload(
            commandId = "cmd_101",
            type = Esp32CommandType.ALERT,
            symbolId = "need_hungry",
            led = HardwareLedColor.YELLOW,
            buzzer = true,
            pattern = BuzzerAlertPattern.DOUBLE_CHIME,
            volumePercent = 85,
            durationMs = 1500
        )
        val alertJson = Esp32JsonProtocol.buildCommandJson(alertPayload)
        val parsedObj = Esp32JsonProtocol.validateCommandJson(alertJson).getOrThrow()
        assertEquals("ALERT", parsedObj.getString("type"))
        assertEquals("YELLOW", parsedObj.getString("led"))
        assertEquals("cmd_101", parsedObj.getString("command_id"))

        // 4. Reject invalid/oversized command payloads
        assertTrue(Esp32JsonProtocol.validateCommandJson("""{"version":99,"command_id":"x","type":"PING"}""").isFailure)
        assertTrue(Esp32JsonProtocol.validateCommandJson("""{"version":1,"command_id":"","type":"PING"}""").isFailure)
        assertTrue(Esp32JsonProtocol.validateCommandJson("""{"version":1,"command_id":"x","type":"UNKNOWN"}""").isFailure)
        val oversized = "a".repeat(520)
        assertTrue(Esp32JsonProtocol.validateCommandJson(oversized).isFailure)

        // 5. MTU-aware chunking + reassembly round-trip (20-byte default ATT payload)
        val chunks = Esp32JsonProtocol.encodeForTransport(alertJson, maxWriteBytes = 20, transferId = "9A2B")
        assertTrue("Expected multi-packet chunking at 20 bytes", chunks.size > 1)
        assertTrue(chunks.all { it.size <= 20 })

        val assembler = Esp32ChunkAssembler()
        var reassembled: String? = null
        chunks.forEach { pkt ->
            val step = assembler.feed(pkt).getOrThrow()
            if (step != null) reassembled = step
        }
        assertEquals(alertJson, reassembled)

        // 6. Out-of-order chunk fails safely
        val badAssembler = Esp32ChunkAssembler()
        assertTrue(badAssembler.feed(chunks[1]).isFailure)

        // 7. ACK & Status parsing (battery stays null when ESP32 doesn't report a sensor value)
        val ack = Esp32JsonProtocol.parseAcknowledgementJson(
            """{"version":1,"command_id":"cmd_101","type":"ACK","status":"OK","active_led":"YELLOW","buzzer_active":true,"uptime_ms":42000}"""
        )
        assertNotNull(ack)
        assertTrue(ack!!.isSuccess)
        assertEquals(HardwareLedColor.YELLOW, ack.activeLed)

        val statusNoBattery = Esp32JsonProtocol.parseStatusJson(
            """{"online":true,"firmware":"1.0.0","device":"TalkMate_ESP32","active_led":"NONE","buzzer_enabled":true,"buzzer_active":false,"quiet_mode":false}"""
        )
        assertNotNull(statusNoBattery)
        assertNull(statusNoBattery!!.batteryPercent)
    }

    @Test
    fun `android ble controller handles missing permissions and invalid mac safely without faking connection`() = runTest {
        val controller = AndroidBleBuzzerController(context)
        try {
            val perms = controller.requiredPermissions().toSet()
            assertEquals(setOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT), perms)
            controller.onPermissionsResult(false)
            assertEquals(BuzzerConnectionStatus.PAIRING_REQUIRED, controller.state.value.status)

            controller.startScan()
            assertFalse(controller.state.value.isScanning)

            controller.connect("NOT_A_VALID_MAC", "Fake")
            assertNotEquals(BuzzerConnectionStatus.CONNECTED, controller.state.value.status)

            val disconnectedAlert = controller.sendBuzzerAlert(
                BuzzerCommandRequest(
                    symbolId = "need_hungry",
                    symbolLabel = "Hungry",
                    pattern = BuzzerAlertPattern.PULSE,
                    volumePercent = 80,
                    durationMs = 1000
                )
            )
            assertFalse(disconnectedAlert.success)
        } finally {
            controller.release()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `esp32 symbol leds interactive tests quiet mode sos priority override and offline resilience work`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            var fakeNowMs = 500_000L
            var currentMinuteOfDay = 12 * 60
            val spokenPhrases = mutableListOf<String>()
            val ttsSpy = object : TalkMateTtsManager(context) {
                override fun speak(text: String, language: AppLanguage) {
                    spokenPhrases += text
                }
            }

            var smsCount = 0
            val mockSmsClient = SmsBackendClient(
                client = OkHttpClient.Builder()
                    .addInterceptor(Interceptor { chain ->
                        smsCount++
                        Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(200)
                            .message("OK")
                            .body("""{"status":"sent","sid":"SM_ESP"}""".toResponseBody("application/json".toMediaType()))
                            .build()
                    })
                    .build(),
                ioDispatcher = dispatcher
            )

            val fakeEsp32 = FakeEsp32Controller()

            suspend fun awaitCondition(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
                val deadline = System.currentTimeMillis() + timeoutMs
                while (!condition() && System.currentTimeMillis() < deadline) {
                    advanceUntilIdle()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    if (!condition()) Thread.sleep(10)
                }
                advanceUntilIdle()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                assertTrue("Timed out waiting for ESP32 test condition", condition())
            }

            repository.ensureDefaultsSeeded()
            repository.saveParentSettings(
                ParentSettingsEntity(
                    id = 1,
                    smsBackendUrl = "https://sms.example.com/send",
                    autoSmsOnSymbolTapEnabled = true,
                    autoSmsCooldownSeconds = 5,
                    buzzerEnabled = true,
                    buzzerAllSymbolsEnabled = true,
                    autoHardwareAlertsEnabled = true,
                    ledYellowEnabled = true,
                    ledGreenEnabled = true,
                    ledBlueEnabled = true,
                    ledRedEnabled = true,
                    hardwareQuietModeEnabled = false,
                    sosPriorityModeEnabled = true
                )
            )
            repository.saveEmergencyContact(
                EmergencyContactEntity(name = "Mom", countryCode = "+91", phoneNumber = "9876543210", primaryContact = true, verified = true, receiveAutoSms = true)
            )

            val viewModel = TalkMateViewModel(
                repository = repository,
                ttsManager = ttsSpy,
                smsBackendClient = mockSmsClient,
                buzzerController = fakeEsp32,
                clockMs = { fakeNowMs },
                minuteOfDayProvider = { currentMinuteOfDay }
            )
            val collectJob = launch { viewModel.uiState.collect {} }
            awaitCondition { viewModel.uiState.value.settings.autoHardwareAlertsEnabled && viewModel.uiState.value.emergencyContacts.size == 1 }

            // 1. Offline resilience: tap Hungry while disconnected -> TTS & SMS work, SKIPPED_DISCONNECTED logged
            val hungryCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_hungry" }
            val waterCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_water" }
            val happyFeeling = TalkMateExtendedCatalog.feelingsCards.first { it.id == "feel_happy" }
            val helpCard = TalkMateExtendedCatalog.helpCards.first { it.id == "help_me" }

            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition { smsCount == 1 && viewModel.uiState.value.buzzerAlertLogs.any { it.status == "SKIPPED_DISCONNECTED" } }
            assertEquals(1, spokenPhrases.size)
            assertNull(viewModel.uiState.value.session.autoBuzzerBanner)

            // 2. Connect ESP32 -> initial SET_CONFIGURATION pushed cleanly
            fakeEsp32.connect("CC:DD:EE:11:22:33", "TalkMate_ESP32")
            awaitCondition {
                viewModel.uiState.value.buzzerConnectionState.protocolType == BuzzerProtocolType.TALKMATE_ESP32 &&
                    fakeEsp32.sentEsp32Payloads.any { it.type == Esp32CommandType.SET_CONFIGURATION }
            }

            // 3. Symbol taps route exact LED colors: Hungry->YELLOW, Water->BLUE, Happy->GREEN, Help->RED
            fakeNowMs += 10_000L
            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 1 }
            assertEquals(HardwareLedColor.YELLOW, fakeEsp32.sentAlerts.last().ledColor)
            assertTrue(fakeEsp32.sentAlerts.last().buzzerActive)

            fakeNowMs += 10_000L
            viewModel.onNeedCardTapped(waterCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 2 }
            assertEquals(HardwareLedColor.BLUE, fakeEsp32.sentAlerts.last().ledColor)

            fakeNowMs += 10_000L
            viewModel.onFeelingSelected(happyFeeling)
            awaitCondition { fakeEsp32.sentAlerts.size == 3 }
            assertEquals(HardwareLedColor.GREEN, fakeEsp32.sentAlerts.last().ledColor)

            fakeNowMs += 10_000L
            viewModel.onHelpCardTapped(helpCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 4 }
            assertEquals(HardwareLedColor.RED, fakeEsp32.sentAlerts.last().ledColor)
            assertEquals(BuzzerAlertPattern.URGENT_BEACON, fakeEsp32.sentAlerts.last().pattern)

            // 4. Individual LED tests, Test All, Stop Buzzer, All Off, Ping, Status
            val baseCmdCount = fakeEsp32.sentEsp32Payloads.size
            HardwareLedColor.individualLeds.forEach { color ->
                viewModel.testHardwareLed(color)
            }
            viewModel.testAllHardware()
            viewModel.stopHardwareBuzzer()
            viewModel.allHardwareOff()
            viewModel.pingHardware()
            viewModel.requestHardwareStatus()
            viewModel.refreshBuzzerSignalStrength()
            awaitCondition { fakeEsp32.sentEsp32Payloads.size == baseCmdCount + 9 }
            assertTrue(fakeEsp32.signalRefreshed)

            // 5. Quiet Mode: Symbol tap lights LED with buzzerActive = false; SOS with sosPriorityModeEnabled OVERRIDES Quiet Mode!
            viewModel.updateParentSettings { it.copy(hardwareQuietModeEnabled = true, buzzerQuietHoursEnabled = true, buzzerQuietStartMinutes = 22 * 60, buzzerQuietEndMinutes = 7 * 60) }
            awaitCondition { viewModel.uiState.value.settings.hardwareQuietModeEnabled }
            currentMinuteOfDay = 23 * 60
            fakeNowMs += 10_000L
            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 5 }
            assertEquals(HardwareLedColor.YELLOW, fakeEsp32.sentAlerts.last().ledColor)
            assertFalse(fakeEsp32.sentAlerts.last().buzzerActive)

            viewModel.fireSosAlertNow()
            awaitCondition { fakeEsp32.sentAlerts.size == 6 }
            val sosAlert = fakeEsp32.sentAlerts.last()
            assertEquals("sos", sosAlert.symbolId)
            assertEquals(HardwareLedColor.RED, sosAlert.ledColor)
            assertTrue("SOS Priority should override quiet mode & quiet hours", sosAlert.buzzerActive)
            assertTrue(sosAlert.sosPriority)

            // 6. Per-symbol LED override & buzzerMode OFF + disabling ledYellowEnabled
            val waterRule = viewModel.uiState.value.configurableSmsSymbols().first { it.symbolId == "need_water" }
            viewModel.updateSymbolLedOverride(waterRule, HardwareLedColor.GREEN.key)
            viewModel.updateSymbolBuzzerMode(waterRule, "OFF")
            viewModel.updateParentSettings { it.copy(hardwareQuietModeEnabled = false, buzzerQuietHoursEnabled = false, ledYellowEnabled = false) }
            currentMinuteOfDay = 12 * 60
            awaitCondition {
                viewModel.uiState.value.resolvedSymbolLedColor("need_water", ChildSymbolCategory.FOOD_DRINKS.key) == HardwareLedColor.GREEN &&
                    viewModel.uiState.value.resolvedSymbolBuzzerMode("need_water") == "OFF" &&
                    !viewModel.uiState.value.settings.ledYellowEnabled
            }
            fakeNowMs += 10_000L
            viewModel.onNeedCardTapped(waterCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 7 }
            assertEquals(HardwareLedColor.GREEN, fakeEsp32.sentAlerts.last().ledColor)
            assertFalse(fakeEsp32.sentAlerts.last().buzzerActive)

            fakeNowMs += 10_000L
            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition { fakeEsp32.sentAlerts.size == 8 }
            assertEquals(HardwareLedColor.NONE, fakeEsp32.sentAlerts.last().ledColor)
            assertTrue(fakeEsp32.sentAlerts.last().buzzerActive)

            collectJob.cancel()
        } finally {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Dispatchers.resetMain()
        }
    }

    private fun assertNotEquals(unexpected: Any?, actual: Any?) {
        assertFalse("Expected values to differ, but both were $actual", unexpected == actual)
    }
}
