package com.example.data.model

import android.net.Uri

enum class PokiGameCategory(val key: String, val label: String) {
    ALL("ALL", "All"),
    PUZZLE("PUZZLE", "Puzzle"),
    CREATIVE("CREATIVE", "Creative"),
    ADVENTURE("ADVENTURE", "Adventure"),
    LEARNING("LEARNING", "Learning"),
    RELAXING("RELAXING", "Relaxing"),
    FAVORITES("FAVORITES", "Favorites")
}

data class PokiGameItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: PokiGameCategory,
    val pokiUrl: String,
    val iconKey: String,
    val gradientStartHex: Long,
    val gradientEndHex: Long,
    val badge: String
)

object PokiGameCatalog {
    const val POKI_HOME_URL = "https://poki.com/"
    const val POKI_KIDS_URL = "https://poki.com/en/kids"

    private val allowedHostExact = setOf(
        "poki.com",
        "www.poki.com",
        "games.poki.com",
        "play.poki.com",
        "m.poki.com",
        "game-cdn.poki.com",
        "a.poki-cdn.com",
        "img.poki-cdn.com"
    )

    val games: List<PokiGameItem> = listOf(
        PokiGameItem(
            id = "poki_2048",
            title = "2048",
            subtitle = "Gentle number matching & calm focus",
            category = PokiGameCategory.PUZZLE,
            pokiUrl = "https://poki.com/en/g/2048",
            iconKey = "GRID",
            gradientStartHex = 0xFF4F46E5,
            gradientEndHex = 0xFF06B6D4,
            badge = "Puzzle"
        ),
        PokiGameItem(
            id = "poki_cut_the_rope",
            title = "Cut the Rope",
            subtitle = "Playful physics puzzles with Om Nom",
            category = PokiGameCategory.PUZZLE,
            pokiUrl = "https://poki.com/en/g/cut-the-rope",
            iconKey = "PUZZLE",
            gradientStartHex = 0xFF10B981,
            gradientEndHex = 0xFF0EA5E9,
            badge = "Favourite"
        ),
        PokiGameItem(
            id = "poki_coloring_book",
            title = "Coloring Book",
            subtitle = "Relaxed painting & bright art palettes",
            category = PokiGameCategory.CREATIVE,
            pokiUrl = "https://poki.com/en/g/coloring-book",
            iconKey = "PALETTE",
            gradientStartHex = 0xFFEC4899,
            gradientEndHex = 0xFF8B5CF6,
            badge = "Creative"
        ),
        PokiGameItem(
            id = "poki_subway_surfers",
            title = "Subway Surfers",
            subtitle = "Bright arcade dodging & colourful worlds",
            category = PokiGameCategory.ADVENTURE,
            pokiUrl = "https://poki.com/en/g/subway-surfers",
            iconKey = "ROCKET",
            gradientStartHex = 0xFF2563EB,
            gradientEndHex = 0xFFF59E0B,
            badge = "Popular"
        ),
        PokiGameItem(
            id = "poki_bubble_shooter",
            title = "Bubble Shooter",
            subtitle = "Soothing colour matching & gentle pops",
            category = PokiGameCategory.RELAXING,
            pokiUrl = "https://poki.com/en/g/bubble-shooter",
            iconKey = "BUBBLE",
            gradientStartHex = 0xFF06B6D4,
            gradientEndHex = 0xFF6366F1,
            badge = "Calm"
        ),
        PokiGameItem(
            id = "poki_word_city",
            title = "Word City Crossed",
            subtitle = "Friendly spelling & calm word discovery",
            category = PokiGameCategory.LEARNING,
            pokiUrl = "https://poki.com/en/g/word-city-crossed",
            iconKey = "WORDS",
            gradientStartHex = 0xFF7C3AED,
            gradientEndHex = 0xFFEC4899,
            badge = "Words"
        ),
        PokiGameItem(
            id = "poki_mosaic_art",
            title = "Mosaic Puzzle Art",
            subtitle = "Peaceful visual patterns & symmetry play",
            category = PokiGameCategory.RELAXING,
            pokiUrl = "https://poki.com/en/g/mosaic-puzzle-art",
            iconKey = "SPARKLES",
            gradientStartHex = 0xFF0D9488,
            gradientEndHex = 0xFF3B82F6,
            badge = "Sensory"
        ),
        PokiGameItem(
            id = "poki_piano_tiles",
            title = "Piano Tiles 2",
            subtitle = "Rhythmic melody taps & musical timing",
            category = PokiGameCategory.CREATIVE,
            pokiUrl = "https://poki.com/en/g/piano-tiles-2",
            iconKey = "MUSIC",
            gradientStartHex = 0xFF8B5CF6,
            gradientEndHex = 0xFF06B6D4,
            badge = "Music"
        ),
        PokiGameItem(
            id = "poki_master_chess",
            title = "Master Chess",
            subtitle = "Turn-based strategy & visual planning",
            category = PokiGameCategory.LEARNING,
            pokiUrl = "https://poki.com/en/g/master-chess",
            iconKey = "TROPHY",
            gradientStartHex = 0xFF334155,
            gradientEndHex = 0xFF6366F1,
            badge = "Strategy"
        )
    )

    fun isAllowedPokiUrl(rawUrl: String): Boolean {
        val parsed = runCatching { Uri.parse(rawUrl.trim()) }.getOrNull() ?: return false
        if (!parsed.scheme.equals("https", ignoreCase = true)) return false
        val host = parsed.host?.lowercase()?.trim().orEmpty()
        if (host.isBlank()) return false
        return host in allowedHostExact ||
            host.endsWith(".poki.com") ||
            host.endsWith(".poki-cdn.com") ||
            host.endsWith(".poki.gdn")
    }

    fun filterGames(
        query: String,
        category: PokiGameCategory,
        favoriteIds: Set<String>
    ): List<PokiGameItem> {
        val cleanQuery = query.trim().lowercase()
        return games.filter { game ->
            val categoryMatch = when (category) {
                PokiGameCategory.ALL -> true
                PokiGameCategory.FAVORITES -> game.id in favoriteIds
                else -> game.category == category
            }
            val queryMatch = cleanQuery.isBlank() ||
                game.title.lowercase().contains(cleanQuery) ||
                game.subtitle.lowercase().contains(cleanQuery) ||
                game.badge.lowercase().contains(cleanQuery)
            categoryMatch && queryMatch
        }
    }
}
