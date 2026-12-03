package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.HapticStrength
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SymbolSizePreset
import com.example.ui.theme.SymbolSpacingPreset
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import kotlin.math.roundToInt

@Composable
fun ParentThemeSettingsSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    val haptics = LocalTalkMateHaptics.current
    var hapticPreviewMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_theme_settings_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SoftViolet,
                accentEnd = ElectricCyan,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = palette.accentPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Appearance & Sensory Theme", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }

                    ThemeMode.entries.forEach { mode ->
                        val selected = uiState.themeMode == mode
                        val (modeHolder, wrappedModeClick) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = palette.accentPrimary,
                            endColor = SoftViolet,
                            onClick = { onUpdateSettings { it.copy(themeMode = mode.key) } }
                        )
                        Surface(
                            onClick = wrappedModeClick,
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                            border = BorderStroke(1.4.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                            shadowElevation = if (selected) 6.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .trackRootTapCoordinates(modeHolder)
                                .testTag("theme_mode_${mode.key.lowercase()}")
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    val sub = when (mode) {
                                        ThemeMode.DARK -> "Deep cosmic navy & soft glowing glass cards"
                                        ThemeMode.LIGHT -> "Crisp sky daylight palette for bright rooms"
                                        ThemeMode.SYSTEM -> "Automatically follow device Dark / Light setting"
                                    }
                                    Text(sub, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected theme", tint = EmeraldBright)
                                }
                            }
                        }
                    }

                    SettingsToggleRow(
                        title = "High Contrast Mode",
                        subtitle = "Strengthen borders and text contrast for easier reading",
                        checked = settings.highContrastMode,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(highContrastMode = c) } },
                        testTag = "high_contrast_switch"
                    )
                    SettingsToggleRow(
                        title = "Large Text Accessibility",
                        subtitle = "Increase label and button typography sizes",
                        checked = settings.largeTextMode,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(largeTextMode = c) } }
                    )
                    SettingsToggleRow(
                        title = "Calm Reduced Motion Mode",
                        subtitle = "Disable animated theme fades, bubble bursts & ambient shimmer",
                        checked = settings.calmReducedMotion,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(calmReducedMotion = c) } }
                    )

                    Text(
                        text = "Animation & Bubble Intensity",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    val activeIntensity = AnimationIntensity.fromKey(settings.animationIntensity)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimationIntensity.entries.forEach { intensity ->
                            val selected = activeIntensity == intensity
                            val (animHolder, wrappedAnimClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = ElectricCyan,
                                endColor = SoftViolet,
                                onClick = { onUpdateSettings { it.copy(animationIntensity = intensity.key) } }
                            )
                            Surface(
                                onClick = wrappedAnimClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(animHolder)
                                    .testTag("anim_intensity_${intensity.key.lowercase()}")
                            ) {
                                Text(
                                    text = intensity.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                    if (settings.calmReducedMotion) {
                        Text(
                            text = "Calm Reduced Motion is active — animations & floating bubbles stay off for sensory comfort.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldBright
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("haptic_settings_card"),
                accentStart = ElectricCyan,
                accentEnd = EmeraldBright,
                cornerRadius = 24.dp,
                isHighlighted = settings.hapticEnabled,
                contentPadding = PaddingValues(16.dp)
            ) {
                val activeStrength = if (!settings.hapticEnabled) {
                    HapticStrength.OFF
                } else {
                    HapticStrength.fromKey(settings.hapticStrength)
                }
                val percentText = if (settings.hapticEnabled) {
                    "${(settings.hapticLevel.coerceIn(0f, 1f) * 100).roundToInt()}%"
                } else {
                    "Off"
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = EmeraldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Haptic Feedback & Strength",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }

                    SettingsToggleRow(
                        title = "Enable Haptic Feedback",
                        subtitle = "Tactile vibration for symbol selections, buttons & navigation",
                        checked = settings.hapticEnabled,
                        onCheckedChange = { enabled ->
                            hapticPreviewMessage = null
                            if (enabled) {
                                val currentStrength = HapticStrength.fromKey(settings.hapticStrength)
                                val restoredStrength = if (currentStrength == HapticStrength.OFF || settings.hapticLevel <= 0.02f) {
                                    HapticStrength.MEDIUM
                                } else {
                                    currentStrength
                                }
                                val restoredLevel = if (settings.hapticLevel <= 0.02f) {
                                    restoredStrength.defaultLevel
                                } else {
                                    settings.hapticLevel.coerceIn(0.05f, 1.0f)
                                }
                                onUpdateSettings {
                                    it.copy(
                                        hapticEnabled = true,
                                        hapticStrength = restoredStrength.key,
                                        hapticLevel = restoredLevel
                                    )
                                }
                                haptics.performPreview(restoredStrength, restoredLevel, HapticEventKind.TOGGLE)
                            } else {
                                onUpdateSettings { it.copy(hapticEnabled = false) }
                            }
                        },
                        testTag = "haptic_feedback_switch"
                    )

                    Text(
                        text = "Preset Strength",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HapticStrength.entries.forEach { preset ->
                            val selected = activeStrength == preset
                            val (presetHolder, wrappedPresetClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = EmeraldBright,
                                endColor = ElectricCyan,
                                onClick = {
                                    hapticPreviewMessage = null
                                    if (preset == HapticStrength.OFF) {
                                        onUpdateSettings {
                                            it.copy(
                                                hapticEnabled = false,
                                                hapticStrength = HapticStrength.OFF.key,
                                                hapticLevel = 0f
                                            )
                                        }
                                    } else {
                                        onUpdateSettings {
                                            it.copy(
                                                hapticEnabled = true,
                                                hapticStrength = preset.key,
                                                hapticLevel = preset.defaultLevel
                                            )
                                        }
                                        haptics.performPreview(preset, preset.defaultLevel, HapticEventKind.BUTTON)
                                    }
                                }
                            )
                            Surface(
                                onClick = wrappedPresetClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) EmeraldBright.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) EmeraldBright else palette.borderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(presetHolder)
                                    .testTag("haptic_strength_${preset.key.lowercase()}")
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fine Vibration Strength",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = percentText,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (settings.hapticEnabled) EmeraldBright else palette.textSecondary,
                            modifier = Modifier.testTag("haptic_strength_percent_text")
                        )
                    }

                    Slider(
                        value = if (settings.hapticEnabled) settings.hapticLevel.coerceIn(0.05f, 1.0f) else 0.05f,
                        onValueChange = { raw ->
                            val clamped = raw.coerceIn(0.05f, 1.0f)
                            val derived = HapticStrength.fromLevel(clamped).let {
                                if (it == HapticStrength.OFF) HapticStrength.GENTLE else it
                            }
                            hapticPreviewMessage = null
                            onUpdateSettings {
                                it.copy(
                                    hapticEnabled = true,
                                    hapticStrength = derived.key,
                                    hapticLevel = clamped
                                )
                            }
                        },
                        onValueChangeFinished = {
                            if (settings.hapticEnabled) {
                                val current = HapticStrength.fromLevel(settings.hapticLevel)
                                haptics.performPreview(current, settings.hapticLevel, HapticEventKind.BUTTON)
                            }
                        },
                        valueRange = 0.05f..1.0f,
                        enabled = settings.hapticEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldBright,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = palette.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("haptic_strength_slider")
                    )

                    GradientActionButton(
                        text = "Test Haptic Feedback",
                        icon = Icons.Rounded.Vibration,
                        enabled = settings.hapticEnabled && settings.hapticLevel > 0.02f,
                        onClick = {
                            val currentStrength = HapticStrength.fromKey(settings.hapticStrength)
                            haptics.performPreview(currentStrength, settings.hapticLevel, HapticEventKind.SYMBOL)
                            hapticPreviewMessage = "Tested ${currentStrength.label} (${(settings.hapticLevel * 100).roundToInt()}%) symbol pulse"
                        },
                        gradientColors = listOf(EmeraldSuccess, ElectricCyan),
                        cornerRadius = 999.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_haptic_button")
                    )

                    hapticPreviewMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldBright,
                            modifier = Modifier.testTag("haptic_preview_feedback")
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("os_style_settings_card"),
                accentStart = ElectricCyan,
                accentEnd = RoyalViolet,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                val activeOsStyle = TalkMateOsStyle.fromKey(settings.osDesignStyle)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Interface Design Style",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "Choose iOS-inspired frosted depth, Material 3 Expressive Android cards, or the signature Fusion blend.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    TalkMateOsStyle.entries.forEach { style ->
                        val selected = activeOsStyle == style
                        val (styleHolder, wrappedStyleClick) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = ElectricCyan,
                            endColor = RoyalViolet,
                            onClick = { onUpdateSettings { it.copy(osDesignStyle = style.key) } }
                        )
                        Surface(
                            onClick = wrappedStyleClick,
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                            border = BorderStroke(1.4.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                            shadowElevation = if (selected) 6.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .trackRootTapCoordinates(styleHolder)
                                .testTag("os_style_${style.key.lowercase()}")
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(style.label, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text(style.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected OS style", tint = EmeraldBright)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("symbol_layout_settings_card"),
                accentStart = SoftViolet,
                accentEnd = EmeraldBright,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                val activeSize = SymbolSizePreset.fromKey(settings.symbolSizePreset)
                val activeSpacing = SymbolSpacingPreset.fromKey(settings.symbolSpacingPreset)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, tint = SoftViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Symbol Size & Spacing",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }

                    Text("Card Size", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SymbolSizePreset.entries.forEach { preset ->
                            val selected = activeSize == preset
                            val (sizeHolder, wrappedSizeClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = SoftViolet,
                                endColor = ElectricCyan,
                                onClick = { onUpdateSettings { it.copy(symbolSizePreset = preset.key) } }
                            )
                            Surface(
                                onClick = wrappedSizeClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SoftViolet.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) SoftViolet else palette.borderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(sizeHolder)
                                    .testTag("symbol_size_${preset.key.lowercase()}")
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    Text("Grid Spacing", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SymbolSpacingPreset.entries.forEach { preset ->
                            val selected = activeSpacing == preset
                            val (spacingHolder, wrappedSpacingClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = EmeraldBright,
                                endColor = ElectricCyan,
                                onClick = { onUpdateSettings { it.copy(symbolSpacingPreset = preset.key) } }
                            )
                            Surface(
                                onClick = wrappedSpacingClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) EmeraldBright.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) EmeraldBright else palette.borderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(spacingHolder)
                                    .testTag("symbol_spacing_${preset.key.lowercase()}")
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentAccountSecuritySection(
    uiState: TalkMateUiState,
    accountName: String,
    accountEmail: String,
    onSignOut: () -> Unit,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onDeleteAllPhotos: () -> Unit,
    onResetDefaults: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }
    var showDeletePhotosDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_account_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = EmeraldBright,
                accentEnd = ElectricCyan,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Parent Account & Session", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(
                        text = accountName.ifBlank { "Parent Account" },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accentPrimary
                    )
                    Text(
                        text = accountEmail.ifBlank { "Authenticated via Google Sign-In" },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    ExpandableHelpPill(
                        label = "Google Sign-In Info",
                        body = "Email/Password sign-in & password reset links are not enabled on this Firebase project; Google Sign-In persists your session safely across launches.",
                        accentColor = palette.accentPrimary
                    )

                    GradientActionButton(
                        text = "Sign Out of Parent Account",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        onClick = onSignOut,
                        gradientColors = listOf(WarmRose, RoyalViolet),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("parent_child_access_controls_card"),
                accentStart = ElectricCyan,
                accentEnd = SoftViolet,
                cornerRadius = 24.dp,
                isHighlighted = settings.childGamesEnabled,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Child Games & Music Access", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }
                    SettingsToggleRow(
                        title = "Enable Poki Games in Child Mode",
                        subtitle = "Show the calm Games tile and curated Poki library on the child dashboard",
                        checked = settings.childGamesEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(childGamesEnabled = c) } },
                        testTag = "parent_child_games_switch"
                    )
                    SettingsToggleRow(
                        title = "Enable Music Centre in Child Mode",
                        subtitle = "Allow child access to offline calming soundscapes and approved music",
                        checked = settings.childMusicEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(childMusicEnabled = c) } },
                        testTag = "parent_child_music_switch"
                    )
                    SettingsToggleRow(
                        title = "Enable Spotify Playlists & Embeds",
                        subtitle = "Allow curated parent-approved Spotify embeds inside the Music page",
                        checked = settings.spotifyEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(spotifyEnabled = c) } },
                        testTag = "parent_spotify_enabled_switch"
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = EmeraldBright,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Parent PIN & Privacy Controls", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }

                    SettingsToggleRow(
                        title = "Require Parent PIN",
                        subtitle = "Protect Parent Mode settings with a 4-digit PIN",
                        checked = settings.pinEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(pinEnabled = c) } }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TalkMateTextField(
                            value = newPin,
                            onValueChange = { input ->
                                if (input.length <= 4 && input.all { it.isDigit() }) {
                                    newPin = input
                                    pinFeedback = null
                                }
                            },
                            label = "New 4-Digit PIN",
                            modifier = Modifier.weight(1f),
                            testTag = "new_pin_input"
                        )
                        TalkMateTextField(
                            value = confirmPin,
                            onValueChange = { input ->
                                if (input.length <= 4 && input.all { it.isDigit() }) {
                                    confirmPin = input
                                    pinFeedback = null
                                }
                            },
                            label = "Confirm PIN",
                            modifier = Modifier.weight(1f),
                            testTag = "confirm_pin_input"
                        )
                    }

                    pinFeedback?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (msg.startsWith("PIN updated")) EmeraldBright else WarmRose
                        )
                    }

                    GradientActionButton(
                        text = "Update Parent PIN",
                        icon = Icons.Rounded.Lock,
                        enabled = newPin.length == 4 && confirmPin.length == 4,
                        onClick = {
                            if (newPin != confirmPin) {
                                pinFeedback = "PINs do not match."
                            } else {
                                onUpdateSettings { it.copy(parentPin = newPin, pinEnabled = true) }
                                newPin = ""
                                confirmPin = ""
                                pinFeedback = "PIN updated successfully!"
                            }
                        },
                        gradientColors = listOf(EmeraldSuccess, ElectricCyan),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("update_pin_button")
                    )

                    ExpandableHelpPill(
                        label = stringResource(id = R.string.privacy_pledge_title),
                        body = stringResource(id = R.string.privacy_pledge_body),
                        icon = Icons.Rounded.Shield,
                        accentColor = EmeraldBright
                    )

                    val (clearPhotosHolder, wrappedClearPhotosClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = WarmRose,
                        endColor = RoyalViolet,
                        onClick = { showDeletePhotosDialog = true }
                    )
                    val (resetAllHolder, wrappedResetAllClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = ElectricCyan,
                        endColor = SoftViolet,
                        onClick = { showResetDialog = true }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = wrappedClearPhotosClick,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmRose.copy(alpha = 0.2f), contentColor = WarmRose),
                            border = BorderStroke(1.dp, WarmRose.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .trackRootTapCoordinates(clearPhotosHolder)
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Photos", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = wrappedResetAllClick,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.surfaceCardElevated, contentColor = palette.textPrimary),
                            border = BorderStroke(1.dp, palette.borderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .trackRootTapCoordinates(resetAllHolder)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset All", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    if (showDeletePhotosDialog) {
        AlertDialog(
            onDismissRequest = { showDeletePhotosDialog = false },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete All Personal Photos?", color = palette.textPrimary) },
            text = { Text("This removes all My World photo cards and deletes saved photo files from private device storage.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDeletePhotosDialog = false
                    onDeleteAllPhotos()
                }) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePhotosDialog = false }) { Text("Cancel", color = palette.accentPrimary) }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = palette.surfaceDialog,
            title = { Text("Reset TalkMate to Defaults?", color = palette.textPrimary) },
            text = { Text("This restores default routine items, resets Parent PIN back to 1234, and clears custom vocabulary and personal photos.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetDefaults()
                }) { Text("Reset", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel", color = palette.accentPrimary) }
            }
        )
    }
}
