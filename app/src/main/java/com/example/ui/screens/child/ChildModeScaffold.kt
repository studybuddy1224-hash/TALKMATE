package com.example.ui.screens.child

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.bluetooth.BuzzerChildBanner
import com.example.data.model.AppLanguage
import com.example.data.model.AutoSmsBannerStatus
import com.example.data.model.AutoSmsChildBanner
import com.example.ui.components.ActiveMessageStrip
import com.example.ui.components.ChangeAlertModal
import com.example.ui.components.CosmicBackground
import com.example.ui.components.FloatingIconOrbButton
import com.example.ui.components.LanguageBridgePill
import com.example.ui.components.QuickResponseBar
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import kotlinx.coroutines.delay

/**
 * Shared Child Mode frame ensuring consistent edge-to-edge layout, Language Bridge access,
 * optional SOS access, Parent Mode lock button, Active Message Strip, and YES / NO / NOT SURE bar.
 */
@Composable
fun ChildModeScaffold(
    title: String,
    uiState: TalkMateUiState,
    isDashboard: Boolean = false,
    showMessageStrip: Boolean = true,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: (() -> Unit)? = null,
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val osStyle = LocalSensoryConfig.current.osStyle

    CosmicBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            when (osStyle) {
                                TalkMateOsStyle.IOS -> 30.dp
                                TalkMateOsStyle.ANDROID -> 18.dp
                                TalkMateOsStyle.FUSION -> 24.dp
                            }
                        ),
                        color = palette.surfaceBar.copy(
                            alpha = when (osStyle) {
                                TalkMateOsStyle.IOS -> if (palette.isDark) 0.76f else 0.88f
                                TalkMateOsStyle.ANDROID -> if (palette.isDark) 0.96f else 0.98f
                                TalkMateOsStyle.FUSION -> if (palette.isDark) 0.86f else 0.94f
                            }
                        ),
                        border = BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    palette.accentPrimary.copy(alpha = 0.52f),
                                    palette.borderSubtle,
                                    SoftViolet.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        shadowElevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FloatingIconOrbButton(
                                icon = if (isDashboard) Icons.Rounded.Home else Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(id = R.string.cd_back),
                                onClick = onBack,
                                accentColor = palette.accentPrimary,
                                size = 42.dp,
                                modifier = Modifier.testTag(if (isDashboard) "child_welcome_button" else "child_back_button")
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            if (onTriggerSos != null && uiState.settings.sosEnabledInChildMode) {
                                val (sosHolder, wrappedSosClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.ALERT,
                                    startColor = WarmRose,
                                    endColor = SoftCoral,
                                    onClick = onTriggerSos
                                )
                                Surface(
                                    onClick = wrappedSosClick,
                                    shape = RoundedCornerShape(999.dp),
                                    color = WarmRose,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(sosHolder)
                                        .testTag("child_topbar_sos_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = "SOS Emergency Help",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "SOS",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            LanguageBridgePill(
                                activeLanguage = uiState.activeLanguage,
                                locked = uiState.settings.lockLanguageInChildMode,
                                onSelectLanguage = onSelectLanguage,
                                modifier = Modifier.weight(1f, fill = false)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            FloatingIconOrbButton(
                                icon = Icons.Rounded.Lock,
                                contentDescription = stringResource(id = R.string.cd_parent_lock),
                                onClick = onOpenParentMode,
                                accentColor = RadiantPink,
                                tint = RadiantPink,
                                size = 42.dp,
                                modifier = Modifier.testTag("child_parent_lock_button")
                            )
                        }
                    }

                    if (showMessageStrip && uiState.session.activeMessage.isNotBlank()) {
                        val displayMsg = if (uiState.session.messageQueue.size > 1) {
                            uiState.session.messageQueue.joinToString(" • ")
                        } else {
                            uiState.session.activeMessage
                        }
                        ActiveMessageStrip(
                            message = displayMsg,
                            subtitle = uiState.session.activeSubMessage,
                            queueCount = uiState.session.messageQueue.size,
                            isSpeaking = uiState.ttsStatus.isSpeaking,
                            onRepeat = onRepeatMessage,
                            onClear = onClearMessage
                        )
                    }

                    val smsBanner = uiState.session.autoSmsBanner
                    var bannerVisible by remember(smsBanner?.timestampMs, smsBanner?.status) {
                        mutableStateOf(smsBanner != null)
                    }
                    LaunchedEffect(smsBanner?.timestampMs, smsBanner?.status) {
                        if (smsBanner != null && smsBanner.status != AutoSmsBannerStatus.SENDING) {
                            delay(4500L)
                            bannerVisible = false
                        }
                    }
                    AnimatedVisibility(
                        visible = bannerVisible && smsBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        smsBanner?.let { banner ->
                            AutoSmsConfirmationPill(
                                banner = banner,
                                onDismiss = { bannerVisible = false }
                            )
                        }
                    }

                    val buzzerBanner = uiState.session.autoBuzzerBanner
                    var buzzerVisible by remember(buzzerBanner?.timestampMs) {
                        mutableStateOf(buzzerBanner != null)
                    }
                    LaunchedEffect(buzzerBanner?.timestampMs) {
                        if (buzzerBanner != null) {
                            delay(3500L)
                            buzzerVisible = false
                        }
                    }
                    AnimatedVisibility(
                        visible = buzzerVisible && buzzerBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        buzzerBanner?.let { banner ->
                            BuzzerAlertConfirmationPill(
                                banner = banner,
                                onDismiss = { buzzerVisible = false }
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (uiState.settings.showQuickResponseBar) {
                    QuickResponseBar(
                        language = uiState.activeLanguage,
                        lastSelected = uiState.session.lastQuickResponse,
                        onSelect = onQuickResponse
                    )
                }
            }
        ) { innerPadding ->
            content(innerPadding)
        }

        uiState.session.inspectingChangeAlert?.let { alert ->
            ChangeAlertModal(
                alert = alert,
                onSpeak = onSpeakChangeAlert,
                onDismiss = onDismissChangeAlert
            )
        }
    }
}

@Composable
private fun AutoSmsConfirmationPill(
    banner: AutoSmsChildBanner,
    onDismiss: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val (accent, icon) = when (banner.status) {
        AutoSmsBannerStatus.SENDING -> ElectricCyan to Icons.Rounded.MarkEmailRead
        AutoSmsBannerStatus.SENT -> EmeraldBright to Icons.Rounded.CheckCircle
        AutoSmsBannerStatus.COOLDOWN -> SunnyAmber to Icons.Rounded.Schedule
        AutoSmsBannerStatus.SETUP_REQUIRED -> SunnyAmber to Icons.Rounded.ErrorOutline
        AutoSmsBannerStatus.FAILED -> WarmRose to Icons.Rounded.ErrorOutline
    }

    val (smsBannerHolder, wrappedSmsBannerClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = accent,
        endColor = ElectricCyan,
        onClick = onDismiss
    )
    Surface(
        onClick = wrappedSmsBannerClick,
        shape = RoundedCornerShape(999.dp),
        color = palette.surfaceCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .trackRootTapCoordinates(smsBannerHolder)
            .testTag("child_auto_sms_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = banner.messageText,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = banner.messageText,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BuzzerAlertConfirmationPill(
    banner: BuzzerChildBanner,
    onDismiss: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val ledTint = when (banner.ledColor) {
        com.example.bluetooth.HardwareLedColor.YELLOW -> SunnyAmber
        com.example.bluetooth.HardwareLedColor.GREEN -> EmeraldBright
        com.example.bluetooth.HardwareLedColor.BLUE -> com.example.ui.theme.ElectricBlue
        com.example.bluetooth.HardwareLedColor.RED -> WarmRose
        com.example.bluetooth.HardwareLedColor.ALL -> ElectricCyan
        com.example.bluetooth.HardwareLedColor.NONE -> EmeraldBright
    }
    val (buzzerBannerHolder, wrappedBuzzerBannerClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = ledTint,
        endColor = ElectricCyan,
        onClick = onDismiss
    )
    Surface(
        onClick = wrappedBuzzerBannerClick,
        shape = RoundedCornerShape(999.dp),
        color = palette.surfaceCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, ledTint.copy(alpha = 0.78f)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .trackRootTapCoordinates(buzzerBannerHolder)
            .testTag("child_auto_buzzer_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = banner.messageText,
                tint = ledTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${banner.messageText} • ${banner.symbolLabel}",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
