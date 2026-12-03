package com.example.ui.screens.games

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.PokiGameCatalog
import com.example.data.model.PokiGameCategory
import com.example.data.model.PokiGameItem
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateFloatingLevitation
import com.example.ui.components.TalkMateStaggeredEntrance
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.screens.child.ChildModeScaffold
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
fun GamesScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit,
    onToggleFavoriteGame: (String) -> Unit,
    onShowFeedback: (String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryKey by rememberSaveable { mutableStateOf(PokiGameCategory.ALL.key) }
    var activeGameTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var activeGameUrl by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedCategory = PokiGameCategory.entries.firstOrNull { it.key == selectedCategoryKey }
        ?: PokiGameCategory.ALL
    val favoriteIds = remember(uiState.settings.favoriteGameIdsCsv) {
        uiState.favoriteGameIds()
    }
    val filteredGames = remember(searchQuery, selectedCategory, favoriteIds) {
        PokiGameCatalog.filterGames(
            query = searchQuery,
            category = selectedCategory,
            favoriteIds = favoriteIds
        )
    }

    ChildModeScaffold(
        title = stringResource(id = R.string.games_title),
        uiState = uiState,
        isDashboard = false,
        showMessageStrip = false,
        onBack = onBack,
        onOpenParentMode = onOpenParentMode,
        onTriggerSos = onTriggerSos,
        onSelectLanguage = onSelectLanguage,
        onQuickResponse = onQuickResponse,
        onRepeatMessage = onRepeatMessage,
        onClearMessage = onClearMessage,
        onDismissChangeAlert = onDismissChangeAlert,
        onSpeakChangeAlert = onSpeakChangeAlert
    ) { innerPadding ->
        if (!uiState.settings.childGamesEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .testTag("games_disabled_notice"),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = SoftViolet,
                    accentEnd = ElectricCyan,
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SoftViolet, RadiantPink))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = stringResource(id = R.string.games_disabled_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(id = R.string.games_disabled_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        GradientActionButton(
                            text = stringResource(id = R.string.games_back_to_talkmate),
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            cornerRadius = 999.dp,
                            onClick = onBack,
                            gradientColors = listOf(ElectricCyan, RoyalViolet),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("games_locked_back_button")
                        )
                    }
                }
            }
            return@ChildModeScaffold
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("games_screen")
        ) {
            val columns = when {
                maxWidth >= 840.dp -> 3
                maxWidth >= 560.dp -> 2
                else -> 1
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("games_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Futuristic Games Hero Card + Direct Poki Portal
                item {
                    TalkMateStaggeredEntrance(index = 0) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentStart = ElectricCyan,
                            accentEnd = RadiantPink,
                            cornerRadius = 26.dp,
                            isHighlighted = true,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TalkMateFloatingLevitation(amplitudeDp = 4f) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Brush.linearGradient(listOf(ElectricCyan, RoyalViolet))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = "Poki Games",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Play Time on Poki",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(id = R.string.games_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GradientActionButton(
                                    text = "Browse All Poki",
                                    icon = Icons.Rounded.Games,
                                    cornerRadius = 999.dp,
                                    onClick = {
                                        activeGameTitle = "Poki Kids"
                                        activeGameUrl = PokiGameCatalog.POKI_KIDS_URL
                                    },
                                    gradientColors = listOf(ElectricCyan, ElectricBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("games_browse_poki_button")
                                )
                                val (browserHolder, wrappedBrowser) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = SoftViolet,
                                    endColor = ElectricCyan,
                                    onClick = {
                                        openExternalHttpsUrl(
                                            context = context,
                                            url = PokiGameCatalog.POKI_HOME_URL,
                                            onError = onShowFeedback
                                        )
                                    }
                                )
                                OutlinedButton(
                                    onClick = wrappedBrowser,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(browserHolder)
                                        .testTag("games_open_poki_external_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = stringResource(id = R.string.games_open_in_browser),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Browser")
                                }
                            }
                        }
                    }
                }

                // Search Bar & Category Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            label = { Text("Search games by name or mood") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("games_search_input")
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("games_category_row")
                        ) {
                            items(PokiGameCategory.entries, key = { it.key }) { cat ->
                                val selected = selectedCategory == cat
                                val (catHolder, wrappedCat) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.NAVIGATION,
                                    startColor = ElectricCyan,
                                    endColor = SoftViolet,
                                    onClick = { selectedCategoryKey = cat.key }
                                )
                                Surface(
                                    onClick = wrappedCat,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) ElectricCyan.copy(alpha = 0.24f) else palette.surfaceCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) ElectricCyan else palette.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .trackRootTapCoordinates(catHolder)
                                        .testTag("games_cat_${cat.key.lowercase()}")
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredGames.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("games_empty_state"),
                            accentStart = SoftViolet,
                            accentEnd = ElectricBlue,
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (selectedCategory == PokiGameCategory.FAVORITES) {
                                        "No favourite games yet"
                                    } else {
                                        "No games matched \"$searchQuery\""
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = if (selectedCategory == PokiGameCategory.FAVORITES) {
                                        "Tap the heart icon on any game card to save favourites here."
                                    } else {
                                        "Try clearing your search or switching back to All games."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    val rows = filteredGames.chunked(columns)
                    items(rows.size) { rowIdx ->
                        val rowGames = rows[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowGames.forEachIndexed { colIdx, game ->
                                val isFavorite = game.id in favoriteIds
                                TalkMateStaggeredEntrance(
                                    index = rowIdx * columns + colIdx + 1,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PokiGameCard(
                                        game = game,
                                        isFavorite = isFavorite,
                                        onPlay = {
                                            activeGameTitle = game.title
                                            activeGameUrl = game.pokiUrl
                                        },
                                        onToggleFavorite = {
                                            haptics.performToggle()
                                            onToggleFavoriteGame(game.id)
                                        }
                                    )
                                }
                            }
                            if (columns > rowGames.size) {
                                repeat(columns - rowGames.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    activeGameUrl?.let { targetUrl ->
        SafePokiPlayerDialog(
            gameTitle = activeGameTitle ?: "Poki Game",
            initialUrl = targetUrl,
            onBlockedRedirect = {
                onShowFeedback("Kept inside verified Poki games.")
            },
            onOpenExternalBrowser = { currentUrl ->
                openExternalHttpsUrl(
                    context = context,
                    url = currentUrl,
                    onError = onShowFeedback
                )
            },
            onClose = {
                activeGameUrl = null
                activeGameTitle = null
            }
        )
    }
}

@Composable
private fun PokiGameCard(
    game: PokiGameItem,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val accentStart = Color(game.gradientStartHex)
    val accentEnd = Color(game.gradientEndHex)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}"),
        accentStart = accentStart,
        accentEnd = accentEnd,
        cornerRadius = 24.dp,
        isHighlighted = isFavorite,
        onClick = onPlay,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(accentStart, accentEnd))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = gameIconForKey(game.iconKey),
                        contentDescription = game.title,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentStart.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, accentStart.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = game.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentEnd,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val (favHolder, wrappedFav) = rememberTalkMateTapAction(
                    kind = HapticEventKind.BUTTON,
                    startColor = RadiantPink,
                    endColor = SoftViolet,
                    onClick = onToggleFavorite
                )
                IconButton(
                    onClick = wrappedFav,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .trackRootTapCoordinates(favHolder)
                        .testTag("game_fav_${game.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite ${game.title}",
                        tint = if (isFavorite) RadiantPink else palette.textSecondary
                    )
                }
            }

            val (playHolder, wrappedPlay) = rememberTalkMateTapAction(
                kind = HapticEventKind.NAVIGATION,
                startColor = accentStart,
                endColor = accentEnd,
                onClick = onPlay
            )
            Button(
                onClick = wrappedPlay,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentStart,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .trackRootTapCoordinates(playHolder)
                    .testTag("game_play_${game.id}")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${stringResource(id = R.string.games_play)} ${game.title}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SafePokiPlayerDialog(
    gameTitle: String,
    initialUrl: String,
    onBlockedRedirect: () -> Unit,
    onOpenExternalBrowser: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current

    var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    var progress by remember { mutableIntStateOf(15) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var showExitConfirmation by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
            }
            webViewRef = null
        }
    }

    Dialog(
        onDismissRequest = { showExitConfirmation = true },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        BackHandler(enabled = true) {
            showExitConfirmation = true
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bgTop)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("poki_webview_player")
        ) {
            // Safe Floating Header Controls
            Surface(
                color = palette.surfaceBar,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            haptics.performNavigation()
                            showExitConfirmation = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftViolet,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("poki_back_to_talkmate_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.games_back_to_talkmate),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.games_back_to_talkmate),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = gameTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = {
                            haptics.performButton()
                            onOpenExternalBrowser(currentUrl)
                        },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("poki_open_browser_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(id = R.string.games_open_in_browser),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Browser", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    progress = { (progress.coerceIn(5, 100) / 100f) },
                    color = ElectricCyan,
                    trackColor = palette.surfaceCard,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (loadError) {
                Surface(
                    color = WarmRose.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WarmRose.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("poki_webview_error_banner"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This game could not load in-app right now. You can open it directly in your browser.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { onOpenExternalBrowser(currentUrl) }) {
                            Text(
                                text = stringResource(id = R.string.games_open_in_browser),
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewRef = this
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.setSupportZoom(false)
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress < 100
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    loadError = false
                                    isLoading = true
                                    if (!url.isNullOrBlank() && PokiGameCatalog.isAllowedPokiUrl(url)) {
                                        currentUrl = url
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val candidate = request?.url?.toString().orEmpty()
                                    if (PokiGameCatalog.isAllowedPokiUrl(candidate)) {
                                        currentUrl = candidate
                                        return false
                                    }
                                    onBlockedRedirect()
                                    return true
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        loadError = true
                                        isLoading = false
                                    }
                                }
                            }
                            if (PokiGameCatalog.isAllowedPokiUrl(initialUrl)) {
                                loadUrl(initialUrl)
                            } else {
                                loadError = true
                                isLoading = false
                            }
                        }
                    }
                )
            }
        }
    }

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            containerColor = palette.surfaceDialog,
            modifier = Modifier.testTag("poki_exit_confirm_dialog"),
            title = {
                Text(
                    text = "Back to TalkMate?",
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = "Ready to leave $gameTitle and return to your TalkMate board?",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performNavigation()
                        showExitConfirmation = false
                        onClose()
                    },
                    modifier = Modifier.testTag("poki_confirm_exit_button")
                ) {
                    Text(stringResource(id = R.string.games_back_to_talkmate), color = ElectricCyan)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.performButton()
                        showExitConfirmation = false
                    },
                    modifier = Modifier.testTag("poki_stay_in_game_button")
                ) {
                    Text("Keep Playing", color = palette.textSecondary)
                }
            }
        )
    }
}

private fun gameIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "GRID" -> Icons.Rounded.GridView
    "PUZZLE" -> Icons.Rounded.Extension
    "PALETTE" -> Icons.Rounded.Brush
    "ROCKET" -> Icons.Rounded.RocketLaunch
    "BUBBLE" -> Icons.Rounded.BubbleChart
    "WORDS" -> Icons.Rounded.School
    "SPARKLES" -> Icons.Rounded.AutoAwesome
    "MUSIC" -> Icons.Rounded.MusicNote
    "TROPHY" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.SportsEsports
}

internal fun openExternalHttpsUrl(
    context: Context,
    url: String,
    onError: (String) -> Unit
) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError("Could not open link in external browser.")
    }
}
