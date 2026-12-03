package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose

fun ledDisplayColor(led: HardwareLedColor): Color = when (led) {
    HardwareLedColor.YELLOW -> SunnyAmber
    HardwareLedColor.GREEN -> EmeraldBright
    HardwareLedColor.BLUE -> ElectricBlue
    HardwareLedColor.RED -> WarmRose
    HardwareLedColor.ALL -> ElectricCyan
    HardwareLedColor.NONE -> Color.Gray
}

@Composable
fun Esp32HardwareTelemetryCard(
    ble: BuzzerConnectionState,
    onRequestStatus: () -> Unit,
    onPing: () -> Unit,
    onRefreshRssi: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val isConnected = ble.status == BuzzerConnectionStatus.CONNECTED
    val hw = ble.hardwareStatus
    val ack = ble.latestAck

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = ElectricCyan,
        accentEnd = SoftViolet,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Memory, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ESP32 Hardware Telemetry & ACK",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (isConnected) {
                    OutlinedButton(
                        onClick = onRefreshRssi,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("esp32_refresh_rssi_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh RSSI", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryChip(
                    label = "Hardware",
                    value = when {
                        !isConnected -> "Offline"
                        hw?.online == true -> "Online (${hw.firmwareVersion.ifBlank { "ESP32" }})"
                        ble.protocolType == BuzzerProtocolType.CLASSIC_SPP -> "Classic SPP Connected"
                        ble.protocolType == BuzzerProtocolType.TALKMATE_ESP32 -> "Connected"
                        else -> ble.protocolType.label
                    },
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    label = if (ble.protocolType == BuzzerProtocolType.CLASSIC_SPP) "SPP Socket" else "Signal / MTU",
                    value = if (ble.protocolType == BuzzerProtocolType.CLASSIC_SPP) {
                        "RFCOMM 00001101"
                    } else {
                        "${ble.rssiDbm?.let { "$it dBm" } ?: "—"} • MTU ${ble.negotiatedMtu}"
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryChip(
                    label = "Active LED",
                    value = hw?.activeLed?.label ?: (ack?.activeLed?.label ?: if (ble.protocolType == BuzzerProtocolType.CLASSIC_SPP) "Serial Controlled" else "Off"),
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    label = "Buzzer State",
                    value = when {
                        !isConnected -> "Off"
                        hw?.buzzerActive == true || ack?.buzzerActive == true -> "BUZZING"
                        hw?.quietMode == true -> "Quiet Mode"
                        else -> "Standby"
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            if (isConnected && ble.protocolType == BuzzerProtocolType.TALKMATE_ESP32) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRequestStatus,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("esp32_get_status_button")
                    ) {
                        Text("Get Status")
                    }
                    OutlinedButton(
                        onClick = onPing,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("esp32_ping_button")
                    ) {
                        Text("Ping ESP32")
                    }
                }
            }

            if (!ble.lastHardwareResponse.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceCardElevated,
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("esp32_serial_reply_card")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "ESP32 response",
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ESP32 Serial Response",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = ble.lastHardwareResponse,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (ack != null) {
                val ackAccent = if (ack.isSuccess) EmeraldBright else WarmRose
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceCardElevated,
                    border = BorderStroke(1.dp, ackAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("esp32_latest_ack_card")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (ack.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = "Hardware acknowledgement",
                            tint = ackAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Latest ACK: ${ack.status} (${ack.commandId})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${ack.message} • LED: ${ack.activeLed.label} • Buzzer: ${if (ack.buzzerActive) "ON" else "OFF"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (ble.protocolType == BuzzerProtocolType.CLASSIC_SPP) {
                        "Classic SPP Commands: TEST\\n • ALERT\\n • STOP\\n (UUID 00001101)"
                    } else {
                        "Pin Map: Yellow=D33 • Green=D26 • Blue=D27 • Red=D14 • Active Buzzer=D25"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Esp32InteractiveTestCard(
    isConnected: Boolean,
    isSending: Boolean,
    onTestAll: () -> Unit,
    onTestLed: (HardwareLedColor) -> Unit,
    onTestBuzzer: () -> Unit,
    onStopBuzzer: () -> Unit,
    onAllOff: () -> Unit,
    onSendCustomAlert: (String, HardwareLedColor, Boolean) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var selectedPreset by remember { mutableStateOf("Hungry") }
    var selectedLed by remember { mutableStateOf(HardwareLedColor.YELLOW) }
    var includeBuzzer by remember { mutableStateOf(true) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = EmeraldBright,
        accentEnd = ElectricCyan,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ESP32 Hardware Test Console",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GradientActionButton(
                    text = if (isSending) "Sending…" else "Test All Hardware",
                    icon = Icons.Rounded.Lightbulb,
                    cornerRadius = 999.dp,
                    onClick = onTestAll,
                    gradientColors = if (isConnected) listOf(EmeraldBright, ElectricCyan) else listOf(palette.surfaceCardElevated, palette.surfaceCard),
                    modifier = Modifier.weight(1f).testTag("esp32_test_all_button")
                )
                OutlinedButton(
                    onClick = onAllOff,
                    enabled = isConnected,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("esp32_all_off_button")
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "All Off", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All Off")
                }
            }

            Text(
                text = "Test Individual LEDs",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HardwareLedColor.individualLeds.forEach { led ->
                    val ledAccent = ledDisplayColor(led)
                    Button(
                        onClick = { onTestLed(led) },
                        enabled = isConnected,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ledAccent.copy(alpha = 0.22f),
                            contentColor = palette.textPrimary
                        ),
                        border = BorderStroke(1.2.dp, ledAccent),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("esp32_test_led_${led.key.lowercase()}")
                    ) {
                        Text(led.key.lowercase().replaceFirstChar { it.uppercase() }, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onTestBuzzer,
                    enabled = isConnected,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("esp32_test_buzzer_only_button")
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Buzzer")
                }
                OutlinedButton(
                    onClick = onStopBuzzer,
                    enabled = isConnected,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("esp32_stop_buzzer_button")
                ) {
                    Icon(Icons.Rounded.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Stop Buzzer")
                }
            }

            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.5f))

            Text(
                text = "Simulated Child Alert",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Hungry" to HardwareLedColor.YELLOW,
                    "Thirsty" to HardwareLedColor.BLUE,
                    "Happy" to HardwareLedColor.GREEN,
                    "SOS Help" to HardwareLedColor.RED
                ).forEach { (label, defaultLed) ->
                    FilterChip(
                        selected = selectedPreset == label,
                        onClick = {
                            selectedPreset = label
                            selectedLed = defaultLed
                        },
                        label = { Text(label) }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sound buzzer with alert", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, modifier = Modifier.weight(1f))
                Switch(checked = includeBuzzer, onCheckedChange = { includeBuzzer = it })
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onSendCustomAlert(selectedPreset, selectedLed, includeBuzzer) },
                    enabled = isConnected,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("esp32_send_custom_alert_button")
                ) {
                    Text("Send Alert")
                }
            }
        }
    }
}

@Composable
fun Esp32LedAndSafetyTogglesCard(
    settings: ParentSettingsEntity,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = RadiantPink,
        accentEnd = SunnyAmber,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = RadiantPink, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "4-LED Indicators & Safety Modes",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }

            HardwareToggleRow(
                title = "Automatic Hardware Alerts",
                subtitle = "Automatically send LED & buzzer alerts when child taps communication symbols.",
                checked = settings.autoHardwareAlertsEnabled,
                tag = "esp32_auto_alerts_switch"
            ) { enabled -> onUpdateSettings { it.copy(autoHardwareAlertsEnabled = enabled) } }

            HardwareToggleRow(
                title = "Quiet Mode (Visual LED Only)",
                subtitle = "Keep physical buzzer silent while LEDs still light up cleanly.",
                checked = settings.hardwareQuietModeEnabled,
                tag = "esp32_quiet_mode_switch"
            ) { enabled -> onUpdateSettings { it.copy(hardwareQuietModeEnabled = enabled) } }

            HardwareToggleRow(
                title = "SOS Priority Mode",
                subtitle = "SOS always triggers Red LED (D14) + buzzer, overriding Quiet Mode & Quiet Hours.",
                checked = settings.sosPriorityModeEnabled,
                tag = "esp32_sos_priority_switch"
            ) { enabled -> onUpdateSettings { it.copy(sosPriorityModeEnabled = enabled) } }

            HardwareToggleRow(
                title = "Hardware Diagnostics Mode",
                subtitle = "Show live telemetry and acknowledgement details on setup dashboard.",
                checked = settings.hardwareTestModeEnabled,
                tag = "esp32_test_mode_switch"
            ) { enabled -> onUpdateSettings { it.copy(hardwareTestModeEnabled = enabled) } }

            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.5f))

            Text("Individual LED Pin Enables", style = MaterialTheme.typography.labelLarge, color = palette.accentPrimary)
            HardwareToggleRow(
                title = "Yellow LED • D33 (GPIO 33)",
                subtitle = "Food & Hungry cues",
                checked = settings.ledYellowEnabled,
                tag = "esp32_led_yellow_switch"
            ) { v -> onUpdateSettings { it.copy(ledYellowEnabled = v) } }
            HardwareToggleRow(
                title = "Green LED • D26 (GPIO 26)",
                subtitle = "Happy, Calm & Done cues",
                checked = settings.ledGreenEnabled,
                tag = "esp32_led_green_switch"
            ) { v -> onUpdateSettings { it.copy(ledGreenEnabled = v) } }
            HardwareToggleRow(
                title = "Blue LED • D27 (GPIO 27)",
                subtitle = "Water, Thirsty & Feelings cues",
                checked = settings.ledBlueEnabled,
                tag = "esp32_led_blue_switch"
            ) { v -> onUpdateSettings { it.copy(ledBlueEnabled = v) } }
            HardwareToggleRow(
                title = "Red LED • D14 (GPIO 14)",
                subtitle = "Help, Pain & SOS Emergency cues",
                checked = settings.ledRedEnabled,
                tag = "esp32_led_red_switch"
            ) { v -> onUpdateSettings { it.copy(ledRedEnabled = v) } }
        }
    }
}

@Composable
private fun TelemetryChip(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalTalkMatePalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceCardElevated,
        border = BorderStroke(1.dp, palette.borderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
            Text(value, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HardwareToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
