package com.example.ui.screens.welcome

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.TalkMateCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.LanguageBridgePill
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.viewmodel.TalkMateUiState

@Composable
fun WelcomeScreen(
    uiState: TalkMateUiState,
    onGetStarted: () -> Unit,
    onEnterChildMode: () -> Unit,
    onEnterParentMode: () -> Unit,
    onTalkyTapped: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    accountLabel: String = ""
) {
    val sensory = LocalSensoryConfig.current
    val palette = LocalTalkMatePalette.current
    val calmMode = sensory.calmMode
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_motion")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "talky_float"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    val effectiveFloat = if (calmMode) 0f else floatOffset
    val effectiveHalo = if (calmMode) 1.0f else haloScale
    val language = uiState.activeLanguage

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgTop)
    ) {
        if (palette.isDark) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_bg),
                contentDescription = stringResource(id = R.string.cd_welcome_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.72f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.bgTop.copy(alpha = 0.45f),
                                palette.bgBottom.copy(alpha = 0.28f),
                                palette.bgMid.copy(alpha = 0.85f),
                                palette.bgTop.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.bgTop,
                                palette.bgMid,
                                palette.bgBottom
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Floating top bar with Safe status chip + Language Bridge pill
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surfaceBar.copy(alpha = if (palette.isDark) 0.78f else 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.borderSubtle),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldSuccess.copy(alpha = 0.16f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            EmeraldSuccess.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Safe",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }

                    LanguageBridgePill(
                        activeLanguage = language,
                        locked = false,
                        onSelectLanguage = onLanguageSelected,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Glowing TALKMATE Logo Wordmark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(12.dp, CircleShape, ambientColor = ElectricCyan, spotColor = RadiantPink)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ElectricCyan, RoyalViolet, RadiantPink))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.ExtraBold)) {
                            append("TALK")
                        }
                        withStyle(SpanStyle(color = palette.accentPrimary, fontWeight = FontWeight.ExtraBold)) {
                            append("MATE")
                        }
                    },
                    style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 2.sp),
                    modifier = Modifier.testTag("welcome_logo")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = TalkMateCatalog.tagline.get(language),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
            if (language != AppLanguage.ENGLISH) {
                Text(
                    text = TalkMateCatalog.tagline.en,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accentPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Animated Floating TALKY Companion Orb
            val (talkyHolder, wrappedTalkyClick) = rememberTalkMateTapAction(
                kind = HapticEventKind.BUTTON,
                startColor = ElectricCyan,
                endColor = RadiantPink,
                isSymbol = true,
                onClick = onTalkyTapped
            )
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .trackRootTapCoordinates(talkyHolder)
                    .clickable(onClick = wrappedTalkyClick)
                    .testTag("talky_mascot_hero"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(208.dp)
                        .scale(effectiveHalo)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricCyan.copy(alpha = 0.45f),
                                    RoyalViolet.copy(alpha = 0.34f),
                                    RadiantPink.copy(alpha = 0.16f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .offset(y = effectiveFloat.dp)
                        .size(172.dp)
                        .shadow(22.dp, CircleShape, ambientColor = ElectricCyan, spotColor = RadiantPink)
                        .clip(CircleShape)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(listOf(ElectricCyan, SoftViolet, RadiantPink)),
                            shape = CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_talky_mascot),
                        contentDescription = stringResource(id = R.string.cd_talky_mascot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.surfaceCard.copy(alpha = 0.94f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.2.dp,
                        palette.accentPrimary.copy(alpha = 0.72f)
                    ),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.ttsStatus.isSpeaking) "Talky is speaking…" else "Tap Talky to say Hi!",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GradientActionButton(
                text = stringResource(id = R.string.btn_get_started),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onGetStarted,
                gradientColors = listOf(ElectricCyan, ElectricBlue, RoyalViolet, RadiantPink),
                cornerRadius = 999.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(60.dp)
                    .testTag("get_started_button")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_mode_button"),
                    accentStart = ElectricCyan,
                    accentEnd = SoftViolet,
                    cornerRadius = 26.dp,
                    isHighlighted = true,
                    onClick = onEnterChildMode,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .shadow(10.dp, CircleShape, ambientColor = ElectricCyan, spotColor = ElectricBlue)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricCyan, ElectricBlue)))
                                .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChildCare,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.mode_child_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (uiState.profile.name.isNotBlank()) {
                                    "${uiState.profile.name} • Tap cards to speak"
                                } else {
                                    "Tap cards to speak"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = palette.accentPrimary
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_mode_button"),
                    accentStart = SoftViolet,
                    accentEnd = RadiantPink,
                    cornerRadius = 26.dp,
                    onClick = onEnterParentMode,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .shadow(10.dp, CircleShape, ambientColor = RoyalViolet, spotColor = RadiantPink)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(RoyalViolet, RadiantPink)))
                                .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.mode_parent_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Symbols, voice, SMS & devices",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = RadiantPink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.surfaceCard.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = if (accountLabel.isNotBlank()) {
                        "$accountLabel • ${uiState.profile.name}"
                    } else {
                        "Active Child: ${uiState.profile.name}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${stringResource(id = R.string.app_tagline)} • ${stringResource(id = R.string.creator_credit)}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("welcome_creator_credit")
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
