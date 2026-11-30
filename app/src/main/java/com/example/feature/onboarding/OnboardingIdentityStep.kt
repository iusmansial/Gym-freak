package com.example.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.ObsidianDarkColors
import com.example.core.designsystem.theme.WarmPaperLightColors
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import java.util.Locale

/** Step 1 of Onboarding: Identity, Units, Dual-Polarity Selection & Offline Privacy Trust. */
@Composable
internal fun OnboardingIdentityStep(
    uiState: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onSelectUnit: (UnitSystem) -> Unit,
    onSelectPolarity: (ThemePolarity) -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val systemDark = isSystemInDarkTheme()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_identity_list"),
        contentPadding = PaddingValues(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space12),
        verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
    ) {
        item(key = "id_header") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space4)) {
                Text("Precision Gym & Macro Tracking", style = type.displayHero, color = colors.textPrimary)
                Text(
                    "100% offline local storage. Configure your profile once and launch straight into training.",
                    style = type.bodyPrimary,
                    color = colors.textSecondary
                )
            }
        }

        item(key = "id_name") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text("ATHLETE ALIAS (OPTIONAL)", style = type.labelMicro, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = KinetiqSpacing.MinTouchTarget),
                    shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                    color = colors.surfaceElevated,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space12),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = uiState.nameInput,
                            onValueChange = onNameChange,
                            singleLine = true,
                            textStyle = type.bodyPrimary.copy(color = colors.textPrimary),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input"),
                            decorationBox = { inner ->
                                if (uiState.nameInput.isEmpty()) {
                                    Text("Athlete", style = type.bodyPrimary, color = colors.textTertiary)
                                }
                                inner()
                            }
                        )
                    }
                }
            }
        }

        item(key = "id_units") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text("MEASUREMENT UNITS", style = type.labelMicro, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
                ) {
                    UnitSystem.entries.forEach { sys ->
                        OnboardingSegmentedPill(
                            label = if (sys == UnitSystem.METRIC) "Metric (kg / ml)" else "Imperial (lb / oz)",
                            selected = uiState.unitSystem == sys,
                            onClick = { onSelectUnit(sys) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_unit_${sys.name.lowercase(Locale.ROOT)}")
                        )
                    }
                }
            }
        }

        item(key = "id_polarity") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("APPEARANCE POLARITY", style = type.labelMicro, color = colors.textSecondary)
                    Text(
                        uiState.themePolarity.label,
                        style = type.labelMicro,
                        color = colors.onAccentContainer
                    )
                }
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
                Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                    ThemePolarity.entries.forEach { polarity ->
                        val previewPalette = when (polarity) {
                            ThemePolarity.DARK -> ObsidianDarkColors
                            ThemePolarity.LIGHT -> WarmPaperLightColors
                            ThemePolarity.SYSTEM -> if (systemDark) ObsidianDarkColors else WarmPaperLightColors
                        }
                        val selected = uiState.themePolarity == polarity
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                                .kinetiqPressClickable { onSelectPolarity(polarity) }
                                .testTag("onboarding_theme_${polarity.name.lowercase(Locale.ROOT)}"),
                            shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                            color = if (selected) colors.accentContainer else colors.surfaceElevated,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            border = BorderStroke(
                                KinetiqSpacing.HairlineWidth,
                                if (selected) colors.accent else colors.borderHairline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space12),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(previewPalette.canvas)
                                        .border(KinetiqSpacing.HairlineWidth, previewPalette.borderHairline, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(previewPalette.accent)
                                    )
                                }
                                Spacer(modifier = Modifier.width(KinetiqSpacing.Space12))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        polarity.label,
                                        style = type.bodyPrimary.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (selected) colors.onAccentContainer else colors.textPrimary
                                    )
                                    Text(polarity.subtitle, style = type.bodySecondary, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "id_privacy") {
            KinetiqSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_privacy_btn"),
                borderColor = colors.success,
                onClick = onOpenPrivacy
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space12)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.successContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Offline Privacy",
                            tint = colors.onSuccessContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("100% On-Device • Zero Cloud", style = type.titleCard, color = colors.textPrimary)
                        Text("View offline privacy guarantees & data controls", style = type.bodySecondary, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
