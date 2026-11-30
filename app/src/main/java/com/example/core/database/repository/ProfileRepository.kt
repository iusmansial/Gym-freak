package com.example.core.database.repository

import com.example.core.database.dao.UserProfileDao
import com.example.core.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Single-responsibility repository for athlete biometrics and calorie/macro goals. */
class ProfileRepository(
    private val profileDao: UserProfileDao
) {
    val rawProfileFlow: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val profileFlow: Flow<UserProfileEntity> = rawProfileFlow.map { it ?: UserProfileEntity() }

    suspend fun getProfileOnce(): UserProfileEntity? = profileDao.getProfileOnce()

    suspend fun updateProfile(profile: UserProfileEntity) = profileDao.upsert(profile.copy(id = 1))
}
