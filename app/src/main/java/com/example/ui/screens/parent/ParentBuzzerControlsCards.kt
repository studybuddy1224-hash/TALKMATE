package com.example.ui.screens.parent

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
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
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.bluetooth.BluetoothTransportType
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerQuietHoursHelper
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.ExpandableHelpPill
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

@Composable
fun BuzzerPairConnectCard(
    ble: BuzzerConnectionState,
    requiredPermissions: Array<String>,
    permissionLauncher: ActivityResultLauncher<Array<String>>,
    enableBtLauncher: ActivityResultLauncher<Intent>,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPairDevice: (String) -> Unit,
    onConnectDevice: (String, String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = ElectricBlue,
        accentEnd = ElectricCyan,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bluetooth, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pair & Connect Bluetooth Buzzer",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (ble.isScanning) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }

            ExpandableHelpPill(
                label = "Supported Protocols & UUIDs",
                body = "Supports ESP32 BluetoothSerial Classic SPP (00001101), TalkMate ESP32 GATT (7a100001), Nordic UART (6E400001), HM-10 (FFE0), and SIG Alert (1802).",
                accentColor = ElectricCyan
            )

            if (!ble.bluetoothSupported) {
                Text(
                    text = "Bluetooth Low Energy hardware is not available on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmRose
                )
            } else if (!ble.bluetoothEnabled) {
                Button(
                    onClick = {
                        runCatching {
                            enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("buzzer_enable_bt_button")
                ) {
                    Text("Turn On Bluetooth")
                }
            }

            if (!ble.permissionsGranted && requiredPermissions.isNotEmpty()) {
                Button(
                    onClick = { permissionLauncher.launch(requiredPermissions) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("buzzer_grant_permissions_button")
                ) {
                    Text("Allow Bluetooth Device Access")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GradientActionButton(
                    text = if (ble.isScanning) "Stop Scanning" else "Scan for Buzzers",
                    icon = if (ble.isScanning) Icons.Rounded.BluetoothDisabled else Icons.AutoMirrored.Rounded.BluetoothSearching,
                    cornerRadius = 999.dp,
                    onClick = {
                        if (ble.isScanning) {
                            onStopScan()
                        } else if (!ble.permissionsGranted && requiredPermissions.isNotEmpty()) {
                            permissionLauncher.launch(requiredPermissions)
                        } else {
                            onStartScan()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buzzer_scan_button")
                )
            }

            if (ble.discoveredDevices.isEmpty()) {
                Text(
                    text = "No Bluetooth buzzer devices listed yet. Power on your buzzer and tap Scan for Buzzers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            } else {
                ble.discoveredDevices.forEach { device ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(
                            1.dp,
                            if (device.hasCompatibleServiceHint) EmeraldBright.copy(alpha = 0.55f) else palette.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                                val transportTag = when {
                                    device.supportsSpp || device.transportType == BluetoothTransportType.CLASSIC_SPP -> "Classic SPP"
                                    device.transportType == BluetoothTransportType.BLE_GATT -> "BLE"
                                    else -> "Bluetooth"
                                }
                                Text(
                                    text = "${device.address} • $transportTag" +
                                        (if (device.rssi != 0) " • ${device.rssi} dBm" else "") +
                                        (if (device.isBonded) " • Paired" else " • Unpaired"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            if (!device.isBonded) {
                                OutlinedButton(
                                    onClick = { onPairDevice(device.address) },
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("buzzer_pair_${device.address}")
                                ) {
                                    Text("Pair")
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Button(
                                onClick = { onConnectDevice(device.address, device.name) },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buzzer_connect_${device.address}")
                            ) {
                                Text("Connect")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuzzerHardwareControlsCard(
    ble: BuzzerConnectionState,
    settings: ParentSettingsEntity,
    isConnected: Boolean,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val patternSupported = !isConnected || ble.capabilities.supportsPatterns
    val volumeSupported = !isConnected || ble.capabilities.supportsVolumeControl
    val durationSupported = !isConnected || ble.capabilities.supportsDurationControl

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = SunnyAmber,
        accentEnd = RadiantPink,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Alert Pattern & Output Controls",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )

            Text(
                text = if (patternSupported) {
                    "Default Alert Pattern"
                } else {
                    "Default Alert Pattern (Fixed by connected hardware protocol)"
                },
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BuzzerAlertPattern.entries.forEach { pat ->
                    FilterChip(
                        selected = settings.buzzerDefaultPattern == pat.key,
                        enabled = patternSupported,
                        onClick = {
                            onUpdateSettings { it.copy(buzzerDefaultPattern = pat.key) }
                        },
                        label = { Text(pat.label) },
                        modifier = Modifier.testTag("buzzer_pattern_${pat.key.lowercase()}")
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Buzzer Volume",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (volumeSupported) "${settings.buzzerVolume}%" else "Fixed by hardware",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (volumeSupported) ElectricCyan else palette.textSecondary
                    )
                }
                Slider(
                    value = settings.buzzerVolume.toFloat(),
                    enabled = volumeSupported,
                    onValueChange = { value ->
                        onUpdateSettings { it.copy(buzzerVolume = value.toInt().coerceIn(10, 100)) }
                    },
                    valueRange = 10f..100f,
                    steps = 8
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Alert Duration",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (durationSupported) "${settings.buzzerDurationMs} ms" else "Fixed by hardware",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (durationSupported) ElectricCyan else palette.textSecondary
                    )
                }
                Slider(
                    value = settings.buzzerDurationMs.toFloat(),
                    enabled = durationSupported,
                    onValueChange = { value ->
                        onUpdateSettings { it.copy(buzzerDurationMs = value.toInt().coerceIn(300, 3000)) }
                    },
                    valueRange = 300f..3000f,
                    steps = 8
                )
            }
        }
    }
}

@Composable
fun BuzzerQuietHoursCard(
    settings: ParentSettingsEntity,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = SoftViolet,
        accentEnd = ElectricBlue,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quiet Hours",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Suppress symbol-triggered buzzer alerts during rest time (Speech & SOS/SMS still work).",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
                Switch(
                    checked = settings.buzzerQuietHoursEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(buzzerQuietHoursEnabled = enabled) }
                    },
                    modifier = Modifier.testTag("buzzer_quiet_hours_switch")
                )
            }

            if (settings.buzzerQuietHoursEnabled) {
                QuietHoursTimeRow(
                    label = "Start Time",
                    minutes = settings.buzzerQuietStartMinutes,
                    onChange = { updated ->
                        onUpdateSettings { it.copy(buzzerQuietStartMinutes = updated) }
                    }
                )
                QuietHoursTimeRow(
                    label = "End Time",
                    minutes = settings.buzzerQuietEndMinutes,
                    onChange = { updated ->
                        onUpdateSettings { it.copy(buzzerQuietEndMinutes = updated) }
                    }
                )
            }
        }
    }
}

@Composable
fun BuzzerTroubleshootingCard(ble: BuzzerConnectionState) {
    val palette = LocalTalkMatePalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentStart = WarmRose,
        accentEnd = SunnyAmber,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Connection Troubleshooting",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
            if (!ble.troubleshootingHint.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmRose.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, WarmRose.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ble.troubleshootingHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            ExpandableHelpPill(
                label = "Wiring & Pairing Guide",
                body = "• Keep the ESP32 / Bluetooth hardware within 3 meters and verify 5V USB / LiPo power.\n• For Bluetooth Classic SPP (TalkMate-ESP32), pair in Android Bluetooth settings first and close any Serial Terminal app before connecting here.\n• Confirm Bluetooth and Nearby Devices permissions are enabled.\n• Verify Active Buzzer (D25 -> GND), Yellow (D33), Green (D26), Blue (D27), and Red (D14) share common GND.\n• Classic SPP sends TEST\\n, ALERT\\n, and STOP\\n over UUID 00001101-0000-1000-8000-00805F9B34FB; BLE GATT uses 7a100001 / 6E400001.",
                accentColor = SunnyAmber
            )
        }
    }
}

@Composable
private fun QuietHoursTimeRow(
    label: String,
    minutes: Int,
    onChange: (Int) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = { onChange((minutes - 30 + 1440) % 1440) },
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Text("-30m")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = BuzzerQuietHoursHelper.formatMinutes(minutes),
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
            onClick = { onChange((minutes + 30) % 1440) },
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Text("+30m")
        }
    }
}
