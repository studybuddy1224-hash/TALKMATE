package com.example.ui.screens.devices

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerProtocolType
import com.example.bluetooth.HardwareLedColor
import com.example.devices.ExternalDeviceCategory
import com.example.devices.ExternalDeviceUiModel
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateRadarPulse
import com.example.ui.components.TalkMateStaggeredEntrance
import com.example.ui.components.VisualStatusChip
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.screens.parent.ledDisplayColor
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExternalDevicesScreen(
    uiState: TalkMateUiState,
    requiredPermissions: Array<String>,
    onRefreshEnvironment: () -> Unit,
    onRefreshDevices: () -> Unit,
    onPermissionsResult: (Boolean) -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onConnectOrPair: (ExternalDeviceUiModel) -> Unit,
    onDisconnect: () -> Unit,
    onReconnectLast: () -> Unit,
    onSetPreferredTarget: (String, String) -> Unit,
    onClearPreferredTarget: () -> Unit,
    onRemoveSavedDevice: (String, String) -> Unit,
    onTestLed: (HardwareLedColor) -> Unit,
    onTestBuzzer: () -> Unit,
    onTestAll: () -> Unit,
    onOpenBuzzerSetup: () -> Unit = {}
) {
    val palette = LocalTalkMatePalette.current
    val ble = uiState.buzzerConnectionState
    var selectedCategoryKey by rememberSaveable { mutableStateOf(ExternalDeviceCategory.ALL.key) }
    val selectedCategory = ExternalDeviceCategory.fromKey(selectedCategoryKey)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.all { it }
        onPermissionsResult(granted)
        if (granted) {
            onRefreshDevices()
            onStartScan()
        }
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshEnvironment()
        onRefreshDevices()
    }

    LaunchedEffect(Unit) {
        onRefreshEnvironment()
        onRefreshDevices()
    }

    val filteredDevices = remember(uiState.externalDevices, selectedCategory) {
        if (selectedCategory == ExternalDeviceCategory.ALL) {
            uiState.externalDevices
        } else {
            uiState.externalDevices.filter { selectedCategory in it.categories }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("external_devices_screen")
    ) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Futuristic UHD Hero Dashboard Card
            item {
                TalkMateStaggeredEntrance(index = 0) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentStart = ElectricCyan,
                        accentEnd = SoftViolet,
                        cornerRadius = 24.dp,
                        isHighlighted = ble.status == BuzzerConnectionStatus.CONNECTED,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(128.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_external_devices_hero),
                                    contentDescription = stringResource(id = R.string.cd_external_devices_hero),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.72f))
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "EXTERNAL DEVICES",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricCyan
                                        )
                                        Text(
                                            text = "${uiState.externalDevices.size} Hardware & Audio",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = when (ble.status) {
                                                BuzzerConnectionStatus.CONNECTED ->
                                                    "Connected (${ble.protocolType.label}): ${ble.deviceName}"
                                                BuzzerConnectionStatus.CONNECTING ->
                                                    "Connecting to ${ble.deviceName} (${ble.deviceAddress})…"
                                                BuzzerConnectionStatus.CONNECTION_FAILED ->
                                                    ble.statusDetail
                                                else ->
                                                    "Classic SPP & BLE Hardware Ready"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TalkMateRadarPulse(
                                        active = ble.isScanning || ble.status == BuzzerConnectionStatus.CONNECTING,
                                        color = if (ble.status == BuzzerConnectionStatus.CONNECTED) EmeraldBright else ElectricCyan,
                                        size = 52.dp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VisualStatusChip(
                                    label = ble.status.label,
                                    color = when (ble.status) {
                                        BuzzerConnectionStatus.CONNECTED -> EmeraldBright
                                        BuzzerConnectionStatus.CONNECTING -> ElectricCyan
                                        BuzzerConnectionStatus.CONNECTION_FAILED -> WarmRose
                                        BuzzerConnectionStatus.PAIRING_REQUIRED -> SunnyAmber
                                        BuzzerConnectionStatus.DISCONNECTED -> palette.textSecondary
                                    }
                                )
                                VisualStatusChip(
                                    label = ble.protocolType.label,
                                    color = SoftViolet
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GradientActionButton(
                                    text = if (ble.isScanning) "Stop Scan" else "Scan Devices",
                                    icon = Icons.AutoMirrored.Rounded.BluetoothSearching,
                                    cornerRadius = 999.dp,
                                    onClick = {
                                        when {
                                            !ble.permissionsGranted -> permissionLauncher.launch(requiredPermissions)
                                            !ble.bluetoothEnabled -> enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                                            ble.isScanning -> onStopScan()
                                            else -> {
                                                onRefreshDevices()
                                                onStartScan()
                                            }
                                        }
                                    },
                                    gradientColors = listOf(ElectricCyan, ElectricBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("external_devices_scan_button")
                                )
                                val (refreshHolder, wrappedRefresh) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = ElectricCyan,
                                    endColor = SoftViolet,
                                    onClick = {
                                        onRefreshEnvironment()
                                        onRefreshDevices()
                                    }
                                )
                                OutlinedButton(
                                    onClick = wrappedRefresh,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(refreshHolder)
                                        .testTag("external_devices_refresh_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh devices", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Refresh")
                                }
                            }

                            if (!ble.lastHardwareResponse.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EmeraldBright.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth().testTag("external_devices_serial_reply")
                                ) {
                                    Text(
                                        text = "ESP32 Reply: ${ble.lastHardwareResponse}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            } else if (ble.status == BuzzerConnectionStatus.CONNECTION_FAILED && !ble.troubleshootingHint.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = WarmRose.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, WarmRose.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth().testTag("external_devices_error_hint")
                                ) {
                                    Text(
                                        text = ble.troubleshootingHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            if (ble.status == BuzzerConnectionStatus.CONNECTED) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val (buzzHolder, wrappedBuzz) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.BUTTON,
                                        startColor = EmeraldBright,
                                        endColor = ElectricCyan,
                                        onClick = onTestBuzzer
                                    )
                                    OutlinedButton(
                                        onClick = wrappedBuzz,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .trackRootTapCoordinates(buzzHolder)
                                            .testTag("external_devices_quick_buzzer")
                                    ) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            if (ble.protocolType == BuzzerProtocolType.CLASSIC_SPP) "Test (TEST)" else "Buzz D25",
                                            maxLines = 1
                                        )
                                    }
                                    val (allHolder, wrappedAll) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.BUTTON,
                                        startColor = ElectricCyan,
                                        endColor = SoftViolet,
                                        onClick = onTestAll
                                    )
                                    OutlinedButton(
                                        onClick = wrappedAll,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .trackRootTapCoordinates(allHolder)
                                            .testTag("external_devices_quick_test_all")
                                    ) {
                                        Text("Test All", maxLines = 1)
                                    }
                                    val (discHolder, wrappedDisc) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.BUTTON,
                                        startColor = WarmRose,
                                        endColor = SunnyAmber,
                                        onClick = onDisconnect
                                    )
                                    OutlinedButton(
                                        onClick = wrappedDisc,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .trackRootTapCoordinates(discHolder)
                                            .testTag("external_devices_disconnect_button")
                                    ) {
                                        Icon(Icons.Rounded.LinkOff, contentDescription = "Disconnect", modifier = Modifier.size(16.dp))
                                    }
                                }
                                if (ble.capabilities.supportsLeds) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HardwareLedColor.individualLeds.forEach { led ->
                                            val tint = ledDisplayColor(led)
                                            val (ledHolder, wrappedLed) = rememberTalkMateTapAction(
                                                kind = HapticEventKind.BUTTON,
                                                startColor = tint,
                                                endColor = ElectricCyan,
                                                onClick = { onTestLed(led) }
                                            )
                                            Button(
                                                onClick = wrappedLed,
                                                shape = RoundedCornerShape(999.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = tint.copy(alpha = 0.22f),
                                                    contentColor = palette.textPrimary
                                                ),
                                                border = BorderStroke(1.dp, tint),
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .trackRootTapCoordinates(ledHolder)
                                                    .testTag("external_led_${led.key.lowercase()}")
                                            ) {
                                                Text(led.key.take(1) + " D${led.defaultGpioPin}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            } else if (ble.status != BuzzerConnectionStatus.CONNECTING &&
                                (ble.deviceAddress.isNotBlank() || uiState.settings.buzzerDeviceAddress.isNotBlank())
                            ) {
                                val targetLabel = ble.deviceName.ifBlank {
                                    uiState.settings.buzzerDeviceName.ifBlank {
                                        ble.deviceAddress.ifBlank { uiState.settings.buzzerDeviceAddress }
                                    }
                                }
                                val prefix = if (ble.status == BuzzerConnectionStatus.CONNECTION_FAILED) "Retry" else "Reconnect"
                                val (reconHolder, wrappedRecon) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = ElectricCyan,
                                    endColor = EmeraldBright,
                                    onClick = onReconnectLast
                                )
                                OutlinedButton(
                                    onClick = wrappedRecon,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(reconHolder)
                                        .testTag("external_devices_reconnect_last")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("$prefix $targetLabel")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Category Filter Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExternalDeviceCategory.entries) { cat ->
                        val selected = selectedCategory == cat
                        val (catHolder, wrappedCat) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = palette.accentPrimary,
                            endColor = SoftViolet,
                            onClick = { selectedCategoryKey = cat.key }
                        )
                        Surface(
                            onClick = wrappedCat,
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                            border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                            shadowElevation = if (selected) 8.dp else 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(catHolder)
                                .testTag("device_cat_${cat.key.lowercase()}")
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // 3. Devices List / Adaptive 2-Column Grid
            if (filteredDevices.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentStart = SoftViolet,
                        accentEnd = RadiantPink,
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BluetoothDisabled,
                                contentDescription = "No devices in category",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No ${selectedCategory.label} Detected Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Tap Scan Devices to search for nearby ESP32 / BLE hardware, or connect Bluetooth/USB audio accessories in Android Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                val rows = filteredDevices.chunked(if (isWide) 2 else 1)
                items(
                    count = rows.size,
                    key = { rowIdx -> rows[rowIdx].joinToString("|") { it.address } }
                ) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEachIndexed { colIdx, device ->
                            TalkMateStaggeredEntrance(
                                index = rowIdx * 2 + colIdx,
                                modifier = Modifier.weight(1f)
                            ) {
                                ExternalDeviceCard(
                                    device = device,
                                    onConnectOrPair = {
                                        if (!ble.permissionsGranted) {
                                            permissionLauncher.launch(requiredPermissions)
                                        } else {
                                            onConnectOrPair(device)
                                        }
                                    },
                                    onDisconnect = onDisconnect,
                                    onSetPreferred = {
                                        if (device.isPreferredTarget) onClearPreferredTarget()
                                        else onSetPreferredTarget(device.address, device.name)
                                    },
                                    onRemoveSaved = { onRemoveSavedDevice(device.address, device.name) }
                                )
                            }
                        }
                        if (isWide && pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 4. Wiring & Routing Reference Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = SunnyAmber,
                    accentEnd = MintTeal,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Build, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ESP32 Alert Routing",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                        ExpandableHelpPill(
                            label = "Wiring & Pin Guide",
                            body = "• Classic SPP (ESP32 BluetoothSerial): UUID 00001101-0000-1000-8000-00805F9B34FB • Commands: TEST\\n, ALERT\\n, STOP\\n\n• Active Buzzer: (+) -> D25 (GPIO 25), (-) -> GND • LEDs: Yellow D33, Green D26, Blue D27, Red D14\n• Set any device as Default Target here, or assign specific devices per symbol in Buzzer Setup.",
                            accentColor = SunnyAmber
                        )
                        val (rulesHolder, wrappedRules) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = SunnyAmber,
                            endColor = MintTeal,
                            onClick = onOpenBuzzerSetup
                        )
                        OutlinedButton(
                            onClick = wrappedRules,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(rulesHolder)
                                .testTag("external_open_buzzer_rules_button")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Symbol LED & Target Rules")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExternalDeviceCard(
    device: ExternalDeviceUiModel,
    onConnectOrPair: () -> Unit,
    onDisconnect: () -> Unit,
    onSetPreferred: () -> Unit,
    onRemoveSaved: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val timeFormat = remember { SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()) }

    val (statusColor, statusIcon) = when (device.status) {
        BuzzerConnectionStatus.CONNECTED -> EmeraldBright to Icons.Rounded.BluetoothConnected
        BuzzerConnectionStatus.CONNECTING -> ElectricCyan to Icons.AutoMirrored.Rounded.BluetoothSearching
        BuzzerConnectionStatus.PAIRING_REQUIRED -> SunnyAmber to Icons.Rounded.SettingsBluetooth
        BuzzerConnectionStatus.CONNECTION_FAILED -> WarmRose to Icons.Rounded.BluetoothDisabled
        BuzzerConnectionStatus.DISCONNECTED -> palette.textSecondary to categoryIcon(device.primaryCategory)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("external_device_card_${device.address}"),
        accentStart = if (device.status == BuzzerConnectionStatus.CONNECTED) EmeraldBright else SoftViolet,
        accentEnd = ElectricCyan,
        cornerRadius = 24.dp,
        isHighlighted = device.status == BuzzerConnectionStatus.CONNECTED || device.isPreferredTarget,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = device.status.label,
                        tint = statusColor,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${device.primaryCategory.label} • ${device.protocolLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!device.isAudioRoute && device.address.isNotBlank()) {
                        Text(
                            text = device.address,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                VisualStatusChip(
                    label = device.status.label,
                    color = statusColor
                )
            }

            if (device.statusSummary.isNotBlank()) {
                Text(
                    text = device.statusSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }

            // Show only genuine telemetry when available (never fake percentages)
            val telemetryParts = buildList {
                device.batteryPercent?.let { add("Battery: $it%") }
                device.rssiDbm?.let { add("Signal: $it dBm") }
                if (device.lastConnectedAtMs > 0L) add("Last: ${timeFormat.format(Date(device.lastConnectedAtMs))}")
            }
            if (telemetryParts.isNotEmpty()) {
                Text(
                    text = telemetryParts.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (device.supportsConnectDisconnect) {
                    val actionLabel = when {
                        device.status == BuzzerConnectionStatus.CONNECTED -> "Disconnect"
                        device.status == BuzzerConnectionStatus.CONNECTING -> "Disconnect"
                        device.status == BuzzerConnectionStatus.CONNECTION_FAILED -> "Retry"
                        !device.isBonded && !device.isAudioRoute -> "Pair"
                        else -> "Connect"
                    }
                    val (actionHolder, wrappedAction) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = if (device.status == BuzzerConnectionStatus.CONNECTED) WarmRose else ElectricCyan,
                        endColor = SoftViolet,
                        onClick = {
                            if (device.status == BuzzerConnectionStatus.CONNECTED || device.status == BuzzerConnectionStatus.CONNECTING) {
                                onDisconnect()
                            } else {
                                onConnectOrPair()
                            }
                        }
                    )
                    Button(
                        onClick = wrappedAction,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (device.status == BuzzerConnectionStatus.CONNECTED) WarmRose.copy(alpha = 0.22f) else ElectricCyan.copy(alpha = 0.22f),
                            contentColor = palette.textPrimary
                        ),
                        border = BorderStroke(1.dp, if (device.status == BuzzerConnectionStatus.CONNECTED) WarmRose else ElectricCyan),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .trackRootTapCoordinates(actionHolder)
                            .testTag("device_action_${device.address}")
                    ) {
                        Text(actionLabel, maxLines = 1)
                    }
                }

                if (!device.isAudioRoute) {
                    val (targetHolder, wrappedTarget) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = EmeraldBright,
                        endColor = ElectricCyan,
                        onClick = onSetPreferred
                    )
                    OutlinedButton(
                        onClick = wrappedTarget,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (device.isPreferredTarget) EmeraldBright else palette.borderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .trackRootTapCoordinates(targetHolder)
                            .testTag("device_target_${device.address}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Preferred target",
                            tint = if (device.isPreferredTarget) EmeraldBright else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (device.isPreferredTarget) "Default" else "Set Target", maxLines = 1)
                    }
                }

                if (device.lastConnectedAtMs > 0L && device.status != BuzzerConnectionStatus.CONNECTED && !device.isAudioRoute) {
                    val (removeHolder, wrappedRemove) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = WarmRose,
                        endColor = SunnyAmber,
                        onClick = onRemoveSaved
                    )
                    IconButton(
                        onClick = wrappedRemove,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .trackRootTapCoordinates(removeHolder)
                            .testTag("device_remove_${device.address}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Forget saved device",
                            tint = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun categoryIcon(category: ExternalDeviceCategory) = when (category) {
    ExternalDeviceCategory.ESP32_IOT -> Icons.Rounded.Memory
    ExternalDeviceCategory.AUDIO -> Icons.Rounded.Headphones
    ExternalDeviceCategory.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
    ExternalDeviceCategory.BLUETOOTH -> Icons.Rounded.Bluetooth
    else -> Icons.Rounded.DevicesOther
}
