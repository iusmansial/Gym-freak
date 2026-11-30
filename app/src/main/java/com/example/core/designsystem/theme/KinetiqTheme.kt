package com.example.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.core.common.HapticController
import com.example.core.common.NoOpHapticController
import com.example.core.model.ThemePolarity

val LocalKinetiqHaptics = staticCompositionLocalOf<HapticController> { NoOpHapticController }

/** Authoritative accessor for Kinetiq Dual-Polarity colors, typography, and haptics. */
object KinetiqTheme {
    val colors: KinetiqColorScheme
        @Composable get() = LocalKinetiqColors.current

    val typography: KinetiqTextStyles
        @Composable get() = LocalKinetiqTypography.current
}

/** Root Compose theme for v3 screens and components (`Obsidian Dark` + `Warm Paper Light`). */
@Composable
fun KinetiqDesignTheme(
    polarity: ThemePolarity = ThemePolarity.DARK,
    hapticController: HapticController = NoOpHapticController,
    updateSystemBars: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (polarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> systemDark
    }
    val tokens = if (useDark) ObsidianDarkColors else WarmPaperLightColors
    val styles = remember { KinetiqTextStyles() }
    val materialScheme = remember(tokens) { tokens.toMaterialColorScheme() }

    val view = LocalView.current
    if (updateSystemBars && !view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(
        LocalKinetiqColors provides tokens,
        LocalKinetiqTypography provides styles,
        LocalKinetiqHaptics provides hapticController
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = styles.toMaterialTypography(),
            shapes = KinetiqDesignShapes,
            content = content
        )
    }
}

private fun KinetiqColorScheme.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        secondary = success,
        onSecondary = onSuccess,
        secondaryContainer = successContainer,
        onSecondaryContainer = onSuccessContainer,
        tertiary = warning,
        onTertiary = onAccent,
        tertiaryContainer = warningContainer,
        onTertiaryContainer = onWarningContainer,
        background = canvas,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        outline = borderHairline,
        outlineVariant = borderSubtle,
        error = destructive,
        onError = onDestructive,
        errorContainer = destructiveContainer,
        onErrorContainer = onDestructiveContainer
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        secondary = success,
        onSecondary = onSuccess,
        secondaryContainer = successContainer,
        onSecondaryContainer = onSuccessContainer,
        tertiary = warning,
        onTertiary = onAccent,
        tertiaryContainer = warningContainer,
        onTertiaryContainer = onWarningContainer,
        background = canvas,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        outline = borderHairline,
        outlineVariant = borderSubtle,
        error = destructive,
        onError = onDestructive,
        errorContainer = destructiveContainer,
        onErrorContainer = onDestructiveContainer
    )
}
