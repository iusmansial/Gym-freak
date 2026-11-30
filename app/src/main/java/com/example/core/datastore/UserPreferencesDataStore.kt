package com.example.core.datastore

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.kinetiqPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kinetiq_prefs"
)

/** Immutable snapshot of app preferences and persisted rest timer state. */
@Immutable
data class UserPreferences(
    val themePolarity: ThemePolarity = ThemePolarity.DARK,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val hasCompletedOnboarding: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val restTimerVibrate: Boolean = true,
    val restTimerSound: Boolean = true,
    val keepScreenOn: Boolean = true,
    val restTimerEndEpochMs: Long = 0L,
    val restTimerTotalSec: Int = 90,
    val restTimerPausedRemainingSec: Int = 0,
    val restTimerIsPaused: Boolean = false,
    val restTimerLabel: String = "",
    val roomPrefsMigrated: Boolean = false
)

/** DataStore-backed atomic store replacing preference columns on Room's `user_profile`. */
class UserPreferencesDataStore(
    private val dataStore: DataStore<Preferences>
) {
    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs.toUserPreferences() }

    suspend fun current(): UserPreferences = preferencesFlow.first()

    suspend fun setThemePolarity(polarity: ThemePolarity) {
        dataStore.edit { it[UserPreferencesKeys.THEME_MODE] = polarity.name }
    }

    suspend fun setUnitSystem(unitSystem: UnitSystem) {
        dataStore.edit { it[UserPreferencesKeys.UNIT_SYSTEM] = unitSystem.name }
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        dataStore.edit { it[UserPreferencesKeys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[UserPreferencesKeys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateTimerSettings(defaultRestSeconds: Int, vibrate: Boolean, sound: Boolean) {
        dataStore.edit { prefs ->
            prefs[UserPreferencesKeys.DEFAULT_REST_SECONDS] = defaultRestSeconds.coerceIn(15, 600)
            prefs[UserPreferencesKeys.REST_TIMER_VIBRATE] = vibrate
            prefs[UserPreferencesKeys.REST_TIMER_SOUND] = sound
        }
    }

    suspend fun saveActiveRestTimer(
        endEpochMs: Long,
        totalSeconds: Int,
        pausedRemainingSeconds: Int,
        isPaused: Boolean,
        label: String
    ) {
        dataStore.edit { prefs ->
            prefs[UserPreferencesKeys.REST_TIMER_END_EPOCH_MS] = endEpochMs
            prefs[UserPreferencesKeys.REST_TIMER_TOTAL_SEC] = totalSeconds
            prefs[UserPreferencesKeys.REST_TIMER_PAUSED_REMAINING_SEC] = pausedRemainingSeconds
            prefs[UserPreferencesKeys.REST_TIMER_IS_PAUSED] = isPaused
            prefs[UserPreferencesKeys.REST_TIMER_LABEL] = label
        }
    }

    suspend fun clearRestTimer() {
        dataStore.edit { prefs ->
            prefs[UserPreferencesKeys.REST_TIMER_END_EPOCH_MS] = 0L
            prefs[UserPreferencesKeys.REST_TIMER_PAUSED_REMAINING_SEC] = 0
            prefs[UserPreferencesKeys.REST_TIMER_IS_PAUSED] = false
            prefs[UserPreferencesKeys.REST_TIMER_LABEL] = ""
        }
    }

    suspend fun applyLegacyProfileMigration(
        themeModeRaw: String,
        unitSystemRaw: String,
        hasCompletedOnboarding: Boolean,
        defaultRestSeconds: Int,
        restTimerVibrate: Boolean,
        restTimerSound: Boolean
    ) {
        dataStore.edit { prefs ->
            if (prefs[UserPreferencesKeys.ROOM_PREFS_MIGRATED] == true) return@edit
            prefs[UserPreferencesKeys.THEME_MODE] = ThemePolarity.fromStored(themeModeRaw).name
            prefs[UserPreferencesKeys.UNIT_SYSTEM] = UnitSystem.fromStored(unitSystemRaw).name
            prefs[UserPreferencesKeys.HAS_COMPLETED_ONBOARDING] = hasCompletedOnboarding
            prefs[UserPreferencesKeys.DEFAULT_REST_SECONDS] = defaultRestSeconds.coerceIn(15, 600)
            prefs[UserPreferencesKeys.REST_TIMER_VIBRATE] = restTimerVibrate
            prefs[UserPreferencesKeys.REST_TIMER_SOUND] = restTimerSound
            prefs[UserPreferencesKeys.KEEP_SCREEN_ON] = true
            prefs[UserPreferencesKeys.ROOM_PREFS_MIGRATED] = true
        }
    }

    suspend fun markMigrationCompleteWithoutProfile() {
        dataStore.edit { prefs ->
            if (prefs[UserPreferencesKeys.ROOM_PREFS_MIGRATED] == true) return@edit
            prefs[UserPreferencesKeys.THEME_MODE] = prefs[UserPreferencesKeys.THEME_MODE] ?: ThemePolarity.DARK.name
            prefs[UserPreferencesKeys.UNIT_SYSTEM] = prefs[UserPreferencesKeys.UNIT_SYSTEM] ?: UnitSystem.METRIC.name
            prefs[UserPreferencesKeys.HAS_COMPLETED_ONBOARDING] =
                prefs[UserPreferencesKeys.HAS_COMPLETED_ONBOARDING] ?: false
            prefs[UserPreferencesKeys.KEEP_SCREEN_ON] = prefs[UserPreferencesKeys.KEEP_SCREEN_ON] ?: true
            prefs[UserPreferencesKeys.ROOM_PREFS_MIGRATED] = true
        }
    }

    suspend fun resetAll() {
        dataStore.edit { prefs ->
            prefs.clear()
            prefs[UserPreferencesKeys.ROOM_PREFS_MIGRATED] = true
            prefs[UserPreferencesKeys.THEME_MODE] = ThemePolarity.DARK.name
            prefs[UserPreferencesKeys.KEEP_SCREEN_ON] = true
        }
    }

    private fun Preferences.toUserPreferences(): UserPreferences = UserPreferences(
        themePolarity = ThemePolarity.fromStored(this[UserPreferencesKeys.THEME_MODE]),
        unitSystem = UnitSystem.fromStored(this[UserPreferencesKeys.UNIT_SYSTEM]),
        hasCompletedOnboarding = this[UserPreferencesKeys.HAS_COMPLETED_ONBOARDING] ?: false,
        defaultRestSeconds = this[UserPreferencesKeys.DEFAULT_REST_SECONDS] ?: 90,
        restTimerVibrate = this[UserPreferencesKeys.REST_TIMER_VIBRATE] ?: true,
        restTimerSound = this[UserPreferencesKeys.REST_TIMER_SOUND] ?: true,
        keepScreenOn = this[UserPreferencesKeys.KEEP_SCREEN_ON] ?: true,
        restTimerEndEpochMs = this[UserPreferencesKeys.REST_TIMER_END_EPOCH_MS] ?: 0L,
        restTimerTotalSec = this[UserPreferencesKeys.REST_TIMER_TOTAL_SEC] ?: 90,
        restTimerPausedRemainingSec = this[UserPreferencesKeys.REST_TIMER_PAUSED_REMAINING_SEC] ?: 0,
        restTimerIsPaused = this[UserPreferencesKeys.REST_TIMER_IS_PAUSED] ?: false,
        restTimerLabel = this[UserPreferencesKeys.REST_TIMER_LABEL] ?: "",
        roomPrefsMigrated = this[UserPreferencesKeys.ROOM_PREFS_MIGRATED] ?: false
    )
}
