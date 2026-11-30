package com.example.core.datastore

import com.example.core.database.dao.UserProfileDao
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Atomically copies legacy preference columns from Room v4 `user_profile`
 * into [UserPreferencesDataStore] once during upgrade so existing users keep their
 * units, onboarding completion, rest settings, and mapped theme polarity.
 */
class RoomToDataStoreMigrator(
    private val userProfileDao: UserProfileDao,
    private val prefsDataStore: UserPreferencesDataStore
) {
    private val mutex = Mutex()

    suspend fun migrateIfNeeded() {
        mutex.withLock {
            if (prefsDataStore.current().roomPrefsMigrated) return
            val existing = userProfileDao.getProfileOnce()
            if (existing != null) {
                prefsDataStore.applyLegacyProfileMigration(
                    themeModeRaw = existing.themeMode,
                    unitSystemRaw = existing.unitSystem,
                    hasCompletedOnboarding = existing.hasCompletedOnboarding,
                    defaultRestSeconds = existing.defaultRestSeconds,
                    restTimerVibrate = existing.restTimerVibrate,
                    restTimerSound = existing.restTimerSound
                )
            } else {
                prefsDataStore.markMigrationCompleteWithoutProfile()
            }
        }
    }
}
