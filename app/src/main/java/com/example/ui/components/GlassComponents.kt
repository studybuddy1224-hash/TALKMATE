package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleanHands
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FreeBreakfast
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ChangeAlertEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CardIconKey
import com.example.data.model.CommunicationContext
import com.example.data.model.TalkMateCatalog
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.WarmRose
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val sensory = LocalSensoryConfig.current
    val effectiveMotion = sensory.effectiveMotion
    val palette = LocalTalkMatePalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "cosmic_aurora")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (effectiveMotion == com.example.ui.theme.AnimationIntensity.SUBTLE) 13000 else 9000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_drift"
    )
    val effectiveDrift = if (effectiveMotion == AnimationIntensity.OFF) 0.35f else drift
    val glowAlpha = if (palette.isDark) 0.24f else 0.14f
    val ribbonAlpha = when (effectiveMotion) {
        AnimationIntensity.OFF -> if (palette.isDark) 0.07f else 0.05f
        AnimationIntensity.SUBTLE -> if (palette.isDark) 0.11f else 0.08f
        AnimationIntensity.CINEMATIC -> if (palette.isDark) 0.17f else 0.11f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom, palette.bgTop)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(w * (0.15f + 0.12f * effectiveDrift), h * 0.14f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * (0.15f + 0.12f * effectiveDrift), h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RoyalViolet.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(w * (0.85f - 0.1f * effectiveDrift), h * 0.38f),
                    radius = w * 0.76f
                ),
                radius = w * 0.76f,
                center = Offset(w * (0.85f - 0.1f * effectiveDrift), h * 0.38f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RadiantPink.copy(alpha = glowAlpha * 0.65f), Color.Transparent),
                    center = Offset(w * 0.45f, h * (0.86f - 0.06f * effectiveDrift)),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.45f, h * (0.86f - 0.06f * effectiveDrift))
            )

            // UHD luminous aurora silk ribbons
            val wavePhase = (effectiveDrift * PI).toFloat()
            val primaryWave = Path().apply {
                moveTo(-w * 0.1f, h * 0.28f)
                cubicTo(
                    w * 0.26f, h * (0.19f + 0.06f * sin(wavePhase)),
                    w * 0.68f, h * (0.37f - 0.05f * sin(wavePhase)),
                    w * 1.1f, h * 0.24f
                )
            }
            drawPath(
                path = primaryWave,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        ElectricCyan.copy(alpha = ribbonAlpha),
                        SoftViolet.copy(alpha = ribbonAlpha * 0.9f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
            )

            val secondaryWave = Path().apply {
                moveTo(-w * 0.1f, h * 0.72f)
                cubicTo(
                    w * 0.30f, h * (0.80f - 0.05f * sin(wavePhase)),
                    w * 0.72f, h * (0.62f + 0.06f * sin(wavePhase)),
                    w * 1.1f, h * 0.70f
                )
            }
            drawPath(
                path = secondaryWave,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        MintTeal.copy(alpha = ribbonAlpha * 0.75f),
                        RadiantPink.copy(alpha = ribbonAlpha * 0.85f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
            )
        }
        AmbientFloatingBubbles()
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentStart: Color = ElectricCyan,
    accentEnd: Color = SoftViolet,
    cornerRadius: Dp = 24.dp,
    isHighlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    hapticKind: HapticEventKind = HapticEventKind.BUTTON,
    isSymbol: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val sensory = LocalSensoryConfig.current
    val motion = sensory.effectiveMotion
    val osStyle = sensory.osStyle
    val resolvedCorner = when (osStyle) {
        TalkMateOsStyle.IOS -> if (cornerRadius >= 900.dp) cornerRadius else cornerRadius + 4.dp
        TalkMateOsStyle.ANDROID -> if (cornerRadius >= 900.dp) cornerRadius else (cornerRadius - 4.dp).coerceAtLeast(14.dp)
        TalkMateOsStyle.FUSION -> cornerRadius
    }
    val shape = RoundedCornerShape(resolvedCorner)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(
        interactionSource = interactionSource,
        enabled = onClick != null,
        pressedScale = 0.96f
    )
    var tapPulseTick by remember { mutableIntStateOf(0) }
    val tapPopScale = remember { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(tapPulseTick, motion) {
        if (tapPulseTick > 0 && isSymbol && motion != AnimationIntensity.OFF) {
            tapPopScale.snapTo(if (motion == AnimationIntensity.CINEMATIC) 1.045f else 1.02f)
            tapPopScale.animateTo(1f, animationSpec = tween(200))
        }
    }

    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = hapticKind,
        startColor = accentStart,
        endColor = accentEnd,
        isSymbol = isSymbol,
        onClick = {
            if (isSymbol) tapPulseTick++
            onClick?.invoke()
        }
    )

    val borderBrush = when {
        isHighlighted -> Brush.linearGradient(
            listOf(
                accentStart,
                Color.White.copy(alpha = if (palette.isDark) 0.72f else 0.92f),
                accentEnd,
                RadiantPink
            )
        )
        osStyle == TalkMateOsStyle.IOS -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.42f else 0.92f),
                accentStart.copy(alpha = if (palette.isDark) 0.35f else 0.45f),
                Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.78f)
            )
        )
        osStyle == TalkMateOsStyle.ANDROID -> Brush.linearGradient(
            listOf(
                accentStart.copy(alpha = if (palette.isDark) 0.60f else 0.75f),
                palette.borderSubtle,
                accentEnd.copy(alpha = if (palette.isDark) 0.48f else 0.62f)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.30f else 0.80f),
                accentStart.copy(alpha = if (palette.isDark) 0.48f else 0.65f),
                palette.borderSubtle,
                accentEnd.copy(alpha = if (palette.isDark) 0.38f else 0.55f)
            )
        )
    }

    val surfaceBrush = if (palette.isDark) {
        when (osStyle) {
            TalkMateOsStyle.IOS -> Brush.linearGradient(
                colors = listOf(
                    if (isHighlighted) palette.surfaceCardElevated.copy(alpha = 0.86f) else palette.surfaceCard.copy(alpha = 0.74f),
                    if (isHighlighted) accentStart.copy(alpha = 0.16f) else palette.surfaceBar.copy(alpha = 0.78f)
                )
            )
            TalkMateOsStyle.ANDROID -> Brush.linearGradient(
                colors = listOf(
                    if (isHighlighted) palette.surfaceCardElevated else palette.surfaceCard,
                    if (isHighlighted) palette.bgBottom else palette.surfaceBar
                )
            )
            TalkMateOsStyle.FUSION -> Brush.linearGradient(
                colors = listOf(
                    if (isHighlighted) palette.surfaceCardElevated.copy(alpha = 0.96f) else palette.surfaceCard.copy(alpha = 0.88f),
                    if (isHighlighted) palette.bgBottom.copy(alpha = 0.92f) else palette.surfaceBar.copy(alpha = 0.90f)
                )
            )
        }
    } else {
        Brush.linearGradient(
            colors = listOf(
                if (isHighlighted) Color.White else Color.White.copy(alpha = if (osStyle == TalkMateOsStyle.IOS) 0.88f else 0.97f),
                if (isHighlighted) accentStart.copy(alpha = 0.12f) else palette.surfaceCardElevated
            )
        )
    }

    val clickModifier = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .trackRootTapCoordinates(tapHolder)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accentStart),
                onClick = wrappedOnClick
            )
    } else {
        Modifier
    }

    val strokeWidth = when {
        isHighlighted || palette.highContrast -> 1.8.dp
        osStyle == TalkMateOsStyle.IOS -> 0.9.dp
        osStyle == TalkMateOsStyle.ANDROID -> 1.4.dp
        else -> 1.2.dp
    }
    val combinedScale = pressScale * tapPopScale.value
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = combinedScale
                scaleY = combinedScale
            }
            .shadow(
                elevation = if (isHighlighted) 18.dp else if (osStyle == TalkMateOsStyle.ANDROID) 6.dp else if (palette.isDark) 10.dp else 5.dp,
                shape = shape,
                ambientColor = accentStart.copy(alpha = 0.32f),
                spotColor = accentEnd.copy(alpha = 0.32f)
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(
                width = strokeWidth,
                brush = borderBrush,
                shape = shape
            )
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    gradientColors: List<Color> = listOf(ElectricCyan, RoyalViolet, RadiantPink),
    enabled: Boolean = true,
    cornerRadius: Dp = 24.dp
) {
    val palette = LocalTalkMatePalette.current
    val osStyle = LocalSensoryConfig.current.osStyle
    val resolvedCorner = when (osStyle) {
        TalkMateOsStyle.IOS -> if (cornerRadius >= 900.dp) cornerRadius else maxOf(cornerRadius, 28.dp)
        TalkMateOsStyle.ANDROID -> if (cornerRadius >= 900.dp) 22.dp else minOf(cornerRadius, 18.dp)
        TalkMateOsStyle.FUSION -> cornerRadius
    }
    val shape = RoundedCornerShape(resolvedCorner)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(
        interactionSource = interactionSource,
        enabled = enabled,
        pressedScale = 0.96f
    )
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = gradientColors.firstOrNull() ?: ElectricCyan,
        endColor = gradientColors.lastOrNull() ?: RoyalViolet,
        isSymbol = false,
        onClick = onClick
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = gradientColors.first().copy(alpha = 0.50f),
                spotColor = gradientColors.last().copy(alpha = 0.50f)
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(gradientColors)
                } else {
                    Brush.horizontalGradient(listOf(palette.surfaceCardElevated, palette.surfaceCard))
                }
            )
            .border(
                width = if (osStyle == TalkMateOsStyle.IOS) 0.9.dp else 1.2.dp,
                color = Color.White.copy(alpha = if (enabled) 0.42f else 0.16f),
                shape = shape
            )
            .then(if (enabled) Modifier.trackRootTapCoordinates(tapHolder) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = wrappedOnClick
            )
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else palette.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Color.White else palette.textSecondary.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FloatingGlassHeaderBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backTestTag: String? = null,
    accentColor: Color = ElectricCyan,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val palette = LocalTalkMatePalette.current
    val osStyle = LocalSensoryConfig.current.osStyle
    val shape = RoundedCornerShape(
        when (osStyle) {
            TalkMateOsStyle.IOS -> 30.dp
            TalkMateOsStyle.ANDROID -> 18.dp
            TalkMateOsStyle.FUSION -> 24.dp
        }
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = shape,
            color = palette.surfaceBar.copy(
                alpha = when (osStyle) {
                    TalkMateOsStyle.IOS -> if (palette.isDark) 0.76f else 0.88f
                    TalkMateOsStyle.ANDROID -> if (palette.isDark) 0.96f else 0.98f
                    TalkMateOsStyle.FUSION -> if (palette.isDark) 0.86f else 0.94f
                }
            ),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.55f),
                        palette.borderSubtle,
                        SoftViolet.copy(alpha = 0.45f)
                    )
                )
            ),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingIconOrbButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    accentColor = accentColor,
                    modifier = if (backTestTag != null) Modifier.testTag(backTestTag) else Modifier
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailingContent != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = trailingContent
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingIconOrbButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan,
    containerColor: Color? = null,
    tint: Color? = null,
    size: Dp = 44.dp
) {
    val palette = LocalTalkMatePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(interactionSource = interactionSource, pressedScale = 0.92f)
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = accentColor,
        endColor = SoftViolet,
        isSymbol = false,
        onClick = onClick
    )
    val shape = CircleShape
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .size(size)
            .shadow(8.dp, shape, ambientColor = accentColor.copy(alpha = 0.35f), spotColor = accentColor.copy(alpha = 0.35f))
            .clip(shape)
            .background(containerColor ?: palette.surfaceCardElevated.copy(alpha = 0.92f))
            .border(1.2.dp, accentColor.copy(alpha = 0.55f), shape)
            .trackRootTapCoordinates(tapHolder)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accentColor),
                onClick = wrappedOnClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: palette.textPrimary,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun VisualStatusChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalTalkMatePalette.current
    val shape = RoundedCornerShape(999.dp)
    val (chipHolder, wrappedChipClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = color,
        endColor = SoftViolet,
        onClick = { onClick?.invoke() }
    )
    Surface(
        onClick = wrappedChipClick,
        enabled = onClick != null,
        shape = shape,
        color = color.copy(alpha = if (palette.isDark) 0.18f else 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.62f)),
        modifier = if (onClick != null) modifier.trackRootTapCoordinates(chipHolder) else modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ExpandableHelpPill(
    label: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Info,
    accentColor: Color = ElectricCyan,
    initiallyExpanded: Boolean = false
) {
    val palette = LocalTalkMatePalette.current
    var expanded by rememberSaveable(label) { mutableStateOf(initiallyExpanded) }
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = accentColor,
        endColor = SoftViolet,
        onClick = { expanded = !expanded }
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = wrappedOnClick,
            shape = RoundedCornerShape(999.dp),
            color = palette.surfaceCardElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .trackRootTapCoordinates(tapHolder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Hide details" else "Show details",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceCardElevated.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

fun iconForCardKey(key: CardIconKey): ImageVector = when (key) {
    CardIconKey.HUNGRY -> Icons.Rounded.Restaurant
    CardIconKey.THIRSTY -> Icons.Rounded.LocalDrink
    CardIconKey.WATER -> Icons.Rounded.WaterDrop
    CardIconKey.FOOD -> Icons.Rounded.LunchDining
    CardIconKey.PLAY -> Icons.Rounded.Toys
    CardIconKey.SLEEP -> Icons.Rounded.Bedtime
    CardIconKey.TOILET -> Icons.Rounded.Wc
    CardIconKey.PARENT -> Icons.Rounded.FamilyRestroom
    CardIconKey.BREAK -> Icons.Rounded.SelfImprovement
    CardIconKey.OUTSIDE -> Icons.Rounded.Park
    CardIconKey.TOY -> Icons.Rounded.Toys
    CardIconKey.HOME -> Icons.Rounded.Home
    CardIconKey.SCHOOL -> Icons.Rounded.School
    CardIconKey.MEDICAL -> Icons.Rounded.LocalHospital
    CardIconKey.TRAVEL -> Icons.Rounded.DirectionsCar
    CardIconKey.HELP -> Icons.Rounded.Support
    CardIconKey.COME_HERE -> Icons.Rounded.WavingHand
    CardIconKey.UNCOMFORTABLE -> Icons.Rounded.SentimentDissatisfied
    CardIconKey.QUIET -> Icons.Rounded.Spa
    CardIconKey.WAKE_UP -> Icons.Rounded.WbSunny
    CardIconKey.BRUSH_TEETH -> Icons.Rounded.CleanHands
    CardIconKey.BREAKFAST -> Icons.Rounded.FreeBreakfast
    CardIconKey.LUNCH -> Icons.Rounded.LunchDining
    CardIconKey.HOMEWORK -> Icons.AutoMirrored.Rounded.MenuBook
    CardIconKey.DINNER -> Icons.Rounded.Restaurant
    CardIconKey.FAMILY -> Icons.Rounded.FamilyRestroom
    CardIconKey.FRIENDS -> Icons.Rounded.Groups
    CardIconKey.MUSIC -> Icons.Rounded.MusicNote
    CardIconKey.BOOK -> Icons.AutoMirrored.Rounded.MenuBook
    CardIconKey.HEADPHONES -> Icons.Rounded.Headphones
    CardIconKey.STAR -> Icons.Rounded.Star
    CardIconKey.HEART -> Icons.Rounded.Favorite
    CardIconKey.CHAT -> Icons.AutoMirrored.Rounded.Chat
    CardIconKey.PERSON -> Icons.Rounded.Person
    CardIconKey.CHECK -> Icons.Rounded.CheckCircle
}

@Composable
fun TalkMateIconBadge(
    iconKey: CardIconKey,
    startColor: Color,
    endColor: Color,
    size: Dp = 54.dp,
    iconSize: Dp = 28.dp,
    contentDescription: String? = null
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(8.dp, CircleShape, ambientColor = startColor, spotColor = endColor)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconForCardKey(iconKey),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun ActiveMessageStrip(
    message: String,
    subtitle: String,
    queueCount: Int,
    isSpeaking: Boolean,
    onRepeat: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    val motion = LocalSensoryConfig.current.effectiveMotion
    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking && motion != com.example.ui.theme.AnimationIntensity.OFF) {
            if (motion == com.example.ui.theme.AnimationIntensity.CINEMATIC) 1.12f else 1.05f
        } else 1f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    AnimatedVisibility(
        visible = message.isNotBlank(),
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_message_strip"),
            accentStart = if (isSpeaking) EmeraldBright else palette.accentPrimary,
            accentEnd = if (isSpeaking) palette.accentPrimary else RadiantPink,
            cornerRadius = 22.dp,
            isHighlighted = isSpeaking,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (orbHolder, wrappedOrbClick) = rememberTalkMateTapAction(
                    kind = HapticEventKind.BUTTON,
                    startColor = EmeraldBright,
                    endColor = ElectricCyan,
                    onClick = onRepeat
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(if (isSpeaking) pulse else 1f)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (isSpeaking) listOf(EmeraldBright, ElectricCyan)
                                else listOf(ElectricCyan, RoyalViolet)
                            )
                        )
                        .trackRootTapCoordinates(orbHolder)
                        .clickable(onClick = wrappedOrbClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Speak message",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (isSpeaking) {
                        Text(
                            text = "Speaking aloud…",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                    } else if (queueCount > 1) {
                        Text(
                            text = "$queueCount phrases combined • Tap Repeat",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                val (repeatHolder, wrappedRepeatClick) = rememberTalkMateTapAction(
                    kind = HapticEventKind.BUTTON,
                    startColor = palette.accentPrimary,
                    endColor = SoftViolet,
                    onClick = onRepeat
                )
                Surface(
                    onClick = wrappedRepeatClick,
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accentPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .trackRootTapCoordinates(repeatHolder)
                        .testTag("repeat_message_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Repeat",
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Repeat",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }
                }
                val (clearHolder, wrappedClearClick) = rememberTalkMateTapAction(
                    kind = HapticEventKind.BUTTON,
                    startColor = RadiantPink,
                    endColor = SoftViolet,
                    onClick = onClear
                )
                IconButton(
                    onClick = wrappedClearClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .trackRootTapCoordinates(clearHolder)
                        .testTag("clear_message_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear message",
                        tint = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun QuickResponseBar(
    language: AppLanguage,
    lastSelected: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    val osStyle = LocalSensoryConfig.current.osStyle
    val dockShape = RoundedCornerShape(
        when (osStyle) {
            TalkMateOsStyle.IOS -> 34.dp
            TalkMateOsStyle.ANDROID -> 20.dp
            TalkMateOsStyle.FUSION -> 28.dp
        }
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_response_bar"),
            shape = dockShape,
            color = palette.surfaceBar.copy(
                alpha = when (osStyle) {
                    TalkMateOsStyle.IOS -> if (palette.isDark) 0.80f else 0.90f
                    TalkMateOsStyle.ANDROID -> if (palette.isDark) 0.97f else 0.99f
                    TalkMateOsStyle.FUSION -> if (palette.isDark) 0.90f else 0.96f
                }
            ),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        EmeraldBright.copy(alpha = 0.55f),
                        ElectricCyan.copy(alpha = 0.55f),
                        SunnyAmber.copy(alpha = 0.55f)
                    )
                )
            ),
            shadowElevation = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickResponseButton(
                    label = TalkMateCatalog.quickYes.get(language),
                    subLabel = if (language != AppLanguage.ENGLISH) "YES" else null,
                    icon = Icons.Rounded.Check,
                    startColor = EmeraldSuccess,
                    endColor = EmeraldBright,
                    isActive = lastSelected == "YES",
                    onClick = { onSelect("YES") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_yes_button")
                )
                QuickResponseButton(
                    label = TalkMateCatalog.quickNo.get(language),
                    subLabel = if (language != AppLanguage.ENGLISH) "NO" else null,
                    icon = Icons.Rounded.Close,
                    startColor = WarmRose,
                    endColor = SoftCoral,
                    isActive = lastSelected == "NO",
                    onClick = { onSelect("NO") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_no_button")
                )
                QuickResponseButton(
                    label = TalkMateCatalog.quickNotSure.get(language),
                    subLabel = if (language != AppLanguage.ENGLISH) "NOT SURE" else null,
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    startColor = DeepAmber,
                    endColor = SunnyAmber,
                    isActive = lastSelected == "NOT_SURE",
                    onClick = { onSelect("NOT_SURE") },
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("quick_not_sure_button")
                )
            }
        }
    }
}

@Composable
private fun QuickResponseButton(
    label: String,
    subLabel: String?,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(interactionSource = interactionSource, pressedScale = 0.94f)
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.SYMBOL,
        startColor = startColor,
        endColor = endColor,
        isSymbol = true,
        onClick = onClick
    )
    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (isActive) 14.dp else 6.dp,
                shape = shape,
                ambientColor = startColor,
                spotColor = endColor
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        startColor.copy(alpha = if (isActive) 1f else 0.92f),
                        endColor.copy(alpha = if (isActive) 1f else 0.86f)
                    )
                )
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = Color.White.copy(alpha = if (isActive) 0.95f else 0.38f),
                shape = shape
            )
            .trackRootTapCoordinates(tapHolder)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = wrappedOnClick
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ContextSwitchRow(
    activeContext: CommunicationContext,
    language: AppLanguage,
    onSelectContext: (CommunicationContext) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("context_switch_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(CommunicationContext.entries) { ctx ->
            val selected = ctx == activeContext
            val shape = RoundedCornerShape(16.dp)
            val (ctxHolder, wrappedCtxClick) = rememberTalkMateTapAction(
                kind = HapticEventKind.NAVIGATION,
                startColor = ctx.startColor,
                endColor = ctx.endColor,
                onClick = { onSelectContext(ctx) }
            )
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(ctx.startColor, ctx.endColor))
                        } else {
                            Brush.horizontalGradient(
                                listOf(palette.surfaceCard, palette.surfaceCardElevated)
                            )
                        }
                    )
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) Color.White.copy(alpha = 0.7f) else palette.borderSubtle,
                        shape = shape
                    )
                    .trackRootTapCoordinates(ctxHolder)
                    .clickable(onClick = wrappedCtxClick)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("context_chip_${ctx.key.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = iconForCardKey(ctx.iconKey),
                    contentDescription = null,
                    tint = if (selected) Color.White else ctx.startColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ctx.label.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Color.White else palette.textPrimary
                )
            }
        }
    }
}

@Composable
fun LanguageBridgePill(
    activeLanguage: AppLanguage,
    locked: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    val shape = RoundedCornerShape(16.dp)
    LazyRow(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceCard.copy(alpha = 0.92f))
            .border(1.dp, palette.accentSecondary.copy(alpha = 0.45f), shape)
            .padding(3.dp)
            .testTag("language_bridge_pill"),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(AppLanguage.entries) { lang ->
            val selected = lang == activeLanguage
            val (langHolder, wrappedLangClick) = rememberTalkMateTapAction(
                kind = HapticEventKind.NAVIGATION,
                startColor = ElectricCyan,
                endColor = RoyalViolet,
                onClick = { onSelectLanguage(lang) }
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (selected) Brush.horizontalGradient(listOf(ElectricCyan, RoyalViolet))
                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .then(if (!locked) Modifier.trackRootTapCoordinates(langHolder) else Modifier)
                    .clickable(enabled = !locked, onClick = wrappedLangClick)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("lang_pill_${lang.code}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.shortBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Color.White else palette.textSecondary.copy(alpha = if (locked) 0.45f else 0.9f)
                )
            }
        }
    }
}

@Composable
fun ChangeAlertBanner(
    alert: ChangeAlertEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTalkMatePalette.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("change_alert_banner"),
        accentStart = SunnyAmber,
        accentEnd = RadiantPink,
        cornerRadius = 20.dp,
        isHighlighted = true,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(SunnyAmber, RadiantPink))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Routine Change Alert",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CHANGE ALERT • ${alert.timeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepAmber
                )
                Text(
                    text = "${alert.usualActivity} → ${alert.newActivity}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "View change story",
                tint = DeepAmber
            )
        }
    }
}

@Composable
fun ChangeAlertModal(
    alert: ChangeAlertEntity,
    onSpeak: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("change_alert_dialog"),
            accentStart = SunnyAmber,
            accentEnd = RadiantPink,
            cornerRadius = 28.dp,
            isHighlighted = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(SunnyAmber, RadiantPink))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Routine Change Story",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepAmber
                        )
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceCardElevated,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "USUALLY (${alert.timeLabel})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = alert.usualActivity,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textPrimary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(palette.borderSubtle)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = DeepAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "TODAY INSTEAD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepAmber
                                )
                                Text(
                                    text = alert.newActivity,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }

                if (alert.reassuranceMessage.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSuccess.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = alert.reassuranceMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientActionButton(
                        text = "Speak",
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = onSpeak,
                        gradientColors = listOf(ElectricCyan, RoyalViolet),
                        modifier = Modifier.weight(1f)
                    )
                    val (dismissHolder, wrappedDismissClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = EmeraldSuccess,
                        endColor = EmeraldBright,
                        onClick = onDismiss
                    )
                    Button(
                        onClick = wrappedDismissClick,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .trackRootTapCoordinates(dismissHolder)
                    ) {
                        Text("I Understand", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
