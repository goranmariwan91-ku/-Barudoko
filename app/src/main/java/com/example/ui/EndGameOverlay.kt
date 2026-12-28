package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameOutcome
import com.example.game.formatElapsedTime
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalBarudokoColors
import com.example.ui.theme.NotoSansArabicFontFamily
import com.example.ui.theme.SparkleGold
import com.example.ui.theme.SparkleMint
import com.example.ui.theme.SparklePink
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class ConfettiPiece(
    val xFraction: Float,
    val delayFraction: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val startRotation: Float,
)

@Composable
fun EndGameOverlay(
    visible: Boolean,
    outcome: GameOutcome,
    level: Int,
    elapsedMs: Long,
    onNextLevel: () -> Unit,
    onRetry: () -> Unit,
) {
    val colors = LocalBarudokoColors.current

    AnimatedVisibility(
        visible = visible && outcome != GameOutcome.PLAYING,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(150)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.overlayScrim)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (outcome == GameOutcome.WON) {
                ChestnutConfetti(modifier = Modifier.fillMaxSize())
            }

            val cardShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 6.dp)
                        .background(colors.shadow, cardShape),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.card, cardShape)
                        .border(3.dp, colors.line, cardShape)
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (outcome == GameOutcome.WON) {
                        val popScale = remember { Animatable(0.4f) }
                        LaunchedEffect(Unit) {
                            popScale.animateTo(
                                1f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow,
                                ),
                            )
                        }
                        Box(
                            modifier = Modifier.size(96.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            TwinklingStarsHalo(modifier = Modifier.fillMaxSize())
                            ChestnutIllustration(
                                modifier = Modifier
                                    .size(72.dp)
                                    .graphicsLayer {
                                        scaleX = popScale.value
                                        scaleY = popScale.value
                                    },
                                withShadow = true,
                                showFace = true,
                                mood = ChestnutMood.EXCITED,
                                animated = true,
                            )
                        }
                        Text(
                            text = stringResource(R.string.win_title),
                            fontFamily = NotoSansArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = colors.ink,
                            textAlign = TextAlign.Center,
                        )
                        val levelPrefix = stringResource(R.string.win_level_prefix)
                        val levelSuffix = stringResource(R.string.win_level_suffix)
                        val timePrefix = stringResource(R.string.win_time_prefix)
                        val timeText = formatElapsedTime(elapsedMs)
                        Text(
                            text = buildAnnotatedString {
                                append(levelPrefix)
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ) {
                                    append("\u2066$level\u2069")
                                }
                                append(levelSuffix)
                                append("\n")
                                append(timePrefix)
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ) {
                                    append("\u2066$timeText\u2069")
                                }
                            },
                            fontFamily = NotoSansArabicFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 26.sp,
                            color = colors.ink,
                            textAlign = TextAlign.Center,
                        )
                        ChunkyPrimaryButton(
                            text = stringResource(R.string.win_next_level),
                            onClick = onNextLevel,
                            testTag = "next_level_button",
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.lose_title),
                            fontFamily = NotoSansArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = colors.ink,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.lose_body),
                            fontFamily = NotoSansArabicFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            color = colors.soft,
                            textAlign = TextAlign.Center,
                        )
                        ChunkyPrimaryButton(
                            text = stringResource(R.string.lose_retry),
                            onClick = onRetry,
                            testTag = "retry_level_button",
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TwinklingStarsHalo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "win_halo")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "win_halo_spin",
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.45f
        val cols = listOf(SparkleGold, SparklePink, SparkleMint)
        for (i in 0 until 6) {
            val angle = (spin + i * 60f) * Math.PI / 180.0
            val x = cx + cos(angle).toFloat() * r
            val y = cy + sin(angle).toFloat() * r
            drawCircle(
                color = cols[i % cols.size].copy(alpha = 0.85f),
                radius = 4.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Composable
private fun ChestnutConfetti(modifier: Modifier = Modifier) {
    val pieces = remember {
        List(14) { i ->
            val seed = abs(i * 37 + 13)
            ConfettiPiece(
                xFraction = ((i * 7 + (seed % 6)) % 92) / 100f + 0.02f,
                delayFraction = (seed % 10) / 10f,
                speedFactor = 0.72f + (seed % 5) * 0.14f,
                sizeDp = 24f + (seed % 16),
                startRotation = (seed * 23 % 360).toFloat(),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val clock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_clock",
    )

    BoxWithConstraints(modifier = modifier) {
        val w = maxWidth
        val h = maxHeight
        pieces.forEach { piece ->
            val progress = (clock * piece.speedFactor + piece.delayFraction) % 1f
            val yPos = (-56f + progress * (h.value + 120f)).dp
            val xPos = (piece.xFraction * w.value).dp
            ChestnutIllustration(
                modifier = Modifier
                    .offset(x = xPos, y = yPos)
                    .size(piece.sizeDp.dp)
                    .graphicsLayer {
                        rotationZ = piece.startRotation + progress * 360f
                    },
                showFace = piece.sizeDp >= 30f,
                mood = ChestnutMood.HAPPY,
            )
        }
    }
}
