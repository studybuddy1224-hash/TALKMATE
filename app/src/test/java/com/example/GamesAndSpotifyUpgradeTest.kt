package com.example

import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerCommandRequest
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerDispatchResult
import com.example.bluetooth.Esp32CommandPayload
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.SpotifyLinkEntity
import com.example.data.local.TalkMateDatabase
import com.example.data.model.CommunicationCardItem
import com.example.data.model.PokiGameCatalog
import com.example.data.model.PokiGameCategory
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.devices.AudioDeviceSnapshot
import com.example.devices.DiscoveredExternalCandidate
import com.example.devices.ExternalDeviceMonitor
import com.example.music.CalmAudioWavGenerator
import com.example.music.ImportedAudioMetadata
import com.example.music.MusicPlayerState
import com.example.music.MusicRepeatMode
import com.example.music.SpotifyLinkHelper
import com.example.music.SpotifySectionCategory
import com.example.music.TalkMateMusicController
import com.example.speech.TalkMateTtsManager
import com.example.ui.screens.child.ChildDashboardScreen
import com.example.ui.screens.games.GamesScreen
import com.example.ui.screens.music.ChildMusicPlayerView
import com.example.ui.screens.music.MusicCentreScreen
import com.example.ui.theme.TalkMateTheme
import com.example.ui.viewmodel.TalkMateUiState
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
import org.junit.Rule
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
class GamesAndSpotifyUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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

    private class NoOpBleController : BuzzerBleController {
        override val state: StateFlow<BuzzerConnectionState> = MutableStateFlow(BuzzerConnectionState())
        override fun requiredPermissions(): Array<String> = emptyArray()
        override fun refreshEnvironmentStatus() {}
        override fun startScan() {}
        override fun stopScan() {}
        override fun pairDevice(address: String) {}
        override fun connect(address: String, displayNameHint: String) {}
        override fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long) {}
        override fun disconnect() {}
        override fun refreshBatteryLevel() {}
        override fun refreshSignalStrength() {}
        override suspend fun sendBuzzerAlert(request: BuzzerCommandRequest) = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun sendEsp32Command(payload: Esp32CommandPayload) = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun testLed(color: HardwareLedColor, durationMs: Int) = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun testAllHardware(pattern: BuzzerAlertPattern, volumePercent: Int, durationMs: Int) = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun stopHardwareBuzzer() = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun allHardwareOff() = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun requestHardwareStatus() = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun pingHardware() = BuzzerDispatchResult(false, "Disconnected")
        override suspend fun sendConfiguration(quietMode: Boolean, buzzerEnabled: Boolean, ledMask: Int?) = BuzzerDispatchResult(false, "Disconnected")
        override fun onPermissionsResult(granted: Boolean) {}
        override fun release() {}
    }

    private class NoOpMonitor : ExternalDeviceMonitor {
        override val audioOutputs: StateFlow<List<AudioDeviceSnapshot>> = MutableStateFlow(emptyList())
        override val bondedExtras: StateFlow<List<DiscoveredExternalCandidate>> = MutableStateFlow(emptyList())
        override fun refresh() {}
        override fun release() {}
    }

    @Test
    fun `pokiGameCatalog enforces safe Poki HTTPS domains and filters categories and favorites`() {
        assertTrue(PokiGameCatalog.isAllowedPokiUrl("https://poki.com/en/g/bubble-shooter"))
        assertTrue(PokiGameCatalog.isAllowedPokiUrl("https://games.poki.com/123/play"))
        assertTrue(PokiGameCatalog.isAllowedPokiUrl("https://a.poki-cdn.com/game/index.html"))

        assertFalse(PokiGameCatalog.isAllowedPokiUrl("http://poki.com/en/g/bubble-shooter"))
        assertFalse(PokiGameCatalog.isAllowedPokiUrl("https://evil.example.com/poki.com"))
        assertFalse(PokiGameCatalog.isAllowedPokiUrl("javascript:alert(1)"))
        assertFalse(PokiGameCatalog.isAllowedPokiUrl("file:///android_asset/index.html"))

        val puzzleGames = PokiGameCatalog.filterGames(
            query = "",
            category = PokiGameCategory.PUZZLE,
            favoriteIds = emptySet()
        )
        assertTrue(puzzleGames.isNotEmpty())
        assertTrue(puzzleGames.all { it.category == PokiGameCategory.PUZZLE })

        val favGames = PokiGameCatalog.filterGames(
            query = "",
            category = PokiGameCategory.FAVORITES,
            favoriteIds = setOf("poki_2048")
        )
        assertEquals(listOf("poki_2048"), favGames.map { it.id })

        val searchGames = PokiGameCatalog.filterGames(
            query = "piano",
            category = PokiGameCategory.ALL,
            favoriteIds = emptySet()
        )
        assertEquals(listOf("poki_piano_tiles"), searchGames.map { it.id })
    }

    @Test
    fun `spotifyLinkHelper validates and normalizes HTTPS URLs and Spotify URIs`() {
        val playlistParsed = SpotifyLinkHelper.parseAndValidate(
            "https://open.spotify.com/playlist/37i9dQZF1DX3Ogo9pFvBkY?si=abc123"
        )
        assertNotNull(playlistParsed)
        assertEquals("https://open.spotify.com/playlist/37i9dQZF1DX3Ogo9pFvBkY", playlistParsed?.canonicalUrl)
        assertTrue(playlistParsed?.embedUrl.orEmpty().startsWith("https://open.spotify.com/embed/playlist/37i9dQZF1DX3Ogo9pFvBkY"))

        val intlTrackParsed = SpotifyLinkHelper.parseAndValidate(
            "https://open.spotify.com/intl-en/track/4uLU6hMCjMI75M1A2tKUQC"
        )
        assertNotNull(intlTrackParsed)
        assertEquals("https://open.spotify.com/track/4uLU6hMCjMI75M1A2tKUQC", intlTrackParsed?.canonicalUrl)
        assertTrue(intlTrackParsed?.embedUrl.orEmpty().startsWith("https://open.spotify.com/embed/track/4uLU6hMCjMI75M1A2tKUQC"))

        val uriParsed = SpotifyLinkHelper.parseAndValidate("spotify:album:1ATL5GLyefJaxhQzSPVrLX")
        assertNotNull(uriParsed)
        assertEquals("https://open.spotify.com/album/1ATL5GLyefJaxhQzSPVrLX", uriParsed?.canonicalUrl)
        assertTrue(uriParsed?.embedUrl.orEmpty().startsWith("https://open.spotify.com/embed/album/1ATL5GLyefJaxhQzSPVrLX"))

        assertNull(SpotifyLinkHelper.parseAndValidate("http://open.spotify.com/track/123"))
        assertNull(SpotifyLinkHelper.parseAndValidate("https://evil.example.com/playlist/123"))
        assertNull(SpotifyLinkHelper.parseAndValidate("not a url"))
    }

    @Test
    fun `gamesScreen filters games, plays in safe WebView, and asks confirmation before exit`() {
        val toggledFavorites = mutableListOf<String>()
        val uiState = TalkMateUiState(
            settings = ParentSettingsEntity(
                childGamesEnabled = true,
                favoriteGameIdsCsv = "poki_2048"
            )
        )

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                GamesScreen(
                    uiState = uiState,
                    onBack = {},
                    onOpenParentMode = {},
                    onTriggerSos = {},
                    onSelectLanguage = {},
                    onQuickResponse = {},
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {},
                    onToggleFavoriteGame = { toggledFavorites += it },
                    onShowFeedback = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("games_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("games_list")
            .performScrollToNode(hasTestTag("games_category_row"))
        composeTestRule.onNodeWithTag("games_category_row")
            .performScrollToNode(hasTestTag("games_cat_favorites"))
        composeTestRule.onNodeWithTag("games_cat_favorites").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("games_list")
            .performScrollToNode(hasTestTag("game_card_poki_2048"))
        composeTestRule.onNodeWithTag("game_card_poki_2048").assertIsDisplayed()
        composeTestRule.onNodeWithTag("game_card_poki_cut_the_rope").assertDoesNotExist()

        composeTestRule.onNodeWithTag("game_fav_poki_2048").performClick()
        composeTestRule.waitForIdle()
        assertEquals(listOf("poki_2048"), toggledFavorites)

        composeTestRule.onNodeWithTag("game_play_poki_2048").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("poki_webview_player").assertIsDisplayed()

        composeTestRule.onNodeWithTag("poki_back_to_talkmate_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("poki_exit_confirm_dialog").assertIsDisplayed()

        composeTestRule.onNodeWithTag("poki_confirm_exit_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("poki_webview_player").assertDoesNotExist()
    }

    @Test
    fun `gamesScreen displays locked message when disabled by parent`() {
        val uiState = TalkMateUiState(
            settings = ParentSettingsEntity(childGamesEnabled = false)
        )

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                GamesScreen(
                    uiState = uiState,
                    onBack = {},
                    onOpenParentMode = {},
                    onTriggerSos = {},
                    onSelectLanguage = {},
                    onQuickResponse = {},
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {},
                    onToggleFavoriteGame = {},
                    onShowFeedback = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("games_disabled_notice").assertIsDisplayed()
        composeTestRule.onNodeWithTag("games_locked_back_button").assertIsDisplayed()
    }

    @Test
    fun `childMusicPlayerView preserves offline tracks and filters Spotify recently played truthfully`() {
        val offlineTrack = MusicTrackEntity(
            id = "calm_rain",
            title = "Gentle Rain",
            artist = "TalkMate Calm",
            categoryKey = "CALM",
            sourceType = "BUNDLED_WAV",
            uriOrPath = "calm_rain.wav",
            durationMs = 45_000L
        )
        val unplayedSpotify = SpotifyLinkEntity(
            id = "spot_1",
            title = "Soft Piano Calm",
            subtitle = "Curated ambient keys",
            categoryKey = SpotifySectionCategory.CALM.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DX4sWSpwq3LiO",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DX4sWSpwq3LiO",
            lastPlayedAt = 0L
        )
        var markedPlayedId: String? = null

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ChildMusicPlayerView(
                    tracks = listOf(offlineTrack),
                    playerState = MusicPlayerState(currentTrack = offlineTrack),
                    onPlayTrack = { _, _ -> },
                    onTogglePlayPause = {},
                    onNext = {},
                    onPrevious = {},
                    onSetVolume = {},
                    onSetSleepTimer = {},
                    onToggleFavorite = {},
                    spotifyEnabled = true,
                    spotifyLinks = listOf(unplayedSpotify),
                    onToggleSpotifyFavorite = {},
                    onMarkSpotifyPlayed = { markedPlayedId = it.id }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("child_music_list")
            .performScrollToNode(hasTestTag("child_music_card_calm_rain"))
        composeTestRule.onNodeWithTag("child_music_card_calm_rain").assertIsDisplayed()

        composeTestRule.onNodeWithTag("child_music_list")
            .performScrollToNode(hasTestTag("spotify_music_section"))
        composeTestRule.onNodeWithTag("spotify_music_section").assertIsDisplayed()

        composeTestRule.onNodeWithTag("spotify_category_row")
            .performScrollToNode(hasTestTag("spotify_cat_recent"))
        composeTestRule.onNodeWithTag("spotify_cat_recent").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("spotify_empty_category_notice").assertIsDisplayed()

        composeTestRule.onNodeWithTag("spotify_category_row")
            .performScrollToNode(hasTestTag("spotify_cat_approved"))
        composeTestRule.onNodeWithTag("spotify_cat_approved").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("spotify_play_spot_1").performClick()
        composeTestRule.waitForIdle()

        assertEquals("spot_1", markedPlayedId)
        composeTestRule.onNodeWithTag("spotify_embed_player_card").assertIsDisplayed()
    }

    @Test
    fun `parent MusicCentreScreen validates custom Spotify URL in add dialog`() {
        var addedTitle = ""
        val uiState = TalkMateUiState(
            settings = ParentSettingsEntity(spotifyEnabled = true),
            spotifyLinks = SpotifyLinkHelper.defaultSpotifySeeds
        )

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                MusicCentreScreen(
                    uiState = uiState,
                    isChildOnlyMode = false,
                    onPlayTrack = { _, _ -> },
                    onTogglePlayPause = {},
                    onNextTrack = {},
                    onPreviousTrack = {},
                    onSeekTo = {},
                    onSetVolume = {},
                    onCycleRepeat = {},
                    onToggleShuffle = {},
                    onSetSleepTimer = {},
                    onSetBackgroundPlayback = {},
                    onToggleFavorite = {},
                    onImportAudioUris = {},
                    onRemoveImportedTrack = {},
                    onSavePlaylist = {},
                    onDeletePlaylist = {},
                    onAddTrackToPlaylist = { _, _ -> },
                    onRemoveTrackFromPlaylist = { _, _ -> },
                    onUpdateSettings = {},
                    onAddApprovedSpotifyLink = { title, _, rawUrl, _ ->
                        val parsed = SpotifyLinkHelper.parseAndValidate(rawUrl)
                        if (parsed != null) {
                            addedTitle = title
                            true
                        } else {
                            false
                        }
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("music_centre_list")
            .performScrollToNode(hasTestTag("spotify_music_section"))
        composeTestRule.onNodeWithTag("parent_add_spotify_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("parent_add_spotify_dialog").assertIsDisplayed()

        composeTestRule.onNodeWithTag("spotify_add_title_input").performTextInput("Focus Lullaby")
        composeTestRule.onNodeWithTag("spotify_add_url_input").performTextInput("https://evil.example.com/bad")
        composeTestRule.onNodeWithTag("spotify_add_confirm_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("spotify_add_url_error").performScrollTo().assertIsDisplayed()
        assertEquals("", addedTitle)
    }

    @Test
    fun `childDashboardScreen shows Games and Music tiles when enabled and keeps speech tap immediate`() {
        var openedGames = false
        var openedMusic = false
        var tappedCard: CommunicationCardItem? = null

        val uiState = TalkMateUiState(
            settings = ParentSettingsEntity(
                childGamesEnabled = true,
                childMusicEnabled = true,
                recentSymbolIdsCsv = "need_water"
            )
        )

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ChildDashboardScreen(
                    uiState = uiState,
                    onBackToWelcome = {},
                    onOpenParentMode = {},
                    onTriggerSos = {},
                    onSelectLanguage = {},
                    onSelectContext = {},
                    onQuickResponse = {},
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onTalkyTapped = {},
                    onOpenNeeds = {},
                    onOpenFeelings = {},
                    onOpenSentenceBuilder = {},
                    onOpenDailyRoutine = {},
                    onOpenNeedHelp = {},
                    onOpenMyWorld = {},
                    onOpenMusicCentre = { openedMusic = true },
                    onOpenGames = { openedGames = true },
                    onOpenCategory = {},
                    onContextCardTapped = {},
                    onRecentCardTapped = { tappedCard = it },
                    onInspectChangeAlert = {},
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("recent_symbol_card_need_water").performClick()
        assertEquals("need_water", tappedCard?.id)

        composeTestRule.onNodeWithTag("child_dashboard_list")
            .performScrollToNode(hasTestTag("child_open_games"))
        composeTestRule.onNodeWithTag("child_open_games").assertIsDisplayed().performClick()
        assertTrue(openedGames)

        composeTestRule.onNodeWithTag("child_dashboard_list")
            .performScrollToNode(hasTestTag("child_open_music_centre"))
        composeTestRule.onNodeWithTag("child_open_music_centre").assertIsDisplayed().performClick()
        assertTrue(openedMusic)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `viewModel persists game favorites, child games toggle, and Spotify links in Room`() = runTest {
        val mainDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)

        val audioDir = File(context.cacheDir, "test_music_games_${System.nanoTime()}")
        val ttsManager = TalkMateTtsManager(context)
        val musicController = object : TalkMateMusicController {
            private val _state = MutableStateFlow(MusicPlayerState())
            override val state: StateFlow<MusicPlayerState> = _state
            val latch = CountDownLatch(1)
            override fun ensureSeedFilesPrepared() {
                try {
                    audioDir.mkdirs()
                    CalmAudioWavGenerator.ensureWavFilesGenerated(audioDir)
                } finally {
                    latch.countDown()
                }
            }
            override fun bundledAudioDirectoryPath(): String = audioDir.absolutePath
            override fun playTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity>) {}
            override fun togglePlayPause() {}
            override fun pause() {}
            override fun stop() {}
            override fun playNext() {}
            override fun playPrevious() {}
            override fun seekTo(positionMs: Long) {}
            override fun setVolume(volume: Float) {}
            override fun setRepeatMode(mode: MusicRepeatMode) {}
            override fun setShuffleEnabled(enabled: Boolean) {}
            override fun setSleepTimer(minutes: Int) {}
            override fun setBackgroundPlayback(enabled: Boolean) {}
            override fun updateQueue(queue: List<MusicTrackEntity>) {}
            override fun extractImportedAudioMetadata(uri: Uri): ImportedAudioMetadata? = null
            override fun release() {}
        }

        fun awaitCondition(label: String, condition: () -> Boolean) {
            val deadline = System.currentTimeMillis() + 5_000L
            while (System.currentTimeMillis() < deadline && !condition()) {
                advanceUntilIdle()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (!condition()) Thread.sleep(10)
            }
            advanceUntilIdle()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertTrue("Timed out waiting for: $label", condition())
        }

        try {
            repository.ensureDefaultsSeeded()
            val vm = TalkMateViewModel(
                repository = repository,
                ttsManager = ttsManager,
                smsBackendClient = SmsBackendClient(),
                buzzerController = NoOpBleController(),
                externalDeviceMonitor = NoOpMonitor(),
                musicController = musicController
            )
            val collectJob = launch { vm.uiState.collect { } }

            awaitCondition("initial spotifyLinks seeded") {
                vm.uiState.value.spotifyLinks.isNotEmpty()
            }

            // 1. Toggle favorite game IDs & childGamesEnabled
            vm.toggleFavoriteGame("poki_2048")
            awaitCondition("favoriteGameIds updated") {
                "poki_2048" in vm.uiState.value.favoriteGameIds()
            }
            vm.updateParentSettings { it.copy(childGamesEnabled = false) }
            awaitCondition("childGamesEnabled set to false") {
                !vm.uiState.value.settings.childGamesEnabled
            }
            assertFalse(vm.uiState.value.settings.childGamesEnabled)

            // 2. Add invalid Spotify URL -> rejected
            assertFalse(
                vm.addApprovedSpotifyLink(
                    title = "Invalid Link",
                    subtitle = "Should fail",
                    rawUrl = "https://not-spotify.example.com/123",
                    categoryKey = SpotifySectionCategory.CALM.key
                )
            )

            // 3. Add valid Spotify URL -> persisted, favorited, marked played, and deleted
            assertTrue(
                vm.addApprovedSpotifyLink(
                    title = "Bedtime Ambient",
                    subtitle = "Gentle evening harp",
                    rawUrl = "https://open.spotify.com/playlist/37i9dQZF1DWYcDQ1hSjOpY",
                    categoryKey = SpotifySectionCategory.CALM.key
                )
            )
            awaitCondition("Bedtime Ambient persisted") {
                vm.uiState.value.spotifyLinks.any { it.title == "Bedtime Ambient" }
            }
            val added = vm.uiState.value.spotifyLinks.first { it.title == "Bedtime Ambient" }
            assertTrue(
                added.embedUrl.startsWith("https://open.spotify.com/embed/playlist/37i9dQZF1DWYcDQ1hSjOpY")
            )

            vm.toggleSpotifyFavorite(added)
            vm.markSpotifyPlayed(added)
            awaitCondition("favorite and lastPlayedAt persisted atomically") {
                val updated = vm.uiState.value.spotifyLinks.firstOrNull { it.id == added.id }
                updated?.isFavorite == true && (updated.lastPlayedAt > 0L)
            }

            vm.deleteSpotifyLink(added.id)
            awaitCondition("Bedtime Ambient deleted") {
                vm.uiState.value.spotifyLinks.none { it.id == added.id }
            }

            collectJob.cancel()
        } finally {
            musicController.latch.await(3, TimeUnit.SECONDS)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            ttsManager.shutdown()
            audioDir.deleteRecursively()
            Dispatchers.resetMain()
        }
    }
}
