package com.example.feature.onboarding

import androidx.compose.runtime.Immutable
import com.example.core.model.ActivityLevel
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.MacroEstimate
import com.example.core.model.ProgramTemplate
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem

@Immutable
data class OnboardingUiState(
    val currentStep: Int = 0,
    val totalSteps: Int = 3,
    val nameInput: String = "",
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themePolarity: ThemePolarity = ThemePolarity.DARK,
    val selectedGoal: FitnessGoal = FitnessGoal.BUILD_MUSCLE,
    val selectedExperience: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val selectedEquipment: EquipmentAccess = EquipmentAccess.FULL_GYM,
    val daysPerWeek: Int = 4,
    val isMale: Boolean = true,
    val ageText: String = "26",
    val heightCm: Double = 175.0,
    val weightKg: Double = 74.0,
    val heightText: String = "175",
    val weightText: String = "74",
    val selectedActivity: ActivityLevel = ActivityLevel.MODERATE,
    val macroEstimate: MacroEstimate = MacroEstimate(2650, 155, 315, 79),
    val estimatedWaterMl: Int = 2600,
    val templates: List<ProgramTemplate> = emptyList(),
    val recommendedTemplateId: String = "upper_lower_4d",
    val selectedTemplateId: String = "upper_lower_4d",
    val showPrivacySheet: Boolean = false,
    val isSaving: Boolean = false
)
