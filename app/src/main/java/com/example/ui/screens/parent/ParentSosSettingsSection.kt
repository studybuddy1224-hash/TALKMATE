package com.example.ui.screens.parent

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import kotlin.math.roundToInt

@Composable
fun ParentSosSettingsSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onTriggerSos: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onUpdateSettings { it.copy(sosShareLocation = granted) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_sos_settings_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = WarmRose,
                accentEnd = SunnyAmber,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("SOS Emergency Configuration", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)

                    SettingsToggleRow(
                        title = "Show SOS Button in Child Mode",
                        subtitle = "Allows child or aide to trigger the SOS countdown modal directly",
                        checked = settings.sosEnabledInChildMode,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(sosEnabledInChildMode = c) } }
                    )

                    SettingsToggleRow(
                        title = "Attach Approximate Location",
                        subtitle = "Requests Android Coarse Location permission only when enabled",
                        checked = settings.sosShareLocation,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } else {
                                onUpdateSettings { it.copy(sosShareLocation = false) }
                            }
                        }
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cancel Countdown Window", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${settings.sosCountdownSeconds} seconds", style = MaterialTheme.typography.labelMedium, color = WarmRose)
                    }
                    Slider(
                        value = settings.sosCountdownSeconds.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(sosCountdownSeconds = v.roundToInt().coerceIn(3, 15)) } },
                        valueRange = 3f..15f
                    )

                    TalkMateTextField(
                        value = settings.sosDefaultMessage,
                        onValueChange = { msg -> onUpdateSettings { it.copy(sosDefaultMessage = msg) } },
                        label = "SOS Emergency Message",
                        singleLine = false
                    )

                    GradientActionButton(
                        text = "Test SOS Countdown Dialog",
                        icon = Icons.Rounded.Warning,
                        onClick = onTriggerSos,
                        gradientColors = listOf(WarmRose, RadiantPink),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("test_sos_countdown_button")
                    )

                    ExpandableHelpPill(
                        label = "Important OS SOS Info",
                        body = stringResource(id = R.string.os_sos_limitation_note),
                        accentColor = palette.accentPrimary
                    )
                }
            }
        }
    }
}
