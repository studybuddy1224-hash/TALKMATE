package com.example.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CommunicationCardItem
import com.example.data.model.CommunicationContext
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.ContextSwitchRow
import com.example.ui.components.GlassCard
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SoftViolet
import com.example.ui.viewmodel.TalkMateUiState

private enum class NeedsFilter(val label: String) {
    ALL("All"),
    CORE("Core Needs"),
    CONTEXT("Context Board"),
    CUSTOM("Custom")
}

@Composable
fun MyNeedsScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectContext: (CommunicationContext) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onCardTapped: (CommunicationCardItem) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    val sensory = LocalSensoryConfig.current
    val gridSpacing = sensory.symbolSpacingPreset.gridSpacingDp
    var selectedFilter by remember { mutableStateOf(NeedsFilter.ALL) }

    val coreCards = TalkMateCatalog.coreNeedsCards
    val contextCards = uiState.contextBoardCards(uiState.activeContext)
    val customCards = uiState.customNeedsCards()

    val displayedCards = remember(selectedFilter, contextCards, customCards) {
        when (selectedFilter) {
            NeedsFilter.ALL -> coreCards + contextCards + customCards
            NeedsFilter.CORE -> coreCards
            NeedsFilter.CONTEXT -> contextCards
            NeedsFilter.CUSTOM -> customCards
        }
    }

    ChildModeScaffold(
        title = TalkMateCatalog.moduleNeeds.get(language),
        uiState = uiState,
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val columns = if (maxWidth >= 660.dp) 3 else 2

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("my_needs_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(gridSpacing)
            ) {
                item {
                    ContextSwitchRow(
                        activeContext = uiState.activeContext,
                        language = language,
                        onSelectContext = onSelectContext
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NeedsFilter.entries) { filter ->
                            val selected = filter == selectedFilter
                            val labelText = when (filter) {
                                NeedsFilter.CONTEXT -> "${uiState.activeContext.label.get(language)} Board"
                                NeedsFilter.CUSTOM -> "Custom (${customCards.size})"
                                else -> filter.label
                            }
                            val (filterHolder, wrappedFilterClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = palette.accentPrimary,
                                endColor = SoftViolet,
                                onClick = { selectedFilter = filter }
                            )
                            Surface(
                                onClick = wrappedFilterClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard.copy(alpha = 0.88f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) palette.accentPrimary else palette.borderSubtle
                                ),
                                shadowElevation = if (selected) 8.dp else 2.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(filterHolder)
                                    .testTag("needs_filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = labelText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                if (displayedCards.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentStart = SoftViolet,
                            accentEnd = palette.accentPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "No custom need cards yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Parents can add personalized need cards anytime in Parent Mode → Symbols & My World.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    val rows = displayedCards.chunked(columns)
                    items(rows) { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                        ) {
                            rowCards.forEach { card ->
                                NeedCommunicationCard(
                                    card = card,
                                    language = language,
                                    showEnglishSubtitle = uiState.settings.showEnglishSubtitle,
                                    isSelected = uiState.session.selectedCardId == card.id,
                                    onClick = { onCardTapped(card) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowCards.size < columns) {
                                repeat(columns - rowCards.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun NeedCommunicationCard(
    card: CommunicationCardItem,
    language: AppLanguage,
    showEnglishSubtitle: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    val sizePreset = LocalSensoryConfig.current.symbolSizePreset
    GlassCard(
        modifier = modifier
            .height(sizePreset.cardHeightDp)
            .testTag("need_card_${card.id}"),
        accentStart = card.startColor,
        accentEnd = card.endColor,
        cornerRadius = 26.dp,
        isHighlighted = isSelected,
        hapticKind = HapticEventKind.SYMBOL,
        isSymbol = true,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (card.context != null) {
                    Text(
                        text = card.context.label.get(language).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = card.startColor
                    )
                } else if (card.isCustom) {
                    Text(
                        text = "CUSTOM",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftViolet
                    )
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Tap to speak",
                    tint = if (isSelected) palette.textPrimary else card.startColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }

            TalkMateIconBadge(
                iconKey = card.iconKey,
                startColor = card.startColor,
                endColor = card.endColor,
                size = sizePreset.badgeSizeDp,
                iconSize = sizePreset.iconSizeDp
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.label.get(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (language != AppLanguage.ENGLISH && showEnglishSubtitle) {
                    Text(
                        text = card.label.en,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
