package com.example.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.DateUtils
import com.example.core.common.UnitConverter
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.repository.ExerciseRepository
import com.example.core.database.repository.NutritionRepository
import com.example.core.database.repository.ProfileRepository
import com.example.core.database.repository.RoutineRepository
import com.example.core.database.repository.WorkoutRepository
import com.example.core.datastore.PreferencesRepository
import com.example.core.model.MuscleGroup
import com.example.core.model.UnitSystem
import com.example.di.AppContainer
import com.example.domain.WeeklyCadenceUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class HomeTrainingSnapshot(
    val activeSession: WorkoutSessionEntity?,
    val recentCompleted: List<WorkoutSessionEntity>,
    val muscleCounts: List<MuscleFocusStat>,
    val weeklyVolumeKg: Double
)

private data class HomePlanSnapshot(
    val plans: List<TrainingPlanEntity>,
    val routines: List<WorkoutRoutineEntity>,
    val schedules: List<WeeklyScheduleEntity>,
    val routineExercises: List<RoutineExerciseEntity>,
    val exercises: Map<Long, ExerciseEntity>
)

private data class HomeFuelSnapshot(
    val profile: UserProfileEntity,
    val unitSystem: UnitSystem,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val waterMl: Int
)

/** Date-bounded Home ViewModel computing sub-3s cadence, volume, and fuel state on [Dispatchers.Default]. */
class HomeViewModel(
    profileRepository: ProfileRepository,
    preferencesRepository: PreferencesRepository,
    private val workoutRepository: WorkoutRepository,
    routineRepository: RoutineRepository,
    exerciseRepository: ExerciseRepository,
    private val nutritionRepository: NutritionRepository,
    private val onLiveWorkoutOpened: () -> Unit = {},
    private val onMessage: (String) -> Unit = {}
) : ViewModel() {

    constructor(
        container: AppContainer,
        onLiveWorkoutOpened: () -> Unit,
        onMessage: (String) -> Unit
    ) : this(
        profileRepository = container.profileRepository,
        preferencesRepository = container.preferencesRepository,
        workoutRepository = container.workoutRepository,
        routineRepository = container.routineRepository,
        exerciseRepository = container.exerciseRepository,
        nutritionRepository = container.nutritionRepository,
        onLiveWorkoutOpened = onLiveWorkoutOpened,
        onMessage = onMessage
    )

    private val todayIso = DateUtils.todayIso()
    private val todayDow = DateUtils.todayDayOfWeekMon1()
    private val weekWindowStart = DateUtils.dateIsoOffset(-6)
    private val selectedDow = MutableStateFlow(todayDow)

    private val trainingFlow = combine(
        workoutRepository.activeSessionFlow,
        workoutRepository.observeRecentCompletedSessions(40),
        workoutRepository.observeMuscleWorkingSetCountsSince(weekWindowStart),
        workoutRepository.observeWeeklyVolumeSince(weekWindowStart)
    ) { active, completed, muscleTuples, volumeKg ->
        val stats = muscleTuples.mapNotNull { tuple ->
            if (tuple.setCount <= 0) null
            else MuscleFocusStat(
                runCatching { MuscleGroup.valueOf(tuple.muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY),
                tuple.setCount
            )
        }
        HomeTrainingSnapshot(active, completed, stats, volumeKg)
    }

    private val planFlow = combine(
        routineRepository.plansFlow,
        routineRepository.routinesFlow,
        routineRepository.schedulesFlow,
        routineRepository.routineExercisesFlow,
        exerciseRepository.exercisesFlow
    ) { plans, routines, schedules, items, exercises ->
        HomePlanSnapshot(plans, routines, schedules, items, exercises.associateBy { it.id })
    }

    private val fuelFlow = combine(
        profileRepository.profileFlow,
        preferencesRepository.preferencesFlow,
        nutritionRepository.observeMealLogsForDate(todayIso),
        nutritionRepository.observeWaterSumForDate(todayIso)
    ) { profile, prefs, todayMeals, waterMl ->
        HomeFuelSnapshot(
            profile = profile,
            unitSystem = prefs.unitSystem,
            calories = todayMeals.sumOf { it.calories },
            proteinG = todayMeals.sumOf { it.proteinG },
            carbsG = todayMeals.sumOf { it.carbsG },
            fatG = todayMeals.sumOf { it.fatG },
            waterMl = waterMl
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        selectedDow,
        trainingFlow,
        planFlow,
        fuelFlow
    ) { dow, training, plan, fuel ->
        val activePlan = plan.plans.firstOrNull { it.isActive } ?: plan.plans.firstOrNull()
        val planSchedules = activePlan?.let { p -> plan.schedules.filter { it.planId == p.id } }.orEmpty()
        val completedDates = training.recentCompleted.mapTo(HashSet()) { it.dateIso }
        val cadence = WeeklyCadenceUseCase.evaluate(completedDates, planSchedules, todayIso)

        val selectedSchedule = planSchedules.firstOrNull { it.dayOfWeek == dow }
        val selectedRoutine = selectedSchedule?.routineId?.let { id -> plan.routines.firstOrNull { it.id == id } }
        val workoutCard = selectedRoutine?.let { routine ->
            val items = plan.routineExercises.filter { it.routineId == routine.id }.sortedBy { it.orderIndex }
            val previews = items.take(5).mapNotNull { re ->
                val ex = plan.exercises[re.exerciseId] ?: return@mapNotNull null
                HomeExercisePreviewItem(
                    exerciseId = ex.id,
                    name = ex.name,
                    muscleGroup = ex.muscleEnum(),
                    targetSets = re.targetSets,
                    targetReps = re.targetReps,
                    trackingMode = ex.trackingModeEnum()
                )
            }
            val totalSets = items.sumOf { it.targetSets }
            val estMin = (items.sumOf { it.targetSets * (45 + it.restSeconds) } / 60).coerceAtLeast(15)
            TodayWorkoutCardModel(
                routineId = routine.id,
                routineName = routine.name,
                focusTag = routine.focusTag,
                estimatedMinutes = estMin,
                totalWorkingSets = totalSets,
                exercises = previews,
                extraCount = (items.size - previews.size).coerceAtLeast(0)
            )
        }

        HomeUiState(
            isLoading = false,
            athleteName = fuel.profile.name.ifBlank { "Athlete" },
            headerDateLabel = DateUtils.formatHeaderDate(todayIso),
            greeting = DateUtils.greetingForHour(),
            unitSystem = fuel.unitSystem,
            selectedDow = dow,
            todayDow = todayDow,
            cadenceSummary = cadence,
            activePlanName = activePlan?.name,
            hasAnyRoutine = plan.routines.isNotEmpty(),
            activeSession = training.activeSession,
            completedToday = completedDates.contains(todayIso),
            selectedDayWorkout = workoutCard,
            lastCompletedSession = training.recentCompleted.firstOrNull(),
            weeklyVolumeKg = training.weeklyVolumeKg,
            weeklyMuscleFocus = training.muscleCounts,
            caloriesConsumed = fuel.calories,
            caloriesTarget = fuel.profile.dailyCalorieTarget,
            proteinG = fuel.proteinG,
            proteinTargetG = fuel.profile.proteinTargetG,
            carbsG = fuel.carbsG,
            carbsTargetG = fuel.profile.carbsTargetG,
            fatG = fuel.fatG,
            fatTargetG = fuel.profile.fatTargetG,
            waterConsumedMl = fuel.waterMl,
            waterTargetMl = fuel.profile.waterTargetMl
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun selectDayOfWeek(dow: Int) {
        selectedDow.value = dow.coerceIn(1, 7)
    }

    fun startRoutineWorkout(routineId: Long) = viewModelScope.launch {
        if (uiState.value.activeSession != null) {
            onLiveWorkoutOpened()
            return@launch
        }
        val createdId = workoutRepository.startWorkoutFromRoutine(routineId)
        if (createdId != null) onLiveWorkoutOpened()
    }

    fun startQuickWorkout() = viewModelScope.launch {
        if (uiState.value.activeSession != null) {
            onLiveWorkoutOpened()
            return@launch
        }
        workoutRepository.startQuickEmptyWorkout()
        onLiveWorkoutOpened()
    }

    fun repeatLastWorkout(sessionId: Long) = viewModelScope.launch {
        if (uiState.value.activeSession != null) {
            onLiveWorkoutOpened()
            return@launch
        }
        val newId = workoutRepository.repeatSession(sessionId)
        if (newId != null) {
            onLiveWorkoutOpened()
            onMessage("Repeated workout started")
        }
    }

    fun resumeActiveWorkout() = onLiveWorkoutOpened()

    fun logQuickWater(amountMl: Int) = viewModelScope.launch {
        if (amountMl <= 0) return@launch
        nutritionRepository.logWater(todayIso, amountMl)
        val formatted = UnitConverter.formatWater(amountMl, uiState.value.unitSystem)
        onMessage("+$formatted logged")
    }
}
