package com.example.core.database.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.core.database.KinetiqDatabase
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import com.example.core.database.seed.SeedAssetLoader
import com.example.core.model.RoutineExerciseInput
import kotlinx.coroutines.flow.Flow
import java.util.Locale

/** Repository managing training plans, routines, supersets, weekly schedules, and templates. */
class RoutineRepository(
    private val db: KinetiqDatabase,
    private val context: Context? = null
) {
    private val planDao = db.workoutPlanDao()
    private val exerciseDao = db.exerciseDao()

    val plansFlow: Flow<List<TrainingPlanEntity>> = planDao.observePlans()
    val routinesFlow: Flow<List<WorkoutRoutineEntity>> = planDao.observeAllRoutines()
    val routineExercisesFlow: Flow<List<RoutineExerciseEntity>> = planDao.observeAllRoutineExercises()
    val schedulesFlow: Flow<List<WeeklyScheduleEntity>> = planDao.observeAllSchedules()

    fun observeRoutinesForPlan(planId: Long): Flow<List<WorkoutRoutineEntity>> =
        planDao.observeRoutinesForPlan(planId)

    fun observeSchedulesForPlan(planId: Long): Flow<List<WeeklyScheduleEntity>> =
        planDao.observeSchedulesForPlan(planId)

    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseEntity>> =
        planDao.observeRoutineExercises(routineId)

    suspend fun createTrainingPlan(name: String, description: String, activate: Boolean): Long =
        db.withTransaction {
            val id = planDao.insertPlan(
                TrainingPlanEntity(name = name.trim(), description = description.trim(), isActive = activate)
            )
            if (activate) planDao.setActivePlan(id)
            planDao.upsertSchedules((1..7).map { day ->
                WeeklyScheduleEntity("${id}_$day", id, day, null)
            })
            id
        }

    suspend fun setActivePlan(planId: Long) = planDao.setActivePlan(planId)

    suspend fun deleteTrainingPlan(planId: Long) {
        db.withTransaction {
            val plans = planDao.getPlansOnce()
            if (plans.size <= 1) return@withTransaction
            val wasActive = plans.firstOrNull { it.id == planId }?.isActive == true
            planDao.deletePlan(planId)
            if (wasActive) {
                planDao.getPlansOnce().firstOrNull()?.let { planDao.setActivePlan(it.id) }
            }
        }
    }

    suspend fun saveRoutine(
        routineId: Long?,
        planId: Long,
        name: String,
        focusTag: String,
        notes: String,
        exercises: List<RoutineExerciseInput>
    ): Long = db.withTransaction {
        val finalRoutineId = if (routineId == null || routineId == 0L) {
            planDao.insertRoutine(
                WorkoutRoutineEntity(
                    planId = planId,
                    name = name.trim(),
                    focusTag = focusTag.trim().ifEmpty { "Strength" },
                    notes = notes.trim()
                )
            )
        } else {
            val existing = planDao.getRoutineById(routineId)
            planDao.updateRoutine(
                WorkoutRoutineEntity(
                    id = routineId,
                    planId = existing?.planId ?: planId,
                    name = name.trim(),
                    focusTag = focusTag.trim().ifEmpty { "Strength" },
                    notes = notes.trim(),
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            planDao.deleteExercisesForRoutine(routineId)
            routineId
        }

        val items = exercises.mapIndexed { index, input ->
            RoutineExerciseEntity(
                routineId = finalRoutineId,
                exerciseId = input.exerciseId,
                orderIndex = index,
                targetSets = input.targetSets.coerceIn(1, 20),
                targetReps = input.targetReps.coerceIn(1, 500),
                targetWeightKg = input.targetWeightKg,
                restSeconds = input.restSeconds.coerceIn(0, 600),
                notes = input.notes.trim(),
                supersetGroupId = input.supersetGroupId
            )
        }
        planDao.insertRoutineExercises(items)
        val usedIds = exercises.map { it.exerciseId }.distinct()
        if (usedIds.isNotEmpty()) exerciseDao.recordUsage(usedIds, System.currentTimeMillis())
        finalRoutineId
    }

    suspend fun renameRoutine(routineId: Long, newName: String) {
        val existing = planDao.getRoutineById(routineId) ?: return
        planDao.updateRoutine(existing.copy(name = newName.trim()))
    }

    suspend fun duplicateRoutine(routineId: Long): Long? = db.withTransaction {
        val existing = planDao.getRoutineById(routineId) ?: return@withTransaction null
        val items = planDao.getRoutineExercisesOnce(routineId)
        val copyId = planDao.insertRoutine(
            existing.copy(
                id = 0,
                name = "${existing.name} (Copy)",
                createdAtMillis = System.currentTimeMillis()
            )
        )
        planDao.insertRoutineExercises(items.map { it.copy(id = 0, routineId = copyId) })
        copyId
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

    suspend fun applyProgramTemplate(templateId: String, activate: Boolean = true): Long? {
        val template = SeedAssetLoader.programTemplates(context).firstOrNull { it.id == templateId }
            ?: return null
        return db.withTransaction {
            val exercises = exerciseDao.getAllOnce()
            val exerciseByName = exercises.associateBy { it.name.trim().lowercase(Locale.US) }
            val planId = planDao.insertPlan(
                TrainingPlanEntity(name = template.name, description = template.description, isActive = activate)
            )
            if (activate) planDao.setActivePlan(planId)

            val routineIdsByName = HashMap<String, Long>()
            template.routines.forEach { spec ->
                val routineId = planDao.insertRoutine(
                    WorkoutRoutineEntity(planId = planId, name = spec.name, focusTag = spec.focusTag)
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
                if (items.isNotEmpty()) planDao.insertRoutineExercises(items)
            }
            planDao.upsertSchedules((1..7).map { day ->
                WeeklyScheduleEntity("${planId}_$day", planId, day, template.weeklyDays[day]?.let { routineIdsByName[it] })
            })
            planId
        }
    }
}
