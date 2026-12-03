package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.LocalSensoryConfig
import kotlinx.coroutines.delay

@Composable
fun rememberFloatingPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f
): Float {
    val motion = LocalSensoryConfig.current.effectiveMotion
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetScale = if (enabled && isPressed && motion != AnimationIntensity.OFF) pressedScale else 1f
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (motion == AnimationIntensity.OFF) {
            tween(durationMillis = 0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "floating_press_scale"
    )
    return animatedScale
}

@Composable
fun TalkMateFloatingLevitation(
    modifier: Modifier = Modifier,
    amplitudeDp: Float = 5f,
    durationMillis: Int = 2600,
    content: @Composable () -> Unit
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    val offsetY = if (motion != AnimationIntensity.OFF) {
        val factor = if (motion == AnimationIntensity.CINEMATIC) 1f else 0.45f
        val transition = rememberInfiniteTransition(label = "floating_levitation")
        val anim by transition.animateFloat(
            initialValue = -amplitudeDp * factor,
            targetValue = amplitudeDp * factor,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "levitation_y"
        )
        anim
    } else {
        0f
    }

    Box(
        modifier = modifier.graphicsLayer {
            translationY = offsetY.dp.toPx()
        }
    ) {
        content()
    }
}

@Composable
fun TalkMateStaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    if (motion == AnimationIntensity.OFF) {
        Box(modifier = modifier) { content() }
        return
    }

    val progress = remember(index) { Animatable(0f) }
    LaunchedEffect(index, motion) {
        val staggerMs = ((index.coerceIn(0, 8)) * if (motion == AnimationIntensity.CINEMATIC) 38L else 20L)
        if (staggerMs > 0L) delay(staggerMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = if (motion == AnimationIntensity.CINEMATIC) Spring.StiffnessMediumLow else Spring.StiffnessMedium
            )
        )
    }

    val translateOffset = if (motion == AnimationIntensity.CINEMATIC) 24f else 10f
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = 0.2f + 0.8f * p
            translationY = (1f - p) * translateOffset
            val s = if (motion == AnimationIntensity.CINEMATIC) 0.96f + 0.04f * p else 1f
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

@Composable
fun TalkMateRadarPulse(
    active: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    val progress = if (active && motion != AnimationIntensity.OFF) {
        val transition = rememberInfiniteTransition(label = "radar_pulse")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (motion == AnimationIntensity.CINEMATIC) 1500 else 2100,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_wave"
        )
        anim
    } else {
        0f
    }

    Canvas(modifier = modifier.size(size)) {
        val minDim = this.size.minDimension
        val baseRadius = minDim * 0.22f
        drawCircle(
            color = color.copy(alpha = if (active) 0.32f else 0.16f),
            radius = baseRadius
        )
        if (active) {
            if (motion == AnimationIntensity.OFF) {
                drawCircle(
                    color = color.copy(alpha = 0.45f),
                    radius = minDim * 0.42f,
                    style = Stroke(width = 2.dp.toPx())
                )
            } else {
                val r1 = baseRadius + (minDim * 0.48f - baseRadius) * progress
                val a1 = (1f - progress) * 0.65f
                drawCircle(
                    color = color.copy(alpha = a1),
                    radius = r1,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                if (motion == AnimationIntensity.CINEMATIC) {
                    val second = (progress + 0.5f) % 1f
                    val r2 = baseRadius + (minDim * 0.48f - baseRadius) * second
                    val a2 = (1f - second) * 0.45f
                    drawCircle(
                        color = color.copy(alpha = a2),
                        radius = r2,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun TalkMateEqualizerBars(
    isPlaying: Boolean,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 5
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    val infiniteTransition = rememberInfiniteTransition(label = "eq_bars")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )

    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val staticHeights = listOf(0.45f, 0.8f, 0.6f, 0.95f, 0.55f)
        repeat(barCount) { index ->
            val fraction = when {
                !isPlaying -> 0.24f
                motion == AnimationIntensity.OFF -> staticHeights[index % staticHeights.size]
                else -> {
                    val amplitude = if (motion == AnimationIntensity.CINEMATIC) 0.36f else 0.18f
                    val wave = kotlin.math.sin((phase + index * 1.15f).toDouble()).toFloat()
                    (0.58f + amplitude * wave).coerceIn(0.22f, 1f)
                }
            }
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.verticalGradient(listOf(accentStart, accentEnd)))
            )
        }
    }
}

@Composable
fun TalkMateBreathingHalo(
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    content: @Composable () -> Unit
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    val scale = if (isActive && motion != AnimationIntensity.OFF) {
        val transition = rememberInfiniteTransition(label = "breathing_halo")
        val target = if (motion == AnimationIntensity.CINEMATIC) 1.09f else 1.04f
        val anim by transition.animateFloat(
            initialValue = 0.98f,
            targetValue = target,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_scale"
        )
        anim
    } else {
        1f
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isActive) 0.36f else 0.16f),
                        Color.Transparent
                    )
                ),
                radius = this.size.minDimension / 2f
            )
        }
        content()
    }
}
