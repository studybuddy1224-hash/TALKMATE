package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerCommandRequest
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerDeviceCapabilities
import com.example.bluetooth.BuzzerDispatchResult
import com.example.bluetooth.BuzzerGattProtocol
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.BuzzerQuietHoursHelper
import com.example.data.local.CustomVocabEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.TalkMateDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.AutoSmsBannerStatus
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.CommunicationCardItem
import com.example.data.model.MultilingualText
import com.example.data.model.SmsDeliveryStatus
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
import kotlinx.coroutines.flow.first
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
class BuzzerAlertSystemTest {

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

    private class FakeBuzzerBleController : BuzzerBleController {
        private val _state = MutableStateFlow(BuzzerConnectionState())
        override val state: StateFlow<BuzzerConnectionState> = _state

        val sentCommands = mutableListOf<BuzzerCommandRequest>()
        val sentEsp32Payloads = mutableListOf<com.example.bluetooth.Esp32CommandPayload>()
        var nextAlertShouldSucceed = true
        var nextFailureDetail = "BLE GATT write failed"
        var lastReconnectedAddress: String? = null

        override fun requiredPermissions(): Array<String> = emptyArray()
        override fun refreshEnvironmentStatus() {}
        override fun startScan() {
            _state.value = _state.value.copy(isScanning = true)
        }

        override fun stopScan() {
            _state.value = _state.value.copy(isScanning = false)
        }

        override fun pairDevice(address: String) {
            _state.value = _state.value.copy(
                status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                deviceAddress = address
            )
        }

        override fun connect(address: String, displayNameHint: String) {
            _state.value = _state.value.copy(
                status = BuzzerConnectionStatus.CONNECTED,
                deviceName = displayNameHint.ifBlank { "TalkMate Buzzer" },
                deviceAddress = address,
                protocolType = BuzzerProtocolType.NORDIC_UART,
                capabilities = BuzzerDeviceCapabilities(
                    supportsBattery = true,
                    supportsVolumeControl = true,
                    supportsDurationControl = true,
                    supportsPatterns = true
                ),
                batteryPercent = 88,
                rssiDbm = -54,
                negotiatedMtu = 247,
                lastConnectedAtMs = 500_000L,
                statusDetail = "Connected"
            )
        }

        override fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long) {
            lastReconnectedAddress = savedAddress
            connect(savedAddress, savedName)
        }

        override fun disconnect() {
            _state.value = _state.value.copy(
                status = BuzzerConnectionStatus.DISCONNECTED,
                protocolType = BuzzerProtocolType.NONE,
                batteryPercent = null,
                rssiDbm = null,
                negotiatedMtu = 23,
                hardwareStatus = null,
                latestAck = null,
                statusDetail = "Connect a TalkMate ESP32 or compatible Bluetooth buzzer."
            )
        }

        override fun refreshBatteryLevel() {
            _state.value = _state.value.copy(batteryPercent = 87)
        }

        override fun refreshSignalStrength() {
            _state.value = _state.value.copy(rssiDbm = -52)
        }

        override suspend fun sendBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult {
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED) {
                return BuzzerDispatchResult(false, "Disconnected")
            }
            sentCommands += request
            return if (nextAlertShouldSucceed) {
                BuzzerDispatchResult(
                    success = true,
                    detail = "Triggered ${request.pattern.label}",
                    protocolUsed = _state.value.protocolType,
                    commandId = request.commandId
                )
            } else {
                BuzzerDispatchResult(false, nextFailureDetail, _state.value.protocolType, request.commandId)
            }
        }

        override suspend fun sendEsp32Command(payload: com.example.bluetooth.Esp32CommandPayload): BuzzerDispatchResult {
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED) {
                return BuzzerDispatchResult(false, "Disconnected")
            }
            sentEsp32Payloads += payload
            return if (nextAlertShouldSucceed) {
                BuzzerDispatchResult(
                    success = true,
                    detail = "ESP32 ACK OK (${payload.type.wireName})",
                    protocolUsed = _state.value.protocolType,
                    commandId = payload.commandId
                )
            } else {
                BuzzerDispatchResult(false, nextFailureDetail, _state.value.protocolType, payload.commandId)
            }
        }

        override suspend fun testLed(color: com.example.bluetooth.HardwareLedColor, durationMs: Int): BuzzerDispatchResult =
            sendEsp32Command(
                com.example.bluetooth.Esp32CommandPayload(
                    type = com.example.bluetooth.Esp32CommandType.TEST_LED,
                    led = color,
                    durationMs = durationMs
                )
            )

        override suspend fun testAllHardware(
            pattern: BuzzerAlertPattern,
            volumePercent: Int,
            durationMs: Int
        ): BuzzerDispatchResult =
            sendEsp32Command(
                com.example.bluetooth.Esp32CommandPayload(
                    type = com.example.bluetooth.Esp32CommandType.TEST_ALL,
                    led = com.example.bluetooth.HardwareLedColor.ALL,
                    buzzer = true,
                    pattern = pattern,
                    volumePercent = volumePercent,
                    durationMs = durationMs
                )
            )

        override suspend fun stopHardwareBuzzer(): BuzzerDispatchResult =
            sendEsp32Command(com.example.bluetooth.Esp32CommandPayload(type = com.example.bluetooth.Esp32CommandType.STOP_BUZZER))

        override suspend fun allHardwareOff(): BuzzerDispatchResult =
            sendEsp32Command(com.example.bluetooth.Esp32CommandPayload(type = com.example.bluetooth.Esp32CommandType.ALL_OFF))

        override suspend fun requestHardwareStatus(): BuzzerDispatchResult =
            sendEsp32Command(com.example.bluetooth.Esp32CommandPayload(type = com.example.bluetooth.Esp32CommandType.GET_STATUS))

        override suspend fun pingHardware(): BuzzerDispatchResult =
            sendEsp32Command(com.example.bluetooth.Esp32CommandPayload(type = com.example.bluetooth.Esp32CommandType.PING))

        override suspend fun sendConfiguration(
            quietMode: Boolean,
            buzzerEnabled: Boolean,
            ledMask: Int?
        ): BuzzerDispatchResult =
            sendEsp32Command(
                com.example.bluetooth.Esp32CommandPayload(
                    type = com.example.bluetooth.Esp32CommandType.SET_CONFIGURATION,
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
    fun `gatt packet builder and overnight quiet hours helper work accurately`() {
        val packet = BuzzerGattProtocol.buildTextCommandPacket(
            BuzzerCommandRequest(
                symbolId = "need_hungry",
                symbolLabel = "I am hungry",
                pattern = BuzzerAlertPattern.DOUBLE_CHIME,
                volumePercent = 85,
                durationMs = 1500,
                isTest = false
            )
        ).decodeToString()
        assertEquals("BUZZ:ALERT;PAT=DOUBLE;VOL=85;DUR=1500;SYM=need_hungry\n", packet)

        val urgentBytes = BuzzerGattProtocol.buildImmediateAlertBytes(
            BuzzerCommandRequest(
                symbolId = "help_me",
                symbolLabel = "Help Me",
                pattern = BuzzerAlertPattern.URGENT_BEACON,
                volumePercent = 50,
                durationMs = 1200
            )
        )
        assertEquals(0x02.toByte(), urgentBytes[0])

        // Overnight quiet hours: 10:00 PM (1320) -> 7:00 AM (420)
        assertTrue(BuzzerQuietHoursHelper.isWithinQuietHours(23 * 60, enabled = true, startMinutes = 22 * 60, endMinutes = 7 * 60))
        assertTrue(BuzzerQuietHoursHelper.isWithinQuietHours(2 * 60, enabled = true, startMinutes = 22 * 60, endMinutes = 7 * 60))
        assertFalse(BuzzerQuietHoursHelper.isWithinQuietHours(14 * 60, enabled = true, startMinutes = 22 * 60, endMinutes = 7 * 60))
        assertFalse(BuzzerQuietHoursHelper.isWithinQuietHours(23 * 60, enabled = false, startMinutes = 22 * 60, endMinutes = 7 * 60))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `buzzer test symbol taps custom symbols disconnection reconnection and independent multi alerts`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            var fakeNowMs = 200_000L
            var currentMinuteOfDay = 12 * 60 // Noon (outside default quiet hours)
            var ttsShouldThrow = false
            val spokenPhrases = mutableListOf<String>()
            val ttsSpy = object : TalkMateTtsManager(context) {
                override fun speak(text: String, language: AppLanguage) {
                    if (ttsShouldThrow) throw RuntimeException("Simulated TTS fault")
                    spokenPhrases += text
                }
            }

            var smsHttpCode = 200
            var smsRequestsCount = 0
            val mockSmsClient = SmsBackendClient(
                client = OkHttpClient.Builder()
                    .addInterceptor(Interceptor { chain ->
                        smsRequestsCount++
                        Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(smsHttpCode)
                            .message(if (smsHttpCode == 200) "OK" else "Error")
                            .body("""{"status":"sent","sid":"SM_BUZZ"}""".toResponseBody("application/json".toMediaType()))
                            .build()
                    })
                    .build(),
                ioDispatcher = dispatcher
            )

            val fakeBuzzer = FakeBuzzerBleController()

            suspend fun awaitCondition(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
                val deadline = System.currentTimeMillis() + timeoutMs
                while (!condition() && System.currentTimeMillis() < deadline) {
                    advanceUntilIdle()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    if (!condition()) Thread.sleep(10)
                }
                advanceUntilIdle()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                assertTrue("Timed out waiting for Buzzer test state", condition())
            }

            repository.ensureDefaultsSeeded()
            repository.saveParentSettings(
                ParentSettingsEntity(
                    id = 1,
                    smsBackendUrl = "https://sms.example.com/send",
                    autoSmsOnSymbolTapEnabled = true,
                    autoSmsCooldownSeconds = 10,
                    buzzerEnabled = true,
                    buzzerAllSymbolsEnabled = true,
                    buzzerVolume = 90,
                    buzzerDurationMs = 1400,
                    buzzerDefaultPattern = BuzzerAlertPattern.PULSE.key
                )
            )
            repository.saveEmergencyContact(
                EmergencyContactEntity(name = "Mom", countryCode = "+91", phoneNumber = "9876543210", primaryContact = true, verified = true, receiveAutoSms = true)
            )

            val viewModel = TalkMateViewModel(
                repository = repository,
                ttsManager = ttsSpy,
                smsBackendClient = mockSmsClient,
                buzzerController = fakeBuzzer,
                clockMs = { fakeNowMs },
                minuteOfDayProvider = { currentMinuteOfDay }
            )
            val collectJob = launch { viewModel.uiState.collect {} }
            awaitCondition {
                viewModel.uiState.value.settings.buzzerEnabled &&
                    viewModel.uiState.value.emergencyContacts.size == 1 &&
                    viewModel.uiState.value.symbolBuzzerRules.isNotEmpty()
            }

            // 1. Disconnected test & symbol tap: Voice + SMS still work, NO child buzzer confirmation shown!
            val hungryCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_hungry" }
            viewModel.testBuzzerAlert()
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.session.feedbackBanner?.contains("compatible Bluetooth buzzer") == true)

            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition { smsRequestsCount == 1 && viewModel.uiState.value.buzzerAlertLogs.any { it.status == "SKIPPED_DISCONNECTED" } }
            assertEquals(1, spokenPhrases.size)
            assertNull(viewModel.uiState.value.session.autoBuzzerBanner)

            // 2. Connect BLE buzzer -> persists last device info & Test Buzzer sends TEST command
            fakeBuzzer.connect("AA:BB:CC:11:22:33", "TalkMate Bell")
            awaitCondition {
                viewModel.uiState.value.buzzerConnectionState.status == BuzzerConnectionStatus.CONNECTED &&
                    viewModel.uiState.value.settings.buzzerDeviceAddress == "AA:BB:CC:11:22:33"
            }

            viewModel.testBuzzerAlert()
            awaitCondition { fakeBuzzer.sentCommands.size == 1 && viewModel.uiState.value.buzzerAlertLogs.any { it.status == "TEST_TRIGGERED" } }
            assertTrue(fakeBuzzer.sentCommands.last().isTest)

            // 3. Tapping HUNGRY while connected triggers Voice + Buzzer + SMS together
            fakeNowMs += 20_000L
            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition {
                fakeBuzzer.sentCommands.size == 2 &&
                    smsRequestsCount == 2 &&
                    viewModel.uiState.value.session.autoBuzzerBanner != null
            }
            assertEquals("need_hungry", fakeBuzzer.sentCommands.last().symbolId)
            assertEquals(90, fakeBuzzer.sentCommands.last().volumePercent)
            assertNotNull(viewModel.uiState.value.session.autoBuzzerBanner)
            assertEquals(2, spokenPhrases.size)

            // 4. Custom symbol triggers buzzer cleanly too
            repository.addCustomVocab(
                CustomVocabEntity(
                    labelEn = "Blue Blanket",
                    spokenEn = "I want my blue blanket.",
                    sectionType = "CATEGORY",
                    subCategory = ChildSymbolCategory.NEEDS_WANTS.key
                )
            )
            awaitCondition { viewModel.uiState.value.customVocab.isNotEmpty() }
            val customCard = viewModel.uiState.value.categoryBoardCards(ChildSymbolCategory.NEEDS_WANTS).first { it.isCustom }
            fakeNowMs += 20_000L
            viewModel.onNeedCardTapped(customCard)
            awaitCondition { fakeBuzzer.sentCommands.size == 3 }
            assertEquals(customCard.id, fakeBuzzer.sentCommands.last().symbolId)
            assertEquals(3, spokenPhrases.size)

            // 5. Independence: TTS throws & SMS fails HTTP 500 -> Buzzer STILL fires!
            ttsShouldThrow = true
            smsHttpCode = 500
            fakeNowMs += 20_000L
            val helpCard = TalkMateExtendedCatalog.helpCards.first { it.id == "help_me" }
            viewModel.onHelpCardTapped(helpCard)
            awaitCondition {
                fakeBuzzer.sentCommands.size == 4 &&
                    viewModel.uiState.value.session.autoSmsBanner?.status == AutoSmsBannerStatus.FAILED
            }
            assertEquals("help_me", fakeBuzzer.sentCommands.last().symbolId)
            assertEquals(BuzzerAlertPattern.URGENT_BEACON, fakeBuzzer.sentCommands.last().pattern)

            // 6. Independence: Buzzer write fails -> Voice + SMS still work AND Child Mode does NOT emit autoBuzzerBanner
            ttsShouldThrow = false
            smsHttpCode = 200
            viewModel.dismissAutoBuzzerBanner()
            fakeBuzzer.nextAlertShouldSucceed = false
            fakeNowMs += 20_000L
            val waterCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_water" }
            viewModel.onNeedCardTapped(waterCard)
            awaitCondition {
                fakeBuzzer.sentCommands.size == 5 &&
                    smsRequestsCount == 4 &&
                    viewModel.uiState.value.session.autoSmsBanner?.status == AutoSmsBannerStatus.SENT &&
                    viewModel.uiState.value.buzzerAlertLogs.first().status == "FAILED"
            }
            assertEquals(4, spokenPhrases.size)
            assertNull(viewModel.uiState.value.session.autoBuzzerBanner)

            // 7. Quiet hours suppresses symbol buzzer tap, while manual test still works
            fakeBuzzer.nextAlertShouldSucceed = true
            viewModel.updateParentSettings {
                it.copy(buzzerQuietHoursEnabled = true, buzzerQuietStartMinutes = 22 * 60, buzzerQuietEndMinutes = 7 * 60)
            }
            awaitCondition { viewModel.uiState.value.settings.buzzerQuietHoursEnabled }
            currentMinuteOfDay = 23 * 60
            fakeNowMs += 20_000L
            viewModel.onNeedCardTapped(waterCard)
            awaitCondition { viewModel.uiState.value.buzzerAlertLogs.first().status == "QUIET_HOURS" }
            assertEquals(5, fakeBuzzer.sentCommands.size) // Not incremented during quiet hours
            assertEquals(5, spokenPhrases.size) // Speech still runs during quiet hours!

            // 8. Disconnect and reconnectLastBuzzer
            viewModel.disconnectBuzzer()
            awaitCondition { viewModel.uiState.value.buzzerConnectionState.status == BuzzerConnectionStatus.DISCONNECTED }
            viewModel.reconnectLastBuzzer()
            awaitCondition { viewModel.uiState.value.buzzerConnectionState.status == BuzzerConnectionStatus.CONNECTED }
            assertEquals("AA:BB:CC:11:22:33", fakeBuzzer.lastReconnectedAddress)

            // 9. Category/Symbol selective rule + Pattern override
            currentMinuteOfDay = 12 * 60
            viewModel.toggleCategoryBuzzer(ChildSymbolCategory.FOOD_DRINKS.key, false)
            awaitCondition { !viewModel.uiState.value.settings.buzzerAllSymbolsEnabled && !viewModel.uiState.value.isCategoryBuzzerEnabled(ChildSymbolCategory.FOOD_DRINKS.key) }
            val preCount = fakeBuzzer.sentCommands.size
            viewModel.onNeedCardTapped(waterCard)
            advanceUntilIdle()
            assertEquals(preCount, fakeBuzzer.sentCommands.size) // Suppressed because FOOD_DRINKS disabled

            val happyFeeling = TalkMateExtendedCatalog.feelingsCards.first { it.id == "feel_happy" }
            val happyConfigurable = viewModel.uiState.value.configurableSmsSymbols().first { it.symbolId == "feel_happy" }
            viewModel.updateSymbolBuzzerPattern(happyConfigurable, BuzzerAlertPattern.DOUBLE_CHIME.key)
            awaitCondition { viewModel.uiState.value.resolvedSymbolBuzzerPattern("feel_happy") == BuzzerAlertPattern.DOUBLE_CHIME }
            viewModel.onFeelingSelected(happyFeeling)
            awaitCondition { fakeBuzzer.sentCommands.size == preCount + 1 }
            assertEquals(BuzzerAlertPattern.DOUBLE_CHIME, fakeBuzzer.sentCommands.last().pattern)

            collectJob.cancel()
        } finally {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Dispatchers.resetMain()
        }
    }
}
