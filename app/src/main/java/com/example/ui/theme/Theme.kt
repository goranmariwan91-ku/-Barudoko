package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BarudokoColors(
    val isDark: Boolean,
    val bgBase: Color,
    val bgGradStart: Color,
    val bgGradMid: Color,
    val bgGradEnd: Color,
    val ink: Color,
    val soft: Color,
    val card: Color,
    val boardTray: Color,
    val line: Color,
    val grid: Color,
    val accent: Color,
    val accentGradEnd: Color,
    val accentInk: Color,
    val chip: Color,
    val danger: Color,
    val wordGrad1: Color,
    val wordGrad2: Color,
    val pieceBg: Color,
    val shadow: Color,
    val overlayScrim: Color,
    val regionGradients: List<RegionGradient>,
)

private val LightBarudokoColors = BarudokoColors(
    isDark = false,
    bgBase = LightBgBase,
    bgGradStart = LightBgGradStart,
    bgGradMid = LightBgGradMid,
    bgGradEnd = LightBgGradEnd,
    ink = LightInk,
    soft = LightSoft,
    card = LightCard,
    boardTray = LightBoardTray,
    line = LightLine,
    grid = LightGrid,
    accent = LightAccent,
    accentGradEnd = LightAccentGradEnd,
    accentInk = LightAccentInk,
    chip = LightChip,
    danger = LightDanger,
    wordGrad1 = LightGrad1,
    wordGrad2 = LightGrad2,
    pieceBg = LightPieceBg,
    shadow = LightShadow,
    overlayScrim = LightOverlayScrim,
    regionGradients = LightRegionGradients,
)

private val DarkBarudokoColors = BarudokoColors(
    isDark = true,
    bgBase = DarkBgBase,
    bgGradStart = DarkBgGradStart,
    bgGradMid = DarkBgGradMid,
    bgGradEnd = DarkBgGradEnd,
    ink = DarkInk,
    soft = DarkSoft,
    card = DarkCard,
    boardTray = DarkBoardTray,
    line = DarkLine,
    grid = DarkGrid,
    accent = DarkAccent,
    accentGradEnd = DarkAccentGradEnd,
    accentInk = DarkAccentInk,
    chip = DarkChip,
    danger = DarkDanger,
    wordGrad1 = DarkGrad1,
    wordGrad2 = DarkGrad2,
    pieceBg = DarkPieceBg,
    shadow = DarkShadow,
    overlayScrim = DarkOverlayScrim,
    regionGradients = DarkRegionGradients,
)

val LocalBarudokoColors = staticCompositionLocalOf { LightBarudokoColors }

private val BarudokoLightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightAccentInk,
    secondary = LightChip,
    onSecondary = LightInk,
    error = LightDanger,
    onError = Color.White,
    background = LightBgBase,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    onSurfaceVariant = LightSoft,
    outline = LightLine,
    outlineVariant = LightGrid,
)

private val BarudokoDarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkAccentInk,
    secondary = DarkChip,
    onSecondary = DarkInk,
    error = DarkDanger,
    onError = Color(0xFF1B1030),
    background = DarkBgBase,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    onSurfaceVariant = DarkSoft,
    outline = DarkLine,
    outlineVariant = DarkGrid,
)

private val BarudokoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun BarudokoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkBarudokoColors else LightBarudokoColors
    val scheme = if (darkTheme) BarudokoDarkColorScheme else BarudokoLightColorScheme

    CompositionLocalProvider(LocalBarudokoColors provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = BarudokoTypography,
            shapes = BarudokoShapes,
            content = content,
        )
    }
}
