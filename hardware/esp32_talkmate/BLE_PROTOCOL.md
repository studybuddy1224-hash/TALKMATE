# TalkMate ESP32 BLE GATT Protocol (v1)

## 1. GATT Service & Characteristics

- **Advertised Device Name:** `TalkMate-ESP32`
- **Primary Service UUID:** `7a100001-8f4d-4b2a-9d21-6c7e8a9b0001`
- **Command Characteristic UUID:** `7a100002-8f4d-4b2a-9d21-6c7e8a9b0002`
  - Properties: `WRITE`, `WRITE_NO_RESPONSE`
  - Payload: UTF-8 JSON (or framed `#<tag4>:<idx>/<tot>|<slice>` chunks), max **512 bytes**
- **Status Characteristic UUID:** `7a100003-8f4d-4b2a-9d21-6c7e8a9b0003`
  - Properties: `READ`, `NOTIFY` + Descriptor `0x2902` (CCCD)
- **Acknowledgement Characteristic UUID:** `7a100004-8f4d-4b2a-9d21-6c7e8a9b0004`
  - Properties: `READ`, `NOTIFY` + Descriptor `0x2902` (CCCD)

---

## 2. Command JSON Schema (`Android -> ESP32`)

```json
{
  "version": 1,
  "command_id": "tm_3f1a8_104",
  "type": "ALERT",
  "symbol_id": "need_hungry",
  "led": "YELLOW",
  "buzzer": true,
  "pattern": "PULSE",
  "volume": 80,
  "duration_ms": 1200,
  "sos": false
}
```

### Supported `type` Values

| `type` | Purpose | Key Fields |
|---|---|---|
| `ALERT` | Child symbol or SOS trigger | `symbol_id`, `led`, `buzzer`, `pattern`, `volume`, `duration_ms`, `sos` |
| `TEST_LED` | Light a single LED (`YELLOW`/`GREEN`/`BLUE`/`RED`/`ALL`) | `led`, `duration_ms` |
| `TEST_BUZZER` | Activate physical buzzer test pattern | `pattern`, `volume`, `duration_ms` |
| `TEST_ALL` | Light all 4 LEDs + sound buzzer | `pattern`, `volume`, `duration_ms` |
| `STOP_BUZZER` | Immediately mute active buzzer | — |
| `ALL_OFF` | Turn off all LEDs and buzzer | — |
| `GET_STATUS` | Publish current hardware state on Status char | — |
| `SET_CONFIGURATION` | Update hardware flags & LED enable mask | `quiet_mode`, `buzzer_enabled`, `active_buzzer`, `led_mask` (`0..15`) |
| `PING` | Round-trip ACK + Status heartbeat | — |

---

## 3. Acknowledgement & Status Schemas (`ESP32 -> Android`)

### Acknowledgement (`7a100004`)
```json
{
  "version": 1,
  "command_id": "tm_3f1a8_104",
  "type": "ACK",
  "status": "OK",
  "message": "LED + buzzer triggered",
  "active_led": "YELLOW",
  "buzzer_active": true,
  "uptime_ms": 48210
}
```
Possible `status`: `OK`, `DUPLICATE`, `ERROR`.

### Status (`7a100003`)
```json
{
  "online": true,
  "firmware": "TalkMate-ESP32-v1.0.0",
  "device": "TalkMate-ESP32",
  "active_led": "NONE",
  "buzzer_enabled": true,
  "buzzer_active": false,
  "quiet_mode": false,
  "active_buzzer": true,
  "last_command_id": "tm_3f1a8_104",
  "uptime_ms": 49500
}
```

---

## 4. MTU Negotiation & Chunk Framing

- Android calls `requestMtu(247)` on connection. When negotiated ATT payload (`MTU - 3`) fits the serialized JSON, Android sends a single raw JSON write.
- On 23-byte default MTU (20-byte ATT payload), Android splits UTF-8 JSON into frames:
  `#<tag4>:<index>/<total>|<slice>` (e.g. `#a104:1/6|{"version":1,"co`).
- ESP32 validates sequence order, total chunk cap (`<= 64`), and max message size (`<= 512` bytes), reassembles, and emits `ACK` (`OK` or `ERROR`).
