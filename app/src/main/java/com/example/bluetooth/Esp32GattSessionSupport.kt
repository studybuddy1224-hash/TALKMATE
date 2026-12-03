package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothStatusCodes
import android.os.Build
import kotlinx.coroutines.CompletableDeferred
import java.util.concurrent.ConcurrentHashMap

internal class Esp32AckTracker {
    private val waiters = ConcurrentHashMap<String, CompletableDeferred<Esp32HardwareAck>>()

    fun registerWaiter(commandId: String): CompletableDeferred<Esp32HardwareAck> {
        val deferred = CompletableDeferred<Esp32HardwareAck>()
        waiters[commandId]?.cancel()
        waiters[commandId] = deferred
        return deferred
    }

    fun removeWaiter(commandId: String) {
        waiters.remove(commandId)
    }

    fun completeWithAck(ack: Esp32HardwareAck): Boolean {
        val id = ack.commandId
        if (id.isBlank()) return false
        val waiter = waiters.remove(id) ?: return false
        return waiter.complete(ack)
    }

    fun cancelAll() {
        val snapshot = waiters.keys.toList()
        snapshot.forEach { key ->
            waiters.remove(key)?.cancel()
        }
    }
}

internal object BleCompatGattWriter {
    @SuppressLint("MissingPermission")
    fun writeCharacteristicCompat(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        payload: ByteArray,
        writeType: Int
    ): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeCharacteristic(characteristic, payload, writeType) == BluetoothStatusCodes.SUCCESS
        } else {
            @Suppress("DEPRECATION")
            run {
                characteristic.writeType = writeType
                characteristic.value = payload
                gatt.writeCharacteristic(characteristic)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun enableCccdNotificationsCompat(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic
    ): Result<Unit> {
        val localOk = runCatching {
            gatt.setCharacteristicNotification(characteristic, true)
        }.getOrDefault(false)
        if (!localOk) {
            return Result.failure(
                IllegalStateException("Failed to enable local notifications for ${characteristic.uuid}")
            )
        }
        val cccd = characteristic.getDescriptor(Esp32BleUuids.CCCD_UUID)
            ?: return Result.failure(
                IllegalStateException("Missing CCCD (0x2902) descriptor on ${characteristic.uuid}")
            )

        val initiated = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                run {
                    cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    gatt.writeDescriptor(cccd)
                }
            }
        }.getOrDefault(false)

        return if (initiated) {
            Result.success(Unit)
        } else {
            Result.failure(
                IllegalStateException("BLE stack rejected CCCD descriptor write for ${characteristic.uuid}")
            )
        }
    }
}
