# TalkMate ESP32 Hardware Kit (4 LEDs + Physical Buzzer)

This folder contains the **Arduino C++ firmware** and wiring documentation for connecting a real **ESP32 DevKit** with **4 color-coded LEDs** and a **physical buzzer** to the **TalkMate** Android application over Bluetooth Low Energy (BLE).

---

## 1. Exact Wiring Table (Default Pinout)

All pin constants are configurable at the top of `TalkMate_ESP32.ino`.

| Component | ESP32 Board Pin | GPIO | Series / Driver Component | Default Trigger Semantics |
|---|---|---|---|---|
| **Active Buzzer** | `D25` | `GPIO 25` | Active Buzzer `+` -> `D25`, `-` -> `GND` (use NPN/MOSFET driver if > 20 mA) | **Tactile Audible Alert** |
| **Yellow LED** | `D33` | `GPIO 33` | `220 Ω – 330 Ω` resistor -> Anode (+), Cathode (-) -> `GND` | **Hungry / Food & Snacks** |
| **Green LED** | `D26` | `GPIO 26` | `220 Ω – 330 Ω` resistor -> Anode (+), Cathode (-) -> `GND` | **Happy / Calm / Done** |
| **Blue LED** | `D27` | `GPIO 27` | `220 Ω – 330 Ω` resistor -> Anode (+), Cathode (-) -> `GND` | **Thirsty / Water / Feelings** |
| **Red LED** | `D14` | `GPIO 14` | `220 Ω – 330 Ω` resistor -> Anode (+), Cathode (-) -> `GND` | **Help / Pain / SOS Priority** |
| **Common Ground** | `GND` | `GND` | Tie buzzer `-` & all LED cathodes to `ESP32 GND` | Required common reference |

> **Important Electrical Note:** Low-current 3.3V active buzzers connect directly with `+` on `D25 (GPIO 25)` and `-` on `GND`. For high-current > 20 mA buzzers, use a 2N2222 / S8050 NPN transistor with `1 kΩ` resistor from `GPIO 25` to Base. For **passive** piezo buzzers, change `#define BUZZER_IS_ACTIVE_DEFAULT false` in `TalkMate_ESP32.ino` (or toggle at runtime via `SET_CONFIGURATION`).

---

## 2. Wiring Schematic

```text
ESP32 DevKit
  D25 (GPIO 25) ----------------------------( + Active Buzzer - )---+
  D33 (GPIO 33) ---[ 220-330 ohm ]---( + Yellow LED - )-------------+
  D26 (GPIO 26) ---[ 220-330 ohm ]---( + Green  LED - )-------------+---> GND
  D27 (GPIO 27) ---[ 220-330 ohm ]---( + Blue   LED - )-------------+
  D14 (GPIO 14) ---[ 220-330 ohm ]---( + Red    LED - )-------------+
```

---

## 3. Arduino IDE Setup & Flashing Steps

1. Install **Arduino IDE 2.x**.
2. Open **Preferences -> Additional Boards Manager URLs** and add:
   `https://espressif.github.io/arduino-esp32/package_esp32_index.json`
3. Open **Boards Manager**, search **esp32 by Espressif Systems**, and install (v2.0.14+ or v3.x). **No third-party Arduino JSON library is needed.**
4. Select **Tools -> Board -> ESP32 Arduino -> ESP32 Dev Module**.
5. Connect your ESP32 via USB data cable and select the **COM / `/dev/ttyUSB*` Port**.
6. Open `hardware/esp32_talkmate/TalkMate_ESP32.ino`.
7. Click **Upload**.
8. Open **Serial Monitor** at `115200 baud` and confirm:
   `[BOOT] TalkMate ESP32 BLE ready: TalkMate-ESP32`

---

## 4. Pairing & Hardware Test Checklist

1. Enable **Bluetooth** (and Location on Android 11 or older) on your Android phone.
2. Open **TalkMate -> Parent Mode -> Hardware Setup (`BUZZER_SETUP`)** or **External Devices**.
3. Tap **Scan for Buzzers** / **Scan Devices** and select **`TalkMate-ESP32`**.
4. Verify status shows **Connected** (`TalkMate ESP32 GATT (7a100001)`), MTU `247` (or chunk fallback), and Status/ACK CCCD active.
5. Tap **Test Yellow / Green / Blue / Red LED** and verify each physical LED lights cleanly and the **Latest ACK** card shows `OK`.
6. Tap **Test All Hardware**, **Stop Buzzer**, **All Off**, and **Send Alert** (`D25` Active Buzzer).
7. Switch to **Child Mode** and tap **Hungry** -> Yellow LED (`D33`) + `D25` buzzer trigger, **Thirsty** -> Blue (`D27`), **Happy** -> Green (`D26`), **SOS** -> Red LED (`D14`) + Urgent buzzer even in Quiet Mode.
