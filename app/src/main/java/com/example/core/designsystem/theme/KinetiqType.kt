package com.example.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val KinetiqDisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_400, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_500, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_600, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_700, FontWeight.Bold)
)

val KinetiqBodyFontFamily = FontFamily(
    Font(R.font.inter_400, FontWeight.Normal),
    Font(R.font.inter_500, FontWeight.Medium),
    Font(R.font.inter_600, FontWeight.SemiBold),
    Font(R.font.inter_700, FontWeight.Bold)
)

val KinetiqMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono_400, FontWeight.Normal),
    Font(R.font.jetbrains_mono_500, FontWeight.Medium),
    Font(R.font.jetbrains_mono_600, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_700, FontWeight.Bold)
)

/** Authoritative 11-token hardware typography scale enforcing `tnum` on all telemetry. */
@Immutable
data class KinetiqTextStyles(
    val displayHero: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "ss01"
    ),
    val headlineSection: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp
    ),
    val titleCard: TextStyle = TextStyle(
        fontFamily = KinetiqDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    val bodyPrimary: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    val bodySecondary: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    val labelMicro: TextStyle = TextStyle(
        fontFamily = KinetiqBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        fontFeatureSettings = "tnum"
    ),
    val metricHero: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum"
    ),
    val metricRow: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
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
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    val keypadDigit: TextStyle = TextStyle(
        fontFamily = KinetiqMonoFontFamily,
        fontWeight = FontWeight.Bold,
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
    headlineMedium = headlineSection.copy(fontSize = 20.sp, lineHeight = 26.sp),
    headlineSmall = titleCard.copy(fontSize = 18.sp, lineHeight = 24.sp),
    titleLarge = titleCard,
    titleMedium = bodyPrimary.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    titleSmall = bodySecondary.copy(fontWeight = FontWeight.Medium),
    bodyLarge = bodyPrimary,
    bodyMedium = bodyPrimary.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = bodySecondary.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = bodySecondary.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = labelMicro,
    labelSmall = metricMicro
)

val LocalKinetiqTypography = staticCompositionLocalOf { KinetiqTextStyles() }
