package com.example.feature.home

import androidx.compose.runtime.Immutable
import com.example.core.common.DateUtils
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.model.MuscleGroup
import com.example.core.model.TrackingMode
import com.example.core.model.UnitSystem
import com.example.domain.WeeklyCadenceSummary

@Immutable
data class HomeExercisePreviewItem(
    val exerciseId: Long,
    val name: String,
    val muscleGroup: MuscleGroup,
    val targetSets: Int,
    val targetReps: Int,
    val trackingMode: TrackingMode
)

@Immutable
data class TodayWorkoutCardModel(
    val routineId: Long,
    val routineName: String,
    val focusTag: String,
    val estimatedMinutes: Int,
    val totalWorkingSets: Int,
    val exercises: List<HomeExercisePreviewItem>,
    val extraCount: Int
)

@Immutable
data class MuscleFocusStat(
    val muscleGroup: MuscleGroup,
    val workingSets: Int
)

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val athleteName: String = "Athlete",
    val headerDateLabel: String = DateUtils.formatHeaderDate(),
    val greeting: String = DateUtils.greetingForHour(),
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val selectedDow: Int = DateUtils.todayDayOfWeekMon1(),
    val todayDow: Int = DateUtils.todayDayOfWeekMon1(),
    val cadenceSummary: WeeklyCadenceSummary = WeeklyCadenceSummary(),
    val activePlanName: String? = null,
    val hasAnyRoutine: Boolean = false,
    val activeSession: WorkoutSessionEntity? = null,
    val completedToday: Boolean = false,
    val selectedDayWorkout: TodayWorkoutCardModel? = null,
    val lastCompletedSession: WorkoutSessionEntity? = null,
    val weeklyVolumeKg: Double = 0.0,
    val weeklyMuscleFocus: List<MuscleFocusStat> = emptyList(),
    val caloriesConsumed: Int = 0,
    val caloriesTarget: Int = 2400,
    val proteinG: Double = 0.0,
    val proteinTargetG: Int = 160,
    val carbsG: Double = 0.0,
    val carbsTargetG: Int = 260,
    val fatG: Double = 0.0,
    val fatTargetG: Int = 75,
    val waterConsumedMl: Int = 0,
    val waterTargetMl: Int = 2800
)
