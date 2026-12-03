package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ChangeAlertEntity
import com.example.data.local.RoutineActivityEntity
import com.example.data.model.CardIconKey
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.components.iconForCardKey
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

private val routineIconOptions = listOf(
    CardIconKey.WAKE_UP,
    CardIconKey.BRUSH_TEETH,
    CardIconKey.BREAKFAST,
    CardIconKey.SCHOOL,
    CardIconKey.LUNCH,
    CardIconKey.PLAY,
    CardIconKey.HOMEWORK,
    CardIconKey.DINNER,
    CardIconKey.SLEEP,
    CardIconKey.OUTSIDE,
    CardIconKey.MUSIC,
    CardIconKey.MEDICAL
)

@Composable
fun ParentRoutineAlertTab(
    uiState: TalkMateUiState,
    onSaveRoutine: (RoutineActivityEntity) -> Unit,
    onDeleteRoutine: (Int) -> Unit,
    onResetToday: () -> Unit,
    onSaveChangeAlert: (ChangeAlertEntity) -> Unit,
    onToggleChangeAlert: (ChangeAlertEntity) -> Unit,
    onDeleteChangeAlert: (Int) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var editingRoutineId by remember { mutableStateOf(0) }
    var editingSortOrder by remember { mutableStateOf(0) }
    var editingCompleted by remember { mutableStateOf(false) }
    var originalTitleEn by remember { mutableStateOf("") }
    var editingTitleTe by remember { mutableStateOf("") }
    var editingTitleHi by remember { mutableStateOf("") }
    var routineTitleEn by remember { mutableStateOf("") }
    var routineTime by remember { mutableStateOf("") }
    var routineNotes by remember { mutableStateOf("") }
    var routineIcon by remember { mutableStateOf(CardIconKey.PLAY) }

    var alertTitle by remember { mutableStateOf("") }
    var alertUsual by remember { mutableStateOf("") }
    var alertNew by remember { mutableStateOf("") }
    var alertTime by remember { mutableStateOf("") }
    var alertReassurance by remember { mutableStateOf("") }
    var pendingDeleteAlert by remember { mutableStateOf<ChangeAlertEntity?>(null) }
    var pendingDeleteRoutine by remember { mutableStateOf<RoutineActivityEntity?>(null) }
    var showResetRoutineDialog by remember { mutableStateOf(false) }

    fun resetRoutineForm() {
        editingRoutineId = 0
        editingSortOrder = 0
        editingCompleted = false
        originalTitleEn = ""
        editingTitleTe = ""
        editingTitleHi = ""
        routineTitleEn = ""
        routineTime = ""
        routineNotes = ""
        routineIcon = CardIconKey.PLAY
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_routine_alert_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SunnyAmber,
                accentEnd = RadiantPink,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = SunnyAmber
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "CHANGE ALERT (ROUTINE TRANSITIONS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunnyAmber
                            )
                            Text(
                                text = "Visually Explain Schedule Changes Early",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                    }

                    TalkMateTextField(
                        value = alertTitle,
                        onValueChange = { alertTitle = it },
                        label = "Alert Title (e.g., Doctor Visit Today)",
                        testTag = "change_alert_title_input"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TalkMateTextField(
                            value = alertUsual,
                            onValueChange = { alertUsual = it },
                            label = "Usually Happens",
                            modifier = Modifier.weight(1f),
                            testTag = "change_alert_usual_input"
                        )
                        TalkMateTextField(
                            value = alertNew,
                            onValueChange = { alertNew = it },
                            label = "Today Instead",
                            modifier = Modifier.weight(1f),
                            testTag = "change_alert_new_input"
                        )
                    }
                    TalkMateTextField(
                        value = alertTime,
                        onValueChange = { alertTime = it },
                        label = "Time (e.g., 04:00 PM)"
                    )
                    TalkMateTextField(
                        value = alertReassurance,
                        onValueChange = { alertReassurance = it },
                        label = "Gentle Reassurance Message",
                        singleLine = false
                    )

                    GradientActionButton(
                        text = "Create & Show Change Alert",
                        icon = Icons.Rounded.NotificationsActive,
                        cornerRadius = 999.dp,
                        enabled = alertTitle.isNotBlank() && alertNew.isNotBlank(),
                        onClick = {
                            onSaveChangeAlert(
                                ChangeAlertEntity(
                                    title = alertTitle.trim(),
                                    usualActivity = alertUsual.trim().ifBlank { "Regular routine" },
                                    newActivity = alertNew.trim(),
                                    timeLabel = alertTime.trim().ifBlank { "Today" },
                                    reassuranceMessage = alertReassurance.trim()
                                        .ifBlank { "Everything else in your day will stay safe and familiar." },
                                    isActive = true
                                )
                            )
                            alertTitle = ""
                            alertUsual = ""
                            alertNew = ""
                            alertTime = ""
                            alertReassurance = ""
                        },
                        gradientColors = listOf(SunnyAmber, RadiantPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_change_alert_button")
                    )
                }
            }
        }

        if (uiState.changeAlerts.isNotEmpty()) {
            item {
                Text(
                    text = "CHANGE ALERTS (TOGGLE TO SHOW IN CHILD MODE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = SunnyAmber
                )
            }
            items(uiState.changeAlerts, key = { "alert_${it.id}" }) { alert ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = if (alert.isActive) SunnyAmber else palette.borderSubtle,
                    accentEnd = if (alert.isActive) RadiantPink else palette.borderSubtle,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${alert.title} (${alert.timeLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${alert.usualActivity} → ${alert.newActivity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Switch(
                            checked = alert.isActive,
                            onCheckedChange = { onToggleChangeAlert(alert) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SunnyAmber
                            ),
                            modifier = Modifier.testTag("toggle_change_alert_${alert.id}")
                        )
                        IconButton(
                            onClick = { pendingDeleteAlert = alert },
                            modifier = Modifier.testTag("delete_change_alert_${alert.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete alert", tint = WarmRose)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = MintTeal,
                accentEnd = ElectricBlue,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (editingRoutineId == 0) "Add Routine Activity" else "Edit Routine Activity",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        if (editingRoutineId != 0) {
                            TextButton(onClick = { resetRoutineForm() }) {
                                Text("Cancel", color = RadiantPink)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TalkMateTextField(
                            value = routineTitleEn,
                            onValueChange = { routineTitleEn = it },
                            label = "Activity Name",
                            modifier = Modifier.weight(1.3f),
                            testTag = "routine_title_input"
                        )
                        TalkMateTextField(
                            value = routineTime,
                            onValueChange = { routineTime = it },
                            label = "Time (07:30 AM)",
                            modifier = Modifier.weight(0.9f),
                            testTag = "routine_time_input"
                        )
                    }

                    TalkMateTextField(
                        value = routineNotes,
                        onValueChange = { routineNotes = it },
                        label = "Helpful Tip / Visual Cue (Optional)"
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(routineIconOptions) { iconOption ->
                            val selected = iconOption == routineIcon
                            Surface(
                                onClick = { routineIcon = iconOption },
                                shape = CircleShape,
                                color = if (selected) MintTeal.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) MintTeal else palette.borderSubtle)
                            ) {
                                Icon(
                                    imageVector = iconForCardKey(iconOption),
                                    contentDescription = iconOption.key,
                                    tint = if (selected) MintTeal else palette.textSecondary,
                                    modifier = Modifier.padding(11.dp)
                                )
                            }
                        }
                    }

                    GradientActionButton(
                        text = if (editingRoutineId == 0) "Add to Daily Routine" else "Save Routine Changes",
                        icon = Icons.Rounded.Add,
                        cornerRadius = 999.dp,
                        enabled = routineTitleEn.isNotBlank() && routineTime.isNotBlank(),
                        onClick = {
                            val cleanTitle = routineTitleEn.trim()
                            val keepTranslations = editingRoutineId != 0 && cleanTitle == originalTitleEn
                            onSaveRoutine(
                                RoutineActivityEntity(
                                    id = editingRoutineId,
                                    titleEn = cleanTitle,
                                    titleTe = if (keepTranslations) editingTitleTe else "",
                                    titleHi = if (keepTranslations) editingTitleHi else "",
                                    timeLabel = routineTime.trim(),
                                    iconKey = routineIcon.key,
                                    isCompleted = editingCompleted,
                                    sortOrder = editingSortOrder,
                                    notes = routineNotes.trim()
                                )
                            )
                            resetRoutineForm()
                        },
                        gradientColors = listOf(MintTeal, ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_routine_button")
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAILY SCHEDULE (${uiState.routines.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MintTeal
                )
                TextButton(
                    onClick = { showResetRoutineDialog = true },
                    modifier = Modifier.testTag("parent_routine_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = palette.accentPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Checkmarks", color = palette.accentPrimary)
                }
            }
        }

        items(uiState.routines, key = { "sched_${it.id}" }) { activity ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = if (activity.isCompleted) EmeraldBright else MintTeal,
                accentEnd = ElectricBlue,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TalkMateIconBadge(
                        iconKey = CardIconKey.fromKey(activity.iconKey),
                        startColor = MintTeal,
                        endColor = ElectricBlue,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary
                        )
                        Text(
                            text = activity.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        if (activity.notes.isNotBlank()) {
                            Text(
                                text = activity.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            editingRoutineId = activity.id
                            editingSortOrder = activity.sortOrder
                            editingCompleted = activity.isCompleted
                            originalTitleEn = activity.titleEn
                            editingTitleTe = activity.titleTe
                            editingTitleHi = activity.titleHi
                            routineTitleEn = activity.titleEn
                            routineTime = activity.timeLabel
                            routineNotes = activity.notes
                            routineIcon = CardIconKey.fromKey(activity.iconKey)
                        }
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit activity", tint = palette.accentPrimary)
                    }
                    IconButton(
                        onClick = { pendingDeleteRoutine = activity },
                        modifier = Modifier.testTag("delete_routine_${activity.id}")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete activity", tint = WarmRose)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    pendingDeleteAlert?.let { alert ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAlert = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete Change Alert?", color = palette.textPrimary) },
            text = {
                Text("Remove \"${alert.title}\" from routine transition alerts?", color = palette.textSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteAlert = null
                        onDeleteChangeAlert(alert.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_alert_button")
                ) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAlert = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    pendingDeleteRoutine?.let { activity ->
        AlertDialog(
            onDismissRequest = { pendingDeleteRoutine = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete Routine Activity?", color = palette.textPrimary) },
            text = {
                Text("Remove \"${activity.titleEn}\" (${activity.timeLabel}) from the daily schedule?", color = palette.textSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteRoutine = null
                        onDeleteRoutine(activity.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_routine_button")
                ) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRoutine = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    if (showResetRoutineDialog) {
        AlertDialog(
            onDismissRequest = { showResetRoutineDialog = false },
            containerColor = palette.surfaceDialog,
            title = { Text("Reset Today's Checkmarks?", color = palette.textPrimary) },
            text = {
                Text("Clear all completed checkmarks in today's visual schedule?", color = palette.textSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetRoutineDialog = false
                        onResetToday()
                    },
                    modifier = Modifier.testTag("confirm_parent_reset_routine_button")
                ) { Text("Reset", color = palette.accentPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showResetRoutineDialog = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}
