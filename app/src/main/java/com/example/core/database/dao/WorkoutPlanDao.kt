package com.example.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.core.database.entity.RoutineExerciseEntity
import com.example.core.database.entity.TrainingPlanEntity
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.database.entity.WorkoutRoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutPlanDao {
    @Query("SELECT * FROM training_plans ORDER BY createdAtMillis ASC")
    fun observePlans(): Flow<List<TrainingPlanEntity>>

    @Query("SELECT * FROM training_plans ORDER BY createdAtMillis ASC")
    suspend fun getPlansOnce(): List<TrainingPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: TrainingPlanEntity): Long

    @Update
    suspend fun updatePlan(plan: TrainingPlanEntity)

    @Query("UPDATE training_plans SET isActive = CASE WHEN id = :planId THEN 1 ELSE 0 END")
    suspend fun setActivePlan(planId: Long)

    @Query("DELETE FROM training_plans WHERE id = :planId")
    suspend fun deletePlan(planId: Long)

    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis ASC")
    fun observeAllRoutines(): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT * FROM workout_routines WHERE planId = :planId ORDER BY createdAtMillis ASC")
    fun observeRoutinesForPlan(planId: Long): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis ASC")
    suspend fun getAllRoutinesOnce(): List<WorkoutRoutineEntity>

    @Query("SELECT * FROM workout_routines WHERE id = :id")
    suspend fun getRoutineById(id: Long): WorkoutRoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: WorkoutRoutineEntity)

    @Query("DELETE FROM workout_routines WHERE id = :id")
    suspend fun deleteRoutine(id: Long)

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRoutineExercisesOnce(routineId: Long): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    suspend fun getAllRoutineExercisesOnce(): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteExercisesForRoutine(routineId: Long)

    @Query("SELECT * FROM weekly_schedule ORDER BY dayOfWeek ASC")
    fun observeAllSchedules(): Flow<List<WeeklyScheduleEntity>>

    @Query("SELECT * FROM weekly_schedule WHERE planId = :planId ORDER BY dayOfWeek ASC")
    fun observeSchedulesForPlan(planId: Long): Flow<List<WeeklyScheduleEntity>>

    @Query("SELECT * FROM weekly_schedule ORDER BY planId ASC, dayOfWeek ASC")
    suspend fun getAllSchedulesOnce(): List<WeeklyScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: WeeklyScheduleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedules(schedules: List<WeeklyScheduleEntity>)

    @Query("DELETE FROM training_plans")
    suspend fun clearAllPlans()
}
