package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BarudokoPuzzle
import com.example.game.CellState
import com.example.ui.theme.LocalBarudokoColors
import com.example.ui.theme.RegionGradient
import com.example.ui.theme.SparkleGold
import com.example.ui.theme.SparkleMint
import com.example.ui.theme.SparklePink
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BarudokoBoard(
    puzzle: BarudokoPuzzle?,
    grid: List<CellState>,
    isBusy: Boolean,
    badCells: Set<Int>,
    hintCells: Set<Int>,
    shakeCell: Int,
    shakeTrigger: Int,
    sparkleCell: Int,
    sparkleTrigger: Int,
    onCellTap: (row: Int, col: Int) -> Unit,
    onSwipeStep: (startRow: Int, startCol: Int, curRow: Int, curCol: Int) -> Unit,
    onSwipeEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBarudokoColors.current
    val trayShape = RoundedCornerShape(20.dp)
    val boardCd = stringResource(R.string.cd_board_label)
    val boardAlpha by animateFloatAsState(
        targetValue = if (isBusy) 0.45f else 1f,
        label = "board_alpha",
    )

    val currentOnCellTap by rememberUpdatedState(onCellTap)
    val currentOnSwipeStep by rememberUpdatedState(onSwipeStep)
    val currentOnSwipeEnd by rememberUpdatedState(onSwipeEnd)
    val currentBusy by rememberUpdatedState(isBusy)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .aspectRatio(1f)
                .semantics { contentDescription = boardCd },
        ) {
            // Solid chunky drop shadow underneath the candy tray
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 6.dp)
                    .background(colors.shadow, trayShape),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(boardAlpha)
                    .clip(trayShape)
                    .background(colors.boardTray, trayShape)
                    .border(3.dp, colors.line, trayShape)
                    .padding(6.dp)
                    .pointerInput(puzzle?.size) {
                        val n = puzzle?.size ?: return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (currentBusy) return@awaitEachGesture
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            val startCol = ((down.position.x / w) * n).toInt().coerceIn(0, n - 1)
                            val startRow = ((down.position.y / h) * n).toInt().coerceIn(0, n - 1)
                            var lastRow = startRow
                            var lastCol = startCol
                            var dragged = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (dragged) {
                                        currentOnSwipeEnd()
                                    } else {
                                        currentOnCellTap(startRow, startCol)
                                    }
                                    change.consume()
                                    break
                                }
                                val curCol = ((change.position.x / w) * n).toInt().coerceIn(0, n - 1)
                                val curRow = ((change.position.y / h) * n).toInt().coerceIn(0, n - 1)
                                if (curRow != lastRow || curCol != lastCol) {
                                    dragged = true
                                    lastRow = curRow
                                    lastCol = curCol
                                    currentOnSwipeStep(startRow, startCol, curRow, curCol)
                                    change.consume()
                                }
                            }
                        }
                    },
            ) {
                if (puzzle != null) {
                    val n = puzzle.size
                    val regions = puzzle.regions

                    Column(modifier = Modifier.fillMaxSize()) {
                        for (r in 0 until n) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                            ) {
                                for (c in 0 until n) {
                                    val idx = r * n + c
                                    val regId = regions[idx]
                                    val regGrad = colors.regionGradients[regId % colors.regionGradients.size]
                                    val cellState = grid.getOrElse(idx) { CellState.EMPTY }
                                    val isBad = idx in badCells
                                    val isHint = idx in hintCells
                                    val isShaking = idx == shakeCell
                                    val isSparkling = idx == sparkleCell

                                    // Separate every block cleanly; wider gap between different color regions
                                    val sameLeft = c > 0 && regions[idx - 1] == regId
                                    val sameRight = c < n - 1 && regions[idx + 1] == regId
                                    val sameTop = r > 0 && regions[idx - n] == regId
                                    val sameBottom = r < n - 1 && regions[idx + n] == regId

                                    val startGap = if (sameLeft) 1.dp else 2.6.dp
                                    val endGap = if (sameRight) 1.dp else 2.6.dp
                                    val topGap = if (sameTop) 1.dp else 2.6.dp
                                    val bottomGap = if (sameBottom) 1.dp else 2.6.dp

                                    SeparatedCandyBlock(
                                        row = r,
                                        col = c,
                                        gradient = regGrad,
                                        state = cellState,
                                        isBad = isBad,
                                        isHint = isHint,
                                        shakeTrigger = if (isShaking) shakeTrigger else 0,
                                        sparkleTrigger = if (isSparkling) sparkleTrigger else 0,
                                        onAccessibilityTap = { onCellTap(r, c) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .padding(
                                                start = startGap,
                                                end = endGap,
                                                top = topGap,
                                                bottom = bottomGap,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeparatedCandyBlock(
    row: Int,
    col: Int,
    gradient: RegionGradient,
    state: CellState,
    isBad: Boolean,
    isHint: Boolean,
    shakeTrigger: Int,
    sparkleTrigger: Int,
    onAccessibilityTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBarudokoColors.current
    val tileShape = RoundedCornerShape(7.dp)
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-5f) at 60
                    5f at 140
                    (-4f) at 220
                    3f at 290
                    0f at 360
                },
            )
        }
    }

    val cd = when (state) {
        CellState.EMPTY -> stringResource(R.string.cd_cell_empty, row + 1, col + 1)
        CellState.NUT -> stringResource(R.string.cd_cell_nut, row + 1, col + 1)
        CellState.MARK -> stringResource(R.string.cd_cell_mark, row + 1, col + 1)
    }

    val borderColor = when {
        isBad -> colors.danger
        isHint -> colors.accent
        else -> gradient.rim.copy(alpha = if (colors.isDark) 0.72f else 0.50f)
    }
    val borderWidth = if (isBad || isHint) 2.5.dp else 1.2.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = shakeOffset.value.dp.toPx()
            }
            .semantics {
                contentDescription = cd
                role = Role.Button
                onClick {
                    onAccessibilityTap()
                    true
                }
            }
            .testTag("board_cell_${row}_${col}"),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle 3D bottom candy lip for plump separated-tile feel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 1.8.dp)
                .background(gradient.bevel, tileShape),
        )

        // Lush diagonal candy gradient tile surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 1.2.dp)
                .clip(tileShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(gradient.start, gradient.end),
                        start = Offset.Zero,
                        end = Offset(120f, 120f),
                    ),
                    shape = tileShape,
                )
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = if (colors.isDark) 0.24f else 0.36f),
                        0.48f to Color.Transparent,
                    ),
                )
                .border(borderWidth, borderColor, tileShape),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                CellState.EMPTY -> Unit
                CellState.MARK -> {
                    XMarkPop(color = if (colors.isDark) Color.White.copy(alpha = 0.80f) else colors.line.copy(alpha = 0.62f))
                }
                CellState.NUT -> {
                    NutPieceBadge(phaseOffset = ((row * 3 + col * 5) % 9).toFloat())
                }
            }

            if (isBad) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.danger.copy(alpha = 0.28f)),
                )
            } else if (isHint) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.accent.copy(alpha = 0.22f)),
                )
            }
        }

        if (sparkleTrigger > 0) {
            SparkleBurst(trigger = sparkleTrigger, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun XMarkPop(color: Color) {
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize(0.36f)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
    ) {
        val strokeWidth = (size.minDimension * 0.26f).coerceAtLeast(2.dp.toPx())
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = stroke.width,
            cap = stroke.cap,
        )
        drawLine(
            color = color,
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
            strokeWidth = stroke.width,
            cap = stroke.cap,
        )
    }
}

@Composable
private fun NutPieceBadge(phaseOffset: Float) {
    val colors = LocalBarudokoColors.current
    val scale = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.45f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize(0.84f)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.dp)
                .background(colors.shadow, CircleShape),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.pieceBg, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            ChestnutIllustration(
                modifier = Modifier.fillMaxSize(0.76f),
                showFace = true,
                mood = ChestnutMood.HAPPY,
                animated = true,
                animationPhaseOffset = phaseOffset,
            )
        }
    }
}

@Composable
private fun SparkleBurst(trigger: Int, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier) {
            val t = progress.value
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension * 0.92f
            val sparkleColors = listOf(SparkleGold, SparklePink, SparkleMint)
            val alpha = (1f - t).coerceIn(0f, 1f)
            val radius = (size.minDimension * 0.14f) * (1f - t * 0.55f)
            for (i in 0 until 8) {
                val angle = (i * 45.0 + 22.5) * Math.PI / 180.0
                val dist = maxR * (0.28f + t * 0.65f)
                val x = cx + cos(angle).toFloat() * dist
                val y = cy + sin(angle).toFloat() * dist
                drawCircle(
                    color = sparkleColors[i % sparkleColors.size].copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
        }
    }
}
