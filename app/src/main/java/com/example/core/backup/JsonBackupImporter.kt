package com.example.core.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.core.database.KinetiqDatabase
import com.example.core.datastore.PreferencesRepository
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Validates the entire JSON payload in memory before touching SQLite,
 * then executes all table clears and inserts atomically inside `db.withTransaction`.
 * Backward compatible with backup `schemaVersion` 1 through 4.
 */
class JsonBackupImporter(
    private val context: Context,
    private val db: KinetiqDatabase,
    private val photoVaultManager: PhotoVaultManager,
    private val preferencesRepository: PreferencesRepository? = null
) {

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read selected backup file")
            importFromJson(json)
        }
    }

    suspend fun importFromJson(jsonString: String): Unit = withContext(Dispatchers.IO) {
        val payload = parseAndValidate(jsonString)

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

            payload.profile?.let { db.userProfileDao().upsert(it) }
            if (payload.exercises.isNotEmpty()) db.exerciseDao().insertAll(payload.exercises)
            payload.trainingPlans.forEach { db.workoutPlanDao().insertPlan(it) }
            payload.workoutRoutines.forEach { db.workoutPlanDao().insertRoutine(it) }
            if (payload.routineExercises.isNotEmpty()) {
                db.workoutPlanDao().insertRoutineExercises(payload.routineExercises)
            }
            if (payload.weeklySchedules.isNotEmpty()) {
                db.workoutPlanDao().upsertSchedules(payload.weeklySchedules)
            }
            payload.workoutSessions.forEach { db.workoutSessionDao().insertSession(it) }
            payload.sessionExercises.forEach { db.workoutSessionDao().insertSessionExercise(it) }
            if (payload.workoutSets.isNotEmpty()) db.workoutSessionDao().insertSets(payload.workoutSets)
            if (payload.foods.isNotEmpty()) db.nutritionDao().insertFoods(payload.foods)
            if (payload.mealLogs.isNotEmpty()) db.nutritionDao().insertMealLogs(payload.mealLogs)
            if (payload.savedMeals.isNotEmpty()) db.nutritionDao().insertSavedMeals(payload.savedMeals)
            if (payload.dietPlanDays.isNotEmpty()) db.nutritionDao().upsertDietPlanDays(payload.dietPlanDays)
            if (payload.waterLogs.isNotEmpty()) db.nutritionDao().insertWaterLogs(payload.waterLogs)
            if (payload.bodyProgress.isNotEmpty()) db.bodyProgressDao().insertAll(payload.bodyProgress)
        }

        payload.profile?.let { p ->
            preferencesRepository?.let { prefs ->
                prefs.setThemePolarity(ThemePolarity.fromStored(p.themeMode))
                prefs.setUnitSystem(UnitSystem.fromStored(p.unitSystem))
                prefs.setHasCompletedOnboarding(p.hasCompletedOnboarding)
                prefs.updateTimerSettings(p.defaultRestSeconds, p.restTimerVibrate, p.restTimerSound)
            }
        }
    }

    internal fun parseAndValidate(jsonString: String): ParsedBackupPayload {
        val root = JSONObject(jsonString)
        require(root.optString("app") == "Kinetiq") { "Invalid backup file format." }
        return ParsedBackupPayload(
            profile = JsonBackupWorkoutParser.parseProfile(root),
            exercises = JsonBackupWorkoutParser.parseExercises(root),
            trainingPlans = JsonBackupWorkoutParser.parsePlans(root),
            workoutRoutines = JsonBackupWorkoutParser.parseRoutines(root),
            routineExercises = JsonBackupWorkoutParser.parseRoutineExercises(root),
            weeklySchedules = JsonBackupWorkoutParser.parseSchedules(root),
            workoutSessions = JsonBackupWorkoutParser.parseSessions(root),
            sessionExercises = JsonBackupWorkoutParser.parseSessionExercises(root),
            workoutSets = JsonBackupWorkoutParser.parseSets(root),
            foods = JsonBackupNutritionParser.parseFoods(root),
            mealLogs = JsonBackupNutritionParser.parseMealLogs(root),
            savedMeals = JsonBackupNutritionParser.parseSavedMeals(root),
            dietPlanDays = JsonBackupNutritionParser.parseDietPlanDays(root),
            waterLogs = JsonBackupNutritionParser.parseWaterLogs(root),
            bodyProgress = JsonBackupNutritionParser.parseBodyProgress(root, photoVaultManager)
        )
    }
}
