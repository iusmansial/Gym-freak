package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.core.model.MuscleGroup
import com.example.core.model.SessionStatus
import com.example.core.model.SetType

/** Active or completed training session persisted safely across process death. */
@Entity(
    tableName = "workout_sessions",
    indices = [
        Index("dateIso"),
        Index(value = ["status", "startTimeMillis"])
    ]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long? = null,
    val routineName: String,
    val dateIso: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val durationSeconds: Long = 0,
    val status: String = SessionStatus.ACTIVE.name,
    val totalSetsCompleted: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val notes: String = "",
    val pausedAtEpochMs: Long? = null,
    val accumulatedPausedSeconds: Long = 0L
) {
    fun statusEnum(): SessionStatus =
        runCatching { SessionStatus.valueOf(status) }.getOrDefault(SessionStatus.COMPLETED)
}

/** Snapshot of an exercise performed inside a [WorkoutSessionEntity]. */
@Entity(
    tableName = "session_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("sessionId"),
        Index("exerciseId"),
        Index(value = ["exerciseId", "sessionId"])
    ]
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val isBodyweight: Boolean = false,
    val orderIndex: Int,
    val restSeconds: Int = 90,
    val isSkipped: Boolean = false,
    val notes: String = "",
    val supersetGroupId: String? = null
) {
    fun muscleEnum(): MuscleGroup =
        runCatching { MuscleGroup.valueOf(muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
}

/** Individual logged or target set supporting reps, loads, holds (`durationSeconds`), and `rpe`. */
@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = SessionExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionExerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: Long,
    val setNumber: Int,
    val targetReps: Int,
    val actualReps: Int,
    val weightKg: Double? = null,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val setType: String = SetType.WORKING.name,
    val durationSeconds: Int? = null,
    val rpe: Float? = null
) {
    fun setTypeEnum(): SetType = SetType.fromStored(setType)
}
