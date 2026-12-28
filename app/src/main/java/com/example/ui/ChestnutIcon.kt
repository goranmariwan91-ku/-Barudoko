package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.theme.ChestnutBaseEdge
import com.example.ui.theme.ChestnutBasePale
import com.example.ui.theme.ChestnutBlush
import com.example.ui.theme.ChestnutEye
import com.example.ui.theme.ChestnutOutline
import com.example.ui.theme.ChestnutShellDark
import com.example.ui.theme.ChestnutShellHighlight
import com.example.ui.theme.ChestnutShellMid
import com.example.ui.theme.ChestnutSpecular

enum class ChestnutMood {
    HAPPY,
    EXCITED,
    PLAYFUL_IDLE,
}

/**
 * Resolution-independent glossy roasted chestnut character drawn with Compose Canvas.
 * Supports blinking eyes, rosy cheeks, cheerful smile, and lively idle/celebration motion.
 */
@Composable
fun ChestnutIllustration(
    modifier: Modifier = Modifier,
    withShadow: Boolean = false,
    showFace: Boolean = false,
    mood: ChestnutMood = ChestnutMood.HAPPY,
    animated: Boolean = false,
    animationPhaseOffset: Float = 0f,
) {
    val infiniteTransition = if (animated || showFace) {
        rememberInfiniteTransition(label = "chestnut_anim")
    } else {
        null
    }

    val bobY by if (infiniteTransition != null && animated) {
        val amp = when (mood) {
            ChestnutMood.EXCITED -> -9f
            ChestnutMood.PLAYFUL_IDLE -> -3.5f
            ChestnutMood.HAPPY -> -2f
        }
        val dur = when (mood) {
            ChestnutMood.EXCITED -> 520
            ChestnutMood.PLAYFUL_IDLE -> 1350
            ChestnutMood.HAPPY -> 1700
        }
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = amp,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = dur, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "chestnut_bob",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val tiltDeg by if (infiniteTransition != null && animated) {
        val maxDeg = when (mood) {
            ChestnutMood.EXCITED -> 12f
            ChestnutMood.PLAYFUL_IDLE -> 6.5f
            ChestnutMood.HAPPY -> 4.2f
        }
        val dur = when (mood) {
            ChestnutMood.EXCITED -> 460
            ChestnutMood.PLAYFUL_IDLE -> 1650
            ChestnutMood.HAPPY -> 2100
        }
        infiniteTransition.animateFloat(
            initialValue = -maxDeg + animationPhaseOffset * 0.4f,
            targetValue = maxDeg + animationPhaseOffset * 0.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = dur, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "chestnut_tilt",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val squash by if (infiniteTransition != null && animated && mood == ChestnutMood.EXCITED) {
        infiniteTransition.animateFloat(
            initialValue = 1.04f,
            targetValue = 0.94f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "chestnut_squash",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    // Occasional gentle eye blink
    val eyeOpen by if (infiniteTransition != null && showFace) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 3600
                    1f at 0 using LinearEasing
                    1f at 3050 using LinearEasing
                    0.12f at 3170 using FastOutSlowInEasing
                    1f at 3320 using FastOutSlowInEasing
                    1f at 3600 using LinearEasing
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "chestnut_blink",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = bobY * density
            rotationZ = tiltDeg
            scaleX = squash
            scaleY = if (mood == ChestnutMood.EXCITED && animated) 2f - squash else 1f
        },
    ) {
        val w = size.width
        val h = size.height
        val sx = w / 100f
        val sy = h / 100f
        val minS = minOf(sx, sy)

        fun buildBodyPath(offsetY: Float = 0f): Path = Path().apply {
            moveTo(50f * sx, (10f + offsetY) * sy)
            cubicTo(
                58f * sx, (22f + offsetY) * sy,
                88f * sx, (36f + offsetY) * sy,
                92f * sx, (63f + offsetY) * sy,
            )
            cubicTo(
                95f * sx, (85f + offsetY) * sy,
                77f * sx, (92f + offsetY) * sy,
                50f * sx, (92f + offsetY) * sy,
            )
            cubicTo(
                23f * sx, (92f + offsetY) * sy,
                5f * sx, (85f + offsetY) * sy,
                8f * sx, (63f + offsetY) * sy,
            )
            cubicTo(
                12f * sx, (36f + offsetY) * sy,
                42f * sx, (22f + offsetY) * sy,
                50f * sx, (10f + offsetY) * sy,
            )
            close()
        }

        if (withShadow) {
            drawPath(
                path = buildBodyPath(offsetY = 5f),
                color = ChestnutOutline.copy(alpha = 0.22f),
            )
        }

        // Stem tuft
        val stemPath = Path().apply {
            moveTo(44f * sx, 17f * sy)
            lineTo(50f * sx, 3f * sy)
            lineTo(56f * sx, 17f * sy)
            close()
        }
        drawPath(path = stemPath, color = ChestnutShellDark)

        // Main shell gradient
        val bodyPath = buildBodyPath()
        drawPath(
            path = bodyPath,
            brush = Brush.radialGradient(
                colors = listOf(ChestnutShellHighlight, ChestnutShellMid, ChestnutShellDark),
                center = Offset(34f * sx, 40f * sy),
                radius = 74f * minS,
            ),
        )

        // Pale textured bottom patch
        val basePath = Path().apply {
            moveTo(19f * sx, 77f * sy)
            cubicTo(
                32f * sx, 90f * sy,
                68f * sx, 90f * sy,
                81f * sx, 77f * sy,
            )
            cubicTo(
                68f * sx, 68f * sy,
                32f * sx, 68f * sy,
                19f * sx, 77f * sy,
            )
            close()
        }
        drawPath(
            path = basePath,
            brush = Brush.verticalGradient(
                colors = listOf(ChestnutBaseEdge, ChestnutBasePale),
                startY = 68f * sy,
                endY = 92f * sy,
            ),
        )

        // Soft glossy highlight streak on left flank
        val streakPath = Path().apply {
            moveTo(22f * sx, 59f * sy)
            cubicTo(
                19f * sx, 44f * sy,
                30f * sx, 30f * sy,
                42f * sx, 22f * sy,
            )
            cubicTo(
                36f * sx, 35f * sy,
                32f * sx, 48f * sy,
                33f * sx, 59f * sy,
            )
            cubicTo(
                33f * sx, 64f * sy,
                24f * sx, 66f * sy,
                22f * sx, 59f * sy,
            )
            close()
        }
        drawPath(path = streakPath, color = ChestnutShellHighlight.copy(alpha = 0.55f))

        // Glossy specular oval
        withTransform({
            rotate(degrees = 22f, pivot = Offset(31f * sx, 41f * sy))
        }) {
            drawOval(
                color = ChestnutSpecular,
                topLeft = Offset(26f * sx, 33f * sy),
                size = Size(8.5f * sx, 16f * sy),
            )
        }

        // Cute expressive face on larger chestnuts (logo, board pieces, win card)
        if (showFace) {
            // Rosy cheeks
            drawOval(
                color = ChestnutBlush,
                topLeft = Offset(22f * sx, 60f * sy),
                size = Size(13f * sx, 8f * sy),
            )
            drawOval(
                color = ChestnutBlush,
                topLeft = Offset(65f * sx, 60f * sy),
                size = Size(13f * sx, 8f * sy),
            )

            // Blinking dark eyes with tiny white twinkle dots
            val eyeH = 11.5f * sy * eyeOpen
            val eyeTop = 55f * sy - eyeH / 2f
            drawOval(
                color = ChestnutEye,
                topLeft = Offset(33.5f * sx, eyeTop),
                size = Size(9.5f * sx, eyeH.coerceAtLeast(2f * minS)),
            )
            drawOval(
                color = ChestnutEye,
                topLeft = Offset(57f * sx, eyeTop),
                size = Size(9.5f * sx, eyeH.coerceAtLeast(2f * minS)),
            )
            if (eyeOpen > 0.55f) {
                drawCircle(
                    color = Color.White,
                    radius = 2.2f * minS,
                    center = Offset(36.7f * sx, 52.5f * sy),
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.2f * minS,
                    center = Offset(60.2f * sx, 52.5f * sy),
                )
            }

            // Cheerful smile
            val smilePath = Path().apply {
                if (mood == ChestnutMood.EXCITED) {
                    moveTo(42.5f * sx, 61.5f * sy)
                    cubicTo(45f * sx, 70f * sy, 55f * sx, 70f * sy, 57.5f * sx, 61.5f * sy)
                    close()
                } else {
                    moveTo(43.5f * sx, 62f * sy)
                    cubicTo(46.5f * sx, 67.5f * sy, 53.5f * sx, 67.5f * sy, 56.5f * sx, 62f * sy)
                }
            }
            if (mood == ChestnutMood.EXCITED) {
                drawPath(path = smilePath, color = ChestnutEye)
                drawOval(
                    color = ChestnutBlush.copy(alpha = 0.9f),
                    topLeft = Offset(46f * sx, 64f * sy),
                    size = Size(8f * sx, 4.5f * sy),
                )
            } else {
                drawPath(
                    path = smilePath,
                    color = ChestnutEye,
                    style = Stroke(width = (3.0f * minS).coerceAtLeast(1.1f), cap = StrokeCap.Round),
                )
            }
        }

        // Crisp dark plum outline
        drawPath(
            path = bodyPath,
            color = ChestnutOutline,
            style = Stroke(width = (3.5f * minS).coerceAtLeast(1.2f), join = StrokeJoin.Round),
        )
    }
}
