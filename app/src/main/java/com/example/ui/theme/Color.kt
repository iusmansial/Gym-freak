package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Obsidian Dark Palette (Primary Experience) ---
val ObsidianBackground = Color(0xFF0A0D11)
val ObsidianSurface = Color(0xFF12161D)
val ObsidianSurfaceContainer = Color(0xFF181E27)
val ObsidianSurfaceHigh = Color(0xFF212935)
val ObsidianOutline = Color(0xFF2C3544)
val ObsidianOutlineSubtle = Color(0xFF1E2530)

val KineticLime = Color(0xFFB8FF3B)
val KineticLimeDim = Color(0xFF8CD41B)
val KineticLimeContainer = Color(0xFF1E2D0E)
val OnKineticLime = Color(0xFF0B1402)

val GlacierCyan = Color(0xFF38BDF8)
val GlacierCyanContainer = Color(0xFF0E2635)
val CoralAmber = Color(0xFFFB923C)
val CoralAmberContainer = Color(0xFF331E0E)
val VioletPulse = Color(0xFFA78BFA)
val VioletPulseContainer = Color(0xFF231B3A)
val EmeraldSuccess = Color(0xFF34D399)
val CrimsonError = Color(0xFFF87171)

val TextPrimaryDark = Color(0xFFF3F6FA)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextTertiaryDark = Color(0xFF64748B)

// --- Alabaster Light Palette (Optional Polished Light Theme) ---
val AlabasterBackground = Color(0xFFF5F7FA)
val AlabasterSurface = Color(0xFFFFFFFF)
val AlabasterSurfaceContainer = Color(0xFFECEFF4)
val AlabasterSurfaceHigh = Color(0xFFE2E8F0)
val AlabasterOutline = Color(0xFFCBD5E1)
val AlabasterOutlineSubtle = Color(0xFFE2E8F0)

val ForestAccent = Color(0xFF15803D)
val ForestAccentContainer = Color(0xFFDCFCE7)
val OnForestAccent = Color(0xFFFFFFFF)

val OceanCyanLight = Color(0xFF0284C7)
val OceanCyanContainerLight = Color(0xFFE0F2FE)
val BurntAmberLight = Color(0xFFEA580C)
val BurntAmberContainerLight = Color(0xFFFFEDD5)
val DeepVioletLight = Color(0xFF7C3AED)
val DeepVioletContainerLight = Color(0xFFEDE9FE)
val EmeraldSuccessLight = Color(0xFF059669)
val CrimsonErrorLight = Color(0xFFDC2626)

val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)
val TextTertiaryLight = Color(0xFF64748B)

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
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val subtleBorder: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val DarkExtendedColors = KinetiqExtendedColors(
    accent = KineticLime,
    accentContainer = KineticLimeContainer,
    onAccent = OnKineticLime,
    hydration = GlacierCyan,
    hydrationContainer = GlacierCyanContainer,
    calories = CoralAmber,
    caloriesContainer = CoralAmberContainer,
    protein = VioletPulse,
    proteinContainer = VioletPulseContainer,
    carbs = GlacierCyan,
    fat = CoralAmber,
    success = EmeraldSuccess,
    cardSurface = ObsidianSurface,
    cardSurfaceElevated = ObsidianSurfaceContainer,
    subtleBorder = ObsidianOutlineSubtle,
    textMuted = TextSecondaryDark,
    isDark = true
)

val LightExtendedColors = KinetiqExtendedColors(
    accent = ForestAccent,
    accentContainer = ForestAccentContainer,
    onAccent = OnForestAccent,
    hydration = OceanCyanLight,
    hydrationContainer = OceanCyanContainerLight,
    calories = BurntAmberLight,
    caloriesContainer = BurntAmberContainerLight,
    protein = DeepVioletLight,
    proteinContainer = DeepVioletContainerLight,
    carbs = OceanCyanLight,
    fat = BurntAmberLight,
    success = EmeraldSuccessLight,
    cardSurface = AlabasterSurface,
    cardSurfaceElevated = AlabasterSurfaceContainer,
    subtleBorder = AlabasterOutlineSubtle,
    textMuted = TextSecondaryLight,
    isDark = false
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }
