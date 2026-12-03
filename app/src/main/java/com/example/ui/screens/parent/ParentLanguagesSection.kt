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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.AppLanguage
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun ParentLanguagesSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onTestVoice: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_languages_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = MintTeal,
                accentEnd = ElectricCyan,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = MintTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("8-Language Voice & Subtitle Bridge", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }

                    SettingsToggleRow(
                        title = "Show English Subtitles",
                        subtitle = "Display English meaning underneath localized cards",
                        checked = settings.showEnglishSubtitle,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(showEnglishSubtitle = checked) } }
                    )

                    SettingsToggleRow(
                        title = "Lock Language Switch in Child Mode",
                        subtitle = "Keep language fixed while child uses TalkMate",
                        checked = settings.lockLanguageInChildMode,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(lockLanguageInChildMode = checked) } }
                    )

                    uiState.ttsStatus.activeLocaleNote?.let { note ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SunnyAmber.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = SunnyAmber,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    GradientActionButton(
                        text = "Speak Greeting in ${settings.language.displayName}",
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        cornerRadius = 999.dp,
                        onClick = onTestVoice,
                        gradientColors = listOf(MintTeal, ElectricBlue, RoyalViolet),
                        modifier = Modifier.fillMaxWidth().testTag("language_test_voice_button")
                    )
                }
            }
        }

        items(AppLanguage.entries, key = { it.code }) { lang ->
            val selected = settings.language == lang
            Surface(
                onClick = { onUpdateSettings { it.copy(languageCode = lang.code, elevenLabsLanguageCode = lang.code) } },
                shape = RoundedCornerShape(22.dp),
                color = if (selected) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCard,
                border = BorderStroke(1.4.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                shadowElevation = if (selected) 8.dp else 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_lang_${lang.code}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(lang.shortBadge, style = MaterialTheme.typography.titleSmall, color = palette.accentPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lang.displayName} • ${lang.nativeName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = lang.elevenLabsCompatibilityNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected language", tint = EmeraldBright)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
