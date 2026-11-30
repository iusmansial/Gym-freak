package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Body composition check-in record with optional local `filesDir/progress_photos` file path. */
@Entity(tableName = "body_progress", indices = [Index("dateIso")])
data class BodyProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val weightKg: Double? = null,
    val bodyFatPct: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val armCm: Double? = null,
    val legCm: Double? = null,
    val notes: String = "",
    val photoPath: String? = null,
    val recordedAtMillis: Long = System.currentTimeMillis()
)
