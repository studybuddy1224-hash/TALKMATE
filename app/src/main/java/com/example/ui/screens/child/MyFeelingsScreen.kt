package com.example.ui.screens.child

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FeelingCardItem
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.EmotionFaceGraphic
import com.example.ui.components.GlassCard
import com.example.ui.components.VisualStatusChip
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun MyFeelingsScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onFeelingSelected: (FeelingCardItem) -> Unit,
    onSpeakFollowUp: (String) -> Unit,
    onOpenNeedHelp: () -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    val sensory = LocalSensoryConfig.current
    val gridSpacing = sensory.symbolSpacingPreset.gridSpacingDp
    val sizePreset = sensory.symbolSizePreset
    val selectedFeeling = uiState.session.selectedFeeling

    ChildModeScaffold(
        title = TalkMateCatalog.moduleFeelings.get(language),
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
            val columns = if (maxWidth >= 600.dp) 3 else 2

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("my_feelings_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(gridSpacing)
            ) {
                item {
                    VisualStatusChip(
                        label = "Tap how you feel • No auto-guessing",
                        color = EmeraldSuccess,
                        icon = Icons.Rounded.VerifiedUser
                    )
                }

                item {
                    AnimatedVisibility(visible = selectedFeeling != null) {
                        selectedFeeling?.let { feeling ->
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("selected_feeling_support_card"),
                                accentStart = feeling.primaryColor,
                                accentEnd = feeling.secondaryColor,
                                isHighlighted = true,
                                cornerRadius = 22.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = feeling.supportiveTip.get(language),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = palette.textPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val (breakHolder, wrappedBreakClick) = rememberTalkMateTapAction(
                                            kind = HapticEventKind.BUTTON,
                                            startColor = palette.accentPrimary,
                                            endColor = ElectricCyan,
                                            onClick = {
                                                val msg = when (language) {
                                                    AppLanguage.ENGLISH -> "I need a short break please."
                                                    AppLanguage.TELUGU -> "నాకు కొద్దిసేపు విరామం కావాలి."
                                                    AppLanguage.HINDI -> "मुझे थोड़ा आराम चाहिए।"
                                                    AppLanguage.KANNADA -> "ನನಗೆ ಸ್ವಲ್ಪ ವಿರಾಮ ಬೇಕು."
                                                    AppLanguage.TAMIL -> "எனக்கு சிறிய ஓய்வு வேண்டும்."
                                                    AppLanguage.MALAYALAM -> "എനിക്ക് കുറച്ച് വിശ്രമം വേണം."
                                                    AppLanguage.SPANISH -> "Necesito un pequeño descanso por favor."
                                                    AppLanguage.FRENCH -> "J'ai besoin d'une petite pause s'il te plaît."
                                                }
                                                onSpeakFollowUp(msg)
                                            }
                                        )
                                        Surface(
                                            onClick = wrappedBreakClick,
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.accentPrimary.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .trackRootTapCoordinates(breakHolder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.SelfImprovement,
                                                    contentDescription = null,
                                                    tint = palette.accentPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Ask for Break",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.textPrimary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        val (helpHolder, wrappedHelpClick) = rememberTalkMateTapAction(
                                            kind = HapticEventKind.NAVIGATION,
                                            startColor = RadiantPink,
                                            endColor = ElectricCyan,
                                            onClick = onOpenNeedHelp
                                        )
                                        Surface(
                                            onClick = wrappedHelpClick,
                                            shape = RoundedCornerShape(14.dp),
                                            color = RadiantPink.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, RadiantPink.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .trackRootTapCoordinates(helpHolder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.HealthAndSafety,
                                                    contentDescription = null,
                                                    tint = RadiantPink,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "I Need Help",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.textPrimary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val rows = TalkMateCatalog.feelingsCards.chunked(columns)
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                    ) {
                        rowItems.forEach { feeling ->
                            val isSelected = selectedFeeling?.id == feeling.id
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(sizePreset.cardHeightDp + 10.dp)
                                    .testTag("feeling_card_${feeling.id}"),
                                accentStart = feeling.primaryColor,
                                accentEnd = feeling.secondaryColor,
                                cornerRadius = 26.dp,
                                isHighlighted = isSelected,
                                hapticKind = HapticEventKind.SYMBOL,
                                isSymbol = true,
                                onClick = { onFeelingSelected(feeling) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak feeling",
                                            tint = feeling.primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    EmotionFaceGraphic(
                                        kind = feeling.kind,
                                        primaryColor = feeling.primaryColor,
                                        secondaryColor = feeling.secondaryColor,
                                        size = sizePreset.badgeSizeDp + 16.dp
                                    )

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = feeling.label.get(language),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (language != AppLanguage.ENGLISH && uiState.settings.showEnglishSubtitle) {
                                            Text(
                                                text = feeling.label.en,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (rowItems.size < columns) {
                            repeat(columns - rowItems.size) {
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
