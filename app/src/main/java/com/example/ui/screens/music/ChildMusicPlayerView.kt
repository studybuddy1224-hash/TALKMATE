package com.example.ui.screens.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MusicTrackEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.music.MusicPlaybackQueueHelper
import com.example.music.MusicPlayerState
import com.example.music.MusicSleepTimer
import com.example.ui.components.GlassCard
import com.example.ui.components.TalkMateBreathingHalo
import com.example.ui.components.TalkMateEqualizerBars
import com.example.ui.components.TalkMateFloatingLevitation
import com.example.ui.components.TalkMateStaggeredEntrance
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet

@Composable
fun ChildMusicPlayerView(
    tracks: List<MusicTrackEntity>,
    playerState: MusicPlayerState,
    onPlayTrack: (MusicTrackEntity, List<MusicTrackEntity>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onToggleFavorite: (MusicTrackEntity) -> Unit,
    spotifyEnabled: Boolean = true,
    spotifyLinks: List<SpotifyLinkEntity> = emptyList(),
    onToggleSpotifyFavorite: (SpotifyLinkEntity) -> Unit = {},
    onMarkSpotifyPlayed: (SpotifyLinkEntity) -> Unit = {}
) {
    val palette = LocalTalkMatePalette.current
    val current = playerState.currentTrack

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("child_music_player_view")
    ) {
        val columns = if (maxWidth >= 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("child_music_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Big Child-Friendly Calming Now Playing Stage
            item {
                TalkMateStaggeredEntrance(index = 0) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentStart = ElectricCyan,
                        accentEnd = RadiantPink,
                        cornerRadius = 28.dp,
                        isHighlighted = playerState.isPlaying,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TalkMateFloatingLevitation(amplitudeDp = 4f) {
                                TalkMateBreathingHalo(
                                    isActive = playerState.isPlaying,
                                    accentColor = ElectricCyan,
                                    size = 90.dp
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(ElectricCyan, RoyalViolet))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = "Now playing music",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = current?.title ?: "Pick a calming sound below",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (current != null) {
                                TalkMateEqualizerBars(
                                    isPlaying = playerState.isPlaying,
                                    accentStart = ElectricCyan,
                                    accentEnd = RadiantPink
                                )
                            }

                            // Giant Accessible Transport Controls (60dp+ Play button)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val (prevHolder, wrappedPrev) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = ElectricCyan,
                                    endColor = ElectricBlue,
                                    onClick = onPrevious
                                )
                                Surface(
                                    onClick = wrappedPrev,
                                    shape = CircleShape,
                                    color = palette.surfaceCardElevated,
                                    border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.6f)),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(prevHolder)
                                        .testTag("child_music_prev_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = palette.textPrimary, modifier = Modifier.size(28.dp))
                                    }
                                }

                                val (playHolder, wrappedPlay) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = ElectricCyan,
                                    endColor = RadiantPink,
                                    isSymbol = true,
                                    onClick = {
                                        if (current == null && tracks.isNotEmpty()) {
                                            onPlayTrack(tracks.first(), tracks)
                                        } else {
                                            onTogglePlayPause()
                                        }
                                    }
                                )
                                Surface(
                                    onClick = wrappedPlay,
                                    shape = CircleShape,
                                    color = ElectricCyan,
                                    shadowElevation = 14.dp,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(playHolder)
                                        .testTag("child_music_play_pause_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                                            tint = Color.Black,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }

                                val (nextHolder, wrappedNext) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = RadiantPink,
                                    endColor = SoftViolet,
                                    onClick = onNext
                                )
                                Surface(
                                    onClick = wrappedNext,
                                    shape = CircleShape,
                                    color = palette.surfaceCardElevated,
                                    border = BorderStroke(1.5.dp, RadiantPink.copy(alpha = 0.6f)),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(nextHolder)
                                        .testTag("child_music_next_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = palette.textPrimary, modifier = Modifier.size(28.dp))
                                    }
                                }
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Gentle Sound Level: ${(playerState.volume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                                Slider(
                                    value = playerState.volume,
                                    onValueChange = onSetVolume,
                                    modifier = Modifier.testTag("child_music_volume_slider")
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = MintTeal, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Sleep:", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                    }
                                }
                                items(MusicSleepTimer.entries.take(4)) { timer ->
                                    val selected = playerState.sleepTimerMinutes == timer.minutes
                                    val (timerHolder, wrappedTimer) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.NAVIGATION,
                                        startColor = MintTeal,
                                        endColor = ElectricCyan,
                                        onClick = { onSetSleepTimer(timer.minutes) }
                                    )
                                    Surface(
                                        onClick = wrappedTimer,
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) MintTeal.copy(alpha = 0.26f) else palette.surfaceCardElevated,
                                        border = BorderStroke(1.dp, if (selected) MintTeal else palette.borderSubtle),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .trackRootTapCoordinates(timerHolder)
                                            .testTag("child_sleep_timer_${timer.minutes}")
                                    ) {
                                        Text(
                                            text = timer.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Large Calming Sound Cards
            val rows = tracks.chunked(columns)
            items(rows.size) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEachIndexed { colIdx, track ->
                        val isCurrent = current?.id == track.id
                        TalkMateStaggeredEntrance(
                            index = rowIdx * columns + colIdx + 1,
                            modifier = Modifier.weight(1f)
                        ) {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("child_music_card_${track.id}"),
                                accentStart = if (isCurrent) ElectricCyan else SoftViolet,
                                accentEnd = if (isCurrent) RadiantPink else ElectricBlue,
                                cornerRadius = 24.dp,
                                isHighlighted = isCurrent,
                                onClick = { onPlayTrack(track, tracks) },
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    if (isCurrent) listOf(ElectricCyan, RadiantPink)
                                                    else listOf(SoftViolet, ElectricBlue)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrent && playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play ${track.title}",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = MusicPlaybackQueueHelper.formatDurationMmSs(track.durationMs),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    val (favHolder, wrappedFav) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.BUTTON,
                                        startColor = RadiantPink,
                                        endColor = SoftViolet,
                                        onClick = { onToggleFavorite(track) }
                                    )
                                    IconButton(
                                        onClick = wrappedFav,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .trackRootTapCoordinates(favHolder)
                                            .testTag("child_music_fav_${track.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite ${track.title}",
                                            tint = if (track.isFavorite) RadiantPink else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (columns > 1 && pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SpotifyMusicSection(
                    spotifyEnabled = spotifyEnabled,
                    spotifyLinks = spotifyLinks,
                    isParentManagement = false,
                    onToggleSpotifyFavorite = onToggleSpotifyFavorite,
                    onMarkSpotifyPlayed = onMarkSpotifyPlayed
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
