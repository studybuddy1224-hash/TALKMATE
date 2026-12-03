package com.example.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChangeAlertEntity
import com.example.data.local.RoutineActivityEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CardIconKey
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.ChangeAlertBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.TalkMateUiState

private enum class RoutineFilter(val label: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed")
}

@Composable
fun DailyRoutineScreen(
    uiState: TalkMateUiState,
    onBack: () -> Unit,
    onOpenParentMode: () -> Unit,
    onTriggerSos: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickResponse: (String) -> Unit,
    onRepeatMessage: () -> Unit,
    onClearMessage: () -> Unit,
    onRoutineTapped: (RoutineActivityEntity) -> Unit,
    onToggleCompleted: (RoutineActivityEntity) -> Unit,
    onResetToday: () -> Unit,
    onInspectChangeAlert: (ChangeAlertEntity) -> Unit,
    onDismissChangeAlert: () -> Unit,
    onSpeakChangeAlert: () -> Unit
) {
    val language = uiState.activeLanguage
    val palette = LocalTalkMatePalette.current
    var filter by remember { mutableStateOf(RoutineFilter.ALL) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val routines = uiState.routines
    val completedCount = routines.count { it.isCompleted }
    val totalCount = routines.size.coerceAtLeast(1)
    val progress = completedCount.toFloat() / totalCount.toFloat()
    val nextUp = routines.firstOrNull { !it.isCompleted }

    val filteredRoutines = remember(routines, filter) {
        when (filter) {
            RoutineFilter.ALL -> routines
            RoutineFilter.UPCOMING -> routines.filter { !it.isCompleted }
            RoutineFilter.COMPLETED -> routines.filter { it.isCompleted }
        }
    }

    ChildModeScaffold(
        title = TalkMateCatalog.moduleRoutine.get(language),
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("daily_routine_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.activeChangeAlerts.isNotEmpty()) {
                items(uiState.activeChangeAlerts, key = { "routine_alert_${it.id}" }) { alert ->
                    ChangeAlertBanner(
                        alert = alert,
                        onClick = { onInspectChangeAlert(alert) }
                    )
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = MintTeal,
                    accentEnd = ElectricCyan,
                    cornerRadius = 24.dp,
                    isHighlighted = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "TODAY'S JOURNEY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintTeal
                                )
                                Text(
                                    text = "$completedCount of ${routines.size} Completed",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.textPrimary
                                )
                            }
                            val (resetHolder, wrappedResetClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.BUTTON,
                                startColor = palette.accentPrimary,
                                endColor = ElectricCyan,
                                onClick = { showResetConfirm = true }
                            )
                            Surface(
                                onClick = wrappedResetClick,
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.45f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(resetHolder)
                                    .testTag("routine_reset_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = "Reset today",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Reset",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = EmeraldSuccess,
                            trackColor = palette.surfaceCardElevated
                        )

                        if (nextUp != null) {
                            val (upNextHolder, wrappedUpNextClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.SYMBOL,
                                startColor = SunnyAmber,
                                endColor = ElectricCyan,
                                isSymbol = true,
                                onClick = { onRoutineTapped(nextUp) }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surfaceCardElevated)
                                    .trackRootTapCoordinates(upNextHolder)
                                    .clickable(onClick = wrappedUpNextClick)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Up Next: ${nextUp.localizedTitle(language)} (${nextUp.timeLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak next activity",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else if (routines.isNotEmpty()) {
                            Text(
                                text = "Amazing job! Every routine activity for today is complete!",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoutineFilter.entries.forEach { tab ->
                        val selected = tab == filter
                        val count = when (tab) {
                            RoutineFilter.ALL -> routines.size
                            RoutineFilter.UPCOMING -> routines.count { !it.isCompleted }
                            RoutineFilter.COMPLETED -> completedCount
                        }
                        val (tabHolder, wrappedTabClick) = rememberTalkMateTapAction(
                            kind = HapticEventKind.NAVIGATION,
                            startColor = MintTeal,
                            endColor = ElectricCyan,
                            onClick = { filter = tab }
                        )
                        Surface(
                            onClick = wrappedTabClick,
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) MintTeal.copy(alpha = 0.24f) else palette.surfaceCard,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) MintTeal else palette.borderSubtle
                            ),
                            shadowElevation = if (selected) 8.dp else 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(tabHolder)
                                .testTag("routine_filter_${tab.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${tab.label} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            items(filteredRoutines, key = { it.id }) { activity ->
                val isNext = nextUp?.id == activity.id
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_item_${activity.id}"),
                    accentStart = when {
                        activity.isCompleted -> EmeraldBright
                        isNext -> SunnyAmber
                        else -> MintTeal
                    },
                    accentEnd = when {
                        activity.isCompleted -> EmeraldSuccess
                        isNext -> ElectricCyan
                        else -> ElectricBlue
                    },
                    cornerRadius = 22.dp,
                    isHighlighted = isNext,
                    hapticKind = HapticEventKind.SYMBOL,
                    isSymbol = true,
                    onClick = { onRoutineTapped(activity) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TalkMateIconBadge(
                            iconKey = CardIconKey.fromKey(activity.iconKey),
                            startColor = if (activity.isCompleted) EmeraldSuccess else MintTeal,
                            endColor = if (activity.isCompleted) EmeraldBright else ElectricBlue,
                            size = 52.dp,
                            iconSize = 26.dp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.surfaceCardElevated
                                ) {
                                    Text(
                                        text = activity.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isNext) SunnyAmber else palette.accentPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (isNext) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "UP NEXT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SunnyAmber
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activity.localizedTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (activity.isCompleted) palette.textSecondary else palette.textPrimary,
                                textDecoration = if (activity.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (activity.notes.isNotBlank()) {
                                Text(
                                    text = activity.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val (toggleHolder, wrappedToggleClick) = rememberTalkMateTapAction(
                            kind = HapticEventKind.TOGGLE,
                            startColor = EmeraldSuccess,
                            endColor = EmeraldBright,
                            onClick = { onToggleCompleted(activity) }
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activity.isCompleted) EmeraldSuccess.copy(alpha = 0.25f)
                                    else Color.Transparent
                                )
                                .trackRootTapCoordinates(toggleHolder)
                                .clickable(onClick = wrappedToggleClick)
                                .testTag("routine_toggle_${activity.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (activity.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (activity.isCompleted) "Mark upcoming" else "Mark completed",
                                tint = if (activity.isCompleted) EmeraldSuccess else SoftViolet,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.surfaceDialog,
            title = { Text("Reset Today's Routine?", color = palette.textPrimary) },
            text = {
                Text(
                    "Clear all completed checkmarks so you can start today's routine fresh?",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetToday()
                    },
                    modifier = Modifier.testTag("confirm_reset_routine_button")
                ) { Text("Reset", color = palette.accentPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}
