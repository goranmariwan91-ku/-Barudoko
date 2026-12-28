package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalBarudokoColors
import com.example.ui.theme.NotoSansArabicFontFamily

@Composable
fun WordmarkHeader(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBarudokoColors.current
    Box(modifier = modifier.fillMaxWidth()) {
        // Wordmark centered in LTR direction with playful animated chestnut mascot
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChestnutIllustration(
                    modifier = Modifier.size(42.dp),
                    withShadow = true,
                    showFace = true,
                    mood = ChestnutMood.PLAYFUL_IDLE,
                    animated = true,
                )
                Text(
                    text = stringResource(R.string.wordmark),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 33.sp,
                        lineHeight = 36.sp,
                        letterSpacing = 0.5.sp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(colors.wordGrad1, colors.wordGrad2),
                        ),
                    ),
                )
            }
        }

        // Subtle theme toggle button (48.dp touch target)
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("theme_toggle_button"),
        ) {
            Icon(
                imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = colors.soft,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun StatPill(
    modifier: Modifier = Modifier,
    horizontalPadding: Int = 14,
    content: @Composable () -> Unit,
) {
    val colors = LocalBarudokoColors.current
    val shape = RoundedCornerShape(percent = 50)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(colors.line, shape),
        )
        Row(
            modifier = Modifier
                .background(colors.card, shape)
                .border(2.dp, colors.line, shape)
                .defaultMinSize(minHeight = 38.dp)
                .padding(horizontal = horizontalPadding.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

@Composable
fun HeartsPill(
    hearts: Int,
    maxHearts: Int,
    heartLostTrigger: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBarudokoColors.current
    val cd = stringResource(R.string.cd_hearts_label, hearts, maxHearts)
    val shape = RoundedCornerShape(percent = 50)
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(heartLostTrigger) {
        if (heartLostTrigger > 0) {
            pulseScale.snapTo(1.18f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pulseScale.value
                scaleY = pulseScale.value
            }
            .semantics { contentDescription = cd },
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(colors.line, shape),
        )
        Row(
            modifier = Modifier
                .background(colors.card, shape)
                .border(2.dp, colors.line, shape)
                .defaultMinSize(minHeight = 38.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (i in 0 until maxHearts) {
                HeartGlyph(
                    filled = i < hearts,
                    tint = colors.danger,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun HeartGlyph(
    filled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val animatedFill by animateColorAsState(
        targetValue = if (filled) tint else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "heart_fill",
    )
    Canvas(
        modifier = modifier.alpha(if (filled) 1f else 0.42f),
    ) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val path = Path().apply {
            moveTo(12f * sx, 21f * sy)
            cubicTo(12f * sx, 21f * sy, 4.5f * sx, 16.4f * sy, 2.5f * sx, 11.8f * sy)
            cubicTo(1.2f * sx, 8.4f * sy, 3.2f * sx, 5f * sy, 6.6f * sx, 5f * sy)
            cubicTo(8.6f * sx, 5f * sy, 10.2f * sx, 6.1f * sy, 12f * sx, 8f * sy)
            cubicTo(13.8f * sx, 6.1f * sy, 15.4f * sx, 5f * sy, 17.4f * sx, 5f * sy)
            cubicTo(20.8f * sx, 5f * sy, 22.8f * sx, 8.4f * sy, 21.5f * sx, 11.8f * sy)
            cubicTo(19.5f * sx, 16.4f * sy, 12f * sx, 21f * sy, 12f * sx, 21f * sy)
            close()
        }
        if (filled) {
            drawPath(path = path, color = animatedFill, style = Fill)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.6f * minOf(sx, sy), join = StrokeJoin.Round),
        )
    }
}

enum class BarudokoActionIcon {
    UNDO,
    HINT,
    RESTART,
}

@Composable
fun ChunkyActionButton(
    label: String,
    icon: BarudokoActionIcon,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
) {
    val colors = LocalBarudokoColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(14.dp)
    val pressOffset = if (pressed && enabled) 2.dp else 0.dp
    val hintCd = badgeCount?.let { stringResource(R.string.cd_hint_remaining, it) }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .semantics(mergeDescendants = true) {
                if (hintCd != null) {
                    contentDescription = "$label، $hintCd"
                }
            },
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(colors.line, shape),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .background(colors.card, shape)
                .border(2.dp, colors.line, shape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    onClick = onClick,
                )
                .testTag(testTag)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ActionGlyph(
                icon = icon,
                color = colors.ink,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                fontFamily = NotoSansArabicFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = colors.ink,
                maxLines = 1,
            )
        }

        if (badgeCount != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-9).dp + pressOffset)
                        .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(colors.accent, colors.accentGradEnd),
                            ),
                            shape = CircleShape,
                        )
                        .border(2.dp, colors.line, CircleShape)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        color = colors.accentInk,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionGlyph(
    icon: BarudokoActionIcon,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 2.1f * minOf(sx, sy),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        when (icon) {
            BarudokoActionIcon.UNDO -> {
                val p = Path().apply {
                    moveTo(9f * sx, 14f * sy)
                    lineTo(4f * sx, 9f * sy)
                    lineTo(9f * sx, 4f * sy)
                    moveTo(4f * sx, 9f * sy)
                    lineTo(14f * sx, 9f * sy)
                    cubicTo(20f * sx, 9f * sy, 20f * sx, 21f * sy, 14f * sx, 21f * sy)
                    lineTo(11f * sx, 21f * sy)
                }
                drawPath(path = p, color = color, style = stroke)
            }
            BarudokoActionIcon.HINT -> {
                val bulb = Path().apply {
                    moveTo(12f * sx, 3f * sy)
                    cubicTo(8.2f * sx, 3f * sy, 5.5f * sx, 6f * sy, 5.5f * sx, 9.5f * sy)
                    cubicTo(5.5f * sx, 11.7f * sy, 6.7f * sx, 13.6f * sy, 8.2f * sx, 14.7f * sy)
                    cubicTo(8.8f * sx, 15.1f * sy, 9.2f * sx, 15.9f * sy, 9.2f * sx, 16.7f * sy)
                    lineTo(14.8f * sx, 16.7f * sy)
                    cubicTo(14.8f * sx, 15.9f * sy, 15.2f * sx, 15.1f * sy, 15.8f * sx, 14.7f * sy)
                    cubicTo(17.3f * sx, 13.6f * sy, 18.5f * sx, 11.7f * sy, 18.5f * sx, 9.5f * sy)
                    cubicTo(18.5f * sx, 6f * sy, 15.8f * sx, 3f * sy, 12f * sx, 3f * sy)
                    close()
                    moveTo(9f * sx, 19f * sy)
                    lineTo(15f * sx, 19f * sy)
                    moveTo(10f * sx, 21.8f * sy)
                    lineTo(14f * sx, 21.8f * sy)
                }
                drawPath(path = bulb, color = color, style = stroke)
            }
            BarudokoActionIcon.RESTART -> {
                drawArc(
                    color = color,
                    startAngle = -140f,
                    sweepAngle = 315f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(4f * sx, 4f * sy),
                    size = androidx.compose.ui.geometry.Size(16f * sx, 16f * sy),
                    style = stroke,
                )
                val arrow = Path().apply {
                    moveTo(4f * sx, 4f * sy)
                    lineTo(4f * sx, 9.2f * sy)
                    lineTo(9.2f * sx, 9.2f * sy)
                }
                drawPath(path = arrow, color = color, style = stroke)
            }
        }
    }
}

@Composable
fun ChunkyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBarudokoColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(14.dp)
    val pressOffset = if (pressed) 2.dp else 0.dp

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(colors.line, shape),
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(colors.accent, colors.accentGradEnd),
                    ),
                    shape = shape,
                )
                .border(2.dp, colors.line, shape)
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    onClick = onClick,
                )
                .testTag(testTag)
                .padding(horizontal = 28.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontFamily = NotoSansArabicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.accentInk,
            )
        }
    }
}
