package com.example.core.backup

import android.content.Context
import android.net.Uri
import com.example.core.database.KinetiqDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Exports complete local Room snapshot as schemaVersion 4 JSON via Storage Access Framework. */
class JsonBackupExporter(
    private val context: Context,
    private val db: KinetiqDatabase
) {

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Kinetiq")
        root.put("schemaVersion", 4)
        root.put("exportedAtMillis", System.currentTimeMillis())

        db.userProfileDao().getProfileOnce()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("name", p.name)
                put("age", p.age)
                put("isMale", p.isMale)
                put("heightCm", p.heightCm)
                put("currentWeightKg", p.currentWeightKg)
                put("goal", p.goal)
                put("activityLevel", p.activityLevel)
                put("unitSystem", p.unitSystem)
                put("themeMode", p.themeMode)
                put("restTimerVibrate", p.restTimerVibrate)
                put("restTimerSound", p.restTimerSound)
                put("workoutRemindersEnabled", p.workoutRemindersEnabled)
                put("defaultRestSeconds", p.defaultRestSeconds)
                put("dailyCalorieTarget", p.dailyCalorieTarget)
                put("proteinTargetG", p.proteinTargetG)
                put("carbsTargetG", p.carbsTargetG)
                put("fatTargetG", p.fatTargetG)
                put("waterTargetMl", p.waterTargetMl)
                put("hasCompletedOnboarding", p.hasCompletedOnboarding)
                put("experienceLevel", p.experienceLevel)
                put("equipmentAccess", p.equipmentAccess)
            })
        }

        appendWorkoutArrays(root)
        appendNutritionAndProgressArrays(root)
        root.toString(2)
    }

    suspend fun writeBackupToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = exportToJson()
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Unable to open output stream for backup file")
        }
    }

    private suspend fun appendWorkoutArrays(root: JSONObject) {
        root.put("exercises", jsonArrayOf(db.exerciseDao().getAllOnce()) { e ->
            put("id", e.id); put("name", e.name); put("muscleGroup", e.muscleGroup)
            put("equipment", e.equipment); put("instructions", e.instructions)
            put("defaultSets", e.defaultSets); put("defaultReps", e.defaultReps)
            put("defaultWeightKg", e.defaultWeightKg ?: JSONObject.NULL)
            put("defaultRestSeconds", e.defaultRestSeconds); put("isBodyweight", e.isBodyweight)
            put("isFavorite", e.isFavorite); put("isCustom", e.isCustom); put("notes", e.notes)
            put("lastUsedAtMillis", e.lastUsedAtMillis); put("usageCount", e.usageCount)
            put("trackingMode", e.trackingMode)
        })
        root.put("trainingPlans", jsonArrayOf(db.workoutPlanDao().getPlansOnce()) { p ->
            put("id", p.id); put("name", p.name); put("description", p.description)
            put("isActive", p.isActive); put("createdAtMillis", p.createdAtMillis)
        })
        root.put("workoutRoutines", jsonArrayOf(db.workoutPlanDao().getAllRoutinesOnce()) { r ->
            put("id", r.id); put("planId", r.planId); put("name", r.name)
            put("focusTag", r.focusTag); put("notes", r.notes); put("createdAtMillis", r.createdAtMillis)
        })
        root.put("routineExercises", jsonArrayOf(db.workoutPlanDao().getAllRoutineExercisesOnce()) { re ->
            put("id", re.id); put("routineId", re.routineId); put("exerciseId", re.exerciseId)
            put("orderIndex", re.orderIndex); put("targetSets", re.targetSets); put("targetReps", re.targetReps)
            put("targetWeightKg", re.targetWeightKg ?: JSONObject.NULL); put("restSeconds", re.restSeconds)
            put("notes", re.notes); put("supersetGroupId", re.supersetGroupId ?: JSONObject.NULL)
        })
        root.put("weeklySchedules", jsonArrayOf(db.workoutPlanDao().getAllSchedulesOnce()) { s ->
            put("id", s.id); put("planId", s.planId); put("dayOfWeek", s.dayOfWeek)
            put("routineId", s.routineId ?: JSONObject.NULL)
        })
        root.put("workoutSessions", jsonArrayOf(db.workoutSessionDao().getAllSessionsOnce()) { s ->
            put("id", s.id); put("routineId", s.routineId ?: JSONObject.NULL)
            put("routineName", s.routineName); put("dateIso", s.dateIso)
            put("startTimeMillis", s.startTimeMillis); put("endTimeMillis", s.endTimeMillis ?: JSONObject.NULL)
            put("durationSeconds", s.durationSeconds); put("status", s.status)
            put("totalSetsCompleted", s.totalSetsCompleted); put("totalVolumeKg", s.totalVolumeKg)
            put("notes", s.notes); put("pausedAtEpochMs", s.pausedAtEpochMs ?: JSONObject.NULL)
            put("accumulatedPausedSeconds", s.accumulatedPausedSeconds)
        })
        root.put("sessionExercises", jsonArrayOf(db.workoutSessionDao().getAllSessionExercisesOnce()) { se ->
            put("id", se.id); put("sessionId", se.sessionId); put("exerciseId", se.exerciseId)
            put("exerciseName", se.exerciseName); put("muscleGroup", se.muscleGroup)
            put("isBodyweight", se.isBodyweight); put("orderIndex", se.orderIndex)
            put("restSeconds", se.restSeconds); put("isSkipped", se.isSkipped)
            put("notes", se.notes); put("supersetGroupId", se.supersetGroupId ?: JSONObject.NULL)
        })
        root.put("workoutSets", jsonArrayOf(db.workoutSessionDao().getAllSetsOnce()) { ws ->
            put("id", ws.id); put("sessionExerciseId", ws.sessionExerciseId); put("setNumber", ws.setNumber)
            put("targetReps", ws.targetReps); put("actualReps", ws.actualReps)
            put("weightKg", ws.weightKg ?: JSONObject.NULL); put("isCompleted", ws.isCompleted)
            put("completedAtMillis", ws.completedAtMillis ?: JSONObject.NULL); put("setType", ws.setType)
            put("durationSeconds", ws.durationSeconds ?: JSONObject.NULL)
            put("rpe", ws.rpe?.toDouble() ?: JSONObject.NULL)
        })
    }

    private suspend fun appendNutritionAndProgressArrays(root: JSONObject) {
        root.put("foods", jsonArrayOf(db.nutritionDao().getFoodsOnce()) { f ->
            put("id", f.id); put("name", f.name); put("category", f.category)
            put("servingLabel", f.servingLabel); put("calories", f.calories)
            put("proteinG", f.proteinG); put("carbsG", f.carbsG); put("fatG", f.fatG)
            put("isCustom", f.isCustom); put("isFavorite", f.isFavorite)
            put("lastUsedAtMillis", f.lastUsedAtMillis); put("usageCount", f.usageCount)
        })
        root.put("mealLogs", jsonArrayOf(db.nutritionDao().getAllMealLogsOnce()) { m ->
            put("id", m.id); put("dateIso", m.dateIso); put("mealType", m.mealType)
            put("foodName", m.foodName); put("servingLabel", m.servingLabel); put("quantity", m.quantity)
            put("calories", m.calories); put("proteinG", m.proteinG); put("carbsG", m.carbsG)
            put("fatG", m.fatG); put("loggedAtMillis", m.loggedAtMillis)
        })
        root.put("savedMeals", jsonArrayOf(db.nutritionDao().getSavedMealsOnce()) { m ->
            put("id", m.id); put("name", m.name); put("mealType", m.mealType)
            put("description", m.description); put("totalCalories", m.totalCalories)
            put("totalProteinG", m.totalProteinG); put("totalCarbsG", m.totalCarbsG)
            put("totalFatG", m.totalFatG); put("ingredientsSummary", m.ingredientsSummary)
            put("isFavorite", m.isFavorite); put("lastUsedAtMillis", m.lastUsedAtMillis)
            put("usageCount", m.usageCount)
        })
        root.put("dietPlanDays", jsonArrayOf(db.nutritionDao().getDietPlanDaysOnce()) { d ->
            put("id", d.id); put("dayOfWeek", d.dayOfWeek); put("mealType", d.mealType)
            put("mealTitle", d.mealTitle); put("ingredientsSummary", d.ingredientsSummary)
            put("calories", d.calories); put("proteinG", d.proteinG); put("carbsG", d.carbsG)
            put("fatG", d.fatG)
        })
        root.put("waterLogs", jsonArrayOf(db.nutritionDao().getAllWaterLogsOnce()) { w ->
            put("id", w.id); put("dateIso", w.dateIso); put("amountMl", w.amountMl)
            put("timestampMillis", w.timestampMillis)
        })
        root.put("bodyProgress", jsonArrayOf(db.bodyProgressDao().getAllOnce()) { b ->
            put("id", b.id); put("dateIso", b.dateIso)
            put("weightKg", b.weightKg ?: JSONObject.NULL); put("bodyFatPct", b.bodyFatPct ?: JSONObject.NULL)
            put("chestCm", b.chestCm ?: JSONObject.NULL); put("waistCm", b.waistCm ?: JSONObject.NULL)
            put("armCm", b.armCm ?: JSONObject.NULL); put("legCm", b.legCm ?: JSONObject.NULL)
            put("notes", b.notes); put("photoFileName", b.photoPath?.let { File(it).name } ?: JSONObject.NULL)
            put("recordedAtMillis", b.recordedAtMillis)
        })
    }

    private inline fun <T> jsonArrayOf(items: List<T>, block: JSONObject.(T) -> Unit): JSONArray =
        JSONArray().apply { items.forEach { item -> put(JSONObject().apply { block(item) }) } }
}
