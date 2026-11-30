package com.example.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.MacroEngine
import com.example.core.common.UnitConverter
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.repository.ProfileRepository
import com.example.core.database.repository.RoutineRepository
import com.example.core.database.seed.SeedAssetLoader
import com.example.core.datastore.PreferencesRepository
import com.example.core.model.ActivityLevel
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.ProgramTemplate
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import com.example.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/** State manager for streamlined 3-step onboarding with live Mifflin-St Jeor target preview. */
class OnboardingViewModel(
    private val profileRepository: ProfileRepository,
    private val routineRepository: RoutineRepository,
    private val preferencesRepository: PreferencesRepository,
    private val templates: List<ProgramTemplate>,
    private val recommendTemplateFn: (FitnessGoal, ExperienceLevel, EquipmentAccess, Int) -> String =
        SeedAssetLoader::recommendTemplateId
) : ViewModel() {

    constructor(container: AppContainer, templates: List<ProgramTemplate>) : this(
        profileRepository = container.profileRepository,
        routineRepository = container.routineRepository,
        preferencesRepository = container.preferencesRepository,
        templates = templates
    )

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.currentPreferences()
            val stored = profileRepository.getProfileOnce()
            _uiState.update { current ->
                val unit = prefs.unitSystem
                val hCm = stored?.heightCm ?: current.heightCm
                val wKg = stored?.currentWeightKg ?: current.weightKg
                val age = stored?.age ?: 26
                val isMale = stored?.isMale ?: true
                val goal = stored?.goalEnum() ?: current.selectedGoal
                val exp = stored?.experienceEnum() ?: current.selectedExperience
                val eq = stored?.equipmentAccessEnum() ?: current.selectedEquipment
                val activity = stored?.activityEnum() ?: current.selectedActivity
                val recId = recommendTemplateFn(goal, exp, eq, current.daysPerWeek)
                recomputeMetrics(
                    current.copy(
                        nameInput = stored?.name?.takeUnless { it == "Athlete" }.orEmpty(),
                        unitSystem = unit,
                        themePolarity = prefs.themePolarity,
                        selectedGoal = goal,
                        selectedExperience = exp,
                        selectedEquipment = eq,
                        isMale = isMale,
                        ageText = age.toString(),
                        heightCm = hCm,
                        weightKg = wKg,
                        heightText = formatInput(UnitConverter.let {
                            if (unit == UnitSystem.METRIC) hCm else hCm * UnitConverter.CM_TO_IN
                        }),
                        weightText = formatInput(UnitConverter.displayWeightValue(wKg, unit)),
                        selectedActivity = activity,
                        recommendedTemplateId = recId,
                        selectedTemplateId = recId
                    )
                )
            }
        }
    }

    private fun createInitialState(): OnboardingUiState {
        val recId = recommendTemplateFn(
            FitnessGoal.BUILD_MUSCLE,
            ExperienceLevel.INTERMEDIATE,
            EquipmentAccess.FULL_GYM,
            4
        )
        return recomputeMetrics(
            OnboardingUiState(
                templates = templates,
                recommendedTemplateId = recId,
                selectedTemplateId = recId
            )
        )
    }

    fun nextStep() = _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(it.totalSteps - 1)) }
    fun previousStep() = _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    fun setNameInput(name: String) = _uiState.update { it.copy(nameInput = name.take(36)) }
    fun setPrivacySheetVisible(visible: Boolean) = _uiState.update { it.copy(showPrivacySheet = visible) }

    fun setThemePolarity(polarity: ThemePolarity) {
        _uiState.update { it.copy(themePolarity = polarity) }
        viewModelScope.launch { preferencesRepository.setThemePolarity(polarity) }
    }

    fun setUnitSystem(unitSystem: UnitSystem) {
        _uiState.update { s ->
            val hDisp = if (unitSystem == UnitSystem.METRIC) s.heightCm else s.heightCm * UnitConverter.CM_TO_IN
            val wDisp = UnitConverter.displayWeightValue(s.weightKg, unitSystem)
            s.copy(
                unitSystem = unitSystem,
                heightText = formatInput(hDisp),
                weightText = formatInput(wDisp)
            )
        }
        viewModelScope.launch { preferencesRepository.setUnitSystem(unitSystem) }
    }

    fun setGoal(goal: FitnessGoal) = updateRecommendation { it.copy(selectedGoal = goal) }
    fun setExperience(exp: ExperienceLevel) = updateRecommendation { it.copy(selectedExperience = exp) }
    fun setEquipment(eq: EquipmentAccess) = updateRecommendation { it.copy(selectedEquipment = eq) }
    fun setDaysPerWeek(days: Int) = updateRecommendation { it.copy(daysPerWeek = days.coerceIn(2, 6)) }
    fun selectTemplate(templateId: String) = _uiState.update { it.copy(selectedTemplateId = templateId) }

    fun setIsMale(isMale: Boolean) = _uiState.update { recomputeMetrics(it.copy(isMale = isMale)) }
    fun setActivityLevel(level: ActivityLevel) = _uiState.update { recomputeMetrics(it.copy(selectedActivity = level)) }

    fun setAgeText(raw: String) {
        val clean = raw.filter { it.isDigit() }.take(3)
        _uiState.update { recomputeMetrics(it.copy(ageText = clean)) }
    }

    fun setHeightText(raw: String) {
        val parsed = UnitConverter.parseDecimalOrNull(raw)
        _uiState.update { s ->
            val cm = parsed?.let { UnitConverter.toCm(it, s.unitSystem).coerceIn(100.0, 250.0) } ?: s.heightCm
            recomputeMetrics(s.copy(heightText = raw.take(6), heightCm = cm))
        }
    }

    fun setWeightText(raw: String) {
        val parsed = UnitConverter.parseDecimalOrNull(raw)
        _uiState.update { s ->
            val kg = parsed?.let { UnitConverter.toKg(it, s.unitSystem).coerceIn(30.0, 300.0) } ?: s.weightKg
            recomputeMetrics(s.copy(weightText = raw.take(6), weightKg = kg))
        }
    }

    fun completeOnboarding() {
        val s = _uiState.value
        if (s.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val safeAge = s.ageText.toIntOrNull()?.coerceIn(13, 100) ?: 26
                val entity = UserProfileEntity(
                    id = 1,
                    name = s.nameInput.trim().ifEmpty { "Athlete" },
                    age = safeAge,
                    isMale = s.isMale,
                    heightCm = s.heightCm.coerceIn(100.0, 250.0),
                    currentWeightKg = s.weightKg.coerceIn(30.0, 300.0),
                    goal = s.selectedGoal.name,
                    activityLevel = s.selectedActivity.name,
                    experienceLevel = s.selectedExperience.name,
                    equipmentAccess = s.selectedEquipment.name,
                    dailyCalorieTarget = s.macroEstimate.calories,
                    proteinTargetG = s.macroEstimate.proteinG,
                    carbsTargetG = s.macroEstimate.carbsG,
                    fatTargetG = s.macroEstimate.fatG,
                    waterTargetMl = s.estimatedWaterMl,
                    unitSystem = s.unitSystem.name,
                    themeMode = s.themePolarity.name,
                    hasCompletedOnboarding = true
                )
                profileRepository.updateProfile(entity)
                routineRepository.applyProgramTemplate(s.selectedTemplateId, activate = true)
                preferencesRepository.setThemePolarity(s.themePolarity)
                preferencesRepository.setUnitSystem(s.unitSystem)
                _uiState.update { it.copy(isSaving = false) }
                preferencesRepository.setHasCompletedOnboarding(true)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun skipOnboarding() {
        val s = _uiState.value
        if (s.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val existing = profileRepository.getProfileOnce() ?: UserProfileEntity()
                profileRepository.updateProfile(
                    existing.copy(
                        id = 1,
                        themeMode = s.themePolarity.name,
                        unitSystem = s.unitSystem.name,
                        hasCompletedOnboarding = true
                    )
                )
                preferencesRepository.setThemePolarity(s.themePolarity)
                preferencesRepository.setUnitSystem(s.unitSystem)
                _uiState.update { it.copy(isSaving = false) }
                preferencesRepository.setHasCompletedOnboarding(true)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun updateRecommendation(transform: (OnboardingUiState) -> OnboardingUiState) {
        _uiState.update { prev ->
            val updated = transform(prev)
            val recId = recommendTemplateFn(
                updated.selectedGoal,
                updated.selectedExperience,
                updated.selectedEquipment,
                updated.daysPerWeek
            )
            recomputeMetrics(updated.copy(recommendedTemplateId = recId, selectedTemplateId = recId))
        }
    }

    private fun recomputeMetrics(state: OnboardingUiState): OnboardingUiState {
        val age = state.ageText.toIntOrNull()?.coerceIn(13, 100) ?: 26
        val hCm = state.heightCm.coerceIn(100.0, 250.0)
        val wKg = state.weightKg.coerceIn(30.0, 300.0)
        val macro = MacroEngine.calculateRecommendedTargets(
            age = age, isMale = state.isMale, heightCm = hCm, weightKg = wKg,
            activityLevel = state.selectedActivity, goal = state.selectedGoal
        )
        val water = (wKg * 35.0).roundToInt().coerceIn(1800, 4500)
        return state.copy(macroEstimate = macro, estimatedWaterMl = water)
    }

    private fun formatInput(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
