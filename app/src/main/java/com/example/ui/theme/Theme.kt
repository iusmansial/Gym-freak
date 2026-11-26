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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = KineticLime,
    onPrimary = OnKineticLime,
    primaryContainer = KineticLimeContainer,
    onPrimaryContainer = KineticLime,
    secondary = GlacierCyan,
    onSecondary = ObsidianBackground,
    secondaryContainer = GlacierCyanContainer,
    onSecondaryContainer = GlacierCyan,
    tertiary = CoralAmber,
    onTertiary = ObsidianBackground,
    tertiaryContainer = CoralAmberContainer,
    onTertiaryContainer = CoralAmber,
    background = ObsidianBackground,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = CrimsonError,
    onError = ObsidianBackground
)

private val LightColorScheme = lightColorScheme(
    primary = ForestAccent,
    onPrimary = OnForestAccent,
    primaryContainer = ForestAccentContainer,
    onPrimaryContainer = ForestAccent,
    secondary = OceanCyanLight,
    onSecondary = AlabasterSurface,
    secondaryContainer = OceanCyanContainerLight,
    onSecondaryContainer = OceanCyanLight,
    tertiary = BurntAmberLight,
    onTertiary = AlabasterSurface,
    tertiaryContainer = BurntAmberContainerLight,
    onTertiaryContainer = BurntAmberLight,
    background = AlabasterBackground,
    onBackground = TextPrimaryLight,
    surface = AlabasterSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = AlabasterSurfaceContainer,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = AlabasterSurface,
    surfaceContainerLow = AlabasterBackground,
    surfaceContainer = AlabasterSurfaceContainer,
    surfaceContainerHigh = AlabasterSurfaceHigh,
    surfaceContainerHighest = AlabasterOutline,
    outline = AlabasterOutline,
    outlineVariant = AlabasterOutlineSubtle,
    error = CrimsonErrorLight,
    onError = AlabasterSurface
)

val KinetiqShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KinetiqTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (useDarkTheme) DarkExtendedColors else LightExtendedColors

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
