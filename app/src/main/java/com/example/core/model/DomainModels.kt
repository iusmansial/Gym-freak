package com.example.core.model

/** Input specification for saving an exercise inside a workout routine. */
data class RoutineExerciseInput(
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Double?,
    val restSeconds: Int,
    val notes: String = "",
    val supersetGroupId: String? = null
)

/** Structured multi-step form coaching card content. */
data class CoachingGuide(
    val difficulty: String,
    val steps: List<String>,
    val commonMistake: String,
    val breathingCue: String
)

/** Persisted epoch-accurate countdown state for rest periods between working sets. */
data class ActiveRestTimer(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val label: String = "",
    val endEpochMs: Long = 0L
)

/** Prior-session set reference displayed inline inside GymSetRow `LAST` column. */
data class PreviousSetHint(
    val exerciseId: Long,
    val setNumber: Int,
    val weightKg: Double?,
    val reps: Int,
    val durationSeconds: Int?,
    val formattedText: String
)

/** Aggregate PR and historical progression record for an exercise. */
data class ExerciseRecord(
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val bestDurationSeconds: Int = 0,
    val estimated1RmKg: Double,
    val bestDateIso: String,
    val totalCompletedSets: Int,
    val historyPoints: List<Pair<String, Double>>
)

/** Seed template routine specification loaded from assets/seed/programs.json. */
data class TemplateRoutineSpec(
    val name: String,
    val focusTag: String,
    val exercises: List<Triple<String, Pair<Int, Int>, Double?>>
)

/** Complete multi-day program template definition. */
data class ProgramTemplate(
    val id: String,
    val name: String,
    val description: String,
    val daysPerWeek: Int,
    val targetGoal: FitnessGoal,
    val level: ExperienceLevel,
    val equipmentAccess: EquipmentAccess,
    val routines: List<TemplateRoutineSpec>,
    val weeklyDays: Map<Int, String>
)
