package com.example.core.backup

import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.SetType
import com.example.core.model.TrackingMode
import org.json.JSONArray
import org.json.JSONObject

/** Parses athlete profile and training tables strictly in memory prior to DB writes. */
internal object JsonBackupWorkoutParser {

    fun parseProfile(root: JSONObject): UserProfileEntity? = root.optJSONObject("profile")?.let { p ->
        UserProfileEntity(
            id = 1,
            name = p.optString("name", "Athlete"),
            age = p.optInt("age", 28),
            isMale = p.optBoolean("isMale", true),
            heightCm = p.optDouble("heightCm", 178.0),
            currentWeightKg = p.optDouble("currentWeightKg", 76.0),
            goal = p.optString("goal", "BUILD_MUSCLE"),
            activityLevel = p.optString("activityLevel", "MODERATE"),
            unitSystem = p.optString("unitSystem", "METRIC"),
            themeMode = p.optString("themeMode", "DARK"),
            restTimerVibrate = p.optBoolean("restTimerVibrate", true),
            restTimerSound = p.optBoolean("restTimerSound", true),
            workoutRemindersEnabled = p.optBoolean("workoutRemindersEnabled", false),
            defaultRestSeconds = p.optInt("defaultRestSeconds", 90),
            dailyCalorieTarget = p.optInt("dailyCalorieTarget", 2400),
            proteinTargetG = p.optInt("proteinTargetG", 160),
            carbsTargetG = p.optInt("carbsTargetG", 260),
            fatTargetG = p.optInt("fatTargetG", 75),
            waterTargetMl = p.optInt("waterTargetMl", 2800),
            hasCompletedOnboarding = p.optBoolean("hasCompletedOnboarding", true),
            experienceLevel = p.optString("experienceLevel", ExperienceLevel.INTERMEDIATE.name),
            equipmentAccess = p.optString("equipmentAccess", EquipmentAccess.FULL_GYM.name)
        )
    }

    fun parseExercises(root: JSONObject): List<ExerciseEntity> = mapArray(root, "exercises") { o ->
        val isBw = o.optBoolean("isBodyweight", false)
        val storedMode = o.optNullableString("trackingMode")
        val resolvedMode = if (storedMode != null) {
            TrackingMode.fromStored(storedMode).name
        } else if (isBw) {
            TrackingMode.BODYWEIGHT_REPS.name
        } else {
            TrackingMode.WEIGHT_REPS.name
        }
        ExerciseEntity(
            id = o.optLong("id", 0),
            name = o.getString("name"),
            muscleGroup = o.getString("muscleGroup"),
            equipment = o.getString("equipment"),
            instructions = o.optString("instructions", ""),
            defaultSets = o.optInt("defaultSets", 3),
            defaultReps = o.optInt("defaultReps", 10),
            defaultWeightKg = o.optNullableDouble("defaultWeightKg"),
            defaultRestSeconds = o.optInt("defaultRestSeconds", 90),
            isBodyweight = isBw,
            isFavorite = o.optBoolean("isFavorite", false),
            isCustom = o.optBoolean("isCustom", false),
            notes = o.optString("notes", ""),
            lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
            usageCount = o.optInt("usageCount", 0),
            trackingMode = resolvedMode
        )
    }

    fun parsePlans(root: JSONObject): List<TrainingPlanEntity> = mapArray(root, "trainingPlans") { o ->
        TrainingPlanEntity(
            id = o.optLong("id", 0),
            name = o.getString("name"),
            description = o.optString("description", ""),
            isActive = o.optBoolean("isActive", false),
            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
        )
    }

    fun parseRoutines(root: JSONObject): List<WorkoutRoutineEntity> = mapArray(root, "workoutRoutines") { o ->
        WorkoutRoutineEntity(
            id = o.optLong("id", 0),
            planId = o.getLong("planId"),
            name = o.getString("name"),
            focusTag = o.optString("focusTag", "Strength"),
            notes = o.optString("notes", ""),
            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
        )
    }

    fun parseRoutineExercises(root: JSONObject): List<RoutineExerciseEntity> =
        mapArrayIndexed(root, "routineExercises") { idx, o ->
            RoutineExerciseEntity(
                id = o.optLong("id", 0),
                routineId = o.getLong("routineId"),
                exerciseId = o.getLong("exerciseId"),
                orderIndex = o.optInt("orderIndex", idx),
                targetSets = o.optInt("targetSets", 3),
                targetReps = o.optInt("targetReps", 10),
                targetWeightKg = o.optNullableDouble("targetWeightKg"),
                restSeconds = o.optInt("restSeconds", 90),
                notes = o.optString("notes", ""),
                supersetGroupId = o.optNullableString("supersetGroupId")
            )
        }

    fun parseSchedules(root: JSONObject): List<WeeklyScheduleEntity> = mapArray(root, "weeklySchedules") { o ->
        WeeklyScheduleEntity(
            id = o.getString("id"),
            planId = o.getLong("planId"),
            dayOfWeek = o.getInt("dayOfWeek"),
            routineId = o.optNullableLong("routineId")
        )
    }

    fun parseSessions(root: JSONObject): List<WorkoutSessionEntity> = mapArray(root, "workoutSessions") { o ->
        WorkoutSessionEntity(
            id = o.optLong("id", 0),
            routineId = o.optNullableLong("routineId"),
            routineName = o.getString("routineName"),
            dateIso = o.getString("dateIso"),
            startTimeMillis = o.getLong("startTimeMillis"),
            endTimeMillis = o.optNullableLong("endTimeMillis"),
            durationSeconds = o.optLong("durationSeconds", 0),
            status = o.optString("status", "COMPLETED"),
            totalSetsCompleted = o.optInt("totalSetsCompleted", 0),
            totalVolumeKg = o.optDouble("totalVolumeKg", 0.0),
            notes = o.optString("notes", ""),
            pausedAtEpochMs = o.optNullableLong("pausedAtEpochMs"),
            accumulatedPausedSeconds = o.optLong("accumulatedPausedSeconds", 0L)
        )
    }

    fun parseSessionExercises(root: JSONObject): List<SessionExerciseEntity> =
        mapArrayIndexed(root, "sessionExercises") { idx, o ->
            SessionExerciseEntity(
                id = o.optLong("id", 0),
                sessionId = o.getLong("sessionId"),
                exerciseId = o.getLong("exerciseId"),
                exerciseName = o.getString("exerciseName"),
                muscleGroup = o.getString("muscleGroup"),
                isBodyweight = o.optBoolean("isBodyweight", false),
                orderIndex = o.optInt("orderIndex", idx),
                restSeconds = o.optInt("restSeconds", 90),
                isSkipped = o.optBoolean("isSkipped", false),
                notes = o.optString("notes", ""),
                supersetGroupId = o.optNullableString("supersetGroupId")
            )
        }

    fun parseSets(root: JSONObject): List<WorkoutSetEntity> = mapArray(root, "workoutSets") { o ->
        WorkoutSetEntity(
            id = o.optLong("id", 0),
            sessionExerciseId = o.getLong("sessionExerciseId"),
            setNumber = o.optInt("setNumber", 1),
            targetReps = o.optInt("targetReps", 10),
            actualReps = o.optInt("actualReps", 10),
            weightKg = o.optNullableDouble("weightKg"),
            isCompleted = o.optBoolean("isCompleted", false),
            completedAtMillis = o.optNullableLong("completedAtMillis"),
            setType = SetType.fromStored(o.optString("setType", SetType.WORKING.name)).name,
            durationSeconds = o.optNullableInt("durationSeconds"),
            rpe = o.optNullableDouble("rpe")?.toFloat()
        )
    }
}

internal inline fun <T> mapArray(root: JSONObject, key: String, mapper: (JSONObject) -> T): List<T> =
    mapArrayIndexed(root, key) { _, o -> mapper(o) }

internal inline fun <T> mapArrayIndexed(
    root: JSONObject,
    key: String,
    mapper: (Int, JSONObject) -> T
): List<T> {
    if (!root.has(key) || root.isNull(key)) return emptyList()
    val arr: JSONArray = root.getJSONArray(key)
    val list = ArrayList<T>(arr.length())
    for (i in 0 until arr.length()) {
        list += mapper(i, arr.getJSONObject(i))
    }
    return list
}

internal fun JSONObject.optNullableDouble(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    val v = optDouble(key, Double.NaN)
    return if (v.isNaN()) null else v
}

internal fun JSONObject.optNullableLong(key: String): Long? =
    if (!has(key) || isNull(key)) null else getLong(key)

internal fun JSONObject.optNullableInt(key: String): Int? =
    if (!has(key) || isNull(key)) null else getInt(key)

internal fun JSONObject.optNullableString(key: String): String? =
    if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
