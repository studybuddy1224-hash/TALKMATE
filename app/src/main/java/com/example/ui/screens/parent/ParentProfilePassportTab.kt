package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun ParentProfilePassportTab(
    uiState: TalkMateUiState,
    onSaveProfile: (ChildProfileEntity) -> Unit,
    onSwitchChild: (Int) -> Unit,
    onDeleteChild: (Int) -> Unit,
    onSharePassport: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val profile = uiState.profile
    var creatingNew by remember { mutableStateOf(false) }
    var pendingDeleteChild by remember { mutableStateOf<ChildProfileEntity?>(null) }

    var name by remember { mutableStateOf(profile.name) }
    var nickname by remember { mutableStateOf(profile.nickname) }
    var age by remember { mutableStateOf(profile.age) }
    var emergencyName by remember { mutableStateOf(profile.emergencyContactName) }
    var emergencyPhone by remember { mutableStateOf(profile.emergencyContactPhone) }
    var commStyle by remember { mutableStateOf(profile.communicationStyle) }
    var sensoryComforts by remember { mutableStateOf(profile.sensoryComforts) }
    var triggers by remember { mutableStateOf(profile.dislikesTriggers) }
    var bestWays by remember { mutableStateOf(profile.bestWaysToHelp) }
    var medicalNotes by remember { mutableStateOf(profile.medicalNotes) }

    LaunchedEffect(profile, creatingNew) {
        if (!creatingNew) {
            name = profile.name
            nickname = profile.nickname
            age = profile.age
            emergencyName = profile.emergencyContactName
            emergencyPhone = profile.emergencyContactPhone
            commStyle = profile.communicationStyle
            sensoryComforts = profile.sensoryComforts
            triggers = profile.dislikesTriggers
            bestWays = profile.bestWaysToHelp
            medicalNotes = profile.medicalNotes
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_profile_passport_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Multi-Child Profile Switcher (no re-login needed)
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = SoftViolet,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHILD PROFILES (${uiState.allProfiles.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentPrimary
                            )
                            Text(
                                text = "Switch child anytime without logging out",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        val (addChildHolder, wrappedAddChildClick) = rememberTalkMateTapAction(
                            kind = HapticEventKind.BUTTON,
                            startColor = palette.accentPrimary,
                            endColor = SoftViolet,
                            onClick = {
                                creatingNew = true
                                name = ""
                                nickname = ""
                                age = ""
                                emergencyName = uiState.primaryEmergencyContact?.name.orEmpty()
                                emergencyPhone = uiState.primaryEmergencyContact?.fullPhoneNumber.orEmpty()
                                commStyle = "Uses visual cards and YES/NO buttons"
                                sensoryComforts = "Calm voice and visual schedule cues"
                                triggers = "Sudden loud noises"
                                bestWays = "Give extra response time"
                                medicalNotes = ""
                            }
                        )
                        Surface(
                            onClick = wrappedAddChildClick,
                            shape = RoundedCornerShape(999.dp),
                            color = palette.accentPrimary.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, palette.accentPrimary),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .trackRootTapCoordinates(addChildHolder)
                                .testTag("add_new_child_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Child", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.allProfiles, key = { "child_chip_${it.id}" }) { child ->
                            val selected = !creatingNew && child.id == profile.id
                            val (switchHolder, wrappedSwitchClick) = rememberTalkMateTapAction(
                                kind = HapticEventKind.NAVIGATION,
                                startColor = palette.accentPrimary,
                                endColor = SoftViolet,
                                onClick = {
                                    creatingNew = false
                                    onSwitchChild(child.id)
                                }
                            )
                            Surface(
                                onClick = wrappedSwitchClick,
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.4.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .trackRootTapCoordinates(switchHolder)
                                    .testTag("switch_child_${child.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = if (uiState.allProfiles.size > 1) 6.dp else 14.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = if (selected) palette.accentPrimary else palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = child.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.textPrimary
                                        )
                                        if (child.age.isNotBlank()) {
                                            Text(
                                                text = "Age ${child.age}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                    if (uiState.allProfiles.size > 1 && child.id != profile.id) {
                                        IconButton(
                                            onClick = { pendingDeleteChild = child },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("delete_child_${child.id}")
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete ${child.name}", tint = WarmRose, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Visual Communication Passport Preview Card + Share
        if (!creatingNew) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("communication_passport_card"),
                    accentStart = ElectricCyan,
                    accentEnd = RadiantPink,
                    cornerRadius = 26.dp,
                    isHighlighted = true,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_passport_banner),
                                contentDescription = stringResource(id = R.string.cd_passport_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "COMMUNICATION PASSPORT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = name.ifBlank { "Child Profile" } + if (age.isNotBlank()) " • Age $age" else "",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Language: ${uiState.activeLanguage.displayName} (${uiState.activeLanguage.nativeName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PassportFactRow("How I Communicate", commStyle)
                            PassportFactRow("Sensory Comforts", sensoryComforts)
                            PassportFactRow("Possible Triggers", triggers)
                            PassportFactRow("Best Ways to Support Me", bestWays)
                            val primary = uiState.primaryEmergencyContact
                            if (primary != null) {
                                PassportFactRow("Primary Emergency Contact", "${primary.name} • ${primary.fullPhoneNumber}")
                            } else if (emergencyName.isNotBlank() || emergencyPhone.isNotBlank()) {
                                PassportFactRow(
                                    "Emergency Caregiver",
                                    listOf(emergencyName, emergencyPhone).filter { it.isNotBlank() }.joinToString(" • ")
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            GradientActionButton(
                                text = "Share Communication Passport",
                                icon = Icons.Rounded.Share,
                                cornerRadius = 999.dp,
                                onClick = onSharePassport,
                                gradientColors = listOf(ElectricCyan, RoyalViolet, RadiantPink),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("share_passport_button")
                            )
                        }
                    }
                }
            }
        }

        // Editable Child Profile Form
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SoftViolet,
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
                            text = if (creatingNew) "Create New Child Profile" else "Edit Child Profile & Passport",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        if (creatingNew) {
                            TextButton(onClick = { creatingNew = false }) {
                                Text("Cancel", color = RadiantPink)
                            }
                        }
                    }

                    TalkMateTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Child's Name",
                        testTag = "profile_name_input"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TalkMateTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = "Preferred Nickname",
                            modifier = Modifier.weight(1f),
                            testTag = "profile_nickname_input"
                        )
                        TalkMateTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = "Age",
                            modifier = Modifier.weight(0.55f),
                            testTag = "profile_age_input"
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TalkMateTextField(
                            value = emergencyName,
                            onValueChange = { emergencyName = it },
                            label = "Caregiver Name",
                            modifier = Modifier.weight(1f)
                        )
                        TalkMateTextField(
                            value = emergencyPhone,
                            onValueChange = { emergencyPhone = it },
                            label = "Caregiver Phone",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TalkMateTextField(
                        value = commStyle,
                        onValueChange = { commStyle = it },
                        label = "How I Communicate Best",
                        singleLine = false
                    )

                    TalkMateTextField(
                        value = sensoryComforts,
                        onValueChange = { sensoryComforts = it },
                        label = "Sensory Comforts & Calming Helps",
                        singleLine = false
                    )

                    TalkMateTextField(
                        value = triggers,
                        onValueChange = { triggers = it },
                        label = "Sensory Triggers / Dislikes",
                        singleLine = false
                    )

                    TalkMateTextField(
                        value = bestWays,
                        onValueChange = { bestWays = it },
                        label = "Best Ways Teachers & Adults Can Help",
                        singleLine = false
                    )

                    TalkMateTextField(
                        value = medicalNotes,
                        onValueChange = { medicalNotes = it },
                        label = "Medical / Allergy Notes (Optional)",
                        singleLine = false
                    )

                    GradientActionButton(
                        text = if (creatingNew) "Create & Switch Child Profile" else "Save Child Profile",
                        icon = Icons.Rounded.Check,
                        cornerRadius = 999.dp,
                        onClick = {
                            onSaveProfile(
                                ChildProfileEntity(
                                    id = if (creatingNew) 0 else profile.id,
                                    name = name.trim().ifBlank { "Little Star" },
                                    nickname = nickname.trim(),
                                    age = age.trim(),
                                    emergencyContactName = emergencyName.trim(),
                                    emergencyContactPhone = emergencyPhone.trim(),
                                    communicationStyle = commStyle.trim(),
                                    sensoryComforts = sensoryComforts.trim(),
                                    dislikesTriggers = triggers.trim(),
                                    bestWaysToHelp = bestWays.trim(),
                                    medicalNotes = medicalNotes.trim()
                                )
                            )
                            creatingNew = false
                        },
                        gradientColors = listOf(EmeraldBright, ElectricCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    pendingDeleteChild?.let { child ->
        AlertDialog(
            onDismissRequest = { pendingDeleteChild = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Remove Child Profile?", color = palette.textPrimary) },
            text = {
                Text(
                    "Remove ${child.name}'s profile? Their saved passport details will be deleted.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteChild = null
                        onDeleteChild(child.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_child_button")
                ) { Text("Remove", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteChild = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PassportFactRow(label: String, value: String) {
    val palette = LocalTalkMatePalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceCardElevated,
        border = BorderStroke(1.dp, palette.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentPrimary
            )
            Text(
                text = value.ifBlank { "Not specified yet" },
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
fun TalkMateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    testTag: String? = null
) {
    val palette = LocalTalkMatePalette.current
    val fieldModifier = if (testTag != null) {
        modifier.fillMaxWidth().testTag(testTag)
    } else {
        modifier.fillMaxWidth()
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = palette.textSecondary) },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accentPrimary,
            unfocusedBorderColor = palette.borderSubtle,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = palette.accentPrimary,
            focusedContainerColor = palette.inputContainer,
            unfocusedContainerColor = palette.inputContainer.copy(alpha = 0.85f)
        ),
        modifier = fieldModifier
    )
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    val palette = LocalTalkMatePalette.current
    val haptics = LocalTalkMateHaptics.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = { newValue ->
                haptics.performToggle()
                onCheckedChange(newValue)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accentPrimary
            ),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
