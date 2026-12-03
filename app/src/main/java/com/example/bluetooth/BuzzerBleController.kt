package com.example.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface BuzzerBleController {
    val state: StateFlow<BuzzerConnectionState>

    fun requiredPermissions(): Array<String>
    fun refreshEnvironmentStatus()
    fun startScan()
    fun stopScan()
    fun pairDevice(address: String)
    fun connect(address: String, displayNameHint: String = "")
    fun reconnectLast(savedAddress: String, savedName: String, savedLastConnectedAt: Long)
    fun disconnect()
    fun refreshBatteryLevel()
    fun refreshSignalStrength()
    suspend fun sendBuzzerAlert(request: BuzzerCommandRequest): BuzzerDispatchResult
    suspend fun sendEsp32Command(payload: Esp32CommandPayload): BuzzerDispatchResult
    suspend fun testLed(color: HardwareLedColor, durationMs: Int = 1200): BuzzerDispatchResult
    suspend fun testAllHardware(
        pattern: BuzzerAlertPattern = BuzzerAlertPattern.PULSE,
        volumePercent: Int = 80,
        durationMs: Int = 1200
    ): BuzzerDispatchResult
    suspend fun stopHardwareBuzzer(): BuzzerDispatchResult
    suspend fun allHardwareOff(): BuzzerDispatchResult
    suspend fun requestHardwareStatus(): BuzzerDispatchResult
    suspend fun pingHardware(): BuzzerDispatchResult
    suspend fun sendConfiguration(
        quietMode: Boolean,
        buzzerEnabled: Boolean,
        ledMask: Int? = null
    ): BuzzerDispatchResult
    fun onPermissionsResult(granted: Boolean)
    fun release()
}
