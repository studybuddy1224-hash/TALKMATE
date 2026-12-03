package com.example.music

import android.net.Uri
import com.example.data.local.SpotifyLinkEntity

enum class SpotifySectionCategory(val key: String, val label: String) {
    ALL("ALL", "All Spotify"),
    FAVOURITES("FAVOURITES", "Favourite Music"),
    CALM("CALM", "Calm Music"),
    HAPPY("HAPPY", "Happy Music"),
    FOCUS("FOCUS", "Focus Music"),
    APPROVED("APPROVED", "Parent-Approved"),
    RECENT("RECENT", "Recently Played")
}

data class ParsedSpotifyLink(
    val canonicalUrl: String,
    val embedUrl: String,
    val contentType: String,
    val spotifyId: String
)

object SpotifyLinkHelper {
    const val SPOTIFY_HOME_URL = "https://open.spotify.com/"

    private val supportedTypes = setOf("playlist", "track", "album", "artist", "show", "episode")
    private val idRegex = Regex("^[A-Za-z0-9]{10,40}$")
    private val spotifyUriRegex = Regex("^spotify:(playlist|track|album|artist|show|episode):([A-Za-z0-9]{10,40})$", RegexOption.IGNORE_CASE)

    fun parseAndValidate(rawInput: String): ParsedSpotifyLink? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null

        spotifyUriRegex.matchEntire(trimmed)?.let { match ->
            val type = match.groupValues[1].lowercase()
            val id = match.groupValues[2]
            return ParsedSpotifyLink(
                canonicalUrl = "https://open.spotify.com/$type/$id",
                embedUrl = "https://open.spotify.com/embed/$type/$id?utm_source=generator&theme=0",
                contentType = type,
                spotifyId = id
            )
        }

        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        val host = uri.host?.lowercase()?.trim().orEmpty()
        if (host != "open.spotify.com") return null

        val rawSegments = uri.pathSegments?.filter { it.isNotBlank() }.orEmpty()
        val segments = rawSegments.dropWhile { seg ->
            seg.startsWith("intl-", ignoreCase = true) || seg.equals("embed", ignoreCase = true)
        }
        if (segments.size < 2) return null

        val type = segments[0].lowercase()
        val id = segments[1]
        if (type !in supportedTypes || !idRegex.matches(id)) return null

        return ParsedSpotifyLink(
            canonicalUrl = "https://open.spotify.com/$type/$id",
            embedUrl = "https://open.spotify.com/embed/$type/$id?utm_source=generator&theme=0",
            contentType = type,
            spotifyId = id
        )
    }

    fun isAllowedSpotifyWebUrl(rawUrl: String): Boolean {
        val parsed = runCatching { Uri.parse(rawUrl.trim()) }.getOrNull() ?: return false
        if (!parsed.scheme.equals("https", ignoreCase = true)) return false
        val host = parsed.host?.lowercase()?.trim().orEmpty()
        if (host.isBlank()) return false
        return host == "open.spotify.com" ||
            host == "accounts.spotify.com" ||
            host.endsWith(".spotify.com") ||
            host.endsWith(".scdn.co") ||
            host.endsWith(".spotifycdn.com")
    }

    val defaultSpotifySeeds: List<SpotifyLinkEntity> = listOf(
        SpotifyLinkEntity(
            id = "sp_peaceful_piano",
            title = "Peaceful Piano",
            subtitle = "Soft acoustic piano for calm moments",
            categoryKey = SpotifySectionCategory.CALM.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DX4sWSpwq3LiO",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DX4sWSpwq3LiO?utm_source=generator&theme=0",
            contentType = "playlist",
            isFavorite = true,
            isParentApproved = true
        ),
        SpotifyLinkEntity(
            id = "sp_deep_sleep",
            title = "Quiet Night & Rest",
            subtitle = "Gentle evening soundscapes for bedtime wind-down",
            categoryKey = SpotifySectionCategory.CALM.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DWZd79rJ6a7lp",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DWZd79rJ6a7lp?utm_source=generator&theme=0",
            contentType = "playlist",
            isFavorite = false,
            isParentApproved = true
        ),
        SpotifyLinkEntity(
            id = "sp_happy_beats",
            title = "Happy Morning Boost",
            subtitle = "Cheerful upbeat rhythms for joyful energy",
            categoryKey = SpotifySectionCategory.HAPPY.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DX3rxVfibe1L0",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DX3rxVfibe1L0?utm_source=generator&theme=0",
            contentType = "playlist",
            isFavorite = false,
            isParentApproved = true
        ),
        SpotifyLinkEntity(
            id = "sp_deep_focus",
            title = "Gentle Focus Flow",
            subtitle = "Low-distraction ambient flow for puzzles & reading",
            categoryKey = SpotifySectionCategory.FOCUS.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DWZeKCadgRdKQ",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DWZeKCadgRdKQ?utm_source=generator&theme=0",
            contentType = "playlist",
            isFavorite = true,
            isParentApproved = true
        ),
        SpotifyLinkEntity(
            id = "sp_nature_sounds",
            title = "Forest & Rain Ambience",
            subtitle = "Sensory nature sounds curated by caregiver defaults",
            categoryKey = SpotifySectionCategory.APPROVED.key,
            spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DX4PP3DA4J0N8",
            embedUrl = "https://open.spotify.com/embed/playlist/37i9dQZF1DX4PP3DA4J0N8?utm_source=generator&theme=0",
            contentType = "playlist",
            isFavorite = false,
            isParentApproved = true
        )
    )

    fun filterLinks(
        links: List<SpotifyLinkEntity>,
        category: SpotifySectionCategory
    ): List<SpotifyLinkEntity> {
        return when (category) {
            SpotifySectionCategory.ALL -> links
            SpotifySectionCategory.FAVOURITES -> links.filter { it.isFavorite }
            SpotifySectionCategory.APPROVED -> links.filter { it.isParentApproved }
            SpotifySectionCategory.RECENT -> links
                .filter { it.lastPlayedAt > 0L }
                .sortedByDescending { it.lastPlayedAt }
            SpotifySectionCategory.CALM -> links.filter { it.categoryKey == SpotifySectionCategory.CALM.key }
            SpotifySectionCategory.HAPPY -> links.filter { it.categoryKey == SpotifySectionCategory.HAPPY.key }
            SpotifySectionCategory.FOCUS -> links.filter { it.categoryKey == SpotifySectionCategory.FOCUS.key }
        }
    }
}
