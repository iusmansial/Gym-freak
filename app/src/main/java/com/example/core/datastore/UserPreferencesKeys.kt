package com.example.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Canonical DataStore preference keys stored under `kinetiq_prefs`. */
object UserPreferencesKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val UNIT_SYSTEM = stringPreferencesKey("unit_system")
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
    val REST_TIMER_VIBRATE = booleanPreferencesKey("rest_timer_vibrate")
    val REST_TIMER_SOUND = booleanPreferencesKey("rest_timer_sound")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")

    // Process-death resilient rest timer persistence
    val REST_TIMER_END_EPOCH_MS = longPreferencesKey("rest_timer_end_epoch_ms")
    val REST_TIMER_TOTAL_SEC = intPreferencesKey("rest_timer_total_sec")
    val REST_TIMER_PAUSED_REMAINING_SEC = intPreferencesKey("rest_timer_paused_remaining_sec")
    val REST_TIMER_IS_PAUSED = booleanPreferencesKey("rest_timer_is_paused")
    val REST_TIMER_LABEL = stringPreferencesKey("rest_timer_label")

    // One-time atomic Room v4 -> DataStore migration sentinel
    val ROOM_PREFS_MIGRATED = booleanPreferencesKey("room_prefs_migrated")
}
