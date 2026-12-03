package com.example.data.repository

import com.example.data.firebase.SpotifyLinkFs
import com.example.data.firebase.deleteSpotifyLink as firestoreDeleteSpotifyLink
import com.example.data.firebase.upsertSpotifyLink as firestoreUpsertSpotifyLink
import com.example.data.local.SpotifyLinkEntity

suspend fun TalkMateRepository.upsertSpotifyLink(link: SpotifyLinkEntity) {
    daoRef.upsertSpotifyLink(link)
    firestoreRef?.firestoreUpsertSpotifyLink(
        SpotifyLinkFs(
            linkId = link.id,
            title = link.title,
            subtitle = link.subtitle,
            categoryKey = link.categoryKey,
            spotifyUrl = link.spotifyUrl,
            embedUrl = link.embedUrl,
            contentType = link.contentType,
            isFavorite = link.isFavorite,
            isParentApproved = link.isParentApproved,
            playCount = link.playCount,
            lastPlayedAt = link.lastPlayedAt
        )
    )
}

suspend fun TalkMateRepository.deleteSpotifyLink(linkId: String) {
    daoRef.deleteSpotifyLink(linkId)
    firestoreRef?.firestoreDeleteSpotifyLink(linkId)
}

suspend fun TalkMateRepository.toggleSpotifyLinkFavorite(link: SpotifyLinkEntity) {
    daoRef.toggleSpotifyFavoriteAtomic(link.id)
    val latest = daoRef.getSpotifyLinkById(link.id) ?: link.copy(isFavorite = !link.isFavorite)
    firestoreRef?.firestoreUpsertSpotifyLink(
        SpotifyLinkFs(
            linkId = latest.id,
            title = latest.title,
            subtitle = latest.subtitle,
            categoryKey = latest.categoryKey,
            spotifyUrl = latest.spotifyUrl,
            embedUrl = latest.embedUrl,
            contentType = latest.contentType,
            isFavorite = latest.isFavorite,
            isParentApproved = latest.isParentApproved,
            playCount = latest.playCount,
            lastPlayedAt = latest.lastPlayedAt
        )
    )
}

suspend fun TalkMateRepository.markSpotifyLinkPlayed(link: SpotifyLinkEntity) {
    val now = System.currentTimeMillis()
    daoRef.markSpotifyPlayedAtomic(link.id, now)
    val latest = daoRef.getSpotifyLinkById(link.id) ?: link.copy(
        playCount = link.playCount + 1,
        lastPlayedAt = now
    )
    firestoreRef?.firestoreUpsertSpotifyLink(
        SpotifyLinkFs(
            linkId = latest.id,
            title = latest.title,
            subtitle = latest.subtitle,
            categoryKey = latest.categoryKey,
            spotifyUrl = latest.spotifyUrl,
            embedUrl = latest.embedUrl,
            contentType = latest.contentType,
            isFavorite = latest.isFavorite,
            isParentApproved = latest.isParentApproved,
            playCount = latest.playCount,
            lastPlayedAt = latest.lastPlayedAt
        )
    )
}
