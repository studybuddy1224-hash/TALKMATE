package com.example.ui.screens.parent

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun ParentSoundMonitorSection(
    uiState: TalkMateUiState,
    onStartMonitor: () -> Unit,
    onStopMonitor: () -> Unit,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onClearAlerts: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val context = LocalContext.current
    val monitor = uiState.soundMonitorState
    val settings = uiState.settings

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val audioGranted = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (audioGranted) {
            onStartMonitor()
        }
    }

    fun requestPermissionsAndStart() {
        val perms = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_sound_monitor_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (monitor.isMonitoring) {
            item {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = WarmRose.copy(alpha = 0.18f),
                    border = BorderStroke(1.4.dp, WarmRose),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().testTag("mic_active_banner")
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = WarmRose)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.sound_monitor_mic_active),
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmRose
                        )
                    }
                }
            }
        }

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = EmeraldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Room Sound Monitor", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("LIVE AMBIENT LEVEL", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                            Text(
                                text = "${monitor.currentDb} dB",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (monitor.currentDb >= settings.soundMonitorThresholdDb) WarmRose else EmeraldBright
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("SESSION PEAK", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text("${monitor.peakDb} dB", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (monitor.currentDb / 110f).coerceIn(0f, 1f) },
                        color = if (monitor.currentDb >= settings.soundMonitorThresholdDb) WarmRose else EmeraldBright,
                        trackColor = palette.surfaceCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )

                    Text(monitor.statusLabel, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    monitor.errorMessage?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = WarmRose)
                    }

                    GradientActionButton(
                        text = if (monitor.isMonitoring) "Stop Room Sound Monitor" else "Start Live Room Monitor",
                        icon = if (monitor.isMonitoring) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        onClick = { if (monitor.isMonitoring) onStopMonitor() else requestPermissionsAndStart() },
                        gradientColors = if (monitor.isMonitoring) listOf(WarmRose, SunnyAmber) else listOf(EmeraldSuccess, ElectricCyan),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("toggle_sound_monitor_button")
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Alert Threshold", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${settings.soundMonitorThresholdDb} dB", style = MaterialTheme.typography.labelMedium, color = SunnyAmber)
                    }
                    Slider(
                        value = settings.soundMonitorThresholdDb.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(soundMonitorThresholdDb = v.roundToInt().coerceIn(30, 110)) } },
                        valueRange = 30f..110f
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Mic Sensitivity Gain", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${String.format("%.1f", settings.soundMonitorSensitivity)}x", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
                    }
                    Slider(
                        value = settings.soundMonitorSensitivity,
                        onValueChange = { v -> onUpdateSettings { it.copy(soundMonitorSensitivity = v) } },
                        valueRange = 0.2f..1.8f
                    )

                    SettingsToggleRow(
                        title = "Post Local Android Notifications",
                        subtitle = "Show alert notification when threshold is crossed",
                        checked = settings.soundMonitorAlertsEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(soundMonitorAlertsEnabled = c) } }
                    )

                    ExpandableHelpPill(
                        label = "Monitoring Privacy Note",
                        body = stringResource(id = R.string.sound_monitor_disclaimer),
                        accentColor = palette.accentPrimary
                    )
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ALERT HISTORY (${uiState.soundAlerts.size})", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
                if (uiState.soundAlerts.isNotEmpty()) {
                    TextButton(onClick = onClearAlerts) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = WarmRose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = WarmRose)
                    }
                }
            }
        }

        items(uiState.soundAlerts, key = { it.id }) { alert ->
            GlassCard(modifier = Modifier.fillMaxWidth(), accentStart = SunnyAmber, accentEnd = WarmRose, cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(alert.alertType, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${alert.decibelLevel} dB", style = MaterialTheme.typography.labelMedium, color = WarmRose)
                    }
                    Text(alert.summary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text(DateFormat.getTimeInstance().format(Date(alert.createdAt)), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
        }
    }
}
