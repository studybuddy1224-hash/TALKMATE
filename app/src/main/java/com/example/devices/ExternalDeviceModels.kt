package com.example.devices

import com.example.bluetooth.BluetoothTransportType
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.BuzzerConnectionStatus
import com.example.bluetooth.BuzzerProtocolType
import com.example.data.local.SavedExternalDeviceEntity

enum class ExternalDeviceCategory(
    val key: String,
    val label: String,
    val description: String
) {
    ALL("ALL", "All Devices", "All connected, paired, audio & recent hardware"),
    BLUETOOTH("BLUETOOTH", "Bluetooth", "BLE & classic Bluetooth peripherals"),
    ESP32_IOT("ESP32_IOT", "ESP32 & IoT", "TalkMate ESP32 DevKit buzzers & 4-LED units"),
    AUDIO("AUDIO", "Audio", "Headphones, Bluetooth audio & USB speakers"),
    ACCESSIBILITY("ACCESSIBILITY", "Accessibility", "Switch inputs, HID controllers & assistive gear"),
    COMMUNICATION("COMMUNICATION", "Communication", "AAC communicators, buzzers & alert receivers"),
    RECENTLY_CONNECTED("RECENTLY_CONNECTED", "Recent", "Previously connected & saved devices");

    companion object {
        fun fromKey(key: String?): ExternalDeviceCategory =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: BLUETOOTH
    }
}

data class AudioDeviceSnapshot(
    val id: String,
    val name: String,
    val routeTypeLabel: String,
    val isBluetoothAudio: Boolean = false,
    val isWiredOrUsb: Boolean = false,
    val isActiveRoute: Boolean = false
)

data class DiscoveredExternalCandidate(
    val address: String,
    val name: String,
    val primaryCategory: ExternalDeviceCategory,
    val categories: Set<ExternalDeviceCategory>,
    val protocolLabel: String,
    val isBonded: Boolean = false,
    val isEsp32Capable: Boolean = false,
    val supportsBleGattConnect: Boolean = false,
    val supportsClassicSpp: Boolean = false,
    val transportType: BluetoothTransportType = BluetoothTransportType.AUTO
)

data class ExternalDeviceUiModel(
    val address: String,
    val name: String,
    val primaryCategory: ExternalDeviceCategory,
    val categories: Set<ExternalDeviceCategory>,
    val status: BuzzerConnectionStatus,
    val protocolLabel: String,
    val transportType: BluetoothTransportType = BluetoothTransportType.AUTO,
    val isEsp32Capable: Boolean = false,
    val isAudioRoute: Boolean = false,
    val isBonded: Boolean = false,
    val isPreferredTarget: Boolean = false,
    val batteryPercent: Int? = null,
    val rssiDbm: Int? = null,
    val lastConnectedAtMs: Long = 0L,
    val supportsConnectDisconnect: Boolean = true,
    val statusSummary: String = ""
)

object ExternalDeviceMerger {

    fun mergeDevices(
        bleState: BuzzerConnectionState,
        bondedExtras: List<DiscoveredExternalCandidate>,
        audioOutputs: List<AudioDeviceSnapshot>,
        savedDevices: List<SavedExternalDeviceEntity>,
        preferredTargetAddress: String
    ): List<ExternalDeviceUiModel> {
        val byAddress = linkedMapOf<String, ExternalDeviceUiModel>()
        val savedByAddr = savedDevices
            .filter { it.address.isNotBlank() }
            .associateBy { it.address.trim().uppercase() }

        fun isPreferred(addr: String): Boolean {
            val upper = addr.trim().uppercase()
            val savedPref = savedByAddr[upper]?.isPreferredTarget == true
            return savedPref || (preferredTargetAddress.isNotBlank() && preferredTargetAddress.trim().equals(upper, ignoreCase = true))
        }

        // 1. Live Classic SPP / BLE connected or transitional device
        val activeAddr = bleState.deviceAddress.trim().uppercase()
        if (activeAddr.isNotBlank()) {
            val isEsp = bleState.protocolType == BuzzerProtocolType.TALKMATE_ESP32 ||
                bleState.protocolType == BuzzerProtocolType.CLASSIC_SPP ||
                bleState.deviceName.contains("esp", ignoreCase = true) ||
                bleState.deviceName.contains("talkmate", ignoreCase = true)
            val saved = savedByAddr[activeAddr]
            val cats = linkedSetOf(
                ExternalDeviceCategory.BLUETOOTH,
                ExternalDeviceCategory.COMMUNICATION
            ).apply {
                if (isEsp) add(ExternalDeviceCategory.ESP32_IOT)
                if ((saved?.lastConnectedAt ?: bleState.lastConnectedAtMs) > 0L) {
                    add(ExternalDeviceCategory.RECENTLY_CONNECTED)
                }
            }
            val protocolText = when {
                bleState.protocolType != BuzzerProtocolType.NONE -> bleState.protocolType.label
                bleState.activeTransport == BluetoothTransportType.CLASSIC_SPP -> BuzzerProtocolType.CLASSIC_SPP.label
                bleState.activeTransport == BluetoothTransportType.BLE_GATT -> "Bluetooth Low Energy"
                else -> "Bluetooth Hardware"
            }
            val summaryText = listOfNotNull(
                bleState.statusDetail.takeIf { it.isNotBlank() },
                bleState.lastHardwareResponse?.takeIf { it.isNotBlank() }?.let { "Reply: $it" }
            ).joinToString(" • ")

            byAddress[activeAddr] = ExternalDeviceUiModel(
                address = activeAddr,
                name = bleState.deviceName.ifBlank { saved?.name ?: "Bluetooth Hardware" },
                primaryCategory = if (isEsp) ExternalDeviceCategory.ESP32_IOT else ExternalDeviceCategory.COMMUNICATION,
                categories = cats,
                status = bleState.status,
                protocolLabel = protocolText,
                transportType = bleState.activeTransport,
                isEsp32Capable = isEsp,
                isBonded = true,
                isPreferredTarget = isPreferred(activeAddr),
                batteryPercent = bleState.batteryPercent ?: bleState.hardwareStatus?.batteryPercent,
                rssiDbm = bleState.rssiDbm,
                lastConnectedAtMs = maxOf(bleState.lastConnectedAtMs, saved?.lastConnectedAt ?: 0L),
                supportsConnectDisconnect = true,
                statusSummary = summaryText
            )
        }

        // 2. Discovered Classic SPP & BLE scan / bonded results
        bleState.discoveredDevices.forEach { dev ->
            val key = dev.address.trim().uppercase()
            if (key.isBlank() || byAddress.containsKey(key)) return@forEach
            val isClassicSpp = dev.supportsSpp || dev.transportType == BluetoothTransportType.CLASSIC_SPP
            val isEsp = isClassicSpp ||
                dev.hasCompatibleServiceHint ||
                dev.name.contains("esp", ignoreCase = true) ||
                dev.name.contains("talkmate", ignoreCase = true)
            val saved = savedByAddr[key]
            val cats = linkedSetOf(
                ExternalDeviceCategory.BLUETOOTH,
                ExternalDeviceCategory.COMMUNICATION
            ).apply {
                if (isEsp) add(ExternalDeviceCategory.ESP32_IOT)
                if (saved != null && saved.lastConnectedAt > 0L) add(ExternalDeviceCategory.RECENTLY_CONNECTED)
            }
            val protocolText = when {
                isClassicSpp -> BuzzerProtocolType.CLASSIC_SPP.label
                isEsp -> "TalkMate ESP32 / BLE"
                else -> "Bluetooth Low Energy"
            }
            val summary = when {
                dev.isBonded && isClassicSpp -> "Paired nearby • Ready for Classic SPP"
                dev.isBonded -> "Paired nearby • Ready to connect"
                else -> "Nearby • Pairing required"
            }
            byAddress[key] = ExternalDeviceUiModel(
                address = key,
                name = dev.name.ifBlank { "Unnamed Bluetooth Device" },
                primaryCategory = if (isEsp) ExternalDeviceCategory.ESP32_IOT else ExternalDeviceCategory.BLUETOOTH,
                categories = cats,
                status = if (dev.isBonded) BuzzerConnectionStatus.DISCONNECTED else BuzzerConnectionStatus.PAIRING_REQUIRED,
                protocolLabel = protocolText,
                transportType = dev.transportType,
                isEsp32Capable = isEsp,
                isBonded = dev.isBonded,
                isPreferredTarget = isPreferred(key),
                batteryPercent = saved?.batteryPercent,
                rssiDbm = dev.rssi.takeIf { it != 0 } ?: saved?.rssiDbm,
                lastConnectedAtMs = saved?.lastConnectedAt ?: 0L,
                supportsConnectDisconnect = true,
                statusSummary = summary
            )
        }

        // 3. System bonded classic / HID / accessibility / audio Bluetooth devices
        bondedExtras.forEach { cand ->
            val key = cand.address.trim().uppercase()
            if (key.isBlank()) return@forEach
            val existing = byAddress[key]
            val saved = savedByAddr[key]
            if (existing != null) {
                val upgradedTransport = if (cand.supportsClassicSpp && existing.transportType == BluetoothTransportType.AUTO) {
                    BluetoothTransportType.CLASSIC_SPP
                } else {
                    existing.transportType
                }
                byAddress[key] = existing.copy(
                    categories = existing.categories + cand.categories,
                    isBonded = true,
                    isEsp32Capable = existing.isEsp32Capable || cand.isEsp32Capable,
                    transportType = upgradedTransport
                )
            } else {
                val cats = cand.categories.toMutableSet().apply {
                    if (saved != null && saved.lastConnectedAt > 0L) add(ExternalDeviceCategory.RECENTLY_CONNECTED)
                }
                byAddress[key] = ExternalDeviceUiModel(
                    address = key,
                    name = cand.name,
                    primaryCategory = cand.primaryCategory,
                    categories = cats,
                    status = BuzzerConnectionStatus.DISCONNECTED,
                    protocolLabel = cand.protocolLabel,
                    transportType = cand.transportType,
                    isEsp32Capable = cand.isEsp32Capable,
                    isBonded = cand.isBonded,
                    isPreferredTarget = isPreferred(key),
                    batteryPercent = saved?.batteryPercent,
                    rssiDbm = saved?.rssiDbm,
                    lastConnectedAtMs = saved?.lastConnectedAt ?: 0L,
                    supportsConnectDisconnect = cand.supportsClassicSpp || cand.supportsBleGattConnect || cand.isEsp32Capable,
                    statusSummary = when {
                        cand.supportsClassicSpp -> "Paired Classic SPP device • Ready to connect"
                        cand.supportsBleGattConnect -> "Bonded device • Tap Connect for BLE GATT"
                        else -> "Paired system peripheral"
                    }
                )
            }
        }

        // 4. Persisted Recently Connected devices that might not currently be in range
        savedDevices.forEach { saved ->
            val key = saved.address.trim().uppercase()
            if (key.isBlank() || byAddress.containsKey(key)) return@forEach
            val cat = ExternalDeviceCategory.fromKey(saved.categoryKey)
            val isEsp = cat == ExternalDeviceCategory.ESP32_IOT ||
                saved.protocolHint.contains("ESP32", ignoreCase = true) ||
                saved.protocolHint.contains("SPP", ignoreCase = true) ||
                saved.name.contains("talkmate", ignoreCase = true)
            val transport = when {
                saved.protocolHint.contains("SPP", ignoreCase = true) ||
                    saved.protocolHint.contains("Classic", ignoreCase = true) -> BluetoothTransportType.CLASSIC_SPP
                saved.protocolHint.contains("BLE", ignoreCase = true) ||
                    saved.protocolHint.contains("GATT", ignoreCase = true) -> BluetoothTransportType.BLE_GATT
                else -> BluetoothTransportType.AUTO
            }
            val cats = linkedSetOf(
                cat,
                ExternalDeviceCategory.BLUETOOTH,
                ExternalDeviceCategory.RECENTLY_CONNECTED
            ).apply {
                if (isEsp) add(ExternalDeviceCategory.ESP32_IOT)
            }
            byAddress[key] = ExternalDeviceUiModel(
                address = key,
                name = saved.name,
                primaryCategory = cat,
                categories = cats,
                status = BuzzerConnectionStatus.DISCONNECTED,
                protocolLabel = saved.protocolHint.ifBlank { "Saved Bluetooth Device" },
                transportType = transport,
                isEsp32Capable = isEsp,
                isBonded = false,
                isPreferredTarget = isPreferred(key),
                batteryPercent = saved.batteryPercent,
                rssiDbm = saved.rssiDbm,
                lastConnectedAtMs = saved.lastConnectedAt,
                supportsConnectDisconnect = true,
                statusSummary = "Saved device • Tap Reconnect when powered on nearby"
            )
        }

        // 5. Real Android Audio Output devices (headphones, BT A2DP, USB audio, speaker)
        audioOutputs.forEach { audio ->
            val key = "AUDIO_${audio.id}".uppercase()
            val cats = linkedSetOf(ExternalDeviceCategory.AUDIO).apply {
                if (audio.isBluetoothAudio) add(ExternalDeviceCategory.BLUETOOTH)
            }
            byAddress[key] = ExternalDeviceUiModel(
                address = key,
                name = audio.name,
                primaryCategory = ExternalDeviceCategory.AUDIO,
                categories = cats,
                status = if (audio.isActiveRoute) BuzzerConnectionStatus.CONNECTED else BuzzerConnectionStatus.DISCONNECTED,
                protocolLabel = audio.routeTypeLabel,
                isEsp32Capable = false,
                isAudioRoute = true,
                isBonded = audio.isBluetoothAudio,
                isPreferredTarget = false,
                batteryPercent = null,
                rssiDbm = null,
                lastConnectedAtMs = 0L,
                supportsConnectDisconnect = false,
                statusSummary = if (audio.isActiveRoute) "Active system audio output" else "Available system audio output"
            )
        }

        return byAddress.values.sortedWith(
            compareByDescending<ExternalDeviceUiModel> { it.status == BuzzerConnectionStatus.CONNECTED }
                .thenByDescending { it.isPreferredTarget }
                .thenByDescending { it.isEsp32Capable }
                .thenByDescending { !it.isAudioRoute }
                .thenByDescending { it.lastConnectedAtMs }
                .thenBy { it.name.lowercase() }
        )
    }
}
