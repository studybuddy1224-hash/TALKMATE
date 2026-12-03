package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalSensoryConfig
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

data class BubbleParticleSeed(
    val id: Long,
    val originX: Float,
    val originY: Float,
    val createdFrameNs: Long,
    val durationMs: Long,
    val driftX: Float,
    val riseY: Float,
    val startRadiusPx: Float,
    val maxRadiusPx: Float,
    val color: Color,
    val secondaryColor: Color,
    val swayPhase: Float,
    val isRing: Boolean,
    val baseAlpha: Float
)

data class BubbleRenderFrame(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float
)

fun generateBubbleBurstParticles(
    origin: Offset,
    startColor: Color,
    endColor: Color,
    isSymbol: Boolean,
    seed: Int,
    nowNs: Long = 0L,
    densityScale: Float = 2.5f,
    motionIntensity: AnimationIntensity = AnimationIntensity.CINEMATIC
): List<BubbleParticleSeed> {
    if (motionIntensity == AnimationIntensity.OFF) return emptyList()
    if (origin == Offset.Unspecified || !origin.x.isFinite() || !origin.y.isFinite()) return emptyList()

    val isSubtle = motionIntensity == AnimationIntensity.SUBTLE
    val bubbleCount = when {
        isSubtle && isSymbol -> 4
        isSubtle -> 3
        isSymbol -> 6
        else -> 4
    }
    val alphaFactor = if (isSubtle) 0.58f else 0.88f
    val riseScale = if (isSubtle) 0.72f else 1.0f

    val particles = ArrayList<BubbleParticleSeed>(bubbleCount + 1)

    // Soft circular ripple expanding from exact tap point
    particles += BubbleParticleSeed(
        id = (seed.toLong() shl 8) or 0L,
        originX = origin.x,
        originY = origin.y,
        createdFrameNs = nowNs,
        durationMs = if (isSymbol) 460L else 380L,
        driftX = 0f,
        riseY = 0f,
        startRadiusPx = 6f * densityScale,
        maxRadiusPx = (if (isSymbol) 64f else 48f) * densityScale * riseScale,
        color = startColor,
        secondaryColor = endColor,
        swayPhase = 0f,
        isRing = true,
        baseAlpha = 0.55f * alphaFactor
    )

    val palette = listOf(
        startColor,
        endColor,
        ElectricCyan,
        SoftViolet,
        RadiantPink,
        MintTeal
    )

    for (i in 0 until bubbleCount) {
        val ratio = (i + 0.5f) / bubbleCount.toFloat()
        val spreadAngle = (-0.82f + 1.64f * ratio) + (((seed + i * 37) % 11) - 5) * 0.05f
        val horizontalSpread = sin(spreadAngle) * (if (isSymbol) 54f else 38f) * densityScale * riseScale
        val verticalRise = (26f + ((seed + i * 19) % 24) + (if (isSymbol) 16f else 6f)) * densityScale * riseScale
        val maxRadius = (5.5f + ((seed + i * 13) % 7)) * densityScale * (if (isSubtle) 0.82f else 1f)
        val duration = (if (isSymbol) 430L else 360L) + ((seed + i * 29) % 140)
        val color = palette[(seed + i) % palette.size]
        val secondary = palette[(seed + i + 2) % palette.size]

        particles += BubbleParticleSeed(
            id = (seed.toLong() shl 8) or (i + 1).toLong(),
            originX = origin.x + cos(spreadAngle) * 6f * densityScale,
            originY = origin.y + sin(spreadAngle) * 4f * densityScale,
            createdFrameNs = nowNs,
            durationMs = duration,
            driftX = horizontalSpread,
            riseY = verticalRise,
            startRadiusPx = maxRadius * 0.36f,
            maxRadiusPx = maxRadius,
            color = color,
            secondaryColor = secondary,
            swayPhase = (i * 1.35f) + (seed % 7) * 0.4f,
            isRing = false,
            baseAlpha = alphaFactor
        )
    }
    return particles
}

fun computeBubbleRenderFrame(
    particle: BubbleParticleSeed,
    progress: Float
): BubbleRenderFrame {
    val p = progress.coerceIn(0f, 1f)
    val easeOut = 1f - (1f - p).pow(3)
    if (particle.isRing) {
        val radius = particle.startRadiusPx + (particle.maxRadiusPx - particle.startRadiusPx) * easeOut
        val alpha = particle.baseAlpha * (1f - p).pow(1.45f)
        return BubbleRenderFrame(
            x = particle.originX,
            y = particle.originY,
            radius = radius,
            alpha = alpha.coerceIn(0f, 1f)
        )
    }

    val sway = sin((p * PI * 2.0 + particle.swayPhase)).toFloat() * (particle.maxRadiusPx * 0.45f)
    val x = particle.originX + particle.driftX * easeOut + sway
    val y = particle.originY - particle.riseY * easeOut
    val radiusScale = if (p < 0.25f) {
        0.38f + (p / 0.25f) * 0.62f
    } else {
        1f - ((p - 0.25f) / 0.75f) * 0.22f
    }
    val radius = particle.maxRadiusPx * radiusScale
    val fadeIn = (p / 0.14f).coerceIn(0f, 1f)
    val fadeOut = (1f - p).pow(1.3f)
    val alpha = (particle.baseAlpha * fadeIn * fadeOut).coerceIn(0f, 1f)
    return BubbleRenderFrame(x = x, y = y, radius = radius, alpha = alpha)
}

class BubbleBurstController(
    private var densityScale: Float = 2.5f,
    private var motionIntensity: AnimationIntensity = AnimationIntensity.CINEMATIC
) {
    val particles = mutableStateListOf<BubbleParticleSeed>()
    private var seedCounter: Int = 1
    private var latestFrameNs: Long = 0L

    fun updateConfig(densityScale: Float, motionIntensity: AnimationIntensity) {
        this.densityScale = densityScale
        this.motionIntensity = motionIntensity
        if (motionIntensity == AnimationIntensity.OFF && particles.isNotEmpty()) {
            particles.clear()
        }
    }

    fun emit(
        origin: Offset,
        startColor: Color = ElectricCyan,
        endColor: Color = SoftViolet,
        isSymbol: Boolean = false
    ) {
        if (motionIntensity == AnimationIntensity.OFF) return
        val burst = generateBubbleBurstParticles(
            origin = origin,
            startColor = startColor,
            endColor = endColor,
            isSymbol = isSymbol,
            seed = seedCounter++,
            nowNs = latestFrameNs,
            densityScale = densityScale,
            motionIntensity = motionIntensity
        )
        if (burst.isEmpty()) return
        // Keep active particle count bounded for smooth performance under rapid taps
        while (particles.size + burst.size > 64 && particles.isNotEmpty()) {
            particles.removeAt(0)
        }
        particles.addAll(burst)
    }

    fun advanceFrame(frameNs: Long) {
        latestFrameNs = frameNs
        if (particles.isEmpty()) return
        val iter = particles.listIterator()
        while (iter.hasNext()) {
            val item = iter.next()
            val fixedItem = if (item.createdFrameNs == 0L) {
                val stamped = item.copy(createdFrameNs = frameNs)
                iter.set(stamped)
                stamped
            } else {
                item
            }
            val elapsedMs = (frameNs - fixedItem.createdFrameNs) / 1_000_000f
            if (elapsedMs >= fixedItem.durationMs.toFloat()) {
                iter.remove()
            }
        }
    }

    fun progressFor(particle: BubbleParticleSeed): Float {
        if (particle.createdFrameNs == 0L || latestFrameNs <= particle.createdFrameNs) return 0f
        val elapsedMs = (latestFrameNs - particle.createdFrameNs) / 1_000_000f
        return (elapsedMs / particle.durationMs.toFloat()).coerceIn(0f, 1f)
    }
}

val LocalBubbleBurst = staticCompositionLocalOf<BubbleBurstController?> { null }

@Composable
fun rememberBubbleBurstController(): BubbleBurstController {
    val density = LocalDensity.current.density
    val motion = LocalSensoryConfig.current.effectiveMotion
    val controller = remember { BubbleBurstController(densityScale = density, motionIntensity = motion) }
    controller.updateConfig(densityScale = density, motionIntensity = motion)
    return controller
}

@Composable
fun BubbleBurstOverlay(
    controller: BubbleBurstController,
    modifier: Modifier = Modifier
) {
    val hasParticles = controller.particles.isNotEmpty()
    LaunchedEffect(hasParticles) {
        while (controller.particles.isNotEmpty()) {
            withFrameNanos { frameNs ->
                controller.advanceFrame(frameNs)
            }
        }
    }

    if (!hasParticles) return

    Canvas(modifier = modifier) {
        controller.particles.forEach { particle ->
            val progress = controller.progressFor(particle)
            val frame = computeBubbleRenderFrame(particle, progress)
            if (frame.alpha > 0.01f && frame.radius > 0.5f) {
                if (particle.isRing) {
                    drawCircle(
                        color = particle.color.copy(alpha = frame.alpha * 0.72f),
                        radius = frame.radius,
                        center = Offset(frame.x, frame.y),
                        style = Stroke(width = (2.4f * (1f - progress) + 0.8f).coerceAtLeast(0.8f))
                    )
                } else {
                    val center = Offset(frame.x, frame.y)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = frame.alpha * 0.65f),
                                particle.color.copy(alpha = frame.alpha * 0.45f),
                                particle.secondaryColor.copy(alpha = frame.alpha * 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(center.x - frame.radius * 0.24f, center.y - frame.radius * 0.24f),
                            radius = frame.radius
                        ),
                        radius = frame.radius,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = frame.alpha * 0.48f),
                        radius = frame.radius,
                        center = center,
                        style = Stroke(width = 1.2f)
                    )
                    // Tiny top-left specular glint
                    drawCircle(
                        color = Color.White.copy(alpha = frame.alpha * 0.72f),
                        radius = (frame.radius * 0.22f).coerceAtLeast(1.2f),
                        center = Offset(center.x - frame.radius * 0.32f, center.y - frame.radius * 0.32f)
                    )
                }
            }
        }
    }
}

private data class AmbientBubbleSpec(
    val xFraction: Float,
    val startYFraction: Float,
    val radiusDp: Float,
    val swayAmplitudeDp: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val color: Color
)

@Composable
fun AmbientFloatingBubbles(
    modifier: Modifier = Modifier
) {
    val motion = LocalSensoryConfig.current.effectiveMotion
    if (motion == AnimationIntensity.OFF) return

    val palette = LocalTalkMatePalette.current
    val durationMs = if (motion == AnimationIntensity.SUBTLE) 24000 else 16000
    val baseAlpha = when {
        motion == AnimationIntensity.SUBTLE -> if (palette.isDark) 0.08f else 0.10f
        palette.isDark -> 0.13f
        else -> 0.15f
    }

    val transition = rememberInfiniteTransition(label = "ambient_bubbles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_bubbles_phase"
    )

    val specs = remember {
        listOf(
            AmbientBubbleSpec(0.14f, 0.92f, 16f, 12f, 1f, 0.00f, ElectricCyan),
            AmbientBubbleSpec(0.32f, 0.68f, 11f, 9f, 1f, 0.21f, SoftViolet),
            AmbientBubbleSpec(0.56f, 0.84f, 19f, 14f, 1f, 0.43f, ElectricBlue),
            AmbientBubbleSpec(0.79f, 0.52f, 13f, 10f, 1f, 0.62f, RadiantPink),
            AmbientBubbleSpec(0.88f, 0.95f, 15f, 11f, 1f, 0.78f, MintTeal),
            AmbientBubbleSpec(0.22f, 0.34f, 10f, 8f, 1f, 0.89f, ElectricCyan)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val d = density
        specs.forEach { spec ->
            val p = (phase + spec.phaseOffset) % 1f
            val y = ((spec.startYFraction - p) * h + h) % h
            val x = w * spec.xFraction + sin(p * PI * 2.0 + spec.phaseOffset * 6.28).toFloat() * spec.swayAmplitudeDp * d
            val radius = spec.radiusDp * d
            val verticalEnvelope = sin(p * PI).toFloat().coerceIn(0f, 1f)
            val alpha = baseAlpha * (0.4f + 0.6f * verticalEnvelope)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = alpha * 0.55f),
                        spec.color.copy(alpha = alpha),
                        Color.Transparent
                    ),
                    center = Offset(x - radius * 0.25f, y - radius * 0.25f),
                    radius = radius
                ),
                radius = radius,
                center = Offset(x, y)
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.50f),
                radius = radius,
                center = Offset(x, y),
                style = Stroke(width = 1f)
            )
        }
    }
}

class TapPositionHolder {
    var topLeftInRoot: Offset = Offset.Zero
    var centerInRoot: Offset = Offset.Unspecified
    var lastTapInRoot: Offset = Offset.Unspecified
}

fun Modifier.trackRootTapCoordinates(holder: TapPositionHolder): Modifier = composed {
    this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                val topLeft = coords.positionInRoot()
                holder.topLeftInRoot = topLeft
                holder.centerInRoot = Offset(
                    x = topLeft.x + coords.size.width / 2f,
                    y = topLeft.y + coords.size.height / 2f
                )
            }
        }
        .pointerInput(holder) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val down = event.changes.firstOrNull { it.changedToDown() }
                    if (down != null && down.position != Offset.Unspecified) {
                        holder.lastTapInRoot = holder.topLeftInRoot + down.position
                    }
                }
            }
        }
}

@Composable
fun rememberTalkMateTapAction(
    kind: HapticEventKind = HapticEventKind.BUTTON,
    startColor: Color = ElectricCyan,
    endColor: Color = SoftViolet,
    isSymbol: Boolean = false,
    onClick: () -> Unit
): Pair<TapPositionHolder, () -> Unit> {
    val haptics = LocalTalkMateHaptics.current
    val bubbleController = LocalBubbleBurst.current
    val holder = remember { TapPositionHolder() }

    val wrapped: () -> Unit = {
        haptics.perform(kind)
        val origin = if (holder.lastTapInRoot != Offset.Unspecified) {
            holder.lastTapInRoot
        } else {
            holder.centerInRoot
        }
        if (origin != Offset.Unspecified) {
            bubbleController?.emit(
                origin = origin,
                startColor = startColor,
                endColor = endColor,
                isSymbol = isSymbol
            )
        }
        holder.lastTapInRoot = Offset.Unspecified
        onClick()
    }
    return holder to wrapped
}
