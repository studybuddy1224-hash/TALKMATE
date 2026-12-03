package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ParentSection
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.haptics.HapticStrength
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import kotlin.math.roundToInt

@Composable
fun ParentOverviewDashboardSection(
    uiState: TalkMateUiState,
    accountEmail: String,
    onSelectSection: (ParentSection) -> Unit,
    onTriggerSos: () -> Unit
) {
    val palette = LocalTalkMatePalette.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_overview_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = RadiantPink,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "FAMILY STATUS OVERVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentPrimary
                    )
                    Text(
                        text = "Active Child: ${uiState.profile.name} (${uiState.allProfiles.size} profile${if (uiState.allProfiles.size == 1) "" else "s"})",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Account: ${accountEmail.ifBlank { "Parent Session Active" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "Language",
                            value = uiState.activeLanguage.displayName,
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "Theme",
                            value = uiState.themeMode.label.replace(" Mode", ""),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "Speech Engine",
                            value = if (uiState.settings.elevenLabsEnabled) "ElevenLabs + Fallback" else "Android Offline TTS",
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "Sound Monitor",
                            value = if (uiState.soundMonitorState.isMonitoring) {
                                "${uiState.soundMonitorState.currentDb} dB Live"
                            } else "Stopped (${uiState.settings.soundMonitorThresholdDb} dB)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "BLE Buzzer",
                            value = uiState.buzzerConnectionState.deviceName.ifBlank {
                                uiState.buzzerConnectionState.status.label
                            },
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "Auto-SMS",
                            value = if (uiState.settings.autoSmsOnSymbolTapEnabled) "Active" else "Paused",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "Devices",
                            value = "${uiState.externalDevices.size} detected",
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "Music Centre",
                            value = if (uiState.musicPlayerState.isPlaying) {
                                uiState.musicPlayerState.currentTrack?.title ?: "Playing"
                            } else "${uiState.musicTracks.size} tracks",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val hStrength = HapticStrength.fromKey(uiState.settings.hapticStrength)
                        StatusChip(
                            label = "Haptics",
                            value = if (!uiState.settings.hapticEnabled || hStrength == HapticStrength.OFF || uiState.settings.hapticLevel <= 0.02f) {
                                "Off"
                            } else {
                                "${hStrength.label} (${(uiState.settings.hapticLevel * 100).roundToInt()}%)"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "UI Style",
                            value = TalkMateOsStyle.fromKey(uiState.settings.osDesignStyle).label.removePrefix("TalkMate "),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "Child Games",
                            value = if (uiState.settings.childGamesEnabled) "Enabled" else "Paused",
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = "Spotify Music",
                            value = if (uiState.settings.spotifyEnabled) "${uiState.spotifyLinks.size} approved" else "Hidden",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    GradientActionButton(
                        text = "Emergency SOS Trigger",
                        icon = Icons.Rounded.Warning,
                        cornerRadius = 999.dp,
                        onClick = onTriggerSos,
                        gradientColors = listOf(WarmRose, RadiantPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_dashboard_sos_button")
                    )
                }
            }
        }

        item {
            Text(
                text = "PARENT CONTROLS",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentPrimary
            )
        }

        val sections = ParentSection.entries.filter { it != ParentSection.DASHBOARD }
        items(sections.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { section ->
                    val accent = sectionColor(section)
                    GlassCard(
                        onClick = { onSelectSection(section) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("overview_card_${section.key.lowercase()}"),
                        accentStart = accent,
                        accentEnd = ElectricBlue,
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.28f), ElectricBlue.copy(alpha = 0.18f))))
                                    .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sectionIcon(section),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = section.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("parent_overview_brand_footer"),
                accentStart = ElectricCyan,
                accentEnd = SoftViolet,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(id = R.string.app_tagline),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.creator_credit),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun StatusChip(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalTalkMatePalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCardElevated,
        border = BorderStroke(1.dp, palette.borderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

fun sectionIcon(section: ParentSection): ImageVector = when (section) {
    ParentSection.DASHBOARD -> Icons.Rounded.Tune
    ParentSection.CHILD_PROFILES -> Icons.Rounded.Badge
    ParentSection.SYMBOLS -> Icons.Rounded.AutoAwesome
    ParentSection.VOICE_SETTINGS -> Icons.Rounded.RecordVoiceOver
    ParentSection.ELEVENLABS -> Icons.Rounded.GraphicEq
    ParentSection.LANGUAGES -> Icons.Rounded.Translate
    ParentSection.EMERGENCY_CONTACTS -> Icons.Rounded.Contacts
    ParentSection.SMS_NOTIFICATIONS -> Icons.Rounded.Sms
    ParentSection.SOS_SETTINGS -> Icons.Rounded.Warning
    ParentSection.BUZZER_SETUP -> Icons.Rounded.NotificationsActive
    ParentSection.EXTERNAL_DEVICES -> Icons.Rounded.DevicesOther
    ParentSection.MUSIC_CENTRE -> Icons.Rounded.MusicNote
    ParentSection.SOUND_MONITOR -> Icons.Rounded.GraphicEq
    ParentSection.GUIDE_VIDEOS -> Icons.Rounded.PlayCircle
    ParentSection.SURVEYS -> Icons.Rounded.Poll
    ParentSection.FEEDBACK -> Icons.Rounded.Feedback
    ParentSection.THEME_SETTINGS -> Icons.Rounded.Brightness6
    ParentSection.ACCOUNT_SETTINGS -> Icons.Rounded.AccountCircle
}

internal fun sectionColor(section: ParentSection) = when (section) {
    ParentSection.DASHBOARD -> ElectricCyan
    ParentSection.CHILD_PROFILES -> ElectricCyan
    ParentSection.SYMBOLS -> SoftViolet
    ParentSection.VOICE_SETTINGS -> ElectricBlue
    ParentSection.ELEVENLABS -> RadiantPink
    ParentSection.LANGUAGES -> MintTeal
    ParentSection.EMERGENCY_CONTACTS -> SunnyAmber
    ParentSection.SMS_NOTIFICATIONS -> ElectricCyan
    ParentSection.SOS_SETTINGS -> WarmRose
    ParentSection.BUZZER_SETUP -> SunnyAmber
    ParentSection.EXTERNAL_DEVICES -> ElectricCyan
    ParentSection.MUSIC_CENTRE -> RadiantPink
    ParentSection.SOUND_MONITOR -> EmeraldBright
    ParentSection.GUIDE_VIDEOS -> SoftViolet
    ParentSection.SURVEYS -> SunnyAmber
    ParentSection.FEEDBACK -> RadiantPink
    ParentSection.THEME_SETTINGS -> RoyalViolet
    ParentSection.ACCOUNT_SETTINGS -> EmeraldBright
}
