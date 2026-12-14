package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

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
        ThemeMode.LIGHT -> AlabasterLightColorScheme
        ThemeMode.OBSIDIAN_VOLT, ThemeMode.SYSTEM -> ObsidianVoltColorScheme
    }
    val extendedColors = when (resolvedMode) {
        ThemeMode.LIGHT -> AlabasterExtendedColors
        ThemeMode.OBSIDIAN_VOLT, ThemeMode.SYSTEM -> ObsidianVoltExtendedColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view, useDarkTheme) {
            val activity = view.context.findActivity()
            if (activity is ComponentActivity) {
                val darkBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                val lightBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                val navBarStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.argb(0xCC, 0x09, 0x0B, 0x0E))
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.argb(0xCC, 0xF5, 0xF5, 0xF0))
                }
                activity.enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) darkBarStyle else lightBarStyle,
                    navigationBarStyle = navBarStyle
                )
            } else {
                val window = activity?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !useDarkTheme
                    controller.isAppearanceLightNavigationBars = !useDarkTheme
                }
            }
            onDispose {}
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
