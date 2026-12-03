package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.RoomSoundMonitorEngine
import com.example.bluetooth.AndroidBleBuzzerController
import com.example.data.firebase.TalkMateAuthRepository
import com.example.data.firebase.TalkMateFirestoreRepository
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.TalkMateDatabase
import com.example.data.remote.ElevenLabsClient
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.devices.AndroidExternalDeviceMonitor
import com.example.location.CoarseLocationHelper
import com.example.music.AndroidMusicPlayerController
import com.example.navigation.TalkMateNavGraph
import com.example.speech.TalkMateTtsManager
import com.example.ui.haptics.HapticStrength
import com.example.ui.screens.welcome.IntroSplashScreen
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.SymbolSizePreset
import com.example.ui.theme.SymbolSpacingPreset
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.TalkMateTheme
import com.example.ui.theme.resolveIsDarkTheme
import com.example.ui.viewmodel.TalkMateViewModel
import com.example.ui.viewmodel.TalkMateViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var authRepository: TalkMateAuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appCtx = applicationContext
        authRepository = TalkMateAuthRepository(appCtx)
        val firestoreRepository = TalkMateFirestoreRepository(appCtx)
        val database = TalkMateDatabase.getInstance(appCtx)
        val photoHelper = PhotoStorageHelper(appCtx)
        val repository = TalkMateRepository(
            dao = database.talkMateDao(),
            photoStorageHelper = photoHelper,
            firestore = firestoreRepository
        )
        val elevenLabsClient = ElevenLabsClient(appCtx)
        val smsBackendClient = SmsBackendClient()
        val soundMonitorEngine = RoomSoundMonitorEngine(appCtx)
        val locationHelper = CoarseLocationHelper(appCtx)
        val buzzerController = AndroidBleBuzzerController(appCtx)
        val externalDeviceMonitor = AndroidExternalDeviceMonitor(appCtx)
        val musicController = AndroidMusicPlayerController(appCtx)
        val ttsManager = TalkMateTtsManager(appCtx, elevenLabsClient)

        val viewModel = ViewModelProvider(
            this,
            TalkMateViewModelFactory(
                repository = repository,
                ttsManager = ttsManager,
                authRepository = authRepository,
                elevenLabsClient = elevenLabsClient,
                smsBackendClient = smsBackendClient,
                soundMonitorEngine = soundMonitorEngine,
                locationHelper = locationHelper,
                buzzerController = buzzerController,
                externalDeviceMonitor = externalDeviceMonitor,
                musicController = musicController
            )
        )[TalkMateViewModel::class.java]

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = resolveIsDarkTheme(uiState.themeMode)
            var showIntro by rememberSaveable { mutableStateOf(true) }
            val effectiveDarkBars = showIntro || isDark

            LaunchedEffect(effectiveDarkBars) {
                val barStyle = if (effectiveDarkBars) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            val view = LocalView.current
            DisposableEffect(showIntro, view) {
                val controller = WindowCompat.getInsetsController(window, view)
                if (showIntro) {
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
                onDispose {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }

            TalkMateTheme(
                themeMode = uiState.themeMode,
                calmMode = uiState.settings.calmReducedMotion,
                largeText = uiState.settings.largeTextMode,
                highContrast = uiState.settings.highContrastMode,
                animationIntensity = AnimationIntensity.fromKey(uiState.settings.animationIntensity),
                hapticEnabled = uiState.settings.hapticEnabled,
                hapticStrength = HapticStrength.fromKey(uiState.settings.hapticStrength),
                hapticLevel = uiState.settings.hapticLevel,
                osStyle = TalkMateOsStyle.fromKey(uiState.settings.osDesignStyle),
                symbolSizePreset = SymbolSizePreset.fromKey(uiState.settings.symbolSizePreset),
                symbolSpacingPreset = SymbolSpacingPreset.fromKey(uiState.settings.symbolSpacingPreset)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TalkMateNavGraph(
                        viewModel = viewModel,
                        authRepository = authRepository
                    )

                    AnimatedVisibility(
                        visible = showIntro,
                        exit = fadeOut(
                            animationSpec = tween(
                                durationMillis = if (uiState.settings.calmReducedMotion) 120 else 420
                            )
                        )
                    ) {
                        IntroSplashScreen(
                            calmReducedMotion = uiState.settings.calmReducedMotion,
                            onIntroFinished = { showIntro = false }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::authRepository.isInitialized) {
            authRepository.release()
        }
    }
}
