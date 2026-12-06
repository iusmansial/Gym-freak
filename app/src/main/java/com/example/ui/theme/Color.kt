package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Shared Ink Tokens ---
val PrimaryInkDark = Color(0xFFF4F6FA)
val SecondaryInkDark = Color(0xFF8E95A5)
val TertiaryInkDark = Color(0xFF5C6373)

val PrimaryInkLight = Color(0xFF111216)
val SecondaryInkLight = Color(0xFF5A5D66)
val TertiaryInkLight = Color(0xFF8A8D96)

// --- 1. Obsidian Volt (Dark) ---
val ObsidianVoltCanvas = Color(0xFF08090C)
val ObsidianVoltSurface = Color(0xFF12141B)
val ObsidianVoltElevated = Color(0xFF1B1F2A)
val ObsidianVoltSurfaceHigh = Color(0xFF232836)
val ObsidianVoltTopRim = Color(0xFF2B3242)
val ObsidianVoltAccent = Color(0xFFC9FF2E)
val ObsidianVoltAccentContainer = Color(0xFF1C2507)
val ObsidianVoltCalories = Color(0xFFFF6B4A)
val ObsidianVoltCaloriesContainer = Color(0xFF2B1410)
val ObsidianVoltGreen = Color(0xFF2CE688)
val ObsidianVoltGreenContainer = Color(0xFF0B291B)
val ObsidianVoltCarbs = Color(0xFFF4F6FA)
val ObsidianVoltFat = Color(0xFFFFB020)
val ObsidianVoltHydration = Color(0xFF7FA8C9)
val ObsidianVoltHydrationContainer = Color(0xFF12202C)

// --- 2. Alabaster Studio (Light) ---
val AlabasterCanvas = Color(0xFFF4F4F0)
val AlabasterSurface = Color(0xFFFFFFFF)
val AlabasterElevated = Color(0xFFEAEAE4)
val AlabasterSurfaceHigh = Color(0xFFDFDFD8)
val AlabasterOutline = Color(0xFFD2D2CA)
val AlabasterTopRim = Color(0x18000000)
val AlabasterBottomRim = Color(0x0A000000)
val AlabasterAccent = Color(0xFFE8431F)
val AlabasterAccentContainer = Color(0xFFFDE8E3)
val AlabasterGreen = Color(0xFF15803D)
val AlabasterGreenContainer = Color(0xFFDCFCE7)
val AlabasterCarbs = Color(0xFF18181B)
val AlabasterFat = Color(0xFFD97706)
val AlabasterHydration = Color(0xFF475569)
val AlabasterHydrationContainer = Color(0xFFE2E8F0)

val HardwareRed = Color(0xFFFF453A)
val HardwareRedLight = Color(0xFFD70015)

// Compatibility aliases
val OledBlack = ObsidianVoltCanvas
val NeutralCarbon = ObsidianVoltSurface
val MachinedGraphite = ObsidianVoltElevated
val VoltLime = ObsidianVoltAccent
val CompletionGreen = ObsidianVoltGreen

@Immutable
data class KinetiqExtendedColors(
    val accent: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val hydration: Color,
    val hydrationContainer: Color,
    val calories: Color,
    val caloriesContainer: Color,
    val protein: Color,
    val proteinContainer: Color,
    val carbs: Color,
    val fat: Color,
    val success: Color,
    val successContainer: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val subtleBorder: Color,
    val cardRimTop: Color,
    val cardRimBottom: Color,
    val heroGlow: Color,
    val textMuted: Color,
    val textTertiary: Color,
    val isDark: Boolean
)

val ObsidianVoltExtendedColors = KinetiqExtendedColors(
    accent = ObsidianVoltAccent,
    accentContainer = ObsidianVoltAccentContainer,
    onAccent = ObsidianVoltCanvas,
    hydration = ObsidianVoltHydration,
    hydrationContainer = ObsidianVoltHydrationContainer,
    calories = ObsidianVoltCalories,
    caloriesContainer = ObsidianVoltCaloriesContainer,
    protein = ObsidianVoltGreen,
    proteinContainer = ObsidianVoltGreenContainer,
    carbs = ObsidianVoltCarbs,
    fat = ObsidianVoltFat,
    success = ObsidianVoltGreen,
    successContainer = ObsidianVoltGreenContainer,
    cardSurface = ObsidianVoltSurface,
    cardSurfaceElevated = ObsidianVoltElevated,
    subtleBorder = Color.White.copy(alpha = 0.08f),
    cardRimTop = ObsidianVoltTopRim,
    cardRimBottom = Color.White.copy(alpha = 0.04f),
    heroGlow = ObsidianVoltAccent,
    textMuted = SecondaryInkDark,
    textTertiary = TertiaryInkDark,
    isDark = true
)

val AlabasterExtendedColors = KinetiqExtendedColors(
    accent = AlabasterAccent,
    accentContainer = AlabasterAccentContainer,
    onAccent = Color.White,
    hydration = AlabasterHydration,
    hydrationContainer = AlabasterHydrationContainer,
    calories = AlabasterAccent,
    caloriesContainer = AlabasterAccentContainer,
    protein = AlabasterGreen,
    proteinContainer = AlabasterGreenContainer,
    carbs = AlabasterCarbs,
    fat = AlabasterFat,
    success = AlabasterGreen,
    successContainer = AlabasterGreenContainer,
    cardSurface = AlabasterSurface,
    cardSurfaceElevated = AlabasterElevated,
    subtleBorder = Color.Black.copy(alpha = 0.08f),
    cardRimTop = AlabasterTopRim,
    cardRimBottom = AlabasterBottomRim,
    heroGlow = AlabasterAccent,
    textMuted = SecondaryInkLight,
    textTertiary = TertiaryInkLight,
    isDark = false
)

// Compatibility aliases
val DarkExtendedColors = ObsidianVoltExtendedColors
val LightExtendedColors = AlabasterExtendedColors

val LocalExtendedColors = staticCompositionLocalOf { ObsidianVoltExtendedColors }
