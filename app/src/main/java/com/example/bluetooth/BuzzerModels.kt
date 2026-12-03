package com.example.bluetooth

import java.util.UUID

enum class BuzzerConnectionStatus(val key: String, val label: String) {
    CONNECTED("CONNECTED", "Connected"),
    CONNECTING("CONNECTING", "Connecting"),
    DISCONNECTED("DISCONNECTED", "Disconnected"),
    PAIRING_REQUIRED("PAIRING_REQUIRED", "Pairing required"),
    CONNECTION_FAILED("CONNECTION_FAILED", "Connection failed");

    companion object {
        fun fromKey(key: String): BuzzerConnectionStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DISCONNECTED
    }
}

enum class BuzzerAlertPattern(
    val key: String,
    val label: String,
    val description: String,
    val wireCode: String
) {
    PULSE("PULSE", "Gentle Pulse", "2 steady tactile chimes", "PULSE"),
    DOUBLE_CHIME("DOUBLE_CHIME", "Double Chime", "Two crisp attention tones", "DOUBLE"),
    URGENT_BEACON("URGENT_BEACON", "Urgent Beacon", "Rapid 4-burst alert for Pain / Help", "URGENT"),
    CALM_WAVE("CALM_WAVE", "Calm Wave", "Soft low-stress single chime", "CALM");

    companion object {
        fun fromKey(key: String): BuzzerAlertPattern =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PULSE
    }
}

enum class BluetoothTransportType(val label: String) {
    AUTO("Auto"),
    CLASSIC_SPP("Classic SPP"),
    BLE_GATT("BLE GATT")
}

enum class BuzzerProtocolType(val label: String) {
    NONE("No device connected"),
    CLASSIC_SPP("Bluetooth Classic SPP (RFCOMM)"),
    TALKMATE_ESP32("TalkMate ESP32 GATT (7a100001)"),
    NORDIC_UART("TalkMate / Nordic UART BLE (6E400001)"),
    HM10_SERIAL("HM-10 / Serial BLE Module (FFE0)"),
    SIG_IMMEDIATE_ALERT("Bluetooth SIG Immediate Alert (1802)")
}

data class BuzzerDeviceCapabilities(
    val supportsBattery: Boolean = false,
    val supportsVolumeControl: Boolean = false,
    val supportsDurationControl: Boolean = false,
    val supportsPatterns: Boolean = false,
    val supportsLeds: Boolean = false,
    val supportsAckNotifications: Boolean = false,
    val supportsStatusMonitoring: Boolean = false
)

data class DiscoveredBleDevice(
    val name: String,
    val address: String,
    val rssi: Int,
    val isBonded: Boolean = false,
    val hasCompatibleServiceHint: Boolean = false,
    val transportType: BluetoothTransportType = BluetoothTransportType.AUTO,
    val supportsSpp: Boolean = false
)

data class BuzzerConnectionState(
    val status: BuzzerConnectionStatus = BuzzerConnectionStatus.DISCONNECTED,
    val deviceName: String = "",
    val deviceAddress: String = "",
    val protocolType: BuzzerProtocolType = BuzzerProtocolType.NONE,
    val activeTransport: BluetoothTransportType = BluetoothTransportType.AUTO,
    val capabilities: BuzzerDeviceCapabilities = BuzzerDeviceCapabilities(),
    val batteryPercent: Int? = null,
    val rssiDbm: Int? = null,
    val negotiatedMtu: Int = 23,
    val hardwareStatus: Esp32HardwareStatus? = null,
    val latestAck: Esp32HardwareAck? = null,
    val lastHardwareResponse: String? = null,
    val isSendingCommand: Boolean = false,
    val isScanning: Boolean = false,
    val bluetoothEnabled: Boolean = true,
    val bluetoothSupported: Boolean = true,
    val permissionsGranted: Boolean = false,
    val discoveredDevices: List<DiscoveredBleDevice> = emptyList(),
    val statusDetail: String = "Connect a TalkMate ESP32 or compatible Bluetooth buzzer.",
    val lastConnectedAtMs: Long = 0L,
    val troubleshootingHint: String? = null
)

data class BuzzerCommandRequest(
    val symbolId: String,
    val symbolLabel: String,
    val pattern: BuzzerAlertPattern,
    val volumePercent: Int,
    val durationMs: Int,
    val isTest: Boolean = false,
    val commandId: String = Esp32JsonProtocol.nextCommandId(),
    val commandType: Esp32CommandType = Esp32CommandType.ALERT,
    val ledColor: HardwareLedColor = HardwareLedColor.NONE,
    val buzzerActive: Boolean = true,
    val sosPriority: Boolean = false
)

data class BuzzerDispatchResult(
    val success: Boolean,
    val detail: String,
    val protocolUsed: BuzzerProtocolType = BuzzerProtocolType.NONE,
    val commandId: String = "",
    val ack: Esp32HardwareAck? = null
)

data class BuzzerChildBanner(
    val symbolId: String,
    val symbolLabel: String,
    val messageText: String,
    val ledColor: HardwareLedColor = HardwareLedColor.NONE,
    val timestampMs: Long = System.currentTimeMillis()
)

object BuzzerGattProtocol {
    // Standard Bluetooth Classic Serial Port Profile (SPP / RFCOMM) UUID for ESP32 BluetoothSerial
    val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Nordic UART Service (standard for ESP32 / nRF52 / Arduino BLE / Pico W custom buzzers)
    val NORDIC_UART_SERVICE_UUID: UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
    val NORDIC_UART_RX_CHAR_UUID: UUID = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")
    val NORDIC_UART_TX_CHAR_UUID: UUID = UUID.fromString("6E400003-B5A3-F393-E0A9-E50E24DCCA9E")

    // HM-10 / JDY / CC2541 Transparent UART BLE Buzzer Module
    val HM10_SERVICE_UUID: UUID = UUID.fromString("0000FFE0-0000-1000-8000-00805F9B34FB")
    val HM10_CHAR_UUID: UUID = UUID.fromString("0000FFE1-0000-1000-8000-00805F9B34FB")

    // Bluetooth SIG Immediate Alert Service (iTag / BLE keyfinder / hardware alert beacons)
    val IMMEDIATE_ALERT_SERVICE_UUID: UUID = UUID.fromString("00001802-0000-1000-8000-00805F9B34FB")
    val ALERT_LEVEL_CHAR_UUID: UUID = UUID.fromString("00002A06-0000-1000-8000-00805F9B34FB")

    // Bluetooth SIG Standard Battery Service
    val BATTERY_SERVICE_UUID: UUID = UUID.fromString("0000180F-0000-1000-8000-00805F9B34FB")
    val BATTERY_LEVEL_CHAR_UUID: UUID = UUID.fromString("00002A19-0000-1000-8000-00805F9B34FB")

    fun buildClassicSppCommand(
        commandType: Esp32CommandType,
        isTest: Boolean = false,
        buzzerActive: Boolean = true
    ): String? {
        return when {
            commandType == Esp32CommandType.STOP_BUZZER ||
                commandType == Esp32CommandType.ALL_OFF ||
                (commandType == Esp32CommandType.ALERT && !buzzerActive) -> "STOP\n"
            isTest || commandType in setOf(
                Esp32CommandType.TEST_BUZZER,
                Esp32CommandType.TEST_ALL,
                Esp32CommandType.TEST_LED
            ) -> "TEST\n"
            commandType == Esp32CommandType.ALERT -> "ALERT\n"
            else -> null
        }
    }

    fun buildTextCommandPacket(request: BuzzerCommandRequest): ByteArray {
        val vol = request.volumePercent.coerceIn(10, 100)
        val dur = request.durationMs.coerceIn(300, 5000)
        val cleanSym = request.symbolId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(24)
        val kind = if (request.isTest) "TEST" else "ALERT"
        return "BUZZ:$kind;PAT=${request.pattern.wireCode};VOL=$vol;DUR=$dur;SYM=$cleanSym\n".toByteArray(Charsets.UTF_8)
    }

    fun buildImmediateAlertBytes(request: BuzzerCommandRequest): ByteArray {
        val level: Byte = when {
            request.pattern == BuzzerAlertPattern.URGENT_BEACON || request.volumePercent >= 60 -> 0x02
            else -> 0x01
        }
        return byteArrayOf(level)
    }
}

object BuzzerQuietHoursHelper {
    fun isWithinQuietHours(
        currentMinuteOfDay: Int,
        enabled: Boolean,
        startMinutes: Int,
        endMinutes: Int
    ): Boolean {
        if (!enabled) return false
        val now = ((currentMinuteOfDay % 1440) + 1440) % 1440
        val start = ((startMinutes % 1440) + 1440) % 1440
        val end = ((endMinutes % 1440) + 1440) % 1440
        if (start == end) return false
        return if (start < end) {
            now in start until end
        } else {
            now >= start || now < end
        }
    }

    fun formatMinutes(minutes: Int): String {
        val clamped = ((minutes % 1440) + 1440) % 1440
        val h24 = clamped / 60
        val m = clamped % 60
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%d:%02d %s".format(h12, m, amPm)
    }
}
