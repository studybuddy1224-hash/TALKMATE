package com.example.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteSentenceEntity
import com.example.data.model.AppLanguage
import com.example.data.model.SentenceCategory
import com.example.data.model.SentenceWordItem
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceBuilderScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onAppendWord: (SentenceWordItem) -> Unit,
    onRemoveLastWord: () -> Unit,
    onClearSentence: () -> Unit,
    onSpeakSentence: () -> Unit,
    onSaveFavorite: () -> Unit,
    onSpeakFavorite: (FavoriteSentenceEntity) -> Unit,
    onDeleteFavorite: (Int) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    var activeCategory by remember { mutableStateOf(SentenceCategory.PEOPLE) }
    val allWords = remember(uiState.customVocab) { uiState.allSentenceWords() }
    val categoryWords = remember(activeCategory, allWords) {
        allWords.filter { it.category == activeCategory }
    }
    val tokens = uiState.session.sentenceTokens
    val sentencePreview = tokens.joinToString(" ") { it.word.get(language) }

    ChildModeScaffold(
        title = TalkMateCatalog.moduleSentence.get(language),
        uiState = uiState,
        showMessageStrip = false,
        onBack = onBack,
        onOpenParentMode = onOpenParentMode,
        onTriggerSos = onTriggerSos,
        onSelectLanguage = onSelectLanguage,
        onQuickResponse = onQuickResponse,
        onRepeatMessage = onSpeakSentence,
        onClearMessage = onClearSentence,
        onDismissChangeAlert = onDismissChangeAlert,
        onSpeakChangeAlert = onSpeakChangeAlert
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val columns = if (maxWidth >= 660.dp) 4 else 3

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("sentence_builder_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("constructed_sentence_stage"),
                        accentStart = ElectricCyan,
                        accentEnd = RadiantPink,
                        cornerRadius = 24.dp,
                        isHighlighted = tokens.isNotEmpty(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (tokens.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Tap words below to build your sentence",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Example: I + WANT + WATER",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.accentPrimary
                                    )
                                }
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    tokens.forEachIndexed { idx, token ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = token.category.accentColor.copy(alpha = 0.2f),
                                            border = BorderStroke(1.2.dp, token.category.accentColor)
                                        ) {
                                            Text(
                                                text = token.word.get(language),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.textPrimary,
                                                modifier = Modifier
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                                    .testTag("sentence_token_$idx")
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.surfaceCardElevated,
                                    border = BorderStroke(1.dp, palette.borderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = sentencePreview,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        modifier = Modifier
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("constructed_sentence_text")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GradientActionButton(
                                    text = "Speak",
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    onClick = onSpeakSentence,
                                    enabled = tokens.isNotEmpty(),
                                    gradientColors = listOf(ElectricCyan, ElectricBlue, RoyalViolet),
                                    cornerRadius = 999.dp,
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("sentence_speak_button")
                                )

                                val (backspaceHolder, wrappedBackspaceClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = SoftViolet,
                                    endColor = ElectricBlue,
                                    onClick = onRemoveLastWord
                                )
                                Surface(
                                    onClick = wrappedBackspaceClick,
                                    enabled = tokens.isNotEmpty(),
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.surfaceCardElevated,
                                    border = BorderStroke(1.2.dp, SoftViolet.copy(alpha = 0.55f)),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .then(if (tokens.isNotEmpty()) Modifier.trackRootTapCoordinates(backspaceHolder) else Modifier)
                                        .testTag("sentence_backspace_button")
                                ) {
                                    Box(
                                        modifier = Modifier.size(50.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Remove last word",
                                            tint = if (tokens.isNotEmpty()) SoftViolet else palette.textSecondary.copy(alpha = 0.4f)
                                        )
                                    }
                                }

                                val (clearHolder, wrappedClearClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = WarmRose,
                                    endColor = RadiantPink,
                                    onClick = onClearSentence
                                )
                                Surface(
                                    onClick = wrappedClearClick,
                                    enabled = tokens.isNotEmpty(),
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.surfaceCardElevated,
                                    border = BorderStroke(1.2.dp, WarmRose.copy(alpha = 0.55f)),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .then(if (tokens.isNotEmpty()) Modifier.trackRootTapCoordinates(clearHolder) else Modifier)
                                        .testTag("sentence_clear_button")
                                ) {
                                    Box(
                                        modifier = Modifier.size(50.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteSweep,
                                            contentDescription = "Clear sentence",
                                            tint = if (tokens.isNotEmpty()) WarmRose else palette.textSecondary.copy(alpha = 0.4f)
                                        )
                                    }
                                }

                                val (saveHolder, wrappedSaveClick) = rememberTalkMateTapAction(
                                    kind = HapticEventKind.BUTTON,
                                    startColor = SunnyAmber,
                                    endColor = ElectricCyan,
                                    onClick = onSaveFavorite
                                )
                                Surface(
                                    onClick = wrappedSaveClick,
                                    enabled = tokens.isNotEmpty(),
                                    shape = RoundedCornerShape(999.dp),
                                    color = SunnyAmber.copy(alpha = if (tokens.isNotEmpty()) 0.22f else 0.08f),
                                    border = BorderStroke(1.2.dp, SunnyAmber.copy(alpha = if (tokens.isNotEmpty()) 0.8f else 0.25f)),
                                    shadowElevation = if (tokens.isNotEmpty()) 8.dp else 0.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .then(if (tokens.isNotEmpty()) Modifier.trackRootTapCoordinates(saveHolder) else Modifier)
                                        .testTag("sentence_save_favorite_button")
                                ) {
                                    Box(
                                        modifier = Modifier.size(50.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BookmarkAdd,
                                            contentDescription = "Save favourite sentence",
                                            tint = if (tokens.isNotEmpty()) SunnyAmber else palette.textSecondary.copy(alpha = 0.4f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.favoriteSentences.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FAVOURITE SENTENCES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SunnyAmber
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.favoriteSentences, key = { it.id }) { fav ->
                                    val (favHolder, wrappedFavClick) = rememberTalkMateTapAction(
                                        kind = HapticEventKind.SYMBOL,
                                        startColor = SunnyAmber,
                                        endColor = ElectricCyan,
                                        isSymbol = true,
                                        onClick = { onSpeakFavorite(fav) }
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = palette.surfaceCard,
                                        border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.55f)),
                                        modifier = Modifier.testTag("favorite_sentence_${fav.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .trackRootTapCoordinates(favHolder)
                                                .clickable(onClick = wrappedFavClick)
                                                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Speak favourite",
                                                tint = SunnyAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = fav.sentenceText,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.textPrimary
                                            )
                                            IconButton(
                                                onClick = { onDeleteFavorite(fav.id) },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove favourite",
                                                    tint = palette.textSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SentenceCategory.entries) { cat ->
                            val selected = cat == activeCategory
                            val shape = RoundedCornerShape(999.dp)
                            val (tabHolder, wrappedTabClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = cat.accentColor,
                                endColor = SoftViolet,
                                onClick = { activeCategory = cat }
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(shape)
                                    .background(
                                        if (selected) Brush.horizontalGradient(
                                            listOf(cat.accentColor, cat.accentColor.copy(alpha = 0.8f))
                                        ) else Brush.horizontalGradient(
                                            listOf(palette.surfaceCard, palette.surfaceCardElevated)
                                        )
                                    )
                                    .border(
                                        width = if (selected) 1.6.dp else 1.dp,
                                        color = if (selected) Color.White.copy(alpha = 0.85f) else cat.accentColor.copy(alpha = 0.45f),
                                        shape = shape
                                    )
                                    .trackRootTapCoordinates(tabHolder)
                                    .clickable(onClick = wrappedTabClick)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("sentence_tab_${cat.key.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.label.get(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }
                }

                val rows = categoryWords.chunked(columns)
                items(rows) { rowWords ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowWords.forEach { wordItem ->
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(114.dp)
                                    .testTag("word_tile_${wordItem.id}"),
                                accentStart = wordItem.category.accentColor,
                                accentEnd = RoyalViolet,
                                cornerRadius = 20.dp,
                                hapticKind = HapticEventKind.SYMBOL,
                                isSymbol = true,
                                onClick = { onAppendWord(wordItem) },
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    TalkMateIconBadge(
                                        iconKey = wordItem.iconKey,
                                        startColor = wordItem.category.accentColor,
                                        endColor = RoyalViolet,
                                        size = 44.dp,
                                        iconSize = 22.dp
                                    )
                                    Text(
                                        text = wordItem.word.get(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (rowWords.size < columns) {
                            repeat(columns - rowWords.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }
}
