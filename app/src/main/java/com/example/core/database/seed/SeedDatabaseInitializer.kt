package com.example.core.database.seed

import android.content.Context
import androidx.room.withTransaction
import com.example.core.database.KinetiqDatabase
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Lazily seeds offline catalogs inside a single SQLite transaction on first boot,
 * incrementally adding any newly shipped starter exercises without overwriting user edits.
 */
class SeedDatabaseInitializer(
    private val context: Context?,
    private val db: KinetiqDatabase
) {
    private val profileDao = db.userProfileDao()
    private val exerciseDao = db.exerciseDao()
    private val planDao = db.workoutPlanDao()
    private val nutritionDao = db.nutritionDao()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val starterExercises = SeedAssetLoader.starterExercises(context)
        val starterFoods = SeedAssetLoader.starterFoods(context)
        val starterSavedMeals = SeedAssetLoader.starterSavedMeals(context)
        val starterDietPlan = SeedAssetLoader.starterDietPlan(context)
        val defaultTemplate = SeedAssetLoader.programTemplates(context)

        db.withTransaction {
            val existingProfile = profileDao.getProfileOnce()
            val existingExercises = exerciseDao.getAllOnce()

            val exercises = if (existingExercises.isEmpty()) {
                exerciseDao.insertAll(starterExercises)
                exerciseDao.getAllOnce()
            } else {
                val existingNames = existingExercises.mapTo(HashSet(existingExercises.size)) {
                    it.name.trim().lowercase(Locale.US)
                }
                val missing = starterExercises.filter {
                    !existingNames.contains(it.name.trim().lowercase(Locale.US))
                }
                if (missing.isNotEmpty()) {
                    exerciseDao.insertAll(missing)
                    exerciseDao.getAllOnce()
                } else {
                    existingExercises
                }
            }

            if (existingProfile != null && existingExercises.isNotEmpty()) return@withTransaction

            if (existingProfile == null) {
                profileDao.upsert(UserProfileEntity(hasCompletedOnboarding = false))
            }

            if (planDao.getPlansOnce().isEmpty()) {
                seedDefaultStarterPlans(exercises, defaultTemplate)
            }
            if (nutritionDao.getFoodsOnce().isEmpty()) {
                nutritionDao.insertFoods(starterFoods)
            }
            if (nutritionDao.getSavedMealsOnce().isEmpty()) {
                nutritionDao.insertSavedMeals(starterSavedMeals)
            }
            if (nutritionDao.getDietPlanDaysOnce().isEmpty()) {
                nutritionDao.upsertDietPlanDays(starterDietPlan)
            }
        }
    }

    private suspend fun seedDefaultStarterPlans(
        exercises: List<com.example.core.database.entity.ExerciseEntity>,
        templates: List<com.example.core.model.ProgramTemplate>
    ) {
        fun exByName(name: String) = exercises.firstOrNull { it.name.equals(name, ignoreCase = true) }
        val primary = templates.firstOrNull { it.id == "ppl_upper_5d" }
        val secondary = templates.firstOrNull { it.id == "full_body_3d" }
        listOfNotNull(primary to true, secondary to false).forEach { (tmpl, active) ->
            if (tmpl == null) return@forEach
            val planId = planDao.insertPlan(
                TrainingPlanEntity(name = tmpl.name, description = tmpl.description, isActive = active)
            )
            val routineIds = HashMap<String, Long>()
            tmpl.routines.forEach { rSpec ->
                val rId = planDao.insertRoutine(
                    WorkoutRoutineEntity(planId = planId, name = rSpec.name, focusTag = rSpec.focusTag)
                )
                routineIds[rSpec.name] = rId
                val items = rSpec.exercises.mapIndexedNotNull { idx, (exName, sr, wt) ->
                    val ex = exByName(exName) ?: return@mapIndexedNotNull null
                    RoutineExerciseEntity(
                        routineId = rId,
                        exerciseId = ex.id,
                        orderIndex = idx,
                        targetSets = sr.first,
                        targetReps = sr.second,
                        targetWeightKg = if (ex.isBodyweight) null else wt,
                        restSeconds = ex.defaultRestSeconds
                    )
                }
                if (items.isNotEmpty()) planDao.insertRoutineExercises(items)
            }
            val schedules = (1..7).map { dow ->
                WeeklyScheduleEntity(
                    id = "${planId}_$dow",
                    planId = planId,
                    dayOfWeek = dow,
                    routineId = tmpl.weeklyDays[dow]?.let { routineIds[it] }
                )
            }
            planDao.upsertSchedules(schedules)
        }
    }
}
