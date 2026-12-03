package com.example.ui.screens.parent

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChangeAlertEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomVocabEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.MyWorldCardEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.RoutineActivityEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.ElevenLabsVoiceOption
import com.example.data.model.ParentSection
import com.example.data.model.SurveySpec
import com.example.devices.ExternalDeviceUiModel
import com.example.ui.components.CosmicBackground
import com.example.ui.components.FloatingIconOrbButton
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.screens.devices.ExternalDevicesScreen
import com.example.ui.screens.music.MusicCentreScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.viewmodel.TalkMateUiState

private enum class SymbolsSubTab(val label: String) {
    SYMBOLS_SCHOOL("Symbols & School"),
    MY_WORLD("My World Photos"),
    ROUTINE_ALERTS("Routine & Alerts")
}

@Composable
fun ParentDashboardScreen(
    uiState: TalkMateUiState,
    accountName: String,
    accountEmail: String,
    onBack: () -> Unit,
    onSwitchToChildMode: () -> Unit,
    onSignOut: () -> Unit,
    onSaveProfile: (ChildProfileEntity) -> Unit,
    onSwitchChild: (Int) -> Unit,
    onDeleteChild: (Int) -> Unit,
    onBuildSharePassport: () -> String,
    onSaveMyWorldCard: (Int, String?, Uri?, String, String, String, String, String, String, String, (Boolean) -> Unit) -> Unit,
    onDeleteMyWorldCard: (MyWorldCardEntity) -> Unit,
    onSaveCustomVocab: (CustomVocabEntity) -> Unit,
    onDeleteCustomVocab: (Int) -> Unit,
    onSaveRoutine: (RoutineActivityEntity) -> Unit,
    onDeleteRoutine: (Int) -> Unit,
    onResetRoutineToday: () -> Unit,
    onSaveChangeAlert: (ChangeAlertEntity) -> Unit,
    onToggleChangeAlert: (ChangeAlertEntity) -> Unit,
    onDeleteChangeAlert: (Int) -> Unit,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onTestVoice: () -> Unit,
    onUpdateElevenLabsKey: (String) -> Unit,
    onTestElevenLabsConnection: () -> Unit,
    onSelectElevenLabsVoice: (ElevenLabsVoiceOption) -> Unit,
    onSaveEmergencyContact: (EmergencyContactEntity) -> Unit,
    onVerifyEmergencyContact: (EmergencyContactEntity) -> Unit,
    onToggleContactAutoSms: (EmergencyContactEntity, Boolean) -> Unit,
    onDeleteEmergencyContact: (Int) -> Unit,
    onToggleCategoryAutoSms: (String, Boolean) -> Unit,
    onToggleSymbolAutoSms: (ConfigurableSmsSymbol, Boolean) -> Unit,
    onUpdateSymbolCustomMessage: (ConfigurableSmsSymbol, String) -> Unit,
    onSendSmsNotification: (EmergencyContactEntity, String, Boolean) -> Unit,
    onTriggerSos: () -> Unit,
    buzzerRequiredPermissions: Array<String> = emptyArray(),
    onRefreshBuzzerEnvironment: () -> Unit = {},
    onBuzzerPermissionsResult: (Boolean) -> Unit = {},
    onStartBuzzerScan: () -> Unit = {},
    onStopBuzzerScan: () -> Unit = {},
    onPairBuzzerDevice: (String) -> Unit = {},
    onConnectBuzzerDevice: (String, String) -> Unit = { _, _ -> },
    onReconnectLastBuzzer: () -> Unit = {},
    onDisconnectBuzzer: () -> Unit = {},
    onRefreshBuzzerBattery: () -> Unit = {},
    onRefreshBuzzerRssi: () -> Unit = {},
    onTestBuzzerAlert: () -> Unit = {},
    onTestHardwareLed: (com.example.bluetooth.HardwareLedColor) -> Unit = {},
    onTestAllHardware: () -> Unit = {},
    onStopHardwareBuzzer: () -> Unit = {},
    onAllHardwareOff: () -> Unit = {},
    onSendCustomHardwareAlert: (String, com.example.bluetooth.HardwareLedColor, Boolean) -> Unit = { _, _, _ -> },
    onRequestHardwareStatus: () -> Unit = {},
    onPingHardware: () -> Unit = {},
    onToggleCategoryBuzzer: (String, Boolean) -> Unit = { _, _ -> },
    onToggleSymbolBuzzer: (ConfigurableSmsSymbol, Boolean) -> Unit = { _, _ -> },
    onUpdateSymbolBuzzerPattern: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolLedOverride: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolBuzzerMode: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolTargetDevice: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onClearBuzzerHistory: () -> Unit = {},
    onRefreshExternalDevices: () -> Unit = {},
    onConnectOrPairExternalDevice: (ExternalDeviceUiModel) -> Unit = {},
    onSetPreferredExternalTarget: (String, String) -> Unit = { _, _ -> },
    onClearPreferredExternalTarget: () -> Unit = {},
    onRemoveSavedExternalDevice: (String, String) -> Unit = { _, _ -> },
    onPlayMusicTrack: (MusicTrackEntity, List<MusicTrackEntity>) -> Unit = { _, _ -> },
    onToggleMusicPlayPause: () -> Unit = {},
    onNextMusicTrack: () -> Unit = {},
    onPreviousMusicTrack: () -> Unit = {},
    onSeekMusicTo: (Long) -> Unit = {},
    onSetMusicVolume: (Float) -> Unit = {},
    onCycleMusicRepeat: () -> Unit = {},
    onToggleMusicShuffle: () -> Unit = {},
    onSetMusicSleepTimer: (Int) -> Unit = {},
    onSetMusicBackgroundPlayback: (Boolean) -> Unit = {},
    onToggleMusicFavorite: (MusicTrackEntity) -> Unit = {},
    onImportMusicAudioUris: (List<Uri>) -> Unit = {},
    onRemoveImportedMusicTrack: (MusicTrackEntity) -> Unit = {},
    onSaveMusicPlaylist: (MusicPlaylistEntity) -> Unit = {},
    onDeleteMusicPlaylist: (Int) -> Unit = {},
    onAddTrackToMusicPlaylist: (String, MusicPlaylistEntity) -> Unit = { _, _ -> },
    onRemoveTrackFromMusicPlaylist: (String, MusicPlaylistEntity) -> Unit = { _, _ -> },
    onAddApprovedSpotifyLink: (String, String, String, String) -> Boolean = { _, _, _, _ -> false },
    onToggleSpotifyFavorite: (SpotifyLinkEntity) -> Unit = {},
    onMarkSpotifyPlayed: (SpotifyLinkEntity) -> Unit = {},
    onDeleteSpotifyLink: (String) -> Unit = {},
    onStartSoundMonitor: () -> Unit,
    onStopSoundMonitor: () -> Unit,
    onClearSoundAlerts: () -> Unit,
    onAttachGuideVideo: (String, String, Boolean) -> Unit,
    onClearGuideVideo: (String) -> Unit,
    onSubmitSurvey: (SurveySpec, Int, String, String) -> Unit,
    onSubmitFeedback: (String, String, Uri?, String) -> Unit,
    onDeleteAllPhotos: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismissFeedback: () -> Unit,
    initialSection: ParentSection = ParentSection.DASHBOARD
) {
    val palette = LocalTalkMatePalette.current
    var activeSection by rememberSaveable { mutableStateOf(initialSection) }
    var symbolsSubTab by rememberSaveable { mutableStateOf(SymbolsSubTab.SYMBOLS_SCHOOL) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    BackHandler(enabled = activeSection != ParentSection.DASHBOARD) {
        activeSection = ParentSection.DASHBOARD
    }

    LaunchedEffect(uiState.session.feedbackBanner) {
        val msg = uiState.session.feedbackBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissFeedback()
        }
    }

    CosmicBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(modifier = contentModifier) {
                    when (activeSection) {
                        ParentSection.DASHBOARD -> ParentOverviewDashboardSection(
                            uiState = uiState,
                            accountEmail = accountEmail,
                            onSelectSection = { activeSection = it },
                            onTriggerSos = onTriggerSos
                        )

                        ParentSection.CHILD_PROFILES -> ParentProfilePassportTab(
                            uiState = uiState,
                            onSaveProfile = onSaveProfile,
                            onSwitchChild = onSwitchChild,
                            onDeleteChild = onDeleteChild,
                            onSharePassport = {
                                val text = onBuildSharePassport()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "TalkMate Communication Passport — ${uiState.profile.name}")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(intent, "Share Communication Passport"))
                                }
                            }
                        )

                        ParentSection.SYMBOLS -> Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SymbolsSubTab.entries.forEach { sub ->
                                    val selected = symbolsSubTab == sub
                                    val (subHolder, wrappedSubClick) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.NAVIGATION,
                                        startColor = palette.accentPrimary,
                                        endColor = SoftViolet,
                                        onClick = { symbolsSubTab = sub }
                                    )
                                    Surface(
                                        onClick = wrappedSubClick,
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                                        border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                        shadowElevation = if (selected) 6.dp else 0.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .trackRootTapCoordinates(subHolder)
                                    ) {
                                        Text(
                                            text = sub.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) palette.textPrimary else palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                when (symbolsSubTab) {
                                    SymbolsSubTab.SYMBOLS_SCHOOL -> ParentVocabSchoolTab(
                                        uiState = uiState,
                                        onSaveVocab = onSaveCustomVocab,
                                        onDeleteVocab = onDeleteCustomVocab,
                                        onSaveTeacherNotes = { notes -> onUpdateSettings { it.copy(schoolTeacherNotes = notes) } }
                                    )
                                    SymbolsSubTab.MY_WORLD -> ParentMyWorldTab(
                                        uiState = uiState,
                                        onSaveCard = onSaveMyWorldCard,
                                        onDeleteCard = onDeleteMyWorldCard
                                    )
                                    SymbolsSubTab.ROUTINE_ALERTS -> ParentRoutineAlertTab(
                                        uiState = uiState,
                                        onSaveRoutine = onSaveRoutine,
                                        onDeleteRoutine = onDeleteRoutine,
                                        onResetToday = onResetRoutineToday,
                                        onSaveChangeAlert = onSaveChangeAlert,
                                        onToggleChangeAlert = onToggleChangeAlert,
                                        onDeleteChangeAlert = onDeleteChangeAlert
                                    )
                                }
                            }
                        }

                        ParentSection.VOICE_SETTINGS -> ParentVoiceSettingsSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings,
                            onTestVoice = onTestVoice
                        )

                        ParentSection.ELEVENLABS -> ParentElevenLabsSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings,
                            onUpdateSessionKey = onUpdateElevenLabsKey,
                            onTestConnection = onTestElevenLabsConnection,
                            onSelectVoice = onSelectElevenLabsVoice,
                            onPreviewVoice = onTestVoice
                        )

                        ParentSection.LANGUAGES -> ParentLanguagesSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings,
                            onTestVoice = onTestVoice
                        )

                        ParentSection.EMERGENCY_CONTACTS -> ParentEmergencyContactsSection(
                            uiState = uiState,
                            onSaveContact = onSaveEmergencyContact,
                            onVerifyContact = onVerifyEmergencyContact,
                            onToggleAutoSmsRecipient = onToggleContactAutoSms,
                            onDeleteContact = onDeleteEmergencyContact
                        )

                        ParentSection.SMS_NOTIFICATIONS -> ParentSmsNotificationSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings,
                            onSendSms = onSendSmsNotification,
                            onToggleContactAutoSms = onToggleContactAutoSms,
                            onToggleCategoryAutoSms = onToggleCategoryAutoSms,
                            onToggleSymbolAutoSms = onToggleSymbolAutoSms,
                            onUpdateSymbolCustomMessage = onUpdateSymbolCustomMessage
                        )

                        ParentSection.SOS_SETTINGS -> ParentSosSettingsSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings,
                            onTriggerSos = onTriggerSos
                        )

                        ParentSection.BUZZER_SETUP -> ParentBuzzerSetupSection(
                            uiState = uiState,
                            requiredPermissions = buzzerRequiredPermissions,
                            onRefreshEnvironment = onRefreshBuzzerEnvironment,
                            onPermissionsResult = onBuzzerPermissionsResult,
                            onStartScan = onStartBuzzerScan,
                            onStopScan = onStopBuzzerScan,
                            onPairDevice = onPairBuzzerDevice,
                            onConnectDevice = onConnectBuzzerDevice,
                            onReconnectLast = onReconnectLastBuzzer,
                            onDisconnect = onDisconnectBuzzer,
                            onRefreshBattery = onRefreshBuzzerBattery,
                            onRefreshRssi = onRefreshBuzzerRssi,
                            onTestBuzzer = onTestBuzzerAlert,
                            onTestLed = onTestHardwareLed,
                            onTestAllHardware = onTestAllHardware,
                            onStopHardwareBuzzer = onStopHardwareBuzzer,
                            onAllHardwareOff = onAllHardwareOff,
                            onSendCustomHardwareAlert = onSendCustomHardwareAlert,
                            onRequestHardwareStatus = onRequestHardwareStatus,
                            onPingHardware = onPingHardware,
                            onUpdateSettings = onUpdateSettings,
                            onToggleCategoryBuzzer = onToggleCategoryBuzzer,
                            onToggleSymbolBuzzer = onToggleSymbolBuzzer,
                            onUpdateSymbolPattern = onUpdateSymbolBuzzerPattern,
                            onUpdateSymbolLedOverride = onUpdateSymbolLedOverride,
                            onUpdateSymbolBuzzerMode = onUpdateSymbolBuzzerMode,
                            onUpdateSymbolTargetDevice = onUpdateSymbolTargetDevice,
                            onClearBuzzerHistory = onClearBuzzerHistory
                        )

                        ParentSection.EXTERNAL_DEVICES -> ExternalDevicesScreen(
                            uiState = uiState,
                            requiredPermissions = buzzerRequiredPermissions,
                            onRefreshEnvironment = onRefreshBuzzerEnvironment,
                            onRefreshDevices = onRefreshExternalDevices,
                            onPermissionsResult = onBuzzerPermissionsResult,
                            onStartScan = onStartBuzzerScan,
                            onStopScan = onStopBuzzerScan,
                            onConnectOrPair = onConnectOrPairExternalDevice,
                            onDisconnect = onDisconnectBuzzer,
                            onReconnectLast = onReconnectLastBuzzer,
                            onSetPreferredTarget = onSetPreferredExternalTarget,
                            onClearPreferredTarget = onClearPreferredExternalTarget,
                            onRemoveSavedDevice = onRemoveSavedExternalDevice,
                            onTestLed = onTestHardwareLed,
                            onTestBuzzer = onTestBuzzerAlert,
                            onTestAll = onTestAllHardware,
                            onOpenBuzzerSetup = { activeSection = ParentSection.BUZZER_SETUP }
                        )

                        ParentSection.MUSIC_CENTRE -> MusicCentreScreen(
                            uiState = uiState,
                            isChildOnlyMode = false,
                            onPlayTrack = onPlayMusicTrack,
                            onTogglePlayPause = onToggleMusicPlayPause,
                            onNextTrack = onNextMusicTrack,
                            onPreviousTrack = onPreviousMusicTrack,
                            onSeekTo = onSeekMusicTo,
                            onSetVolume = onSetMusicVolume,
                            onCycleRepeat = onCycleMusicRepeat,
                            onToggleShuffle = onToggleMusicShuffle,
                            onSetSleepTimer = onSetMusicSleepTimer,
                            onSetBackgroundPlayback = onSetMusicBackgroundPlayback,
                            onToggleFavorite = onToggleMusicFavorite,
                            onImportAudioUris = onImportMusicAudioUris,
                            onRemoveImportedTrack = onRemoveImportedMusicTrack,
                            onSavePlaylist = onSaveMusicPlaylist,
                            onDeletePlaylist = onDeleteMusicPlaylist,
                            onAddTrackToPlaylist = onAddTrackToMusicPlaylist,
                            onRemoveTrackFromPlaylist = onRemoveTrackFromMusicPlaylist,
                            onUpdateSettings = onUpdateSettings,
                            onAddApprovedSpotifyLink = onAddApprovedSpotifyLink,
                            onToggleSpotifyFavorite = onToggleSpotifyFavorite,
                            onMarkSpotifyPlayed = onMarkSpotifyPlayed,
                            onDeleteSpotifyLink = onDeleteSpotifyLink
                        )

                        ParentSection.SOUND_MONITOR -> ParentSoundMonitorSection(
                            uiState = uiState,
                            onStartMonitor = onStartSoundMonitor,
                            onStopMonitor = onStopSoundMonitor,
                            onUpdateSettings = onUpdateSettings,
                            onClearAlerts = onClearSoundAlerts
                        )

                        ParentSection.GUIDE_VIDEOS -> ParentGuideVideosSection(
                            uiState = uiState,
                            onAttachGuideVideo = onAttachGuideVideo,
                            onClearGuideVideo = onClearGuideVideo
                        )

                        ParentSection.SURVEYS -> ParentSurveysSection(
                            uiState = uiState,
                            onSubmitSurvey = onSubmitSurvey
                        )

                        ParentSection.FEEDBACK -> ParentFeedbackCentreSection(
                            uiState = uiState,
                            onSubmitFeedback = onSubmitFeedback
                        )

                        ParentSection.THEME_SETTINGS -> ParentThemeSettingsSection(
                            uiState = uiState,
                            onUpdateSettings = onUpdateSettings
                        )

                        ParentSection.ACCOUNT_SETTINGS -> ParentAccountSecuritySection(
                            uiState = uiState,
                            accountName = accountName,
                            accountEmail = accountEmail,
                            onSignOut = onSignOut,
                            onUpdateSettings = onUpdateSettings,
                            onDeleteAllPhotos = onDeleteAllPhotos,
                            onResetDefaults = onResetDefaults
                        )
                    }
                }
            }

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        val osStyle = com.example.ui.theme.LocalSensoryConfig.current.osStyle
                        Surface(
                            shape = RoundedCornerShape(
                                when (osStyle) {
                                    com.example.ui.theme.TalkMateOsStyle.IOS -> 30.dp
                                    com.example.ui.theme.TalkMateOsStyle.ANDROID -> 18.dp
                                    com.example.ui.theme.TalkMateOsStyle.FUSION -> 24.dp
                                }
                            ),
                            color = palette.surfaceBar.copy(
                                alpha = when (osStyle) {
                                    com.example.ui.theme.TalkMateOsStyle.IOS -> if (palette.isDark) 0.76f else 0.88f
                                    com.example.ui.theme.TalkMateOsStyle.ANDROID -> if (palette.isDark) 0.96f else 0.98f
                                    com.example.ui.theme.TalkMateOsStyle.FUSION -> if (palette.isDark) 0.86f else 0.94f
                                }
                            ),
                            border = BorderStroke(
                                1.2.dp,
                                Brush.horizontalGradient(
                                    listOf(
                                        ElectricCyan.copy(alpha = 0.55f),
                                        palette.borderSubtle,
                                        SoftViolet.copy(alpha = 0.45f)
                                    )
                                )
                            ),
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FloatingIconOrbButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    onClick = {
                                        if (activeSection != ParentSection.DASHBOARD && !useRail) {
                                            activeSection = ParentSection.DASHBOARD
                                        } else {
                                            onBack()
                                        }
                                    },
                                    accentColor = ElectricCyan,
                                    modifier = Modifier.testTag("parent_back_button")
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Parent Mode",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "${activeSection.title} • ${uiState.profile.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RadiantPink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                val (childModeHolder, wrappedChildModeClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = ElectricCyan,
                                    endColor = SoftViolet,
                                    onClick = onSwitchToChildMode
                                )
                                Surface(
                                    onClick = wrappedChildModeClick,
                                    shape = RoundedCornerShape(999.dp),
                                    color = ElectricCyan.copy(alpha = 0.22f),
                                    border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.72f)),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(childModeHolder)
                                        .testTag("parent_open_child_mode_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChildCare,
                                            contentDescription = null,
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Child Mode",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        if (!useRail) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(ParentSection.entries) { section ->
                                    val selected = activeSection == section
                                    val accent = sectionColor(section)
                                    val (secHolder, wrappedSecClick) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.NAVIGATION,
                                        startColor = accent,
                                        endColor = SoftViolet,
                                        onClick = { activeSection = section }
                                    )
                                    Surface(
                                        onClick = wrappedSecClick,
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) palette.accentPrimary.copy(alpha = 0.26f) else palette.surfaceCard,
                                        border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                        shadowElevation = if (selected) 8.dp else 2.dp,
                                        modifier = Modifier
                                            .trackRootTapCoordinates(secHolder)
                                            .testTag("parent_section_${section.key.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = sectionIcon(section),
                                                contentDescription = null,
                                                tint = if (selected) palette.accentPrimary else palette.textSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = section.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) palette.textPrimary else palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                if (useRail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding()
                    ) {
                        NavigationRail(
                            containerColor = palette.surfaceBar.copy(alpha = 0.94f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        ) {
                            ParentSection.entries.forEach { section ->
                                val (railHolder, wrappedRailClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = sectionColor(section),
                                    endColor = SoftViolet,
                                    onClick = { activeSection = section }
                                )
                                NavigationRailItem(
                                    selected = activeSection == section,
                                    onClick = wrappedRailClick,
                                    icon = { Icon(sectionIcon(section), contentDescription = section.title) },
                                    label = { Text(section.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = palette.accentPrimary,
                                        indicatorColor = RoyalViolet.copy(alpha = 0.72f),
                                        unselectedIconColor = palette.textSecondary,
                                        unselectedTextColor = palette.textSecondary
                                    ),
                                    modifier = Modifier
                                        .trackRootTapCoordinates(railHolder)
                                        .testTag("parent_section_${section.key.lowercase()}")
                                )
                            }
                        }
                        mainContent(Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    mainContent(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}
