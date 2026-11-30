package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.core.database.dao.BodyProgressDao
import com.example.core.database.dao.ExerciseDao
import com.example.core.database.dao.NutritionDao
import com.example.core.database.dao.UserProfileDao
import com.example.core.database.dao.WorkoutPlanDao
import com.example.core.database.dao.WorkoutSessionDao
import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.SessionExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.entity.WaterLogEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.entity.WorkoutSetEntity
import com.example.core.database.migration.KinetiqMigrations

/**
 * Primary offline Room SQLite database (`version = 5`, schema tracking enabled).
 * Never uses destructive migration fallbacks; all upgrades run through [KinetiqMigrations].
 */
@Database(
    entities = [
        UserProfileEntity::class,
        ExerciseEntity::class,
        TrainingPlanEntity::class,
        WorkoutRoutineEntity::class,
        RoutineExerciseEntity::class,
        WeeklyScheduleEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        WorkoutSetEntity::class,
        FoodItemEntity::class,
        MealLogEntity::class,
        SavedMealEntity::class,
        DietPlanDayEntity::class,
        WaterLogEntity::class,
        BodyProgressEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class KinetiqDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun bodyProgressDao(): BodyProgressDao

    companion object {
        @Volatile
        private var INSTANCE: KinetiqDatabase? = null

        val MIGRATION_1_2 = KinetiqMigrations.MIGRATION_1_2
        val MIGRATION_2_3 = KinetiqMigrations.MIGRATION_2_3
        val MIGRATION_3_4 = KinetiqMigrations.MIGRATION_3_4
        val MIGRATION_4_5 = KinetiqMigrations.MIGRATION_4_5

        fun getInstance(context: Context): KinetiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinetiqDatabase::class.java,
                    "kinetiq_fitness.db"
                )
                    .addMigrations(*KinetiqMigrations.ALL_MIGRATIONS)
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
