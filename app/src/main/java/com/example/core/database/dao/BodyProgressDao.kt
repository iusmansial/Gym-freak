package com.example.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.core.database.entity.BodyProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyProgressDao {
    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC")
    fun observeAll(): Flow<List<BodyProgressEntity>>

    @Query("SELECT * FROM body_progress WHERE dateIso >= :cutoffIso ORDER BY dateIso ASC, recordedAtMillis ASC")
    fun observeSince(cutoffIso: String): Flow<List<BodyProgressEntity>>

    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC LIMIT 1")
    fun observeLatest(): Flow<BodyProgressEntity?>

    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC LIMIT :limit OFFSET :offset")
    fun observePaged(limit: Int, offset: Int): Flow<List<BodyProgressEntity>>

    @Query("SELECT * FROM body_progress WHERE id = :id")
    suspend fun getById(id: Long): BodyProgressEntity?

    @Query("SELECT * FROM body_progress ORDER BY dateIso DESC, recordedAtMillis DESC")
    suspend fun getAllOnce(): List<BodyProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: BodyProgressEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<BodyProgressEntity>)

    @Query("DELETE FROM body_progress WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM body_progress")
    suspend fun clearAll()
}
