package com.example.data.backup

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.BodyProgressEntity
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.KinetiqDatabase
import com.example.data.local.MealLogEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.SetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class BackupManager(
    private val context: Context,
    private val db: KinetiqDatabase
) {

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Kinetiq")
        root.put("schemaVersion", 5)
        root.put("exportedAtMillis", System.currentTimeMillis())

        db.withTransaction {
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

        root.put("exercises", JSONArray().apply {
            db.exerciseDao().getAllOnce().forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("name", e.name)
                    put("muscleGroup", e.muscleGroup)
                    put("equipment", e.equipment)
                    put("instructions", e.instructions)
                    put("defaultSets", e.defaultSets)
                    put("defaultReps", e.defaultReps)
                    put("defaultWeightKg", e.defaultWeightKg ?: JSONObject.NULL)
                    put("defaultRestSeconds", e.defaultRestSeconds)
                    put("isBodyweight", e.isBodyweight)
                    put("isFavorite", e.isFavorite)
                    put("isCustom", e.isCustom)
                    put("notes", e.notes)
                    put("lastUsedAtMillis", e.lastUsedAtMillis)
                    put("usageCount", e.usageCount)
                })
            }
        })

        root.put("trainingPlans", JSONArray().apply {
            db.workoutPlanDao().getPlansOnce().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("description", p.description)
                    put("isActive", p.isActive)
                    put("createdAtMillis", p.createdAtMillis)
                })
            }
        })

        root.put("workoutRoutines", JSONArray().apply {
            db.workoutPlanDao().getAllRoutinesOnce().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("planId", r.planId)
                    put("name", r.name)
                    put("focusTag", r.focusTag)
                    put("notes", r.notes)
                    put("createdAtMillis", r.createdAtMillis)
                })
            }
        })

        root.put("routineExercises", JSONArray().apply {
            db.workoutPlanDao().getAllRoutineExercisesOnce().forEach { re ->
                put(JSONObject().apply {
                    put("id", re.id)
                    put("routineId", re.routineId)
                    put("exerciseId", re.exerciseId)
                    put("orderIndex", re.orderIndex)
                    put("targetSets", re.targetSets)
                    put("targetReps", re.targetReps)
                    put("targetWeightKg", re.targetWeightKg ?: JSONObject.NULL)
                    put("restSeconds", re.restSeconds)
                    put("notes", re.notes)
                    put("supersetGroupId", re.supersetGroupId ?: JSONObject.NULL)
                })
            }
        })

        root.put("weeklySchedules", JSONArray().apply {
            db.workoutPlanDao().getAllSchedulesOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("planId", s.planId)
                    put("dayOfWeek", s.dayOfWeek)
                    put("routineId", s.routineId ?: JSONObject.NULL)
                })
            }
        })

        root.put("workoutSessions", JSONArray().apply {
            db.workoutSessionDao().getAllSessionsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("routineId", s.routineId ?: JSONObject.NULL)
                    put("routineName", s.routineName)
                    put("dateIso", s.dateIso)
                    put("startTimeMillis", s.startTimeMillis)
                    put("endTimeMillis", s.endTimeMillis ?: JSONObject.NULL)
                    put("durationSeconds", s.durationSeconds)
                    put("status", s.status)
                    put("totalSetsCompleted", s.totalSetsCompleted)
                    put("totalVolumeKg", s.totalVolumeKg)
                    put("notes", s.notes)
                })
            }
        })

        root.put("sessionExercises", JSONArray().apply {
            db.workoutSessionDao().getAllSessionExercisesOnce().forEach { se ->
                put(JSONObject().apply {
                    put("id", se.id)
                    put("sessionId", se.sessionId)
                    put("exerciseId", se.exerciseId)
                    put("exerciseName", se.exerciseName)
                    put("muscleGroup", se.muscleGroup)
                    put("isBodyweight", se.isBodyweight)
                    put("orderIndex", se.orderIndex)
                    put("restSeconds", se.restSeconds)
                    put("isSkipped", se.isSkipped)
                    put("notes", se.notes)
                    put("supersetGroupId", se.supersetGroupId ?: JSONObject.NULL)
                })
            }
        })

        root.put("workoutSets", JSONArray().apply {
            db.workoutSessionDao().getAllSetsOnce().forEach { ws ->
                put(JSONObject().apply {
                    put("id", ws.id)
                    put("sessionExerciseId", ws.sessionExerciseId)
                    put("setNumber", ws.setNumber)
                    put("targetReps", ws.targetReps)
                    put("actualReps", ws.actualReps)
                    put("weightKg", ws.weightKg ?: JSONObject.NULL)
                    put("isCompleted", ws.isCompleted)
                    put("completedAtMillis", ws.completedAtMillis ?: JSONObject.NULL)
                    put("setType", ws.setType)
                    put("rpe", ws.rpe ?: JSONObject.NULL)
                })
            }
        })

        root.put("foods", JSONArray().apply {
            db.nutritionDao().getFoodsOnce().forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("category", f.category)
                    put("servingLabel", f.servingLabel)
                    put("calories", f.calories)
                    put("proteinG", f.proteinG)
                    put("carbsG", f.carbsG)
                    put("fatG", f.fatG)
                    put("isCustom", f.isCustom)
                    put("isFavorite", f.isFavorite)
                    put("lastUsedAtMillis", f.lastUsedAtMillis)
                    put("usageCount", f.usageCount)
                })
            }
        })

        root.put("mealLogs", JSONArray().apply {
            db.nutritionDao().getAllMealLogsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("dateIso", m.dateIso)
                    put("mealType", m.mealType)
                    put("foodName", m.foodName)
                    put("servingLabel", m.servingLabel)
                    put("quantity", m.quantity)
                    put("calories", m.calories)
                    put("proteinG", m.proteinG)
                    put("carbsG", m.carbsG)
                    put("fatG", m.fatG)
                    put("loggedAtMillis", m.loggedAtMillis)
                })
            }
        })

        root.put("savedMeals", JSONArray().apply {
            db.nutritionDao().getSavedMealsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("mealType", m.mealType)
                    put("description", m.description)
                    put("totalCalories", m.totalCalories)
                    put("totalProteinG", m.totalProteinG)
                    put("totalCarbsG", m.totalCarbsG)
                    put("totalFatG", m.totalFatG)
                    put("ingredientsSummary", m.ingredientsSummary)
                    put("isFavorite", m.isFavorite)
                    put("lastUsedAtMillis", m.lastUsedAtMillis)
                    put("usageCount", m.usageCount)
                })
            }
        })

        root.put("dietPlanDays", JSONArray().apply {
            db.nutritionDao().getDietPlanDaysOnce().forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("dayOfWeek", d.dayOfWeek)
                    put("mealType", d.mealType)
                    put("mealTitle", d.mealTitle)
                    put("ingredientsSummary", d.ingredientsSummary)
                    put("calories", d.calories)
                    put("proteinG", d.proteinG)
                    put("carbsG", d.carbsG)
                    put("fatG", d.fatG)
                })
            }
        })

        root.put("waterLogs", JSONArray().apply {
            db.nutritionDao().getAllWaterLogsOnce().forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("dateIso", w.dateIso)
                    put("amountMl", w.amountMl)
                    put("timestampMillis", w.timestampMillis)
                })
            }
        })

        root.put("bodyProgress", JSONArray().apply {
            db.bodyProgressDao().getAllOnce().forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("dateIso", b.dateIso)
                    put("weightKg", b.weightKg ?: JSONObject.NULL)
                    put("bodyFatPct", b.bodyFatPct ?: JSONObject.NULL)
                    put("chestCm", b.chestCm ?: JSONObject.NULL)
                    put("waistCm", b.waistCm ?: JSONObject.NULL)
                    put("armCm", b.armCm ?: JSONObject.NULL)
                    put("legCm", b.legCm ?: JSONObject.NULL)
                    put("notes", b.notes)
                    put("recordedAtMillis", b.recordedAtMillis)
                })
            }
        })
        }

        root.toString(2)
    }

    suspend fun writeBackupToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = exportToJson()
            val stream = runCatching { context.contentResolver.openOutputStream(uri, "wt") }.getOrNull()
                ?: context.contentResolver.openOutputStream(uri)
                ?: error("Unable to open output stream for backup file")
            stream.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            }
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val maxBytes = 10 * 1024 * 1024
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read == -1) break
                    total += read
                    require(total <= maxBytes) { "Backup file exceeds maximum supported size (10 MB)." }
                    out.write(buf, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            } ?: error("Unable to read selected backup file")
            importFromJson(json)
        }
    }

    suspend fun importFromJson(jsonString: String): Unit = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)
        require(root.optString("app") == "Kinetiq") { "Invalid backup file format." }
        val expectedKeys = listOf(
            "profile", "exercises", "trainingPlans", "workoutSessions", "mealLogs", "bodyProgress"
        )
        require(expectedKeys.any { root.has(it) && !root.isNull(it) }) {
            "Backup file is incomplete and contains no restorable data."
        }

        val parsedProfile = root.optJSONObject("profile")?.let { p ->
            UserProfileEntity(
                id = 1,
                name = p.optString("name", "Athlete").ifBlank { "Athlete" },
                age = p.optInt("age", 28).coerceIn(12, 100),
                isMale = p.optBoolean("isMale", true),
                heightCm = p.optFiniteDouble("heightCm", 178.0, 100.0, 250.0),
                currentWeightKg = p.optFiniteDouble("currentWeightKg", 76.0, 30.0, 300.0),
                goal = p.optString("goal", "BUILD_MUSCLE"),
                activityLevel = p.optString("activityLevel", "MODERATE"),
                unitSystem = p.optString("unitSystem", "METRIC"),
                themeMode = p.optString("themeMode", "DARK"),
                restTimerVibrate = p.optBoolean("restTimerVibrate", true),
                restTimerSound = p.optBoolean("restTimerSound", true),
                workoutRemindersEnabled = p.optBoolean("workoutRemindersEnabled", false),
                defaultRestSeconds = p.optInt("defaultRestSeconds", 90).coerceIn(15, 600),
                dailyCalorieTarget = p.optInt("dailyCalorieTarget", 2400).coerceIn(1000, 8000),
                proteinTargetG = p.optInt("proteinTargetG", 160).coerceIn(30, 500),
                carbsTargetG = p.optInt("carbsTargetG", 260).coerceIn(20, 1000),
                fatTargetG = p.optInt("fatTargetG", 75).coerceIn(20, 300),
                waterTargetMl = p.optInt("waterTargetMl", 2800).coerceIn(500, 10000),
                hasCompletedOnboarding = p.optBoolean("hasCompletedOnboarding", true),
                experienceLevel = p.optString("experienceLevel", ExperienceLevel.INTERMEDIATE.name),
                equipmentAccess = p.optString("equipmentAccess", EquipmentAccess.FULL_GYM.name)
            )
        }

        val exercises = mutableListOf<ExerciseEntity>()
        root.optJSONArray("exercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                exercises += ExerciseEntity(
                    id = o.optLong("id", 0),
                    name = o.getString("name"),
                    muscleGroup = o.getString("muscleGroup"),
                    equipment = o.getString("equipment"),
                    instructions = o.optString("instructions", ""),
                    defaultSets = o.optInt("defaultSets", 3),
                    defaultReps = o.optInt("defaultReps", 10),
                    defaultWeightKg = o.optNullableDouble("defaultWeightKg"),
                    defaultRestSeconds = o.optInt("defaultRestSeconds", 90),
                    isBodyweight = o.optBoolean("isBodyweight", false),
                    isFavorite = o.optBoolean("isFavorite", false),
                    isCustom = o.optBoolean("isCustom", false),
                    notes = o.optString("notes", ""),
                    lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
                    usageCount = o.optInt("usageCount", 0)
                )
            }
        }
        val trainingPlans = mutableListOf<TrainingPlanEntity>()
        root.optJSONArray("trainingPlans")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                trainingPlans += TrainingPlanEntity(
                    id = o.optLong("id", 0),
                    name = o.getString("name"),
                    description = o.optString("description", ""),
                    isActive = o.optBoolean("isActive", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        }

        val workoutRoutines = mutableListOf<WorkoutRoutineEntity>()
        root.optJSONArray("workoutRoutines")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                workoutRoutines += WorkoutRoutineEntity(
                    id = o.optLong("id", 0),
                    planId = o.getLong("planId"),
                    name = o.getString("name"),
                    focusTag = o.optString("focusTag", "Strength"),
                    notes = o.optString("notes", ""),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        }

        val routineExercises = mutableListOf<RoutineExerciseEntity>()
        root.optJSONArray("routineExercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                routineExercises += RoutineExerciseEntity(
                    id = o.optLong("id", 0),
                    routineId = o.getLong("routineId"),
                    exerciseId = o.getLong("exerciseId"),
                    orderIndex = o.optInt("orderIndex", i),
                    targetSets = o.optInt("targetSets", 3),
                    targetReps = o.optInt("targetReps", 10),
                    targetWeightKg = o.optNullableDouble("targetWeightKg"),
                    restSeconds = o.optInt("restSeconds", 90),
                    notes = o.optString("notes", ""),
                    supersetGroupId = o.optNullableString("supersetGroupId")
                )
            }
        }
        val schedules = mutableListOf<WeeklyScheduleEntity>()
        root.optJSONArray("weeklySchedules")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                schedules += WeeklyScheduleEntity(
                    id = o.getString("id"),
                    planId = o.getLong("planId"),
                    dayOfWeek = o.getInt("dayOfWeek"),
                    routineId = o.optNullableLong("routineId")
                )
            }
        }

        val workoutSessions = mutableListOf<WorkoutSessionEntity>()
        root.optJSONArray("workoutSessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                workoutSessions += WorkoutSessionEntity(
                    id = o.optLong("id", 0),
                    routineId = o.optNullableLong("routineId"),
                    routineName = o.getString("routineName"),
                    dateIso = o.getString("dateIso"),
                    startTimeMillis = o.getLong("startTimeMillis"),
                    endTimeMillis = o.optNullableLong("endTimeMillis"),
                    durationSeconds = o.optLong("durationSeconds", 0),
                    status = o.optString("status", "COMPLETED"),
                    totalSetsCompleted = o.optInt("totalSetsCompleted", 0).coerceAtLeast(0),
                    totalVolumeKg = o.optFiniteDouble("totalVolumeKg", 0.0, 0.0, 10_000_000.0),
                    notes = o.optString("notes", "")
                )
            }
        }

        val sessionExercises = mutableListOf<SessionExerciseEntity>()
        root.optJSONArray("sessionExercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                sessionExercises += SessionExerciseEntity(
                    id = o.optLong("id", 0),
                    sessionId = o.getLong("sessionId"),
                    exerciseId = o.getLong("exerciseId"),
                    exerciseName = o.getString("exerciseName"),
                    muscleGroup = o.getString("muscleGroup"),
                    isBodyweight = o.optBoolean("isBodyweight", false),
                    orderIndex = o.optInt("orderIndex", i),
                    restSeconds = o.optInt("restSeconds", 90),
                    isSkipped = o.optBoolean("isSkipped", false),
                    notes = o.optString("notes", ""),
                    supersetGroupId = o.optNullableString("supersetGroupId")
                )
            }
        }

        val sets = mutableListOf<WorkoutSetEntity>()
        root.optJSONArray("workoutSets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                sets += WorkoutSetEntity(
                    id = o.optLong("id", 0),
                    sessionExerciseId = o.getLong("sessionExerciseId"),
                    setNumber = o.optInt("setNumber", 1).coerceAtLeast(1),
                    targetReps = o.optInt("targetReps", 10).coerceIn(0, 999),
                    actualReps = o.optInt("actualReps", 10).coerceIn(0, 999),
                    weightKg = o.optNullableDouble("weightKg")?.takeIf { it >= 0.0 }?.coerceAtMost(2000.0),
                    isCompleted = o.optBoolean("isCompleted", false),
                    completedAtMillis = o.optNullableLong("completedAtMillis"),
                    setType = o.optString("setType", SetType.WORKING.name),
                    rpe = o.optNullableDouble("rpe")?.coerceIn(6.0, 10.0)
                )
            }
        }
        // All workoutSets parsed above; inserted atomically below

        val foods = mutableListOf<FoodItemEntity>()
        root.optJSONArray("foods")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                foods += FoodItemEntity(
                    id = o.optLong("id", 0),
                    name = o.getString("name"),
                    category = o.optString("category", "MEAL"),
                    servingLabel = o.optString("servingLabel", "100 g"),
                    calories = o.optInt("calories", 0).coerceAtLeast(0),
                    proteinG = o.optFiniteDouble("proteinG", 0.0, 0.0, 1000.0),
                    carbsG = o.optFiniteDouble("carbsG", 0.0, 0.0, 2000.0),
                    fatG = o.optFiniteDouble("fatG", 0.0, 0.0, 1000.0),
                    isCustom = o.optBoolean("isCustom", false),
                    isFavorite = o.optBoolean("isFavorite", false),
                    lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
                    usageCount = o.optInt("usageCount", 0)
                )
            }
        }
        val mealLogs = mutableListOf<MealLogEntity>()
        root.optJSONArray("mealLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                mealLogs += MealLogEntity(
                    id = o.optLong("id", 0),
                    dateIso = o.getString("dateIso"),
                    mealType = o.getString("mealType"),
                    foodName = o.getString("foodName"),
                    servingLabel = o.optString("servingLabel", "1 serving"),
                    quantity = o.optFiniteDouble("quantity", 1.0, 0.01, 100.0),
                    calories = o.optInt("calories", 0).coerceAtLeast(0),
                    proteinG = o.optFiniteDouble("proteinG", 0.0, 0.0, 1000.0),
                    carbsG = o.optFiniteDouble("carbsG", 0.0, 0.0, 2000.0),
                    fatG = o.optFiniteDouble("fatG", 0.0, 0.0, 1000.0),
                    loggedAtMillis = o.optLong("loggedAtMillis", System.currentTimeMillis())
                )
            }
        }
        val savedMeals = mutableListOf<SavedMealEntity>()
        root.optJSONArray("savedMeals")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                savedMeals += SavedMealEntity(
                    id = o.optLong("id", 0),
                    name = o.getString("name"),
                    mealType = o.optString("mealType", "LUNCH"),
                    description = o.optString("description", ""),
                    totalCalories = o.optInt("totalCalories", 0).coerceAtLeast(0),
                    totalProteinG = o.optFiniteDouble("totalProteinG", 0.0, 0.0, 2000.0),
                    totalCarbsG = o.optFiniteDouble("totalCarbsG", 0.0, 0.0, 4000.0),
                    totalFatG = o.optFiniteDouble("totalFatG", 0.0, 0.0, 2000.0),
                    ingredientsSummary = o.optString("ingredientsSummary", ""),
                    isFavorite = o.optBoolean("isFavorite", true),
                    lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
                    usageCount = o.optInt("usageCount", 0)
                )
            }
        }
        val dietDays = mutableListOf<DietPlanDayEntity>()
        root.optJSONArray("dietPlanDays")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dietDays += DietPlanDayEntity(
                    id = o.getString("id"),
                    dayOfWeek = o.getInt("dayOfWeek").coerceIn(1, 7),
                    mealType = o.getString("mealType"),
                    mealTitle = o.getString("mealTitle"),
                    ingredientsSummary = o.optString("ingredientsSummary", ""),
                    calories = o.optInt("calories", 0).coerceAtLeast(0),
                    proteinG = o.optDouble("proteinG", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    carbsG = o.optDouble("carbsG", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    fatG = o.optDouble("fatG", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                )
            }
        }
        val waterLogs = mutableListOf<WaterLogEntity>()
        root.optJSONArray("waterLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                waterLogs += WaterLogEntity(
                    id = o.optLong("id", 0),
                    dateIso = o.getString("dateIso"),
                    amountMl = o.optInt("amountMl", 250).coerceIn(1, 20000),
                    timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis())
                )
            }
        }
        val bodyEntries = mutableListOf<BodyProgressEntity>()
        root.optJSONArray("bodyProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                bodyEntries += BodyProgressEntity(
                    id = o.optLong("id", 0),
                    dateIso = o.getString("dateIso"),
                    weightKg = o.optNullableDouble("weightKg"),
                    bodyFatPct = o.optNullableDouble("bodyFatPct"),
                    chestCm = o.optNullableDouble("chestCm"),
                    waistCm = o.optNullableDouble("waistCm"),
                    armCm = o.optNullableDouble("armCm"),
                    legCm = o.optNullableDouble("legCm"),
                    notes = o.optString("notes", ""),
                    photoPath = null,
                    recordedAtMillis = o.optLong("recordedAtMillis", System.currentTimeMillis())
                )
            }
        }
        // Apply replacement atomically so a corrupt backup never leaves partial or wiped data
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

            parsedProfile?.let { db.userProfileDao().upsert(it) }
            if (exercises.isNotEmpty()) db.exerciseDao().insertAll(exercises)
            trainingPlans.forEach { db.workoutPlanDao().insertPlan(it) }
            workoutRoutines.forEach { db.workoutPlanDao().insertRoutine(it) }
            if (routineExercises.isNotEmpty()) db.workoutPlanDao().insertRoutineExercises(routineExercises)
            if (schedules.isNotEmpty()) db.workoutPlanDao().upsertSchedules(schedules)
            workoutSessions.forEach { db.workoutSessionDao().insertSession(it) }
            sessionExercises.forEach { db.workoutSessionDao().insertSessionExercise(it) }
            if (sets.isNotEmpty()) db.workoutSessionDao().insertSets(sets)
            if (foods.isNotEmpty()) db.nutritionDao().insertFoods(foods)
            if (mealLogs.isNotEmpty()) db.nutritionDao().insertMealLogs(mealLogs)
            if (savedMeals.isNotEmpty()) db.nutritionDao().insertSavedMeals(savedMeals)
            if (dietDays.isNotEmpty()) db.nutritionDao().upsertDietPlanDays(dietDays)
            if (waterLogs.isNotEmpty()) db.nutritionDao().insertWaterLogs(waterLogs)
            if (bodyEntries.isNotEmpty()) db.bodyProgressDao().insertAll(bodyEntries)
        }

        deleteAllLocalPhotos()
    }

    suspend fun copyPickedPhotoToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        val photosDir = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val dest = File(photosDir, "progress_${UUID.randomUUID()}.jpg")
        runCatching {
            val maxDim = 1600
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW > 0 && srcH > 0) {
                var sampleSize = 1
                while ((srcW / sampleSize) > maxDim * 2 || (srcH / sampleSize) > maxDim * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                }
                if (decoded != null) {
                    val scale = minOf(1f, maxDim.toFloat() / maxOf(decoded.width, decoded.height).toFloat())
                    val finalBmp = if (scale < 0.99f) {
                        val scaled = Bitmap.createScaledBitmap(
                            decoded,
                            (decoded.width * scale).toInt().coerceAtLeast(1),
                            (decoded.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                        if (scaled !== decoded) decoded.recycle()
                        scaled
                    } else {
                        decoded
                    }
                    try {
                        dest.outputStream().use { out ->
                            finalBmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        }
                    } finally {
                        finalBmp.recycle()
                    }
                    return@runCatching dest.absolutePath
                }
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var copied = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        copied += read
                        require(copied <= 12L * 1024L * 1024L) { "Selected image exceeds 12 MB limit." }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@runCatching null
            dest.absolutePath
        }.onFailure {
            runCatching { dest.delete() }
        }.getOrNull()
    }

    suspend fun deleteLocalPhotoIfUnused(photoPath: String?) = withContext(Dispatchers.IO) {
        if (photoPath.isNullOrBlank()) return@withContext
        runCatching {
            val photosDir = File(context.filesDir, "progress_photos").canonicalFile
            val target = File(photoPath).canonicalFile
            if (!target.path.startsWith(photosDir.path + File.separator)) return@withContext
            val stillReferenced = db.bodyProgressDao().getAllOnce().any { it.photoPath == photoPath }
            if (!stillReferenced && target.exists()) {
                target.delete()
            }
        }
    }

    suspend fun deleteAllLocalPhotos(): Unit = withContext(Dispatchers.IO) {
        runCatching {
            val photosDir = File(context.filesDir, "progress_photos")
            if (photosDir.exists()) {
                photosDir.deleteRecursively()
            }
        }
        Unit
    }

    private fun JSONObject.optFiniteDouble(
        key: String,
        default: Double,
        min: Double = -1e9,
        max: Double = 1e9
    ): Double {
        if (!has(key) || isNull(key)) return default
        val v = optDouble(key, Double.NaN)
        return if (!v.isFinite()) default else v.coerceIn(min, max)
    }

    private fun JSONObject.optNullableDouble(key: String): Double? {
        if (!has(key) || isNull(key)) return null
        val v = optDouble(key, Double.NaN)
        return if (!v.isFinite()) null else v
    }

    private fun JSONObject.optNullableLong(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        return when (val raw = opt(key)) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> null
        }
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).takeIf { it.isNotBlank() }
    }
}
