package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.FeelingKind

/**
 * Custom expressive, sensory-friendly geometric emotion faces drawn smoothly on Canvas
 * so autistic children can recognize each feeling visually at a glance without harsh imagery.
 */
@Composable
fun EmotionFaceGraphic(
    kind: FeelingKind,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = minOf(w, h) * 0.44f
        val center = Offset(w / 2f, h / 2f)
        val strokeWidth = radius * 0.13f
        val inkColor = Color(0xFF0E1330)

        // Outer soft luminous aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.45f), Color.Transparent),
                center = center,
                radius = radius * 1.18f
            ),
            radius = radius * 1.18f,
            center = center
        )

        // Main smooth glowing orb face
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(primaryColor, secondaryColor),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius,
            center = center
        )

        // Subtle glass highlight arc at top
        drawArc(
            color = Color.White.copy(alpha = 0.35f),
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
            size = Size(radius * 1.56f, radius * 1.56f),
            style = Stroke(width = strokeWidth * 0.65f, cap = StrokeCap.Round)
        )

        val leftEye = Offset(center.x - radius * 0.34f, center.y - radius * 0.12f)
        val rightEye = Offset(center.x + radius * 0.34f, center.y - radius * 0.12f)
        val eyeRadius = radius * 0.11f

        when (kind) {
            FeelingKind.HAPPY -> {
                drawCircle(inkColor, eyeRadius, leftEye)
                drawCircle(inkColor, eyeRadius, rightEye)
                // Big joyful smile
                drawArc(
                    color = inkColor,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.42f, center.y - radius * 0.08f),
                    size = Size(radius * 0.84f, radius * 0.62f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            FeelingKind.SAD -> {
                drawCircle(inkColor, eyeRadius, leftEye)
                drawCircle(inkColor, eyeRadius, rightEye)
                // Gentle teardrop
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = eyeRadius * 0.65f,
                    center = Offset(rightEye.x + radius * 0.16f, rightEye.y + radius * 0.28f)
                )
                // Downward gentle frown
                drawArc(
                    color = inkColor,
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.36f, center.y + radius * 0.24f),
                    size = Size(radius * 0.72f, radius * 0.48f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            FeelingKind.ANGRY -> {
                // Furrowed brows
                drawLine(
                    color = inkColor,
                    start = Offset(leftEye.x - eyeRadius * 1.2f, leftEye.y - radius * 0.25f),
                    end = Offset(leftEye.x + eyeRadius * 1.2f, leftEye.y - radius * 0.12f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = inkColor,
                    start = Offset(rightEye.x + eyeRadius * 1.2f, rightEye.y - radius * 0.25f),
                    end = Offset(rightEye.x - eyeRadius * 1.2f, rightEye.y - radius * 0.12f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(inkColor, eyeRadius, leftEye)
                drawCircle(inkColor, eyeRadius, rightEye)
                drawArc(
                    color = inkColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.36f, center.y + radius * 0.22f),
                    size = Size(radius * 0.72f, radius * 0.44f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            FeelingKind.SCARED -> {
                // Wide eyes
                drawCircle(Color.White, eyeRadius * 1.45f, leftEye)
                drawCircle(Color.White, eyeRadius * 1.45f, rightEye)
                drawCircle(inkColor, eyeRadius * 0.78f, leftEye)
                drawCircle(inkColor, eyeRadius * 0.78f, rightEye)
                // Open 'O' mouth
                drawOval(
                    color = inkColor,
                    topLeft = Offset(center.x - radius * 0.16f, center.y + radius * 0.2f),
                    size = Size(radius * 0.32f, radius * 0.34f),
                    style = Stroke(width = strokeWidth)
                )
            }

            FeelingKind.TIRED -> {
                // Sleepy closed curved eyes
                drawArc(
                    color = inkColor,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(leftEye.x - radius * 0.18f, leftEye.y - radius * 0.1f),
                    size = Size(radius * 0.36f, radius * 0.22f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = inkColor,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(rightEye.x - radius * 0.18f, rightEye.y - radius * 0.1f),
                    size = Size(radius * 0.36f, radius * 0.22f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                // Gentle yawn circle
                drawCircle(
                    color = inkColor,
                    radius = radius * 0.13f,
                    center = Offset(center.x, center.y + radius * 0.34f),
                    style = Stroke(width = strokeWidth)
                )
            }

            FeelingKind.EXCITED -> {
                // Happy upturned star-arc eyes
                drawArc(
                    color = inkColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(leftEye.x - radius * 0.18f, leftEye.y - radius * 0.12f),
                    size = Size(radius * 0.36f, radius * 0.26f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = inkColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(rightEye.x - radius * 0.18f, rightEye.y - radius * 0.12f),
                    size = Size(radius * 0.36f, radius * 0.26f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                // Wide beaming smile
                drawArc(
                    color = inkColor,
                    startAngle = 10f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.42f, center.y + radius * 0.04f),
                    size = Size(radius * 0.84f, radius * 0.56f)
                )
            }

            FeelingKind.CONFUSED -> {
                drawCircle(inkColor, eyeRadius * 1.15f, leftEye)
                drawCircle(inkColor, eyeRadius * 0.85f, Offset(rightEye.x, rightEye.y - radius * 0.05f))
                // Wavy mouth
                val path = Path().apply {
                    moveTo(center.x - radius * 0.35f, center.y + radius * 0.34f)
                    quadraticTo(
                        center.x - radius * 0.15f, center.y + radius * 0.18f,
                        center.x, center.y + radius * 0.34f
                    )
                    quadraticTo(
                        center.x + radius * 0.15f, center.y + radius * 0.50f,
                        center.x + radius * 0.35f, center.y + radius * 0.30f
                    )
                }
                drawPath(path, inkColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            }

            FeelingKind.UNCOMFORTABLE -> {
                // Squinted eyes
                drawLine(
                    color = inkColor,
                    start = Offset(leftEye.x - eyeRadius * 1.1f, leftEye.y),
                    end = Offset(leftEye.x + eyeRadius * 1.1f, leftEye.y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = inkColor,
                    start = Offset(rightEye.x - eyeRadius * 1.1f, rightEye.y),
                    end = Offset(rightEye.x + eyeRadius * 1.1f, rightEye.y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                // Tight uneasy zigzag line
                val path = Path().apply {
                    moveTo(center.x - radius * 0.36f, center.y + radius * 0.34f)
                    lineTo(center.x - radius * 0.18f, center.y + radius * 0.24f)
                    lineTo(center.x, center.y + radius * 0.36f)
                    lineTo(center.x + radius * 0.18f, center.y + radius * 0.24f)
                    lineTo(center.x + radius * 0.36f, center.y + radius * 0.34f)
                }
                drawPath(path, inkColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            }

            FeelingKind.DONT_KNOW -> {
                drawCircle(inkColor, eyeRadius, leftEye)
                drawCircle(inkColor, eyeRadius, rightEye)
                // Neutral straight thoughtful mouth
                drawLine(
                    color = inkColor,
                    start = Offset(center.x - radius * 0.26f, center.y + radius * 0.34f),
                    end = Offset(center.x + radius * 0.26f, center.y + radius * 0.34f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                // Raised curious eyebrow
                drawArc(
                    color = inkColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(rightEye.x - radius * 0.18f, rightEye.y - radius * 0.34f),
                    size = Size(radius * 0.36f, radius * 0.22f),
                    style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
