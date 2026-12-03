package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.ElevenLabsVoiceOption
import com.example.ui.components.ContextSwitchRow
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.TalkMateUiState
import kotlin.math.roundToInt

@Composable
fun ParentVoiceSettingsSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onTestVoice: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_voice_settings_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = ElectricBlue,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Voice & Speech Settings", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(
                        text = "Active Engine: ${uiState.ttsStatus.activeEngineLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentPrimary
                    )
                    uiState.ttsStatus.activeLocaleNote?.let { note ->
                        Text(text = note, style = MaterialTheme.typography.bodySmall, color = SunnyAmber)
                    }
                    uiState.ttsStatus.elevenLabsFallbackNote?.let { note ->
                        Text(text = note, style = MaterialTheme.typography.bodySmall, color = SunnyAmber)
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Voice Speed", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${(settings.speechRate * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
                    }
                    Slider(
                        value = settings.speechRate,
                        onValueChange = { rate -> onUpdateSettings { it.copy(speechRate = rate) } },
                        valueRange = 0.55f..1.45f,
                        colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary)
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Voice Pitch", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${(settings.speechPitch * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = RadiantPink)
                    }
                    Slider(
                        value = settings.speechPitch,
                        onValueChange = { pitch -> onUpdateSettings { it.copy(speechPitch = pitch) } },
                        valueRange = 0.7f..1.4f,
                        colors = SliderDefaults.colors(thumbColor = RadiantPink, activeTrackColor = RadiantPink)
                    )

                    SettingsToggleRow(
                        title = "Auto-Speak on Card Tap",
                        subtitle = "Speak phrases aloud automatically when tapped",
                        checked = settings.autoSpeakOnTap,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(autoSpeakOnTap = checked) } }
                    )

                    SettingsToggleRow(
                        title = "Show YES / NO / NOT SURE Bar",
                        subtitle = "Keep quick response bar pinned across Child Mode",
                        checked = settings.showQuickResponseBar,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(showQuickResponseBar = checked) } }
                    )

                    Text("DEFAULT CONTEXT BOARD", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                    ContextSwitchRow(
                        activeContext = settings.activeContext,
                        language = settings.language,
                        onSelectContext = { ctx -> onUpdateSettings { it.copy(activeContextKey = ctx.key) } }
                    )

                    GradientActionButton(
                        text = "Test Voice with Talky",
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        cornerRadius = 999.dp,
                        onClick = onTestVoice,
                        gradientColors = listOf(ElectricCyan, ElectricBlue, RoyalViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_voice_button")
                    )
                }
            }
        }
    }
}

@Composable
fun ParentElevenLabsSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onUpdateSessionKey: (String) -> Unit,
    onTestConnection: () -> Unit,
    onSelectVoice: (ElevenLabsVoiceOption) -> Unit,
    onPreviewVoice: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    val elState = uiState.elevenLabsState
    var proxyUrlInput by remember { mutableStateOf(settings.elevenLabsBackendUrl) }
    var sessionKeyInput by remember { mutableStateOf(elState.sessionApiKey) }

    LaunchedEffect(settings.elevenLabsBackendUrl) {
        if (proxyUrlInput != settings.elevenLabsBackendUrl) proxyUrlInput = settings.elevenLabsBackendUrl
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_elevenlabs_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = RadiantPink,
                accentEnd = SoftViolet,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = RadiantPink)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ElevenLabs Voice API Centre", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }

                    SettingsToggleRow(
                        title = "Enable ElevenLabs AI Voice",
                        subtitle = "Uses ElevenLabs online with automatic native Android TTS fallback when offline",
                        checked = settings.elevenLabsEnabled,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(elevenLabsEnabled = checked) } },
                        testTag = "elevenlabs_enable_switch"
                    )

                    TalkMateTextField(
                        value = proxyUrlInput,
                        onValueChange = {
                            proxyUrlInput = it
                            onUpdateSettings { s -> s.copy(elevenLabsBackendUrl = it.trim()) }
                        },
                        label = "HTTPS Voice Proxy URL (Recommended)",
                        testTag = "elevenlabs_proxy_input"
                    )

                    TalkMateTextField(
                        value = sessionKeyInput,
                        onValueChange = {
                            sessionKeyInput = it
                            onUpdateSessionKey(it)
                        },
                        label = "Runtime Session Key (In-Memory Only — Never Stored)",
                        testTag = "elevenlabs_session_key_input"
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.dp, if (elState.isConnected) EmeraldBright else palette.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (elState.isTesting) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.accentPrimary)
                            } else {
                                Icon(
                                    imageVector = if (elState.isConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (elState.isConnected) EmeraldBright else palette.accentPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(elState.statusMessage, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GradientActionButton(
                            text = "Test Connection",
                            icon = Icons.Rounded.Refresh,
                            cornerRadius = 999.dp,
                            onClick = onTestConnection,
                            gradientColors = listOf(ElectricCyan, ElectricBlue),
                            modifier = Modifier.weight(1f).testTag("elevenlabs_test_button")
                        )
                        GradientActionButton(
                            text = "Preview Voice",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            cornerRadius = 999.dp,
                            onClick = onPreviewVoice,
                            gradientColors = listOf(RadiantPink, RoyalViolet),
                            modifier = Modifier.weight(1f).testTag("elevenlabs_preview_button")
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = SoftViolet,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Voice Tuning • Selected: ${settings.elevenLabsVoiceName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text("Speed: ${(settings.elevenLabsSpeed * 100).roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Slider(
                        value = settings.elevenLabsSpeed,
                        onValueChange = { v -> onUpdateSettings { it.copy(elevenLabsSpeed = v) } },
                        valueRange = 0.7f..1.2f
                    )
                    Text("Stability: ${(settings.elevenLabsStability * 100).roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Slider(
                        value = settings.elevenLabsStability,
                        onValueChange = { v -> onUpdateSettings { it.copy(elevenLabsStability = v) } },
                        valueRange = 0.0f..1.0f
                    )
                    Text("Similarity: ${(settings.elevenLabsSimilarity * 100).roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Slider(
                        value = settings.elevenLabsSimilarity,
                        onValueChange = { v -> onUpdateSettings { it.copy(elevenLabsSimilarity = v) } },
                        valueRange = 0.0f..1.0f
                    )
                }
            }
        }

        if (elState.voices.isNotEmpty()) {
            item {
                Text("AVAILABLE VOICES (${elState.voices.size})", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
            }
            items(elState.voices, key = { it.voiceId }) { voice ->
                val selected = voice.voiceId == settings.elevenLabsVoiceId
                val (voiceHolder, wrappedVoiceClick) = rememberTalkMateTapAction(
                    kind = HapticEventKind.BUTTON,
                    startColor = palette.accentPrimary,
                    endColor = RadiantPink,
                    onClick = { onSelectVoice(voice) }
                )
                Surface(
                    onClick = wrappedVoiceClick,
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) palette.accentPrimary.copy(alpha = 0.2f) else palette.surfaceCard,
                    border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .trackRootTapCoordinates(voiceHolder)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(voice.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            if (voice.category.isNotBlank()) {
                                Text(voice.category, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = EmeraldBright)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
