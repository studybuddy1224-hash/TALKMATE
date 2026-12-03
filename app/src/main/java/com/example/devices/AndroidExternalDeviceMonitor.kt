package com.example.devices

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.bluetooth.BluetoothTransportType
import com.example.bluetooth.BuzzerGattProtocol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ExternalDeviceMonitor {
    val audioOutputs: StateFlow<List<AudioDeviceSnapshot>>
    val bondedExtras: StateFlow<List<DiscoveredExternalCandidate>>
    fun refresh()
    fun release()
}

class AndroidExternalDeviceMonitor(
    context: Context
) : ExternalDeviceMonitor {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val bluetoothManager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _audioOutputs = MutableStateFlow<List<AudioDeviceSnapshot>>(emptyList())
    override val audioOutputs: StateFlow<List<AudioDeviceSnapshot>> = _audioOutputs.asStateFlow()

    private val _bondedExtras = MutableStateFlow<List<DiscoveredExternalCandidate>>(emptyList())
    override val bondedExtras: StateFlow<List<DiscoveredExternalCandidate>> = _bondedExtras.asStateFlow()

    private val audioCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshAudioDevices()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshAudioDevices()
        }
    }

    private var callbackRegistered = false

    init {
        runCatching {
            audioManager?.registerAudioDeviceCallback(audioCallback, mainHandler)
            callbackRegistered = true
        }
        refresh()
    }

    override fun refresh() {
        refreshAudioDevices()
        refreshBondedBluetoothDevices()
    }

    private fun refreshAudioDevices() {
        val manager = audioManager
        if (manager == null) {
            _audioOutputs.value = emptyList()
            return
        }
        val outputs = runCatching {
            manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
        }.getOrDefault(emptyList())

        val hasExternalAudio = outputs.any { info ->
            info.type in setOf(
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                AudioDeviceInfo.TYPE_USB_DEVICE,
                AudioDeviceInfo.TYPE_USB_HEADSET,
                AudioDeviceInfo.TYPE_HEARING_AID,
                AudioDeviceInfo.TYPE_BLE_HEADSET,
                AudioDeviceInfo.TYPE_BLE_SPEAKER
            )
        }

        val snapshots = outputs.mapNotNull { info ->
            val typeLabel = when (info.type) {
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Device Speaker"
                AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired Headset"
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired Headphones"
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth Audio (A2DP)"
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth Headset (SCO)"
                AudioDeviceInfo.TYPE_USB_DEVICE -> "USB Audio Device"
                AudioDeviceInfo.TYPE_USB_HEADSET -> "USB Headset"
                AudioDeviceInfo.TYPE_HEARING_AID -> "Bluetooth Hearing Aid"
                AudioDeviceInfo.TYPE_BLE_HEADSET -> "LE Audio Headset"
                AudioDeviceInfo.TYPE_BLE_SPEAKER -> "LE Audio Speaker"
                AudioDeviceInfo.TYPE_HDMI -> "HDMI Audio"
                else -> null
            } ?: return@mapNotNull null

            val isBt = info.type in setOf(
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                AudioDeviceInfo.TYPE_HEARING_AID,
                AudioDeviceInfo.TYPE_BLE_HEADSET,
                AudioDeviceInfo.TYPE_BLE_SPEAKER
            )
            val isWired = info.type in setOf(
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_USB_DEVICE,
                AudioDeviceInfo.TYPE_USB_HEADSET,
                AudioDeviceInfo.TYPE_HDMI
            )
            val rawName = info.productName?.toString()?.trim().orEmpty()
            val displayName = when {
                info.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Device Speaker"
                rawName.isNotBlank() && !rawName.equals(Build.MODEL, ignoreCase = true) -> "$rawName ($typeLabel)"
                else -> typeLabel
            }
            val isActive = if (info.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                !hasExternalAudio
            } else {
                true
            }
            AudioDeviceSnapshot(
                id = "${info.id}_${info.type}",
                name = displayName,
                routeTypeLabel = typeLabel,
                isBluetoothAudio = isBt,
                isWiredOrUsb = isWired,
                isActiveRoute = isActive
            )
        }.distinctBy { it.name to it.routeTypeLabel }

        _audioOutputs.value = snapshots
    }

    @SuppressLint("MissingPermission")
    private fun refreshBondedBluetoothDevices() {
        val adapter: BluetoothAdapter = bluetoothManager?.adapter ?: run {
            _bondedExtras.value = emptyList()
            return
        }
        val canConnect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!canConnect || !adapter.isEnabled) {
            _bondedExtras.value = emptyList()
            return
        }

        val list = runCatching {
            adapter.bondedDevices?.mapNotNull { device ->
                val addr = device.address?.trim()?.uppercase() ?: return@mapNotNull null
                val name = device.name?.ifBlank { null } ?: "Paired Bluetooth Device"
                classifyBluetoothDevice(device, addr, name)
            }.orEmpty()
        }.getOrDefault(emptyList())

        _bondedExtras.value = list
    }

    @SuppressLint("MissingPermission")
    private fun classifyBluetoothDevice(
        device: BluetoothDevice,
        address: String,
        name: String
    ): DiscoveredExternalCandidate {
        val lower = name.lowercase()
        val majorClass = runCatching { device.bluetoothClass?.majorDeviceClass }.getOrNull()
        val isEsp = lower.contains("talkmate") || lower.contains("esp32") || lower.contains("esp-") || lower.contains("esp_") || lower.contains("hc-0")
        val isAudio = majorClass == BluetoothClass.Device.Major.AUDIO_VIDEO ||
            lower.contains("airpod") || lower.contains("headphone") || lower.contains("speaker") ||
            lower.contains("buds") || lower.contains("hearing")
        val isAccessibility = majorClass == BluetoothClass.Device.Major.PERIPHERAL ||
            lower.contains("switch") || lower.contains("braille") || lower.contains("assist") ||
            lower.contains("keyboard") || lower.contains("hearing")
        val isComm = isEsp || lower.contains("buzzer") || lower.contains("bell") || lower.contains("aac")
        val devType = runCatching { device.type }.getOrDefault(BluetoothDevice.DEVICE_TYPE_UNKNOWN)
        val hasSppUuid = runCatching {
            device.uuids?.any { it.uuid == BuzzerGattProtocol.SPP_UUID } == true
        }.getOrDefault(false)
        val supportsBle = devType == BluetoothDevice.DEVICE_TYPE_LE ||
            devType == BluetoothDevice.DEVICE_TYPE_DUAL
        val supportsClassicSpp = devType == BluetoothDevice.DEVICE_TYPE_CLASSIC ||
            hasSppUuid ||
            (isEsp && devType != BluetoothDevice.DEVICE_TYPE_LE)
        val transportType = when {
            supportsClassicSpp -> BluetoothTransportType.CLASSIC_SPP
            supportsBle -> BluetoothTransportType.BLE_GATT
            else -> BluetoothTransportType.AUTO
        }

        val categories = linkedSetOf(ExternalDeviceCategory.BLUETOOTH).apply {
            if (isEsp || hasSppUuid) add(ExternalDeviceCategory.ESP32_IOT)
            if (isAudio) add(ExternalDeviceCategory.AUDIO)
            if (isAccessibility) add(ExternalDeviceCategory.ACCESSIBILITY)
            if (isComm || isEsp || hasSppUuid) add(ExternalDeviceCategory.COMMUNICATION)
        }

        val primary = when {
            isEsp || hasSppUuid -> ExternalDeviceCategory.ESP32_IOT
            isAccessibility -> ExternalDeviceCategory.ACCESSIBILITY
            isAudio -> ExternalDeviceCategory.AUDIO
            isComm -> ExternalDeviceCategory.COMMUNICATION
            else -> ExternalDeviceCategory.BLUETOOTH
        }

        val proto = when {
            isEsp && supportsClassicSpp -> "Bluetooth Classic SPP (RFCOMM)"
            isEsp -> "TalkMate ESP32 / BLE"
            isAudio -> "Bluetooth Audio Profile"
            isAccessibility -> "Bluetooth HID / Assistive"
            supportsClassicSpp -> "Bluetooth Classic SPP (RFCOMM)"
            supportsBle -> "Bluetooth Low Energy"
            else -> "Classic Bluetooth"
        }

        return DiscoveredExternalCandidate(
            address = address,
            name = name,
            primaryCategory = primary,
            categories = categories,
            protocolLabel = proto,
            isBonded = true,
            isEsp32Capable = isEsp || hasSppUuid,
            supportsBleGattConnect = supportsBle,
            supportsClassicSpp = supportsClassicSpp,
            transportType = transportType
        )
    }

    override fun release() {
        if (callbackRegistered) {
            runCatching { audioManager?.unregisterAudioDeviceCallback(audioCallback) }
            callbackRegistered = false
        }
    }
}
