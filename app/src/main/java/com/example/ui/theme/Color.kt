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

// --- 1. Obsidian Volt (Default Dark) ---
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

// --- 2. Carbon Ember (Equinox / Nike Pro Dark) ---
val CarbonEmberCanvas = Color(0xFF09090C)
val CarbonEmberSurface = Color(0xFF141418)
val CarbonEmberElevated = Color(0xFF1E1E25)
val CarbonEmberSurfaceHigh = Color(0xFF272730)
val CarbonEmberTopRim = Color(0xFF32323D)
val CarbonEmberAccent = Color(0xFFFF4F28)
val CarbonEmberAccentContainer = Color(0xFF2B120B)
val CarbonEmberGreen = Color(0xFF2AD17B)
val CarbonEmberGreenContainer = Color(0xFF0B2618)
val CarbonEmberCarbs = Color(0xFFF6F6F8)
val CarbonEmberFat = Color(0xFFFFB020)
val CarbonEmberHydration = Color(0xFF8E97A8)
val CarbonEmberHydrationContainer = Color(0xFF1B1E24)

// --- 3. Arctic Mint (Nordic Minimal Dark) ---
val ArcticMintCanvas = Color(0xFF070B0E)
val ArcticMintSurface = Color(0xFF10171D)
val ArcticMintElevated = Color(0xFF18232C)
val ArcticMintSurfaceHigh = Color(0xFF22303C)
val ArcticMintTopRim = Color(0xFF2A3B49)
val ArcticMintAccent = Color(0xFF2AF5A8)
val ArcticMintAccentContainer = Color(0xFF08291E)
val ArcticMintCalories = Color(0xFFFF8A3D)
val ArcticMintCaloriesContainer = Color(0xFF2C190B)
val ArcticMintCarbs = Color(0xFFF2F7FA)
val ArcticMintFat = Color(0xFFFBBF24)
val ArcticMintHydration = Color(0xFF7DA0B8)
val ArcticMintHydrationContainer = Color(0xFF12212B)

// --- 4. Midnight Cobalt (Strava / Peloton Dark) ---
val MidnightCobaltCanvas = Color(0xFF080B12)
val MidnightCobaltSurface = Color(0xFF111622)
val MidnightCobaltElevated = Color(0xFF1A2233)
val MidnightCobaltSurfaceHigh = Color(0xFF232D42)
val MidnightCobaltTopRim = Color(0xFF2C3954)
val MidnightCobaltAccent = Color(0xFF4D8BFF)
val MidnightCobaltAccentContainer = Color(0xFF0E1D3B)
val MidnightCobaltCalories = Color(0xFFFF6B4A)
val MidnightCobaltCaloriesContainer = Color(0xFF2B1410)
val MidnightCobaltGreen = Color(0xFF2CE688)
val MidnightCobaltGreenContainer = Color(0xFF0B291B)
val MidnightCobaltCarbs = Color(0xFFF4F7FC)
val MidnightCobaltFat = Color(0xFFFFB020)
val MidnightCobaltHydration = Color(0xFF8494B2)
val MidnightCobaltHydrationContainer = Color(0xFF151D2C)

// --- 5. Alabaster Studio (Light) ---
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

val CarbonEmberExtendedColors = KinetiqExtendedColors(
    accent = CarbonEmberAccent,
    accentContainer = CarbonEmberAccentContainer,
    onAccent = Color.White,
    hydration = CarbonEmberHydration,
    hydrationContainer = CarbonEmberHydrationContainer,
    calories = CarbonEmberAccent,
    caloriesContainer = CarbonEmberAccentContainer,
    protein = CarbonEmberGreen,
    proteinContainer = CarbonEmberGreenContainer,
    carbs = CarbonEmberCarbs,
    fat = CarbonEmberFat,
    success = CarbonEmberGreen,
    successContainer = CarbonEmberGreenContainer,
    cardSurface = CarbonEmberSurface,
    cardSurfaceElevated = CarbonEmberElevated,
    subtleBorder = Color.White.copy(alpha = 0.08f),
    cardRimTop = CarbonEmberTopRim,
    cardRimBottom = Color.White.copy(alpha = 0.04f),
    heroGlow = CarbonEmberAccent,
    textMuted = Color(0xFF9496A1),
    textTertiary = Color(0xFF606370),
    isDark = true
)

val ArcticMintExtendedColors = KinetiqExtendedColors(
    accent = ArcticMintAccent,
    accentContainer = ArcticMintAccentContainer,
    onAccent = ArcticMintCanvas,
    hydration = ArcticMintHydration,
    hydrationContainer = ArcticMintHydrationContainer,
    calories = ArcticMintCalories,
    caloriesContainer = ArcticMintCaloriesContainer,
    protein = ArcticMintAccent,
    proteinContainer = ArcticMintAccentContainer,
    carbs = ArcticMintCarbs,
    fat = ArcticMintFat,
    success = ArcticMintAccent,
    successContainer = ArcticMintAccentContainer,
    cardSurface = ArcticMintSurface,
    cardSurfaceElevated = ArcticMintElevated,
    subtleBorder = Color.White.copy(alpha = 0.08f),
    cardRimTop = ArcticMintTopRim,
    cardRimBottom = Color.White.copy(alpha = 0.04f),
    heroGlow = ArcticMintAccent,
    textMuted = Color(0xFF8CA0B0),
    textTertiary = Color(0xFF566878),
    isDark = true
)

val MidnightCobaltExtendedColors = KinetiqExtendedColors(
    accent = MidnightCobaltAccent,
    accentContainer = MidnightCobaltAccentContainer,
    onAccent = Color.White,
    hydration = MidnightCobaltHydration,
    hydrationContainer = MidnightCobaltHydrationContainer,
    calories = MidnightCobaltCalories,
    caloriesContainer = MidnightCobaltCaloriesContainer,
    protein = MidnightCobaltGreen,
    proteinContainer = MidnightCobaltGreenContainer,
    carbs = MidnightCobaltCarbs,
    fat = MidnightCobaltFat,
    success = MidnightCobaltGreen,
    successContainer = MidnightCobaltGreenContainer,
    cardSurface = MidnightCobaltSurface,
    cardSurfaceElevated = MidnightCobaltElevated,
    subtleBorder = Color.White.copy(alpha = 0.08f),
    cardRimTop = MidnightCobaltTopRim,
    cardRimBottom = Color.White.copy(alpha = 0.04f),
    heroGlow = MidnightCobaltAccent,
    textMuted = Color(0xFF8E9BB5),
    textTertiary = Color(0xFF586580),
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
