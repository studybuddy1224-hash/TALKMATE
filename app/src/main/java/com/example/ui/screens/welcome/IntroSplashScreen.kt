package com.example.ui.screens.welcome

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import kotlinx.coroutines.delay

enum class IntroPlaybackMode {
    VIDEO,
    FALLBACK,
    REDUCED_MOTION
}

object IntroSplashTiming {
    const val WATCHDOG_TIMEOUT_MS = 6400L
    const val FALLBACK_DURATION_MS = 1400L
    const val REDUCED_MOTION_DURATION_MS = 950L
    val SeamlessBackdrop = Color(0xFF060A23)
}

fun resolveInitialIntroMode(calmReducedMotion: Boolean): IntroPlaybackMode =
    if (calmReducedMotion) IntroPlaybackMode.REDUCED_MOTION else IntroPlaybackMode.VIDEO

/**
 * Computes a proportional CENTER_CROP ("object-fit: cover") matrix so the intro video
 * fills the entire 9:16 portrait mobile viewport edge-to-edge without borders, margins,
 * stretching, or distortion, keeping the video subject cleanly centered.
 */
fun computeCenterCropMatrix(
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
): Matrix {
    val matrix = Matrix()
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) {
        return matrix
    }
    val uniformScale = maxOf(
        viewWidth.toFloat() / videoWidth.toFloat(),
        viewHeight.toFloat() / videoHeight.toFloat()
    )
    val scaledWidth = videoWidth.toFloat() * uniformScale
    val scaledHeight = videoHeight.toFloat() * uniformScale
    val scaleX = scaledWidth / viewWidth.toFloat()
    val scaleY = scaledHeight / viewHeight.toFloat()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    return matrix
}

@Composable
fun IntroSplashScreen(
    calmReducedMotion: Boolean,
    onIntroFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playbackMode by remember(calmReducedMotion) {
        mutableStateOf(resolveInitialIntroMode(calmReducedMotion))
    }
    var hasCompleted by remember { mutableStateOf(false) }
    val latestOnFinished by rememberUpdatedState(onIntroFinished)

    val completeOnce: () -> Unit = remember {
        {
            if (!hasCompleted) {
                hasCompleted = true
                latestOnFinished()
            }
        }
    }

    // Watchdog and non-video mode timed exit ensure startup can never stall.
    LaunchedEffect(playbackMode) {
        val waitMs = when (playbackMode) {
            IntroPlaybackMode.VIDEO -> IntroSplashTiming.WATCHDOG_TIMEOUT_MS
            IntroPlaybackMode.FALLBACK -> IntroSplashTiming.FALLBACK_DURATION_MS
            IntroPlaybackMode.REDUCED_MOTION -> IntroSplashTiming.REDUCED_MOTION_DURATION_MS
        }
        delay(waitMs)
        completeOnce()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (playbackMode == IntroPlaybackMode.VIDEO) Color.Black else IntroSplashTiming.SeamlessBackdrop)
            .testTag("intro_splash_screen")
    ) {
        if (playbackMode == IntroPlaybackMode.VIDEO) {
            IntroVideoSurface(
                onVideoCompleted = completeOnce,
                onVideoError = {
                    playbackMode = IntroPlaybackMode.FALLBACK
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricCyan.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.48f),
                        radius = maxOf(w, h) * 0.48f
                    ),
                    radius = maxOf(w, h) * 0.48f,
                    center = Offset(w * 0.5f, h * 0.48f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoyalViolet.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * 0.25f, h * 0.22f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.25f, h * 0.22f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RadiantPink.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.80f),
                        radius = w * 0.60f
                    ),
                    radius = w * 0.60f,
                    center = Offset(w * 0.78f, h * 0.80f)
                )
            }
            FallbackAnimatedLogoHero(
                reducedMotion = playbackMode == IntroPlaybackMode.REDUCED_MOTION,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun IntroVideoSurface(
    onVideoCompleted: () -> Unit,
    onVideoError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestCompleted by rememberUpdatedState(onVideoCompleted)
    val latestError by rememberUpdatedState(onVideoError)

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoWidth by remember { mutableIntStateOf(1282) }
    var videoHeight by remember { mutableIntStateOf(720) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayerRef?.let { mp ->
                runCatching {
                    if (mp.isPlaying) mp.stop()
                }
                runCatching { mp.release() }
            }
            mediaPlayerRef = null
        }
    }

    AndroidView(
        modifier = modifier.testTag("intro_video_view"),
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        setTransform(computeCenterCropMatrix(width, height, videoWidth, videoHeight))
                        runCatching {
                            val mp = MediaPlayer()
                            mediaPlayerRef = mp
                            val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.talkmate_intro}")
                            mp.setDataSource(ctx, uri)
                            mp.setSurface(Surface(surfaceTexture))
                            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                            mp.isLooping = false
                            mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                if (vw > 0 && vh > 0) {
                                    videoWidth = vw
                                    videoHeight = vh
                                    post {
                                        setTransform(
                                            computeCenterCropMatrix(this@apply.width, this@apply.height, vw, vh)
                                        )
                                    }
                                }
                            }
                            mp.setOnPreparedListener { preparedPlayer ->
                                val vw = preparedPlayer.videoWidth
                                val vh = preparedPlayer.videoHeight
                                if (vw > 0 && vh > 0) {
                                    videoWidth = vw
                                    videoHeight = vh
                                    post {
                                        setTransform(
                                            computeCenterCropMatrix(this@apply.width, this@apply.height, vw, vh)
                                        )
                                    }
                                }
                                preparedPlayer.start()
                            }
                            mp.setOnCompletionListener {
                                latestCompleted()
                            }
                            mp.setOnErrorListener { _, _, _ ->
                                latestError()
                                true
                            }
                            mp.prepareAsync()
                        }.onFailure {
                            latestError()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        setTransform(computeCenterCropMatrix(width, height, videoWidth, videoHeight))
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        mediaPlayerRef?.let { mp ->
                            runCatching {
                                if (mp.isPlaying) mp.stop()
                            }
                            runCatching { mp.release() }
                        }
                        mediaPlayerRef = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                }
            }
        }
    )
}

@Composable
private fun FallbackAnimatedLogoHero(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.86f) }
    val enterAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            enterAlpha.animateTo(1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
            enterScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.72f))
        }
    }

    val pulseScale = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "fallback_halo")
        val anim by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fallback_halo_scale"
        )
        anim
    }

    Column(
        modifier = modifier
            .padding(horizontal = 28.dp)
            .scale(enterScale.value)
            .alpha(enterAlpha.value)
            .testTag("intro_fallback_hero"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.34f),
                                RoyalViolet.copy(alpha = 0.24f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .shadow(20.dp, CircleShape, ambientColor = ElectricCyan, spotColor = RadiantPink)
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
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                        append("TALK")
                    }
                    withStyle(SpanStyle(color = ElectricCyan, fontWeight = FontWeight.ExtraBold)) {
                        append("MATE")
                    }
                },
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 2.sp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(id = R.string.app_tagline),
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFBBD1FF),
            textAlign = TextAlign.Center
        )
    }
}
