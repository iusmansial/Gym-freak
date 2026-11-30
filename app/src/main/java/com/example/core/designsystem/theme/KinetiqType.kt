package com.example.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

val KinetiqDisplayFontFamily = FontFamily(
    Font(R.font.dm_sans_400, FontWeight.Normal),
    Font(R.font.dm_sans_500, FontWeight.Medium),
    Font(R.font.dm_sans_600, FontWeight.SemiBold),
    Font(R.font.dm_sans_700, FontWeight.Bold)
)

val KinetiqBodyFontFamily = KinetiqDisplayFontFamily

val KinetiqAthleticFontFamily = FontFamily(
    Font(R.font.barlow_semi_condensed_600, FontWeight.SemiBold),
    Font(R.font.barlow_semi_condensed_700, FontWeight.Bold)
)

val KinetiqMonoFontFamily = FontFamily(
    Font(R.font.ibm_plex_mono_500, FontWeight.Medium),
    Font(R.font.ibm_plex_mono_600, FontWeight.SemiBold)
)

/**
 * Authoritative Stage 2.5 athletic editorial typography scale:
 * - UI & Headings: `DM Sans` (`-0.03em` headlines, `-0.015em` body headings)
 * - Athletic Hero Metrics: `Barlow Semi Condensed` (`600/700`, `tnum`)
 * - Timers & Precision Telemetry: `IBM Plex Mono` (`500/600`, `tnum`)
 */
@Immutable
data class KinetiqTextStyles(
    val displayHero: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.03).em
    ),
    val headlineSection: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.03).em
    ),
    val titleCard: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.03).em
    ),
    val bodyPrimary: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.015).em
    ),
    val bodySecondary: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.01).em,
        fontFeatureSettings = "tnum"
    ),
    val labelMicro: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.7.sp,
        fontFeatureSettings = "tnum"
    ),
    val metricHero: TextStyle = TextStyle(
        fontFamily = KinetiqAthleticFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum"
    ),
    val athleticStat: TextStyle = TextStyle(
        fontFamily = KinetiqAthleticFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.015).em,
        fontFeatureSettings = "tnum"
    ),
    val metricRow: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    ),
    val metricMicro: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    ),
    val timerDisplay: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    val keypadDigit: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    )
)

internal fun KinetiqTextStyles.toMaterialTypography(): Typography = Typography(
    displayLarge = displayHero,
    displayMedium = metricHero,
    headlineLarge = headlineSection,
    headlineMedium = headlineSection.copy(fontSize = 20.sp, lineHeight = 25.sp),
    headlineSmall = titleCard.copy(fontSize = 18.sp, lineHeight = 23.sp),
    titleLarge = titleCard,
    titleMedium = bodyPrimary.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    titleSmall = bodySecondary,
    bodyLarge = bodyPrimary,
    bodyMedium = bodyPrimary.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = bodySecondary.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = bodySecondary.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = labelMicro,
    labelSmall = metricMicro
)

val LocalKinetiqTypography = staticCompositionLocalOf { KinetiqTextStyles() }
