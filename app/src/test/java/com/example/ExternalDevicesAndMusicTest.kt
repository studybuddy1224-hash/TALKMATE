package com.example

import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.bluetooth.BluetoothTransportType
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerCommandRequest
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerDeviceCapabilities
import com.example.bluetooth.BuzzerDispatchResult
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.DiscoveredBleDevice
import com.example.bluetooth.Esp32CommandPayload
import com.example.bluetooth.Esp32CommandType
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.SavedExternalDeviceEntity
import com.example.data.local.TalkMateDatabase
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.TalkMateCatalog
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.devices.AudioDeviceSnapshot
import com.example.devices.DiscoveredExternalCandidate
import com.example.devices.ExternalDeviceCategory
import com.example.devices.ExternalDeviceMerger
import com.example.devices.ExternalDeviceMonitor
import com.example.music.CalmAudioWavGenerator
import com.example.music.ImportedAudioMetadata
import com.example.music.MusicPlaybackQueueHelper
import com.example.music.MusicPlayerState
import com.example.music.MusicRepeatMode
import com.example.music.TalkMateMusicController
import com.example.speech.TalkMateTtsManager
import com.example.ui.theme.AnimationIntensity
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
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExternalDevicesAndMusicTest {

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

    private class FakeBleController : BuzzerBleController {
        private val _state = MutableStateFlow(BuzzerConnectionState())
        override val state: StateFlow<BuzzerConnectionState> = _state
        val sentEsp32Payloads = mutableListOf<Esp32CommandPayload>()

        override fun requiredPermissions(): Array<String> = emptyArray()
        override fun refreshEnvironmentStatus() {}
        override fun startScan() {}
        override fun stopScan() {}
        override fun pairDevice(address: String) {}
        override fun connect(address: String, displayNameHint: String) {
            _state.value = BuzzerConnectionState(
                status = BuzzerConnectionStatus.CONNECTED,
                deviceName = displayNameHint.ifBlank { "TalkMate_ESP32" },
                deviceAddress = address,
                protocolType = BuzzerProtocolType.TALKMATE_ESP32,
                capabilities = BuzzerDeviceCapabilities(
                    supportsLeds = true,
                    supportsPatterns = true,
                    supportsAckNotifications = true,
                    supportsStatusMonitoring = true
                ),
                lastConnectedAtMs = 1_000_000L,
                statusDetail = "Connected"
            )
        }
        override fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long) {
            connect(savedAddress, savedName)
        }
        override fun disconnect() {
            _state.value = BuzzerConnectionState(status = BuzzerConnectionStatus.DISCONNECTED)
        }
        override fun refreshBatteryLevel() {}
        override fun refreshSignalStrength() {}
        override suspend fun sendBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult =
            sendEsp32Command(
                Esp32CommandPayload(
                    type = request.commandType,
                    symbolId = request.symbolId,
                    led = request.ledColor,
                    buzzer = request.buzzerActive,
                    pattern = request.pattern,
                    volumePercent = request.volumePercent,
                    durationMs = request.durationMs,
                    sosPriority = request.sosPriority,
                    commandId = request.commandId
                )
            )

        override suspend fun sendEsp32Command(payload: Esp32CommandPayload): BuzzerDispatchResult {
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED) {
                return BuzzerDispatchResult(false, "Disconnected")
            }
            sentEsp32Payloads += payload
            return BuzzerDispatchResult(true, "ESP32 OK", BuzzerProtocolType.TALKMATE_ESP32, payload.commandId)
        }
        override suspend fun testLed(color: HardwareLedColor, durationMs: Int): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.TEST_LED, led = color, durationMs = durationMs))
        override suspend fun testAllHardware(pattern: BuzzerAlertPattern, volumePercent: Int, durationMs: Int): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.TEST_ALL, led = HardwareLedColor.ALL, buzzer = true, pattern = pattern, volumePercent = volumePercent, durationMs = durationMs))
        override suspend fun stopHardwareBuzzer(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.STOP_BUZZER))
        override suspend fun allHardwareOff(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.ALL_OFF))
        override suspend fun requestHardwareStatus(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.GET_STATUS))
        override suspend fun pingHardware(): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.PING))
        override suspend fun sendConfiguration(quietMode: Boolean, buzzerEnabled: Boolean, ledMask: Int?): BuzzerDispatchResult =
            sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.SET_CONFIGURATION, configQuietMode = quietMode, configBuzzerEnabled = buzzerEnabled, configLedMask = ledMask))
        override fun onPermissionsResult(granted: Boolean) {}
        override fun release() {}
    }

    private class FakeMonitor : ExternalDeviceMonitor {
        override val audioOutputs = MutableStateFlow(
            listOf(
                AudioDeviceSnapshot(
                    id = "audio_1",
                    name = "Studio BT Headphones",
                    routeTypeLabel = "Bluetooth Audio",
                    isBluetoothAudio = true,
                    isActiveRoute = true
                )
            )
        )
        override val bondedExtras = MutableStateFlow(
            listOf(
                DiscoveredExternalCandidate(
                    address = "AA:BB:CC:DD:EE:02",
                    name = "Adaptive Switch Controller",
                    primaryCategory = ExternalDeviceCategory.ACCESSIBILITY,
                    categories = setOf(
                        ExternalDeviceCategory.BLUETOOTH,
                        ExternalDeviceCategory.ACCESSIBILITY
                    ),
                    protocolLabel = "Bluetooth HID",
                    isBonded = true
                )
            )
        )
        override fun refresh() {}
        override fun release() {}
    }

    private class FakeMusicController(private val dir: File) : TalkMateMusicController {
        private val _state = MutableStateFlow(MusicPlayerState())
        override val state: StateFlow<MusicPlayerState> = _state
        val seedFinishedLatch = CountDownLatch(1)

        override fun ensureSeedFilesPrepared() {
            try {
                dir.mkdirs()
                CalmAudioWavGenerator.ensureWavFilesGenerated(dir)
            } finally {
                seedFinishedLatch.countDown()
            }
        }
        override fun bundledAudioDirectoryPath(): String = dir.absolutePath
        override fun playTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity>) {
            _state.value = _state.value.copy(
                currentTrack = track,
                isPlaying = true,
                durationMs = track.durationMs,
                positionMs = 0L
            )
        }
        override fun togglePlayPause() {
            _state.value = _state.value.copy(isPlaying = !_state.value.isPlaying)
        }
        override fun pause() {
            _state.value = _state.value.copy(isPlaying = false)
        }
        override fun stop() {
            _state.value = _state.value.copy(isPlaying = false, positionMs = 0L)
        }
        override fun playNext() {}
        override fun playPrevious() {}
        override fun seekTo(positionMs: Long) {
            _state.value = _state.value.copy(positionMs = positionMs)
        }
        override fun setVolume(volume: Float) {
            _state.value = _state.value.copy(volume = volume.coerceIn(0f, 1f))
        }
        override fun setRepeatMode(mode: MusicRepeatMode) {
            _state.value = _state.value.copy(repeatMode = mode)
        }
        override fun setShuffleEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(shuffleEnabled = enabled)
        }
        override fun setSleepTimer(minutes: Int) {
            _state.value = _state.value.copy(
                sleepTimerMinutes = minutes,
                sleepTimerRemainingSec = minutes * 60
            )
        }
        override fun setBackgroundPlayback(enabled: Boolean) {
            _state.value = _state.value.copy(backgroundPlaybackEnabled = enabled)
        }
        override fun updateQueue(queue: List<MusicTrackEntity>) {}
        override fun extractImportedAudioMetadata(uri: Uri): ImportedAudioMetadata? = null
        override fun release() {}
    }

    @Test
    fun `esp32 pinout alignment matches active buzzer D25 and yellow LED D33`() {
        assertEquals(33, HardwareLedColor.YELLOW.defaultGpioPin)
        assertTrue(HardwareLedColor.YELLOW.boardPinLabel.contains("D33"))
        assertEquals(26, HardwareLedColor.GREEN.defaultGpioPin)
        assertEquals(27, HardwareLedColor.BLUE.defaultGpioPin)
        assertEquals(14, HardwareLedColor.RED.defaultGpioPin)
        assertTrue(HardwareLedColor.ALL.boardPinLabel.contains("D33"))
    }

    @Test
    fun `external device merger categorizes real devices honestly without fabricating telemetry`() {
        val bleState = BuzzerConnectionState(
            status = BuzzerConnectionStatus.CONNECTED,
            deviceName = "TalkMate_ESP32",
            deviceAddress = "11:22:33:44:55:66",
            protocolType = BuzzerProtocolType.TALKMATE_ESP32,
            batteryPercent = null,
            rssiDbm = null,
            lastConnectedAtMs = 500_000L
        )
        val merged = ExternalDeviceMerger.mergeDevices(
            bleState = bleState,
            bondedExtras = listOf(
                DiscoveredExternalCandidate(
                    address = "AA:BB:CC:DD:EE:02",
                    name = "Adaptive Switch",
                    primaryCategory = ExternalDeviceCategory.ACCESSIBILITY,
                    categories = setOf(ExternalDeviceCategory.BLUETOOTH, ExternalDeviceCategory.ACCESSIBILITY),
                    protocolLabel = "Bluetooth HID",
                    isBonded = true
                )
            ),
            audioOutputs = listOf(
                AudioDeviceSnapshot(
                    id = "audio_7",
                    name = "USB DAC Speaker",
                    routeTypeLabel = "USB Audio",
                    isWiredOrUsb = true,
                    isActiveRoute = false
                )
            ),
            savedDevices = listOf(
                SavedExternalDeviceEntity(
                    address = "99:88:77:66:55:44",
                    name = "Spare ESP32 Unit",
                    categoryKey = ExternalDeviceCategory.ESP32_IOT.key,
                    lastConnectedAt = 250_000L
                )
            ),
            preferredTargetAddress = "11:22:33:44:55:66"
        )

        val esp = merged.firstOrNull { it.address == "11:22:33:44:55:66" }
        assertNotNull(esp)
        assertTrue(esp!!.isEsp32Capable)
        assertTrue(esp.isPreferredTarget)
        assertNull(esp.batteryPercent)
        assertNull(esp.rssiDbm)
        assertTrue(ExternalDeviceCategory.RECENTLY_CONNECTED in esp.categories)

        assertTrue(merged.any { ExternalDeviceCategory.ACCESSIBILITY in it.categories })
        assertTrue(merged.any { ExternalDeviceCategory.AUDIO in it.categories })
        assertTrue(merged.any { it.address == "99:88:77:66:55:44" && ExternalDeviceCategory.RECENTLY_CONNECTED in it.categories })
    }

    @Test
    fun `external device merger deduplicates case-variant macs and preserves classic spp esp32`() {
        val bleState = BuzzerConnectionState(
            status = BuzzerConnectionStatus.DISCONNECTED,
            discoveredDevices = listOf(
                DiscoveredBleDevice(
                    name = "TalkMate-ESP32",
                    address = "aa:bb:cc:11:22:33",
                    rssi = 0,
                    isBonded = true,
                    hasCompatibleServiceHint = true,
                    transportType = BluetoothTransportType.CLASSIC_SPP,
                    supportsSpp = true
                )
            )
        )
        val merged = ExternalDeviceMerger.mergeDevices(
            bleState = bleState,
            bondedExtras = listOf(
                DiscoveredExternalCandidate(
                    address = "AA:BB:CC:11:22:33",
                    name = "TalkMate-ESP32",
                    primaryCategory = ExternalDeviceCategory.ESP32_IOT,
                    categories = setOf(ExternalDeviceCategory.BLUETOOTH, ExternalDeviceCategory.ESP32_IOT),
                    protocolLabel = "Bluetooth Classic SPP (RFCOMM)",
                    isBonded = true,
                    isEsp32Capable = true,
                    supportsClassicSpp = true,
                    transportType = BluetoothTransportType.CLASSIC_SPP
                )
            ),
            audioOutputs = emptyList(),
            savedDevices = listOf(
                SavedExternalDeviceEntity(
                    address = "AA:bb:CC:11:22:33",
                    name = "TalkMate-ESP32",
                    categoryKey = ExternalDeviceCategory.ESP32_IOT.key,
                    protocolHint = BuzzerProtocolType.CLASSIC_SPP.label,
                    lastConnectedAt = 123_456L
                )
            ),
            preferredTargetAddress = "AA:BB:CC:11:22:33"
        )

        val espCards = merged.filter { it.address == "AA:BB:CC:11:22:33" }
        assertEquals(1, espCards.size)
        val card = espCards.first()
        assertTrue(card.isEsp32Capable)
        assertTrue(card.supportsConnectDisconnect)
        assertEquals(BluetoothTransportType.CLASSIC_SPP, card.transportType)
        assertEquals(BuzzerProtocolType.CLASSIC_SPP.label, card.protocolLabel)
        assertNull(card.rssiDbm)
        assertTrue(ExternalDeviceCategory.ESP32_IOT in card.categories)
    }

    @Test
    fun `calm audio wav generator produces valid RIFF WAVE PCM headers`() {
        val dir = File(context.cacheDir, "wav_test_${System.nanoTime()}")
        dir.mkdirs()
        try {
            CalmAudioWavGenerator.ensureWavFilesGenerated(dir)
            val tracks = CalmAudioWavGenerator.bundledTrackEntities(dir)
            assertEquals(6, tracks.size)
            val firstFile = File(tracks.first().uriOrPath)
            assertTrue(firstFile.exists())
            val bytes = firstFile.readBytes()
            assertTrue(bytes.size > 44)
            assertEquals("RIFF", String(bytes.copyOfRange(0, 4)))
            assertEquals("WAVE", String(bytes.copyOfRange(8, 12)))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `music queue helper handles repeat OFF ONE ALL shuffle and formatting`() {
        assertEquals("0:18", MusicPlaybackQueueHelper.formatDurationMmSs(18_000L))
        assertEquals("1:05", MusicPlaybackQueueHelper.formatDurationMmSs(65_000L))

        // Repeat OFF ends at tail on autoCompleted
        assertNull(MusicPlaybackQueueHelper.nextTrackIndex(2, 3, MusicRepeatMode.OFF, false, autoCompleted = true))
        // Repeat ALL wraps to 0
        assertEquals(0, MusicPlaybackQueueHelper.nextTrackIndex(2, 3, MusicRepeatMode.ALL, false, autoCompleted = true))
        // Repeat ONE keeps index on autoCompleted
        assertEquals(1, MusicPlaybackQueueHelper.nextTrackIndex(1, 3, MusicRepeatMode.ONE, false, autoCompleted = true))
        // Shuffle avoids repeating current when size > 1
        assertEquals(2, MusicPlaybackQueueHelper.nextTrackIndex(1, 3, MusicRepeatMode.ALL, shuffleEnabled = true, autoCompleted = true) { 1 })
        // Previous wraps cleanly
        assertEquals(2, MusicPlaybackQueueHelper.previousTrackIndex(0, 3))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `symbol target routing music controls and animation intensity persist via viewmodel`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        val audioDir = File(context.cacheDir, "vm_audio_${System.nanoTime()}")
        audioDir.mkdirs()
        val bleController = FakeBleController()
        val monitor = FakeMonitor()
        val musicController = FakeMusicController(audioDir)
        val ttsManager = TalkMateTtsManager(context)

        suspend fun awaitCondition(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
            val deadline = System.currentTimeMillis() + timeoutMs
            while (!condition() && System.currentTimeMillis() < deadline) {
                advanceUntilIdle()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (!condition()) Thread.sleep(10)
            }
            advanceUntilIdle()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertTrue("Timed out waiting for async ViewModel/Room state", condition())
        }

        try {
            repository.ensureDefaultsSeeded()
            val vm = TalkMateViewModel(
                repository = repository,
                ttsManager = ttsManager,
                smsBackendClient = SmsBackendClient(),
                buzzerController = bleController,
                externalDeviceMonitor = monitor,
                musicController = musicController
            )
            val collectJob = launch { vm.uiState.collect { } }
            awaitCondition {
                vm.uiState.value.musicTracks.size == 6 &&
                    vm.uiState.value.symbolBuzzerRules.isNotEmpty()
            }

            // Verify AnimationIntensity persistence
            assertEquals(AnimationIntensity.CINEMATIC, AnimationIntensity.fromKey(vm.uiState.value.settings.animationIntensity))
            vm.updateParentSettings { it.copy(animationIntensity = AnimationIntensity.SUBTLE.key) }
            awaitCondition {
                vm.uiState.value.settings.animationIntensity == AnimationIntensity.SUBTLE.key
            }
            assertEquals(AnimationIntensity.SUBTLE.key, vm.uiState.value.settings.animationIntensity)

            // Verify Music seeding, favorite, sleep timer, playlist CRUD
            val firstTrack = vm.uiState.value.musicTracks.first()
            vm.playMusicTrack(firstTrack, vm.uiState.value.musicTracks)
            vm.toggleMusicFavorite(firstTrack)
            vm.setMusicSleepTimer(20)
            vm.saveMusicPlaylist(MusicPlaylistEntity(name = "Bedtime Calm", trackIdsCsv = firstTrack.id))
            awaitCondition {
                vm.uiState.value.musicPlayerState.isPlaying &&
                    vm.uiState.value.musicPlayerState.sleepTimerMinutes == 20 &&
                    vm.uiState.value.musicTracks.firstOrNull { it.id == firstTrack.id }?.isFavorite == true &&
                    vm.uiState.value.musicPlaylists.any { it.name == "Bedtime Calm" }
            }

            // Verify target-device routing: connect ESP32 at addr A, then set target to addr B -> logs SKIPPED_OTHER_TARGET
            vm.connectBuzzerDevice("11:22:33:44:55:66", "TalkMate_ESP32")
            awaitCondition {
                vm.uiState.value.buzzerConnectionState.status == BuzzerConnectionStatus.CONNECTED
            }
            val hungryCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_hungry" }
            val hungrySymbol = ConfigurableSmsSymbol(
                symbolId = hungryCard.id,
                label = hungryCard.label.en,
                categoryKey = ChildSymbolCategory.NEEDS_WANTS.key,
                categoryTitle = "Needs & Wants",
                spokenEn = hungryCard.spokenText.en,
                defaultEnabled = true
            )
            vm.updateSymbolTargetDevice(hungrySymbol, "AA:BB:CC:DD:EE:99")
            awaitCondition {
                vm.uiState.value.resolvedSymbolTargetAddress("need_hungry") == "AA:BB:CC:DD:EE:99"
            }
            vm.onNeedCardTapped(hungryCard)
            awaitCondition {
                vm.uiState.value.buzzerAlertLogs.any { it.status == "SKIPPED_OTHER_TARGET" }
            }
            assertEquals(0, bleController.sentEsp32Payloads.count { it.type == Esp32CommandType.ALERT })

            // Clear target override -> triggers connected ESP32!
            vm.updateSymbolTargetDevice(hungrySymbol, "")
            awaitCondition {
                vm.uiState.value.resolvedSymbolTargetAddress("need_hungry").isBlank()
            }
            vm.onNeedCardTapped(hungryCard)
            awaitCondition {
                bleController.sentEsp32Payloads.count { it.type == Esp32CommandType.ALERT } == 1 &&
                    vm.uiState.value.buzzerAlertLogs.any { it.status == "TRIGGERED" }
            }
            assertEquals(1, bleController.sentEsp32Payloads.count { it.type == Esp32CommandType.ALERT })

            collectJob.cancel()
        } finally {
            musicController.seedFinishedLatch.await(3, TimeUnit.SECONDS)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            ttsManager.shutdown()
            audioDir.deleteRecursively()
            Dispatchers.resetMain()
        }
    }
}
