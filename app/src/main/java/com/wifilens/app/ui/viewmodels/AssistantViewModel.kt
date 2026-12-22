package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.GamingToolkitRepository
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.domain.ChannelAnalyzer
import com.wifilens.app.domain.SmartAssistant
import com.wifilens.app.domain.SmartRecommendation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssistantUiState(
    val connected: ConnectedWifiInfo,
    val recommendations: List<SmartRecommendation> = emptyList(),
    val isCheckingLatency: Boolean = false,
    val measuredLatencyMs: Double? = null,
    val measuredJitterMs: Double? = null
)

class AssistantViewModel(
    private val wifiRepository: WifiRepository,
    private val gamingToolkitRepository: GamingToolkitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState(connected = wifiRepository.connectedWifi.value))
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(wifiRepository.connectedWifi, wifiRepository.networks) { connected, nearby ->
                val summary = if (nearby.isNotEmpty()) ChannelAnalyzer.analyze(nearby, connected.band) else null
                connected to summary
            }.collect { (connected, summary) ->
                val current = _uiState.value
                val recs = SmartAssistant.generate(
                    connected = connected,
                    channelSummary = summary,
                    latencyMs = current.measuredLatencyMs,
                    jitterMs = current.measuredJitterMs
                )
                _uiState.update { it.copy(connected = connected, recommendations = recs) }
            }
        }
    }

    fun runQuickCheck() {
        if (_uiState.value.isCheckingLatency) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLatency = true) }
            val probe = gamingToolkitRepository.probeTcpTarget("1.1.1.1", 53, samples = 4)
            val connected = wifiRepository.connectedWifi.value
            val nearby = wifiRepository.networks.value
            val summary = if (nearby.isNotEmpty()) ChannelAnalyzer.analyze(nearby, connected.band) else null
            val recs = SmartAssistant.generate(
                connected = connected,
                channelSummary = summary,
                latencyMs = probe.avgMs,
                jitterMs = probe.jitterMs
            )
            _uiState.update {
                it.copy(
                    isCheckingLatency = false,
                    measuredLatencyMs = probe.avgMs,
                    measuredJitterMs = probe.jitterMs,
                    recommendations = recs
                )
            }
        }
    }
}
