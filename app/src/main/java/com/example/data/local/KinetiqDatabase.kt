package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    exportSchema = false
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN lastUsedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN usageCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE food_items ADD COLUMN lastUsedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE food_items ADD COLUMN usageCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE saved_meals ADD COLUMN lastUsedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE saved_meals ADD COLUMN usageCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_muscleGroup` ON `exercises` (`muscleGroup`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_dateIso` ON `workout_sessions` (`dateIso`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_status_startTimeMillis` ON `workout_sessions` (`status`, `startTimeMillis`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN hasCompletedOnboarding INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN experienceLevel TEXT NOT NULL DEFAULT 'INTERMEDIATE'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN equipmentAccess TEXT NOT NULL DEFAULT 'FULL_GYM'")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN setType TEXT NOT NULL DEFAULT 'WORKING'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN rpe REAL")
                db.execSQL("ALTER TABLE routine_exercises ADD COLUMN supersetGroupId TEXT")
                db.execSQL("ALTER TABLE session_exercises ADD COLUMN supersetGroupId TEXT")
            }
        }

        fun getInstance(context: Context): KinetiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinetiqDatabase::class.java,
                    "kinetiq_fitness.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
