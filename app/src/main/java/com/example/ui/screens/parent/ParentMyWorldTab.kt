package com.example.ui.screens.parent

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.MyWorldCardEntity
import com.example.data.model.AccentPreset
import com.example.data.model.CardIconKey
import com.example.data.model.MyWorldCategory
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TalkMateIconBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import java.io.File

@Composable
fun ParentMyWorldTab(
    uiState: TalkMateUiState,
    onSaveCard: (Int, String?, Uri?, String, String, String, String, String, String, String, (Boolean) -> Unit) -> Unit,
    onDeleteCard: (MyWorldCardEntity) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var editingId by remember { mutableStateOf(0) }
    var existingPhotoPath by remember { mutableStateOf<String?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }
    var spokenEn by remember { mutableStateOf("") }
    var spokenTe by remember { mutableStateOf("") }
    var spokenHi by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MyWorldCategory.FAMILY) }
    var pendingDeleteCard by remember { mutableStateOf<MyWorldCardEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
            }
        }
    )

    fun resetForm() {
        editingId = 0
        existingPhotoPath = null
        selectedPhotoUri = null
        title = ""
        spokenEn = ""
        spokenTe = ""
        spokenHi = ""
        selectedCategory = MyWorldCategory.FAMILY
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_my_world_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExpandableHelpPill(
                label = "On-Device Privacy",
                body = "Personal photographs stay 100% private inside on-device app storage and are never uploaded externally.",
                icon = Icons.Rounded.Lock,
                accentColor = EmeraldBright
            )
        }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (editingId == 0) "Create My World Photo Card" else "Edit My World Card",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        if (editingId != 0) {
                            TextButton(onClick = { resetForm() }) {
                                Text("Cancel", color = RadiantPink)
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.4.dp, SunnyAmber.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .testTag("pick_world_photo_button")
                    ) {
                        val previewModel: Any? = selectedPhotoUri
                            ?: existingPhotoPath?.let { File(it) }?.takeIf { it.exists() }

                        if (previewModel != null) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = previewModel,
                                    contentDescription = "Selected photo preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.surfaceCard.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoCamera,
                                            contentDescription = null,
                                            tint = SunnyAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Change Photo",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Choose photograph",
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap to Choose Photograph",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Family, Friends, Teachers, Favourite Foods, Toys or Places",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = SunnyAmber
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MyWorldCategory.entries) { cat ->
                            val selected = cat == selectedCategory
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) cat.accentColor.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) cat.accentColor else palette.borderSubtle
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("parent_world_cat_${cat.key.lowercase()}")
                            ) {
                                Text(
                                    text = cat.label.en,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    TalkMateTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Card Name (e.g., Mom, Blue Teddy, Grandma's House)",
                        testTag = "world_card_title_input"
                    )

                    TalkMateTextField(
                        value = spokenEn,
                        onValueChange = { spokenEn = it },
                        label = "Custom Spoken Message (English)",
                        testTag = "world_card_spoken_input"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TalkMateTextField(
                            value = spokenTe,
                            onValueChange = { spokenTe = it },
                            label = "Telugu Message (Optional)",
                            modifier = Modifier.weight(1f)
                        )
                        TalkMateTextField(
                            value = spokenHi,
                            onValueChange = { spokenHi = it },
                            label = "Hindi Message (Optional)",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    GradientActionButton(
                        text = if (editingId == 0) "Save to My World" else "Update Photo Card",
                        icon = Icons.Rounded.Check,
                        cornerRadius = 999.dp,
                        enabled = title.isNotBlank(),
                        onClick = {
                            val accentKey = when (selectedCategory) {
                                MyWorldCategory.FAMILY -> AccentPreset.ROSE.key
                                MyWorldCategory.FRIENDS -> AccentPreset.OCEAN.key
                                MyWorldCategory.TEACHERS -> AccentPreset.VIOLET.key
                                MyWorldCategory.FOODS -> AccentPreset.SUNSET.key
                                MyWorldCategory.TOYS -> AccentPreset.SUNSET.key
                                MyWorldCategory.PLACES -> AccentPreset.MINT.key
                            }
                            onSaveCard(
                                editingId,
                                existingPhotoPath,
                                selectedPhotoUri,
                                title,
                                spokenEn.ifBlank { title },
                                spokenTe,
                                spokenHi,
                                selectedCategory.key,
                                selectedCategory.iconKey.key,
                                accentKey
                            ) { success ->
                                if (success) resetForm()
                            }
                        },
                        gradientColors = listOf(SunnyAmber, RadiantPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_world_card_button")
                    )
                }
            }
        }

        item {
            Text(
                text = "SAVED MY WORLD CARDS (${uiState.myWorldCards.size})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentPrimary
            )
        }

        if (uiState.myWorldCards.isEmpty()) {
            item {
                Text(
                    text = "No personal photo cards added yet. Use the form above to turn family & favourite photos into voice cards.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        } else {
            items(uiState.myWorldCards, key = { it.id }) { card ->
                val cat = MyWorldCategory.fromKey(card.categoryKey)
                val photoFile = card.photoPath?.let { File(it) }?.takeIf { it.exists() }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentStart = cat.accentColor,
                    accentEnd = ElectricCyan,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceCardElevated),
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
                                    startColor = cat.accentColor,
                                    endColor = ElectricCyan,
                                    size = 46.dp,
                                    iconSize = 22.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.label.en.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = cat.accentColor
                            )
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "\"${card.spokenMessageEn}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }

                        IconButton(
                            onClick = {
                                editingId = card.id
                                existingPhotoPath = card.photoPath
                                selectedPhotoUri = null
                                title = card.title
                                spokenEn = card.spokenMessageEn
                                spokenTe = card.spokenMessageTe
                                spokenHi = card.spokenMessageHi
                                selectedCategory = cat
                            }
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit card", tint = palette.accentPrimary)
                        }
                        IconButton(
                            onClick = { pendingDeleteCard = card },
                            modifier = Modifier.testTag("delete_world_card_${card.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete card", tint = WarmRose)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    pendingDeleteCard?.let { card ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCard = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete Photo Card?", color = palette.textPrimary) },
            text = {
                Text(
                    "Remove \"${card.title}\" from My World? Its saved card and photo will be deleted.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteCard = null
                        onDeleteCard(card)
                    },
                    modifier = Modifier.testTag("confirm_delete_world_card_button")
                ) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCard = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}
