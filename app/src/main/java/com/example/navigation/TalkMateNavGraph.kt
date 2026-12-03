package com.example.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.TalkMateAuthRepository
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.ParentSection
import com.example.ui.components.CosmicBackground
import com.example.ui.components.FloatingGlassHeaderBar
import com.example.ui.components.SosEmergencyModal
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.child.ChildCategoryScreen
import com.example.ui.screens.child.ChildDashboardScreen
import com.example.ui.screens.child.DailyRoutineScreen
import com.example.ui.screens.child.MyFeelingsScreen
import com.example.ui.screens.child.MyNeedsScreen
import com.example.ui.screens.child.MyWorldScreen
import com.example.ui.screens.child.NeedHelpScreen
import com.example.ui.screens.child.SentenceBuilderScreen
import com.example.ui.screens.devices.ExternalDevicesScreen
import com.example.ui.screens.games.GamesScreen
import com.example.ui.screens.music.MusicCentreScreen
import com.example.ui.screens.parent.ParentDashboardScreen
import com.example.ui.screens.parent.ParentPinScreen
import com.example.ui.screens.welcome.WelcomeScreen
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.viewmodel.TalkMateViewModel
import kotlinx.coroutines.launch

object TalkMateRoutes {
    const val ROUTE_WELCOME = "welcome"
    const val ROUTE_CHILD_DASHBOARD = "child_dashboard"
    const val ROUTE_CHILD_CATEGORY = "child_category/{categoryKey}"
    const val ROUTE_MY_NEEDS = "my_needs"
    const val ROUTE_MY_FEELINGS = "my_feelings"
    const val ROUTE_SENTENCE_BUILDER = "sentence_builder"
    const val ROUTE_DAILY_ROUTINE = "daily_routine"
    const val ROUTE_NEED_HELP = "need_help"
    const val ROUTE_MY_WORLD = "my_world"
    const val ROUTE_GAMES = "games"
    const val ROUTE_MUSIC_CENTRE = "music_centre"
    const val ROUTE_EXTERNAL_DEVICES = "external_devices"
    const val ROUTE_PARENT_PIN = "parent_pin"
    const val ROUTE_PARENT_DASHBOARD = "parent_dashboard"

    fun childCategoryRoute(category: ChildSymbolCategory): String = "child_category/${category.key}"
}

@Composable
fun TalkMateNavGraph(
    viewModel: TalkMateViewModel,
    authRepository: TalkMateAuthRepository,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by authRepository.currentUser.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            isSigningIn = true
            authRepository.attemptAutoSignIn()
                .onFailure { /* Ignore silent auto-login miss */ }
            isSigningIn = false
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isSigningIn = isSigningIn,
            errorMessage = authError,
            onGoogleSignInClick = {
                if (isSigningIn) return@AuthScreen
                scope.launch {
                    isSigningIn = true
                    authError = null
                    authRepository.signInWithGoogle(context)
                        .onFailure { err ->
                            authError = err.message ?: "Google Sign-In could not complete."
                        }
                    isSigningIn = false
                }
            }
        )
        return
    }

    key(user.uid) {
        LaunchedEffect(user.uid) {
            viewModel.syncSignedInAccount(
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty()
            )
        }

        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val navigateToParentGate: () -> Unit = {
            if (uiState.settings.pinEnabled) {
                navController.navigate(TalkMateRoutes.ROUTE_PARENT_PIN) {
                    launchSingleTop = true
                }
            } else {
                navController.navigate(TalkMateRoutes.ROUTE_PARENT_DASHBOARD) {
                    launchSingleTop = true
                }
            }
        }

        val speakActiveChangeAlert: () -> Unit = {
            uiState.session.inspectingChangeAlert?.let { alert ->
                val spoken = "${alert.title}. Instead of ${alert.usualActivity}, today we will do ${alert.newActivity}. ${alert.reassuranceMessage}"
                viewModel.speakText(spoken, forceSpeak = true)
            }
        }

        val motion = if (uiState.settings.calmReducedMotion) {
            AnimationIntensity.OFF
        } else {
            AnimationIntensity.fromKey(uiState.settings.animationIntensity)
        }

        NavHost(
            navController = navController,
            startDestination = TalkMateRoutes.ROUTE_WELCOME,
            enterTransition = {
                when (motion) {
                    AnimationIntensity.OFF -> EnterTransition.None
                    AnimationIntensity.SUBTLE -> fadeIn(animationSpec = tween(160))
                    AnimationIntensity.CINEMATIC -> fadeIn(animationSpec = tween(240)) + slideInHorizontally(animationSpec = tween(240)) { it / 16 }
                }
            },
            exitTransition = {
                when (motion) {
                    AnimationIntensity.OFF -> ExitTransition.None
                    AnimationIntensity.SUBTLE -> fadeOut(animationSpec = tween(140))
                    AnimationIntensity.CINEMATIC -> fadeOut(animationSpec = tween(180)) + slideOutHorizontally(animationSpec = tween(180)) { -it / 16 }
                }
            }
        ) {
            composable(TalkMateRoutes.ROUTE_WELCOME) {
                WelcomeScreen(
                    uiState = uiState,
                    onGetStarted = {
                        navController.navigate(TalkMateRoutes.ROUTE_CHILD_DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onEnterChildMode = {
                        navController.navigate(TalkMateRoutes.ROUTE_CHILD_DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onEnterParentMode = navigateToParentGate,
                    onTalkyTapped = viewModel::speakTalkyGreeting,
                    onLanguageSelected = viewModel::setLanguage,
                    accountLabel = user.displayName?.ifBlank { user.email } ?: user.email.orEmpty()
                )
            }

            composable(TalkMateRoutes.ROUTE_CHILD_DASHBOARD) {
                ChildDashboardScreen(
                    uiState = uiState,
                    onBackToWelcome = {
                        navController.popBackStack(TalkMateRoutes.ROUTE_WELCOME, inclusive = false)
                    },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectContext = viewModel::setContext,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onTalkyTapped = viewModel::speakTalkyGreeting,
                    onOpenNeeds = { navController.navigate(TalkMateRoutes.ROUTE_MY_NEEDS) },
                    onOpenFeelings = { navController.navigate(TalkMateRoutes.ROUTE_MY_FEELINGS) },
                    onOpenSentenceBuilder = { navController.navigate(TalkMateRoutes.ROUTE_SENTENCE_BUILDER) },
                    onOpenDailyRoutine = { navController.navigate(TalkMateRoutes.ROUTE_DAILY_ROUTINE) },
                    onOpenNeedHelp = { navController.navigate(TalkMateRoutes.ROUTE_NEED_HELP) },
                    onOpenMyWorld = { navController.navigate(TalkMateRoutes.ROUTE_MY_WORLD) },
                    onOpenMusicCentre = { navController.navigate(TalkMateRoutes.ROUTE_MUSIC_CENTRE) },
                    onOpenGames = { navController.navigate(TalkMateRoutes.ROUTE_GAMES) },
                    onOpenCategory = { cat ->
                        when (cat) {
                            ChildSymbolCategory.NEEDS_WANTS -> navController.navigate(TalkMateRoutes.ROUTE_MY_NEEDS)
                            ChildSymbolCategory.FEELINGS -> navController.navigate(TalkMateRoutes.ROUTE_MY_FEELINGS)
                            else -> navController.navigate(TalkMateRoutes.childCategoryRoute(cat))
                        }
                    },
                    onContextCardTapped = viewModel::onNeedCardTapped,
                    onRecentCardTapped = viewModel::onRecentSymbolTapped,
                    onInspectChangeAlert = viewModel::openChangeAlert,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(
                route = TalkMateRoutes.ROUTE_CHILD_CATEGORY,
                arguments = listOf(navArgument("categoryKey") { type = NavType.StringType })
            ) { entry ->
                val keyArg = entry.arguments?.getString("categoryKey").orEmpty()
                val category = ChildSymbolCategory.fromKey(keyArg)
                ChildCategoryScreen(
                    category = category,
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onCardTapped = viewModel::onNeedCardTapped,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_MY_NEEDS) {
                MyNeedsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectContext = viewModel::setContext,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onCardTapped = viewModel::onNeedCardTapped,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_MY_FEELINGS) {
                MyFeelingsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onFeelingSelected = viewModel::onFeelingSelected,
                    onSpeakFollowUp = { msg -> viewModel.speakText(msg, forceSpeak = true) },
                    onOpenNeedHelp = { navController.navigate(TalkMateRoutes.ROUTE_NEED_HELP) },
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_SENTENCE_BUILDER) {
                SentenceBuilderScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onAppendWord = viewModel::appendSentenceWord,
                    onRemoveLastWord = viewModel::removeLastSentenceWord,
                    onClearSentence = viewModel::clearSentenceBuilder,
                    onSpeakSentence = viewModel::speakConstructedSentence,
                    onSaveFavorite = viewModel::saveCurrentSentenceAsFavorite,
                    onSpeakFavorite = viewModel::speakFavoriteSentence,
                    onDeleteFavorite = viewModel::deleteFavoriteSentence,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_DAILY_ROUTINE) {
                DailyRoutineScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onRoutineTapped = viewModel::onRoutineCardTapped,
                    onToggleCompleted = viewModel::toggleRoutineCompleted,
                    onResetToday = viewModel::resetTodayRoutine,
                    onInspectChangeAlert = viewModel::openChangeAlert,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_NEED_HELP) {
                NeedHelpScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onHelpCardTapped = viewModel::onHelpCardTapped,
                    onToggleCaregiverCard = viewModel::setShowCaregiverCard,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_MY_WORLD) {
                MyWorldScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onWorldCardTapped = viewModel::onMyWorldCardTapped,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert
                )
            }

            composable(TalkMateRoutes.ROUTE_GAMES) {
                GamesScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenParentMode = navigateToParentGate,
                    onTriggerSos = viewModel::startSosCountdown,
                    onSelectLanguage = viewModel::setLanguage,
                    onQuickResponse = viewModel::selectQuickResponse,
                    onRepeatMessage = viewModel::repeatActiveMessage,
                    onClearMessage = viewModel::clearActiveMessage,
                    onDismissChangeAlert = { viewModel.openChangeAlert(null) },
                    onSpeakChangeAlert = speakActiveChangeAlert,
                    onToggleFavoriteGame = viewModel::toggleFavoriteGame,
                    onShowFeedback = viewModel::showFeedback
                )
            }

            composable(TalkMateRoutes.ROUTE_MUSIC_CENTRE) {
                CosmicBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            FloatingGlassHeaderBar(
                                title = "TalkMate Music Centre",
                                subtitle = "Calming soundscapes & tracks",
                                onBack = { navController.popBackStack() },
                                backTestTag = "music_child_back_button",
                                accentColor = ElectricCyan
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .navigationBarsPadding()
                        ) {
                            MusicCentreScreen(
                                uiState = uiState,
                                isChildOnlyMode = true,
                                onPlayTrack = viewModel::playMusicTrack,
                                onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                onNextTrack = viewModel::playNextMusicTrack,
                                onPreviousTrack = viewModel::playPreviousMusicTrack,
                                onSeekTo = viewModel::seekMusicTo,
                                onSetVolume = viewModel::setMusicVolume,
                                onCycleRepeat = viewModel::cycleMusicRepeatMode,
                                onToggleShuffle = viewModel::toggleMusicShuffle,
                                onSetSleepTimer = viewModel::setMusicSleepTimer,
                                onSetBackgroundPlayback = viewModel::setMusicBackgroundPlayback,
                                onToggleFavorite = viewModel::toggleMusicFavorite,
                                onImportAudioUris = { uris -> viewModel.importMusicAudioUris(uris) },
                                onRemoveImportedTrack = viewModel::removeImportedMusicTrack,
                                onSavePlaylist = viewModel::saveMusicPlaylist,
                                onDeletePlaylist = viewModel::deleteMusicPlaylist,
                                onAddTrackToPlaylist = viewModel::addTrackToMusicPlaylist,
                                onRemoveTrackFromPlaylist = viewModel::removeTrackFromMusicPlaylist,
                                onUpdateSettings = viewModel::updateParentSettings,
                                onAddApprovedSpotifyLink = viewModel::addApprovedSpotifyLink,
                                onToggleSpotifyFavorite = viewModel::toggleSpotifyFavorite,
                                onMarkSpotifyPlayed = viewModel::markSpotifyPlayed,
                                onDeleteSpotifyLink = viewModel::deleteSpotifyLink
                            )
                        }
                    }
                }
            }

            composable(TalkMateRoutes.ROUTE_EXTERNAL_DEVICES) {
                CosmicBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            FloatingGlassHeaderBar(
                                title = "External Devices",
                                subtitle = "Bluetooth & ESP32 Command Hub",
                                onBack = { navController.popBackStack() },
                                backTestTag = "external_devices_back_button",
                                accentColor = ElectricCyan
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .navigationBarsPadding()
                        ) {
                            ExternalDevicesScreen(
                                uiState = uiState,
                                requiredPermissions = viewModel.buzzerRequiredPermissions(),
                                onRefreshEnvironment = viewModel::refreshBuzzerEnvironment,
                                onRefreshDevices = viewModel::refreshExternalDevices,
                                onPermissionsResult = viewModel::onBuzzerPermissionsResult,
                                onStartScan = viewModel::startBuzzerScan,
                                onStopScan = viewModel::stopBuzzerScan,
                                onConnectOrPair = viewModel::connectOrPairExternalDevice,
                                onDisconnect = viewModel::disconnectBuzzer,
                                onReconnectLast = viewModel::reconnectLastBuzzer,
                                onSetPreferredTarget = viewModel::setPreferredExternalTarget,
                                onClearPreferredTarget = viewModel::clearPreferredExternalTarget,
                                onRemoveSavedDevice = viewModel::removeSavedExternalDevice,
                                onTestLed = viewModel::testHardwareLed,
                                onTestBuzzer = viewModel::testBuzzerAlert,
                                onTestAll = viewModel::testAllHardware,
                                onOpenBuzzerSetup = navigateToParentGate
                            )
                        }
                    }
                }
            }

            composable(TalkMateRoutes.ROUTE_PARENT_PIN) {
                ParentPinScreen(
                    pinEnabled = uiState.settings.pinEnabled,
                    isDefaultPin = uiState.settings.parentPin == "1234",
                    onVerifyPin = viewModel::verifyPin,
                    onUnlocked = {
                        navController.navigate(TalkMateRoutes.ROUTE_PARENT_DASHBOARD) {
                            popUpTo(TalkMateRoutes.ROUTE_PARENT_PIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(TalkMateRoutes.ROUTE_PARENT_DASHBOARD) {
                ParentDashboardScreen(
                    uiState = uiState,
                    accountName = user.displayName.orEmpty(),
                    accountEmail = user.email.orEmpty(),
                    onBack = { navController.popBackStack() },
                    onSwitchToChildMode = {
                        navController.navigate(TalkMateRoutes.ROUTE_CHILD_DASHBOARD) {
                            popUpTo(TalkMateRoutes.ROUTE_WELCOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onSignOut = {
                        scope.launch {
                            viewModel.stopSoundMonitor()
                            authRepository.signOut()
                        }
                    },
                    onSaveProfile = viewModel::saveChildProfile,
                    onSwitchChild = viewModel::switchActiveChild,
                    onDeleteChild = viewModel::deleteChildProfile,
                    onBuildSharePassport = viewModel::buildShareablePassportText,
                    onSaveMyWorldCard = viewModel::uploadPhotoAndSaveMyWorldCard,
                    onDeleteMyWorldCard = viewModel::deleteMyWorldCard,
                    onSaveCustomVocab = viewModel::saveCustomVocab,
                    onDeleteCustomVocab = viewModel::deleteCustomVocab,
                    onSaveRoutine = viewModel::saveRoutineActivity,
                    onDeleteRoutine = viewModel::deleteRoutineActivity,
                    onResetRoutineToday = viewModel::resetTodayRoutine,
                    onSaveChangeAlert = viewModel::saveChangeAlert,
                    onToggleChangeAlert = viewModel::toggleChangeAlertActive,
                    onDeleteChangeAlert = viewModel::deleteChangeAlert,
                    onUpdateSettings = viewModel::updateParentSettings,
                    onTestVoice = viewModel::testVoice,
                    onUpdateElevenLabsKey = viewModel::updateElevenLabsSessionKey,
                    onTestElevenLabsConnection = viewModel::testElevenLabsConnection,
                    onSelectElevenLabsVoice = viewModel::selectElevenLabsVoice,
                    onSaveEmergencyContact = viewModel::saveEmergencyContact,
                    onVerifyEmergencyContact = viewModel::verifyEmergencyContact,
                    onToggleContactAutoSms = viewModel::toggleContactAutoSms,
                    onDeleteEmergencyContact = viewModel::deleteEmergencyContact,
                    onToggleCategoryAutoSms = viewModel::toggleCategoryAutoSms,
                    onToggleSymbolAutoSms = viewModel::toggleSymbolAutoSms,
                    onUpdateSymbolCustomMessage = viewModel::updateSymbolCustomMessage,
                    onSendSmsNotification = viewModel::sendSmsNotification,
                    onTriggerSos = viewModel::startSosCountdown,
                    buzzerRequiredPermissions = viewModel.buzzerRequiredPermissions(),
                    onRefreshBuzzerEnvironment = viewModel::refreshBuzzerEnvironment,
                    onBuzzerPermissionsResult = viewModel::onBuzzerPermissionsResult,
                    onStartBuzzerScan = viewModel::startBuzzerScan,
                    onStopBuzzerScan = viewModel::stopBuzzerScan,
                    onPairBuzzerDevice = viewModel::pairBuzzerDevice,
                    onConnectBuzzerDevice = viewModel::connectBuzzerDevice,
                    onReconnectLastBuzzer = viewModel::reconnectLastBuzzer,
                    onDisconnectBuzzer = viewModel::disconnectBuzzer,
                    onRefreshBuzzerBattery = viewModel::refreshBuzzerBattery,
                    onRefreshBuzzerRssi = viewModel::refreshBuzzerSignalStrength,
                    onTestBuzzerAlert = viewModel::testBuzzerAlert,
                    onTestHardwareLed = viewModel::testHardwareLed,
                    onTestAllHardware = viewModel::testAllHardware,
                    onStopHardwareBuzzer = viewModel::stopHardwareBuzzer,
                    onAllHardwareOff = viewModel::allHardwareOff,
                    onSendCustomHardwareAlert = viewModel::sendCustomHardwareTestAlert,
                    onRequestHardwareStatus = viewModel::requestHardwareStatus,
                    onPingHardware = viewModel::pingHardware,
                    onToggleCategoryBuzzer = viewModel::toggleCategoryBuzzer,
                    onToggleSymbolBuzzer = viewModel::toggleSymbolBuzzer,
                    onUpdateSymbolBuzzerPattern = viewModel::updateSymbolBuzzerPattern,
                    onUpdateSymbolLedOverride = viewModel::updateSymbolLedOverride,
                    onUpdateSymbolBuzzerMode = viewModel::updateSymbolBuzzerMode,
                    onUpdateSymbolTargetDevice = viewModel::updateSymbolTargetDevice,
                    onClearBuzzerHistory = viewModel::clearBuzzerHistory,
                    onRefreshExternalDevices = viewModel::refreshExternalDevices,
                    onConnectOrPairExternalDevice = viewModel::connectOrPairExternalDevice,
                    onSetPreferredExternalTarget = viewModel::setPreferredExternalTarget,
                    onClearPreferredExternalTarget = viewModel::clearPreferredExternalTarget,
                    onRemoveSavedExternalDevice = viewModel::removeSavedExternalDevice,
                    onPlayMusicTrack = viewModel::playMusicTrack,
                    onToggleMusicPlayPause = viewModel::toggleMusicPlayPause,
                    onNextMusicTrack = viewModel::playNextMusicTrack,
                    onPreviousMusicTrack = viewModel::playPreviousMusicTrack,
                    onSeekMusicTo = viewModel::seekMusicTo,
                    onSetMusicVolume = viewModel::setMusicVolume,
                    onCycleMusicRepeat = viewModel::cycleMusicRepeatMode,
                    onToggleMusicShuffle = viewModel::toggleMusicShuffle,
                    onSetMusicSleepTimer = viewModel::setMusicSleepTimer,
                    onSetMusicBackgroundPlayback = viewModel::setMusicBackgroundPlayback,
                    onToggleMusicFavorite = viewModel::toggleMusicFavorite,
                    onImportMusicAudioUris = { uris -> viewModel.importMusicAudioUris(uris) },
                    onRemoveImportedMusicTrack = viewModel::removeImportedMusicTrack,
                    onSaveMusicPlaylist = viewModel::saveMusicPlaylist,
                    onDeleteMusicPlaylist = viewModel::deleteMusicPlaylist,
                    onAddTrackToMusicPlaylist = viewModel::addTrackToMusicPlaylist,
                    onRemoveTrackFromMusicPlaylist = viewModel::removeTrackFromMusicPlaylist,
                    onAddApprovedSpotifyLink = viewModel::addApprovedSpotifyLink,
                    onToggleSpotifyFavorite = viewModel::toggleSpotifyFavorite,
                    onMarkSpotifyPlayed = viewModel::markSpotifyPlayed,
                    onDeleteSpotifyLink = viewModel::deleteSpotifyLink,
                    onStartSoundMonitor = viewModel::startSoundMonitor,
                    onStopSoundMonitor = viewModel::stopSoundMonitor,
                    onClearSoundAlerts = viewModel::clearSoundAlerts,
                    onAttachGuideVideo = viewModel::saveGuideVideoAttachment,
                    onClearGuideVideo = viewModel::clearGuideVideoAttachment,
                    onSubmitSurvey = viewModel::submitSurvey,
                    onSubmitFeedback = viewModel::submitFeedback,
                    onDeleteAllPhotos = viewModel::deleteAllPersonalPhotos,
                    onResetDefaults = viewModel::resetAllToDefaults,
                    onDismissFeedback = viewModel::dismissFeedback
                )
            }
        }

        SosEmergencyModal(
            sosState = uiState.sosState,
            primaryContact = uiState.primaryEmergencyContact,
            defaultMessage = uiState.settings.sosDefaultMessage,
            onCancelCountdown = viewModel::cancelSosCountdown,
            onSendNow = viewModel::fireSosAlertNow,
            onDismissOutcome = viewModel::dismissSosOutcome
        )
    }
}
