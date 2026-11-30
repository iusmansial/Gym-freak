package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.core.backup.PhotoVaultManager
import com.example.core.common.DateUtils
import com.example.core.common.MacroEngine
import com.example.core.database.KinetiqDatabase
import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import com.example.core.database.repository.ExerciseRepository
import com.example.core.database.repository.NutritionRepository
import com.example.core.database.repository.ProfileRepository
import com.example.core.database.repository.ProgressRepository
import com.example.core.database.repository.RoutineRepository
import com.example.core.database.repository.WorkoutRepository
import com.example.core.database.seed.SeedDatabaseInitializer
import com.example.core.model.ActivityLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.MealType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

typealias RoutineExerciseInput = com.example.core.model.RoutineExerciseInput
typealias MacroEstimate = com.example.core.model.MacroEstimate

/**
 * Strangler Fig repository facade preserving all legacy v2 signatures while delegating cleanly
 * to the 6 focused single-responsibility repositories under `core/database/repository/`.
 */
class FitnessRepository(
    private val db: KinetiqDatabase,
    private val context: Context? = null,
    private val photoVaultManager: PhotoVaultManager? = context?.let { PhotoVaultManager(it) }
) {
    private val profileRepo = ProfileRepository(db.userProfileDao())
    private val exerciseRepo = ExerciseRepository(db.exerciseDao())
    private val routineRepo = RoutineRepository(db, context)
    private val workoutRepo = WorkoutRepository(db)
    private val nutritionRepo = NutritionRepository(db.nutritionDao())
    private val progressRepo = ProgressRepository(db.bodyProgressDao(), db.userProfileDao(), photoVaultManager)
    private val seedInitializer = SeedDatabaseInitializer(context, db)

    val rawProfileFlow: Flow<UserProfileEntity?> = profileRepo.rawProfileFlow
    val profileFlow: Flow<UserProfileEntity> = profileRepo.profileFlow
    val exercisesFlow = exerciseRepo.exercisesFlow
    val plansFlow = routineRepo.plansFlow
    val routinesFlow = routineRepo.routinesFlow
    val routineExercisesFlow = routineRepo.routineExercisesFlow
    val schedulesFlow = routineRepo.schedulesFlow
    val activeSessionFlow = workoutRepo.activeSessionFlow
    val completedSessionsFlow = workoutRepo.completedSessionsFlow
    val allSessionExercisesFlow = workoutRepo.allSessionExercisesFlow
    val allWorkoutSetsFlow = workoutRepo.allWorkoutSetsFlow
    val foodsFlow = nutritionRepo.foodsFlow
    val mealLogsFlow = nutritionRepo.mealLogsFlow
    val savedMealsFlow = nutritionRepo.savedMealsFlow
    val dietPlanDaysFlow = nutritionRepo.dietPlanDaysFlow
    val waterLogsFlow = nutritionRepo.waterLogsFlow
    val bodyProgressFlow = progressRepo.bodyProgressFlow

    suspend fun ensureSeeded() = seedInitializer.ensureSeeded()
    suspend fun updateProfile(profile: UserProfileEntity) = profileRepo.updateProfile(profile)

    fun calculateRecommendedTargets(
        age: Int,
        isMale: Boolean,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): MacroEstimate = MacroEngine.calculateRecommendedTargets(age, isMale, heightCm, weightKg, activityLevel, goal)

    suspend fun createTrainingPlan(name: String, description: String, activate: Boolean): Long =
        routineRepo.createTrainingPlan(name, description, activate)
    suspend fun setActivePlan(planId: Long) = routineRepo.setActivePlan(planId)
    suspend fun deleteTrainingPlan(planId: Long) = routineRepo.deleteTrainingPlan(planId)
    suspend fun saveRoutine(
        routineId: Long?,
        planId: Long,
        name: String,
        focusTag: String,
        notes: String,
        exercises: List<RoutineExerciseInput>
    ): Long = routineRepo.saveRoutine(routineId, planId, name, focusTag, notes, exercises)
    suspend fun renameRoutine(routineId: Long, newName: String) = routineRepo.renameRoutine(routineId, newName)
    suspend fun duplicateRoutine(routineId: Long): Long? = routineRepo.duplicateRoutine(routineId)
    suspend fun deleteRoutine(routineId: Long) = routineRepo.deleteRoutine(routineId)
    suspend fun assignRoutineToDay(planId: Long, dayOfWeek: Int, routineId: Long?) =
        routineRepo.assignRoutineToDay(planId, dayOfWeek, routineId)

    suspend fun toggleExerciseFavorite(id: Long, isFavorite: Boolean) = exerciseRepo.toggleFavorite(id, isFavorite)
    suspend fun saveCustomExercise(exercise: ExerciseEntity): Long = exerciseRepo.saveCustomExercise(exercise)
    suspend fun saveCustomExerciseAndReturn(exercise: ExerciseEntity): Long = exerciseRepo.saveCustomExercise(exercise)
    suspend fun updateExercise(exercise: ExerciseEntity) = exerciseRepo.updateExercise(exercise)
    suspend fun deleteCustomExercise(id: Long) = exerciseRepo.deleteCustomExercise(id)

    suspend fun startWorkoutFromRoutine(routineId: Long): Long? = workoutRepo.startWorkoutFromRoutine(routineId)
    suspend fun startQuickEmptyWorkout(title: String = "Quick Workout"): Long = workoutRepo.startQuickEmptyWorkout(title)
    suspend fun updateWorkoutSet(set: WorkoutSetEntity) = workoutRepo.updateWorkoutSet(set)
    suspend fun addSetToSessionExercise(sessionExerciseId: Long, isBodyweight: Boolean) =
        workoutRepo.addSetToSessionExercise(sessionExerciseId, isBodyweight)
    suspend fun deleteWorkoutSet(setId: Long, sessionExerciseId: Long) = workoutRepo.deleteWorkoutSet(setId, sessionExerciseId)
    suspend fun addExerciseToActiveSession(sessionId: Long, exercise: ExerciseEntity) =
        workoutRepo.addExercisesToActiveSession(sessionId, listOf(exercise))
    suspend fun addExercisesToActiveSession(sessionId: Long, exercises: List<ExerciseEntity>) =
        workoutRepo.addExercisesToActiveSession(sessionId, exercises)
    suspend fun replaceSessionExercise(sessionExercise: SessionExerciseEntity, replacement: ExerciseEntity) =
        workoutRepo.replaceSessionExercise(sessionExercise, replacement)
    suspend fun toggleSkipSessionExercise(sessionExercise: SessionExerciseEntity) =
        workoutRepo.toggleSkipSessionExercise(sessionExercise)
    suspend fun updateSessionExerciseNotes(sessionExercise: SessionExerciseEntity, notes: String) =
        workoutRepo.updateSessionExerciseNotes(sessionExercise, notes)
    suspend fun removeSessionExercise(sessionExerciseId: Long) = workoutRepo.removeSessionExercise(sessionExerciseId)
    suspend fun setSessionPaused(session: WorkoutSessionEntity, paused: Boolean, elapsedSeconds: Long) =
        workoutRepo.setSessionPaused(session, paused, elapsedSeconds)
    suspend fun persistActiveSessionDuration(session: WorkoutSessionEntity, elapsedSeconds: Long) =
        workoutRepo.persistActiveSessionDuration(session, elapsedSeconds)
    suspend fun finishSession(session: WorkoutSessionEntity, elapsedSeconds: Long, notes: String): WorkoutSessionEntity =
        workoutRepo.finishSession(session, elapsedSeconds, notes)
    suspend fun applyProgramTemplate(templateId: String, activate: Boolean = true): Long? =
        routineRepo.applyProgramTemplate(templateId, activate)

    suspend fun completeOnboarding(profile: UserProfileEntity, templateId: String?) {
        profileRepo.updateProfile(profile.copy(id = 1, hasCompletedOnboarding = true))
        if (!templateId.isNullOrBlank()) routineRepo.applyProgramTemplate(templateId, activate = true)
    }

    suspend fun repeatSession(sourceSessionId: Long): Long? = workoutRepo.repeatSession(sourceSessionId)
    suspend fun cancelSession(sessionId: Long) = workoutRepo.cancelSession(sessionId)
    suspend fun deleteCompletedSession(sessionId: Long) = workoutRepo.deleteCompletedSession(sessionId)

    suspend fun logFood(dateIso: String, mealType: MealType, food: FoodItemEntity, quantity: Double) =
        nutritionRepo.logFood(dateIso, mealType, food, quantity)
    suspend fun logSavedMeal(dateIso: String, mealType: MealType, meal: SavedMealEntity) =
        nutritionRepo.logSavedMeal(dateIso, mealType, meal)
    suspend fun quickAddCalories(
        dateIso: String, mealType: MealType, label: String, calories: Int,
        proteinG: Double = 0.0, carbsG: Double = 0.0, fatG: Double = 0.0
    ) = nutritionRepo.quickAddCalories(dateIso, mealType, label, calories, proteinG, carbsG, fatG)
    suspend fun copyDietDayToLog(dayOfWeek: Int, targetDateIso: String) = nutritionRepo.copyDietDayToLog(dayOfWeek, targetDateIso)
    suspend fun deleteMealLog(id: Long) = nutritionRepo.deleteMealLog(id)
    suspend fun addCustomFood(food: FoodItemEntity): Long = nutritionRepo.addCustomFood(food)
    suspend fun toggleFoodFavorite(id: Long, fav: Boolean) = nutritionRepo.toggleFoodFavorite(id, fav)
    suspend fun deleteCustomFood(id: Long) = nutritionRepo.deleteCustomFood(id)
    suspend fun saveMealRecipe(meal: SavedMealEntity): Long = nutritionRepo.saveMealRecipe(meal)
    suspend fun deleteSavedMeal(meal: SavedMealEntity) = nutritionRepo.deleteSavedMeal(meal)
    suspend fun saveDietPlanEntry(entry: DietPlanDayEntity) = nutritionRepo.saveDietPlanEntry(entry)
    suspend fun deleteDietPlanEntry(id: String) = nutritionRepo.deleteDietPlanEntry(id)
    suspend fun logWater(dateIso: String, amountMl: Int) = nutritionRepo.logWater(dateIso, amountMl)
    suspend fun deleteWaterLog(id: Long) = nutritionRepo.deleteWaterLog(id)
    suspend fun addBodyProgress(entry: BodyProgressEntity) { progressRepo.addBodyProgress(entry) }
    suspend fun deleteBodyProgress(id: Long) = progressRepo.deleteBodyProgress(id)

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        db.withTransaction {
            db.workoutSessionDao().clearAllSessions()
            db.workoutPlanDao().clearAllPlans()
            db.exerciseDao().clearAll()
            db.nutritionDao().clearFoods()
            db.nutritionDao().clearMealLogs()
            db.nutritionDao().clearSavedMeals()
            db.nutritionDao().clearDietPlanDays()
            db.nutritionDao().clearWaterLogs()
            db.bodyProgressDao().clearAll()
            db.userProfileDao().upsert(UserProfileEntity())
        }
        seedInitializer.ensureSeeded()
    }

    companion object {
        fun todayIso(): String = DateUtils.todayIso()
        fun dateIsoOffset(daysOffset: Int): String = DateUtils.dateIsoOffset(daysOffset)
        fun todayDayOfWeekMon1(): Int = DateUtils.todayDayOfWeekMon1()
        fun dayNameShort(dayOfWeek: Int): String = DateUtils.dayNameShort(dayOfWeek)
        fun dayNameFull(dayOfWeek: Int): String = DateUtils.dayNameFull(dayOfWeek)
    }
}
