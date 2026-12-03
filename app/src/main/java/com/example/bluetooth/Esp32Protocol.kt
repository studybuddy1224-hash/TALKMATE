package com.example.bluetooth

import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

enum class HardwareLedColor(
    val key: String,
    val label: String,
    val defaultGpioPin: Int?,
    val boardPinLabel: String
) {
    NONE("NONE", "No LED", null, "—"),
    YELLOW("YELLOW", "Yellow LED", 33, "D33 (GPIO 33)"),
    GREEN("GREEN", "Green LED", 26, "D26 (GPIO 26)"),
    BLUE("BLUE", "Blue LED", 27, "D27 (GPIO 27)"),
    RED("RED", "Red LED", 14, "D14 (GPIO 14)"),
    ALL("ALL", "All 4 LEDs", null, "D33, D26, D27, D14");

    companion object {
        fun fromKey(key: String?): HardwareLedColor =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: NONE

        val individualLeds: List<HardwareLedColor> = listOf(YELLOW, GREEN, BLUE, RED)
    }
}

enum class Esp32CommandType(val wireName: String) {
    ALERT("ALERT"),
    TEST_LED("TEST_LED"),
    TEST_BUZZER("TEST_BUZZER"),
    TEST_ALL("TEST_ALL"),
    STOP_BUZZER("STOP_BUZZER"),
    ALL_OFF("ALL_OFF"),
    GET_STATUS("GET_STATUS"),
    SET_CONFIGURATION("SET_CONFIGURATION"),
    PING("PING");

    companion object {
        fun fromWireName(name: String?): Esp32CommandType? =
            entries.firstOrNull { it.wireName.equals(name?.trim(), ignoreCase = true) }
    }
}

data class Esp32CommandPayload(
    val version: Int = Esp32JsonProtocol.PROTOCOL_VERSION,
    val commandId: String = Esp32JsonProtocol.nextCommandId(),
    val type: Esp32CommandType,
    val symbolId: String = "",
    val led: HardwareLedColor = HardwareLedColor.NONE,
    val buzzer: Boolean = false,
    val pattern: BuzzerAlertPattern = BuzzerAlertPattern.PULSE,
    val volumePercent: Int = 80,
    val durationMs: Int = 1000,
    val sosPriority: Boolean = false,
    val configQuietMode: Boolean? = null,
    val configBuzzerEnabled: Boolean? = null,
    val configActiveBuzzerHardware: Boolean? = null,
    val configLedMask: Int? = null
)

data class Esp32HardwareAck(
    val version: Int = 1,
    val commandId: String = "",
    val type: String = "ACK",
    val status: String = "OK",
    val message: String = "",
    val activeLed: HardwareLedColor = HardwareLedColor.NONE,
    val buzzerActive: Boolean = false,
    val uptimeMs: Long = 0L,
    val receivedAtMs: Long = System.currentTimeMillis()
) {
    val isSuccess: Boolean
        get() = status.equals("OK", ignoreCase = true) ||
            status.equals("DUPLICATE", ignoreCase = true)
}

data class Esp32HardwareStatus(
    val online: Boolean = false,
    val firmwareVersion: String = "",
    val deviceName: String = "",
    val activeLed: HardwareLedColor = HardwareLedColor.NONE,
    val buzzerEnabled: Boolean = true,
    val buzzerActive: Boolean = false,
    val quietMode: Boolean = false,
    val activeBuzzerMode: Boolean = true,
    val batteryPercent: Int? = null,
    val lastCommandId: String = "",
    val uptimeMs: Long = 0L,
    val updatedAtMs: Long = System.currentTimeMillis()
)

object Esp32BleUuids {
    val SERVICE_UUID: UUID = UUID.fromString("7a100001-8f4d-4b2a-9d21-6c7e8a9b0001")
    val COMMAND_CHAR_UUID: UUID = UUID.fromString("7a100002-8f4d-4b2a-9d21-6c7e8a9b0002")
    val STATUS_CHAR_UUID: UUID = UUID.fromString("7a100003-8f4d-4b2a-9d21-6c7e8a9b0003")
    val ACK_CHAR_UUID: UUID = UUID.fromString("7a100004-8f4d-4b2a-9d21-6c7e8a9b0004")
    val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
}

object Esp32JsonProtocol {
    const val PROTOCOL_VERSION = 1
    const val MAX_MESSAGE_BYTES = 512
    private val seq = AtomicInteger(100)

    fun nextCommandId(): String {
        val count = seq.incrementAndGet() and 0xFFFF
        val millisPart = (System.currentTimeMillis() and 0xFFFFF).toString(16)
        return "tm_${millisPart}_$count"
    }

    fun buildCommandJson(payload: Esp32CommandPayload): String {
        val cleanCmdId = payload.commandId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32)
            .ifBlank { nextCommandId() }
        val cleanSym = payload.symbolId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
        val obj = JSONObject().apply {
            put("version", PROTOCOL_VERSION)
            put("command_id", cleanCmdId)
            put("type", payload.type.wireName)
            if (cleanSym.isNotEmpty()) put("symbol_id", cleanSym)
            if (payload.led != HardwareLedColor.NONE || payload.type == Esp32CommandType.ALERT || payload.type == Esp32CommandType.TEST_LED) {
                put("led", payload.led.key)
            }
            if (payload.type == Esp32CommandType.ALERT || payload.type == Esp32CommandType.TEST_BUZZER || payload.type == Esp32CommandType.TEST_ALL) {
                put("buzzer", payload.buzzer)
                put("pattern", payload.pattern.wireCode)
                put("volume", payload.volumePercent.coerceIn(10, 100))
            }
            if (payload.type in setOf(
                    Esp32CommandType.ALERT,
                    Esp32CommandType.TEST_LED,
                    Esp32CommandType.TEST_BUZZER,
                    Esp32CommandType.TEST_ALL
                )
            ) {
                put("duration_ms", payload.durationMs.coerceIn(150, 5000))
            }
            if (payload.sosPriority) {
                put("sos", true)
            }
            if (payload.type == Esp32CommandType.SET_CONFIGURATION) {
                payload.configQuietMode?.let { put("quiet_mode", it) }
                payload.configBuzzerEnabled?.let { put("buzzer_enabled", it) }
                payload.configActiveBuzzerHardware?.let { put("active_buzzer", it) }
                payload.configLedMask?.let { put("led_mask", it) }
            }
        }
        return obj.toString()
    }

    fun validateCommandJson(raw: String): Result<JSONObject> {
        val bytes = raw.toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty() || bytes.size > MAX_MESSAGE_BYTES) {
            return Result.failure(
                IllegalArgumentException("Command size ${bytes.size} bytes exceeds limit ($MAX_MESSAGE_BYTES bytes).")
            )
        }
        return runCatching {
            val obj = JSONObject(raw)
            val ver = obj.optInt("version", -1)
            require(ver == PROTOCOL_VERSION) { "Unsupported protocol version: $ver" }
            val cmdId = obj.optString("command_id", "")
            require(cmdId.isNotBlank() && cmdId.length <= 40) { "Missing or invalid command_id" }
            val typeStr = obj.optString("type", "")
            require(Esp32CommandType.fromWireName(typeStr) != null) { "Unknown command type: $typeStr" }
            if (obj.has("led")) {
                val ledKey = obj.optString("led", "")
                require(HardwareLedColor.entries.any { it.key.equals(ledKey, ignoreCase = true) }) {
                    "Unsupported LED color: $ledKey"
                }
            }
            if (obj.has("duration_ms")) {
                val dur = obj.optInt("duration_ms", -1)
                require(dur in 100..10_000) { "duration_ms out of range: $dur" }
            }
            obj
        }
    }

    /**
     * MTU-aware packet splitter.
     * - When the payload fits inside [maxWriteBytes] (e.g. negotiated MTU - 3 = 244 bytes),
     *   returns a single raw UTF-8 JSON packet.
     * - When [maxWriteBytes] is smaller (e.g. default 20-byte ATT payload), splits into framed chunks:
     *   `#<id4>:<idx>/<tot>|<utf8_slice>` where each chunk is <= maxWriteBytes.
     */
    fun encodeForTransport(json: String, maxWriteBytes: Int, transferId: String = "0001"): List<ByteArray> {
        val rawBytes = json.toByteArray(Charsets.UTF_8)
        require(rawBytes.size <= MAX_MESSAGE_BYTES) {
            "Command payload exceeds max size ($MAX_MESSAGE_BYTES bytes)."
        }
        val effectiveLimit = maxWriteBytes.coerceAtLeast(20)
        if (rawBytes.size <= effectiveLimit) {
            return listOf(rawBytes)
        }

        val shortTag = transferId.replace(Regex("[^a-zA-Z0-9]"), "").takeLast(4).padStart(4, '0')
        // Worst-case header e.g. "#0001:10/25|" = 13 bytes. Ensure payload slice fits cleanly.
        val bodyBytesPerChunk = (effectiveLimit - 13).coerceAtLeast(6)
        val slices = rawBytes.toList().chunked(bodyBytesPerChunk) { it.toByteArray() }
        val total = slices.size
        return slices.mapIndexed { idx, slice ->
            val header = "#$shortTag:${idx + 1}/$total|".toByteArray(Charsets.UTF_8)
            header + slice
        }
    }

    fun parseAcknowledgementJson(raw: String): Esp32HardwareAck? = runCatching {
        val obj = JSONObject(raw.trim())
        val cmdId = obj.optString("command_id", "").trim()
        val status = obj.optString("status", "OK").trim().ifBlank { "OK" }
        Esp32HardwareAck(
            version = obj.optInt("version", PROTOCOL_VERSION),
            commandId = cmdId,
            type = obj.optString("type", "ACK"),
            status = status,
            message = obj.optString("message", status),
            activeLed = HardwareLedColor.fromKey(obj.optString("active_led", "NONE")),
            buzzerActive = obj.optBoolean("buzzer_active", false),
            uptimeMs = obj.optLong("uptime_ms", 0L)
        )
    }.getOrNull()

    fun parseStatusJson(raw: String): Esp32HardwareStatus? = runCatching {
        val obj = JSONObject(raw.trim())
        val battery: Int? = if (obj.has("battery_percent") && !obj.isNull("battery_percent")) {
            val v = obj.optInt("battery_percent", -1)
            if (v in 0..100) v else null
        } else null
        Esp32HardwareStatus(
            online = obj.optBoolean("online", true),
            firmwareVersion = obj.optString("firmware", ""),
            deviceName = obj.optString("device", ""),
            activeLed = HardwareLedColor.fromKey(obj.optString("active_led", "NONE")),
            buzzerEnabled = obj.optBoolean("buzzer_enabled", true),
            buzzerActive = obj.optBoolean("buzzer_active", false),
            quietMode = obj.optBoolean("quiet_mode", false),
            activeBuzzerMode = obj.optBoolean("active_buzzer", true),
            batteryPercent = battery,
            lastCommandId = obj.optString("last_command_id", ""),
            uptimeMs = obj.optLong("uptime_ms", 0L)
        )
    }.getOrNull()
}

class Esp32ChunkAssembler(
    private val maxMessageBytes: Int = Esp32JsonProtocol.MAX_MESSAGE_BYTES
) {
    private var currentTag: String = ""
    private var expectedTotal: Int = 0
    private var nextIndex: Int = 1
    private val buffer = StringBuilder()

    fun feed(packetBytes: ByteArray): Result<String?> {
        val text = packetBytes.toString(Charsets.UTF_8)
        if (!text.startsWith("#")) {
            reset()
            val valid = Esp32JsonProtocol.validateCommandJson(text)
            return if (valid.isSuccess) Result.success(text) else Result.failure(valid.exceptionOrNull()!!)
        }
        val colonIdx = text.indexOf(':')
        val pipeIdx = text.indexOf('|')
        if (colonIdx <= 1 || pipeIdx <= colonIdx) {
            reset()
            return Result.failure(IllegalArgumentException("Malformed BLE chunk header"))
        }
        val tag = text.substring(1, colonIdx)
        val frac = text.substring(colonIdx + 1, pipeIdx).split('/')
        if (frac.size != 2) {
            reset()
            return Result.failure(IllegalArgumentException("Invalid chunk index header"))
        }
        val index = frac[0].toIntOrNull()
        val total = frac[1].toIntOrNull()
        if (index == null || total == null || index < 1 || total < 1 || index > total || total > 64) {
            reset()
            return Result.failure(IllegalArgumentException("Out-of-bounds chunk index"))
        }
        val slice = text.substring(pipeIdx + 1)
        if (index == 1) {
            currentTag = tag
            expectedTotal = total
            nextIndex = 1
            buffer.clear()
        } else if (tag != currentTag || total != expectedTotal || index != nextIndex) {
            reset()
            return Result.failure(IllegalArgumentException("Out-of-order or mismatched chunk sequence"))
        }
        if (buffer.length + slice.length > maxMessageBytes) {
            reset()
            return Result.failure(IllegalArgumentException("Chunked command exceeds $maxMessageBytes bytes"))
        }
        buffer.append(slice)
        nextIndex++
        if (index == total) {
            val complete = buffer.toString()
            reset()
            val valid = Esp32JsonProtocol.validateCommandJson(complete)
            return if (valid.isSuccess) Result.success(complete) else Result.failure(valid.exceptionOrNull()!!)
        }
        return Result.success(null)
    }

    fun reset() {
        currentTag = ""
        expectedTotal = 0
        nextIndex = 1
        buffer.clear()
    }
}

object DefaultSymbolLedMapper {
    fun defaultLedFor(symbolId: String, categoryKey: String): HardwareLedColor {
        val id = symbolId.lowercase()
        return when {
            id == "sos" || id.startsWith("help_") || id.contains("hurt") || id.contains("pain") || id.contains("medical") ->
                HardwareLedColor.RED
            id.contains("hungry") || id.contains("food") || id.contains("snack") ->
                HardwareLedColor.YELLOW
            id.contains("thirsty") || id.contains("water") || id.contains("milk") || id.contains("drink") ->
                HardwareLedColor.BLUE
            id == "feel_happy" || id == "feel_excited" || id == "ctx_school_done" ->
                HardwareLedColor.GREEN
            categoryKey.equals("HELP", ignoreCase = true) -> HardwareLedColor.RED
            categoryKey.equals("FOOD_DRINKS", ignoreCase = true) -> HardwareLedColor.YELLOW
            categoryKey.equals("FEELINGS", ignoreCase = true) -> HardwareLedColor.BLUE
            categoryKey.equals("HEALTH_COMFORT", ignoreCase = true) -> HardwareLedColor.BLUE
            else -> HardwareLedColor.GREEN
        }
    }
}
