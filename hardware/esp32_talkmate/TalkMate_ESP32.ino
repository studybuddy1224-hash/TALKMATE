/*
 * TalkMate ESP32 BLE Hardware Firmware (Protocol v1)
 *
 * Compatible Hardware: ESP32 DevKit (ESP32-WROOM-32 / ESP32 Dev Module)
 * Indicators & Pinout (Configurable below):
 *   - Buzzer     : GPIO 25 (D25) -> Active Buzzer (+) on D25, (-) to GND (or transistor driver for high-current buzzers)
 *   - Yellow LED : GPIO 33 (D33) -> via 220-330 ohm resistor to GND
 *   - Green LED  : GPIO 26 (D26) -> via 220-330 ohm resistor to GND
 *   - Blue LED   : GPIO 27 (D27) -> via 220-330 ohm resistor to GND
 *   - Red LED    : GPIO 14 (D14) -> via 220-330 ohm resistor to GND
 *
 * BLE GATT Specification:
 *   Service UUID        : 7a100001-8f4d-4b2a-9d21-6c7e8a9b0001
 *   Command Char (W/WN) : 7a100002-8f4d-4b2a-9d21-6c7e8a9b0002
 *   Status Char  (R/N)  : 7a100003-8f4d-4b2a-9d21-6c7e8a9b0003 (+ CCCD 0x2902)
 *   Ack Char     (R/N)  : 7a100004-8f4d-4b2a-9d21-6c7e8a9b0004 (+ CCCD 0x2902)
 *
 * Zero external JSON libraries required — uses only built-in ESP32 Arduino BLE core.
 */

#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>

// ======================= CONFIGURABLE PINOUT =======================
#define PIN_BUZZER      25
#define PIN_LED_YELLOW  33
#define PIN_LED_GREEN   26
#define PIN_LED_BLUE    27
#define PIN_LED_RED     14

// Set true for active DC buzzer, false for passive piezo transducer (PWM tone)
#define BUZZER_IS_ACTIVE_DEFAULT true
#define BUZZER_ACTIVE_HIGH       true
#define PASSIVE_BUZZER_FREQ_HZ   2200
#define PASSIVE_SOS_FREQ_HZ      2900

#define DEVICE_BLE_NAME          "TalkMate-ESP32"
#define FIRMWARE_VERSION         "TalkMate-ESP32-v1.0.0"
#define PROTOCOL_VERSION         1
#define MAX_COMMAND_BYTES        512
#define DEDUP_HISTORY_SIZE       16

// ======================= BLE GATT UUIDS ============================
#define SERVICE_UUID       "7a100001-8f4d-4b2a-9d21-6c7e8a9b0001"
#define COMMAND_CHAR_UUID  "7a100002-8f4d-4b2a-9d21-6c7e8a9b0002"
#define STATUS_CHAR_UUID   "7a100003-8f4d-4b2a-9d21-6c7e8a9b0003"
#define ACK_CHAR_UUID      "7a100004-8f4d-4b2a-9d21-6c7e8a9b0004"

// ======================= HARDWARE & BLE STATE ======================
BLEServer* pServer = nullptr;
BLECharacteristic* pCommandChar = nullptr;
BLECharacteristic* pStatusChar = nullptr;
BLECharacteristic* pAckChar = nullptr;

volatile bool deviceConnected = false;
volatile bool shouldRestartAdvertising = false;

bool cfgQuietMode = false;
bool cfgBuzzerEnabled = true;
bool cfgActiveBuzzerHardware = BUZZER_IS_ACTIVE_DEFAULT;
int  cfgLedMask = 0x0F; // bit0=Yellow, bit1=Green, bit2=Blue, bit3=Red

String activeLedName = "NONE";
bool ledActive = false;
unsigned long ledEndAtMs = 0;

bool buzzerRunning = false;
bool buzzerPinOn = false;
unsigned long buzzerStartMs = 0;
unsigned long buzzerEndAtMs = 0;
unsigned long buzzerNextToggleMs = 0;
String buzzerPattern = "PULSE";
int buzzerVolumePercent = 80;
bool buzzerSosTone = false;

String lastCommandId = "";
String recentCmdIds[DEDUP_HISTORY_SIZE];
int recentCmdHead = 0;

// Chunk reassembly state
String rxTag = "";
int rxExpectedTotal = 0;
int rxNextIndex = 1;
String rxBuffer = "";

// Command handoff queue from BLE callback to loop()
String queuedCommandJson = "";
bool hasQueuedCommand = false;
String queuedInvalidError = "";
bool hasQueuedInvalidError = false;

// ======================= LOW-LEVEL GPIO HELPERS ====================
void setBuzzerOutput(bool on, int freqHz) {
    buzzerPinOn = on;
    if (cfgActiveBuzzerHardware) {
        digitalWrite(PIN_BUZZER, on ? (BUZZER_ACTIVE_HIGH ? HIGH : LOW) : (BUZZER_ACTIVE_HIGH ? LOW : HIGH));
    } else {
        if (on) {
            tone(PIN_BUZZER, freqHz);
        } else {
            noTone(PIN_BUZZER);
            digitalWrite(PIN_BUZZER, LOW);
        }
    }
}

void setLedsByKey(const String& ledKey) {
    digitalWrite(PIN_LED_YELLOW, LOW);
    digitalWrite(PIN_LED_GREEN, LOW);
    digitalWrite(PIN_LED_BLUE, LOW);
    digitalWrite(PIN_LED_RED, LOW);

    if (ledKey == "YELLOW" && (cfgLedMask & 1)) {
        digitalWrite(PIN_LED_YELLOW, HIGH);
        activeLedName = "YELLOW";
        ledActive = true;
    } else if (ledKey == "GREEN" && (cfgLedMask & 2)) {
        digitalWrite(PIN_LED_GREEN, HIGH);
        activeLedName = "GREEN";
        ledActive = true;
    } else if (ledKey == "BLUE" && (cfgLedMask & 4)) {
        digitalWrite(PIN_LED_BLUE, HIGH);
        activeLedName = "BLUE";
        ledActive = true;
    } else if (ledKey == "RED" && (cfgLedMask & 8)) {
        digitalWrite(PIN_LED_RED, HIGH);
        activeLedName = "RED";
        ledActive = true;
    } else if (ledKey == "ALL" && (cfgLedMask & 0x0F)) {
        if (cfgLedMask & 1) digitalWrite(PIN_LED_YELLOW, HIGH);
        if (cfgLedMask & 2) digitalWrite(PIN_LED_GREEN, HIGH);
        if (cfgLedMask & 4) digitalWrite(PIN_LED_BLUE, HIGH);
        if (cfgLedMask & 8) digitalWrite(PIN_LED_RED, HIGH);
        activeLedName = "ALL";
        ledActive = true;
    } else {
        activeLedName = "NONE";
        ledActive = false;
    }
}

void stopBuzzerHardware() {
    buzzerRunning = false;
    setBuzzerOutput(false, PASSIVE_BUZZER_FREQ_HZ);
}

void allHardwareOff() {
    stopBuzzerHardware();
    setLedsByKey("NONE");
    ledEndAtMs = 0;
}

// ======================= JSON HELPERS ==============================
String jsonEscape(const String& raw) {
    String out;
    out.reserve(raw.length() + 8);
    for (size_t i = 0; i < raw.length(); i++) {
        char c = raw.charAt(i);
        if (c == '"' || c == '\\') {
            out += '\\';
            out += c;
        } else if (c >= 0x20) {
            out += c;
        }
    }
    return out;
}

bool extractJsonRawValue(const String& json, const String& key, String& outVal, bool& isQuoted) {
    String pattern = "\"" + key + "\"";
    int keyIdx = json.indexOf(pattern);
    if (keyIdx < 0) return false;
    int colonIdx = json.indexOf(':', keyIdx + pattern.length());
    if (colonIdx < 0) return false;
    int i = colonIdx + 1;
    while (i < (int)json.length() && (json.charAt(i) == ' ' || json.charAt(i) == '\t' || json.charAt(i) == '\n' || json.charAt(i) == '\r')) {
        i++;
    }
    if (i >= (int)json.length()) return false;
    if (json.charAt(i) == '"') {
        isQuoted = true;
        i++;
        String val = "";
        while (i < (int)json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < (int)json.length()) {
                val += json.charAt(i + 1);
                i += 2;
                continue;
            }
            if (c == '"') {
                outVal = val;
                return true;
            }
            val += c;
            i++;
        }
        return false;
    } else {
        isQuoted = false;
        int endIdx = i;
        while (endIdx < (int)json.length()) {
            char c = json.charAt(endIdx);
            if (c == ',' || c == '}' || c == ' ' || c == '\r' || c == '\n' || c == '\t') break;
            endIdx++;
        }
        outVal = json.substring(i, endIdx);
        return outVal.length() > 0;
    }
}

String getJsonString(const String& json, const String& key, const String& fallback = "") {
    String val;
    bool quoted = false;
    if (extractJsonRawValue(json, key, val, quoted)) return val;
    return fallback;
}

int getJsonInt(const String& json, const String& key, int fallback) {
    String val;
    bool quoted = false;
    if (!extractJsonRawValue(json, key, val, quoted) || quoted) return fallback;
    return val.toInt();
}

bool getJsonBool(const String& json, const String& key, bool fallback) {
    String val;
    bool quoted = false;
    if (!extractJsonRawValue(json, key, val, quoted) || quoted) return fallback;
    val.toLowerCase();
    if (val == "true") return true;
    if (val == "false") return false;
    return fallback;
}

// ======================= NOTIFY STATUS & ACK =======================
String buildStatusJson() {
    String s = "{";
    s += "\"online\":true,";
    s += "\"firmware\":\"" FIRMWARE_VERSION "\",";
    s += "\"device\":\"" DEVICE_BLE_NAME "\",";
    s += "\"active_led\":\"" + activeLedName + "\",";
    s += "\"buzzer_enabled\":" + String(cfgBuzzerEnabled ? "true" : "false") + ",";
    s += "\"buzzer_active\":" + String(buzzerRunning ? "true" : "false") + ",";
    s += "\"quiet_mode\":" + String(cfgQuietMode ? "true" : "false") + ",";
    s += "\"active_buzzer\":" + String(cfgActiveBuzzerHardware ? "true" : "false") + ",";
    s += "\"last_command_id\":\"" + jsonEscape(lastCommandId) + "\",";
    s += "\"uptime_ms\":" + String(millis());
    s += "}";
    return s;
}

void publishStatus() {
    if (!pStatusChar) return;
    String json = buildStatusJson();
    pStatusChar->setValue(json.c_str());
    if (deviceConnected) {
        pStatusChar->notify();
    }
}

void publishAck(const String& commandId, const String& status, const String& message) {
    if (!pAckChar) return;
    String a = "{";
    a += "\"version\":1,";
    a += "\"command_id\":\"" + jsonEscape(commandId) + "\",";
    a += "\"type\":\"ACK\",";
    a += "\"status\":\"" + jsonEscape(status) + "\",";
    a += "\"message\":\"" + jsonEscape(message) + "\",";
    a += "\"active_led\":\"" + activeLedName + "\",";
    a += "\"buzzer_active\":" + String(buzzerRunning ? "true" : "false") + ",";
    a += "\"uptime_ms\":" + String(millis());
    a += "}";
    pAckChar->setValue(a.c_str());
    if (deviceConnected) {
        pAckChar->notify();
    }
    Serial.println("[ACK] " + a);
}

// ======================= DEDUPLICATION & CADENCE ===================
bool isDuplicateCommand(const String& cmdId) {
    for (int i = 0; i < DEDUP_HISTORY_SIZE; i++) {
        if (recentCmdIds[i] == cmdId) return true;
    }
    return false;
}

void recordCommandId(const String& cmdId) {
    lastCommandId = cmdId;
    recentCmdIds[recentCmdHead] = cmdId;
    recentCmdHead = (recentCmdHead + 1) % DEDUP_HISTORY_SIZE;
}

void startBuzzerCadence(const String& pattern, int volumePct, int durationMs, bool sosMode) {
    buzzerRunning = true;
    buzzerPattern = pattern;
    buzzerVolumePercent = constrain(volumePct, 10, 100);
    buzzerSosTone = sosMode;
    unsigned long now = millis();
    buzzerStartMs = now;
    buzzerEndAtMs = now + (unsigned long)constrain(durationMs, 150, 5000);
    buzzerNextToggleMs = now;
    setBuzzerOutput(true, sosMode ? PASSIVE_SOS_FREQ_HZ : PASSIVE_BUZZER_FREQ_HZ);
}

void updateHardwareSchedulers() {
    unsigned long now = millis();
    if (ledActive && ledEndAtMs > 0 && (long)(now - ledEndAtMs) >= 0) {
        setLedsByKey("NONE");
        ledEndAtMs = 0;
        publishStatus();
    }
    if (buzzerRunning) {
        if ((long)(now - buzzerEndAtMs) >= 0) {
            stopBuzzerHardware();
            publishStatus();
        } else if ((long)(now - buzzerNextToggleMs) >= 0) {
            unsigned long periodMs = 240;
            if (buzzerPattern == "URGENT") {
                periodMs = 110;
            } else if (buzzerPattern == "DOUBLE") {
                periodMs = 170;
            } else if (buzzerPattern == "CALM") {
                periodMs = 420;
            }
            bool nextOn = !buzzerPinOn;
            int freq = buzzerSosTone ? PASSIVE_SOS_FREQ_HZ : PASSIVE_BUZZER_FREQ_HZ;
            setBuzzerOutput(nextOn, freq);
            buzzerNextToggleMs = now + periodMs;
        }
    }
}

// ======================= COMMAND EXECUTION =========================
void executeValidatedCommand(const String& json) {
    Serial.println("[CMD] " + json);
    int version = getJsonInt(json, "version", -1);
    String cmdId = getJsonString(json, "command_id", "");
    String type = getJsonString(json, "type", "");
    type.toUpperCase();

    if (version != PROTOCOL_VERSION || cmdId.length() == 0 || type.length() == 0) {
        publishAck(cmdId, "ERROR", "Invalid version, command_id, or type");
        return;
    }

    if (type != "GET_STATUS" && type != "PING" && isDuplicateCommand(cmdId)) {
        publishAck(cmdId, "DUPLICATE", "Command already processed");
        return;
    }

    String led = getJsonString(json, "led", "NONE");
    led.toUpperCase();
    int durationMs = constrain(getJsonInt(json, "duration_ms", 1200), 150, 5000);
    int volume = constrain(getJsonInt(json, "volume", 80), 10, 100);
    String pattern = getJsonString(json, "pattern", "PULSE");
    pattern.toUpperCase();
    bool reqBuzzer = getJsonBool(json, "buzzer", false);
    bool sosPriority = getJsonBool(json, "sos", false);

    if (type == "ALERT" || type == "TEST_ALL") {
        recordCommandId(cmdId);
        if (type == "TEST_ALL") led = "ALL";
        if (sosPriority && led == "NONE") led = "RED";

        if (led != "NONE") {
            setLedsByKey(led);
            ledEndAtMs = millis() + (unsigned long)durationMs;
        }
        bool allowBuzz = (type == "TEST_ALL") || (reqBuzzer && (sosPriority || (cfgBuzzerEnabled && !cfgQuietMode)));
        if (allowBuzz) {
            startBuzzerCadence(pattern, volume, durationMs, sosPriority);
        }
        publishStatus();
        publishAck(cmdId, "OK", allowBuzz ? "LED + buzzer triggered" : "LED activated (buzzer silent)");
    } else if (type == "TEST_LED") {
        recordCommandId(cmdId);
        setLedsByKey(led);
        ledEndAtMs = millis() + (unsigned long)durationMs;
        publishStatus();
        publishAck(cmdId, "OK", "LED " + activeLedName + " lit");
    } else if (type == "TEST_BUZZER") {
        recordCommandId(cmdId);
        startBuzzerCadence(pattern, volume, durationMs, false);
        publishStatus();
        publishAck(cmdId, "OK", "Buzzer test running");
    } else if (type == "STOP_BUZZER") {
        recordCommandId(cmdId);
        stopBuzzerHardware();
        publishStatus();
        publishAck(cmdId, "OK", "Buzzer stopped");
    } else if (type == "ALL_OFF") {
        recordCommandId(cmdId);
        allHardwareOff();
        publishStatus();
        publishAck(cmdId, "OK", "All LEDs and buzzer turned off");
    } else if (type == "SET_CONFIGURATION") {
        recordCommandId(cmdId);
        cfgQuietMode = getJsonBool(json, "quiet_mode", cfgQuietMode);
        cfgBuzzerEnabled = getJsonBool(json, "buzzer_enabled", cfgBuzzerEnabled);
        cfgActiveBuzzerHardware = getJsonBool(json, "active_buzzer", cfgActiveBuzzerHardware);
        int maskVal = getJsonInt(json, "led_mask", -1);
        if (maskVal >= 0 && maskVal <= 15) cfgLedMask = maskVal;
        if (cfgQuietMode || !cfgBuzzerEnabled) stopBuzzerHardware();
        publishStatus();
        publishAck(cmdId, "OK", "Hardware configuration updated");
    } else if (type == "GET_STATUS") {
        publishStatus();
        publishAck(cmdId, "OK", "Hardware status published");
    } else if (type == "PING") {
        publishStatus();
        publishAck(cmdId, "OK", "PONG from TalkMate ESP32");
    } else {
        publishAck(cmdId, "ERROR", "Unknown command type: " + type);
    }
}

// ======================= BLE SERVER CALLBACKS ======================
class TalkMateServerCallbacks : public BLEServerCallbacks {
    void onConnect(BLEServer* server) override {
        deviceConnected = true;
        rxBuffer = "";
        rxExpectedTotal = 0;
        Serial.println("[BLE] Central connected");
    }

    void onDisconnect(BLEServer* server) override {
        deviceConnected = false;
        allHardwareOff();
        shouldRestartAdvertising = true;
        Serial.println("[BLE] Central disconnected -> safe OFF & re-advertise");
    }
};

class CommandWriteCallbacks : public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic* pChar) override {
        String packet = pChar->getValue();
        if (packet.length() == 0) return;

        if (!packet.startsWith("#")) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            if (packet.length() > MAX_COMMAND_BYTES) {
                queuedInvalidError = "Payload exceeds 512 bytes";
                hasQueuedInvalidError = true;
                return;
            }
            queuedCommandJson = packet;
            hasQueuedCommand = true;
            return;
        }

        // Framed chunk: #<tag>:<idx>/<tot>|<slice>
        int colonIdx = packet.indexOf(':');
        int pipeIdx = packet.indexOf('|');
        if (colonIdx <= 1 || pipeIdx <= colonIdx) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            queuedInvalidError = "Malformed chunk header";
            hasQueuedInvalidError = true;
            return;
        }
        String frac = packet.substring(colonIdx + 1, pipeIdx);
        int slashIdx = frac.indexOf('/');
        if (slashIdx <= 0) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            queuedInvalidError = "Invalid chunk fraction";
            hasQueuedInvalidError = true;
            return;
        }
        String tag = packet.substring(1, colonIdx);
        int idx = frac.substring(0, slashIdx).toInt();
        int total = frac.substring(slashIdx + 1).toInt();
        String slice = packet.substring(pipeIdx + 1);

        if (idx < 1 || total < 1 || idx > total || total > 64) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            queuedInvalidError = "Chunk index out of bounds";
            hasQueuedInvalidError = true;
            return;
        }

        if (idx == 1) {
            rxTag = tag;
            rxExpectedTotal = total;
            rxNextIndex = 1;
            rxBuffer = "";
        } else if (tag != rxTag || total != rxExpectedTotal || idx != rxNextIndex) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            queuedInvalidError = "Chunk sequence mismatch";
            hasQueuedInvalidError = true;
            return;
        }

        if (rxBuffer.length() + slice.length() > MAX_COMMAND_BYTES) {
            rxBuffer = "";
            rxExpectedTotal = 0;
            queuedInvalidError = "Reassembled command exceeds 512 bytes";
            hasQueuedInvalidError = true;
            return;
        }

        rxBuffer += slice;
        rxNextIndex++;

        if (idx == total) {
            queuedCommandJson = rxBuffer;
            hasQueuedCommand = true;
            rxBuffer = "";
            rxExpectedTotal = 0;
        }
    }
};

void setup() {
    Serial.begin(115200);
    pinMode(PIN_LED_YELLOW, OUTPUT);
    pinMode(PIN_LED_GREEN, OUTPUT);
    pinMode(PIN_LED_BLUE, OUTPUT);
    pinMode(PIN_LED_RED, OUTPUT);
    pinMode(PIN_BUZZER, OUTPUT);

    allHardwareOff();

    BLEDevice::init(DEVICE_BLE_NAME);
    BLEDevice::setMTU(247);

    pServer = BLEDevice::createServer();
    pServer->setCallbacks(new TalkMateServerCallbacks());

    BLEService* pService = pServer->createService(SERVICE_UUID);

    pCommandChar = pService->createCharacteristic(
        COMMAND_CHAR_UUID,
        BLECharacteristic::PROPERTY_WRITE | BLECharacteristic::PROPERTY_WRITE_NR
    );
    pCommandChar->setCallbacks(new CommandWriteCallbacks());

    pStatusChar = pService->createCharacteristic(
        STATUS_CHAR_UUID,
        BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY
    );
    pStatusChar->addDescriptor(new BLE2902());
    pStatusChar->setValue(buildStatusJson().c_str());

    pAckChar = pService->createCharacteristic(
        ACK_CHAR_UUID,
        BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY
    );
    pAckChar->addDescriptor(new BLE2902());
    pAckChar->setValue("{\"version\":1,\"type\":\"ACK\",\"status\":\"READY\"}");

    pService->start();

    BLEAdvertising* pAdvertising = BLEDevice::getAdvertising();
    pAdvertising->addServiceUUID(SERVICE_UUID);
    pAdvertising->setScanResponse(true);
    pAdvertising->setMinPreferred(0x06);
    pAdvertising->setMinPreferred(0x12);
    BLEDevice::startAdvertising();

    Serial.println("[BOOT] TalkMate ESP32 BLE ready: " DEVICE_BLE_NAME);
}

void loop() {
    if (shouldRestartAdvertising) {
        shouldRestartAdvertising = false;
        delay(250);
        BLEDevice::startAdvertising();
        Serial.println("[BLE] Advertising restarted");
    }

    if (hasQueuedInvalidError) {
        String err = queuedInvalidError;
        hasQueuedInvalidError = false;
        publishAck("", "ERROR", err);
    }

    if (hasQueuedCommand) {
        String json = queuedCommandJson;
        hasQueuedCommand = false;
        executeValidatedCommand(json);
    }

    updateHardwareSchedulers();
    delay(10);
}
