package com.example.ui.viewmodel

import android.net.Uri
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.data.repository.TalkMateRepository
import com.example.data.repository.deleteMusicPlaylistRecord
import com.example.data.repository.deleteMusicTrackRecord
import com.example.data.repository.deleteSpotifyLink
import com.example.data.repository.markMusicTrackPlayed
import com.example.data.repository.markSpotifyLinkPlayed
import com.example.data.repository.saveMusicPlaylistRecord
import com.example.data.repository.seedMusicDefaultsIfEmpty
import com.example.data.repository.toggleMusicFavorite
import com.example.data.repository.toggleSpotifyLinkFavorite
import com.example.data.repository.upsertMusicTrackRecord
import com.example.data.repository.upsertSpotifyLink
import com.example.music.CalmAudioWavGenerator
import com.example.music.MusicCategory
import com.example.music.MusicRepeatMode
import com.example.music.SpotifyLinkHelper
import com.example.music.TalkMateMusicController
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TalkMateMusicCoordinator(
    private val repository: TalkMateRepository,
    private val musicController: TalkMateMusicController?,
    private val scope: CoroutineScope,
    private val uiStateProvider: () -> TalkMateUiState,
    private val mutateSettings: ((com.example.data.local.ParentSettingsEntity) -> com.example.data.local.ParentSettingsEntity) -> Unit,
    private val showFeedback: (String) -> Unit,
    private val clockMs: () -> Long
) {
    fun seedMusicLibrary() {
        val controller = musicController ?: return
        scope.launch(Dispatchers.IO) {
            controller.ensureSeedFilesPrepared()
            val dir = File(controller.bundledAudioDirectoryPath())
            val defaults = CalmAudioWavGenerator.bundledTrackEntities(dir)
            repository.seedMusicDefaultsIfEmpty(defaults)
        }
    }

    fun playTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity> = uiStateProvider().musicTracks) {
        val controller = musicController ?: run {
            showFeedback("Audio engine unavailable on this configuration.")
            return
        }
        controller.playTrack(track, queue.ifEmpty { uiStateProvider().musicTracks })
        scope.launch {
            repository.markMusicTrackPlayed(track, clockMs())
        }
    }

    fun togglePlayPause() {
        val controller = musicController ?: return
        val tracks = uiStateProvider().musicTracks
        controller.updateQueue(tracks)
        controller.togglePlayPause()
    }

    fun pause() {
        musicController?.pause()
    }

    fun stop() {
        musicController?.stop()
    }

    fun nextTrack() {
        val controller = musicController ?: return
        controller.updateQueue(uiStateProvider().musicTracks)
        controller.playNext()
    }

    fun previousTrack() {
        val controller = musicController ?: return
        controller.updateQueue(uiStateProvider().musicTracks)
        controller.playPrevious()
    }

    fun seekTo(positionMs: Long) {
        musicController?.seekTo(positionMs)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        musicController?.setVolume(clamped)
        mutateSettings { it.copy(musicVolume = clamped) }
    }

    fun cycleRepeatMode() {
        val current = MusicRepeatMode.fromKey(uiStateProvider().settings.musicRepeatMode)
        val next = current.nextMode()
        musicController?.setRepeatMode(next)
        mutateSettings { it.copy(musicRepeatMode = next.key) }
    }

    fun toggleShuffle() {
        val next = !uiStateProvider().settings.musicShuffleEnabled
        musicController?.setShuffleEnabled(next)
        mutateSettings { it.copy(musicShuffleEnabled = next) }
    }

    fun setSleepTimer(minutes: Int) {
        musicController?.setSleepTimer(minutes)
        mutateSettings { it.copy(musicSleepTimerMinutes = minutes) }
        showFeedback(
            if (minutes == 0) "Music sleep timer turned off."
            else "Music sleep timer set for $minutes minutes."
        )
    }

    fun setBackgroundPlayback(enabled: Boolean) {
        musicController?.setBackgroundPlayback(enabled)
        mutateSettings { it.copy(musicBackgroundPlayback = enabled) }
    }

    fun toggleFavorite(track: MusicTrackEntity) {
        scope.launch {
            repository.toggleMusicFavorite(track)
        }
    }

    fun updateTrackCategory(track: MusicTrackEntity, categoryKey: String) {
        scope.launch {
            repository.upsertMusicTrackRecord(track.copy(categoryKey = categoryKey))
        }
    }

    fun importAudioUris(uris: List<Uri>, categoryKey: String = MusicCategory.IMPORTED_AUDIO.key) {
        val controller = musicController ?: return
        if (uris.isEmpty()) return
        scope.launch(Dispatchers.IO) {
            var addedCount = 0
            uris.forEach { uri ->
                val meta = controller.extractImportedAudioMetadata(uri)
                if (meta != null) {
                    val cleanId = "saf_${meta.uriString.hashCode().toUInt()}_${clockMs()}"
                    repository.upsertMusicTrackRecord(
                        MusicTrackEntity(
                            id = cleanId,
                            title = meta.title,
                            artist = meta.artist,
                            categoryKey = categoryKey,
                            sourceType = "LOCAL_SAF",
                            uriOrPath = meta.uriString,
                            durationMs = meta.durationMs,
                            isFavorite = false,
                            createdAt = clockMs()
                        )
                    )
                    addedCount++
                }
            }
            if (addedCount > 0) {
                showFeedback("Imported $addedCount audio track${if (addedCount == 1) "" else "s"} to Music Centre.")
            } else {
                showFeedback("Could not read metadata from selected audio file(s).")
            }
        }
    }

    fun removeImportedTrack(track: MusicTrackEntity) {
        if (track.sourceType != "LOCAL_SAF") return
        scope.launch {
            if (uiStateProvider().musicPlayerState.currentTrack?.id == track.id) {
                musicController?.stop()
            }
            repository.deleteMusicTrackRecord(track.id)
            showFeedback("Removed ${track.title}.")
        }
    }

    fun savePlaylist(playlist: MusicPlaylistEntity) {
        if (playlist.name.isBlank()) return
        scope.launch {
            repository.saveMusicPlaylistRecord(playlist.copy(name = playlist.name.trim()))
            showFeedback("Saved playlist '${playlist.name.trim()}'.")
        }
    }

    fun deletePlaylist(playlistId: Int) {
        scope.launch {
            repository.deleteMusicPlaylistRecord(playlistId)
            showFeedback("Playlist deleted.")
        }
    }

    fun addTrackToPlaylist(trackId: String, playlist: MusicPlaylistEntity) {
        val currentIds = playlist.trackIdsCsv
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableList()
        if (!currentIds.contains(trackId)) {
            currentIds.add(trackId)
            scope.launch {
                repository.saveMusicPlaylistRecord(playlist.copy(trackIdsCsv = currentIds.joinToString(",")))
                showFeedback("Added to '${playlist.name}'.")
            }
        }
    }

    fun removeTrackFromPlaylist(trackId: String, playlist: MusicPlaylistEntity) {
        val currentIds = playlist.trackIdsCsv
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != trackId }
        scope.launch {
            repository.saveMusicPlaylistRecord(playlist.copy(trackIdsCsv = currentIds.joinToString(",")))
        }
    }

    fun addApprovedSpotifyLink(
        title: String,
        subtitle: String,
        rawUrl: String,
        categoryKey: String
    ): Boolean {
        val parsed = SpotifyLinkHelper.parseAndValidate(rawUrl)
        if (parsed == null) {
            showFeedback("Please enter a valid Spotify URL (https://open.spotify.com/playlist/... or spotify:track:...).")
            return false
        }
        val cleanTitle = title.trim().ifBlank { "Spotify ${parsed.contentType.replaceFirstChar { it.uppercase() }}" }
        val cleanId = "sp_${parsed.contentType}_${parsed.spotifyId}"
        val now = clockMs()
        scope.launch {
            repository.upsertSpotifyLink(
                SpotifyLinkEntity(
                    id = cleanId,
                    title = cleanTitle.take(100),
                    subtitle = subtitle.trim().ifBlank { "Parent-approved Spotify ${parsed.contentType}" }.take(200),
                    categoryKey = categoryKey.ifBlank { "APPROVED" },
                    spotifyUrl = parsed.canonicalUrl,
                    embedUrl = parsed.embedUrl,
                    contentType = parsed.contentType,
                    isFavorite = false,
                    isParentApproved = true,
                    playCount = 0,
                    lastPlayedAt = 0L,
                    createdAt = now
                )
            )
            showFeedback("Approved '$cleanTitle' for Child Music.")
        }
        return true
    }

    fun toggleSpotifyFavorite(link: SpotifyLinkEntity) {
        scope.launch {
            repository.toggleSpotifyLinkFavorite(link)
        }
    }

    fun markSpotifyPlayed(link: SpotifyLinkEntity) {
        scope.launch {
            repository.markSpotifyLinkPlayed(
                link.copy(lastPlayedAt = clockMs())
            )
        }
    }

    fun deleteSpotifyLink(linkId: String) {
        scope.launch {
            repository.deleteSpotifyLink(linkId)
            showFeedback("Spotify link removed.")
        }
    }
}
