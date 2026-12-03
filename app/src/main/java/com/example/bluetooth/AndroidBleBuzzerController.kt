package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

class AndroidBleBuzzerController(
    context: Context
) : BuzzerBleController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val writeMutex = Mutex()
    private val ackTracker = Esp32AckTracker()

    private val bluetoothManager: BluetoothManager? =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private val _state = MutableStateFlow(BuzzerConnectionState())
    override val state: StateFlow<BuzzerConnectionState> = _state.asStateFlow()

    private var activeGatt: BluetoothGatt? = null
    private var activeWriteChar: BluetoothGattCharacteristic? = null
    private var activeStatusChar: BluetoothGattCharacteristic? = null
    private var activeAckChar: BluetoothGattCharacteristic? = null
    private var activeBatteryChar: BluetoothGattCharacteristic? = null
    private var activeProtocol: BuzzerProtocolType = BuzzerProtocolType.NONE
    private var activeScanner: BluetoothLeScanner? = null
    private var classicDiscoveryStarted = false

    private val bleScannedAddresses = ConcurrentHashMap.newKeySet<String>()
    private val bleEspGattAddresses = ConcurrentHashMap.newKeySet<String>()
    private val classicDiscoveredAddresses = ConcurrentHashMap.newKeySet<String>()

    private var scanTimeoutJob: Job? = null
    private var connectTimeoutJob: Job? = null
    private var mtuFallbackJob: Job? = null
    private var pendingWriteDeferred: CompletableDeferred<Int>? = null
    private val pendingCccdQueue = ArrayDeque<BluetoothGattCharacteristic>()
    private var serviceDiscoveryStarted = false

    private var lastTargetAddress: String = ""
    private var lastTargetName: String = ""
    private var lastSppCommandId: String = ""
    private var receiverRegistered = false

    private val classicSppTransport = ClassicSppTransport(
        scope = scope,
        hasConnectPermission = ::hasConnectPermission,
        hasScanPermission = ::hasScanPermission,
        onStatusUpdate = { detail ->
            _state.update { current ->
                if (current.status == BuzzerConnectionStatus.CONNECTING) {
                    current.copy(statusDetail = detail)
                } else current
            }
        },
        onConnected = { address, name ->
            activeProtocol = BuzzerProtocolType.CLASSIC_SPP
            val connectedAt = System.currentTimeMillis()
            _state.update { current ->
                current.copy(
                    status = BuzzerConnectionStatus.CONNECTED,
                    deviceName = name,
                    deviceAddress = address,
                    protocolType = BuzzerProtocolType.CLASSIC_SPP,
                    activeTransport = BluetoothTransportType.CLASSIC_SPP,
                    capabilities = BuzzerDeviceCapabilities(
                        supportsBattery = false,
                        supportsVolumeControl = false,
                        supportsDurationControl = false,
                        supportsPatterns = false,
                        supportsLeds = false,
                        supportsAckNotifications = true,
                        supportsStatusMonitoring = true
                    ),
                    batteryPercent = null,
                    rssiDbm = null,
                    hardwareStatus = null,
                    latestAck = null,
                    lastHardwareResponse = null,
                    lastConnectedAtMs = connectedAt,
                    statusDetail = "Connected to $name ($address) via Bluetooth Classic SPP.",
                    troubleshootingHint = null
                )
            }
        },
        onLineReceived = { line ->
            handleClassicSppResponseLine(line)
        },
        onConnectionFailed = { address, name, detail, hint ->
            if (activeProtocol == BuzzerProtocolType.CLASSIC_SPP) {
                activeProtocol = BuzzerProtocolType.NONE
            }
            _state.update { current ->
                current.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    deviceName = name,
                    deviceAddress = address,
                    protocolType = BuzzerProtocolType.NONE,
                    activeTransport = BluetoothTransportType.AUTO,
                    capabilities = BuzzerDeviceCapabilities(),
                    batteryPercent = null,
                    rssiDbm = null,
                    hardwareStatus = null,
                    isSendingCommand = false,
                    statusDetail = detail,
                    troubleshootingHint = hint
                )
            }
        },
        onRemoteDisconnected = { address, name, detail ->
            if (activeProtocol == BuzzerProtocolType.CLASSIC_SPP) {
                activeProtocol = BuzzerProtocolType.NONE
            }
            _state.update { current ->
                current.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    deviceName = name,
                    deviceAddress = address,
                    protocolType = BuzzerProtocolType.NONE,
                    activeTransport = BluetoothTransportType.AUTO,
                    capabilities = BuzzerDeviceCapabilities(),
                    batteryPercent = null,
                    rssiDbm = null,
                    hardwareStatus = null,
                    isSendingCommand = false,
                    statusDetail = detail,
                    troubleshootingHint = "Ensure $name is powered on and not connected to another app, then tap Retry."
                )
            }
        }
    )

    private val systemBluetoothReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val adapterState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    val enabled = adapterState == BluetoothAdapter.STATE_ON
                    if (!enabled) {
                        closeAllTransports()
                        _state.update {
                            it.copy(
                                status = BuzzerConnectionStatus.DISCONNECTED,
                                bluetoothEnabled = false,
                                isScanning = false,
                                protocolType = BuzzerProtocolType.NONE,
                                activeTransport = BluetoothTransportType.AUTO,
                                capabilities = BuzzerDeviceCapabilities(),
                                batteryPercent = null,
                                rssiDbm = null,
                                negotiatedMtu = 23,
                                hardwareStatus = null,
                                latestAck = null,
                                lastHardwareResponse = null,
                                isSendingCommand = false,
                                statusDetail = "Bluetooth turned off. Turn Bluetooth back on to reconnect your hardware.",
                                troubleshootingHint = "Enable Bluetooth in Android Quick Settings or tap Turn On Bluetooth below."
                            )
                        }
                    } else {
                        refreshEnvironmentStatus()
                    }
                }
                BluetoothDevice.ACTION_FOUND -> {
                    val device = extractDeviceExtra(intent) ?: return
                    val rawAddr = device.address?.trim()?.uppercase() ?: return
                    classicDiscoveredAddresses += rawAddr
                    val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()
                    val cleanRssi = if (rssi == Short.MIN_VALUE.toInt()) 0 else rssi
                    val name = runCatching {
                        if (hasConnectPermission()) device.name else null
                    }.getOrNull()?.trim().orEmpty().ifBlank { "Bluetooth Device (${rawAddr.takeLast(5)})" }
                    val bonded = runCatching {
                        hasConnectPermission() && device.bondState == BluetoothDevice.BOND_BONDED
                    }.getOrDefault(false)
                    val devType = runCatching {
                        if (hasConnectPermission()) device.type else BluetoothDevice.DEVICE_TYPE_UNKNOWN
                    }.getOrDefault(BluetoothDevice.DEVICE_TYPE_UNKNOWN)
                    val hasSppUuid = runCatching {
                        hasConnectPermission() && device.uuids?.any { it.uuid == BuzzerGattProtocol.SPP_UUID } == true
                    }.getOrDefault(false)
                    val isEspName = isTalkMateOrEspName(name)
                    val transport = when {
                        devType == BluetoothDevice.DEVICE_TYPE_CLASSIC || hasSppUuid -> BluetoothTransportType.CLASSIC_SPP
                        devType == BluetoothDevice.DEVICE_TYPE_LE -> BluetoothTransportType.BLE_GATT
                        isEspName -> BluetoothTransportType.CLASSIC_SPP
                        else -> BluetoothTransportType.AUTO
                    }
                    upsertDiscoveredDevice(
                        DiscoveredBleDevice(
                            name = name,
                            address = rawAddr,
                            rssi = cleanRssi,
                            isBonded = bonded,
                            hasCompatibleServiceHint = hasSppUuid || isEspName,
                            transportType = transport,
                            supportsSpp = hasSppUuid || devType == BluetoothDevice.DEVICE_TYPE_CLASSIC || isEspName
                        )
                    )
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    classicDiscoveryStarted = false
                    if (activeScanner == null) {
                        _state.update { current ->
                            if (!current.isScanning) current
                            else current.copy(
                                isScanning = false,
                                statusDetail = if (isTransportConnected()) {
                                    current.statusDetail
                                } else if (current.discoveredDevices.isEmpty()) {
                                    "Connect a TalkMate ESP32 or compatible Bluetooth buzzer."
                                } else {
                                    "Found ${current.discoveredDevices.size} Bluetooth device(s). Tap Connect on your ESP32."
                                }
                            )
                        }
                    }
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    val device = extractDeviceExtra(intent) ?: return
                    val addr = device.address?.trim()?.uppercase() ?: return
                    if (activeProtocol == BuzzerProtocolType.CLASSIC_SPP &&
                        addr.equals(lastTargetAddress, ignoreCase = true) &&
                        _state.value.status == BuzzerConnectionStatus.CONNECTED
                    ) {
                        classicSppTransport.close()
                        activeProtocol = BuzzerProtocolType.NONE
                        _state.update {
                            it.copy(
                                status = BuzzerConnectionStatus.CONNECTION_FAILED,
                                protocolType = BuzzerProtocolType.NONE,
                                activeTransport = BluetoothTransportType.AUTO,
                                capabilities = BuzzerDeviceCapabilities(),
                                batteryPercent = null,
                                rssiDbm = null,
                                isSendingCommand = false,
                                statusDetail = "Bluetooth Classic link disconnected by $lastTargetName ($addr).",
                                troubleshootingHint = "Verify ESP32 power and tap Retry to re-establish the SPP socket."
                            )
                        }
                    }
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    val device = extractDeviceExtra(intent) ?: return
                    val bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE)
                    val addr = device.address?.trim()?.uppercase() ?: return
                    _state.update { current ->
                        current.copy(
                            discoveredDevices = current.discoveredDevices.map {
                                if (it.address.equals(addr, ignoreCase = true)) {
                                    it.copy(isBonded = bondState == BluetoothDevice.BOND_BONDED)
                                } else it
                            }
                        )
                    }
                    if (addr.equals(lastTargetAddress, ignoreCase = true)) {
                        when (bondState) {
                            BluetoothDevice.BOND_BONDED -> connect(addr, lastTargetName)
                            BluetoothDevice.BOND_NONE -> _state.update {
                                it.copy(
                                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                                    statusDetail = "Bluetooth pairing failed or was cancelled for $addr.",
                                    troubleshootingHint = "Wake your ESP32 / buzzer into pairing mode and try again."
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    init {
        registerReceivers()
        refreshEnvironmentStatus()
    }

    private fun extractDeviceExtra(intent: Intent): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }

    private fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                systemBluetoothReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            receiverRegistered = true
        }
    }

    override fun requiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    private fun hasScanPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }

    private fun hasConnectPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    private fun hasAllBlePermissions(): Boolean = hasScanPermission() && hasConnectPermission()

    private fun isTransportConnected(): Boolean =
        activeGatt != null || classicSppTransport.isConnected()

    private fun isTalkMateOrEspName(name: String): Boolean {
        val lower = name.lowercase()
        return lower.contains("talkmate") ||
            lower.contains("esp32") ||
            lower.contains("esp-") ||
            lower.contains("esp_") ||
            lower.contains("hc-0")
    }

    private fun upsertDiscoveredDevice(entry: DiscoveredBleDevice) {
        val normalizedAddr = entry.address.trim().uppercase()
        val normalizedEntry = entry.copy(address = normalizedAddr)
        _state.update { current ->
            val existing = current.discoveredDevices.firstOrNull { it.address.equals(normalizedAddr, ignoreCase = true) }
            val merged = if (existing != null) {
                normalizedEntry.copy(
                    isBonded = existing.isBonded || normalizedEntry.isBonded,
                    hasCompatibleServiceHint = existing.hasCompatibleServiceHint || normalizedEntry.hasCompatibleServiceHint,
                    supportsSpp = existing.supportsSpp || normalizedEntry.supportsSpp,
                    transportType = when {
                        normalizedEntry.transportType == BluetoothTransportType.CLASSIC_SPP ||
                            existing.transportType == BluetoothTransportType.CLASSIC_SPP -> BluetoothTransportType.CLASSIC_SPP
                        normalizedEntry.transportType != BluetoothTransportType.AUTO -> normalizedEntry.transportType
                        else -> existing.transportType
                    },
                    rssi = if (normalizedEntry.rssi != 0) normalizedEntry.rssi else existing.rssi
                )
            } else normalizedEntry
            val updated = current.discoveredDevices
                .filterNot { it.address.equals(normalizedAddr, ignoreCase = true) }
                .plus(merged)
                .sortedWith(
                    compareByDescending<DiscoveredBleDevice> { it.name.contains("talkmate", ignoreCase = true) }
                        .thenByDescending { it.hasCompatibleServiceHint }
                        .thenByDescending { it.isBonded }
                        .thenByDescending { if (it.rssi == 0) Int.MIN_VALUE else it.rssi }
                )
            current.copy(discoveredDevices = updated)
        }
    }

    @SuppressLint("MissingPermission")
    override fun refreshEnvironmentStatus() {
        val adapter = bluetoothAdapter
        val btSupported = (
            appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH) ||
                appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
            ) && adapter != null
        val enabled = adapter?.isEnabled == true
        val permOk = hasAllBlePermissions()

        val bondedSeeds = if (btSupported && enabled && hasConnectPermission()) {
            runCatching {
                adapter.bondedDevices?.mapNotNull { dev ->
                    val addr = dev.address?.trim()?.uppercase() ?: return@mapNotNull null
                    val name = dev.name?.ifBlank { null } ?: "Paired Bluetooth Device"
                    val hasSppUuid = runCatching {
                        dev.uuids?.any { it.uuid == BuzzerGattProtocol.SPP_UUID } == true
                    }.getOrDefault(false)
                    val devType = runCatching { dev.type }.getOrDefault(BluetoothDevice.DEVICE_TYPE_UNKNOWN)
                    val isEsp = isTalkMateOrEspName(name)
                    val prefersClassic = devType == BluetoothDevice.DEVICE_TYPE_CLASSIC ||
                        hasSppUuid ||
                        (isEsp && devType != BluetoothDevice.DEVICE_TYPE_LE)
                    DiscoveredBleDevice(
                        name = name,
                        address = addr,
                        rssi = 0,
                        isBonded = true,
                        hasCompatibleServiceHint = isEsp || hasSppUuid,
                        transportType = when {
                            prefersClassic -> BluetoothTransportType.CLASSIC_SPP
                            devType == BluetoothDevice.DEVICE_TYPE_LE -> BluetoothTransportType.BLE_GATT
                            else -> BluetoothTransportType.AUTO
                        },
                        supportsSpp = prefersClassic
                    )
                }.orEmpty()
            }.getOrDefault(emptyList())
        } else emptyList()

        _state.update { current ->
            val byAddr = linkedMapOf<String, DiscoveredBleDevice>()
            current.discoveredDevices.forEach { d ->
                byAddr[d.address.trim().uppercase()] = d.copy(address = d.address.trim().uppercase())
            }
            bondedSeeds.forEach { seed ->
                val key = seed.address.trim().uppercase()
                val prev = byAddr[key]
                byAddr[key] = if (prev != null) {
                    seed.copy(
                        rssi = prev.rssi,
                        hasCompatibleServiceHint = prev.hasCompatibleServiceHint || seed.hasCompatibleServiceHint,
                        supportsSpp = prev.supportsSpp || seed.supportsSpp,
                        transportType = if (seed.supportsSpp) BluetoothTransportType.CLASSIC_SPP else prev.transportType
                    )
                } else seed
            }
            val merged = byAddr.values.sortedWith(
                compareByDescending<DiscoveredBleDevice> { it.name.contains("talkmate", ignoreCase = true) }
                    .thenByDescending { it.hasCompatibleServiceHint }
                    .thenByDescending { it.isBonded }
            )
            val transportConnected = isTransportConnected()
            val nextStatus = when {
                !btSupported -> BuzzerConnectionStatus.DISCONNECTED
                !permOk && !transportConnected -> BuzzerConnectionStatus.PAIRING_REQUIRED
                current.status == BuzzerConnectionStatus.CONNECTED && transportConnected -> BuzzerConnectionStatus.CONNECTED
                current.status == BuzzerConnectionStatus.CONNECTING && (classicSppTransport.isConnecting() || activeGatt != null) -> BuzzerConnectionStatus.CONNECTING
                else -> current.status
            }
            val detail = when {
                !btSupported -> "Bluetooth hardware is unavailable on this device."
                !permOk && !transportConnected -> "Bluetooth permission required to scan and connect to your ESP32 / buzzer."
                !enabled -> "Bluetooth is turned off. Enable Bluetooth to connect your TalkMate hardware."
                current.status == BuzzerConnectionStatus.CONNECTED && transportConnected -> current.statusDetail
                current.status == BuzzerConnectionStatus.CONNECTING && (classicSppTransport.isConnecting() || activeGatt != null) -> current.statusDetail
                else -> current.statusDetail.ifBlank { "Connect a TalkMate ESP32 or compatible Bluetooth buzzer." }
            }
            current.copy(
                bluetoothSupported = btSupported,
                bluetoothEnabled = enabled,
                permissionsGranted = permOk,
                status = nextStatus,
                discoveredDevices = merged,
                statusDetail = detail
            )
        }
    }

    override fun onPermissionsResult(granted: Boolean) {
        refreshEnvironmentStatus()
        if (!granted) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    permissionsGranted = false,
                    statusDetail = "Bluetooth permission was denied. Grant permission to discover and connect TalkMate hardware.",
                    troubleshootingHint = "Allow Nearby Devices / Bluetooth access in app permissions."
                )
            }
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            val address = device.address?.trim()?.uppercase() ?: return
            bleScannedAddresses += address
            val name = runCatching {
                if (hasConnectPermission()) device.name ?: result.scanRecord?.deviceName else result.scanRecord?.deviceName
            }.getOrNull()?.trim().orEmpty().ifBlank { "BLE Device (${address.takeLast(5)})" }
            val bonded = runCatching {
                hasConnectPermission() && device.bondState == BluetoothDevice.BOND_BONDED
            }.getOrDefault(false)
            val serviceUuids = result.scanRecord?.serviceUuids?.map { it.uuid }.orEmpty()
            val hasEsp32Service = serviceUuids.any { it == Esp32BleUuids.SERVICE_UUID }
            if (hasEsp32Service) {
                bleEspGattAddresses += address
            }
            val hasCompatibleHint = hasEsp32Service || serviceUuids.any { uuid ->
                uuid == BuzzerGattProtocol.NORDIC_UART_SERVICE_UUID ||
                    uuid == BuzzerGattProtocol.HM10_SERVICE_UUID ||
                    uuid == BuzzerGattProtocol.IMMEDIATE_ALERT_SERVICE_UUID
            } || name.contains("talkmate", ignoreCase = true) ||
                name.contains("buzz", ignoreCase = true) ||
                name.contains("esp", ignoreCase = true) ||
                name.contains("nrf", ignoreCase = true) ||
                name.contains("itag", ignoreCase = true)

            upsertDiscoveredDevice(
                DiscoveredBleDevice(
                    name = name,
                    address = address,
                    rssi = result.rssi,
                    isBonded = bonded,
                    hasCompatibleServiceHint = hasCompatibleHint,
                    transportType = BluetoothTransportType.BLE_GATT
                )
            )
        }

        override fun onScanFailed(errorCode: Int) {
            if (!classicDiscoveryStarted) {
                _state.update {
                    it.copy(
                        isScanning = false,
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        statusDetail = "Bluetooth scan failed (error code $errorCode).",
                        troubleshootingHint = "Toggle Bluetooth off and back on, then tap Scan Devices again."
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun startScan() {
        refreshEnvironmentStatus()
        val adapter = bluetoothAdapter
        if (adapter == null || !_state.value.bluetoothSupported) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    statusDetail = "Bluetooth hardware is not available on this device."
                )
            }
            return
        }
        if (!hasAllBlePermissions()) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    statusDetail = "Grant Bluetooth permissions before scanning for devices."
                )
            }
            return
        }
        if (!adapter.isEnabled) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.DISCONNECTED,
                    bluetoothEnabled = false,
                    statusDetail = "Turn on Bluetooth to scan for your ESP32 / Bluetooth buzzer."
                )
            }
            return
        }

        stopScan()
        val scanner = adapter.bluetoothLeScanner
        activeScanner = scanner
        _state.update {
            it.copy(
                isScanning = true,
                statusDetail = "Scanning nearby Classic SPP & BLE TalkMate devices…",
                troubleshootingHint = null
            )
        }
        var startedAny = false
        try {
            if (hasScanPermission()) {
                if (adapter.isDiscovering) adapter.cancelDiscovery()
                classicDiscoveryStarted = adapter.startDiscovery()
                if (classicDiscoveryStarted) startedAny = true
            }
            if (scanner != null) {
                val settings = ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build()
                scanner.startScan(null, settings, scanCallback)
                startedAny = true
            }
            if (!startedAny) {
                _state.update {
                    it.copy(
                        isScanning = false,
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        statusDetail = "Bluetooth scanner unavailable right now. Ensure Bluetooth is enabled."
                    )
                }
                return
            }
            scanTimeoutJob = scope.launch {
                delay(12_000L)
                stopScan()
            }
        } catch (se: SecurityException) {
            _state.update {
                it.copy(
                    isScanning = false,
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    statusDetail = "Bluetooth scan permission denied (${se.message})."
                )
            }
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isScanning = false,
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    statusDetail = "Could not start Bluetooth scan: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopScan() {
        scanTimeoutJob?.cancel()
        scanTimeoutJob = null
        val scanner = activeScanner
        activeScanner = null
        if (scanner != null && hasScanPermission()) {
            runCatching { scanner.stopScan(scanCallback) }
        }
        val adapter = bluetoothAdapter
        if (adapter != null && hasScanPermission()) {
            runCatching {
                if (adapter.isDiscovering) adapter.cancelDiscovery()
            }
        }
        classicDiscoveryStarted = false
        _state.update { current ->
            if (!current.isScanning) current
            else current.copy(
                isScanning = false,
                statusDetail = if (current.status == BuzzerConnectionStatus.CONNECTED) {
                    current.statusDetail
                } else if (current.discoveredDevices.isEmpty()) {
                    "Connect a TalkMate ESP32 or compatible Bluetooth buzzer."
                } else {
                    "Found ${current.discoveredDevices.size} Bluetooth device(s). Tap Connect on your ESP32."
                }
            )
        }
    }

    @SuppressLint("MissingPermission")
    override fun pairDevice(address: String) {
        if (!hasConnectPermission()) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    statusDetail = "Bluetooth Connect permission required before pairing."
                )
            }
            return
        }
        val normalized = address.trim().uppercase()
        val adapter = bluetoothAdapter ?: return
        val device = runCatching { adapter.getRemoteDevice(normalized) }.getOrNull() ?: return
        lastTargetAddress = normalized
        lastTargetName = device.name ?: normalized
        if (device.bondState == BluetoothDevice.BOND_BONDED) {
            connect(normalized, lastTargetName)
            return
        }
        _state.update {
            it.copy(
                status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                deviceAddress = normalized,
                deviceName = lastTargetName,
                statusDetail = "Pairing requested for $lastTargetName ($normalized)… Confirm any system pairing prompt."
            )
        }
        val started = runCatching { device.createBond() }.getOrDefault(false)
        if (!started) connect(normalized, lastTargetName)
    }

    @SuppressLint("MissingPermission")
    override fun connect(address: String, displayNameHint: String) {
        stopScan()
        val normalizedAddress = address.trim().uppercase()
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.DISCONNECTED,
                    bluetoothEnabled = false,
                    statusDetail = "Bluetooth is disabled. Enable Bluetooth before connecting."
                )
            }
            return
        }
        if (!hasConnectPermission()) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    statusDetail = "Bluetooth Connect permission required."
                )
            }
            return
        }
        if (normalizedAddress.isBlank() || !BluetoothAdapter.checkBluetoothAddress(normalizedAddress)) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    statusDetail = "Invalid Bluetooth device address."
                )
            }
            return
        }

        val device = runCatching { adapter.getRemoteDevice(normalizedAddress) }.getOrNull()
        if (device == null) {
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    statusDetail = "Device unavailable ($normalizedAddress). Move closer and scan again."
                )
            }
            return
        }

        closeAllTransports()
        lastTargetAddress = normalizedAddress
        val resolvedName = runCatching { device.name }.getOrNull()?.ifBlank { null }
            ?: displayNameHint.ifBlank { "TalkMate ESP32" }
        lastTargetName = resolvedName

        val shouldUseClassicSpp = shouldUseClassicSpp(device, normalizedAddress, resolvedName)
        val knownRssi = if (shouldUseClassicSpp) {
            null
        } else {
            _state.value.discoveredDevices.firstOrNull { it.address.equals(normalizedAddress, ignoreCase = true) }?.rssi?.takeIf { it != 0 }
        }

        _state.update {
            it.copy(
                status = BuzzerConnectionStatus.CONNECTING,
                deviceName = resolvedName,
                deviceAddress = normalizedAddress,
                protocolType = BuzzerProtocolType.NONE,
                activeTransport = if (shouldUseClassicSpp) BluetoothTransportType.CLASSIC_SPP else BluetoothTransportType.BLE_GATT,
                capabilities = BuzzerDeviceCapabilities(),
                batteryPercent = null,
                rssiDbm = knownRssi,
                negotiatedMtu = 23,
                hardwareStatus = null,
                latestAck = null,
                lastHardwareResponse = null,
                statusDetail = if (shouldUseClassicSpp) {
                    "Connecting via Bluetooth Classic SPP to $resolvedName ($normalizedAddress)…"
                } else {
                    "Connecting via BLE GATT to $resolvedName ($normalizedAddress)…"
                },
                troubleshootingHint = null
            )
        }

        if (shouldUseClassicSpp) {
            classicSppTransport.connect(adapter, device, resolvedName, normalizedAddress)
            return
        }

        connectTimeoutJob?.cancel()
        connectTimeoutJob = scope.launch {
            delay(14_000L)
            if (_state.value.status == BuzzerConnectionStatus.CONNECTING && activeGatt != null) {
                closeGattSafely()
                _state.update {
                    it.copy(
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        protocolType = BuzzerProtocolType.NONE,
                        activeTransport = BluetoothTransportType.AUTO,
                        statusDetail = "Connection timed out for $resolvedName ($normalizedAddress).",
                        troubleshootingHint = "Ensure ESP32 is powered via USB/battery, within 10 meters, and not connected to another phone."
                    )
                }
            }
        }

        try {
            activeGatt = device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } catch (se: SecurityException) {
            connectTimeoutJob?.cancel()
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.PAIRING_REQUIRED,
                    statusDetail = "Bluetooth permission missing: ${se.message}"
                )
            }
        } catch (e: Exception) {
            connectTimeoutJob?.cancel()
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.CONNECTION_FAILED,
                    statusDetail = "GATT connection error: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun shouldUseClassicSpp(
        device: BluetoothDevice,
        normalizedAddress: String,
        resolvedName: String
    ): Boolean {
        val devType = runCatching { device.type }.getOrDefault(BluetoothDevice.DEVICE_TYPE_UNKNOWN)
        val hasSppUuid = runCatching {
            device.uuids?.any { it.uuid == BuzzerGattProtocol.SPP_UUID } == true
        }.getOrDefault(false)
        val isBonded = runCatching {
            device.bondState == BluetoothDevice.BOND_BONDED
        }.getOrDefault(false)
        val knownEntry = _state.value.discoveredDevices.firstOrNull {
            it.address.equals(normalizedAddress, ignoreCase = true)
        }
        val looksLikeEsp = isTalkMateOrEspName(resolvedName)

        return when {
            devType == BluetoothDevice.DEVICE_TYPE_CLASSIC -> true
            hasSppUuid -> true
            normalizedAddress in classicDiscoveredAddresses && normalizedAddress !in bleEspGattAddresses -> true
            knownEntry?.transportType == BluetoothTransportType.CLASSIC_SPP -> true
            devType == BluetoothDevice.DEVICE_TYPE_LE -> false
            normalizedAddress in bleEspGattAddresses -> false
            isBonded && normalizedAddress !in bleScannedAddresses -> true
            looksLikeEsp && normalizedAddress !in bleScannedAddresses -> true
            else -> false
        }
    }

    override fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long) {
        val targetAddress = savedAddress.ifBlank { lastTargetAddress }.ifBlank { _state.value.deviceAddress }
        val targetName = savedName.ifBlank { lastTargetName }.ifBlank { _state.value.deviceName }
        if (targetAddress.isBlank()) {
            startScan()
            return
        }
        _state.update { it.copy(lastConnectedAtMs = maxOf(it.lastConnectedAtMs, savedLastConnectedAt)) }
        connect(targetAddress, targetName)
    }

    @SuppressLint("MissingPermission")
    override fun disconnect() {
        connectTimeoutJob?.cancel()
        connectTimeoutJob = null
        closeAllTransports()
        _state.update {
            it.copy(
                status = BuzzerConnectionStatus.DISCONNECTED,
                protocolType = BuzzerProtocolType.NONE,
                activeTransport = BluetoothTransportType.AUTO,
                capabilities = BuzzerDeviceCapabilities(),
                batteryPercent = null,
                rssiDbm = null,
                negotiatedMtu = 23,
                hardwareStatus = null,
                latestAck = null,
                lastHardwareResponse = null,
                isSendingCommand = false,
                statusDetail = "Disconnected. Connect your TalkMate ESP32 or Bluetooth buzzer.",
                troubleshootingHint = null
            )
        }
    }

    @SuppressLint("MissingPermission")
    override fun refreshBatteryLevel() {
        val gatt = activeGatt ?: return
        val batteryChar = activeBatteryChar ?: return
        if (!hasConnectPermission()) return
        runCatching { gatt.readCharacteristic(batteryChar) }
    }

    @SuppressLint("MissingPermission")
    override fun refreshSignalStrength() {
        val gatt = activeGatt ?: return
        if (!hasConnectPermission()) return
        runCatching { gatt.readRemoteRssi() }
    }

    override suspend fun sendBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult {
        if (activeProtocol == BuzzerProtocolType.CLASSIC_SPP) {
            return sendClassicSppCommand(
                commandType = request.commandType,
                isTest = request.isTest,
                buzzerActive = request.buzzerActive,
                commandId = request.commandId
            )
        }
        if (activeProtocol == BuzzerProtocolType.TALKMATE_ESP32) {
            return sendEsp32Command(
                Esp32CommandPayload(
                    commandId = request.commandId,
                    type = request.commandType,
                    symbolId = request.symbolId,
                    led = request.ledColor,
                    buzzer = request.buzzerActive,
                    pattern = request.pattern,
                    volumePercent = request.volumePercent,
                    durationMs = request.durationMs,
                    sosPriority = request.sosPriority
                )
            )
        }
        return sendLegacyBuzzerAlert(request)
    }

    override suspend fun testLed(color: HardwareLedColor, durationMs: Int): BuzzerDispatchResult =
        sendEsp32Command(
            Esp32CommandPayload(
                type = Esp32CommandType.TEST_LED,
                symbolId = "test_led_${color.key.lowercase()}",
                led = color,
                buzzer = false,
                durationMs = durationMs
            )
        )

    override suspend fun testAllHardware(
        pattern: BuzzerAlertPattern,
        volumePercent: Int,
        durationMs: Int
    ): BuzzerDispatchResult =
        sendEsp32Command(
            Esp32CommandPayload(
                type = Esp32CommandType.TEST_ALL,
                symbolId = "test_all",
                led = HardwareLedColor.ALL,
                buzzer = true,
                pattern = pattern,
                volumePercent = volumePercent,
                durationMs = durationMs
            )
        )

    override suspend fun stopHardwareBuzzer(): BuzzerDispatchResult =
        sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.STOP_BUZZER))

    override suspend fun allHardwareOff(): BuzzerDispatchResult =
        sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.ALL_OFF))

    override suspend fun requestHardwareStatus(): BuzzerDispatchResult =
        sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.GET_STATUS))

    override suspend fun pingHardware(): BuzzerDispatchResult =
        sendEsp32Command(Esp32CommandPayload(type = Esp32CommandType.PING))

    override suspend fun sendConfiguration(
        quietMode: Boolean,
        buzzerEnabled: Boolean,
        ledMask: Int?
    ): BuzzerDispatchResult =
        sendEsp32Command(
            Esp32CommandPayload(
                type = Esp32CommandType.SET_CONFIGURATION,
                configQuietMode = quietMode,
                configBuzzerEnabled = buzzerEnabled,
                configLedMask = ledMask
            )
        )

    private suspend fun sendClassicSppCommand(
        commandType: Esp32CommandType,
        isTest: Boolean,
        buzzerActive: Boolean,
        commandId: String
    ): BuzzerDispatchResult {
        if (_state.value.status != BuzzerConnectionStatus.CONNECTED || !classicSppTransport.isConnected()) {
            return BuzzerDispatchResult(
                success = false,
                detail = "ESP32 Bluetooth Classic SPP socket is disconnected.",
                protocolUsed = BuzzerProtocolType.NONE,
                commandId = commandId
            )
        }
        val wireCommand = BuzzerGattProtocol.buildClassicSppCommand(
            commandType = commandType,
            isTest = isTest,
            buzzerActive = buzzerActive
        ) ?: return BuzzerDispatchResult(
            success = true,
            detail = "Bluetooth Classic SPP connected to ${_state.value.deviceName} (ready for TEST, ALERT, STOP).",
            protocolUsed = BuzzerProtocolType.CLASSIC_SPP,
            commandId = commandId
        )

        lastSppCommandId = commandId
        _state.update { it.copy(isSendingCommand = true) }
        return try {
            val sendResult = classicSppTransport.sendCommand(wireCommand)
            if (sendResult.isSuccess) {
                val reply = sendResult.getOrNull()
                val cmdName = wireCommand.trim()
                val detailMsg = if (!reply.isNullOrBlank()) {
                    "Sent $cmdName • ESP32: $reply"
                } else {
                    "Sent $cmdName to ${_state.value.deviceName} via Bluetooth Classic SPP."
                }
                val ack = if (!reply.isNullOrBlank()) {
                    Esp32HardwareAck(
                        commandId = commandId,
                        type = "SPP_RX",
                        status = if (reply.contains("ERR", true) || reply.contains("FAIL", true)) "ERROR" else "OK",
                        message = reply
                    )
                } else null
                _state.update {
                    it.copy(
                        statusDetail = detailMsg,
                        latestAck = ack ?: it.latestAck
                    )
                }
                BuzzerDispatchResult(
                    success = true,
                    detail = detailMsg,
                    protocolUsed = BuzzerProtocolType.CLASSIC_SPP,
                    commandId = commandId,
                    ack = ack
                )
            } else {
                val err = sendResult.exceptionOrNull()?.message ?: "RFCOMM write failed"
                BuzzerDispatchResult(
                    success = false,
                    detail = "Bluetooth Classic send failed: $err",
                    protocolUsed = BuzzerProtocolType.CLASSIC_SPP,
                    commandId = commandId
                )
            }
        } finally {
            _state.update { it.copy(isSendingCommand = false) }
        }
    }

    private fun handleClassicSppResponseLine(line: String) {
        val clean = line.trim()
        if (clean.isEmpty()) return
        val parsedJsonAck = if (clean.startsWith("{")) Esp32JsonProtocol.parseAcknowledgementJson(clean) else null
        val parsedJsonStatus = if (clean.startsWith("{")) Esp32JsonProtocol.parseStatusJson(clean) else null
        val syntheticAck = parsedJsonAck ?: Esp32HardwareAck(
            commandId = lastSppCommandId.ifBlank { "spp" },
            type = "SPP_RX",
            status = if (clean.contains("ERR", true) || clean.contains("FAIL", true)) "ERROR" else "OK",
            message = clean
        )
        _state.update { current ->
            current.copy(
                lastHardwareResponse = clean,
                latestAck = syntheticAck,
                hardwareStatus = parsedJsonStatus ?: current.hardwareStatus,
                statusDetail = if (current.status == BuzzerConnectionStatus.CONNECTED) {
                    "Connected (${current.deviceName}) • ESP32: $clean"
                } else {
                    current.statusDetail
                }
            )
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun sendEsp32Command(payload: Esp32CommandPayload): BuzzerDispatchResult {
        if (activeProtocol == BuzzerProtocolType.CLASSIC_SPP) {
            return sendClassicSppCommand(
                commandType = payload.type,
                isTest = payload.type in setOf(Esp32CommandType.TEST_BUZZER, Esp32CommandType.TEST_ALL, Esp32CommandType.TEST_LED),
                buzzerActive = payload.buzzer,
                commandId = payload.commandId
            )
        }
        return writeMutex.withLock {
            val gatt = activeGatt
            val writeChar = activeWriteChar
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED || gatt == null || writeChar == null) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "ESP32 hardware is disconnected.",
                    protocolUsed = BuzzerProtocolType.NONE,
                    commandId = payload.commandId
                )
            }
            if (activeProtocol != BuzzerProtocolType.TALKMATE_ESP32) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "Connected device uses ${activeProtocol.label} and does not support ESP32 LED/JSON commands.",
                    protocolUsed = activeProtocol,
                    commandId = payload.commandId
                )
            }
            if (!hasConnectPermission()) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "Bluetooth Connect permission denied.",
                    protocolUsed = activeProtocol,
                    commandId = payload.commandId
                )
            }

            val json = Esp32JsonProtocol.buildCommandJson(payload)
            val validation = Esp32JsonProtocol.validateCommandJson(json)
            if (validation.isFailure) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = validation.exceptionOrNull()?.message ?: "Invalid ESP32 command payload.",
                    protocolUsed = activeProtocol,
                    commandId = payload.commandId
                )
            }

            val maxWriteBytes = (_state.value.negotiatedMtu - 3).coerceIn(20, 512)
            val packets = Esp32JsonProtocol.encodeForTransport(
                json = json,
                maxWriteBytes = maxWriteBytes,
                transferId = payload.commandId
            )

            val writeType = if ((writeChar.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) {
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            } else {
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            }

            _state.update { it.copy(isSendingCommand = true) }
            try {
                val maxAttempts = 3
                var lastFailureReason = "ESP32 did not acknowledge command (${payload.commandId})."
                for (attempt in 1..maxAttempts) {
                    val ackDeferred = ackTracker.registerWaiter(payload.commandId)
                    var writeOk = true
                    for (packet in packets) {
                        val writeDeferred = CompletableDeferred<Int>()
                        pendingWriteDeferred = writeDeferred
                        val initiated = runCatching {
                            BleCompatGattWriter.writeCharacteristicCompat(gatt, writeChar, packet, writeType)
                        }.getOrDefault(false)
                        if (!initiated) {
                            pendingWriteDeferred = null
                            writeOk = false
                            lastFailureReason = "BLE stack rejected packet write (attempt $attempt)."
                            break
                        }
                        if (writeType == BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) {
                            val gattStatus = withTimeoutOrNull(2_000L) { writeDeferred.await() }
                            pendingWriteDeferred = null
                            if (gattStatus != BluetoothGatt.GATT_SUCCESS) {
                                writeOk = false
                                lastFailureReason = if (gattStatus == null) {
                                    "BLE characteristic write timed out (attempt $attempt)."
                                } else {
                                    "GATT write error $gattStatus (attempt $attempt)."
                                }
                                break
                            }
                        } else {
                            pendingWriteDeferred = null
                            if (packets.size > 1) delay(15L)
                        }
                    }

                    if (!writeOk) {
                        ackTracker.removeWaiter(payload.commandId)
                        if (attempt < maxAttempts) {
                            delay(120L)
                            continue
                        } else {
                            break
                        }
                    }

                    val ack = withTimeoutOrNull(2_500L) { ackDeferred.await() }
                    ackTracker.removeWaiter(payload.commandId)
                    if (ack != null) {
                        runCatching { gatt.readRemoteRssi() }
                        return@withLock if (ack.isSuccess) {
                            val ackMsg = ack.message.ifBlank { "${payload.type.wireName} acknowledged" }
                            BuzzerDispatchResult(
                                success = true,
                                detail = "ESP32: $ackMsg",
                                protocolUsed = BuzzerProtocolType.TALKMATE_ESP32,
                                commandId = payload.commandId,
                                ack = ack
                            )
                        } else {
                            BuzzerDispatchResult(
                                success = false,
                                detail = ack.message.ifBlank { "ESP32 reported error (${ack.status})" },
                                protocolUsed = BuzzerProtocolType.TALKMATE_ESP32,
                                commandId = payload.commandId,
                                ack = ack
                            )
                        }
                    } else {
                        lastFailureReason = "Timed out waiting for ESP32 ACK (${payload.commandId}, attempt $attempt/$maxAttempts)."
                        if (attempt < maxAttempts) delay(150L)
                    }
                }

                BuzzerDispatchResult(
                    success = false,
                    detail = lastFailureReason,
                    protocolUsed = BuzzerProtocolType.TALKMATE_ESP32,
                    commandId = payload.commandId
                )
            } finally {
                _state.update { it.copy(isSendingCommand = false) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun sendLegacyBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult {
        return writeMutex.withLock {
            val gatt = activeGatt
            val writeChar = activeWriteChar
            if (_state.value.status != BuzzerConnectionStatus.CONNECTED || gatt == null || writeChar == null) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "External buzzer is disconnected.",
                    protocolUsed = BuzzerProtocolType.NONE,
                    commandId = request.commandId
                )
            }
            if (!hasConnectPermission()) {
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "Bluetooth Connect permission denied.",
                    protocolUsed = activeProtocol,
                    commandId = request.commandId
                )
            }

            val payload = when (activeProtocol) {
                BuzzerProtocolType.SIG_IMMEDIATE_ALERT -> BuzzerGattProtocol.buildImmediateAlertBytes(request)
                BuzzerProtocolType.NORDIC_UART,
                BuzzerProtocolType.HM10_SERIAL -> BuzzerGattProtocol.buildTextCommandPacket(request)
                BuzzerProtocolType.CLASSIC_SPP,
                BuzzerProtocolType.TALKMATE_ESP32,
                BuzzerProtocolType.NONE -> return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "No writable buzzer GATT service.",
                    protocolUsed = activeProtocol
                )
            }

            val writeType = if (activeProtocol == BuzzerProtocolType.SIG_IMMEDIATE_ALERT &&
                (writeChar.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
            ) {
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            } else {
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            }

            val deferred = CompletableDeferred<Int>()
            pendingWriteDeferred = deferred
            val initiated = runCatching {
                BleCompatGattWriter.writeCharacteristicCompat(gatt, writeChar, payload, writeType)
            }.getOrDefault(false)

            if (!initiated) {
                pendingWriteDeferred = null
                return@withLock BuzzerDispatchResult(
                    success = false,
                    detail = "Bluetooth stack rejected buzzer write command.",
                    protocolUsed = activeProtocol
                )
            }

            val status = withTimeoutOrNull(3_000L) { deferred.await() }
            pendingWriteDeferred = null
            if (status == BluetoothGatt.GATT_SUCCESS ||
                (status == null && writeType == BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)
            ) {
                BuzzerDispatchResult(
                    success = true,
                    detail = "Triggered ${request.pattern.label} on ${_state.value.deviceName}.",
                    protocolUsed = activeProtocol,
                    commandId = request.commandId
                )
            } else {
                BuzzerDispatchResult(
                    success = false,
                    detail = if (status == null) "Buzzer write timed out." else "GATT write failed (status $status).",
                    protocolUsed = activeProtocol,
                    commandId = request.commandId
                )
            }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                serviceDiscoveryStarted = false
                _state.update {
                    it.copy(statusDetail = "Connected to $lastTargetName. Negotiating MTU & discovering services…")
                }
                if (hasConnectPermission()) {
                    val mtuRequested = runCatching { gatt.requestMtu(247) }.getOrDefault(false)
                    if (!mtuRequested) {
                        beginServiceDiscovery(gatt)
                    } else {
                        mtuFallbackJob?.cancel()
                        mtuFallbackJob = scope.launch {
                            delay(1_500L)
                            if (!serviceDiscoveryStarted && activeGatt === gatt) {
                                beginServiceDiscovery(gatt)
                            }
                        }
                    }
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                connectTimeoutJob?.cancel()
                mtuFallbackJob?.cancel()
                val wasConnecting = _state.value.status == BuzzerConnectionStatus.CONNECTING
                closeGattSafely()
                pendingWriteDeferred?.complete(status)
                _state.update {
                    it.copy(
                        status = if (wasConnecting || status != BluetoothGatt.GATT_SUCCESS) {
                            BuzzerConnectionStatus.CONNECTION_FAILED
                        } else {
                            BuzzerConnectionStatus.DISCONNECTED
                        },
                        protocolType = BuzzerProtocolType.NONE,
                        capabilities = BuzzerDeviceCapabilities(),
                        batteryPercent = null,
                        rssiDbm = null,
                        negotiatedMtu = 23,
                        hardwareStatus = null,
                        latestAck = null,
                        isSendingCommand = false,
                        statusDetail = if (wasConnecting || status != BluetoothGatt.GATT_SUCCESS) {
                            "Connection lost with $lastTargetName (status $status). Voice & SMS remain active."
                        } else {
                            "Disconnected from $lastTargetName."
                        },
                        troubleshootingHint = if (wasConnecting || status != BluetoothGatt.GATT_SUCCESS) {
                            "Check ESP32 power and distance, then tap Reconnect."
                        } else null
                    )
                }
            }
        }

        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            mtuFallbackJob?.cancel()
            val effectiveMtu = if (status == BluetoothGatt.GATT_SUCCESS && mtu >= 23) mtu else 23
            _state.update { it.copy(negotiatedMtu = effectiveMtu) }
            beginServiceDiscovery(gatt)
        }

        @SuppressLint("MissingPermission")
        private fun beginServiceDiscovery(gatt: BluetoothGatt) {
            if (serviceDiscoveryStarted || !hasConnectPermission()) return
            serviceDiscoveryStarted = true
            val started = runCatching { gatt.discoverServices() }.getOrDefault(false)
            if (!started) {
                connectTimeoutJob?.cancel()
                closeGattSafely()
                _state.update {
                    it.copy(
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        statusDetail = "Failed to start GATT service discovery on $lastTargetName."
                    )
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                connectTimeoutJob?.cancel()
                closeGattSafely()
                _state.update {
                    it.copy(
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        statusDetail = "GATT service discovery failed (status $status)."
                    )
                }
                return
            }

            val espService = gatt.getService(Esp32BleUuids.SERVICE_UUID)
            if (espService != null) {
                val cmdChar = espService.getCharacteristic(Esp32BleUuids.COMMAND_CHAR_UUID)
                val statusChar = espService.getCharacteristic(Esp32BleUuids.STATUS_CHAR_UUID)
                val ackChar = espService.getCharacteristic(Esp32BleUuids.ACK_CHAR_UUID)
                if (cmdChar == null || statusChar == null || ackChar == null) {
                    connectTimeoutJob?.cancel()
                    closeGattSafely()
                    _state.update {
                        it.copy(
                            status = BuzzerConnectionStatus.CONNECTION_FAILED,
                            statusDetail = "TalkMate ESP32 service found, but required characteristics (7a100002..0004) are missing.",
                            troubleshootingHint = "Re-flash TalkMate_ESP32.ino firmware and reboot the ESP32."
                        )
                    }
                    return
                }
                activeWriteChar = cmdChar
                activeStatusChar = statusChar
                activeAckChar = ackChar
                activeProtocol = BuzzerProtocolType.TALKMATE_ESP32
                activeBatteryChar = gatt.getService(BuzzerGattProtocol.BATTERY_SERVICE_UUID)
                    ?.getCharacteristic(BuzzerGattProtocol.BATTERY_LEVEL_CHAR_UUID)

                pendingCccdQueue.clear()
                pendingCccdQueue.addLast(statusChar)
                pendingCccdQueue.addLast(ackChar)
                _state.update {
                    it.copy(statusDetail = "Subscribing to ESP32 Status & ACK notifications…")
                }
                processNextCccd(gatt)
                return
            }

            // Legacy buzzer service fallback
            connectTimeoutJob?.cancel()
            val nusChar = gatt.getService(BuzzerGattProtocol.NORDIC_UART_SERVICE_UUID)
                ?.getCharacteristic(BuzzerGattProtocol.NORDIC_UART_RX_CHAR_UUID)
            val hm10Char = gatt.getService(BuzzerGattProtocol.HM10_SERVICE_UUID)
                ?.getCharacteristic(BuzzerGattProtocol.HM10_CHAR_UUID)
            val iasChar = gatt.getService(BuzzerGattProtocol.IMMEDIATE_ALERT_SERVICE_UUID)
                ?.getCharacteristic(BuzzerGattProtocol.ALERT_LEVEL_CHAR_UUID)

            val (selectedChar, selectedProtocol, caps) = when {
                nusChar != null -> Triple(
                    nusChar,
                    BuzzerProtocolType.NORDIC_UART,
                    BuzzerDeviceCapabilities(supportsVolumeControl = true, supportsDurationControl = true, supportsPatterns = true)
                )
                hm10Char != null -> Triple(
                    hm10Char,
                    BuzzerProtocolType.HM10_SERIAL,
                    BuzzerDeviceCapabilities(supportsVolumeControl = true, supportsDurationControl = true, supportsPatterns = true)
                )
                iasChar != null -> Triple(
                    iasChar,
                    BuzzerProtocolType.SIG_IMMEDIATE_ALERT,
                    BuzzerDeviceCapabilities()
                )
                else -> Triple(null, BuzzerProtocolType.NONE, BuzzerDeviceCapabilities())
            }

            if (selectedChar == null) {
                closeGattSafely()
                _state.update {
                    it.copy(
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        protocolType = BuzzerProtocolType.NONE,
                        capabilities = BuzzerDeviceCapabilities(),
                        statusDetail = "Unsupported device: TalkMate ESP32 (7a100001) or legacy buzzer GATT service not found.",
                        troubleshootingHint = "Ensure TalkMate_ESP32.ino is flashed or connect a Nordic UART / HM-10 / 0x1802 buzzer."
                    )
                }
                return
            }

            val batteryChar = gatt.getService(BuzzerGattProtocol.BATTERY_SERVICE_UUID)
                ?.getCharacteristic(BuzzerGattProtocol.BATTERY_LEVEL_CHAR_UUID)
            activeWriteChar = selectedChar
            activeBatteryChar = batteryChar
            activeProtocol = selectedProtocol
            val finalCaps = caps.copy(supportsBattery = batteryChar != null)
            finalizeConnectedState(gatt, selectedProtocol, finalCaps, batteryChar)
        }

        @SuppressLint("MissingPermission")
        private fun processNextCccd(gatt: BluetoothGatt) {
            val nextChar = pendingCccdQueue.removeFirstOrNull()
            if (nextChar == null) {
                connectTimeoutJob?.cancel()
                val caps = BuzzerDeviceCapabilities(
                    supportsBattery = activeBatteryChar != null,
                    supportsVolumeControl = true,
                    supportsDurationControl = true,
                    supportsPatterns = true,
                    supportsLeds = true,
                    supportsAckNotifications = true,
                    supportsStatusMonitoring = true
                )
                finalizeConnectedState(gatt, BuzzerProtocolType.TALKMATE_ESP32, caps, activeBatteryChar)
                if (((activeStatusChar?.properties ?: 0) and BluetoothGattCharacteristic.PROPERTY_READ) != 0) {
                    activeStatusChar?.let { runCatching { gatt.readCharacteristic(it) } }
                }
                scope.launch {
                    delay(120L)
                    if (_state.value.status == BuzzerConnectionStatus.CONNECTED) {
                        requestHardwareStatus()
                    }
                }
                return
            }
            val result = BleCompatGattWriter.enableCccdNotificationsCompat(gatt, nextChar)
            if (result.isFailure) {
                connectTimeoutJob?.cancel()
                pendingCccdQueue.clear()
                closeGattSafely()
                _state.update {
                    it.copy(
                        status = BuzzerConnectionStatus.CONNECTION_FAILED,
                        statusDetail = result.exceptionOrNull()?.message
                            ?: "Failed to subscribe to ESP32 GATT notifications.",
                        troubleshootingHint = "Verify ESP32 firmware attaches BLE2902 descriptors to Status & ACK characteristics."
                    )
                }
            }
        }

        override fun onDescriptorWrite(
            gatt: BluetoothGatt,
            descriptor: BluetoothGattDescriptor,
            status: Int
        ) {
            if (descriptor.uuid == Esp32BleUuids.CCCD_UUID && activeProtocol == BuzzerProtocolType.TALKMATE_ESP32) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    connectTimeoutJob?.cancel()
                    pendingCccdQueue.clear()
                    closeGattSafely()
                    _state.update {
                        it.copy(
                            status = BuzzerConnectionStatus.CONNECTION_FAILED,
                            statusDetail = "ESP32 CCCD subscription failed (status $status).",
                            troubleshootingHint = "Disconnect and reconnect, or reboot the ESP32 board."
                        )
                    }
                    return
                }
                processNextCccd(gatt)
            }
        }

        @SuppressLint("MissingPermission")
        private fun finalizeConnectedState(
            gatt: BluetoothGatt,
            protocol: BuzzerProtocolType,
            caps: BuzzerDeviceCapabilities,
            batteryChar: BluetoothGattCharacteristic?
        ) {
            val connectedAt = System.currentTimeMillis()
            _state.update {
                it.copy(
                    status = BuzzerConnectionStatus.CONNECTED,
                    deviceName = lastTargetName,
                    deviceAddress = lastTargetAddress,
                    protocolType = protocol,
                    capabilities = caps,
                    lastConnectedAtMs = connectedAt,
                    statusDetail = "Connected to $lastTargetName via ${protocol.label}.",
                    troubleshootingHint = null
                )
            }
            if (hasConnectPermission()) {
                runCatching { gatt.readRemoteRssi() }
                if (batteryChar != null) {
                    runCatching { gatt.readCharacteristic(batteryChar) }
                }
            }
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            pendingWriteDeferred?.complete(status)
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            handleCharacteristicRead(characteristic, value, status)
        }

        @Deprecated("Deprecated in Android API 33")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            @Suppress("DEPRECATION")
            val bytes = characteristic.value ?: return
            handleCharacteristicRead(characteristic, bytes, status)
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            handleNotification(characteristic, value)
        }

        @Deprecated("Deprecated in Android API 33")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            @Suppress("DEPRECATION")
            val bytes = characteristic.value ?: return
            handleNotification(characteristic, bytes)
        }

        override fun onReadRemoteRssi(gatt: BluetoothGatt, rssi: Int, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                _state.update { it.copy(rssiDbm = rssi) }
            }
        }

        private fun handleCharacteristicRead(
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            if (status != BluetoothGatt.GATT_SUCCESS || value.isEmpty()) return
            when (characteristic.uuid) {
                BuzzerGattProtocol.BATTERY_LEVEL_CHAR_UUID -> {
                    val level = (value[0].toInt() and 0xFF).coerceIn(0, 100)
                    _state.update { it.copy(batteryPercent = level) }
                }
                Esp32BleUuids.STATUS_CHAR_UUID -> handleStatusPayload(value)
                Esp32BleUuids.ACK_CHAR_UUID -> handleAckPayload(value)
            }
        }

        private fun handleNotification(characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            if (value.isEmpty()) return
            when (characteristic.uuid) {
                Esp32BleUuids.ACK_CHAR_UUID -> handleAckPayload(value)
                Esp32BleUuids.STATUS_CHAR_UUID -> handleStatusPayload(value)
            }
        }

        private fun handleAckPayload(value: ByteArray) {
            val raw = value.toString(Charsets.UTF_8)
            val ack = Esp32JsonProtocol.parseAcknowledgementJson(raw) ?: return
            _state.update { it.copy(latestAck = ack) }
            ackTracker.completeWithAck(ack)
        }

        private fun handleStatusPayload(value: ByteArray) {
            val raw = value.toString(Charsets.UTF_8)
            val hwStatus = Esp32JsonProtocol.parseStatusJson(raw) ?: return
            _state.update { current ->
                current.copy(
                    hardwareStatus = hwStatus,
                    batteryPercent = hwStatus.batteryPercent ?: current.batteryPercent,
                    capabilities = current.capabilities.copy(
                        supportsBattery = current.capabilities.supportsBattery || hwStatus.batteryPercent != null
                    )
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun closeGattSafely() {
        val gatt = activeGatt
        activeGatt = null
        activeWriteChar = null
        activeStatusChar = null
        activeAckChar = null
        activeBatteryChar = null
        if (activeProtocol != BuzzerProtocolType.CLASSIC_SPP) {
            activeProtocol = BuzzerProtocolType.NONE
        }
        serviceDiscoveryStarted = false
        pendingCccdQueue.clear()
        mtuFallbackJob?.cancel()
        pendingWriteDeferred?.cancel()
        pendingWriteDeferred = null
        ackTracker.cancelAll()
        if (gatt != null) {
            runCatching {
                if (hasConnectPermission()) gatt.disconnect()
                gatt.close()
            }
        }
    }

    private fun closeAllTransports() {
        closeGattSafely()
        classicSppTransport.close()
        activeProtocol = BuzzerProtocolType.NONE
    }

    override fun release() {
        stopScan()
        connectTimeoutJob?.cancel()
        closeAllTransports()
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(systemBluetoothReceiver) }
            receiverRegistered = false
        }
        scope.cancel()
    }
}
