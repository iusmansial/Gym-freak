package com.example.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.UnitConverter
import com.example.core.designsystem.component.InlineMetricTile
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.ActivityLevel
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.UnitSystem
import java.util.Locale

/** Step 2 of Onboarding: Goal, Equipment, 2–6 Days/Wk & Live Mifflin-St Jeor Nutrition Targets. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OnboardingTrainingStep(
    uiState: OnboardingUiState,
    onSelectGoal: (FitnessGoal) -> Unit,
    onSelectExperience: (ExperienceLevel) -> Unit,
    onSelectEquipment: (EquipmentAccess) -> Unit,
    onSelectDays: (Int) -> Unit,
    onSelectIsMale: (Boolean) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onSelectActivity: (ActivityLevel) -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_training_list"),
        contentPadding = PaddingValues(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space12),
        verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
    ) {
        item(key = "tr_header") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space4)) {
                Text("Training & Fuel Setup", style = type.headlineSection, color = colors.textPrimary)
                Text(
                    "Sets your weekly split cadence and calibrated daily calorie targets.",
                    style = type.bodySecondary,
                    color = colors.textSecondary
                )
            }
        }

        item(key = "tr_goal") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                Text("PRIMARY GOAL", style = type.labelMicro, color = colors.textSecondary)
                FitnessGoal.entries.forEach { goal ->
                    OnboardingOptionRow(
                        title = goal.label,
                        subtitle = goalSubtitle(goal),
                        selected = uiState.selectedGoal == goal,
                        onClick = { onSelectGoal(goal) },
                        modifier = Modifier.testTag("onboarding_goal_${goal.name.lowercase(Locale.ROOT)}")
                    )
                }
            }
        }

        item(key = "tr_exp") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                Text("TRAINING EXPERIENCE", style = type.labelMicro, color = colors.textSecondary)
                ExperienceLevel.entries.forEach { level ->
                    OnboardingOptionRow(
                        title = level.label,
                        subtitle = level.subtitle,
                        selected = uiState.selectedExperience == level,
                        onClick = { onSelectExperience(level) },
                        modifier = Modifier.testTag("onboarding_level_${level.name.lowercase(Locale.ROOT)}")
                    )
                }
            }
        }

        item(key = "tr_equip") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                Text("EQUIPMENT ACCESS", style = type.labelMicro, color = colors.textSecondary)
                EquipmentAccess.entries.forEach { access ->
                    OnboardingOptionRow(
                        title = access.label,
                        subtitle = access.subtitle,
                        selected = uiState.selectedEquipment == access,
                        onClick = { onSelectEquipment(access) },
                        modifier = Modifier.testTag("onboarding_equipment_${access.name.lowercase(Locale.ROOT)}")
                    )
                }
            }
        }

        item(key = "tr_days") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text("WEEKLY FREQUENCY (2–6 DAYS)", style = type.labelMicro, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
                ) {
                    (2..6).forEach { days ->
                        val selected = uiState.daysPerWeek == days
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = 52.dp)
                                .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                                .kinetiqPressClickable { onSelectDays(days) }
                                .testTag("onboarding_days_$days"),
                            shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                            color = if (selected) colors.accentContainer else colors.surfaceElevated,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            border = BorderStroke(
                                KinetiqSpacing.HairlineWidth,
                                if (selected) colors.accent else colors.borderHairline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = KinetiqSpacing.Space8),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "$days",
                                    style = type.metricRow.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) colors.onAccentContainer else colors.textPrimary
                                )
                                Text(
                                    text = "DAYS",
                                    style = type.labelMicro,
                                    color = if (selected) colors.onAccentContainer else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "tr_biometrics") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text("BODY METRICS & ACTIVITY", style = type.labelMicro, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                    OnboardingSegmentedPill("Male", uiState.isMale, { onSelectIsMale(true) }, Modifier.weight(1f))
                    OnboardingSegmentedPill("Female", !uiState.isMale, { onSelectIsMale(false) }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                    OnboardingNumericTile("AGE", uiState.ageText, "yr", onAgeChange, false, Modifier.weight(1f))
                    OnboardingNumericTile(
                        "HEIGHT",
                        uiState.heightText,
                        uiState.unitSystem.lengthUnit,
                        onHeightChange,
                        uiState.unitSystem == UnitSystem.IMPERIAL,
                        Modifier.weight(1f)
                    )
                    OnboardingNumericTile(
                        "WEIGHT",
                        uiState.weightText,
                        uiState.unitSystem.weightUnit,
                        onWeightChange,
                        true,
                        Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                    verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
                ) {
                    ActivityLevel.entries.forEach { level ->
                        OnboardingSegmentedPill(
                            label = level.label,
                            selected = uiState.selectedActivity == level,
                            onClick = { onSelectActivity(level) }
                        )
                    }
                }
            }
        }

        item(key = "tr_macro_preview") {
            KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("LIVE DAILY NUTRITION TARGET", style = type.labelMicro, color = colors.onAccentContainer)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
                Text("${uiState.macroEstimate.calories} kcal", style = type.metricHero, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                    InlineMetricTile("PROTEIN", "${uiState.macroEstimate.proteinG}g", Modifier.weight(1f), colors.success)
                    InlineMetricTile("CARBS", "${uiState.macroEstimate.carbsG}g", Modifier.weight(1f))
                    InlineMetricTile("FAT", "${uiState.macroEstimate.fatG}g", Modifier.weight(1f), colors.warning)
                    InlineMetricTile(
                        "WATER",
                        UnitConverter.formatWater(uiState.estimatedWaterMl, uiState.unitSystem),
                        Modifier.weight(1f),
                        colors.hydration
                    )
                }
            }
        }
    }
}

private fun goalSubtitle(goal: FitnessGoal): String = when (goal) {
    FitnessGoal.LOSE_FAT -> "-400 kcal deficit • Preserve lean mass"
    FitnessGoal.MAINTAIN -> "Maintenance TDEE • Steady performance"
    FitnessGoal.RECOMP -> "-150 kcal mild deficit • Lean recomposition"
    FitnessGoal.BUILD_MUSCLE -> "+300 kcal surplus • Hypertrophy fuel"
}
