package com.wifilens.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.wifilens.app.data.wifi.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wifi_lens_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val onboardingCompleted: Boolean = false,
    val monitorIntervalSeconds: Int = 2,
    val autoSaveHistory: Boolean = true,
    val showGridLines: Boolean = true,
    val showOverlapZones: Boolean = true,
    val signalAlertsEnabled: Boolean = false,
    val bufferbloatLimitMb: Int = 10
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MONITOR_INTERVAL_SEC = intPreferencesKey("monitor_interval_sec")
        val AUTO_SAVE_HISTORY = booleanPreferencesKey("auto_save_history")
        val SHOW_GRID_LINES = booleanPreferencesKey("show_grid_lines")
        val SHOW_OVERLAP_ZONES = booleanPreferencesKey("show_overlap_zones")
        val SIGNAL_ALERTS_ENABLED = booleanPreferencesKey("signal_alerts_enabled")
        val BUFFERBLOAT_LIMIT_MB = intPreferencesKey("bufferbloat_limit_mb")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.key),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            monitorIntervalSeconds = (prefs[Keys.MONITOR_INTERVAL_SEC] ?: 2).coerceIn(1, 10),
            autoSaveHistory = prefs[Keys.AUTO_SAVE_HISTORY] ?: true,
            showGridLines = prefs[Keys.SHOW_GRID_LINES] ?: true,
            showOverlapZones = prefs[Keys.SHOW_OVERLAP_ZONES] ?: true,
            signalAlertsEnabled = prefs[Keys.SIGNAL_ALERTS_ENABLED] ?: false,
            bufferbloatLimitMb = (prefs[Keys.BUFFERBLOAT_LIMIT_MB] ?: 10).coerceIn(2, 50)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setMonitorIntervalSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.MONITOR_INTERVAL_SEC] = seconds.coerceIn(1, 10) }
    }

    suspend fun setAutoSaveHistory(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE_HISTORY] = enabled }
    }

    suspend fun setShowGridLines(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_GRID_LINES] = enabled }
    }

    suspend fun setShowOverlapZones(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_OVERLAP_ZONES] = enabled }
    }

    suspend fun setSignalAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIGNAL_ALERTS_ENABLED] = enabled }
    }

    suspend fun setBufferbloatLimitMb(limitMb: Int) {
        context.dataStore.edit { it[Keys.BUFFERBLOAT_LIMIT_MB] = limitMb.coerceIn(2, 50) }
    }
}
