package com.example.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.core.common.UnitConverter

/**
 * Dual-Polarity semantic color + Tactile Obsidian Glass palette (`Obsidian Dark` + `Warm Paper Light`).
 * Preserves restrained atmospheric lighting (no purple/cyan neon blobs) and crisp hue separation
 * between Signal Orange ([accent], 17–18deg) and Crimson Error/Destructive ([destructive], 345–350deg).
 */
@Immutable
data class KinetiqColorScheme(
    val canvas: Color,
    val navBar: Color,
    val surface: Color,
    val surfaceTop: Color,
    val surfaceBottom: Color,
    val surfaceElevated: Color,
    val elevatedTop: Color,
    val elevatedBottom: Color,
    val borderHairline: Color,
    val borderSubtle: Color,
    val specularTop: Color,
    val specularBottom: Color,
    val chromeGlass: Color,
    val chromeSpecularTop: Color,
    val chromePill: Color,
    val chromePillRim: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentTop: Color,
    val accentBottom: Color,
    val accentHighlightRim: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val ambientAccent: Color,
    val ambientSlate: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val milestone: Color,
    val milestoneContainer: Color,
    val onMilestoneContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val destructive: Color,
    val onDestructive: Color,
    val destructiveContainer: Color,
    val onDestructiveContainer: Color,
    val hydration: Color,
    val hydrationContainer: Color,
    val onHydrationContainer: Color,
    val emblemFrame: Color,
    val isDark: Boolean
)

val ObsidianDarkColors = KinetiqColorScheme(
    canvas = Color(0xFF000000),
    navBar = Color(0xFF0A0A0B),
    surface = Color(0xFF121215),
    surfaceTop = Color(0xFF1B1C22),
    surfaceBottom = Color(0xFF111216),
    surfaceElevated = Color(0xFF1B1B1F),
    elevatedTop = Color(0xFF23252C),
    elevatedBottom = Color(0xFF17181E),
    borderHairline = Color(0xFF27272C),
    borderSubtle = Color(0xFF1E1E24),
    specularTop = Color(0x24FFFFFF),
    specularBottom = Color(0x08FFFFFF),
    chromeGlass = Color(0xCC0D0E12),
    chromeSpecularTop = Color(0x24FFFFFF),
    chromePill = Color(0x26FF4D00),
    chromePillRim = Color(0x52FF4D00),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF8E8E95),
    textTertiary = Color(0xFF55555C),
    accent = Color(0xFFFF4D00),
    accentTop = Color(0xFFFF5E14),
    accentBottom = Color(0xFFE03E00),
    accentHighlightRim = Color(0x4DFFFFFF),
    onAccent = Color(0xFF0A0A0B),
    accentContainer = Color(0xFF2B1206),
    onAccentContainer = Color(0xFFFF4D00),
    ambientAccent = Color(0x1CFF4D00),
    ambientSlate = Color(0x1C64748B),
    success = Color(0xFF28CD56),
    onSuccess = Color(0xFF000000),
    successContainer = Color(0xFF0B2614),
    onSuccessContainer = Color(0xFF28CD56),
    milestone = Color(0xFFE5A93C),
    milestoneContainer = Color(0xFF261D0A),
    onMilestoneContainer = Color(0xFFE5A93C),
    warning = Color(0xFFF59E0B),
    warningContainer = Color(0xFF2B1D05),
    onWarningContainer = Color(0xFFF59E0B),
    destructive = Color(0xFFF43F5E),
    onDestructive = Color(0xFF0A0A0B),
    destructiveContainer = Color(0xFF2E0D15),
    onDestructiveContainer = Color(0xFFFF8095),
    hydration = Color(0xFF7E95AD),
    hydrationContainer = Color(0xFF151E28),
    onHydrationContainer = Color(0xFF7E95AD),
    emblemFrame = Color(0xFF141416),
    isDark = true
)

val WarmPaperLightColors = KinetiqColorScheme(
    canvas = Color(0xFFF6F5F0),
    navBar = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceTop = Color(0xFFFFFFFF),
    surfaceBottom = Color(0xFFF7F6F2),
    surfaceElevated = Color(0xFFECEAE2),
    elevatedTop = Color(0xFFF5F3EC),
    elevatedBottom = Color(0xFFECEAE2),
    borderHairline = Color(0xFFDEDCD3),
    borderSubtle = Color(0xFFE7E5DC),
    specularTop = Color(0xFFFFFFFF),
    specularBottom = Color(0xFFD5D2C7),
    chromeGlass = Color(0xD8FAF9F5),
    chromeSpecularTop = Color(0xFFDEDCD3),
    chromePill = Color(0x1CD63B00),
    chromePillRim = Color(0x47D63B00),
    textPrimary = Color(0xFF141416),
    textSecondary = Color(0xFF63636A),
    textTertiary = Color(0xFF9A9AA2),
    accent = Color(0xFFD63B00),
    accentTop = Color(0xFFE54500),
    accentBottom = Color(0xFFC23200),
    accentHighlightRim = Color(0x52FFFFFF),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFFCEEE7),
    onAccentContainer = Color(0xFFB83200),
    ambientAccent = Color(0x14D63B00),
    ambientSlate = Color(0x1494A3B8),
    success = Color(0xFF168A39),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFE6F5EA),
    onSuccessContainer = Color(0xFF116B2C),
    milestone = Color(0xFFA6700A),
    milestoneContainer = Color(0xFFFBF3E0),
    onMilestoneContainer = Color(0xFF8A5B06),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    onWarningContainer = Color(0xFF92400E),
    destructive = Color(0xFFBE123C),
    onDestructive = Color(0xFFFFFFFF),
    destructiveContainer = Color(0xFFFEEBF0),
    onDestructiveContainer = Color(0xFF9F1239),
    hydration = Color(0xFF475569),
    hydrationContainer = Color(0xFFE6ECF2),
    onHydrationContainer = Color(0xFF334155),
    emblemFrame = Color(0xFF141416),
    isDark = false
)

/** Standard IWF barbell competition plate colors kept strictly inside designsystem/theme. */
object PlatePalette {
    val Red25 = Color(0xFFE11D48)
    val Blue20 = Color(0xFF2563EB)
    val Yellow15 = Color(0xFFEAB308)
    val Green10 = Color(0xFF16A34A)
    val White5 = Color(0xFFE5E7EB)
    val MicroSlate = Color(0xFF94A3B8)

    fun colorForPlate(weight: Double, isMetric: Boolean): Color {
        val kgApprox = if (isMetric) weight else weight / UnitConverter.KG_TO_LB
        return when {
            kgApprox >= 24.0 -> Red25
            kgApprox >= 19.0 -> Blue20
            kgApprox >= 14.0 -> Yellow15
            kgApprox >= 9.0 -> Green10
            kgApprox >= 4.5 -> White5
            else -> MicroSlate
        }
    }
}

val LocalKinetiqColors = staticCompositionLocalOf { ObsidianDarkColors }
