package com.example.ui.screens.child

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChangeAlertEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.CommunicationCardItem
import com.example.data.model.CommunicationContext
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.ChangeAlertBanner
import com.example.ui.components.ContextSwitchRow
import com.example.ui.components.GlassCard
import com.example.ui.components.TalkMateBreathingHalo
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberFloatingPressScale
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

private data class DashboardTileSpec(
    val id: String,
    val title: String,
    val subTitle: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun ChildDashboardScreen(
    uiState: TalkMateUiState,
    onBackToWelcome: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectContext: (CommunicationContext) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onTalkyTapped: () -> Unit,
    onOpenNeeds: () -> Unit,
    onOpenFeelings: () -> Unit,
    onOpenSentenceBuilder: () -> Unit,
    onOpenDailyRoutine: () -> Unit,
    onOpenNeedHelp: () -> Unit,
    onOpenMyWorld: () -> Unit,
    onOpenMusicCentre: () -> Unit = {},
    onOpenGames: () -> Unit = {},
    onOpenCategory: (ChildSymbolCategory) -> Unit,
    onContextCardTapped: (CommunicationCardItem) -> Unit,
    onRecentCardTapped: (CommunicationCardItem) -> Unit = onContextCardTapped,
    onInspectChangeAlert: (ChangeAlertEntity) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    val sensory = LocalSensoryConfig.current
    val gridSpacing = sensory.symbolSpacingPreset.gridSpacingDp
    val tileHeight = sensory.symbolSizePreset.cardHeightDp
    val activeContext = uiState.activeContext
    val contextCards = uiState.contextBoardCards(activeContext)
    val recentCards = remember(
        uiState.settings.recentSymbolIdsCsv,
        uiState.customVocab
    ) { uiState.resolvedRecentlyUsedCards() }

    val tiles = listOf(
        DashboardTileSpec(
            id = "needs",
            title = TalkMateCatalog.moduleNeeds.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "MY NEEDS" else "Food, water, play & more",
            icon = Icons.Rounded.Restaurant,
            startColor = ElectricCyan,
            endColor = ElectricBlue,
            testTag = "dashboard_card_needs",
            onClick = onOpenNeeds
        ),
        DashboardTileSpec(
            id = "feelings",
            title = TalkMateCatalog.moduleFeelings.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "MY FEELINGS" else "Share how you feel",
            icon = Icons.Rounded.Favorite,
            startColor = RadiantPink,
            endColor = VividMagenta,
            testTag = "dashboard_card_feelings",
            onClick = onOpenFeelings
        ),
        DashboardTileSpec(
            id = "sentence",
            title = TalkMateCatalog.moduleSentence.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "BUILD MY SENTENCE" else "Combine words to speak",
            icon = Icons.AutoMirrored.Rounded.Chat,
            startColor = SoftViolet,
            endColor = RoyalViolet,
            testTag = "dashboard_card_sentence",
            onClick = onOpenSentenceBuilder
        ),
        DashboardTileSpec(
            id = "routine",
            title = TalkMateCatalog.moduleRoutine.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "MY DAILY ROUTINE" else "${uiState.routines.count { it.isCompleted }}/${uiState.routines.size} done today",
            icon = Icons.Rounded.CalendarMonth,
            startColor = MintTeal,
            endColor = EmeraldSuccess,
            testTag = "dashboard_card_routine",
            onClick = onOpenDailyRoutine
        ),
        DashboardTileSpec(
            id = "help",
            title = TalkMateCatalog.moduleHelp.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "I NEED HELP" else "Quick support & quiet place",
            icon = Icons.Rounded.HealthAndSafety,
            startColor = SoftCoral,
            endColor = WarmRose,
            testTag = "dashboard_card_help",
            onClick = onOpenNeedHelp
        ),
        DashboardTileSpec(
            id = "world",
            title = TalkMateCatalog.moduleWorld.get(language),
            subTitle = if (language != AppLanguage.ENGLISH) "MY WORLD" else "${uiState.myWorldCards.size} personal photo cards",
            icon = Icons.Rounded.PhotoLibrary,
            startColor = SunnyAmber,
            endColor = RadiantPink,
            testTag = "dashboard_card_world",
            onClick = onOpenMyWorld
        )
    ) + (if (uiState.settings.childGamesEnabled) {
        listOf(
            DashboardTileSpec(
                id = "games",
                title = stringResource(id = R.string.dashboard_games),
                subTitle = if (language != AppLanguage.ENGLISH) "GAMES" else "Calm, joyful Poki games",
                icon = Icons.Rounded.SportsEsports,
                startColor = SunnyAmber,
                endColor = ElectricCyan,
                testTag = "child_open_games",
                onClick = onOpenGames
            )
        )
    } else emptyList()) + (if (uiState.settings.childMusicEnabled) {
        listOf(
            DashboardTileSpec(
                id = "music",
                title = stringResource(id = R.string.dashboard_music),
                subTitle = if (uiState.musicPlayerState.isPlaying) {
                    "Playing: ${uiState.musicPlayerState.currentTrack?.title ?: "Calm Audio"}"
                } else "Calm soundscapes & Spotify",
                icon = Icons.Rounded.MusicNote,
                startColor = ElectricCyan,
                endColor = RoyalViolet,
                testTag = "child_open_music_centre",
                onClick = onOpenMusicCentre
            )
        )
    } else emptyList())

    ChildModeScaffold(
        title = "TALKMATE",
        uiState = uiState,
        isDashboard = true,
        onBack = onBackToWelcome,
        onOpenParentMode = onOpenParentMode,
        onTriggerSos = onTriggerSos,
        onSelectLanguage = onSelectLanguage,
        onQuickResponse = onQuickResponse,
        onRepeatMessage = onRepeatMessage,
        onClearMessage = onClearMessage,
        onDismissChangeAlert = onDismissChangeAlert,
        onSpeakChangeAlert = onSpeakChangeAlert
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val columns = if (maxWidth >= 660.dp) 3 else 2

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("child_dashboard_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(gridSpacing)
            ) {
                // Friendly Floating Talky Greeting Header
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_talky_banner"),
                        accentStart = ElectricCyan,
                        accentEnd = RadiantPink,
                        cornerRadius = 26.dp,
                        isHighlighted = uiState.ttsStatus.isSpeaking,
                        onClick = onTalkyTapped,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TalkMateBreathingHalo(
                                isActive = true,
                                accentColor = ElectricCyan,
                                size = 66.dp
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_talky_mascot),
                                    contentDescription = stringResource(id = R.string.cd_talky_mascot),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            Brush.linearGradient(listOf(ElectricCyan, RadiantPink)),
                                            CircleShape
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val displayName = uiState.profile.nickname.ifBlank { uiState.profile.name }
                                Text(
                                    text = "Hi, $displayName!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Tap a symbol card to speak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = palette.accentPrimary.copy(alpha = 0.16f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.45f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Talky speaks",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Active Routine Change Alerts
                if (uiState.activeChangeAlerts.isNotEmpty()) {
                    items(uiState.activeChangeAlerts, key = { "alert_${it.id}" }) { alert ->
                        ChangeAlertBanner(
                            alert = alert,
                            onClick = { onInspectChangeAlert(alert) }
                        )
                    }
                }

                // Recently Used Symbols Quick Strip
                if (recentCards.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "RECENTLY USED",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentPrimary
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(gridSpacing),
                                modifier = Modifier.testTag("recently_used_symbols_row")
                            ) {
                                items(recentCards, key = { "recent_${it.id}" }) { card ->
                                    GlassCard(
                                        modifier = Modifier
                                            .width(148.dp)
                                            .testTag("recent_symbol_card_${card.id}"),
                                        accentStart = card.startColor,
                                        accentEnd = card.endColor,
                                        cornerRadius = 20.dp,
                                        isHighlighted = uiState.session.selectedCardId == card.id ||
                                            uiState.session.selectedFeeling?.id == card.id,
                                        hapticKind = HapticEventKind.SYMBOL,
                                        isSymbol = true,
                                        onClick = { onRecentCardTapped(card) },
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TalkMateIconBadge(
                                                iconKey = card.iconKey,
                                                startColor = card.startColor,
                                                endColor = card.endColor,
                                                size = 40.dp,
                                                iconSize = 20.dp
                                            )
                                            Text(
                                                text = card.label.get(language),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // All 9 Child Navigation Categories (Communication Dashboard + 8 Symbol Categories)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CATEGORIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.accentPrimary.copy(alpha = 0.22f),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, palette.accentPrimary),
                                    modifier = Modifier.testTag("cat_pill_dashboard")
                                ) {
                                    Text(
                                        text = "Dashboard",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                            items(ChildSymbolCategory.entries) { cat ->
                                GlassCard(
                                    modifier = Modifier.testTag("cat_pill_${cat.key.lowercase()}"),
                                    accentStart = cat.startColor,
                                    accentEnd = cat.endColor,
                                    cornerRadius = 999.dp,
                                    hapticKind = HapticEventKind.NAVIGATION,
                                    onClick = {
                                        when (cat) {
                                            ChildSymbolCategory.FEELINGS -> onOpenFeelings()
                                            ChildSymbolCategory.NEEDS_WANTS -> onOpenNeeds()
                                            else -> onOpenCategory(cat)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TalkMateIconBadge(
                                            iconKey = cat.iconKey,
                                            startColor = cat.startColor,
                                            endColor = cat.endColor,
                                            size = 26.dp,
                                            iconSize = 15.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = cat.title.get(language),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Context Switch Bar (Home / School / Hospital / Travel)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "WHERE AM I? (CONTEXT SWITCH)",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary
                        )
                        ContextSwitchRow(
                            activeContext = activeContext,
                            language = language,
                            onSelectContext = onSelectContext
                        )
                    }
                }

                // Six Large Interactive Dashboard Cards (2 or 3 columns adaptive)
                val rows = tiles.chunked(columns)
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                    ) {
                        rowItems.forEach { spec ->
                            DashboardModuleCard(
                                spec = spec,
                                cardHeight = tileHeight,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size < columns) {
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // High-Access SOS Safety Card when enabled for Child Mode
                if (uiState.settings.sosEnabledInChildMode) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_sos_card"),
                            accentStart = WarmRose,
                            accentEnd = SoftCoral,
                            cornerRadius = 22.dp,
                            isHighlighted = true,
                            hapticKind = HapticEventKind.ALERT,
                            onClick = onTriggerSos,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(WarmRose, SoftCoral))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = "SOS Emergency Help",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "SOS Emergency Help",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WarmRose
                                    )
                                    Text(
                                        text = "Alert trusted caregiver (${uiState.settings.sosCountdownSeconds}s safe countdown)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Context Quick Board Strip
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeContext.label.get(language).uppercase()} QUICK BOARD",
                                style = MaterialTheme.typography.labelMedium,
                                color = activeContext.startColor
                            )
                            if (activeContext == CommunicationContext.SCHOOL) {
                                Text(
                                    text = "School Connect Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accentSecondary
                                )
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(contextCards, key = { it.id }) { card ->
                                GlassCard(
                                    modifier = Modifier
                                        .width(168.dp)
                                        .testTag("quick_context_card_${card.id}"),
                                    accentStart = card.startColor,
                                    accentEnd = card.endColor,
                                    cornerRadius = 20.dp,
                                    isHighlighted = uiState.session.selectedCardId == card.id,
                                    hapticKind = HapticEventKind.SYMBOL,
                                    isSymbol = true,
                                    onClick = { onContextCardTapped(card) },
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TalkMateIconBadge(
                                            iconKey = card.iconKey,
                                            startColor = card.startColor,
                                            endColor = card.endColor,
                                            size = 44.dp,
                                            iconSize = 22.dp
                                        )
                                        Text(
                                            text = card.label.get(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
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

@Composable
private fun DashboardModuleCard(
    spec: DashboardTileSpec,
    modifier: Modifier = Modifier,
    cardHeight: androidx.compose.ui.unit.Dp = 156.dp
) {
    val palette = LocalTalkMatePalette.current
    val shape = RoundedCornerShape(28.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(interactionSource = interactionSource, pressedScale = 0.96f)
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.NAVIGATION,
        startColor = spec.startColor,
        endColor = spec.endColor,
        onClick = spec.onClick
    )
    val cardBg = if (palette.isDark) {
        Brush.linearGradient(
            colors = listOf(
                spec.startColor.copy(alpha = 0.30f),
                spec.endColor.copy(alpha = 0.16f),
                palette.surfaceCardElevated
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White,
                spec.startColor.copy(alpha = 0.15f)
            )
        )
    }

    Box(
        modifier = modifier
            .height(cardHeight)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (palette.isDark) 14.dp else 6.dp,
                shape = shape,
                ambientColor = spec.startColor.copy(alpha = 0.45f),
                spotColor = spec.endColor.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(cardBg)
            .border(
                width = if (palette.highContrast) 2.2.dp else 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.38f else 0.9f),
                        spec.startColor.copy(alpha = 0.85f),
                        spec.endColor.copy(alpha = 0.65f)
                    )
                ),
                shape = shape
            )
            .trackRootTapCoordinates(tapHolder)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = spec.startColor),
                onClick = wrappedOnClick
            )
            .padding(16.dp)
            .testTag(spec.testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(10.dp, CircleShape, ambientColor = spec.startColor, spotColor = spec.endColor)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(spec.startColor, spec.endColor)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.50f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = spec.subTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
