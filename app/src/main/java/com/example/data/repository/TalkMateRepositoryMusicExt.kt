package com.example.data.repository

import com.example.data.firebase.MusicPlaylistFs
import com.example.data.firebase.MusicTrackFs
import com.example.data.firebase.deleteMusicPlaylist
import com.example.data.firebase.deleteMusicTrack
import com.example.data.firebase.upsertMusicPlaylist
import com.example.data.firebase.upsertMusicTrack
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

suspend fun TalkMateRepository.seedMusicDefaultsIfEmpty(bundledTracks: List<MusicTrackEntity>) {
    if (daoRef.getMusicTrackCount() == 0 && bundledTracks.isNotEmpty()) {
        daoRef.upsertMusicTracks(bundledTracks)
    }
    if (daoRef.getMusicPlaylistCount() == 0 && bundledTracks.isNotEmpty()) {
        val relaxIds = bundledTracks
            .filter { it.categoryKey in setOf("RELAXATION", "SENSORY_CALMING") }
            .joinToString(",") { it.id }
        val focusIds = bundledTracks
            .filter { it.categoryKey in setOf("FOCUS", "INSTRUMENTAL", "GENTLE_BACKGROUND") }
            .joinToString(",") { it.id }
        daoRef.upsertMusicPlaylists(
            listOf(
                MusicPlaylistEntity(
                    name = "Bedtime Wind-Down",
                    description = "Slow harmonic drones & gentle rainfall for sleep transition",
                    categoryKey = "RELAXATION",
                    trackIdsCsv = relaxIds
                ),
                MusicPlaylistEntity(
                    name = "Quiet Focus Time",
                    description = "Predictable low-stimulation tones for learning & sensory breaks",
                    categoryKey = "FOCUS",
                    trackIdsCsv = focusIds
                )
            )
        )
    }
}

suspend fun TalkMateRepository.upsertMusicTrackRecord(track: MusicTrackEntity) {
    daoRef.upsertMusicTrack(track)
    firestoreRef?.upsertMusicTrack(
        MusicTrackFs(
            trackId = track.id,
            title = track.title,
            artist = track.artist,
            categoryKey = track.categoryKey,
            sourceType = track.sourceType,
            uriOrPath = track.uriOrPath,
            durationMs = track.durationMs,
            isFavorite = track.isFavorite,
            playCount = track.playCount,
            lastPlayedAt = track.lastPlayedAt
        )
    )
}

private val musicTrackMutationMutex = Mutex()

suspend fun TalkMateRepository.toggleMusicFavorite(track: MusicTrackEntity) {
    musicTrackMutationMutex.withLock {
        val current = daoRef.getMusicTracksOnce().firstOrNull { it.id == track.id } ?: track
        upsertMusicTrackRecord(current.copy(isFavorite = !current.isFavorite))
    }
}

suspend fun TalkMateRepository.markMusicTrackPlayed(track: MusicTrackEntity, playedAtMs: Long = System.currentTimeMillis()) {
    musicTrackMutationMutex.withLock {
        val current = daoRef.getMusicTracksOnce().firstOrNull { it.id == track.id } ?: track
        upsertMusicTrackRecord(
            current.copy(
                playCount = current.playCount + 1,
                lastPlayedAt = playedAtMs
            )
        )
    }
}

suspend fun TalkMateRepository.deleteMusicTrackRecord(trackId: String) {
    daoRef.deleteMusicTrack(trackId)
    firestoreRef?.deleteMusicTrack(trackId)
}

suspend fun TalkMateRepository.saveMusicPlaylistRecord(playlist: MusicPlaylistEntity): Int {
    val insertedId = daoRef.upsertMusicPlaylist(playlist).toInt()
    val finalId = if (playlist.id == 0) insertedId else playlist.id
    val saved = playlist.copy(id = finalId)
    firestoreRef?.upsertMusicPlaylist(
        MusicPlaylistFs(
            playlistId = saved.id,
            name = saved.name,
            description = saved.description,
            categoryKey = saved.categoryKey,
            trackIdsCsv = saved.trackIdsCsv
        )
    )
    return finalId
}

suspend fun TalkMateRepository.deleteMusicPlaylistRecord(playlistId: Int) {
    daoRef.deleteMusicPlaylist(playlistId)
    firestoreRef?.deleteMusicPlaylist(playlistId)
}
