package com.example.ui.screens.child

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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MyWorldCardEntity
import com.example.data.model.AccentPreset
import com.example.data.model.AppLanguage
import com.example.data.model.CardIconKey
import com.example.data.model.MyWorldCategory
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.TalkMateUiState
import java.io.File

@Composable
fun MyWorldScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onWorldCardTapped: (MyWorldCardEntity) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    val sensory = LocalSensoryConfig.current
    val gridSpacing = sensory.symbolSpacingPreset.gridSpacingDp
    val sizePreset = sensory.symbolSizePreset
    var selectedCategory by remember { mutableStateOf<MyWorldCategory?>(null) }

    val cards = uiState.myWorldCards
    val filteredCards = remember(cards, selectedCategory) {
        if (selectedCategory == null) cards
        else cards.filter { it.categoryKey == selectedCategory!!.key }
    }

    ChildModeScaffold(
        title = TalkMateCatalog.moduleWorld.get(language),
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
                    .testTag("my_world_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(gridSpacing)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val selected = selectedCategory == null
                            val (allCatHolder, wrappedAllCatClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = SunnyAmber,
                                endColor = RadiantPink,
                                onClick = { selectedCategory = null }
                            )
                            Surface(
                                onClick = wrappedAllCatClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SunnyAmber.copy(alpha = 0.25f) else palette.surfaceCard,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) SunnyAmber else palette.borderSubtle
                                ),
                                shadowElevation = if (selected) 8.dp else 2.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(allCatHolder)
                                    .testTag("world_cat_all")
                            ) {
                                Text(
                                    text = "All (${cards.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }

                        items(MyWorldCategory.entries) { cat ->
                            val selected = selectedCategory == cat
                            val (catHolder, wrappedCatClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = cat.accentColor,
                                endColor = SunnyAmber,
                                onClick = { selectedCategory = cat }
                            )
                            Surface(
                                onClick = wrappedCatClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) cat.accentColor.copy(alpha = 0.25f) else palette.surfaceCard,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) cat.accentColor else palette.borderSubtle
                                ),
                                shadowElevation = if (selected) 8.dp else 2.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(catHolder)
                                    .testTag("world_cat_${cat.key.lowercase()}")
                            ) {
                                Text(
                                    text = cat.label.get(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                if (filteredCards.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("my_world_empty_state"),
                            accentStart = SunnyAmber,
                            accentEnd = RadiantPink,
                            cornerRadius = 26.dp,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_my_world_empty),
                                    contentDescription = stringResource(id = R.string.cd_my_world_empty),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(175.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )

                                Text(
                                    text = if (selectedCategory == null) {
                                        "Add Family & Favourite Photos"
                                    } else {
                                        "No ${selectedCategory!!.label.get(language)} photos yet"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "Upload personal photos in Parent Mode for instant talking cards.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )

                                GradientActionButton(
                                    text = "Add Photos in Parent Mode",
                                    icon = Icons.Rounded.AddPhotoAlternate,
                                    onClick = onOpenParentMode,
                                    gradientColors = listOf(SunnyAmber, RadiantPink),
                                    cornerRadius = 999.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("world_open_parent_upload_button")
                                )
                            }
                        }
                    }
                } else {
                    val rows = filteredCards.chunked(columns)
                    items(rows) { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                        ) {
                            rowCards.forEach { card ->
                                val category = MyWorldCategory.fromKey(card.categoryKey)
                                val preset = AccentPreset.fromKey(card.accentPresetKey)
                                val isSelected = uiState.session.selectedCardId == "world_${card.id}"
                                val photoFile = card.photoPath?.let { File(it) }?.takeIf { it.exists() }

                                GlassCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(sizePreset.cardHeightDp + 60.dp)
                                        .testTag("my_world_card_${card.id}"),
                                    accentStart = preset.startColor,
                                    accentEnd = preset.endColor,
                                    cornerRadius = 24.dp,
                                    isHighlighted = isSelected,
                                    hapticKind = HapticEventKind.SYMBOL,
                                    isSymbol = true,
                                    onClick = { onWorldCardTapped(card) },
                                    contentPadding = PaddingValues(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(126.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            preset.startColor.copy(alpha = 0.25f),
                                                            palette.surfaceCardElevated
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (photoFile != null) {
                                                AsyncImage(
                                                    model = photoFile,
                                                    contentDescription = card.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                TalkMateIconBadge(
                                                    iconKey = CardIconKey.fromKey(card.iconKey),
                                                    startColor = preset.startColor,
                                                    endColor = preset.endColor,
                                                    size = 64.dp,
                                                    iconSize = 32.dp
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.surfaceCard.copy(alpha = 0.88f),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = category.label.get(language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = category.accentColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.surfaceCard.copy(alpha = 0.88f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = "Speak card",
                                                    tint = palette.accentPrimary,
                                                    modifier = Modifier
                                                        .padding(5.dp)
                                                        .size(16.dp)
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = card.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = card.localizedSpoken(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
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
