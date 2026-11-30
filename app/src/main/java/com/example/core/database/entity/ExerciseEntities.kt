package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.core.model.Equipment
import com.example.core.model.MuscleGroup
import com.example.core.model.TrackingMode

/** Seeded or custom movement inside the offline exercise catalog. */
@Entity(
    tableName = "exercises",
    indices = [Index("muscleGroup")]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val instructions: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultWeightKg: Double? = null,
    val defaultRestSeconds: Int = 90,
    val isBodyweight: Boolean = false,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val notes: String = "",
    val lastUsedAtMillis: Long = 0L,
    val usageCount: Int = 0,
    val trackingMode: String = TrackingMode.WEIGHT_REPS.name
) {
    fun muscleEnum(): MuscleGroup = runCatching { MuscleGroup.valueOf(muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
    fun equipmentEnum(): Equipment = runCatching { Equipment.valueOf(equipment) }.getOrDefault(Equipment.BODYWEIGHT)
    fun trackingModeEnum(): TrackingMode = TrackingMode.fromStored(trackingMode)
}
