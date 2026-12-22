package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.local.PreferencesManager
import com.wifilens.app.data.local.UserPreferences
import com.wifilens.app.data.wifi.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setMonitorInterval(seconds: Int) {
        viewModelScope.launch { preferencesManager.setMonitorIntervalSeconds(seconds) }
    }

    fun setAutoSaveHistory(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setAutoSaveHistory(enabled) }
    }

    fun setShowGridLines(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setShowGridLines(enabled) }
    }

    fun setShowOverlapZones(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setShowOverlapZones(enabled) }
    }

    fun setSignalAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setSignalAlertsEnabled(enabled) }
    }
}
