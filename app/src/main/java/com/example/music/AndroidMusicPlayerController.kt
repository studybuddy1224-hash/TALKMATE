package com.example.music

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.MusicTrackEntity
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AndroidMusicPlayerController(
    context: Context,
    private val onTrackStartedCallback: ((MusicTrackEntity) -> Unit)? = null
) : TalkMateMusicController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioDir = File(appContext.filesDir, "calm_audio")

    private val _state = MutableStateFlow(MusicPlayerState())
    override val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentQueue: List<MusicTrackEntity> = emptyList()
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    override fun bundledAudioDirectoryPath(): String = audioDir.absolutePath

    override fun ensureSeedFilesPrepared() {
        scope.launch(Dispatchers.IO) {
            runCatching { CalmAudioWavGenerator.ensureWavFilesGenerated(audioDir) }
        }
    }

    override fun updateQueue(queue: List<MusicTrackEntity>) {
        currentQueue = queue
    }

    override fun playTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity>) {
        currentQueue = if (queue.any { it.id == track.id }) queue else (listOf(track) + queue)
        scope.launch {
            startTrackPlayback(track)
        }
    }

    private fun startTrackPlayback(track: MusicTrackEntity) {
        releasePlayerOnly()
        _state.update {
            it.copy(
                currentTrack = track,
                isPlaying = false,
                isPreparing = true,
                positionMs = 0L,
                durationMs = track.durationMs.coerceAtLeast(1000L),
                errorMessage = null
            )
        }

        scope.launch(Dispatchers.IO) {
            if (track.sourceType == "BUNDLED_CALM") {
                CalmAudioWavGenerator.ensureWavFilesGenerated(audioDir)
            }
            scope.launch(Dispatchers.Main.immediate) {
                prepareAndPlayInternal(track)
            }
        }
    }

    private fun prepareAndPlayInternal(track: MusicTrackEntity) {
        val player = MediaPlayer()
        mediaPlayer = player
        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            if (track.sourceType == "BUNDLED_CALM" || !track.uriOrPath.startsWith("content://")) {
                val file = File(track.uriOrPath)
                if (!file.exists()) {
                    throw IllegalStateException("Audio file not found: ${file.name}")
                }
                player.setDataSource(file.absolutePath)
            } else {
                player.setDataSource(appContext, Uri.parse(track.uriOrPath))
            }
            val vol = _state.value.volume.coerceIn(0f, 1f)
            player.setVolume(vol, vol)
            player.setOnPreparedListener { mp ->
                val actualDuration = mp.duration.toLong().takeIf { it > 0L } ?: track.durationMs
                mp.start()
                _state.update {
                    it.copy(
                        isPlaying = true,
                        isPreparing = false,
                        durationMs = actualDuration.coerceAtLeast(1000L),
                        errorMessage = null
                    )
                }
                startProgressLoop()
                syncBackgroundNotification()
                onTrackStartedCallback?.invoke(track)
            }
            player.setOnCompletionListener {
                handleTrackCompleted()
            }
            player.setOnErrorListener { _, what, extra ->
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isPreparing = false,
                        errorMessage = "Could not play '${track.title}' (code $what/$extra). Try re-importing the audio file."
                    )
                }
                stopProgressLoop()
                TalkMateMusicService.stopService(appContext)
                true
            }
            player.prepareAsync()
        }.onFailure { err ->
            releasePlayerOnly()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPreparing = false,
                    errorMessage = err.message ?: "Unable to open audio source."
                )
            }
        }
    }

    private fun handleTrackCompleted() {
        val st = _state.value
        val cur = st.currentTrack ?: return
        val idx = currentQueue.indexOfFirst { it.id == cur.id }
        val nextIdx = MusicPlaybackQueueHelper.nextTrackIndex(
            currentIndex = idx,
            queueSize = currentQueue.size,
            repeatMode = st.repeatMode,
            shuffleEnabled = st.shuffleEnabled,
            autoCompleted = true
        )
        if (nextIdx != null && nextIdx in currentQueue.indices) {
            if (st.repeatMode == MusicRepeatMode.ONE && idx == nextIdx) {
                mediaPlayer?.let { mp ->
                    runCatching {
                        mp.seekTo(0)
                        mp.start()
                        _state.update { it.copy(positionMs = 0L, isPlaying = true) }
                    }.onFailure { startTrackPlayback(cur) }
                } ?: startTrackPlayback(cur)
            } else {
                startTrackPlayback(currentQueue[nextIdx])
            }
        } else {
            _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
            stopProgressLoop()
            TalkMateMusicService.stopService(appContext)
        }
    }

    override fun togglePlayPause() {
        val st = _state.value
        val mp = mediaPlayer
        if (st.currentTrack == null) {
            currentQueue.firstOrNull()?.let { startTrackPlayback(it) }
            return
        }
        if (mp != null && !st.isPreparing) {
            if (st.isPlaying) {
                runCatching { mp.pause() }
                _state.update { it.copy(isPlaying = false) }
                stopProgressLoop()
                syncBackgroundNotification()
            } else {
                runCatching { mp.start() }
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressLoop()
                syncBackgroundNotification()
            }
        } else {
            startTrackPlayback(st.currentTrack)
        }
    }

    override fun pause() {
        mediaPlayer?.let { if (_state.value.isPlaying) runCatching { it.pause() } }
        _state.update { it.copy(isPlaying = false) }
        stopProgressLoop()
        TalkMateMusicService.stopService(appContext)
    }

    override fun stop() {
        releasePlayerOnly()
        sleepTimerJob?.cancel()
        _state.update {
            it.copy(
                isPlaying = false,
                isPreparing = false,
                positionMs = 0L,
                sleepTimerRemainingSec = 0
            )
        }
        TalkMateMusicService.stopService(appContext)
    }

    override fun playNext() {
        if (currentQueue.isEmpty()) return
        val cur = _state.value.currentTrack
        val idx = if (cur == null) -1 else currentQueue.indexOfFirst { it.id == cur.id }
        val nextIdx = MusicPlaybackQueueHelper.nextTrackIndex(
            currentIndex = idx,
            queueSize = currentQueue.size,
            repeatMode = _state.value.repeatMode,
            shuffleEnabled = _state.value.shuffleEnabled,
            autoCompleted = false
        ) ?: 0
        if (nextIdx in currentQueue.indices) {
            startTrackPlayback(currentQueue[nextIdx])
        }
    }

    override fun playPrevious() {
        if (currentQueue.isEmpty()) return
        val st = _state.value
        if (st.positionMs > 4000L && mediaPlayer != null) {
            seekTo(0L)
            return
        }
        val cur = st.currentTrack
        val idx = if (cur == null) 0 else currentQueue.indexOfFirst { it.id == cur.id }.coerceAtLeast(0)
        val prevIdx = MusicPlaybackQueueHelper.previousTrackIndex(idx, currentQueue.size) ?: 0
        if (prevIdx in currentQueue.indices) {
            startTrackPlayback(currentQueue[prevIdx])
        }
    }

    override fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(1L))
        runCatching { mediaPlayer?.seekTo(clamped.toInt()) }
        _state.update { it.copy(positionMs = clamped) }
    }

    override fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        _state.update { it.copy(volume = clamped) }
    }

    override fun setRepeatMode(mode: MusicRepeatMode) {
        _state.update { it.copy(repeatMode = mode) }
    }

    override fun setShuffleEnabled(enabled: Boolean) {
        _state.update { it.copy(shuffleEnabled = enabled) }
    }

    override fun setBackgroundPlayback(enabled: Boolean) {
        _state.update { it.copy(backgroundPlaybackEnabled = enabled) }
        if (!enabled) {
            TalkMateMusicService.stopService(appContext)
        } else {
            syncBackgroundNotification()
        }
    }

    override fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        val cleanMinutes = minutes.coerceIn(0, 120)
        if (cleanMinutes == 0) {
            _state.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
            return
        }
        val totalSeconds = cleanMinutes * 60
        _state.update { it.copy(sleepTimerMinutes = cleanMinutes, sleepTimerRemainingSec = totalSeconds) }
        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            pause()
            _state.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
        }
    }

    override fun extractImportedAudioMetadata(uri: Uri): ImportedAudioMetadata? {
        runCatching {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        var displayName = ""
        runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) displayName = c.getString(idx).orEmpty()
                }
            }
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(appContext, uri)
            val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.trim().orEmpty()
            val metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.trim().orEmpty()
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull()?.coerceAtLeast(1000L) ?: 60_000L
            val fallbackTitle = displayName.substringBeforeLast('.').ifBlank { "Imported Audio" }
            ImportedAudioMetadata(
                title = metaTitle.ifBlank { fallbackTitle }.take(90),
                artist = metaArtist.ifBlank { "Device Audio File" }.take(70),
                durationMs = durationMs,
                uriString = uri.toString()
            )
        } catch (_: Exception) {
            if (displayName.isBlank()) return null
            ImportedAudioMetadata(
                title = displayName.substringBeforeLast('.').ifBlank { "Imported Audio" }.take(90),
                artist = "Device Audio File",
                durationMs = 60_000L,
                uriString = uri.toString()
            )
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun syncBackgroundNotification() {
        val st = _state.value
        val track = st.currentTrack ?: return
        if (st.backgroundPlaybackEnabled && st.isPlaying) {
            TalkMateMusicService.updateOrStart(appContext, track.title, track.artist, true)
        } else {
            TalkMateMusicService.stopService(appContext)
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    val pos = runCatching { mp.currentPosition.toLong() }.getOrDefault(_state.value.positionMs)
                    val dur = runCatching { mp.duration.toLong() }.getOrDefault(_state.value.durationMs)
                    _state.update {
                        it.copy(
                            positionMs = pos.coerceAtLeast(0L),
                            durationMs = dur.coerceAtLeast(it.durationMs)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        stopProgressLoop()
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
        mediaPlayer = null
    }

    override fun release() {
        sleepTimerJob?.cancel()
        releasePlayerOnly()
        TalkMateMusicService.stopService(appContext)
        scope.cancel()
    }
}
