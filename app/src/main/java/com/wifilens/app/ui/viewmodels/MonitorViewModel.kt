package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.local.PreferencesManager
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.SignalSample
import com.wifilens.app.data.wifi.WifiUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MonitorUiState(
    val isPaused: Boolean = false,
    val samples: List<SignalSample> = emptyList(),
    val connected: ConnectedWifiInfo,
    val minRssi: Int? = null,
    val maxRssi: Int? = null,
    val avgRssi: Int? = null,
    val lastDelta: Int? = null,
    val stabilityScore: Int? = null,
    val showGridLines: Boolean = true,
    val intervalSeconds: Int = 2
)

class MonitorViewModel(
    private val wifiRepository: WifiRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _isPaused = MutableStateFlow(false)
    private val _samples = MutableStateFlow<List<SignalSample>>(emptyList())

    val uiState: StateFlow<MonitorUiState> = combine(
        _isPaused,
        _samples,
        wifiRepository.connectedWifi,
        preferencesManager.preferences
    ) { paused, samples, connected, prefs ->
        val values = samples.map { it.rssiDbm }
        val delta = if (samples.size >= 2) {
            samples.last().rssiDbm - samples[samples.lastIndex - 1].rssiDbm
        } else {
            null
        }
        MonitorUiState(
            isPaused = paused,
            samples = samples,
            connected = connected,
            minRssi = values.minOrNull(),
            maxRssi = values.maxOrNull(),
            avgRssi = if (values.isNotEmpty()) values.average().toInt() else null,
            lastDelta = delta,
            stabilityScore = WifiUtils.calculateStabilityScore(samples),
            showGridLines = prefs.showGridLines,
            intervalSeconds = prefs.monitorIntervalSeconds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonitorUiState(connected = wifiRepository.connectedWifi.value)
    )

    init {
        startSamplingLoop()
    }

    private fun startSamplingLoop() {
        viewModelScope.launch {
            while (isActive) {
                if (!_isPaused.value) {
                    wifiRepository.refreshConnectionAndState()
                    val rssi = wifiRepository.connectedWifi.value.rssiDbm
                    if (rssi != null) {
                        val updated = (_samples.value + SignalSample(System.currentTimeMillis(), rssi))
                            .takeLast(MAX_SAMPLES)
                        _samples.value = updated
                    }
                }
                val intervalSec = preferencesManager.preferences.first().monitorIntervalSeconds
                delay(intervalSec * 1_000L)
            }
        }
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
    }

    fun clearHistory() {
        _samples.value = emptyList()
    }

    companion object {
        private const val MAX_SAMPLES = 60
    }
}
