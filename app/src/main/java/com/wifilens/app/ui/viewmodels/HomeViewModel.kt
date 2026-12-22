package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.GamingToolkitRepository
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.WifiEnvironmentState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val connected: ConnectedWifiInfo,
    val environment: WifiEnvironmentState,
    val nearbyCount: Int = 0,
    val pingMs: Int? = null,
    val jitterMs: Double? = null,
    val isMeasuringPing: Boolean = false
)

class HomeViewModel(
    private val wifiRepository: WifiRepository,
    private val gamingToolkit: GamingToolkitRepository = GamingToolkitRepository()
) : ViewModel() {

    private val _pingMs = MutableStateFlow<Int?>(null)
    private val _jitterMs = MutableStateFlow<Double?>(null)
    private val _isMeasuringPing = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        wifiRepository.connectedWifi,
        wifiRepository.environment,
        wifiRepository.networks,
        combine(_pingMs, _jitterMs, _isMeasuringPing) { p, j, m -> Triple(p, j, m) }
    ) { connected, env, networks, (ping, jitter, measuring) ->
        HomeUiState(
            connected = connected,
            environment = env,
            nearbyCount = networks.size,
            pingMs = ping,
            jitterMs = jitter,
            isMeasuringPing = measuring
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            connected = wifiRepository.connectedWifi.value,
            environment = wifiRepository.environment.value
        )
    )

    init {
        measurePingAndJitter()
    }

    fun refresh() {
        viewModelScope.launch {
            wifiRepository.refreshConnectionAndState()
            wifiRepository.triggerScan()
            measurePingAndJitter()
        }
    }

    fun measurePingAndJitter() {
        if (_isMeasuringPing.value) return
        viewModelScope.launch {
            _isMeasuringPing.value = true
            val result = gamingToolkit.probeTcpTarget("1.1.1.1", 53, samples = 4)
            _pingMs.value = result.avgMs?.toInt()
            _jitterMs.value = result.jitterMs
            _isMeasuringPing.value = false
        }
    }

    fun refreshCacheOnly() {
        viewModelScope.launch {
            wifiRepository.refreshFromCache(saveToHistory = false)
        }
    }
}
