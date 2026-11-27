package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val ObsidianVoltColorScheme = darkColorScheme(
    primary = ObsidianVoltAccent,
    onPrimary = ObsidianVoltCanvas,
    primaryContainer = ObsidianVoltAccentContainer,
    onPrimaryContainer = ObsidianVoltAccent,
    secondary = ObsidianVoltGreen,
    onSecondary = ObsidianVoltCanvas,
    secondaryContainer = ObsidianVoltGreenContainer,
    onSecondaryContainer = ObsidianVoltGreen,
    tertiary = ObsidianVoltFat,
    onTertiary = ObsidianVoltCanvas,
    tertiaryContainer = Color(0xFF2E1E04),
    onTertiaryContainer = ObsidianVoltFat,
    background = ObsidianVoltCanvas,
    onBackground = PrimaryInkDark,
    surface = ObsidianVoltSurface,
    onSurface = PrimaryInkDark,
    surfaceVariant = ObsidianVoltElevated,
    onSurfaceVariant = SecondaryInkDark,
    surfaceContainerLowest = ObsidianVoltCanvas,
    surfaceContainerLow = ObsidianVoltSurface,
    surfaceContainer = ObsidianVoltElevated,
    surfaceContainerHigh = ObsidianVoltSurfaceHigh,
    surfaceContainerHighest = ObsidianVoltTopRim,
    outline = ObsidianVoltTopRim,
    outlineVariant = Color.White.copy(alpha = 0.08f),
    error = HardwareRed,
    onError = ObsidianVoltCanvas
)

private val CarbonEmberColorScheme = darkColorScheme(
    primary = CarbonEmberAccent,
    onPrimary = Color.White,
    primaryContainer = CarbonEmberAccentContainer,
    onPrimaryContainer = CarbonEmberAccent,
    secondary = CarbonEmberGreen,
    onSecondary = CarbonEmberCanvas,
    secondaryContainer = CarbonEmberGreenContainer,
    onSecondaryContainer = CarbonEmberGreen,
    tertiary = CarbonEmberFat,
    onTertiary = CarbonEmberCanvas,
    tertiaryContainer = Color(0xFF2E1E04),
    onTertiaryContainer = CarbonEmberFat,
    background = CarbonEmberCanvas,
    onBackground = CarbonEmberCarbs,
    surface = CarbonEmberSurface,
    onSurface = CarbonEmberCarbs,
    surfaceVariant = CarbonEmberElevated,
    onSurfaceVariant = Color(0xFF9496A1),
    surfaceContainerLowest = CarbonEmberCanvas,
    surfaceContainerLow = CarbonEmberSurface,
    surfaceContainer = CarbonEmberElevated,
    surfaceContainerHigh = CarbonEmberSurfaceHigh,
    surfaceContainerHighest = CarbonEmberTopRim,
    outline = CarbonEmberTopRim,
    outlineVariant = Color.White.copy(alpha = 0.08f),
    error = HardwareRed,
    onError = CarbonEmberCanvas
)

private val ArcticMintColorScheme = darkColorScheme(
    primary = ArcticMintAccent,
    onPrimary = ArcticMintCanvas,
    primaryContainer = ArcticMintAccentContainer,
    onPrimaryContainer = ArcticMintAccent,
    secondary = ArcticMintAccent,
    onSecondary = ArcticMintCanvas,
    secondaryContainer = ArcticMintAccentContainer,
    onSecondaryContainer = ArcticMintAccent,
    tertiary = ArcticMintFat,
    onTertiary = ArcticMintCanvas,
    tertiaryContainer = ArcticMintCaloriesContainer,
    onTertiaryContainer = ArcticMintCalories,
    background = ArcticMintCanvas,
    onBackground = ArcticMintCarbs,
    surface = ArcticMintSurface,
    onSurface = ArcticMintCarbs,
    surfaceVariant = ArcticMintElevated,
    onSurfaceVariant = Color(0xFF8CA0B0),
    surfaceContainerLowest = ArcticMintCanvas,
    surfaceContainerLow = ArcticMintSurface,
    surfaceContainer = ArcticMintElevated,
    surfaceContainerHigh = ArcticMintSurfaceHigh,
    surfaceContainerHighest = ArcticMintTopRim,
    outline = ArcticMintTopRim,
    outlineVariant = Color.White.copy(alpha = 0.08f),
    error = HardwareRed,
    onError = ArcticMintCanvas
)

private val MidnightCobaltColorScheme = darkColorScheme(
    primary = MidnightCobaltAccent,
    onPrimary = Color.White,
    primaryContainer = MidnightCobaltAccentContainer,
    onPrimaryContainer = MidnightCobaltAccent,
    secondary = MidnightCobaltGreen,
    onSecondary = MidnightCobaltCanvas,
    secondaryContainer = MidnightCobaltGreenContainer,
    onSecondaryContainer = MidnightCobaltGreen,
    tertiary = MidnightCobaltFat,
    onTertiary = MidnightCobaltCanvas,
    tertiaryContainer = MidnightCobaltCaloriesContainer,
    onTertiaryContainer = MidnightCobaltCalories,
    background = MidnightCobaltCanvas,
    onBackground = MidnightCobaltCarbs,
    surface = MidnightCobaltSurface,
    onSurface = MidnightCobaltCarbs,
    surfaceVariant = MidnightCobaltElevated,
    onSurfaceVariant = Color(0xFF8E9BB5),
    surfaceContainerLowest = MidnightCobaltCanvas,
    surfaceContainerLow = MidnightCobaltSurface,
    surfaceContainer = MidnightCobaltElevated,
    surfaceContainerHigh = MidnightCobaltSurfaceHigh,
    surfaceContainerHighest = MidnightCobaltTopRim,
    outline = MidnightCobaltTopRim,
    outlineVariant = Color.White.copy(alpha = 0.08f),
    error = HardwareRed,
    onError = MidnightCobaltCanvas
)

private val AlabasterLightColorScheme = lightColorScheme(
    primary = AlabasterAccent,
    onPrimary = Color.White,
    primaryContainer = AlabasterAccentContainer,
    onPrimaryContainer = AlabasterAccent,
    secondary = AlabasterGreen,
    onSecondary = Color.White,
    secondaryContainer = AlabasterGreenContainer,
    onSecondaryContainer = AlabasterGreen,
    tertiary = AlabasterFat,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = AlabasterFat,
    background = AlabasterCanvas,
    onBackground = PrimaryInkLight,
    surface = AlabasterSurface,
    onSurface = PrimaryInkLight,
    surfaceVariant = AlabasterElevated,
    onSurfaceVariant = SecondaryInkLight,
    surfaceContainerLowest = AlabasterSurface,
    surfaceContainerLow = AlabasterCanvas,
    surfaceContainer = AlabasterElevated,
    surfaceContainerHigh = AlabasterSurfaceHigh,
    surfaceContainerHighest = AlabasterOutline,
    outline = AlabasterOutline,
    outlineVariant = Color.Black.copy(alpha = 0.08f),
    error = HardwareRedLight,
    onError = Color.White
)

val KinetiqShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KinetiqTheme(
    themeMode: ThemeMode = ThemeMode.OBSIDIAN_VOLT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val resolvedMode = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.OBSIDIAN_VOLT else ThemeMode.LIGHT
        else -> themeMode
    }
    val useDarkTheme = resolvedMode != ThemeMode.LIGHT

    val colorScheme = when (resolvedMode) {
        ThemeMode.OBSIDIAN_VOLT -> ObsidianVoltColorScheme
        ThemeMode.CARBON_EMBER -> CarbonEmberColorScheme
        ThemeMode.ARCTIC_MINT -> ArcticMintColorScheme
        ThemeMode.MIDNIGHT_COBALT -> MidnightCobaltColorScheme
        ThemeMode.LIGHT -> AlabasterLightColorScheme
        ThemeMode.SYSTEM -> ObsidianVoltColorScheme
    }
    val extendedColors = when (resolvedMode) {
        ThemeMode.OBSIDIAN_VOLT -> ObsidianVoltExtendedColors
        ThemeMode.CARBON_EMBER -> CarbonEmberExtendedColors
        ThemeMode.ARCTIC_MINT -> ArcticMintExtendedColors
        ThemeMode.MIDNIGHT_COBALT -> MidnightCobaltExtendedColors
        ThemeMode.LIGHT -> AlabasterExtendedColors
        ThemeMode.SYSTEM -> ObsidianVoltExtendedColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KinetiqTypography,
            shapes = KinetiqShapes,
            content = content
        )
    }
}

object KinetiqThemeExtras {
    val colors: KinetiqExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
