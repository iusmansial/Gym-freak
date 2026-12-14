package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.BodyProgressEntity
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.KinetiqDatabase
import com.example.data.local.MealLogEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.MealType
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class RoutineExerciseInput(
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Double?,
    val restSeconds: Int,
    val notes: String = "",
    val supersetGroupId: String? = null
)

data class MacroEstimate(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)

class FitnessRepository(private val db: KinetiqDatabase) {

    private val profileDao = db.userProfileDao()
    private val exerciseDao = db.exerciseDao()
    private val planDao = db.workoutPlanDao()
    private val sessionDao = db.workoutSessionDao()
    private val nutritionDao = db.nutritionDao()
    private val progressDao = db.bodyProgressDao()
    private val seedMutex = Mutex()
    private val sessionMutex = Mutex()

    val rawProfileFlow: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val profileFlow: Flow<UserProfileEntity> = rawProfileFlow.map { it ?: UserProfileEntity() }
    val exercisesFlow: Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    val plansFlow: Flow<List<TrainingPlanEntity>> = planDao.observePlans()
    val routinesFlow: Flow<List<WorkoutRoutineEntity>> = planDao.observeAllRoutines()
    val routineExercisesFlow: Flow<List<RoutineExerciseEntity>> = planDao.observeAllRoutineExercises()
    val schedulesFlow: Flow<List<WeeklyScheduleEntity>> = planDao.observeAllSchedules()

    val activeSessionFlow: Flow<WorkoutSessionEntity?> = sessionDao.observeActiveSession()
    val completedSessionsFlow: Flow<List<WorkoutSessionEntity>> = sessionDao.observeCompletedSessions()
    val allSessionExercisesFlow: Flow<List<SessionExerciseEntity>> = sessionDao.observeAllSessionExercises()
    val allWorkoutSetsFlow: Flow<List<WorkoutSetEntity>> = sessionDao.observeAllSets()

    val foodsFlow: Flow<List<FoodItemEntity>> = nutritionDao.observeFoods()
    val mealLogsFlow: Flow<List<MealLogEntity>> = nutritionDao.observeAllMealLogs()
    val savedMealsFlow: Flow<List<SavedMealEntity>> = nutritionDao.observeSavedMeals()
    val dietPlanDaysFlow: Flow<List<DietPlanDayEntity>> = nutritionDao.observeDietPlanDays()
    val waterLogsFlow: Flow<List<WaterLogEntity>> = nutritionDao.observeAllWaterLogs()
    val bodyProgressFlow: Flow<List<BodyProgressEntity>> = progressDao.observeAll()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            ensureSeededInternal()
        }
    }

    private suspend fun ensureSeededInternal() = db.withTransaction {
        val existingProfile = profileDao.getProfileOnce()
        val existingExercises = exerciseDao.getAllOnce()
        val starterExercises = SeedData.starterExercises()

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

        if (existingProfile != null &&
            existingExercises.isNotEmpty() &&
            planDao.getPlansOnce().isNotEmpty() &&
            nutritionDao.getFoodsOnce().isNotEmpty()
        ) {
            return@withTransaction
        }

        if (existingProfile == null) {
            profileDao.upsert(UserProfileEntity(hasCompletedOnboarding = false))
        }

        fun exId(name: String): Long? = exercises.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id

        if (planDao.getPlansOnce().isEmpty()) {
            // Plan 1: Athletic 5-Day Split (Active)
            val plan1Id = planDao.insertPlan(
                TrainingPlanEntity(
                    name = "Athletic PPL + Upper",
                    description = "Balanced hypertrophy & strength schedule with dedicated conditioning and recovery.",
                    isActive = true
                )
            )

            val pushId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan1Id, name = "Push Day", focusTag = "Chest • Shoulders • Triceps")
            )
            val pullId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan1Id, name = "Pull Day", focusTag = "Back • Biceps • Rear Delts")
            )
            val legsId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan1Id, name = "Legs & Power", focusTag = "Quads • Hamstrings • Glutes")
            )
            val upperId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan1Id, name = "Upper Body", focusTag = "Compound Strength")
            )
            val cardioId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan1Id, name = "Cardio & Core", focusTag = "Conditioning • Stability")
            )

            suspend fun attach(routineId: Long, specs: List<Triple<String, Pair<Int, Int>, Double?>>) {
                val list = specs.mapIndexedNotNull { idx, (name, sr, wt) ->
                    val id = exId(name) ?: return@mapIndexedNotNull null
                    val ex = exercises.first { it.id == id }
                    RoutineExerciseEntity(
                        routineId = routineId,
                        exerciseId = id,
                        orderIndex = idx,
                        targetSets = sr.first,
                        targetReps = sr.second,
                        targetWeightKg = if (ex.isBodyweight) null else wt,
                        restSeconds = ex.defaultRestSeconds
                    )
                }
                planDao.insertRoutineExercises(list)
            }

            attach(
                pushId,
                listOf(
                    Triple("Barbell Bench Press", 3 to 12, 60.0),
                    Triple("Incline Dumbbell Press", 3 to 10, 22.0),
                    Triple("Overhead Shoulder Press", 3 to 12, 18.0),
                    Triple("Dumbbell Lateral Raises", 3 to 15, 8.0),
                    Triple("Triceps Rope Pushdown", 3 to 12, 20.0)
                )
            )
            attach(
                pullId,
                listOf(
                    Triple("Pull-Ups", 3 to 8, null),
                    Triple("Barbell Bent-Over Row", 3 to 10, 55.0),
                    Triple("Seated Cable Row", 3 to 12, 45.0),
                    Triple("Face Pulls", 3 to 15, 15.0),
                    Triple("EZ-Bar Bicep Curl", 3 to 12, 25.0)
                )
            )
            attach(
                legsId,
                listOf(
                    Triple("Barbell Back Squat", 4 to 8, 80.0),
                    Triple("Romanian Deadlift", 3 to 10, 70.0),
                    Triple("Bulgarian Split Squat", 3 to 10, 16.0),
                    Triple("Lying Leg Curl", 3 to 12, 35.0),
                    Triple("Standing Calf Raises", 4 to 15, 50.0)
                )
            )
            attach(
                upperId,
                listOf(
                    Triple("Barbell Overhead Press", 3 to 8, 40.0),
                    Triple("Lat Pulldown", 3 to 12, 45.0),
                    Triple("Push-Ups", 3 to 20, null),
                    Triple("Single-Arm Dumbbell Row", 3 to 10, 24.0),
                    Triple("Hammer Curls", 3 to 12, 14.0)
                )
            )
            attach(
                cardioId,
                listOf(
                    Triple("Zone 2 Treadmill Run (min)", 1 to 30, null),
                    Triple("Hanging Leg Raises", 3 to 12, null),
                    Triple("Forearm Plank (Seconds)", 3 to 60, null),
                    Triple("Cable Woodchoppers", 3 to 12, 15.0)
                )
            )

            planDao.upsertSchedules(
                listOf(
                    WeeklyScheduleEntity("${plan1Id}_1", plan1Id, 1, pushId),
                    WeeklyScheduleEntity("${plan1Id}_2", plan1Id, 2, pullId),
                    WeeklyScheduleEntity("${plan1Id}_3", plan1Id, 3, legsId),
                    WeeklyScheduleEntity("${plan1Id}_4", plan1Id, 4, null),
                    WeeklyScheduleEntity("${plan1Id}_5", plan1Id, 5, upperId),
                    WeeklyScheduleEntity("${plan1Id}_6", plan1Id, 6, cardioId),
                    WeeklyScheduleEntity("${plan1Id}_7", plan1Id, 7, null)
                )
            )

            // Plan 2: 3-Day Full Body Foundation
            val plan2Id = planDao.insertPlan(
                TrainingPlanEntity(
                    name = "Full Body 3-Day",
                    description = "Efficient 3x/week compound strength template for busy schedules.",
                    isActive = false
                )
            )
            val fbAId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan2Id, name = "Full Body A", focusTag = "Squat • Press • Row")
            )
            val fbBId = planDao.insertRoutine(
                WorkoutRoutineEntity(planId = plan2Id, name = "Full Body B", focusTag = "Deadlift • Overhead • Pull")
            )
            attach(
                fbAId,
                listOf(
                    Triple("Barbell Back Squat", 3 to 8, 75.0),
                    Triple("Barbell Bench Press", 3 to 10, 60.0),
                    Triple("Barbell Bent-Over Row", 3 to 10, 55.0),
                    Triple("Forearm Plank (Seconds)", 3 to 60, null)
                )
            )
            attach(
                fbBId,
                listOf(
                    Triple("Conventional Barbell Deadlift", 3 to 5, 100.0),
                    Triple("Barbell Overhead Press", 3 to 8, 40.0),
                    Triple("Pull-Ups", 3 to 8, null),
                    Triple("Walking Lunges", 3 to 12, 14.0)
                )
            )
            planDao.upsertSchedules(
                listOf(
                    WeeklyScheduleEntity("${plan2Id}_1", plan2Id, 1, fbAId),
                    WeeklyScheduleEntity("${plan2Id}_2", plan2Id, 2, null),
                    WeeklyScheduleEntity("${plan2Id}_3", plan2Id, 3, fbBId),
                    WeeklyScheduleEntity("${plan2Id}_4", plan2Id, 4, null),
                    WeeklyScheduleEntity("${plan2Id}_5", plan2Id, 5, fbAId),
                    WeeklyScheduleEntity("${plan2Id}_6", plan2Id, 6, null),
                    WeeklyScheduleEntity("${plan2Id}_7", plan2Id, 7, null)
                )
            )
        }

        if (nutritionDao.getFoodsOnce().isEmpty()) {
            nutritionDao.insertFoods(SeedData.starterFoods())
        }
        if (nutritionDao.getSavedMealsOnce().isEmpty()) {
            nutritionDao.insertSavedMeals(SeedData.starterSavedMeals())
        }
        if (nutritionDao.getDietPlanDaysOnce().isEmpty()) {
            nutritionDao.upsertDietPlanDays(SeedData.starterDietPlan())
        }
    }

    // --- Profile & Settings ---
    suspend fun updateProfile(profile: UserProfileEntity) = profileDao.upsert(profile)

    suspend fun setThemeMode(mode: ThemeMode) = profileDao.updateThemeMode(mode.name)

    suspend fun setUnitSystem(unitSystem: UnitSystem) = profileDao.updateUnitSystem(unitSystem.name)

    suspend fun setHasCompletedOnboarding(completed: Boolean) =
        profileDao.updateHasCompletedOnboarding(completed)

    fun calculateRecommendedTargets(
        age: Int,
        isMale: Boolean,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): MacroEstimate = Companion.calculateRecommendedTargets(
        age = age,
        isMale = isMale,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = activityLevel,
        goal = goal
    )

    // --- Training Plans, Routines & Weekly Schedule ---
    suspend fun createTrainingPlan(name: String, description: String, activate: Boolean): Long {
        val id = planDao.insertPlan(
            TrainingPlanEntity(name = name.trim(), description = description.trim(), isActive = activate)
        )
        if (activate) {
            planDao.setActivePlan(id)
        }
        planDao.upsertSchedules((1..7).map { day ->
            WeeklyScheduleEntity("${id}_$day", id, day, null)
        })
        return id
    }

    suspend fun setActivePlan(planId: Long) = planDao.setActivePlan(planId)

    suspend fun deleteTrainingPlan(planId: Long): Boolean = db.withTransaction {
        val plans = planDao.getPlansOnce()
        if (plans.size <= 1) return@withTransaction false
        val target = plans.firstOrNull { it.id == planId } ?: return@withTransaction false
        val wasActive = target.isActive
        planDao.deletePlan(planId)
        if (wasActive) {
            val next = planDao.getPlansOnce().firstOrNull()
            if (next != null) planDao.setActivePlan(next.id)
        }
        true
    }

    suspend fun saveRoutine(
        routineId: Long?,
        planId: Long,
        name: String,
        focusTag: String,
        notes: String,
        exercises: List<RoutineExerciseInput>
    ): Long = db.withTransaction {
        val existing = if (routineId != null && routineId != 0L) {
            planDao.getRoutineById(routineId)
        } else {
            null
        }
        val finalRoutineId = if (existing == null) {
            planDao.insertRoutine(
                WorkoutRoutineEntity(
                    planId = planId,
                    name = name.trim(),
                    focusTag = focusTag.trim().ifEmpty { "Strength" },
                    notes = notes.trim()
                )
            )
        } else {
            planDao.updateRoutine(
                WorkoutRoutineEntity(
                    id = existing.id,
                    planId = existing.planId,
                    name = name.trim(),
                    focusTag = focusTag.trim().ifEmpty { "Strength" },
                    notes = notes.trim(),
                    createdAtMillis = existing.createdAtMillis
                )
            )
            planDao.deleteExercisesForRoutine(existing.id)
            existing.id
        }

        val normalizedGroups = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(
            exercises.map { it.supersetGroupId }
        )
        val items = exercises.mapIndexed { index, input ->
            RoutineExerciseEntity(
                routineId = finalRoutineId,
                exerciseId = input.exerciseId,
                orderIndex = index,
                targetSets = input.targetSets.coerceIn(1, 20),
                targetReps = input.targetReps.coerceIn(1, 500),
                targetWeightKg = input.targetWeightKg?.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(2000.0),
                restSeconds = input.restSeconds.coerceIn(0, 600),
                notes = input.notes.trim(),
                supersetGroupId = normalizedGroups[index]
            )
        }
        planDao.insertRoutineExercises(items)
        val usedIds = exercises.map { it.exerciseId }.distinct()
        if (usedIds.isNotEmpty()) {
            exerciseDao.recordUsage(usedIds, System.currentTimeMillis())
        }
        finalRoutineId
    }

    suspend fun renameRoutine(routineId: Long, newName: String) {
        val existing = planDao.getRoutineById(routineId) ?: return
        planDao.updateRoutine(existing.copy(name = newName.trim()))
    }

    suspend fun duplicateRoutine(routineId: Long): Long? {
        val existing = planDao.getRoutineById(routineId) ?: return null
        val items = planDao.getRoutineExercisesOnce(routineId)
        val copyId = planDao.insertRoutine(
            existing.copy(
                id = 0,
                name = "${existing.name} (Copy)",
                createdAtMillis = System.currentTimeMillis()
            )
        )
        planDao.insertRoutineExercises(
            items.map { it.copy(id = 0, routineId = copyId) }
        )
        return copyId
    }

    suspend fun deleteRoutine(routineId: Long) = planDao.deleteRoutine(routineId)

    suspend fun assignRoutineToDay(planId: Long, dayOfWeek: Int, routineId: Long?) {
        planDao.upsertSchedule(
            WeeklyScheduleEntity(
                id = "${planId}_$dayOfWeek",
                planId = planId,
                dayOfWeek = dayOfWeek,
                routineId = routineId
            )
        )
    }

    // --- Exercise Library ---
    suspend fun toggleExerciseFavorite(id: Long, isFavorite: Boolean) = exerciseDao.setFavorite(id, isFavorite)

    suspend fun saveCustomExercise(exercise: ExerciseEntity): Long = exerciseDao.insert(exercise)

    suspend fun saveCustomExerciseAndReturn(exercise: ExerciseEntity): Long = exerciseDao.insert(exercise)

    suspend fun updateExercise(exercise: ExerciseEntity) = exerciseDao.update(exercise)

    suspend fun deleteCustomExercise(id: Long) = db.withTransaction {
        val affectedRoutineIds = planDao.getAllRoutineExercisesOnce()
            .filter { it.exerciseId == id }
            .map { it.routineId }
            .distinct()
        exerciseDao.deleteById(id)
        affectedRoutineIds.forEach { routineId ->
            val remaining = planDao.getRoutineExercisesOnce(routineId).sortedBy { it.orderIndex }
            val normalized = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(
                remaining.map { it.supersetGroupId }
            )
            val reindexed = remaining.mapIndexed { idx, item ->
                item.copy(orderIndex = idx, supersetGroupId = normalized[idx])
            }
            if (reindexed != remaining) {
                planDao.deleteExercisesForRoutine(routineId)
                if (reindexed.isNotEmpty()) {
                    planDao.insertRoutineExercises(reindexed)
                }
            }
        }
    }

    // --- Live Workout Session Engine ---
    suspend fun startWorkoutFromRoutine(routineId: Long): Long? = sessionMutex.withLock {
        db.withTransaction {
            val existingActive = sessionDao.getActiveSessionOnce()
            if (existingActive != null) return@withTransaction existingActive.id

            val routine = planDao.getRoutineById(routineId) ?: return@withTransaction null
            val routineExercises = planDao.getRoutineExercisesOnce(routineId)
            val allExercises = exerciseDao.getAllOnce().associateBy { it.id }

            val sessionId = sessionDao.insertSession(
                WorkoutSessionEntity(
                    routineId = routine.id,
                    routineName = routine.name,
                    dateIso = todayIso(),
                    startTimeMillis = System.currentTimeMillis(),
                    status = SessionStatus.ACTIVE.name
                )
            )

            val usedExerciseIds = mutableListOf<Long>()
            val validRoutineExercises = routineExercises.mapNotNull { re ->
                val ex = allExercises[re.exerciseId] ?: return@mapNotNull null
                re to ex
            }
            val normalizedGroups = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(
                validRoutineExercises.map { it.first.supersetGroupId }
            )
            validRoutineExercises.forEachIndexed { idx, (re, ex) ->
                usedExerciseIds += ex.id
                val seId = sessionDao.insertSessionExercise(
                    SessionExerciseEntity(
                        sessionId = sessionId,
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        isBodyweight = ex.isBodyweight,
                        orderIndex = idx,
                        restSeconds = re.restSeconds,
                        notes = re.notes,
                        supersetGroupId = normalizedGroups[idx]
                    )
                )
                val sets = (1..re.targetSets.coerceAtLeast(1)).map { setNum ->
                    WorkoutSetEntity(
                        sessionExerciseId = seId,
                        setNumber = setNum,
                        targetReps = re.targetReps,
                        actualReps = re.targetReps,
                        weightKg = if (ex.isBodyweight) null else (re.targetWeightKg ?: ex.defaultWeightKg)
                    )
                }
                sessionDao.insertSets(sets)
            }
            if (usedExerciseIds.isNotEmpty()) {
                exerciseDao.recordUsage(usedExerciseIds.distinct(), System.currentTimeMillis())
            }
            sessionId
        }
    }

    suspend fun startQuickEmptyWorkout(title: String = "Quick Workout"): Long = sessionMutex.withLock {
        db.withTransaction {
            val existingActive = sessionDao.getActiveSessionOnce()
            if (existingActive != null) return@withTransaction existingActive.id
            sessionDao.insertSession(
                WorkoutSessionEntity(
                    routineId = null,
                    routineName = title,
                    dateIso = todayIso(),
                    startTimeMillis = System.currentTimeMillis(),
                    status = SessionStatus.ACTIVE.name
                )
            )
        }
    }

    suspend fun updateWorkoutSet(set: WorkoutSetEntity) {
        sessionDao.updateSet(set)
    }

    suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAtMillis: Long?) {
        sessionDao.updateSetCompletion(setId, isCompleted, completedAtMillis)
    }

    suspend fun updateSetValues(setId: Long, weightKg: Double?, actualReps: Int) {
        val safeWeight = weightKg?.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(2000.0)
        sessionDao.updateSetValues(setId, safeWeight, actualReps.coerceIn(0, 999))
    }

    suspend fun updateSetType(setId: Long, setType: SetType) {
        sessionDao.updateSetType(setId, setType.name)
    }

    suspend fun updateSetRpe(setId: Long, rpe: Double?) {
        sessionDao.updateSetRpe(setId, rpe?.takeIf { it.isFinite() }?.coerceIn(6.0, 10.0))
    }

    suspend fun addSetToSessionExercise(sessionExerciseId: Long, isBodyweight: Boolean) = db.withTransaction {
        val existing = sessionDao.getSetsForExerciseOnce(sessionExerciseId)
        val last = existing.lastOrNull()
        val nextNum = (last?.setNumber ?: 0) + 1
        sessionDao.insertSet(
            WorkoutSetEntity(
                sessionExerciseId = sessionExerciseId,
                setNumber = nextNum,
                targetReps = last?.targetReps ?: 10,
                actualReps = last?.actualReps ?: 10,
                weightKg = if (isBodyweight) null else last?.weightKg
            )
        )
    }

    suspend fun deleteWorkoutSet(setId: Long, sessionExerciseId: Long) = db.withTransaction {
        sessionDao.deleteSetById(setId)
        val remaining = sessionDao.getSetsForExerciseOnce(sessionExerciseId)
        remaining.forEachIndexed { idx, s ->
            if (s.setNumber != idx + 1) {
                sessionDao.updateSetNumber(s.id, idx + 1)
            }
        }
    }

    suspend fun addExerciseToActiveSession(sessionId: Long, exercise: ExerciseEntity) {
        addExercisesToActiveSession(sessionId, listOf(exercise))
    }

    suspend fun addExercisesToActiveSession(sessionId: Long, exercises: List<ExerciseEntity>) {
        if (exercises.isEmpty()) return
        db.withTransaction {
            val current = sessionDao.getSessionExercisesOnce(sessionId)
            var nextOrder = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
            exercises.forEach { exercise ->
                val seId = sessionDao.insertSessionExercise(
                    SessionExerciseEntity(
                        sessionId = sessionId,
                        exerciseId = exercise.id,
                        exerciseName = exercise.name,
                        muscleGroup = exercise.muscleGroup,
                        isBodyweight = exercise.isBodyweight,
                        orderIndex = nextOrder++,
                        restSeconds = exercise.defaultRestSeconds,
                        notes = exercise.notes
                    )
                )
                val sets = (1..exercise.defaultSets.coerceAtLeast(1)).map { setNum ->
                    WorkoutSetEntity(
                        sessionExerciseId = seId,
                        setNumber = setNum,
                        targetReps = exercise.defaultReps,
                        actualReps = exercise.defaultReps,
                        weightKg = if (exercise.isBodyweight) null else exercise.defaultWeightKg
                    )
                }
                sessionDao.insertSets(sets)
            }
            val usedIds = exercises.map { it.id }.filter { it > 0L }.distinct()
            if (usedIds.isNotEmpty()) {
                exerciseDao.recordUsage(usedIds, System.currentTimeMillis())
            }
        }
    }

    suspend fun replaceSessionExercise(sessionExercise: SessionExerciseEntity, replacement: ExerciseEntity) {
        sessionDao.updateSessionExercise(
            sessionExercise.copy(
                exerciseId = replacement.id,
                exerciseName = replacement.name,
                muscleGroup = replacement.muscleGroup,
                isBodyweight = replacement.isBodyweight,
                restSeconds = replacement.defaultRestSeconds,
                isSkipped = false
            )
        )
        val existingSets = sessionDao.getSetsForExerciseOnce(sessionExercise.id)
        existingSets.forEach { s ->
            sessionDao.updateSet(
                s.copy(
                    weightKg = if (replacement.isBodyweight) null else (replacement.defaultWeightKg ?: s.weightKg),
                    isCompleted = false,
                    completedAtMillis = null
                )
            )
        }
        if (replacement.id > 0L) {
            exerciseDao.recordUsage(listOf(replacement.id), System.currentTimeMillis())
        }
    }

    suspend fun toggleSkipSessionExercise(sessionExercise: SessionExerciseEntity) {
        sessionDao.updateSessionExercise(sessionExercise.copy(isSkipped = !sessionExercise.isSkipped))
    }

    suspend fun updateSessionExerciseNotes(sessionExercise: SessionExerciseEntity, notes: String) {
        sessionDao.updateSessionExercise(sessionExercise.copy(notes = notes))
    }

    suspend fun removeSessionExercise(sessionExerciseId: Long) {
        val all = sessionDao.getAllSessionExercisesOnce()
        val target = all.firstOrNull { it.id == sessionExerciseId }
        sessionDao.deleteSessionExercise(sessionExerciseId)
        if (target != null) {
            normalizeSessionSupersets(target.sessionId)
        }
    }

    suspend fun toggleSessionSupersetWithNext(sessionId: Long, sessionExerciseId: Long): Boolean {
        val ordered = sessionDao.getSessionExercisesOnce(sessionId).sortedBy { it.orderIndex }
        val idx = ordered.indexOfFirst { it.id == sessionExerciseId }
        if (idx < 0 || idx >= ordered.lastIndex) return false

        val current = ordered[idx]
        val next = ordered[idx + 1]
        val groups = ordered.map { it.supersetGroupId }.toMutableList()
        val linked: Boolean
        if (current.supersetGroupId != null && current.supersetGroupId == next.supersetGroupId) {
            // Unlink the pair by giving the second half a new distinct group if more follow, or null
            val oldGroup = current.supersetGroupId
            val tailGroup = "SPLIT_${System.currentTimeMillis()}"
            for (k in (idx + 1) until groups.size) {
                if (groups[k] == oldGroup) groups[k] = tailGroup else break
            }
            linked = false
        } else {
            val sharedTag = current.supersetGroupId ?: next.supersetGroupId ?: "TMP_${System.currentTimeMillis()}"
            val oldNextGroup = next.supersetGroupId
            groups[idx] = sharedTag
            groups[idx + 1] = sharedTag
            if (oldNextGroup != null && oldNextGroup != sharedTag) {
                for (k in (idx + 2) until groups.size) {
                    if (groups[k] == oldNextGroup) groups[k] = sharedTag else break
                }
            }
            linked = true
        }
        val normalized = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(groups)
        ordered.forEachIndexed { i, se ->
            if (se.supersetGroupId != normalized[i]) {
                sessionDao.updateSessionExercise(se.copy(supersetGroupId = normalized[i]))
            }
        }
        return linked
    }

    suspend fun unlinkSessionExerciseFromSuperset(sessionId: Long, sessionExerciseId: Long) {
        val ordered = sessionDao.getSessionExercisesOnce(sessionId).sortedBy { it.orderIndex }
        val groups = ordered.map { if (it.id == sessionExerciseId) null else it.supersetGroupId }
        val normalized = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(groups)
        ordered.forEachIndexed { i, se ->
            if (se.supersetGroupId != normalized[i]) {
                sessionDao.updateSessionExercise(se.copy(supersetGroupId = normalized[i]))
            }
        }
    }

    private suspend fun normalizeSessionSupersets(sessionId: Long) {
        val ordered = sessionDao.getSessionExercisesOnce(sessionId).sortedBy { it.orderIndex }
        val normalized = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(ordered.map { it.supersetGroupId })
        ordered.forEachIndexed { i, se ->
            if (se.supersetGroupId != normalized[i]) {
                sessionDao.updateSessionExercise(se.copy(supersetGroupId = normalized[i]))
            }
        }
    }

    suspend fun generateWarmupSetsForExercise(
        sessionExerciseId: Long,
        unitSystem: com.example.data.model.UnitSystem
    ): Int = db.withTransaction {
        val existing = sessionDao.getSetsForExerciseOnce(sessionExerciseId).sortedBy { it.setNumber }
        val firstWorking = existing.firstOrNull { it.setTypeEnum() != SetType.WARMUP && (it.weightKg ?: 0.0) > 0.0 }
            ?: return@withTransaction 0
        val workingKg = firstWorking.weightKg ?: return@withTransaction 0
        val specs = com.example.data.model.ProGymAnalytics.generateWarmupRamp(workingKg, unitSystem)
        if (specs.isEmpty()) return@withTransaction 0

        val nonWarmups = existing.filter { it.setTypeEnum() != SetType.WARMUP }
        existing.filter { it.setTypeEnum() == SetType.WARMUP }.forEach { oldWarmup ->
            sessionDao.deleteSetById(oldWarmup.id)
        }
        val warmups = specs.mapIndexed { idx, spec ->
            WorkoutSetEntity(
                sessionExerciseId = sessionExerciseId,
                setNumber = idx + 1,
                targetReps = spec.reps,
                actualReps = spec.reps,
                weightKg = spec.weightKg,
                isCompleted = false,
                setType = SetType.WARMUP.name
            )
        }
        sessionDao.insertSets(warmups)
        nonWarmups.forEachIndexed { idx, s ->
            val desiredNum = warmups.size + idx + 1
            if (s.setNumber != desiredNum) {
                sessionDao.updateSetNumber(s.id, desiredNum)
            }
        }
        warmups.size
    }

    suspend fun setSessionPaused(session: WorkoutSessionEntity, paused: Boolean, elapsedSeconds: Long) {
        sessionDao.updateSessionStatusAndDuration(
            sessionId = session.id,
            status = if (paused) SessionStatus.PAUSED.name else SessionStatus.ACTIVE.name,
            durationSeconds = elapsedSeconds.coerceAtLeast(0L)
        )
    }

    suspend fun persistActiveSessionDuration(session: WorkoutSessionEntity, elapsedSeconds: Long) {
        sessionDao.updateActiveSessionDuration(session.id, elapsedSeconds.coerceAtLeast(0L))
    }

    suspend fun finishSession(session: WorkoutSessionEntity, elapsedSeconds: Long, notes: String): WorkoutSessionEntity =
        db.withTransaction {
            val exercises = sessionDao.getSessionExercisesOnce(session.id)
            var completedSets = 0
            var totalVolume = 0.0
            exercises.filter { !it.isSkipped }.forEach { se ->
                val sets = sessionDao.getSetsForExerciseOnce(se.id)
                sets.filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP }.forEach { s ->
                    completedSets += 1
                    val wt = s.weightKg?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    totalVolume += wt * s.actualReps.coerceAtLeast(0)
                }
            }
            val completed = session.copy(
                endTimeMillis = System.currentTimeMillis(),
                durationSeconds = elapsedSeconds.coerceAtLeast(0L),
                status = SessionStatus.COMPLETED.name,
                totalSetsCompleted = completedSets,
                totalVolumeKg = totalVolume,
                notes = notes.trim()
            )
            sessionDao.updateSession(completed)
            completed
        }

    suspend fun applyProgramTemplate(templateId: String, activate: Boolean = true): Long? {
        val template = SeedData.programTemplates().firstOrNull { it.id == templateId } ?: return null
        val exercises = exerciseDao.getAllOnce()
        val exerciseByName = exercises.associateBy { it.name.trim().lowercase(Locale.US) }

        val planId = planDao.insertPlan(
            TrainingPlanEntity(
                name = template.name,
                description = template.description,
                isActive = activate
            )
        )
        if (activate) {
            planDao.setActivePlan(planId)
        }

        val routineIdsByName = mutableMapOf<String, Long>()
        template.routines.forEach { spec ->
            val routineId = planDao.insertRoutine(
                WorkoutRoutineEntity(
                    planId = planId,
                    name = spec.name,
                    focusTag = spec.focusTag
                )
            )
            routineIdsByName[spec.name] = routineId

            val items = spec.exercises.mapIndexedNotNull { idx, (exName, sr, wt) ->
                val ex = exerciseByName[exName.trim().lowercase(Locale.US)] ?: return@mapIndexedNotNull null
                RoutineExerciseEntity(
                    routineId = routineId,
                    exerciseId = ex.id,
                    orderIndex = idx,
                    targetSets = sr.first.coerceIn(1, 20),
                    targetReps = sr.second.coerceIn(1, 500),
                    targetWeightKg = if (ex.isBodyweight) null else (wt ?: ex.defaultWeightKg),
                    restSeconds = ex.defaultRestSeconds
                )
            }
            if (items.isNotEmpty()) {
                planDao.insertRoutineExercises(items)
            }
        }

        planDao.upsertSchedules((1..7).map { day ->
            val routineName = template.weeklyDays[day]
            val routineId = routineName?.let { routineIdsByName[it] }
            WeeklyScheduleEntity("${planId}_$day", planId, day, routineId)
        })
        return planId
    }

    suspend fun completeOnboarding(profile: UserProfileEntity, templateId: String?) {
        profileDao.upsert(profile.copy(id = 1, hasCompletedOnboarding = true))
        if (!templateId.isNullOrBlank()) {
            applyProgramTemplate(templateId, activate = true)
        }
    }

    suspend fun repeatSession(sourceSessionId: Long): Long? = sessionMutex.withLock {
        db.withTransaction {
            val existingActive = sessionDao.getActiveSessionOnce()
            if (existingActive != null) return@withTransaction existingActive.id

            val source = sessionDao.getAllSessionsOnce().firstOrNull { it.id == sourceSessionId }
                ?: return@withTransaction null
            val sourceExercises = sessionDao.getSessionExercisesOnce(sourceSessionId)
                .sortedBy { it.orderIndex }
                .filter { !it.isSkipped }
            val normalizedGroups = com.example.data.model.ProGymAnalytics.normalizeSupersetGroups(
                sourceExercises.map { it.supersetGroupId }
            )

            val newSessionId = sessionDao.insertSession(
                WorkoutSessionEntity(
                    routineId = source.routineId,
                    routineName = source.routineName,
                    dateIso = todayIso(),
                    startTimeMillis = System.currentTimeMillis(),
                    status = SessionStatus.ACTIVE.name
                )
            )

            val usedExerciseIds = mutableListOf<Long>()
            sourceExercises.forEachIndexed { idx, se ->
                if (se.exerciseId > 0L) usedExerciseIds += se.exerciseId
                val newSeId = sessionDao.insertSessionExercise(
                    SessionExerciseEntity(
                        sessionId = newSessionId,
                        exerciseId = se.exerciseId,
                        exerciseName = se.exerciseName,
                        muscleGroup = se.muscleGroup,
                        isBodyweight = se.isBodyweight,
                        orderIndex = idx,
                        restSeconds = se.restSeconds,
                        notes = se.notes,
                        supersetGroupId = normalizedGroups[idx]
                    )
                )
                val sourceSets = sessionDao.getSetsForExerciseOnce(se.id)
                val newSets = if (sourceSets.isEmpty()) {
                    listOf(
                        WorkoutSetEntity(
                            sessionExerciseId = newSeId,
                            setNumber = 1,
                            targetReps = 10,
                            actualReps = 10
                        )
                    )
                } else {
                    sourceSets.mapIndexed { sIdx, s ->
                        WorkoutSetEntity(
                            sessionExerciseId = newSeId,
                            setNumber = sIdx + 1,
                            targetReps = s.actualReps.takeIf { it > 0 } ?: s.targetReps,
                            actualReps = s.actualReps.takeIf { it > 0 } ?: s.targetReps,
                            weightKg = if (se.isBodyweight) null else s.weightKg,
                            isCompleted = false,
                            completedAtMillis = null,
                            setType = s.setType
                        )
                    }
                }
                sessionDao.insertSets(newSets)
            }

            if (usedExerciseIds.isNotEmpty()) {
                exerciseDao.recordUsage(usedExerciseIds.distinct(), System.currentTimeMillis())
            }
            newSessionId
        }
    }

    suspend fun cancelSession(sessionId: Long) {
        sessionDao.deleteSession(sessionId)
    }

    suspend fun deleteCompletedSession(sessionId: Long) {
        sessionDao.deleteSession(sessionId)
    }

    // --- Nutrition & Diet Planner ---
    suspend fun logFood(
        dateIso: String,
        mealType: MealType,
        food: FoodItemEntity,
        quantity: Double
    ) {
        val qty = quantity.coerceIn(0.1, 50.0)
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = food.name,
                servingLabel = food.servingLabel,
                quantity = qty,
                calories = (food.calories * qty).roundToInt(),
                proteinG = round1(food.proteinG * qty),
                carbsG = round1(food.carbsG * qty),
                fatG = round1(food.fatG * qty)
            )
        )
        if (food.id > 0L) {
            nutritionDao.recordFoodUsage(food.id, System.currentTimeMillis())
        }
    }

    suspend fun logSavedMeal(dateIso: String, mealType: MealType, meal: SavedMealEntity) {
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = meal.name,
                servingLabel = meal.ingredientsSummary.ifEmpty { "1 meal" },
                quantity = 1.0,
                calories = meal.totalCalories,
                proteinG = meal.totalProteinG,
                carbsG = meal.totalCarbsG,
                fatG = meal.totalFatG
            )
        )
        if (meal.id > 0L) {
            nutritionDao.recordSavedMealUsage(meal.id, System.currentTimeMillis())
        }
    }

    suspend fun quickAddCalories(
        dateIso: String,
        mealType: MealType,
        label: String,
        calories: Int,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatG: Double = 0.0
    ): Boolean {
        val safeCalories = calories.coerceAtLeast(0)
        if (safeCalories <= 0 && proteinG <= 0.0 && carbsG <= 0.0 && fatG <= 0.0) return false
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = label.trim().ifEmpty { "Quick Add" },
                servingLabel = "Quick entry",
                quantity = 1.0,
                calories = safeCalories,
                proteinG = round1(proteinG.coerceAtLeast(0.0)),
                carbsG = round1(carbsG.coerceAtLeast(0.0)),
                fatG = round1(fatG.coerceAtLeast(0.0))
            )
        )
        return true
    }

    suspend fun copyDietDayToLog(dayOfWeek: Int, targetDateIso: String) {
        val entries = nutritionDao.getDietPlanDaysOnce().filter { it.dayOfWeek == dayOfWeek }
        entries.forEach { entry ->
            nutritionDao.insertMealLog(
                MealLogEntity(
                    dateIso = targetDateIso,
                    mealType = entry.mealType,
                    foodName = entry.mealTitle,
                    servingLabel = entry.ingredientsSummary.ifEmpty { "Planned meal" },
                    quantity = 1.0,
                    calories = entry.calories,
                    proteinG = entry.proteinG,
                    carbsG = entry.carbsG,
                    fatG = entry.fatG
                )
            )
        }
    }

    suspend fun deleteMealLog(id: Long) = nutritionDao.deleteMealLog(id)

    suspend fun addCustomFood(food: FoodItemEntity) = nutritionDao.insertFood(food)

    suspend fun toggleFoodFavorite(id: Long, fav: Boolean) = nutritionDao.setFoodFavorite(id, fav)

    suspend fun deleteCustomFood(id: Long) = nutritionDao.deleteFood(id)

    suspend fun saveMealRecipe(meal: SavedMealEntity) = nutritionDao.insertSavedMeal(meal)

    suspend fun deleteSavedMeal(meal: SavedMealEntity) = nutritionDao.deleteSavedMeal(meal)

    suspend fun saveDietPlanEntry(entry: DietPlanDayEntity) = nutritionDao.upsertDietPlanDay(entry)

    suspend fun deleteDietPlanEntry(id: String) = nutritionDao.deleteDietPlanDay(id)

    // --- Hydration ---
    suspend fun logWater(dateIso: String, amountMl: Int): Boolean {
        if (amountMl <= 0) return false
        nutritionDao.insertWaterLog(WaterLogEntity(dateIso = dateIso, amountMl = amountMl))
        return true
    }

    suspend fun deleteWaterLog(id: Long) = nutritionDao.deleteWaterLog(id)

    // --- Body Progress ---
    suspend fun addBodyProgress(entry: BodyProgressEntity) = db.withTransaction {
        progressDao.insert(entry)
        val newWeight = entry.weightKg?.takeIf { it.isFinite() && it > 0.0 }
        if (newWeight != null) {
            val latestDate = progressDao.getAllOnce()
                .filter { it.weightKg != null }
                .maxOfOrNull { it.dateIso }
            if (latestDate == null || entry.dateIso >= latestDate) {
                profileDao.updateCurrentWeight(newWeight.coerceIn(30.0, 300.0))
            }
        }
    }

    suspend fun deleteBodyProgress(id: Long): String? {
        val existing = progressDao.getById(id)
        progressDao.deleteById(id)
        return existing?.photoPath
    }

    // --- Reset Data ---
    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            db.withTransaction {
                sessionDao.clearAllSessions()
                planDao.clearAllPlans()
                exerciseDao.clearAll()
                nutritionDao.clearFoods()
                nutritionDao.clearMealLogs()
                nutritionDao.clearSavedMeals()
                nutritionDao.clearDietPlanDays()
                nutritionDao.clearWaterLogs()
                progressDao.clearAll()
                profileDao.upsert(UserProfileEntity())
                ensureSeededInternal()
            }
        }
    }

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    companion object {
        fun calculateRecommendedTargets(
            age: Int,
            isMale: Boolean,
            heightCm: Double,
            weightKg: Double,
            activityLevel: ActivityLevel,
            goal: FitnessGoal
        ): MacroEstimate {
            // Mifflin-St Jeor equation (general estimate, not medical advice)
            val safeAge = age.coerceIn(12, 100)
            val safeHeight = (if (heightCm.isFinite()) heightCm else 175.0).coerceIn(100.0, 250.0)
            val safeWeight = (if (weightKg.isFinite()) weightKg else 75.0).coerceIn(30.0, 300.0)
            val bmr = (10.0 * safeWeight) + (6.25 * safeHeight) - (5.0 * safeAge) + if (isMale) 5.0 else -161.0
            val tdee = bmr * activityLevel.multiplier
            val calories = (tdee + goal.calorieDelta).coerceIn(1300.0, 5000.0).roundToInt()
            val proteinG = (safeWeight * 2.0).roundToInt().coerceIn(70, 300)
            val fatG = ((calories * 0.27) / 9.0).roundToInt().coerceIn(40, 150)
            val remainingCalories = (calories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(120)
            val carbsG = (remainingCalories / 4.0).roundToInt()
            return MacroEstimate(calories, proteinG, carbsG, fatG)
        }

        private fun formatIso(date: Date): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getDefault()
            }.format(date)

        fun todayIso(): String = formatIso(Date())

        fun dateIsoOffset(daysOffset: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysOffset)
            return formatIso(cal.time)
        }

        fun todayDayOfWeekMon1(): Int {
            val cal = Calendar.getInstance()
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
        }

        fun dayNameShort(dayOfWeek: Int): String = when (dayOfWeek) {
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            7 -> "Sun"
            else -> "Day"
        }

        fun dayNameFull(dayOfWeek: Int): String = when (dayOfWeek) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            7 -> "Sunday"
            else -> "Day"
        }
    }
}
