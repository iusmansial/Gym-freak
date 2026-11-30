package com.example.core.database.repository

import androidx.room.withTransaction
import com.example.core.common.DateUtils
import com.example.core.database.KinetiqDatabase
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import com.example.core.model.SessionStatus

/** Helper encapsulating transactional creation & duplication of workout sessions. */
internal class WorkoutSessionBuilder(
    private val db: KinetiqDatabase
) {
    private val sessionDao = db.workoutSessionDao()
    private val planDao = db.workoutPlanDao()
    private val exerciseDao = db.exerciseDao()

    suspend fun startFromRoutine(routineId: Long): Long? = db.withTransaction {
        sessionDao.getActiveSessionOnce()?.let { return@withTransaction it.id }
        val routine = planDao.getRoutineById(routineId) ?: return@withTransaction null
        val routineExercises = planDao.getRoutineExercisesOnce(routineId)
        val allExercises = exerciseDao.getAllOnce().associateBy { it.id }

        val sessionId = sessionDao.insertSession(
            WorkoutSessionEntity(
                routineId = routine.id,
                routineName = routine.name,
                dateIso = DateUtils.todayIso(),
                startTimeMillis = System.currentTimeMillis(),
                status = SessionStatus.ACTIVE.name
            )
        )
        val usedExerciseIds = mutableListOf<Long>()
        routineExercises.forEachIndexed { idx, re ->
            val ex = allExercises[re.exerciseId] ?: return@forEachIndexed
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
                    supersetGroupId = re.supersetGroupId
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
        if (usedExerciseIds.isNotEmpty()) exerciseDao.recordUsage(usedExerciseIds.distinct(), System.currentTimeMillis())
        sessionId
    }

    suspend fun addExercises(sessionId: Long, exercises: List<ExerciseEntity>) {
        if (exercises.isEmpty()) return
        db.withTransaction {
            var nextOrder = sessionDao.getSessionExercisesOnce(sessionId).size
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
            if (usedIds.isNotEmpty()) exerciseDao.recordUsage(usedIds, System.currentTimeMillis())
        }
    }

    suspend fun repeatSession(sourceSessionId: Long): Long? = db.withTransaction {
        sessionDao.getActiveSessionOnce()?.let { return@withTransaction it.id }
        val source = sessionDao.getSessionById(sourceSessionId) ?: return@withTransaction null
        val sourceExercises = sessionDao.getSessionExercisesOnce(sourceSessionId).filter { !it.isSkipped }
        val newSessionId = sessionDao.insertSession(
            WorkoutSessionEntity(
                routineId = source.routineId,
                routineName = source.routineName,
                dateIso = DateUtils.todayIso(),
                startTimeMillis = System.currentTimeMillis(),
                status = SessionStatus.ACTIVE.name
            )
        )
        val usedIds = mutableListOf<Long>()
        sourceExercises.forEachIndexed { idx, se ->
            if (se.exerciseId > 0L) usedIds += se.exerciseId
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
                    supersetGroupId = se.supersetGroupId
                )
            )
            val sourceSets = sessionDao.getSetsForExerciseOnce(se.id)
            val newSets = if (sourceSets.isEmpty()) {
                listOf(WorkoutSetEntity(sessionExerciseId = newSeId, setNumber = 1, targetReps = 10, actualReps = 10))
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
                        setType = s.setType,
                        durationSeconds = s.durationSeconds,
                        rpe = null
                    )
                }
            }
            sessionDao.insertSets(newSets)
        }
        if (usedIds.isNotEmpty()) exerciseDao.recordUsage(usedIds.distinct(), System.currentTimeMillis())
        newSessionId
    }
}
