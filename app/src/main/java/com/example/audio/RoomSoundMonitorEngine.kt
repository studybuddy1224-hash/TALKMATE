package com.example.audio

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class DetectedSoundEvent(
    val alertType: String,
    val decibelLevel: Int,
    val thresholdDb: Int,
    val summary: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class RoomSoundMonitorState(
    val isMonitoring: Boolean = false,
    val currentDb: Int = 0,
    val peakDb: Int = 0,
    val statusLabel: String = "Monitor stopped",
    val errorMessage: String? = null
)

class RoomSoundMonitorEngine(
    private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null

    private val _state = MutableStateFlow(RoomSoundMonitorState())
    val state: StateFlow<RoomSoundMonitorState> = _state.asStateFlow()

    @Volatile
    private var thresholdDb: Int = 72
    @Volatile
    private var sensitivity: Float = 1.0f
    @Volatile
    private var alertsEnabled: Boolean = true

    fun updateConfig(thresholdDb: Int, sensitivity: Float, alertsEnabled: Boolean) {
        this.thresholdDb = thresholdDb.coerceIn(30, 110)
        this.sensitivity = sensitivity.coerceIn(0.1f, 2.0f)
        this.alertsEnabled = alertsEnabled
    }

    fun hasAudioPermission(): Boolean = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun startMonitoring(onAlertDetected: (DetectedSoundEvent) -> Unit) {
        if (monitorJob?.isActive == true) return
        if (!hasAudioPermission()) {
            _state.update {
                it.copy(
                    isMonitoring = false,
                    statusLabel = "Microphone permission required",
                    errorMessage = "Please grant Microphone permission to measure room sound levels."
                )
            }
            return
        }

        monitorJob = scope.launch {
            val sampleRate = 16000
            val minBuffer = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) {
                _state.update {
                    it.copy(
                        isMonitoring = false,
                        statusLabel = "Audio hardware unavailable",
                        errorMessage = "This device does not expose a compatible PCM audio input."
                    )
                }
                return@launch
            }

            val recorder = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuffer * 2
                )
            }.getOrNull()

            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                runCatching { recorder?.release() }
                _state.update {
                    it.copy(
                        isMonitoring = false,
                        statusLabel = "Unable to initialize microphone",
                        errorMessage = "AudioRecord could not initialize (microphone may be busy or unavailable on emulator)."
                    )
                }
                return@launch
            }

            val buffer = ShortArray(minBuffer)
            var prevDb = 30
            var sustainedCount = 0
            val recentBurstTimes = ArrayDeque<Long>()
            var lastAlertSentAt = 0L

            try {
                recorder.startRecording()
                _state.update {
                    it.copy(
                        isMonitoring = true,
                        peakDb = 0,
                        statusLabel = "Listening (on-device level only)",
                        errorMessage = null
                    )
                }

                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        val db = calculateCalibratedDb(buffer, read, sensitivity)
                        val now = System.currentTimeMillis()
                        val currentThreshold = thresholdDb

                        val delta = db - prevDb
                        prevDb = db

                        if (db >= (currentThreshold - 4)) {
                            sustainedCount++
                        } else {
                            sustainedCount = 0
                        }

                        if (db >= (currentThreshold - 2)) {
                            recentBurstTimes.addLast(now)
                            while (recentBurstTimes.isNotEmpty() && now - recentBurstTimes.first() > 10_000L) {
                                recentBurstTimes.removeFirst()
                            }
                        }

                        val alertType = classifyAlert(
                            currentDb = db,
                            deltaDb = delta,
                            thresholdDb = currentThreshold,
                            sustainedFrames = sustainedCount,
                            recentBurstCount = recentBurstTimes.size
                        )

                        _state.update { st ->
                            st.copy(
                                currentDb = db,
                                peakDb = maxOf(st.peakDb, db),
                                statusLabel = if (alertType != null) "$alertType ($db dB)" else "Ambient level normal ($db dB)"
                            )
                        }

                        if (alertType != null && (now - lastAlertSentAt >= 6_000L)) {
                            lastAlertSentAt = now
                            val event = DetectedSoundEvent(
                                alertType = alertType,
                                decibelLevel = db,
                                thresholdDb = currentThreshold,
                                summary = "$alertType at $db dB (threshold $currentThreshold dB)"
                            )
                            onAlertDetected(event)
                            if (alertsEnabled) {
                                postSoundAlertNotification(event)
                            }
                        }
                    }
                    // Audio buffers remain in short-lived memory and are never written or uploaded.
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isMonitoring = false,
                        statusLabel = "Monitor interrupted",
                        errorMessage = e.message ?: "Microphone stream stopped unexpectedly"
                    )
                }
            } finally {
                runCatching {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                    recorder.release()
                }
                _state.update {
                    it.copy(
                        isMonitoring = false,
                        currentDb = 0,
                        statusLabel = "Monitor stopped"
                    )
                }
            }
        }
    }

    fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
        _state.update {
            it.copy(isMonitoring = false, currentDb = 0, statusLabel = "Monitor stopped")
        }
    }

    private fun postSoundAlertNotification(event: DetectedSoundEvent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "talkmate_sound_monitor"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Room Sound Monitor Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when ambient room sound exceeds parent-configured threshold"
            }
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("TalkMate Room Sound Alert")
            .setContentText(event.summary)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(4201, notification)
    }

    fun release() {
        stopMonitoring()
        scope.cancel()
    }

    companion object {
        fun calculateCalibratedDb(samples: ShortArray, count: Int, sensitivity: Float): Int {
            if (count <= 0) return 0
            var sumSq = 0.0
            for (i in 0 until count) {
                val s = samples[i].toDouble()
                sumSq += s * s
            }
            val rms = sqrt(sumSq / count).coerceAtLeast(1.0)
            // PCM 16-bit max is 32767; map [1..32767] roughly to 25..105 dB SPL with sensitivity scaling
            val normalizedDb = 20.0 * log10(rms) + (sensitivity - 1.0) * 14.0
            return normalizedDb.roundToInt().coerceIn(0, 120)
        }

        fun classifyAlert(
            currentDb: Int,
            deltaDb: Int,
            thresholdDb: Int,
            sustainedFrames: Int,
            recentBurstCount: Int
        ): String? = when {
            deltaDb >= 18 && currentDb >= (thresholdDb - 4) -> "Sudden spike detected"
            sustainedFrames >= 12 && currentDb >= (thresholdDb - 4) -> "Continuous high-volume sound"
            recentBurstCount >= 5 && currentDb >= thresholdDb -> "Unusual sound bursts"
            currentDb >= thresholdDb -> "Loud sound detected"
            else -> null
        }
    }
}
