package com.example.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Explicit zero-data-loss SQLite schema migrations from v1 through v5. */
object KinetiqMigrations {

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
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_workout_sessions_status_startTimeMillis` ON `workout_sessions` (`status`, `startTimeMillis`)"
            )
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
            db.execSQL("ALTER TABLE exercises ADD COLUMN trackingMode TEXT NOT NULL DEFAULT 'WEIGHT_REPS'")
            db.execSQL(
                """
                UPDATE exercises SET trackingMode = 'BODYWEIGHT_REPS'
                WHERE isBodyweight = 1
                """.trimIndent()
            )
            db.execSQL(
                """
                UPDATE exercises SET trackingMode = 'DURATION_SECONDS'
                WHERE name LIKE '%(Seconds)%'
                   OR name LIKE '%Wall Sit%'
                   OR name LIKE '%Dead Hang%'
                   OR name LIKE '%Hollow Body Hold%'
                   OR (name LIKE '%Plank%' AND name NOT LIKE '%Reach%')
                """.trimIndent()
            )
            db.execSQL(
                """
                UPDATE exercises SET trackingMode = 'DISTANCE_TIME'
                WHERE equipment = 'CARDIO_MACHINE'
                   OR name LIKE '%(min)%'
                   OR name LIKE '%500m%'
                """.trimIndent()
            )

            db.execSQL("ALTER TABLE routine_exercises ADD COLUMN supersetGroupId TEXT DEFAULT NULL")
            db.execSQL("ALTER TABLE session_exercises ADD COLUMN supersetGroupId TEXT DEFAULT NULL")
            db.execSQL("ALTER TABLE workout_sessions ADD COLUMN pausedAtEpochMs INTEGER DEFAULT NULL")
            db.execSQL("ALTER TABLE workout_sessions ADD COLUMN accumulatedPausedSeconds INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE workout_sets ADD COLUMN durationSeconds INTEGER DEFAULT NULL")
            db.execSQL("ALTER TABLE workout_sets ADD COLUMN rpe REAL DEFAULT NULL")

            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercises_exerciseId_sessionId` ON `session_exercises` (`exerciseId`, `sessionId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_meal_logs_dateIso_mealType` ON `meal_logs` (`dateIso`, `mealType`)"
            )
        }
    }

    val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
}
