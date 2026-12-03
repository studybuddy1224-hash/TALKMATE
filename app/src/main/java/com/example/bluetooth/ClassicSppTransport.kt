package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Real Android Bluetooth Classic SPP / RFCOMM transport for ESP32 Arduino BluetoothSerial
 * firmware (standard SPP UUID 00001101-0000-1000-8000-00805F9B34FB).
 */
internal class ClassicSppTransport(
    private val scope: CoroutineScope,
    private val hasConnectPermission: () -> Boolean,
    private val hasScanPermission: () -> Boolean,
    private val onStatusUpdate: (detail: String) -> Unit,
    private val onConnected: (address: String, name: String) -> Unit,
    private val onLineReceived: (line: String) -> Unit,
    private val onConnectionFailed: (address: String, name: String, detail: String, hint: String) -> Unit,
    private val onRemoteDisconnected: (address: String, name: String, detail: String) -> Unit
) {
    private val writeMutex = Mutex()
    private val intentionalClose = AtomicBoolean(false)

    @Volatile
    private var connectingSocket: BluetoothSocket? = null

    @Volatile
    private var activeSocket: BluetoothSocket? = null

    @Volatile
    private var outputStream: OutputStream? = null

    @Volatile
    private var inputStream: InputStream? = null

    @Volatile
    private var activeAddress: String = ""

    @Volatile
    private var activeName: String = ""

    @Volatile
    private var pendingReplyDeferred: CompletableDeferred<String>? = null

    private var connectJob: Job? = null
    private var timeoutJob: Job? = null
    private var readerJob: Job? = null

    fun isConnected(): Boolean =
        activeSocket?.isConnected == true && outputStream != null

    fun isConnecting(): Boolean =
        connectJob?.isActive == true

    fun activeDeviceAddress(): String = activeAddress

    @SuppressLint("MissingPermission")
    fun connect(
        adapter: BluetoothAdapter,
        device: BluetoothDevice,
        resolvedName: String,
        address: String
    ) {
        close()
        intentionalClose.set(false)
        activeAddress = address
        activeName = resolvedName

        timeoutJob = scope.launch {
            delay(CONNECT_TIMEOUT_MS)
            if (connectJob?.isActive == true && !isConnected()) {
                intentionalClose.set(true)
                val sock = connectingSocket
                connectingSocket = null
                scope.launch(Dispatchers.IO) {
                    runCatching { sock?.close() }
                }
                connectJob?.cancel()
                onConnectionFailed(
                    address,
                    resolvedName,
                    "Bluetooth Classic SPP connection timed out for $resolvedName ($address).",
                    "Ensure $resolvedName is powered on, paired in Android Bluetooth settings, and disconnected from Bluetooth Serial Terminal or another phone."
                )
            }
        }

        connectJob = scope.launch(Dispatchers.IO) {
            try {
                if (hasScanPermission()) {
                    runCatching {
                        if (adapter.isDiscovering) adapter.cancelDiscovery()
                    }
                }
                if (!hasConnectPermission()) {
                    timeoutJob?.cancel()
                    onConnectionFailed(
                        address,
                        resolvedName,
                        "Bluetooth Connect permission is required.",
                        "Allow Nearby Devices / Bluetooth permission in Android Settings."
                    )
                    return@launch
                }

                var connectedSocket: BluetoothSocket? = null
                var lastError: IOException? = null

                // Attempt 1: Standard encrypted RFCOMM SPP socket
                onStatusUpdate("Opening Bluetooth Classic SPP socket to $resolvedName ($address)…")
                val primaryResult = tryOpenRfcommSocket(device, secure = true)
                if (primaryResult.isSuccess) {
                    connectedSocket = primaryResult.getOrNull()
                } else {
                    lastError = primaryResult.exceptionOrNull() as? IOException
                    if (!intentionalClose.get()) {
                        onStatusUpdate("Retrying Classic SPP RFCOMM channel for $resolvedName…")
                        delay(350L)
                        // Attempt 2: Insecure RFCOMM fallback (handles ESP32 BluetoothSerial boards without MITM PIN)
                        val fallbackResult = tryOpenRfcommSocket(device, secure = false)
                        if (fallbackResult.isSuccess) {
                            connectedSocket = fallbackResult.getOrNull()
                        } else {
                            lastError = (fallbackResult.exceptionOrNull() as? IOException) ?: lastError
                        }
                    }
                }

                if (intentionalClose.get()) {
                    runCatching { connectedSocket?.close() }
                    return@launch
                }

                val socket = connectedSocket
                if (socket == null || !socket.isConnected) {
                    timeoutJob?.cancel()
                    val reason = lastError?.message?.takeIf { it.isNotBlank() } ?: "RFCOMM socket connection refused"
                    onConnectionFailed(
                        address,
                        resolvedName,
                        "Connection failed for $resolvedName ($address): $reason.",
                        "Verify $resolvedName is powered on and not already connected to another app such as Bluetooth Serial Terminal, then tap Retry."
                    )
                    return@launch
                }

                val inStream = socket.inputStream
                val outStream = socket.outputStream
                activeSocket = socket
                inputStream = inStream
                outputStream = outStream
                connectingSocket = null
                timeoutJob?.cancel()

                // Report Connected ONLY after socket.connect() and stream open succeed
                onConnected(address, resolvedName)
                startReaderLoop(socket, inStream, address, resolvedName)
            } catch (ce: CancellationException) {
                throw ce
            } catch (se: SecurityException) {
                timeoutJob?.cancel()
                closeStreamsAndSocketOnly()
                onConnectionFailed(
                    address,
                    resolvedName,
                    "Bluetooth permission error: ${se.message ?: "Permission denied"}",
                    "Grant Bluetooth / Nearby Devices permission and retry."
                )
            } catch (e: Exception) {
                timeoutJob?.cancel()
                closeStreamsAndSocketOnly()
                if (!intentionalClose.get()) {
                    onConnectionFailed(
                        address,
                        resolvedName,
                        "Bluetooth Classic SPP error: ${e.message ?: "Unexpected failure"}",
                        "Power-cycle $resolvedName and tap Retry."
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun tryOpenRfcommSocket(device: BluetoothDevice, secure: Boolean): Result<BluetoothSocket> {
        var socket: BluetoothSocket? = null
        return try {
            socket = if (secure) {
                device.createRfcommSocketToServiceRecord(BuzzerGattProtocol.SPP_UUID)
            } else {
                device.createInsecureRfcommSocketToServiceRecord(BuzzerGattProtocol.SPP_UUID)
            }
            connectingSocket = socket
            socket.connect()
            if (socket.isConnected) {
                Result.success(socket)
            } else {
                runCatching { socket.close() }
                Result.failure(IOException("RFCOMM socket reported disconnected after connect()"))
            }
        } catch (io: IOException) {
            runCatching { socket?.close() }
            if (connectingSocket === socket) connectingSocket = null
            Result.failure(io)
        } catch (se: SecurityException) {
            runCatching { socket?.close() }
            if (connectingSocket === socket) connectingSocket = null
            Result.failure(IOException("Missing BLUETOOTH_CONNECT permission: ${se.message}", se))
        }
    }

    private fun startReaderLoop(
        socket: BluetoothSocket,
        inStream: InputStream,
        address: String,
        name: String
    ) {
        readerJob?.cancel()
        readerJob = scope.launch(Dispatchers.IO) {
            val buffer = ByteArray(1024)
            val lineBuilder = StringBuilder()
            var flushPartialJob: Job? = null

            fun emitCompleteLine(rawLine: String) {
                val clean = rawLine.trim()
                if (clean.isEmpty()) return
                pendingReplyDeferred?.complete(clean)
                onLineReceived(clean)
            }

            try {
                while (socket.isConnected && !intentionalClose.get()) {
                    val bytesRead = inStream.read(buffer)
                    if (bytesRead < 0) {
                        break
                    }
                    if (bytesRead > 0) {
                        val chunk = String(buffer, 0, bytesRead, Charsets.UTF_8)
                        flushPartialJob?.cancel()
                        val completedLines = mutableListOf<String>()
                        var hasPendingPartial = false
                        synchronized(lineBuilder) {
                            for (ch in chunk) {
                                if (ch == '\n' || ch == '\r') {
                                    if (lineBuilder.isNotEmpty()) {
                                        completedLines += lineBuilder.toString()
                                        lineBuilder.clear()
                                    }
                                } else {
                                    if (lineBuilder.length < 1024) {
                                        lineBuilder.append(ch)
                                    }
                                }
                            }
                            hasPendingPartial = lineBuilder.isNotEmpty()
                        }
                        completedLines.forEach { emitCompleteLine(it) }
                        if (hasPendingPartial) {
                            flushPartialJob = scope.launch(Dispatchers.IO) {
                                delay(140L)
                                val trailing = synchronized(lineBuilder) {
                                    val s = lineBuilder.toString()
                                    lineBuilder.clear()
                                    s
                                }
                                emitCompleteLine(trailing)
                            }
                        }
                    }
                }
            } catch (_: IOException) {
                // Socket closed or remote link dropped
            } finally {
                flushPartialJob?.cancel()
                if (!intentionalClose.get() && activeSocket === socket) {
                    closeStreamsAndSocketOnly()
                    onRemoteDisconnected(
                        address,
                        name,
                        "Connection closed by $name ($address). Ensure ESP32 is powered on and tap Retry."
                    )
                }
            }
        }
    }

    suspend fun sendCommand(
        rawCommand: String,
        waitForReplyMs: Long = 500L
    ): Result<String?> = writeMutex.withLock {
        val socket = activeSocket
        val out = outputStream
        if (socket == null || !socket.isConnected || out == null) {
            return@withLock Result.failure(IOException("Bluetooth Classic SPP socket is disconnected."))
        }
        val normalized = if (rawCommand.endsWith("\n")) rawCommand else "$rawCommand\n"
        val waiter = CompletableDeferred<String>()
        pendingReplyDeferred?.cancel()
        pendingReplyDeferred = waiter

        return@withLock try {
            withContext(Dispatchers.IO) {
                out.write(normalized.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            val reply = withTimeoutOrNull(waitForReplyMs) { waiter.await() }
            Result.success(reply)
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            if (!intentionalClose.get()) {
                val addr = activeAddress
                val name = activeName
                closeStreamsAndSocketOnly()
                onRemoteDisconnected(
                    addr,
                    name,
                    "Failed sending ${normalized.trim()} to $name: ${io.message ?: "Connection lost"}."
                )
            }
            Result.failure(io)
        } finally {
            if (pendingReplyDeferred === waiter) {
                pendingReplyDeferred = null
            }
        }
    }

    fun close() {
        intentionalClose.set(true)
        timeoutJob?.cancel()
        timeoutJob = null
        connectJob?.cancel()
        connectJob = null
        readerJob?.cancel()
        readerJob = null
        pendingReplyDeferred?.cancel()
        pendingReplyDeferred = null

        val pendingSock = connectingSocket
        connectingSocket = null
        val sock = activeSocket
        val inS = inputStream
        val outS = outputStream
        activeSocket = null
        inputStream = null
        outputStream = null
        activeAddress = ""
        activeName = ""

        scope.launch(Dispatchers.IO) {
            runCatching { pendingSock?.close() }
            runCatching { inS?.close() }
            runCatching { outS?.close() }
            runCatching { sock?.close() }
        }
    }

    private fun closeStreamsAndSocketOnly() {
        val sock = activeSocket
        val pendingSock = connectingSocket
        val inS = inputStream
        val outS = outputStream
        activeSocket = null
        connectingSocket = null
        inputStream = null
        outputStream = null
        pendingReplyDeferred?.cancel()
        pendingReplyDeferred = null
        runCatching { pendingSock?.close() }
        runCatching { inS?.close() }
        runCatching { outS?.close() }
        runCatching { sock?.close() }
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 12_000L
    }
}
