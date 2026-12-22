package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.DiagnosticsRepository
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.DiagnosticItem
import com.wifilens.app.data.wifi.DiagnosticStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiagnosticsUiState(
    val isRunning: Boolean = false,
    val items: List<DiagnosticItem> = defaultItems(),
    val lastRunMillis: Long? = null
) {
    companion object {
        fun defaultItems() = listOf(
            DiagnosticItem("local", "Local WiFi Connectivity", DiagnosticStatus.IDLE, "Not tested yet"),
            DiagnosticItem("gateway", "Gateway Reachability", DiagnosticStatus.IDLE, "Not tested yet"),
            DiagnosticItem("dns", "DNS Resolution", DiagnosticStatus.IDLE, "Not tested yet"),
            DiagnosticItem("internet", "Internet Connectivity", DiagnosticStatus.IDLE, "Not tested yet"),
            DiagnosticItem("latency", "TCP Latency Check", DiagnosticStatus.IDLE, "Not tested yet")
        )
    }
}

class DiagnosticsViewModel(
    private val wifiRepository: WifiRepository,
    private val diagnosticsRepository: DiagnosticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiagnosticsUiState())
    val uiState: StateFlow<DiagnosticsUiState> = _uiState.asStateFlow()

    fun runDiagnostics() {
        if (_uiState.value.isRunning) return
        viewModelScope.launch {
            wifiRepository.refreshConnectionAndState()
            val connected = wifiRepository.connectedWifi.value

            _uiState.value = _uiState.value.copy(
                isRunning = true,
                items = DiagnosticsUiState.defaultItems().map {
                    it.copy(status = DiagnosticStatus.RUNNING, detail = "Running check…")
                }
            )

            updateItem(diagnosticsRepository.checkLocalConnectivity(connected))
            updateItem(diagnosticsRepository.checkGatewayReachability(connected.gatewayAddress))
            updateItem(diagnosticsRepository.checkDnsResolution())
            updateItem(diagnosticsRepository.checkInternetStatus())
            updateItem(diagnosticsRepository.measureLatency())

            _uiState.value = _uiState.value.copy(
                isRunning = false,
                lastRunMillis = System.currentTimeMillis()
            )
        }
    }

    private fun updateItem(result: DiagnosticItem) {
        val current = _uiState.value.items.toMutableList()
        val index = current.indexOfFirst { it.id == result.id }
        if (index >= 0) {
            current[index] = result
            _uiState.value = _uiState.value.copy(items = current)
        }
    }
}
