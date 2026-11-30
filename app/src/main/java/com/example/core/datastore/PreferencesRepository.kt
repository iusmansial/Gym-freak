package com.example.core.datastore

import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import kotlinx.coroutines.flow.Flow

/** Clean domain-facing preference repository interface for feature ViewModels. */
interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun currentPreferences(): UserPreferences
    suspend fun setThemePolarity(polarity: ThemePolarity)
    suspend fun setUnitSystem(unitSystem: UnitSystem)
    suspend fun setHasCompletedOnboarding(completed: Boolean)
    suspend fun setKeepScreenOn(enabled: Boolean)
    suspend fun updateTimerSettings(defaultRestSeconds: Int, vibrate: Boolean, sound: Boolean)
    suspend fun saveActiveRestTimer(
        endEpochMs: Long,
        totalSeconds: Int,
        pausedRemainingSeconds: Int,
        isPaused: Boolean,
        label: String
    )
    suspend fun clearRestTimer()
    suspend fun resetAll()
}

/** DataStore-backed implementation of [PreferencesRepository]. */
class DataStorePreferencesRepository(
    private val store: UserPreferencesDataStore
) : PreferencesRepository {
    override val preferencesFlow: Flow<UserPreferences> = store.preferencesFlow
    override suspend fun currentPreferences(): UserPreferences = store.current()
    override suspend fun setThemePolarity(polarity: ThemePolarity) = store.setThemePolarity(polarity)
    override suspend fun setUnitSystem(unitSystem: UnitSystem) = store.setUnitSystem(unitSystem)
    override suspend fun setHasCompletedOnboarding(completed: Boolean) = store.setHasCompletedOnboarding(completed)
    override suspend fun setKeepScreenOn(enabled: Boolean) = store.setKeepScreenOn(enabled)
    override suspend fun updateTimerSettings(defaultRestSeconds: Int, vibrate: Boolean, sound: Boolean) =
        store.updateTimerSettings(defaultRestSeconds, vibrate, sound)
    override suspend fun saveActiveRestTimer(
        endEpochMs: Long,
        totalSeconds: Int,
        pausedRemainingSeconds: Int,
        isPaused: Boolean,
        label: String
    ) = store.saveActiveRestTimer(endEpochMs, totalSeconds, pausedRemainingSeconds, isPaused, label)
    override suspend fun clearRestTimer() = store.clearRestTimer()
    override suspend fun resetAll() = store.resetAll()
}
