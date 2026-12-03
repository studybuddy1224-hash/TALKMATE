package com.example.ui.viewmodel

import com.example.bluetooth.BuzzerBleController
import com.example.data.repository.TalkMateRepository
import com.example.data.repository.removeSavedExternalDevice
import com.example.data.repository.setPreferredExternalTarget
import com.example.devices.ExternalDeviceMonitor
import com.example.devices.ExternalDeviceUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TalkMateDevicesCoordinator(
    private val repository: TalkMateRepository,
    private val buzzerController: BuzzerBleController?,
    private val externalDeviceMonitor: ExternalDeviceMonitor?,
    private val scope: CoroutineScope,
    private val showFeedback: (String) -> Unit
) {
    fun refreshDevices() {
        buzzerController?.refreshEnvironmentStatus()
        externalDeviceMonitor?.refresh()
    }

    fun connectOrPairDevice(device: ExternalDeviceUiModel) {
        val ble = buzzerController ?: return
        if (!device.supportsConnectDisconnect) {
            showFeedback("${device.name} is a system audio output; manage routing in Android Audio.")
            return
        }
        if (device.isBonded) {
            ble.connect(device.address, device.name)
        } else {
            ble.pairDevice(device.address)
        }
    }

    fun setPreferredTarget(address: String, displayName: String) {
        scope.launch {
            repository.setPreferredExternalTarget(address, displayName)
            showFeedback("Preferred alert target set to $displayName.")
        }
    }

    fun clearPreferredTarget() {
        scope.launch {
            repository.setPreferredExternalTarget("", "")
            showFeedback("Cleared preferred target; alerts will use any connected ESP32 / buzzer.")
        }
    }

    fun removeSavedDevice(address: String, displayName: String) {
        scope.launch {
            repository.removeSavedExternalDevice(address)
            showFeedback("Removed $displayName from saved devices.")
        }
    }
}
