package com.example.core.database.repository

import androidx.room.withTransaction
import com.example.core.common.DateUtils
import com.example.core.database.KinetiqDatabase
import com.example.core.database.dao.HistoricalSetTuple
import com.example.core.database.dao.MuscleSetCountTuple
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import com.example.core.model.SessionStatus
import com.example.core.model.SetType
import kotlinx.coroutines.flow.Flow

/** Repository managing live workout execution, sets, session history, and scoped queries. */
class WorkoutRepository(
    private val db: KinetiqDatabase
) {
    private val sessionDao = db.workoutSessionDao()
    private val exerciseDao = db.exerciseDao()
    private val sessionBuilder = WorkoutSessionBuilder(db)

    val activeSessionFlow: Flow<WorkoutSessionEntity?> = sessionDao.observeActiveSession()
    val completedSessionsFlow: Flow<List<WorkoutSessionEntity>> = sessionDao.observeCompletedSessions()
    val totalCompletedCountFlow: Flow<Int> = sessionDao.observeTotalCompletedCount()
    val allSessionExercisesFlow: Flow<List<SessionExerciseEntity>> = sessionDao.observeAllSessionExercises()
    val allWorkoutSetsFlow: Flow<List<WorkoutSetEntity>> = sessionDao.observeAllSets()

    fun observeRecentCompletedSessions(limit: Int = 30): Flow<List<WorkoutSessionEntity>> =
        sessionDao.observeRecentCompletedSessions(limit)

    fun observeSessionsBetween(startIso: String, endIso: String): Flow<List<WorkoutSessionEntity>> =
        sessionDao.observeSessionsBetween(startIso, endIso)

    fun observeMuscleWorkingSetCountsSince(startIso: String): Flow<List<MuscleSetCountTuple>> =
        sessionDao.observeMuscleWorkingSetCountsSince(startIso)

    fun observeWeeklyVolumeSince(startIso: String): Flow<Double> =
        sessionDao.observeWeeklyVolumeSince(startIso)

    fun observeSessionExercises(sessionId: Long): Flow<List<SessionExerciseEntity>> =
        sessionDao.observeSessionExercises(sessionId)

    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>> =
        sessionDao.observeSetsForSession(sessionId)

    suspend fun getCompletedSetsForExercises(exerciseIds: List<Long>): List<HistoricalSetTuple> =
        if (exerciseIds.isEmpty()) emptyList() else sessionDao.getCompletedSetsForExercises(exerciseIds.distinct())

    suspend fun startWorkoutFromRoutine(routineId: Long): Long? = sessionBuilder.startFromRoutine(routineId)

    suspend fun startQuickEmptyWorkout(title: String = "Quick Workout"): Long = db.withTransaction {
        sessionDao.getActiveSessionOnce()?.let { return@withTransaction it.id }
        sessionDao.insertSession(
            WorkoutSessionEntity(
                routineId = null,
                routineName = title,
                dateIso = DateUtils.todayIso(),
                startTimeMillis = System.currentTimeMillis(),
                status = SessionStatus.ACTIVE.name
            )
        )
    }

    suspend fun updateWorkoutSet(set: WorkoutSetEntity) = sessionDao.updateSet(set)

    suspend fun addSetToSessionExercise(sessionExerciseId: Long, isBodyweight: Boolean) {
        val last = sessionDao.getSetsForExerciseOnce(sessionExerciseId).lastOrNull()
        sessionDao.insertSet(
            WorkoutSetEntity(
                sessionExerciseId = sessionExerciseId,
                setNumber = (last?.setNumber ?: 0) + 1,
                targetReps = last?.targetReps ?: 10,
                actualReps = last?.actualReps ?: 10,
                weightKg = if (isBodyweight) null else last?.weightKg
            )
        )
    }

    suspend fun deleteWorkoutSet(setId: Long, sessionExerciseId: Long) {
        db.withTransaction {
            sessionDao.deleteSetById(setId)
            sessionDao.getSetsForExerciseOnce(sessionExerciseId).forEachIndexed { idx, s ->
                if (s.setNumber != idx + 1) sessionDao.updateSet(s.copy(setNumber = idx + 1))
            }
        }
    }

    suspend fun addExercisesToActiveSession(sessionId: Long, exercises: List<ExerciseEntity>) =
        sessionBuilder.addExercises(sessionId, exercises)

    suspend fun replaceSessionExercise(sessionExercise: SessionExerciseEntity, replacement: ExerciseEntity) {
        db.withTransaction {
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
            sessionDao.getSetsForExerciseOnce(sessionExercise.id).forEach { s ->
                sessionDao.updateSet(
                    s.copy(
                        weightKg = if (replacement.isBodyweight) null else (replacement.defaultWeightKg ?: s.weightKg),
                        isCompleted = false,
                        completedAtMillis = null
                    )
                )
            }
            if (replacement.id > 0L) exerciseDao.recordUsage(listOf(replacement.id), System.currentTimeMillis())
        }
    }

    suspend fun toggleSkipSessionExercise(se: SessionExerciseEntity) =
        sessionDao.updateSessionExercise(se.copy(isSkipped = !se.isSkipped))

    suspend fun updateSessionExerciseNotes(se: SessionExerciseEntity, notes: String) =
        sessionDao.updateSessionExercise(se.copy(notes = notes))

    suspend fun removeSessionExercise(sessionExerciseId: Long) =
        sessionDao.deleteSessionExercise(sessionExerciseId)

    suspend fun setSessionPaused(session: WorkoutSessionEntity, paused: Boolean, elapsedSeconds: Long) {
        val now = System.currentTimeMillis()
        val updated = if (paused) {
            session.copy(status = SessionStatus.PAUSED.name, durationSeconds = elapsedSeconds, pausedAtEpochMs = now)
        } else {
            val extraPaused = session.pausedAtEpochMs?.let { ((now - it) / 1000L).coerceAtLeast(0L) } ?: 0L
            session.copy(
                status = SessionStatus.ACTIVE.name,
                durationSeconds = elapsedSeconds,
                pausedAtEpochMs = null,
                accumulatedPausedSeconds = session.accumulatedPausedSeconds + extraPaused
            )
        }
        sessionDao.updateSession(updated)
    }

    suspend fun persistActiveSessionDuration(session: WorkoutSessionEntity, elapsedSeconds: Long) =
        sessionDao.updateSession(session.copy(durationSeconds = elapsedSeconds))

    suspend fun finishSession(session: WorkoutSessionEntity, elapsedSeconds: Long, notes: String): WorkoutSessionEntity =
        db.withTransaction {
            var completedSets = 0
            var totalVolume = 0.0
            sessionDao.getSessionExercisesOnce(session.id).filter { !it.isSkipped }.forEach { se ->
                sessionDao.getSetsForExerciseOnce(se.id)
                    .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP }
                    .forEach { s ->
                        completedSets += 1
                        totalVolume += (s.weightKg ?: 0.0) * s.actualReps
                    }
            }
            val completed = session.copy(
                endTimeMillis = System.currentTimeMillis(),
                durationSeconds = elapsedSeconds,
                status = SessionStatus.COMPLETED.name,
                totalSetsCompleted = completedSets,
                totalVolumeKg = totalVolume,
                notes = notes.trim(),
                pausedAtEpochMs = null
            )
            sessionDao.updateSession(completed)
            completed
        }

    suspend fun repeatSession(sourceSessionId: Long): Long? = sessionBuilder.repeatSession(sourceSessionId)
    suspend fun cancelSession(sessionId: Long) = sessionDao.deleteSession(sessionId)
    suspend fun deleteCompletedSession(sessionId: Long) = sessionDao.deleteSession(sessionId)
}
