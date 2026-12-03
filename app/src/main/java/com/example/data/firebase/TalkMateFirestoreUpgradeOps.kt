package com.example.data.firebase

import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

suspend fun TalkMateFirestoreRepository.upsertSavedExternalDevice(device: SavedExternalDeviceFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId(device.address)
        val ref = userDoc(uid).collection("savedExternalDevices").document(cleanId)
        val snap = ref.get().await()
        val common = hashMapOf<String, Any?>(
            "address" to device.address.take(32).ifBlank { cleanId },
            "name" to device.name.take(80).ifBlank { "External Device" },
            "categoryKey" to device.categoryKey.take(32).ifBlank { "BLUETOOTH" },
            "protocolHint" to device.protocolHint.take(40),
            "lastConnectedAt" to device.lastConnectedAt.coerceAtLeast(0L),
            "isPreferredTarget" to device.isPreferredTarget,
            "notes" to device.notes.take(240),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        device.batteryPercent?.let { common["batteryPercent"] = it.coerceIn(0, 100) }
        device.rssiDbm?.let { common["rssiDbm"] = it.coerceIn(-127, 20) }
        @Suppress("UNCHECKED_CAST")
        val cleanMap = common.filterValues { it != null } as Map<String, Any>
        if (snap.exists()) {
            ref.update(cleanMap).await()
        } else {
            val createMap = HashMap(cleanMap).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "savedExternalDevices/${device.address}"))
    }
}

suspend fun TalkMateFirestoreRepository.deleteSavedExternalDevice(address: String): Result<Unit> =
    deleteSubDoc("savedExternalDevices", address)

suspend fun TalkMateFirestoreRepository.upsertMusicTrack(track: MusicTrackFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId(track.trackId)
        val ref = userDoc(uid).collection("musicTracks").document(cleanId)
        val snap = ref.get().await()
        val common = mapOf(
            "trackId" to track.trackId.take(80).ifBlank { cleanId },
            "title" to track.title.take(100).ifBlank { "Calm Track" },
            "artist" to track.artist.take(80),
            "categoryKey" to track.categoryKey.take(32).ifBlank { "RELAXATION" },
            "sourceType" to track.sourceType.take(24).ifBlank { "BUNDLED_CALM" },
            "uriOrPath" to track.uriOrPath.take(400),
            "durationMs" to track.durationMs.coerceAtLeast(0L),
            "isFavorite" to track.isFavorite,
            "playCount" to track.playCount.coerceAtLeast(0),
            "lastPlayedAt" to track.lastPlayedAt.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            ref.update(common).await()
        } else {
            val createMap = HashMap(common).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "musicTracks/${track.trackId}"))
    }
}

suspend fun TalkMateFirestoreRepository.deleteMusicTrack(trackId: String): Result<Unit> =
    deleteSubDoc("musicTracks", trackId)

suspend fun TalkMateFirestoreRepository.upsertMusicPlaylist(playlist: MusicPlaylistFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId("pl_${playlist.playlistId}")
        val ref = userDoc(uid).collection("musicPlaylists").document(cleanId)
        val snap = ref.get().await()
        val common = mapOf(
            "playlistId" to playlist.playlistId,
            "name" to playlist.name.take(80).ifBlank { "Playlist" },
            "description" to playlist.description.take(240),
            "categoryKey" to playlist.categoryKey.take(32).ifBlank { "RECOMMENDED" },
            "trackIdsCsv" to playlist.trackIdsCsv.take(1000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            ref.update(common).await()
        } else {
            val createMap = HashMap(common).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "musicPlaylists/${playlist.playlistId}"))
    }
}

suspend fun TalkMateFirestoreRepository.deleteMusicPlaylist(playlistId: Int): Result<Unit> =
    deleteSubDoc("musicPlaylists", "pl_$playlistId")

suspend fun TalkMateFirestoreRepository.upsertSpotifyLink(link: SpotifyLinkFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId(link.linkId)
        val ref = userDoc(uid).collection("spotifyLinks").document(cleanId)
        val snap = ref.get().await()
        val common = mapOf(
            "linkId" to link.linkId.take(80).ifBlank { cleanId },
            "title" to link.title.take(100).ifBlank { "Spotify Music" },
            "subtitle" to link.subtitle.take(200),
            "categoryKey" to link.categoryKey.take(32).ifBlank { "CALM" },
            "spotifyUrl" to link.spotifyUrl.take(300),
            "embedUrl" to link.embedUrl.take(340),
            "contentType" to link.contentType.take(20).ifBlank { "playlist" },
            "isFavorite" to link.isFavorite,
            "isParentApproved" to link.isParentApproved,
            "playCount" to link.playCount.coerceAtLeast(0),
            "lastPlayedAt" to link.lastPlayedAt.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            ref.update(common).await()
        } else {
            val createMap = HashMap(common).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "spotifyLinks/${link.linkId}"))
    }
}

suspend fun TalkMateFirestoreRepository.deleteSpotifyLink(linkId: String): Result<Unit> =
    deleteSubDoc("spotifyLinks", linkId)

