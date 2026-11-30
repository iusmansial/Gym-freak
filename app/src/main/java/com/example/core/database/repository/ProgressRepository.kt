package com.example.core.database.repository

import com.example.core.backup.PhotoVaultManager
import com.example.core.database.dao.BodyProgressDao
import com.example.core.database.dao.UserProfileDao
import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/** Repository managing body composition logs and orphan-safe private progress photos. */
class ProgressRepository(
    private val progressDao: BodyProgressDao,
    private val profileDao: UserProfileDao,
    private val photoVaultManager: PhotoVaultManager? = null
) {
    val bodyProgressFlow: Flow<List<BodyProgressEntity>> = progressDao.observeAll()

    fun observeSince(cutoffIso: String): Flow<List<BodyProgressEntity>> =
        progressDao.observeSince(cutoffIso)

    fun observeLatest(): Flow<BodyProgressEntity?> =
        progressDao.observeLatest()

    fun observePaged(limit: Int, offset: Int): Flow<List<BodyProgressEntity>> =
        progressDao.observePaged(limit, offset)

    suspend fun addBodyProgress(entry: BodyProgressEntity): Long {
        val insertedId = progressDao.insert(entry)
        entry.weightKg?.let { newWeight ->
            val current = profileDao.getProfileOnce() ?: UserProfileEntity()
            profileDao.upsert(current.copy(currentWeightKg = newWeight))
        }
        return insertedId
    }

    suspend fun deleteBodyProgress(id: Long) {
        val existing = progressDao.getById(id)
        progressDao.deleteById(id)
        photoVaultManager?.deletePhotoIfExists(existing?.photoPath)
    }
}
