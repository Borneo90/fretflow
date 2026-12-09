package com.fretflow.guitar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FretFlowColors {
    val Background = Color(0xFF0E1117)
    val Surface = Color(0xFF161C26)
    val SurfaceElevated = Color(0xFF1F2735)
    val SurfaceHighlight = Color(0xFF283347)
    val BorderSubtle = Color(0xFF2D384D)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val AccentAmber = Color(0xFFF59E0B)
    val AccentAmberContainer = Color(0xFF3A290B)
    val AccentEmerald = Color(0xFF10B981)
    val AccentEmeraldContainer = Color(0xFF0A3327)
    val AccentSky = Color(0xFF38BDF8)
    val AccentSkyContainer = Color(0xFF0C2D42)
    val AccentCoral = Color(0xFFF43F5E)
    val AccentCoralContainer = Color(0xFF3D121D)
    val AnchorHalo = Color(0xFF2DD4BF)

    // Yousician-matched guitar fretting-hand finger colors
    val Finger1Index = Color(0xFFFACC15)   // Yellow
    val Finger2Middle = Color(0xFFEC4899)  // Pink / Magenta
    val Finger3Ring = Color(0xFF3B82F6)    // Blue
    val Finger4Pinky = Color(0xFFF97316)   // Orange
    val OpenStringGray = Color(0xFFCBD5E1) // Gray (Open string)

    // Tactile rosewood guitar neck tones
    val WoodDark = Color(0xFF241B16)
    val WoodMid = Color(0xFF32251E)
    val NutIvory = Color(0xFFF5EFE6)
    val FretWire = Color(0xFF94A3B8)
    val InlayPearl = Color(0x40E2E8F0)
    val StringBronze = Color(0xFFD6C7B2)
    val StringActiveGlow = Color(0xFFFBBF24)

    fun fingerColor(finger: Int): Color = when (finger) {
        1 -> Finger1Index   // Yellow
        2 -> Finger2Middle  // Pink
        3 -> Finger3Ring    // Blue
        4 -> Finger4Pinky   // Orange
        else -> Finger1Index
    }

    fun fingerOnColor(finger: Int): Color = when (finger) {
        2, 3 -> Color.White
        else -> Color(0xFF0A0E14)
    }

    fun fingerName(finger: Int): String = when (finger) {
        1 -> "Index"
        2 -> "Middle"
        3 -> "Ring"
        4 -> "Pinky"
        else -> "Finger $finger"
    }
}

private val FretFlowDarkScheme = darkColorScheme(
    primary = FretFlowColors.AccentAmber,
    onPrimary = Color(0xFF181205),
    primaryContainer = FretFlowColors.AccentAmberContainer,
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = FretFlowColors.AccentSky,
    onSecondary = Color(0xFF041C2B),
    secondaryContainer = FretFlowColors.AccentSkyContainer,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = FretFlowColors.AccentEmerald,
    onTertiary = Color(0xFF032118),
    tertiaryContainer = FretFlowColors.AccentEmeraldContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = FretFlowColors.Background,
    onBackground = FretFlowColors.TextPrimary,
    surface = FretFlowColors.Surface,
    onSurface = FretFlowColors.TextPrimary,
    surfaceVariant = FretFlowColors.SurfaceElevated,
    onSurfaceVariant = FretFlowColors.TextSecondary,
    outline = FretFlowColors.BorderSubtle,
    error = FretFlowColors.AccentCoral,
    onError = Color.White
)

private val FretFlowTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun FretFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FretFlowDarkScheme,
        typography = FretFlowTypography,
        content = content
    )
}
