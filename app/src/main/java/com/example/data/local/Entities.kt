package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.ActivityLevel
import com.example.data.model.Equipment
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.FoodCategory
import com.example.data.model.MealType
import com.example.data.model.MuscleGroup
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 28,
    val isMale: Boolean = true,
    val heightCm: Double = 178.0,
    val currentWeightKg: Double = 76.0,
    val goal: String = FitnessGoal.BUILD_MUSCLE.name,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val unitSystem: String = UnitSystem.METRIC.name,
    val themeMode: String = ThemeMode.OBSIDIAN_VOLT.name,
    val restTimerVibrate: Boolean = true,
    val restTimerSound: Boolean = true,
    val workoutRemindersEnabled: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val dailyCalorieTarget: Int = 2400,
    val proteinTargetG: Int = 160,
    val carbsTargetG: Int = 260,
    val fatTargetG: Int = 75,
    val waterTargetMl: Int = 2800,
    val hasCompletedOnboarding: Boolean = false,
    val experienceLevel: String = ExperienceLevel.INTERMEDIATE.name,
    val equipmentAccess: String = EquipmentAccess.FULL_GYM.name
) {
    fun goalEnum(): FitnessGoal = runCatching { FitnessGoal.valueOf(goal) }.getOrDefault(FitnessGoal.MAINTAIN)
    fun activityEnum(): ActivityLevel = runCatching { ActivityLevel.valueOf(activityLevel) }.getOrDefault(ActivityLevel.MODERATE)
    fun unitEnum(): UnitSystem = runCatching { UnitSystem.valueOf(unitSystem) }.getOrDefault(UnitSystem.METRIC)
    fun themeEnum(): ThemeMode = ThemeMode.fromStored(themeMode)
    fun experienceEnum(): ExperienceLevel = ExperienceLevel.fromStored(experienceLevel)
    fun equipmentAccessEnum(): EquipmentAccess = EquipmentAccess.fromStored(equipmentAccess)
}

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
    val usageCount: Int = 0
) {
    fun muscleEnum(): MuscleGroup = runCatching { MuscleGroup.valueOf(muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
    fun equipmentEnum(): Equipment = runCatching { Equipment.valueOf(equipment) }.getOrDefault(Equipment.BODYWEIGHT)
}

@Entity(tableName = "training_plans")
data class TrainingPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val isActive: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workout_routines",
    foreignKeys = [
        ForeignKey(
            entity = TrainingPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val name: String,
    val focusTag: String = "Strength",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId"), Index("exerciseId")]
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: Int = 10,
    val targetWeightKg: Double? = null,
    val restSeconds: Int = 90,
    val notes: String = "",
    val supersetGroupId: String? = null
)

@Entity(
    tableName = "weekly_schedule",
    foreignKeys = [
        ForeignKey(
            entity = TrainingPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("planId"), Index("routineId")]
)
data class WeeklyScheduleEntity(
    @PrimaryKey val id: String, // "${planId}_${dayOfWeek}" where dayOfWeek 1=Mon..7=Sun
    val planId: Long,
    val dayOfWeek: Int,
    val routineId: Long? = null
)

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
    val notes: String = ""
) {
    fun statusEnum(): SessionStatus = runCatching { SessionStatus.valueOf(status) }.getOrDefault(SessionStatus.COMPLETED)
}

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
    indices = [Index("sessionId"), Index("exerciseId")]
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
    fun muscleEnum(): MuscleGroup = runCatching { MuscleGroup.valueOf(muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
}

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
    val rpe: Double? = null
) {
    fun setTypeEnum(): SetType = SetType.fromStored(setType)
}

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = FoodCategory.PROTEIN.name,
    val servingLabel: String = "100 g",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val lastUsedAtMillis: Long = 0L,
    val usageCount: Int = 0
) {
    fun categoryEnum(): FoodCategory = runCatching { FoodCategory.valueOf(category) }.getOrDefault(FoodCategory.MEAL)
}

@Entity(tableName = "meal_logs", indices = [Index("dateIso")])
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val mealType: String = MealType.BREAKFAST.name,
    val foodName: String,
    val servingLabel: String,
    val quantity: Double = 1.0,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val loggedAtMillis: Long = System.currentTimeMillis()
) {
    fun mealTypeEnum(): MealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.SNACK)
}

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mealType: String = MealType.LUNCH.name,
    val description: String = "",
    val totalCalories: Int,
    val totalProteinG: Double,
    val totalCarbsG: Double,
    val totalFatG: Double,
    val ingredientsSummary: String = "",
    val isFavorite: Boolean = true,
    val lastUsedAtMillis: Long = 0L,
    val usageCount: Int = 0
) {
    fun mealTypeEnum(): MealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH)
}

@Entity(tableName = "diet_plan_days")
data class DietPlanDayEntity(
    @PrimaryKey val id: String, // "${dayOfWeek}_${mealType}"
    val dayOfWeek: Int, // 1=Mon..7=Sun
    val mealType: String,
    val mealTitle: String,
    val ingredientsSummary: String = "",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
) {
    fun mealTypeEnum(): MealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH)
}

@Entity(tableName = "water_logs", indices = [Index("dateIso")])
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val amountMl: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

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
