package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET themeMode = :themeMode WHERE id = 1")
    suspend fun updateThemeMode(themeMode: String)

    @Query("UPDATE user_profile SET unitSystem = :unitSystem WHERE id = 1")
    suspend fun updateUnitSystem(unitSystem: String)

    @Query("UPDATE user_profile SET hasCompletedOnboarding = :completed WHERE id = 1")
    suspend fun updateHasCompletedOnboarding(completed: Boolean)

    @Query("UPDATE user_profile SET currentWeightKg = :weightKg WHERE id = 1")
    suspend fun updateCurrentWeight(weightKg: Double)
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY usageCount DESC, lastUsedAtMillis DESC, isFavorite DESC, name ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAllOnce(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: Long): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<ExerciseEntity>): List<Long>

    @Update
    suspend fun update(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE exercises SET usageCount = usageCount + 1, lastUsedAtMillis = :usedAtMillis WHERE id IN (:ids)")
    suspend fun recordUsage(ids: List<Long>, usedAtMillis: Long)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM exercises")
    suspend fun clearAll()
}

@Dao
interface WorkoutPlanDao {
    @Query("SELECT * FROM training_plans ORDER BY createdAtMillis ASC")
    fun observePlans(): Flow<List<TrainingPlanEntity>>

    @Query("SELECT * FROM training_plans ORDER BY createdAtMillis ASC")
    suspend fun getPlansOnce(): List<TrainingPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: TrainingPlanEntity): Long

    @Update
    suspend fun updatePlan(plan: TrainingPlanEntity)

    @Query("UPDATE training_plans SET isActive = CASE WHEN id = :planId THEN 1 ELSE 0 END")
    suspend fun setActivePlan(planId: Long)

    @Query("DELETE FROM training_plans WHERE id = :planId")
    suspend fun deletePlan(planId: Long)

    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis ASC")
    fun observeAllRoutines(): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis ASC")
    suspend fun getAllRoutinesOnce(): List<WorkoutRoutineEntity>

    @Query("SELECT * FROM workout_routines WHERE id = :id")
    suspend fun getRoutineById(id: Long): WorkoutRoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: WorkoutRoutineEntity)

    @Query("DELETE FROM workout_routines WHERE id = :id")
    suspend fun deleteRoutine(id: Long)

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRoutineExercisesOnce(routineId: Long): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    suspend fun getAllRoutineExercisesOnce(): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteExercisesForRoutine(routineId: Long)

    @Query("SELECT * FROM weekly_schedule ORDER BY dayOfWeek ASC")
    fun observeAllSchedules(): Flow<List<WeeklyScheduleEntity>>

    @Query("SELECT * FROM weekly_schedule ORDER BY planId ASC, dayOfWeek ASC")
    suspend fun getAllSchedulesOnce(): List<WeeklyScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: WeeklyScheduleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedules(schedules: List<WeeklyScheduleEntity>)

    @Query("DELETE FROM training_plans")
    suspend fun clearAllPlans()
}

@Dao
interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE status IN ('ACTIVE', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE status IN ('ACTIVE', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
    suspend fun getActiveSessionOnce(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE status = 'COMPLETED' ORDER BY startTimeMillis DESC")
    fun observeCompletedSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMillis DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("UPDATE workout_sessions SET durationSeconds = :durationSeconds WHERE id = :sessionId AND status = 'ACTIVE'")
    suspend fun updateActiveSessionDuration(sessionId: Long, durationSeconds: Long)

    @Query("UPDATE workout_sessions SET status = :status, durationSeconds = :durationSeconds WHERE id = :sessionId AND status IN ('ACTIVE', 'PAUSED')")
    suspend fun updateSessionStatusAndDuration(sessionId: Long, status: String, durationSeconds: Long)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    fun observeSessionExercises(sessionId: Long): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getSessionExercisesOnce(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId ASC, orderIndex ASC")
    fun observeAllSessionExercises(): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId ASC, orderIndex ASC")
    suspend fun getAllSessionExercisesOnce(): List<SessionExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionExercise(item: SessionExerciseEntity): Long

    @Update
    suspend fun updateSessionExercise(item: SessionExerciseEntity)

    @Query("DELETE FROM session_exercises WHERE id = :id")
    suspend fun deleteSessionExercise(id: Long)

    @Query("SELECT * FROM workout_sets ORDER BY sessionExerciseId ASC, setNumber ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY sessionExerciseId ASC, setNumber ASC")
    suspend fun getAllSetsOnce(): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC")
    suspend fun getSetsForExerciseOnce(sessionExerciseId: Long): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Query("UPDATE workout_sets SET isCompleted = :isCompleted, completedAtMillis = :completedAtMillis WHERE id = :setId")
    suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAtMillis: Long?)

    @Query("UPDATE workout_sets SET weightKg = :weightKg, actualReps = :actualReps WHERE id = :setId")
    suspend fun updateSetValues(setId: Long, weightKg: Double?, actualReps: Int)

    @Query("UPDATE workout_sets SET setType = :setType WHERE id = :setId")
    suspend fun updateSetType(setId: Long, setType: String)

    @Query("UPDATE workout_sets SET rpe = :rpe WHERE id = :setId")
    suspend fun updateSetRpe(setId: Long, rpe: Double?)

    @Query("UPDATE workout_sets SET setNumber = :setNumber WHERE id = :setId")
    suspend fun updateSetNumber(setId: Long, setNumber: Int)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteSetById(id: Long)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearAllSessions()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM food_items ORDER BY isFavorite DESC, usageCount DESC, lastUsedAtMillis DESC, name ASC")
    fun observeFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items ORDER BY name ASC")
    suspend fun getFoodsOnce(): List<FoodItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>)

    @Update
    suspend fun updateFood(food: FoodItemEntity)

    @Query("UPDATE food_items SET isFavorite = :fav WHERE id = :id")
    suspend fun setFoodFavorite(id: Long, fav: Boolean)

    @Query("UPDATE food_items SET usageCount = usageCount + 1, lastUsedAtMillis = :usedAtMillis WHERE id = :id")
    suspend fun recordFoodUsage(id: Long, usedAtMillis: Long)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteFood(id: Long)

    @Query("SELECT * FROM meal_logs ORDER BY dateIso DESC, loggedAtMillis DESC")
    fun observeAllMealLogs(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY dateIso DESC, loggedAtMillis DESC")
    suspend fun getAllMealLogsOnce(): List<MealLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(log: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLogs(logs: List<MealLogEntity>)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Long)

    @Query("SELECT * FROM saved_meals ORDER BY isFavorite DESC, usageCount DESC, lastUsedAtMillis DESC, name ASC")
    fun observeSavedMeals(): Flow<List<SavedMealEntity>>

    @Query("SELECT * FROM saved_meals ORDER BY name ASC")
    suspend fun getSavedMealsOnce(): List<SavedMealEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeal(meal: SavedMealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeals(meals: List<SavedMealEntity>)

    @Query("UPDATE saved_meals SET usageCount = usageCount + 1, lastUsedAtMillis = :usedAtMillis WHERE id = :id")
    suspend fun recordSavedMealUsage(id: Long, usedAtMillis: Long)

    @Delete
    suspend fun deleteSavedMeal(meal: SavedMealEntity)

    @Query("SELECT * FROM diet_plan_days ORDER BY dayOfWeek ASC")
    fun observeDietPlanDays(): Flow<List<DietPlanDayEntity>>

    @Query("SELECT * FROM diet_plan_days ORDER BY dayOfWeek ASC")
    suspend fun getDietPlanDaysOnce(): List<DietPlanDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDietPlanDay(entry: DietPlanDayEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDietPlanDays(entries: List<DietPlanDayEntity>)

    @Query("DELETE FROM diet_plan_days WHERE id = :id")
    suspend fun deleteDietPlanDay(id: String)

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC, timestampMillis DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC, timestampMillis DESC")
    suspend fun getAllWaterLogsOnce(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLogs(logs: List<WaterLogEntity>)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLog(id: Long)

    @Query("DELETE FROM food_items")
    suspend fun clearFoods()

    @Query("DELETE FROM meal_logs")
    suspend fun clearMealLogs()

    @Query("DELETE FROM saved_meals")
    suspend fun clearSavedMeals()

    @Query("DELETE FROM diet_plan_days")
    suspend fun clearDietPlanDays()

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()
}

@Dao
interface BodyProgressDao {
    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC")
    fun observeAll(): Flow<List<BodyProgressEntity>>

    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC")
    suspend fun getAllOnce(): List<BodyProgressEntity>

    @Query("SELECT * FROM body_progress WHERE id = :id")
    suspend fun getById(id: Long): BodyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: BodyProgressEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<BodyProgressEntity>)

    @Query("DELETE FROM body_progress WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM body_progress")
    suspend fun clearAll()
}
