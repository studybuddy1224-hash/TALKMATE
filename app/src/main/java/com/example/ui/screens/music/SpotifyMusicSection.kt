package com.example.ui.screens.music

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.SpotifyLinkEntity
import com.example.music.SpotifyLinkHelper
import com.example.music.SpotifySectionCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.WarmRose

@Composable
fun SpotifyMusicSection(
    spotifyEnabled: Boolean,
    spotifyLinks: List<SpotifyLinkEntity>,
    isParentManagement: Boolean,
    onToggleSpotifyEnabled: (Boolean) -> Unit = {},
    onAddApprovedSpotifyLink: (String, String, String, String) -> Boolean = { _, _, _, _ -> false },
    onToggleSpotifyFavorite: (SpotifyLinkEntity) -> Unit,
    onMarkSpotifyPlayed: (SpotifyLinkEntity) -> Unit,
    onDeleteSpotifyLink: (String) -> Unit = {}
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current
    val context = LocalContext.current

    var selectedCategoryKey by rememberSaveable { mutableStateOf(SpotifySectionCategory.ALL.key) }
    var activeEmbedLinkId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDeleteLink by remember { mutableStateOf<SpotifyLinkEntity?>(null) }

    var draftTitle by remember { mutableStateOf("") }
    var draftSubtitle by remember { mutableStateOf("") }
    var draftUrl by remember { mutableStateOf("") }
    var draftCategoryKey by remember { mutableStateOf(SpotifySectionCategory.CALM.key) }
    var draftError by remember { mutableStateOf<String?>(null) }

    val selectedCategory = SpotifySectionCategory.entries.firstOrNull { it.key == selectedCategoryKey }
        ?: SpotifySectionCategory.ALL
    val visibleLinks = remember(spotifyLinks, selectedCategory) {
        SpotifyLinkHelper.filterLinks(spotifyLinks, selectedCategory)
    }
    val activeEmbedLink = remember(spotifyLinks, activeEmbedLinkId) {
        spotifyLinks.firstOrNull { it.id == activeEmbedLinkId }
    }

    val openInSpotifyAppOrBrowser: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spotify_music_section"),
        accentStart = EmeraldBright,
        accentEnd = ElectricCyan,
        cornerRadius = 24.dp,
        isHighlighted = activeEmbedLink != null,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldBright, MintTeal))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = stringResource(id = R.string.spotify_section_title),
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.spotify_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Official Spotify embeds & parent-approved playlists",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.performButton()
                        openInSpotifyAppOrBrowser(SpotifyLinkHelper.SPOTIFY_HOME_URL)
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("spotify_open_home_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Spotify", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (isParentManagement) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Spotify in Child Music",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Offline calming sounds stay available even when paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Switch(
                        checked = spotifyEnabled,
                        onCheckedChange = { enabled ->
                            haptics.performToggle()
                            if (!enabled) activeEmbedLinkId = null
                            onToggleSpotifyEnabled(enabled)
                        },
                        modifier = Modifier.testTag("parent_spotify_enabled_switch")
                    )
                }

                OutlinedButton(
                    onClick = {
                        haptics.performButton()
                        draftError = null
                        showAddDialog = true
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("parent_add_spotify_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Parent-Approved Spotify Link")
                }
            }

            if (!spotifyEnabled) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceCardElevated,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spotify_disabled_notice")
                ) {
                    Text(
                        text = "Spotify music is currently paused in Parent Settings. Calming offline tracks below remain ready anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("spotify_category_row")
                ) {
                    items(SpotifySectionCategory.entries, key = { it.key }) { cat ->
                        val selected = selectedCategory == cat
                        val (catHolder, wrappedCat) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = EmeraldBright,
                            endColor = ElectricCyan,
                            onClick = { selectedCategoryKey = cat.key }
                        )
                        Surface(
                            onClick = wrappedCat,
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) EmeraldBright.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) EmeraldBright else palette.borderSubtle
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(catHolder)
                                .testTag("spotify_cat_${cat.key.lowercase()}")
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

                activeEmbedLink?.let { embedLink ->
                    SpotifyEmbedPreviewCard(
                        link = embedLink,
                        onOpenExternal = { openInSpotifyAppOrBrowser(embedLink.spotifyUrl) },
                        onClose = { activeEmbedLinkId = null }
                    )
                }

                if (visibleLinks.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spotify_empty_category_notice")
                    ) {
                        Text(
                            text = when (selectedCategory) {
                                SpotifySectionCategory.RECENT ->
                                    "No Spotify playlists opened yet. Tap Play on any card below to listen or launch in Spotify."
                                SpotifySectionCategory.FAVOURITES ->
                                    "No favourite Spotify playlists yet. Tap the heart icon on a card to save favourites."
                                else -> "No Spotify playlists in this section yet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        visibleLinks.forEach { link ->
                            val isSelected = activeEmbedLink?.id == link.id
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) EmeraldBright.copy(alpha = 0.12f) else palette.surfaceCardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) EmeraldBright else palette.borderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spotify_card_${link.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = link.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (link.subtitle.isNotBlank()) {
                                                Text(
                                                    text = link.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        val (favHolder, wrappedFav) = rememberTalkMateTapAction(
                                            kind = HapticEventKind.BUTTON,
                                            startColor = RadiantPink,
                                            endColor = SoftViolet,
                                            onClick = { onToggleSpotifyFavorite(link) }
                                        )
                                        IconButton(
                                            onClick = wrappedFav,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .trackRootTapCoordinates(favHolder)
                                                .testTag("spotify_fav_${link.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (link.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Favorite ${link.title}",
                                                tint = if (link.isFavorite) RadiantPink else palette.textSecondary
                                            )
                                        }

                                        if (isParentManagement) {
                                            IconButton(
                                                onClick = {
                                                    haptics.performButton()
                                                    pendingDeleteLink = link
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("spotify_delete_${link.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove ${link.title}",
                                                    tint = WarmRose
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                haptics.performButton()
                                                activeEmbedLinkId = link.id
                                                onMarkSpotifyPlayed(link)
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldBright,
                                                contentColor = Color.Black
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("spotify_play_${link.id}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Open Player", style = MaterialTheme.typography.labelLarge)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                haptics.performNavigation()
                                                onMarkSpotifyPlayed(link)
                                                openInSpotifyAppOrBrowser(link.spotifyUrl)
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("spotify_external_${link.id}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(id = R.string.spotify_open_in_spotify),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val selectableCategories = listOf(
            SpotifySectionCategory.CALM,
            SpotifySectionCategory.HAPPY,
            SpotifySectionCategory.FOCUS,
            SpotifySectionCategory.APPROVED
        )
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = palette.surfaceDialog,
            modifier = Modifier.testTag("parent_add_spotify_dialog"),
            title = { Text("Approve Spotify Playlist or Track", color = palette.textPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        singleLine = true,
                        label = { Text("Title (e.g., Afternoon Calm)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spotify_add_title_input")
                    )
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = {
                            draftUrl = it
                            draftError = null
                        },
                        singleLine = true,
                        label = { Text("Spotify URL (https://open.spotify.com/...)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spotify_add_url_input")
                    )
                    OutlinedTextField(
                        value = draftSubtitle,
                        onValueChange = { draftSubtitle = it },
                        singleLine = true,
                        label = { Text("Note for child (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selectableCategories, key = { it.key }) { cat ->
                            val selected = draftCategoryKey == cat.key
                            Surface(
                                onClick = { draftCategoryKey = cat.key },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) EmeraldBright.copy(alpha = 0.25f) else palette.surfaceCard,
                                border = BorderStroke(1.dp, if (selected) EmeraldBright else palette.borderSubtle),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    draftError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmRose,
                            modifier = Modifier.testTag("spotify_add_url_error")
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        if (SpotifyLinkHelper.parseAndValidate(draftUrl) == null) {
                            draftError = "Enter a valid https://open.spotify.com/playlist|track|album/... URL or spotify:... URI."
                            return@TextButton
                        }
                        val ok = onAddApprovedSpotifyLink(draftTitle, draftSubtitle, draftUrl, draftCategoryKey)
                        if (ok) {
                            draftTitle = ""
                            draftSubtitle = ""
                            draftUrl = ""
                            draftError = null
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("spotify_add_confirm_button")
                ) {
                    Text("Approve & Save", color = EmeraldBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    pendingDeleteLink?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLink = null },
            containerColor = palette.surfaceDialog,
            modifier = Modifier.testTag("spotify_delete_confirm_dialog"),
            title = { Text("Remove Spotify Link?", color = palette.textPrimary) },
            text = { Text("Remove '${target.title}' from Music Centre?", color = palette.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        if (activeEmbedLinkId == target.id) activeEmbedLinkId = null
                        onDeleteSpotifyLink(target.id)
                        pendingDeleteLink = null
                    },
                    modifier = Modifier.testTag("spotify_delete_confirm_button")
                ) {
                    Text("Remove", color = WarmRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLink = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SpotifyEmbedPreviewCard(
    link: SpotifyLinkEntity,
    onOpenExternal: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var embedFailed by remember(link.id) { mutableStateOf(false) }
    var webViewRef by remember(link.id) { mutableStateOf<WebView?>(null) }

    DisposableEffect(link.id) {
        onDispose {
            runCatching {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
            }
            webViewRef = null
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.2.dp, EmeraldBright.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spotify_embed_player_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spotify Preview • ${link.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("spotify_embed_open_app_button")
                ) {
                    Text(stringResource(id = R.string.spotify_open_in_spotify), color = EmeraldBright)
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("spotify_embed_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Spotify player", tint = palette.textSecondary)
                }
            }

            if (embedFailed) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmRose.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, WarmRose.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Embedded Spotify preview could not load offline or without web access.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenExternal) {
                            Text("Open App", color = ElectricCyan)
                        }
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewRef = this
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    if (url.startsWith("https://open.spotify.com/embed/")) {
                                        return false
                                    }
                                    if (SpotifyLinkHelper.isAllowedSpotifyWebUrl(url)) {
                                        onOpenExternal()
                                        return true
                                    }
                                    return true
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        embedFailed = true
                                    }
                                }
                            }
                            loadUrl(link.embedUrl)
                        }
                    },
                    update = { view ->
                        if (view.url != link.embedUrl) {
                            embedFailed = false
                            view.loadUrl(link.embedUrl)
                        }
                    }
                )
            }

            Text(
                text = "Tap play inside the Spotify card, or open in the Spotify app for full logged-in playback.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
    }
}
