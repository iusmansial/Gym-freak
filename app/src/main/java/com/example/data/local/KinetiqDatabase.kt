package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 1,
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

        fun getInstance(context: Context): KinetiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinetiqDatabase::class.java,
                    "kinetiq_fitness.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
