package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class RegionGradient(
    val start: Color,
    val end: Color,
    val bevel: Color,
    val rim: Color,
)

// Light Theme — soft lavender-to-peach wash with crisp candy ink
val LightBgBase = Color(0xFFF4EEFF)
val LightBgGradStart = Color(0xFFEDE2FF)
val LightBgGradMid = Color(0xFFFFE5F2)
val LightBgGradEnd = Color(0xFFFFEED9)
val LightInk = Color(0xFF2A1F4D)
val LightSoft = Color(0xFF6A5F94)
val LightCard = Color(0xFFFFFFFF)
val LightBoardTray = Color(0xFFE7DCF7)
val LightLine = Color(0xFF2A1F4D)
val LightGrid = Color(0x3D2A1F4D)
val LightAccent = Color(0xFFFF4D88)
val LightAccentGradEnd = Color(0xFFFF8833)
val LightAccentInk = Color(0xFFFFFFFF)
val LightChip = Color(0xFFE6DDFF)
val LightDanger = Color(0xFFE5384F)
val LightGrad1 = Color(0xFFFF3E84)
val LightGrad2 = Color(0xFFFF8A2B)
val LightPieceBg = Color(0xECFFFFFF)
val LightShadow = Color(0x332A1F4D)
val LightOverlayScrim = Color(0xA61A1440)

val LightRegionGradients = listOf(
    // r0 candy strawberry pink
    RegionGradient(Color(0xFFFFC1D1), Color(0xFFFF729C), Color(0xFFD94A76), Color(0xFF8C2547)),
    // r1 juicy mango amber
    RegionGradient(Color(0xFFFFE082), Color(0xFFFFA726), Color(0xFFD87E07), Color(0xFF8A4B00)),
    // r2 fresh mint lime
    RegionGradient(Color(0xFFB9F6A9), Color(0xFF5CD66C), Color(0xFF34A646), Color(0xFF1A6B29)),
    // r3 vibrant sky cyan
    RegionGradient(Color(0xFFA2DCFF), Color(0xFF42A5F5), Color(0xFF1E78C9), Color(0xFF0E4982)),
    // r4 dreamy lavender violet
    RegionGradient(Color(0xFFD8C6FF), Color(0xFF9C72FF), Color(0xFF7045D6), Color(0xFF42218A)),
    // r5 sunny lemon sherbet
    RegionGradient(Color(0xFFFFF8A6), Color(0xFFFFD93B), Color(0xFFD1AA08), Color(0xFF7F6300)),
    // r6 warm coral peach
    RegionGradient(Color(0xFFFFC19E), Color(0xFFFF7B47), Color(0xFFD45222), Color(0xFF822D0E)),
    // r7 tropical aqua teal
    RegionGradient(Color(0xFF99F5E3), Color(0xFF28C9B2), Color(0xFF119986), Color(0xFF076155)),
    // r8 toasted caramel sand
    RegionGradient(Color(0xFFF5D8BA), Color(0xFFD69F6E), Color(0xFFA67245), Color(0xFF6B4323)),
    // r9 soft blueberry slate
    RegionGradient(Color(0xFFCFD8EE), Color(0xFF8398C4), Color(0xFF576D99), Color(0xFF344566)),
)

val LightRegionColors = LightRegionGradients.map { it.end }

// Dark Theme — deep plum with glowing jewel-candy gradients
val DarkBgBase = Color(0xFF181238)
val DarkBgGradStart = Color(0xFF191342)
val DarkBgGradMid = Color(0xFF2B143E)
val DarkBgGradEnd = Color(0xFF221432)
val DarkInk = Color(0xFFF3EFFF)
val DarkSoft = Color(0xFFB7AFE2)
val DarkCard = Color(0xFF261F4F)
val DarkBoardTray = Color(0xFF140E30)
val DarkLine = Color(0xFF0C091F)
val DarkGrid = Color(0x38FFFFFF)
val DarkAccent = Color(0xFFFF6BA1)
val DarkAccentGradEnd = Color(0xFFFFA54F)
val DarkAccentInk = Color(0xFF1B1030)
val DarkChip = Color(0xFF332C66)
val DarkDanger = Color(0xFFFF5C73)
val DarkGrad1 = Color(0xFFFF8FB4)
val DarkGrad2 = Color(0xFFFFB861)
val DarkPieceBg = Color(0xEBFFF8EC)
val DarkShadow = Color(0x73000000)
val DarkOverlayScrim = Color(0xB3120C2B)

val DarkRegionGradients = listOf(
    // r0 berry magenta
    RegionGradient(Color(0xFFE05D89), Color(0xFFA63059), Color(0xFF6B1836), Color(0xFF19081C)),
    // r1 warm honey gold
    RegionGradient(Color(0xFFE5AE2B), Color(0xFFAC7609), Color(0xFF6E4A02), Color(0xFF1A1208)),
    // r2 luminous emerald
    RegionGradient(Color(0xFF56BD6C), Color(0xFF2B803F), Color(0xFF185025), Color(0xFF091B12)),
    // r3 electric cobalt
    RegionGradient(Color(0xFF4BA0E8), Color(0xFF1E64A8), Color(0xFF103E6B), Color(0xFF071526)),
    // r4 royal amethyst
    RegionGradient(Color(0xFF9C7BF0), Color(0xFF6140BA), Color(0xFF3C237D), Color(0xFF120B26)),
    // r5 citrus chartreuse
    RegionGradient(Color(0xFFCAC73D), Color(0xFF8F8C15), Color(0xFF5C5907), Color(0xFF1A1905)),
    // r6 glowing tangerine
    RegionGradient(Color(0xFFE87E45), Color(0xFFAD471C), Color(0xFF6E290D), Color(0xFF1F0C08)),
    // r7 deep jade teal
    RegionGradient(Color(0xFF3CC2AF), Color(0xFF177D70), Color(0xFF0C5249), Color(0xFF061A19)),
    // r8 cinnamon mocha
    RegionGradient(Color(0xFFB8926E), Color(0xFF7D5C3E), Color(0xFF4F3824), Color(0xFF1C130E)),
    // r9 twilight periwinkle
    RegionGradient(Color(0xFF7D91C4), Color(0xFF495A87), Color(0xFF2C3959), Color(0xFF0F1424)),
)

val DarkRegionColors = DarkRegionGradients.map { it.end }

// Chestnut illustration palette (consistent across light/dark)
val ChestnutShellDark = Color(0xFF5A2711)
val ChestnutShellMid = Color(0xFF8F4521)
val ChestnutShellHighlight = Color(0xFFC4713E)
val ChestnutBasePale = Color(0xFFE5BA8D)
val ChestnutBaseEdge = Color(0xFFBC8959)
val ChestnutOutline = Color(0xFF2A1F4D)
val ChestnutSpecular = Color(0xCCFFEAD2)
val ChestnutBlush = Color(0x99FF7A9C)
val ChestnutEye = Color(0xFF21142E)
val SparkleGold = Color(0xFFFFD84D)
val SparklePink = Color(0xFFFF6BA1)
val SparkleMint = Color(0xFF5CE6B8)
