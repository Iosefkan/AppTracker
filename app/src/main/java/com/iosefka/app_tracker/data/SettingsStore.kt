package com.iosefka.app_tracker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore("settings")

/** Global app settings (onboarding + daily reset time). Language lives in [com.iosefka.app_tracker.util.LocaleManager]. */
class SettingsStore(private val context: Context) {

    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding_complete")
        val resetHour = intPreferencesKey("reset_hour")
        val resetMinute = intPreferencesKey("reset_minute")
    }

    val onboardingComplete: Flow<Boolean> =
        context.settingsDataStore.data.map { it[Keys.onboarding] ?: false }

    val resetHour: Flow<Int> =
        context.settingsDataStore.data.map { it[Keys.resetHour] ?: DEFAULT_RESET_HOUR }

    val resetMinute: Flow<Int> =
        context.settingsDataStore.data.map { it[Keys.resetMinute] ?: DEFAULT_RESET_MINUTE }

    suspend fun setOnboardingComplete(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.onboarding] = value }
    }

    suspend fun setResetTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit {
            it[Keys.resetHour] = hour.coerceIn(0, 23)
            it[Keys.resetMinute] = minute.coerceIn(0, 59)
        }
    }

    companion object {
        const val DEFAULT_RESET_HOUR = 0
        const val DEFAULT_RESET_MINUTE = 0
    }
}
