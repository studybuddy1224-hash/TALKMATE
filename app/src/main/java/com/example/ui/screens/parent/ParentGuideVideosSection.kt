package com.example.ui.screens.parent

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.data.model.GuideVideoTopic
import com.example.data.model.TalkMateExtendedCatalog
import com.example.data.remote.ElevenLabsClient
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun ParentGuideVideosSection(
    uiState: TalkMateUiState,
    onAttachGuideVideo: (String, String, Boolean) -> Unit,
    onClearGuideVideo: (String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var searchQuery by remember { mutableStateOf("") }
    var inspectingTopic by remember { mutableStateOf<GuideVideoTopic?>(null) }
    var pickingForTopicId by remember { mutableStateOf<String?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val topicId = pickingForTopicId
        if (uri != null && topicId != null) {
            onAttachGuideVideo(topicId, uri.toString(), true)
        }
        pickingForTopicId = null
    }

    val filtered = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) TalkMateExtendedCatalog.guideVideoTopics
        else TalkMateExtendedCatalog.guideVideoTopics.filter {
            it.title.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_guide_videos_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TalkMateTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search 12 Parent Guides, Transcripts & Videos",
                testTag = "guide_videos_search_input"
            )
        }

        items(filtered, key = { it.id }) { topic ->
            val attachment = uiState.guideVideoAttachments.firstOrNull { it.topicId == topic.id }
            GlassCard(
                onClick = { inspectingTopic = topic },
                modifier = Modifier.fillMaxWidth().testTag("guide_topic_${topic.id}"),
                accentStart = SoftViolet,
                accentEnd = ElectricCyan,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val orbStart = if (attachment != null) EmeraldSuccess else SoftViolet
                    val orbEnd = if (attachment != null) EmeraldBright else ElectricCyan
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = orbStart, spotColor = orbEnd)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(orbStart, orbEnd)))
                            .border(1.2.dp, Color.White.copy(alpha = 0.42f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${topic.category.uppercase()} • ${topic.durationLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary
                        )
                        Text(topic.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(topic.summary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            text = if (attachment != null) "Video linked & playable" else "Step-by-step guide & transcript ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (attachment != null) EmeraldBright else SunnyAmber
                        )
                    }
                }
            }
        }
    }

    inspectingTopic?.let { topic ->
        val attachment = uiState.guideVideoAttachments.firstOrNull { it.topicId == topic.id }
        var urlInput by remember(topic.id, attachment) {
            mutableStateOf(if (attachment != null && !attachment.isLocalFile) attachment.videoSourceUri else "")
        }

        Dialog(onDismissRequest = { inspectingTopic = null }) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SoftViolet,
                accentEnd = ElectricCyan,
                cornerRadius = 26.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(topic.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text("${topic.category} • ${topic.durationLabel}", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)

                    if (attachment != null) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(attachment.videoSourceUri))
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    start()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        ExpandableHelpPill(
                            label = "Video Guide Info",
                            body = "No video file attached yet. Follow the complete step-by-step instructions below, or attach a local MP4/URL.",
                            accentColor = SunnyAmber
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        GradientActionButton(
                            text = "Pick Video",
                            icon = Icons.Rounded.VideoLibrary,
                            onClick = {
                                pickingForTopicId = topic.id
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            gradientColors = listOf(ElectricCyan, ElectricBlue),
                            cornerRadius = 999.dp,
                            modifier = Modifier.weight(1f)
                        )
                        if (attachment != null) {
                            IconButton(onClick = { onClearGuideVideo(topic.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove video link", tint = WarmRose)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        TalkMateTextField(urlInput, { urlInput = it }, "Optional HTTPS MP4 URL", modifier = Modifier.weight(1f))
                        TextButton(
                            enabled = ElevenLabsClient.isValidEndpointUrl(urlInput),
                            onClick = { onAttachGuideVideo(topic.id, urlInput.trim(), false) }
                        ) { Text("Link") }
                    }

                    Text("STEP-BY-STEP INSTRUCTIONS", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                    topic.steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    }

                    Text("CAPTIONS / TRANSCRIPT", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                    Text(topic.transcript, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

                    TextButton(
                        onClick = { inspectingTopic = null },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Close", color = palette.accentPrimary) }
                }
            }
        }
    }
}
