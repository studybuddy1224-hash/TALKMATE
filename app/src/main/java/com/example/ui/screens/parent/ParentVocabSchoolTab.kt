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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomVocabEntity
import com.example.data.model.AccentPreset
import com.example.data.model.CardIconKey
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.CommunicationContext
import com.example.data.model.SentenceCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

private enum class VocabDestination(val sectionType: String, val label: String) {
    CATEGORY("CATEGORY", "Child Category"),
    SCHOOL_CONNECT("CONTEXT", "School Connect"),
    NEEDS("NEEDS", "My Needs"),
    SENTENCE("SENTENCE", "Sentence Word"),
    OTHER_CONTEXT("CONTEXT", "Context Board")
}

@Composable
fun ParentVocabSchoolTab(
    uiState: TalkMateUiState,
    onSaveVocab: (CustomVocabEntity) -> Unit,
    onDeleteVocab: (Int) -> Unit,
    onSaveTeacherNotes: (String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var teacherNotes by remember { mutableStateOf(uiState.settings.schoolTeacherNotes) }
    LaunchedEffect(uiState.settings.schoolTeacherNotes) {
        teacherNotes = uiState.settings.schoolTeacherNotes
    }

    var destination by remember { mutableStateOf(VocabDestination.CATEGORY) }
    var selectedChildCategory by remember { mutableStateOf(ChildSymbolCategory.CUSTOM_SYMBOLS) }
    var selectedContext by remember { mutableStateOf(CommunicationContext.SCHOOL) }
    var selectedSentenceCat by remember { mutableStateOf(SentenceCategory.OBJECTS) }
    var showAllLanguages by remember { mutableStateOf(false) }
    var pendingDeleteVocab by remember { mutableStateOf<CustomVocabEntity?>(null) }

    var labelEn by remember { mutableStateOf("") }
    var spokenEn by remember { mutableStateOf("") }
    var labelHi by remember { mutableStateOf("") }
    var labelTe by remember { mutableStateOf("") }
    var labelKn by remember { mutableStateOf("") }
    var labelTa by remember { mutableStateOf("") }
    var labelMl by remember { mutableStateOf("") }
    var labelEs by remember { mutableStateOf("") }
    var labelFr by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_vocab_school_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // School Connect Classroom Notes
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SoftViolet,
                accentEnd = ElectricCyan,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TalkMateIconBadge(
                            iconKey = CardIconKey.SCHOOL,
                            startColor = SoftViolet,
                            endColor = RoyalViolet,
                            size = 46.dp,
                            iconSize = 24.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("SCHOOL CONNECT", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                            Text("Classroom Board & Teacher Notes", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                    }

                    Text(
                        text = "Classroom cards added under School Connect automatically appear whenever Child Mode switches to the School context.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    TalkMateTextField(
                        value = teacherNotes,
                        onValueChange = { teacherNotes = it },
                        label = "Classroom Support Notes (Included in Communication Passport)",
                        singleLine = false,
                        testTag = "school_teacher_notes_input"
                    )

                    GradientActionButton(
                        text = "Save School Connect Notes",
                        icon = Icons.Rounded.Check,
                        cornerRadius = 999.dp,
                        onClick = { onSaveTeacherNotes(teacherNotes.trim()) },
                        gradientColors = listOf(SoftViolet, RoyalViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_school_notes_button")
                    )
                }
            }
        }

        // Custom Vocabulary & Category Symbol Creator
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = RadiantPink,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Add Custom Communication Symbol",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VocabDestination.entries) { dest ->
                            val selected = dest == destination
                            Surface(
                                onClick = {
                                    destination = dest
                                    if (dest == VocabDestination.SCHOOL_CONNECT) {
                                        selectedContext = CommunicationContext.SCHOOL
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("vocab_dest_${dest.name.lowercase()}")
                            ) {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    if (destination == VocabDestination.CATEGORY) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ChildSymbolCategory.entries) { cat ->
                                val selected = cat == selectedChildCategory
                                Surface(
                                    onClick = { selectedChildCategory = cat },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) cat.startColor.copy(alpha = 0.26f) else palette.surfaceCardElevated,
                                    border = BorderStroke(1.dp, if (selected) cat.startColor else palette.borderSubtle),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = cat.title.en,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (destination == VocabDestination.OTHER_CONTEXT) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CommunicationContext.entries) { ctx ->
                                val selected = ctx == selectedContext
                                Surface(
                                    onClick = { selectedContext = ctx },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) ctx.startColor.copy(alpha = 0.26f) else palette.surfaceCardElevated,
                                    border = BorderStroke(1.dp, if (selected) ctx.startColor else palette.borderSubtle),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = ctx.label.en,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (destination == VocabDestination.SENTENCE) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SentenceCategory.entries) { cat ->
                                val selected = cat == selectedSentenceCat
                                Surface(
                                    onClick = { selectedSentenceCat = cat },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) cat.accentColor.copy(alpha = 0.26f) else palette.surfaceCardElevated,
                                    border = BorderStroke(1.dp, if (selected) cat.accentColor else palette.borderSubtle),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = cat.label.en,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    TalkMateTextField(
                        value = labelEn,
                        onValueChange = { labelEn = it },
                        label = "Symbol Label (e.g., Mango Juice, Weighted Blanket)",
                        testTag = "custom_vocab_label_input"
                    )

                    TalkMateTextField(
                        value = spokenEn,
                        onValueChange = { spokenEn = it },
                        label = "Spoken Message (Leave blank to speak label)",
                        testTag = "custom_vocab_spoken_input"
                    )

                    TextButton(
                        onClick = { showAllLanguages = !showAllLanguages },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(
                            imageVector = if (showAllLanguages) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.accentPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showAllLanguages) "Hide 7 Regional / World Translations" else "Add Translations (Hindi, Telugu, Kannada, Tamil, Malayalam, Spanish, French)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accentPrimary
                        )
                    }

                    if (showAllLanguages) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TalkMateTextField(labelHi, { labelHi = it }, "Hindi (हिन्दी)", Modifier.weight(1f))
                            TalkMateTextField(labelTe, { labelTe = it }, "Telugu (తెలుగు)", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TalkMateTextField(labelKn, { labelKn = it }, "Kannada (ಕನ್ನಡ)", Modifier.weight(1f))
                            TalkMateTextField(labelTa, { labelTa = it }, "Tamil (தமிழ்)", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TalkMateTextField(labelMl, { labelMl = it }, "Malayalam (മലയാളം)", Modifier.weight(1f))
                            TalkMateTextField(labelEs, { labelEs = it }, "Spanish (Español)", Modifier.weight(1f))
                        }
                        TalkMateTextField(labelFr, { labelFr = it }, "French (Français)")
                    }

                    GradientActionButton(
                        text = "Add Custom Symbol",
                        icon = Icons.Rounded.Add,
                        cornerRadius = 999.dp,
                        enabled = labelEn.isNotBlank(),
                        onClick = {
                            val subCat = when (destination) {
                                VocabDestination.CATEGORY -> selectedChildCategory.key
                                VocabDestination.SCHOOL_CONNECT -> CommunicationContext.SCHOOL.key
                                VocabDestination.OTHER_CONTEXT -> selectedContext.key
                                VocabDestination.SENTENCE -> selectedSentenceCat.key
                                VocabDestination.NEEDS -> "CORE"
                            }
                            val iconKey = when (destination) {
                                VocabDestination.CATEGORY -> selectedChildCategory.iconKey.key
                                VocabDestination.SCHOOL_CONNECT -> CardIconKey.SCHOOL.key
                                VocabDestination.OTHER_CONTEXT -> selectedContext.iconKey.key
                                VocabDestination.SENTENCE -> CardIconKey.CHAT.key
                                VocabDestination.NEEDS -> CardIconKey.STAR.key
                            }
                            val accent = when (destination) {
                                VocabDestination.CATEGORY -> AccentPreset.ROSE.key
                                VocabDestination.SCHOOL_CONNECT -> AccentPreset.VIOLET.key
                                VocabDestination.NEEDS -> AccentPreset.OCEAN.key
                                VocabDestination.SENTENCE -> AccentPreset.ROSE.key
                                VocabDestination.OTHER_CONTEXT -> AccentPreset.MINT.key
                            }
                            val cleanLabel = labelEn.trim()
                            val cleanSpoken = spokenEn.trim().ifBlank { cleanLabel }
                            onSaveVocab(
                                CustomVocabEntity(
                                    labelEn = cleanLabel,
                                    labelTe = labelTe.trim(),
                                    labelHi = labelHi.trim(),
                                    labelKn = labelKn.trim(),
                                    labelTa = labelTa.trim(),
                                    labelMl = labelMl.trim(),
                                    labelEs = labelEs.trim(),
                                    labelFr = labelFr.trim(),
                                    spokenEn = cleanSpoken,
                                    spokenTe = labelTe.trim(),
                                    spokenHi = labelHi.trim(),
                                    spokenKn = labelKn.trim(),
                                    spokenTa = labelTa.trim(),
                                    spokenMl = labelMl.trim(),
                                    spokenEs = labelEs.trim(),
                                    spokenFr = labelFr.trim(),
                                    sectionType = destination.sectionType,
                                    subCategory = subCat,
                                    iconKey = iconKey,
                                    accentPresetKey = accent
                                )
                            )
                            labelEn = ""
                            spokenEn = ""
                            labelHi = ""
                            labelTe = ""
                            labelKn = ""
                            labelTa = ""
                            labelMl = ""
                            labelEs = ""
                            labelFr = ""
                        },
                        gradientColors = listOf(ElectricCyan, ElectricBlue, RoyalViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_custom_vocab_button")
                    )
                }
            }
        }

        item {
            Text(
                text = "CUSTOM SYMBOLS & SCHOOL CARDS (${uiState.customVocab.size})",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldBright
            )
        }

        if (uiState.customVocab.isEmpty()) {
            item {
                Text(
                    text = "No custom vocabulary cards yet. Add classroom phrases, category symbols, or sentence words above.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        } else {
            items(uiState.customVocab, key = { it.id }) { item ->
                val preset = AccentPreset.fromKey(item.accentPresetKey)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = preset.startColor,
                    accentEnd = preset.endColor,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TalkMateIconBadge(
                            iconKey = CardIconKey.fromKey(item.iconKey),
                            startColor = preset.startColor,
                            endColor = preset.endColor,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.sectionType} • ${item.subCategory}",
                                style = MaterialTheme.typography.labelSmall,
                                color = preset.startColor
                            )
                            Text(
                                text = item.labelEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "\"${item.spokenEn}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { pendingDeleteVocab = item },
                            modifier = Modifier.testTag("delete_vocab_${item.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete custom word", tint = WarmRose)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    pendingDeleteVocab?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDeleteVocab = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete Custom Symbol?", color = palette.textPrimary) },
            text = {
                Text(
                    "Delete \"${item.labelEn}\" from custom symbols? Child Mode will no longer show this card.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteVocab = null
                        onDeleteVocab(item.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_vocab_button")
                ) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVocab = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}
