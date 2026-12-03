package com.example.data.repository

import com.example.data.firebase.SavedExternalDeviceFs
import com.example.data.firebase.deleteSavedExternalDevice
import com.example.data.firebase.upsertSavedExternalDevice
import com.example.data.local.SavedExternalDeviceEntity

suspend fun TalkMateRepository.saveExternalDevice(device: SavedExternalDeviceEntity) {
    if (device.address.isBlank()) return
    if (device.isPreferredTarget) {
        daoRef.clearPreferredExternalTargets()
    }
    daoRef.upsertSavedExternalDevice(device)
    firestoreRef?.upsertSavedExternalDevice(
        SavedExternalDeviceFs(
            address = device.address,
            name = device.name,
            categoryKey = device.categoryKey,
            protocolHint = device.protocolHint,
            lastConnectedAt = device.lastConnectedAt,
            batteryPercent = device.batteryPercent,
            rssiDbm = device.rssiDbm,
            isPreferredTarget = device.isPreferredTarget,
            notes = device.notes
        )
    )
}

suspend fun TalkMateRepository.setPreferredExternalTarget(address: String, displayName: String) {
    daoRef.clearPreferredExternalTargets()
    val existing = daoRef.getSavedExternalDevicesOnce().firstOrNull { it.address == address }
    if (existing != null) {
        val updated = existing.copy(isPreferredTarget = true)
        daoRef.upsertSavedExternalDevice(updated)
        firestoreRef?.upsertSavedExternalDevice(
            SavedExternalDeviceFs(
                address = updated.address,
                name = updated.name,
                categoryKey = updated.categoryKey,
                protocolHint = updated.protocolHint,
                lastConnectedAt = updated.lastConnectedAt,
                batteryPercent = updated.batteryPercent,
                rssiDbm = updated.rssiDbm,
                isPreferredTarget = true,
                notes = updated.notes
            )
        )
    }
    val settings = getParentSettingsSnapshot()
    saveParentSettings(
        settings.copy(
            preferredTargetDeviceAddress = address,
            preferredTargetDeviceName = displayName
        )
    )
}

suspend fun TalkMateRepository.removeSavedExternalDevice(address: String) {
    daoRef.deleteSavedExternalDevice(address)
    firestoreRef?.deleteSavedExternalDevice(address)
    val settings = getParentSettingsSnapshot()
    if (settings.preferredTargetDeviceAddress.equals(address, ignoreCase = true)) {
        saveParentSettings(
            settings.copy(
                preferredTargetDeviceAddress = "",
                preferredTargetDeviceName = ""
            )
        )
    }
}
