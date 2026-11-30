package com.example.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

/** Indexed projection mapping a completed historical set to `(exerciseId, setNumber)`. */
data class HistoricalSetTuple(
    val exerciseId: Long,
    val sessionId: Long,
    val startTimeMillis: Long,
    val setNumber: Int,
    val weightKg: Double?,
    val actualReps: Int,
    val durationSeconds: Int?
)

/** SQL-aggregated weekly working set count per muscle category (`SetType != WARMUP`). */
data class MuscleSetCountTuple(
    val muscleGroup: String,
    val setCount: Int
)

@Dao
interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE status IN ('ACTIVE', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE status IN ('ACTIVE', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
    suspend fun getActiveSessionOnce(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE status = 'COMPLETED' ORDER BY startTimeMillis DESC")
    fun observeCompletedSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE status = 'COMPLETED' ORDER BY startTimeMillis DESC LIMIT :limit")
    fun observeRecentCompletedSessions(limit: Int): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE status = 'COMPLETED' AND dateIso BETWEEN :startIso AND :endIso ORDER BY startTimeMillis DESC")
    fun observeSessionsBetween(startIso: String, endIso: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE status = 'COMPLETED'")
    fun observeTotalCompletedCount(): Flow<Int>

    @Query(
        """
        SELECT se.muscleGroup AS muscleGroup, COUNT(ws.id) AS setCount
        FROM workout_sets ws
        INNER JOIN session_exercises se ON ws.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE s.status = 'COMPLETED'
          AND s.dateIso >= :startIso
          AND se.isSkipped = 0
          AND ws.isCompleted = 1
          AND ws.setType != 'WARMUP'
        GROUP BY se.muscleGroup
        ORDER BY setCount DESC
        """
    )
    fun observeMuscleWorkingSetCountsSince(startIso: String): Flow<List<MuscleSetCountTuple>>

    @Query(
        """
        SELECT COALESCE(SUM(COALESCE(ws.weightKg, 0.0) * ws.actualReps), 0.0)
        FROM workout_sets ws
        INNER JOIN session_exercises se ON ws.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE s.status = 'COMPLETED'
          AND s.dateIso >= :startIso
          AND se.isSkipped = 0
          AND ws.isCompleted = 1
          AND ws.setType != 'WARMUP'
        """
    )
    fun observeWeeklyVolumeSince(startIso: String): Flow<Double>

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMillis DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    fun observeSessionExercises(sessionId: Long): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getSessionExercisesOnce(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId ASC, orderIndex ASC")
    fun observeAllSessionExercises(): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId ASC, orderIndex ASC")
    suspend fun getAllSessionExercisesOnce(): List<SessionExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionExercise(item: SessionExerciseEntity): Long

    @Update
    suspend fun updateSessionExercise(item: SessionExerciseEntity)

    @Query("DELETE FROM session_exercises WHERE id = :id")
    suspend fun deleteSessionExercise(id: Long)

    @Query(
        """
        SELECT ws.* FROM workout_sets ws
        INNER JOIN session_exercises se ON ws.sessionExerciseId = se.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC, ws.setNumber ASC
        """
    )
    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY sessionExerciseId ASC, setNumber ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY sessionExerciseId ASC, setNumber ASC")
    suspend fun getAllSetsOnce(): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC")
    suspend fun getSetsForExerciseOnce(sessionExerciseId: Long): List<WorkoutSetEntity>

    @Query(
        """
        SELECT se.exerciseId AS exerciseId, ws2.id AS sessionId, ws2.startTimeMillis AS startTimeMillis,
               s.setNumber AS setNumber, s.weightKg AS weightKg, s.actualReps AS actualReps, s.durationSeconds AS durationSeconds
        FROM workout_sets s
        INNER JOIN session_exercises se ON s.sessionExerciseId = se.id
        INNER JOIN workout_sessions ws2 ON se.sessionId = ws2.id
        WHERE se.exerciseId IN (:exerciseIds)
          AND se.isSkipped = 0
          AND ws2.status = 'COMPLETED'
          AND s.isCompleted = 1
          AND s.setType != 'WARMUP'
        ORDER BY ws2.startTimeMillis DESC, s.setNumber ASC
        """
    )
    suspend fun getCompletedSetsForExercises(exerciseIds: List<Long>): List<HistoricalSetTuple>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteSetById(id: Long)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearAllSessions()
}
