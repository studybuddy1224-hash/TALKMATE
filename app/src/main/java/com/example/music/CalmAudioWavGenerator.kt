package com.example.music

import com.example.data.local.MusicTrackEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

object CalmAudioWavGenerator {

    private const val SAMPLE_RATE = 22050
    private const val BITS_PER_SAMPLE = 16
    private const val CHANNELS = 1

    data class BundledTrackSpec(
        val id: String,
        val fileName: String,
        val title: String,
        val artist: String,
        val categoryKey: String,
        val durationSec: Int,
        val synthesisProfile: Int
    )

    val defaultSpecs: List<BundledTrackSpec> = listOf(
        BundledTrackSpec(
            id = "calm_warm_drone",
            fileName = "calm_warm_drone.wav",
            title = "432 Hz Warm Calm Drone",
            artist = "TalkMate Soundscapes",
            categoryKey = "RELAXATION",
            durationSec = 18,
            synthesisProfile = 0
        ),
        BundledTrackSpec(
            id = "calm_soft_rain",
            fileName = "calm_soft_rain.wav",
            title = "Gentle Warm Rain",
            artist = "TalkMate Sensory Audio",
            categoryKey = "SENSORY_CALMING",
            durationSec = 18,
            synthesisProfile = 1
        ),
        BundledTrackSpec(
            id = "calm_ocean_tide",
            fileName = "calm_ocean_tide.wav",
            title = "Slow Breathing Ocean Tide",
            artist = "TalkMate Soundscapes",
            categoryKey = "RELAXATION",
            durationSec = 20,
            synthesisProfile = 2
        ),
        BundledTrackSpec(
            id = "calm_wind_chimes",
            fileName = "calm_wind_chimes.wav",
            title = "Pentatonic Wind Chimes",
            artist = "TalkMate Focus Studio",
            categoryKey = "FOCUS",
            durationSec = 18,
            synthesisProfile = 3
        ),
        BundledTrackSpec(
            id = "calm_starlight_lullaby",
            fileName = "calm_starlight_lullaby.wav",
            title = "Starlight Lullaby Notes",
            artist = "TalkMate Sleep Studio",
            categoryKey = "RECOMMENDED",
            durationSec = 18,
            synthesisProfile = 4
        ),
        BundledTrackSpec(
            id = "calm_cello_fifths",
            fileName = "calm_cello_fifths.wav",
            title = "Soft Harmonic Fifths",
            artist = "TalkMate Instrumental",
            categoryKey = "INSTRUMENTAL",
            durationSec = 18,
            synthesisProfile = 5
        )
    )

    fun bundledTrackEntities(audioDir: File): List<MusicTrackEntity> =
        defaultSpecs.map { spec ->
            MusicTrackEntity(
                id = spec.id,
                title = spec.title,
                artist = spec.artist,
                categoryKey = spec.categoryKey,
                sourceType = "BUNDLED_CALM",
                uriOrPath = File(audioDir, spec.fileName).absolutePath,
                durationMs = spec.durationSec * 1000L,
                isFavorite = spec.id == "calm_starlight_lullaby" || spec.id == "calm_soft_rain"
            )
        }

    fun ensureWavFilesGenerated(audioDir: File) {
        if (!audioDir.exists()) audioDir.mkdirs()
        defaultSpecs.forEach { spec ->
            val target = File(audioDir, spec.fileName)
            if (!target.exists() || target.length() < 4096L) {
                val wavBytes = buildWavBytes(spec.durationSec, spec.synthesisProfile)
                FileOutputStream(target).use { out ->
                    out.write(wavBytes)
                }
            }
        }
    }

    fun buildWavBytes(durationSec: Int, profile: Int): ByteArray {
        val totalSamples = SAMPLE_RATE * durationSec.coerceAtLeast(2)
        val pcmData = ByteArray(totalSamples * 2)
        val buffer = ByteBuffer.wrap(pcmData).order(ByteOrder.LITTLE_ENDIAN)

        val fadeSamples = (SAMPLE_RATE * 1.2).toInt().coerceAtMost(totalSamples / 4)
        var brownState = 0.0
        var lcg = 0x5DEECE66DL + profile * 97L

        val pentatonic = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)
        val lullaby = doubleArrayOf(329.63, 392.00, 440.00, 392.00, 293.66, 329.63)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val fadeIn = if (i < fadeSamples) i.toDouble() / fadeSamples else 1.0
            val fadeOut = if (i >= totalSamples - fadeSamples) {
                (totalSamples - i).toDouble() / fadeSamples
            } else {
                1.0
            }
            val env = fadeIn * fadeOut

            val rawSample: Double = when (profile) {
                0 -> {
                    // Warm 432 Hz calm fifth drone
                    val mod = 0.78 + 0.22 * sin(2.0 * PI * 0.12 * t)
                    0.35 * mod * (0.62 * sin(2.0 * PI * 216.0 * t) +
                        0.28 * sin(2.0 * PI * 324.0 * t) +
                        0.10 * sin(2.0 * PI * 432.0 * t))
                }
                1 -> {
                    // Filtered soothing rain (soft brown noise + gentle shimmer)
                    lcg = (lcg * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1)
                    val white = ((lcg ushr 16).toDouble() / (1L shl 32) - 0.5) * 2.0
                    brownState = (brownState * 0.965) + (white * 0.035)
                    val breath = 0.72 + 0.28 * sin(2.0 * PI * 0.09 * t)
                    (brownState * 2.1 * breath).coerceIn(-0.42, 0.42)
                }
                2 -> {
                    // Slow breathing tide swell (6 sec in / 6 sec out)
                    lcg = (lcg * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1)
                    val white = ((lcg ushr 16).toDouble() / (1L shl 32) - 0.5) * 2.0
                    brownState = (brownState * 0.975) + (white * 0.025)
                    val tide = 0.22 + 0.78 * (0.5 - 0.5 * kotlin.math.cos(2.0 * PI * 0.10 * t))
                    val hum = 0.09 * sin(2.0 * PI * 144.0 * t)
                    ((brownState * 2.4 + hum) * tide).coerceIn(-0.45, 0.45)
                }
                3 -> {
                    // Gentle pentatonic chimes spaced every 2.0s
                    val beatLen = 2.0
                    val idx = (t / beatLen).toInt() % pentatonic.size
                    val localT = t % beatLen
                    val decay = kotlin.math.exp(-localT * 1.9) * (1.0 - kotlin.math.exp(-localT * 45.0))
                    val f = pentatonic[idx]
                    val bed = 0.08 * sin(2.0 * PI * 196.0 * t)
                    bed + 0.34 * decay * (0.78 * sin(2.0 * PI * f * t) + 0.22 * sin(2.0 * PI * f * 2.0 * t))
                }
                4 -> {
                    // Starlight lullaby gentle tones every 1.5s
                    val beatLen = 1.5
                    val idx = (t / beatLen).toInt() % lullaby.size
                    val localT = t % beatLen
                    val decay = kotlin.math.exp(-localT * 1.5) * (1.0 - kotlin.math.exp(-localT * 35.0))
                    val f = lullaby[idx]
                    val pad = 0.10 * sin(2.0 * PI * 164.81 * t)
                    pad + 0.30 * decay * sin(2.0 * PI * f * t)
                }
                else -> {
                    // Soft harmonic cello fifths (C3 + G3 + warm octave)
                    val swell = 0.65 + 0.35 * sin(2.0 * PI * 0.15 * t)
                    0.34 * swell * (0.55 * sin(2.0 * PI * 130.81 * t) +
                        0.30 * sin(2.0 * PI * 196.00 * t) +
                        0.15 * sin(2.0 * PI * 261.63 * t))
                }
            }

            val scaled = (rawSample * env * 22000.0).toInt().coerceIn(-32767, 32767)
            buffer.putShort(scaled.toShort())
        }

        val byteRate = SAMPLE_RATE * CHANNELS * BITS_PER_SAMPLE / 8
        val blockAlign = CHANNELS * BITS_PER_SAMPLE / 8
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize

        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = 1 (PCM)
            putShort(CHANNELS.toShort())
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(BITS_PER_SAMPLE.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        out.write(header)
        out.write(pcmData)
        return out.toByteArray()
    }
}
