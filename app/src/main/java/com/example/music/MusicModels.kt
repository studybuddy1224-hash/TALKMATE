package com.example.music

import android.net.Uri
import com.example.data.local.MusicTrackEntity
import kotlinx.coroutines.flow.StateFlow

enum class MusicCategory(val key: String, val label: String) {
    ALL("ALL", "All"),
    RECOMMENDED("RECOMMENDED", "Recommended"),
    RELAXATION("RELAXATION", "Relaxation"),
    FOCUS("FOCUS", "Focus"),
    SENSORY_CALMING("SENSORY_CALMING", "Sensory Calming"),
    INSTRUMENTAL("INSTRUMENTAL", "Instrumental"),
    GENTLE_BACKGROUND("GENTLE_BACKGROUND", "Gentle Background"),
    IMPORTED_AUDIO("IMPORTED_AUDIO", "Imported Audio"),
    RECENTLY_PLAYED("RECENTLY_PLAYED", "Recent"),
    FAVORITES("FAVORITES", "Favorites");

    companion object {
        fun fromKey(key: String?): MusicCategory =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: ALL

        val trackCategories: List<MusicCategory> = listOf(
            RECOMMENDED, RELAXATION, FOCUS, SENSORY_CALMING, INSTRUMENTAL, GENTLE_BACKGROUND, IMPORTED_AUDIO
        )
    }
}

enum class MusicRepeatMode(val key: String, val label: String) {
    OFF("OFF", "Repeat Off"),
    ONE("ONE", "Repeat One"),
    ALL("ALL", "Repeat All");

    fun nextMode(): MusicRepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }

    companion object {
        fun fromKey(key: String?): MusicRepeatMode =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: ALL
    }
}

enum class MusicSleepTimer(val minutes: Int, val label: String) {
    OFF(0, "Off"),
    TEN(10, "10m"),
    TWENTY(20, "20m"),
    THIRTY(30, "30m"),
    SIXTY(60, "60m");

    companion object {
        fun fromMinutes(minutes: Int): MusicSleepTimer =
            entries.firstOrNull { it.minutes == minutes } ?: OFF
    }
}

data class ImportedAudioMetadata(
    val title: String,
    val artist: String,
    val durationMs: Long,
    val uriString: String
)

data class MusicPlayerState(
    val currentTrack: MusicTrackEntity? = null,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.75f,
    val repeatMode: MusicRepeatMode = MusicRepeatMode.ALL,
    val shuffleEnabled: Boolean = false,
    val sleepTimerMinutes: Int = 0,
    val sleepTimerRemainingSec: Int = 0,
    val backgroundPlaybackEnabled: Boolean = true,
    val errorMessage: String? = null
)

interface TalkMateMusicController {
    val state: StateFlow<MusicPlayerState>
    fun ensureSeedFilesPrepared()
    fun bundledAudioDirectoryPath(): String
    fun playTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity>)
    fun togglePlayPause()
    fun pause()
    fun stop()
    fun playNext()
    fun playPrevious()
    fun seekTo(positionMs: Long)
    fun setVolume(volume: Float)
    fun setRepeatMode(mode: MusicRepeatMode)
    fun setShuffleEnabled(enabled: Boolean)
    fun setSleepTimer(minutes: Int)
    fun setBackgroundPlayback(enabled: Boolean)
    fun updateQueue(queue: List<MusicTrackEntity>)
    fun extractImportedAudioMetadata(uri: Uri): ImportedAudioMetadata?
    fun release()
}

object MusicPlaybackQueueHelper {

    fun nextTrackIndex(
        currentIndex: Int,
        queueSize: Int,
        repeatMode: MusicRepeatMode,
        shuffleEnabled: Boolean,
        autoCompleted: Boolean,
        randomPick: (Int) -> Int = { size -> kotlin.random.Random.nextInt(size) }
    ): Int? {
        if (queueSize <= 0) return null
        if (queueSize == 1) {
            return if (autoCompleted && repeatMode == MusicRepeatMode.OFF) null else 0
        }
        if (autoCompleted && repeatMode == MusicRepeatMode.ONE) {
            return currentIndex.coerceIn(0, queueSize - 1)
        }
        if (shuffleEnabled) {
            var candidate = randomPick(queueSize)
            if (candidate == currentIndex) {
                candidate = (currentIndex + 1) % queueSize
            }
            return candidate
        }
        val next = currentIndex + 1
        return when {
            next < queueSize -> next
            repeatMode == MusicRepeatMode.ALL || !autoCompleted -> 0
            else -> null
        }
    }

    fun previousTrackIndex(currentIndex: Int, queueSize: Int): Int? {
        if (queueSize <= 0) return null
        return if (currentIndex <= 0) queueSize - 1 else currentIndex - 1
    }

    fun formatDurationMmSs(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
        val mins = totalSec / 60
        val secs = totalSec % 60
        return "%d:%02d".format(mins, secs)
    }
}
