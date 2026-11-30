package com.example.core.database.repository

import com.example.core.database.dao.ExerciseDao
import com.example.core.database.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

/** Repository managing the offline 110+ exercise library and usage metadata. */
class ExerciseRepository(
    private val exerciseDao: ExerciseDao
) {
    val exercisesFlow: Flow<List<ExerciseEntity>> = exerciseDao.observeAll()

    fun observeByMuscle(muscleGroup: String): Flow<List<ExerciseEntity>> =
        exerciseDao.observeByMuscle(muscleGroup)

    suspend fun getAllOnce(): List<ExerciseEntity> = exerciseDao.getAllOnce()

    suspend fun getById(id: Long): ExerciseEntity? = exerciseDao.getById(id)

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) =
        exerciseDao.setFavorite(id, isFavorite)

    suspend fun saveCustomExercise(exercise: ExerciseEntity): Long =
        exerciseDao.insert(exercise)

    suspend fun updateExercise(exercise: ExerciseEntity) =
        exerciseDao.update(exercise)

    suspend fun deleteCustomExercise(id: Long) =
        exerciseDao.deleteById(id)

    suspend fun recordUsage(exerciseIds: List<Long>, nowMillis: Long = System.currentTimeMillis()) {
        val distinctIds = exerciseIds.filter { it > 0L }.distinct()
        if (distinctIds.isNotEmpty()) {
            exerciseDao.recordUsage(distinctIds, nowMillis)
        }
    }
}
