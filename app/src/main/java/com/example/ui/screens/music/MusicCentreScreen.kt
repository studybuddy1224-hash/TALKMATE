package com.example.ui.screens.music

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.music.MusicCategory
import com.example.music.MusicPlaybackQueueHelper
import com.example.music.MusicRepeatMode
import com.example.music.MusicSleepTimer
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateBreathingHalo
import com.example.ui.components.TalkMateEqualizerBars
import com.example.ui.components.TalkMateStaggeredEntrance
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun MusicCentreScreen(
    uiState: TalkMateUiState,
    isChildOnlyMode: Boolean = false,
    onPlayTrack: (MusicTrackEntity, List<MusicTrackEntity>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSetVolume: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onSetBackgroundPlayback: (Boolean) -> Unit,
    onToggleFavorite: (MusicTrackEntity) -> Unit,
    onImportAudioUris: (List<Uri>) -> Unit,
    onRemoveImportedTrack: (MusicTrackEntity) -> Unit,
    onSavePlaylist: (MusicPlaylistEntity) -> Unit,
    onDeletePlaylist: (Int) -> Unit,
    onAddTrackToPlaylist: (String, MusicPlaylistEntity) -> Unit,
    onRemoveTrackFromPlaylist: (String, MusicPlaylistEntity) -> Unit,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onAddApprovedSpotifyLink: (String, String, String, String) -> Boolean = { _, _, _, _ -> false },
    onToggleSpotifyFavorite: (SpotifyLinkEntity) -> Unit = {},
    onMarkSpotifyPlayed: (SpotifyLinkEntity) -> Unit = {},
    onDeleteSpotifyLink: (String) -> Unit = {}
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current
    val playerState = uiState.musicPlayerState

    if (isChildOnlyMode) {
        ChildMusicPlayerView(
            tracks = uiState.musicTracks,
            playerState = playerState,
            onPlayTrack = onPlayTrack,
            onTogglePlayPause = onTogglePlayPause,
            onNext = onNextTrack,
            onPrevious = onPreviousTrack,
            onSetVolume = onSetVolume,
            onSetSleepTimer = onSetSleepTimer,
            onToggleFavorite = onToggleFavorite,
            spotifyEnabled = uiState.settings.spotifyEnabled,
            spotifyLinks = uiState.spotifyLinks,
            onToggleSpotifyFavorite = onToggleSpotifyFavorite,
            onMarkSpotifyPlayed = onMarkSpotifyPlayed
        )
        return
    }

    var childPreviewMode by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryKey by rememberSaveable { mutableStateOf(MusicCategory.ALL.key) }
    var activePlaylistId by rememberSaveable { mutableStateOf<Int?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var trackToAddToPlaylist by remember { mutableStateOf<MusicTrackEntity?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportAudioUris(uris)
        }
    }

    if (childPreviewMode) {
        Column(modifier = Modifier.fillMaxSize()) {
            val (exitPreviewHolder, wrappedExitPreview) = rememberTalkMateTapAction(
                kind = HapticEventKind.NAVIGATION,
                startColor = palette.accentPrimary,
                endColor = SoftViolet,
                onClick = { childPreviewMode = false }
            )
            Surface(
                onClick = wrappedExitPreview,
                color = palette.accentPrimary.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, palette.accentPrimary),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .minimumInteractiveComponentSize()
                    .trackRootTapCoordinates(exitPreviewHolder)
                    .testTag("music_exit_child_preview")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = palette.accentPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Child View Preview — Tap to exit", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                }
            }
            ChildMusicPlayerView(
                tracks = uiState.musicTracks,
                playerState = playerState,
                onPlayTrack = onPlayTrack,
                onTogglePlayPause = onTogglePlayPause,
                onNext = onNextTrack,
                onPrevious = onPreviousTrack,
                onSetVolume = onSetVolume,
                onSetSleepTimer = onSetSleepTimer,
                onToggleFavorite = onToggleFavorite,
                spotifyEnabled = uiState.settings.spotifyEnabled,
                spotifyLinks = uiState.spotifyLinks,
                onToggleSpotifyFavorite = onToggleSpotifyFavorite,
                onMarkSpotifyPlayed = onMarkSpotifyPlayed
            )
        }
        return
    }

    val activePlaylist = uiState.musicPlaylists.firstOrNull { it.id == activePlaylistId }
    val selectedCategory = MusicCategory.fromKey(selectedCategoryKey)

    val filteredTracks = remember(uiState.musicTracks, selectedCategory, searchQuery, activePlaylist) {
        val base = when {
            activePlaylist != null -> {
                val ids = activePlaylist.trackIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                uiState.musicTracks.filter { it.id in ids }
            }
            selectedCategory == MusicCategory.ALL -> uiState.musicTracks
            selectedCategory == MusicCategory.FAVORITES -> uiState.musicTracks.filter { it.isFavorite }
            selectedCategory == MusicCategory.RECENTLY_PLAYED -> uiState.musicTracks.filter { it.lastPlayedAt > 0L }.sortedByDescending { it.lastPlayedAt }
            selectedCategory == MusicCategory.IMPORTED_AUDIO -> uiState.musicTracks.filter { it.sourceType == "LOCAL_SAF" }
            else -> uiState.musicTracks.filter { it.categoryKey.equals(selectedCategory.key, ignoreCase = true) }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) base else base.filter {
            it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("music_centre_screen")
    ) {
        val isWide = maxWidth >= 700.dp

        val nowPlayingStudioCard: @Composable () -> Unit = {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = RadiantPink,
                cornerRadius = 24.dp,
                isHighlighted = playerState.isPlaying,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_music_centre_hero),
                            contentDescription = stringResource(id = R.string.cd_music_centre_hero),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.72f))))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("TALKMATE MUSIC CENTRE", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                Text(
                                    text = playerState.currentTrack?.title ?: "Select a calming track",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playerState.currentTrack?.let { "${it.artist} • ${MusicCategory.fromKey(it.categoryKey).label}" }
                                        ?: "${uiState.musicTracks.size} offline soundscapes & local audio files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.86f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TalkMateEqualizerBars(
                                isPlaying = playerState.isPlaying,
                                accentStart = ElectricCyan,
                                accentEnd = RadiantPink
                            )
                        }
                    }

                    // Seek bar
                    val durationMs = playerState.durationMs.coerceAtLeast(1L)
                    val progress = (playerState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    Column {
                        Slider(
                            value = progress,
                            onValueChange = { frac -> onSeekTo((frac * durationMs).toLong()) },
                            enabled = playerState.currentTrack != null,
                            modifier = Modifier.testTag("music_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(MusicPlaybackQueueHelper.formatDurationMmSs(playerState.positionMs), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text(MusicPlaybackQueueHelper.formatDurationMmSs(playerState.durationMs), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }

                    // Studio transport row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val (shuffleHolder, wrappedShuffle) = rememberTalkMateTapAction(
                            kind = HapticEventKind.BUTTON,
                            startColor = ElectricCyan,
                            endColor = SoftViolet,
                            onClick = onToggleShuffle
                        )
                        IconButton(
                            onClick = wrappedShuffle,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(shuffleHolder)
                                .testTag("music_shuffle_button")
                        ) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Toggle shuffle",
                                tint = if (playerState.shuffleEnabled) ElectricCyan else palette.textSecondary
                            )
                        }
                        val (prevHolder, wrappedPrev) = rememberTalkMateTapAction(
                            kind = HapticEventKind.BUTTON,
                            startColor = ElectricCyan,
                            endColor = ElectricBlue,
                            onClick = onPreviousTrack
                        )
                        IconButton(
                            onClick = wrappedPrev,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(prevHolder)
                                .testTag("music_prev_button")
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = palette.textPrimary, modifier = Modifier.size(30.dp))
                        }
                        TalkMateBreathingHalo(
                            isActive = playerState.isPlaying,
                            accentColor = ElectricCyan,
                            size = 76.dp
                        ) {
                            val (playHolder, wrappedPlay) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = ElectricCyan,
                                endColor = RadiantPink,
                                isSymbol = true,
                                onClick = {
                                    if (playerState.currentTrack == null && filteredTracks.isNotEmpty()) {
                                        onPlayTrack(filteredTracks.first(), filteredTracks)
                                    } else {
                                        onTogglePlayPause()
                                    }
                                }
                            )
                            Surface(
                                onClick = wrappedPlay,
                                shape = CircleShape,
                                color = ElectricCyan,
                                shadowElevation = 12.dp,
                                modifier = Modifier
                                    .size(58.dp)
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(playHolder)
                                    .testTag("music_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playerState.isPlaying) "Pause music" else "Play music",
                                        tint = Color.Black,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                        val (nextHolder, wrappedNext) = rememberTalkMateTapAction(
                            kind = HapticEventKind.BUTTON,
                            startColor = RadiantPink,
                            endColor = SoftViolet,
                            onClick = onNextTrack
                        )
                        IconButton(
                            onClick = wrappedNext,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(nextHolder)
                                .testTag("music_next_button")
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = palette.textPrimary, modifier = Modifier.size(30.dp))
                        }
                        val (repeatHolder, wrappedRepeat) = rememberTalkMateTapAction(
                            kind = HapticEventKind.BUTTON,
                            startColor = EmeraldBright,
                            endColor = ElectricCyan,
                            onClick = onCycleRepeat
                        )
                        IconButton(
                            onClick = wrappedRepeat,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(repeatHolder)
                                .testTag("music_repeat_button")
                        ) {
                            Icon(
                                imageVector = if (playerState.repeatMode == MusicRepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = playerState.repeatMode.label,
                                tint = if (playerState.repeatMode == MusicRepeatMode.OFF) palette.textSecondary else EmeraldBright
                            )
                        }
                    }

                    // Volume + Sleep Timer
                    Text("Playback Volume: ${(playerState.volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Slider(
                        value = playerState.volume,
                        onValueChange = onSetVolume,
                        modifier = Modifier.testTag("music_volume_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (playerState.sleepTimerRemainingSec > 0) {
                                "Sleep: ${playerState.sleepTimerRemainingSec / 60}m ${playerState.sleepTimerRemainingSec % 60}s"
                            } else "Sleep Timer:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintTeal
                        )
                        MusicSleepTimer.entries.forEach { timer ->
                            val selected = playerState.sleepTimerMinutes == timer.minutes
                            val (sleepHolder, wrappedSleep) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = MintTeal,
                                endColor = ElectricCyan,
                                onClick = { onSetSleepTimer(timer.minutes) }
                            )
                            Surface(
                                onClick = wrappedSleep,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) MintTeal.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, if (selected) MintTeal else palette.borderSubtle),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(sleepHolder)
                                    .testTag("music_sleep_${timer.minutes}")
                            ) {
                                Text(
                                    text = timer.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Child Music Access", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            Text("Show Music tile on Child Board", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Switch(
                            checked = uiState.settings.childMusicEnabled,
                            onCheckedChange = { enabled ->
                                haptics.performToggle()
                                onUpdateSettings { it.copy(childMusicEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("music_child_access_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background Audio Service", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            Text("Keep soundscapes playing while navigating", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Switch(
                            checked = uiState.settings.musicBackgroundPlayback,
                            onCheckedChange = { enabled ->
                                haptics.performToggle()
                                onSetBackgroundPlayback(enabled)
                            },
                            modifier = Modifier.testTag("music_background_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientActionButton(
                            text = "Import Audio",
                            icon = Icons.Rounded.AudioFile,
                            cornerRadius = 999.dp,
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            gradientColors = listOf(SoftViolet, ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("music_import_audio_button")
                        )
                        val (previewHolder, wrappedPreview) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = ElectricCyan,
                            endColor = SoftViolet,
                            onClick = { childPreviewMode = true }
                        )
                        OutlinedButton(
                            onClick = wrappedPreview,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(previewHolder)
                                .testTag("music_preview_child_view_button")
                        ) {
                            Icon(Icons.Rounded.ChildCare, contentDescription = "Child View", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Child View")
                        }
                    }
                }
            }
        }

        val libraryColumnContent: @Composable (Modifier, Boolean) -> Unit = { mod, includeStudioHeader ->
            LazyColumn(
                modifier = mod.testTag("music_centre_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (includeStudioHeader) {
                    item {
                        TalkMateStaggeredEntrance(index = 0) { nowPlayingStudioCard() }
                    }
                }

                // Honest Music Sources Info & Spotify Integration
                item {
                    ExpandableHelpPill(
                        label = "Music Sources Info",
                        body = "Play bundled offline soundscapes and local audio files anytime without internet, or browse parent-approved Spotify embeds below (requires internet and Spotify sign-in or app for full tracks).",
                        accentColor = palette.accentPrimary
                    )
                }

                item {
                    SpotifyMusicSection(
                        spotifyEnabled = uiState.settings.spotifyEnabled,
                        spotifyLinks = uiState.spotifyLinks,
                        isParentManagement = true,
                        onToggleSpotifyEnabled = { enabled ->
                            onUpdateSettings { it.copy(spotifyEnabled = enabled) }
                        },
                        onAddApprovedSpotifyLink = onAddApprovedSpotifyLink,
                        onToggleSpotifyFavorite = onToggleSpotifyFavorite,
                        onMarkSpotifyPlayed = onMarkSpotifyPlayed,
                        onDeleteSpotifyLink = onDeleteSpotifyLink
                    )
                }

                // Playlists Row
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PLAYLISTS", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                            val (createPlHolder, wrappedCreatePl) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = palette.accentPrimary,
                                endColor = SoftViolet,
                                onClick = { showCreatePlaylistDialog = true }
                            )
                            OutlinedButton(
                                onClick = wrappedCreatePl,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(createPlHolder)
                                    .testTag("music_create_playlist_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Playlist")
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                val (allPlHolder, wrappedAllPl) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = palette.accentPrimary,
                                    endColor = ElectricCyan,
                                    onClick = { activePlaylistId = null }
                                )
                                Surface(
                                    onClick = wrappedAllPl,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (activePlaylistId == null) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                                    border = BorderStroke(1.dp, if (activePlaylistId == null) palette.accentPrimary else palette.borderSubtle),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(allPlHolder)
                                ) {
                                    Text("All Tracks", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                                }
                            }
                            items(uiState.musicPlaylists, key = { it.id }) { pl ->
                                val selected = activePlaylistId == pl.id
                                val count = pl.trackIdsCsv.split(",").count { it.isNotBlank() }
                                val (plHolder, wrappedPl) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = SoftViolet,
                                    endColor = ElectricCyan,
                                    onClick = { activePlaylistId = if (selected) null else pl.id }
                                )
                                Surface(
                                    onClick = wrappedPl,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) SoftViolet.copy(alpha = 0.26f) else palette.surfaceCard,
                                    border = BorderStroke(1.dp, if (selected) SoftViolet else palette.borderSubtle),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(plHolder)
                                        .testTag("music_playlist_${pl.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${pl.name} ($count)", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                                        if (uiState.musicPlaylists.size > 1) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            IconButton(
                                                onClick = {
                                                    haptics.performButton()
                                                    if (activePlaylistId == pl.id) activePlaylistId = null
                                                    onDeletePlaylist(pl.id)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${pl.name}", tint = WarmRose, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Search & Categories
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            label = { Text("Search tracks or soundscapes") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("music_search_input")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MusicCategory.entries) { cat ->
                                val selected = activePlaylist == null && selectedCategory == cat
                                val (catHolder, wrappedCat) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = palette.accentPrimary,
                                    endColor = SoftViolet,
                                    onClick = {
                                        activePlaylistId = null
                                        selectedCategoryKey = cat.key
                                    }
                                )
                                Surface(
                                    onClick = wrappedCat,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                                    border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(catHolder)
                                        .testTag("music_cat_${cat.key.lowercase()}")
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Track Cards
                items(filteredTracks, key = { it.id }) { track ->
                    val isCurrent = playerState.currentTrack?.id == track.id
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_track_card_${track.id}"),
                        accentStart = if (isCurrent) ElectricCyan else SoftViolet,
                        accentEnd = ElectricBlue,
                        cornerRadius = 22.dp,
                        isHighlighted = isCurrent,
                        onClick = { onPlayTrack(track, filteredTracks) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(if (isCurrent) ElectricCyan else SoftViolet, RoyalViolet))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isCurrent && playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play ${track.title}",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${track.artist} • ${MusicCategory.fromKey(track.categoryKey).label} • ${MusicPlaybackQueueHelper.formatDurationMmSs(track.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                                    .testTag("music_fav_${track.id}")
                            ) {
                                Icon(
                                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (track.isFavorite) RadiantPink else palette.textSecondary
                                )
                            }
                            val (addPlHolder, wrappedAddPl) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = palette.accentPrimary,
                                endColor = ElectricCyan,
                                onClick = { trackToAddToPlaylist = track }
                            )
                            IconButton(
                                onClick = wrappedAddPl,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(addPlHolder)
                                    .testTag("music_add_playlist_${track.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Add to playlist", tint = palette.accentPrimary)
                            }
                            if (activePlaylist != null) {
                                IconButton(
                                    onClick = {
                                        haptics.performButton()
                                        onRemoveTrackFromPlaylist(track.id, activePlaylist)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from playlist", tint = WarmRose)
                                }
                            } else if (track.sourceType == "LOCAL_SAF") {
                                IconButton(
                                    onClick = {
                                        haptics.performButton()
                                        onRemoveImportedTrack(track)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove imported track", tint = WarmRose)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.weight(0.45f).fillMaxHeight(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    item { nowPlayingStudioCard() }
                }
                libraryColumnContent(Modifier.weight(0.55f).fillMaxHeight(), false)
            }
        } else {
            libraryColumnContent(Modifier.fillMaxSize(), true)
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = palette.surfaceDialog,
            title = { Text("Create Music Playlist", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    singleLine = true,
                    label = { Text("Playlist Name") },
                    modifier = Modifier.fillMaxWidth().testTag("music_new_playlist_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        val trimmed = newPlaylistName.trim()
                        if (trimmed.isNotEmpty()) {
                            onSavePlaylist(MusicPlaylistEntity(name = trimmed, categoryKey = selectedCategory.key))
                            newPlaylistName = ""
                            showCreatePlaylistDialog = false
                        }
                    }
                ) { Text("Create", color = ElectricCyan) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        showCreatePlaylistDialog = false
                    }
                ) { Text("Cancel", color = palette.textSecondary) }
            }
        )
    }

    trackToAddToPlaylist?.let { targetTrack ->
        AlertDialog(
            onDismissRequest = { trackToAddToPlaylist = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Add \"${targetTrack.title}\" to Playlist", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.musicPlaylists.isEmpty()) {
                        Text("Create a playlist first to organize calming tracks.", color = palette.textSecondary)
                    } else {
                        uiState.musicPlaylists.forEach { pl ->
                            val (pickPlHolder, wrappedPickPl) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = ElectricCyan,
                                endColor = SoftViolet,
                                onClick = {
                                    onAddTrackToPlaylist(targetTrack.id, pl)
                                    trackToAddToPlaylist = null
                                }
                            )
                            Surface(
                                onClick = wrappedPickPl,
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(pickPlHolder)
                            ) {
                                Text(pl.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        trackToAddToPlaylist = null
                    }
                ) { Text("Done", color = ElectricCyan) }
            }
        )
    }
}
