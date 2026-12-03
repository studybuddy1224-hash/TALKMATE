package com.example.ui.screens.parent

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.SurveySpec
import com.example.data.model.TalkMateExtendedCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.TalkMateUiState
import java.text.DateFormat
import java.util.Date

@Composable
fun ParentSurveysSection(
    uiState: TalkMateUiState,
    onSubmitSurvey: (SurveySpec, Int, String, String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var activeSurvey by remember { mutableStateOf(TalkMateExtendedCatalog.surveyCatalog.first()) }
    var starRating by remember { mutableIntStateOf(5) }
    var selectedChoice by remember(activeSurvey) { mutableStateOf(activeSurvey.choices.first()) }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_surveys_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TalkMateExtendedCatalog.surveyCatalog) { spec ->
                    val selected = spec.id == activeSurvey.id
                    Surface(
                        onClick = { activeSurvey = spec },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                        border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                        shadowElevation = if (selected) 6.dp else 0.dp,
                        modifier = Modifier.testTag("survey_chip_${spec.id}")
                    ) {
                        Text(
                            text = spec.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SunnyAmber,
                accentEnd = ElectricCyan,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(activeSurvey.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(activeSurvey.prompt, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            IconButton(onClick = { starRating = star }) {
                                Icon(
                                    imageVector = if (star <= starRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star stars",
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    activeSurvey.choices.forEach { choice ->
                        val picked = choice == selectedChoice
                        Surface(
                            onClick = { selectedChoice = choice },
                            shape = RoundedCornerShape(20.dp),
                            color = if (picked) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCardElevated,
                            border = BorderStroke(1.2.dp, if (picked) palette.accentPrimary else palette.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(choice, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.padding(14.dp))
                        }
                    }

                    TalkMateTextField(notes, { notes = it }, "Additional Comments (Optional)", singleLine = false)

                    GradientActionButton(
                        text = "Submit Survey Response",
                        icon = Icons.Rounded.Check,
                        onClick = {
                            onSubmitSurvey(activeSurvey, starRating, selectedChoice, notes)
                            notes = ""
                        },
                        gradientColors = listOf(SunnyAmber, ElectricCyan),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("submit_survey_button")
                    )
                }
            }
        }

        item { Text("SUBMISSION HISTORY (${uiState.surveySubmissions.size})", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary) }

        items(uiState.surveySubmissions, key = { it.id }) { sub ->
            GlassCard(modifier = Modifier.fillMaxWidth(), accentStart = EmeraldBright, accentEnd = ElectricBlue, cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(sub.surveyTitle, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${sub.rating}/5 ★", style = MaterialTheme.typography.labelMedium, color = SunnyAmber)
                    }
                    Text("Selected: ${sub.multipleChoiceAnswer}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    if (sub.writtenFeedback.isNotBlank()) {
                        Text("\"${sub.writtenFeedback}\"", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    }
                    Text(DateFormat.getDateTimeInstance().format(Date(sub.createdAt)), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
        }
    }
}

@Composable
fun ParentFeedbackCentreSection(
    uiState: TalkMateUiState,
    onSubmitFeedback: (String, String, Uri?, String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var selectedCategory by remember { mutableStateOf(TalkMateExtendedCatalog.feedbackCategories.first()) }
    var description by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val screenshotPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) attachedUri = uri }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_feedback_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = RadiantPink,
                accentEnd = RoyalViolet,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Feedback & Support Centre", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TalkMateExtendedCatalog.feedbackCategories) { cat ->
                            val selected = cat.id == selectedCategory.id
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) RadiantPink.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.2.dp, if (selected) RadiantPink else palette.borderSubtle)
                            ) {
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Text(selectedCategory.hint, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

                    TalkMateTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Describe your feedback, suggestion, or issue",
                        singleLine = false,
                        testTag = "feedback_description_input"
                    )

                    Surface(
                        onClick = { screenshotPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = palette.accentPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (attachedUri != null) "Screenshot attached (tap to change)" else "Attach Optional Screenshot (Photo Picker)",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary
                            )
                        }
                    }

                    GradientActionButton(
                        text = "Submit Feedback",
                        icon = Icons.Rounded.Check,
                        enabled = description.trim().length >= 3,
                        onClick = {
                            onSubmitFeedback(
                                selectedCategory.title,
                                description,
                                attachedUri,
                                attachedUri?.lastPathSegment.orEmpty()
                            )
                            description = ""
                            attachedUri = null
                        },
                        gradientColors = listOf(RadiantPink, RoyalViolet),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("submit_feedback_button")
                    )
                }
            }
        }

        item { Text("FEEDBACK HISTORY (${uiState.feedbackItems.size})", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary) }

        items(uiState.feedbackItems, key = { it.id }) { fb ->
            GlassCard(modifier = Modifier.fillMaxWidth(), accentStart = palette.accentPrimary, accentEnd = RadiantPink, cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(fb.category, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text(fb.status, style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                    }
                    Text(fb.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    if (fb.attachmentName.isNotBlank()) {
                        Text("Attachment: ${fb.attachmentName}", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                    }
                    Text(DateFormat.getDateTimeInstance().format(Date(fb.createdAt)), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
        }
    }
}
