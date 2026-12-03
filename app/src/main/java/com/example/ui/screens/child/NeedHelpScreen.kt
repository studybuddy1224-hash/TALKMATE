package com.example.ui.screens.child

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.HelpCardItem
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberFloatingPressScale
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun NeedHelpScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onHelpCardTapped: (HelpCardItem) -> Unit,
    onToggleCaregiverCard: (Boolean) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    val activeHelp = uiState.session.activeHelpCard
    val primaryContact = uiState.primaryEmergencyContact

    ChildModeScaffold(
        title = TalkMateCatalog.moduleHelp.get(language),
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
                    .testTag("need_help_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // High-Access SOS Emergency Action Card
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("need_help_sos_card"),
                        accentStart = WarmRose,
                        accentEnd = SoftCoral,
                        cornerRadius = 24.dp,
                        isHighlighted = true,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GradientActionButton(
                                text = "SOS Emergency Alert (${uiState.settings.sosCountdownSeconds}s)",
                                icon = Icons.Rounded.Warning,
                                onClick = onTriggerSos,
                                gradientColors = listOf(WarmRose, SoftCoral),
                                cornerRadius = 999.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("need_help_sos_button")
                            )
                            Text(
                                text = primaryContact?.let { "Notifies ${it.name} (${it.fullPhoneNumber})" }
                                    ?: "Add emergency contact in Parent Mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (activeHelp != null) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentStart = WarmRose,
                            accentEnd = SoftCoral,
                            isHighlighted = true,
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GradientActionButton(
                                    text = "Show Big Card to Adult",
                                    icon = Icons.Rounded.Fullscreen,
                                    onClick = { onToggleCaregiverCard(true) },
                                    gradientColors = listOf(WarmRose, SoftCoral),
                                    cornerRadius = 999.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("show_caregiver_card_button")
                                )
                            }
                        }
                    }
                }

                val rows = TalkMateCatalog.helpCards.chunked(columns)
                items(rows) { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCards.forEach { card ->
                            val isSelected = activeHelp?.id == card.id
                            val shape = RoundedCornerShape(24.dp)
                            val cardBg = if (palette.isDark) {
                                Brush.linearGradient(
                                    listOf(
                                        card.startColor.copy(alpha = if (isSelected) 0.42f else 0.24f),
                                        card.endColor.copy(alpha = 0.14f),
                                        palette.surfaceCardElevated
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        Color.White,
                                        card.startColor.copy(alpha = if (isSelected) 0.24f else 0.14f)
                                    )
                                )
                            }

                            val interactionSource = remember { MutableInteractionSource() }
                            val pressScale = rememberFloatingPressScale(interactionSource = interactionSource, pressedScale = 0.96f)
                            val (helpCardHolder, wrappedHelpCardClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.SYMBOL,
                                startColor = card.startColor,
                                endColor = card.endColor,
                                isSymbol = true,
                                onClick = { onHelpCardTapped(card) }
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(172.dp)
                                    .graphicsLayer {
                                        scaleX = pressScale
                                        scaleY = pressScale
                                    }
                                    .shadow(
                                        elevation = if (isSelected) 16.dp else 8.dp,
                                        shape = shape,
                                        ambientColor = card.startColor,
                                        spotColor = card.endColor
                                    )
                                    .clip(shape)
                                    .background(cardBg)
                                    .border(
                                        width = if (isSelected) 2.2.dp else 1.4.dp,
                                        brush = Brush.linearGradient(listOf(card.startColor, card.endColor)),
                                        shape = shape
                                    )
                                    .trackRootTapCoordinates(helpCardHolder)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = ripple(color = card.startColor),
                                        onClick = wrappedHelpCardClick
                                    )
                                    .padding(14.dp)
                                    .testTag("help_card_${card.id}")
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
                                            contentDescription = "Speak help message",
                                            tint = card.startColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    TalkMateIconBadge(
                                        iconKey = card.iconKey,
                                        startColor = card.startColor,
                                        endColor = card.endColor,
                                        size = 58.dp,
                                        iconSize = 30.dp
                                    )

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = card.label.get(language),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                        if (language != AppLanguage.ENGLISH && uiState.settings.showEnglishSubtitle) {
                                            Text(
                                                text = card.label.en,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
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

                val profile = uiState.profile
                val caregiverLine = when {
                    primaryContact != null -> "${primaryContact.name} (${primaryContact.relationship}) • ${primaryContact.fullPhoneNumber}"
                    profile.emergencyContactName.isNotBlank() || profile.emergencyContactPhone.isNotBlank() ->
                        listOf(profile.emergencyContactName, profile.emergencyContactPhone).filter { it.isNotBlank() }.joinToString(" • ")
                    else -> ""
                }
                if (caregiverLine.isNotBlank()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentStart = palette.accentPrimary,
                            accentEnd = WarmRose,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = null,
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "TRUSTED CAREGIVER CONTACT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentPrimary
                                    )
                                    Text(
                                        text = caregiverLine,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }

    if (uiState.session.showCaregiverCard && activeHelp != null) {
        Dialog(
            onDismissRequest = { onToggleCaregiverCard(false) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgTop))
                    )
                    .padding(24.dp)
                    .testTag("caregiver_fullscreen_card"),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = WarmRose,
                    accentEnd = SoftCoral,
                    cornerRadius = 30.dp,
                    isHighlighted = true,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        TalkMateIconBadge(
                            iconKey = activeHelp.iconKey,
                            startColor = activeHelp.startColor,
                            endColor = activeHelp.endColor,
                            size = 86.dp,
                            iconSize = 46.dp
                        )

                        Text(
                            text = activeHelp.spokenText.get(language),
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        if (language != AppLanguage.ENGLISH) {
                            Text(
                                text = activeHelp.spokenText.en,
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftCoral,
                                textAlign = TextAlign.Center
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceCardElevated,
                            border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Child: ${uiState.profile.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.accentPrimary
                                )
                                Text(
                                    text = "How to help: ${uiState.profile.bestWaysToHelp}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                                val careText = primaryContact?.let { "${it.name} ${it.fullPhoneNumber}" }
                                    ?: "${uiState.profile.emergencyContactName} ${uiState.profile.emergencyContactPhone}".trim()
                                if (careText.isNotBlank()) {
                                    Text(
                                        text = "Caregiver: $careText",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmRose
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GradientActionButton(
                                text = "Speak Again",
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                onClick = onRepeatMessage,
                                gradientColors = listOf(WarmRose, SoftCoral),
                                modifier = Modifier.weight(1f)
                            )
                            val (closeHolder, wrappedCloseClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = WarmRose,
                                endColor = SoftCoral,
                                onClick = { onToggleCaregiverCard(false) }
                            )
                            Button(
                                onClick = wrappedCloseClick,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.surfaceCardElevated,
                                    contentColor = palette.textPrimary
                                ),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(52.dp)
                                    .trackRootTapCoordinates(closeHolder)
                            ) {
                                Text("Close", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
