package com.example.core.backup

import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WaterLogEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity

/** Fully parsed, validated in-memory backup snapshot ready for transactional SQLite import. */
data class ParsedBackupPayload(
    val profile: UserProfileEntity?,
    val exercises: List<ExerciseEntity>,
    val trainingPlans: List<TrainingPlanEntity>,
    val workoutRoutines: List<WorkoutRoutineEntity>,
    val routineExercises: List<RoutineExerciseEntity>,
    val weeklySchedules: List<WeeklyScheduleEntity>,
    val workoutSessions: List<WorkoutSessionEntity>,
    val sessionExercises: List<SessionExerciseEntity>,
    val workoutSets: List<WorkoutSetEntity>,
    val foods: List<FoodItemEntity>,
    val mealLogs: List<MealLogEntity>,
    val savedMeals: List<SavedMealEntity>,
    val dietPlanDays: List<DietPlanDayEntity>,
    val waterLogs: List<WaterLogEntity>,
    val bodyProgress: List<BodyProgressEntity>
)
