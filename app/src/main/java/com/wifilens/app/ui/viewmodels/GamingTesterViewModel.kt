package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.GamingToolkitRepository
import com.wifilens.app.data.repository.TcpProbeResult
import com.wifilens.app.domain.GamingMetrics
import com.wifilens.app.domain.GamingStabilityResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PingTarget(
    val label: String,
    val host: String,
    val port: Int,
    val isCustom: Boolean = false
)

data class GamingTesterUiState(
    val targets: List<PingTarget> = listOf(
        PingTarget("Cloudflare Edge", "1.1.1.1", 443),
        PingTarget("Google Public DNS", "8.8.8.8", 53),
        PingTarget("Quad9 Resolver", "9.9.9.9", 53)
    ),
    val selectedTargetIndex: Int = 0,
    val customHostInput: String = "",
    val customPortInput: String = "443",
    val isTesting: Boolean = false,
    val latestResult: TcpProbeResult? = null,
    val stability: GamingStabilityResult? = null,
    val errorMessage: String? = null
)

class GamingTesterViewModel(
    private val gamingToolkitRepository: GamingToolkitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GamingTesterUiState())
    val uiState: StateFlow<GamingTesterUiState> = _uiState.asStateFlow()

    fun selectTarget(index: Int) {
        if (index in _uiState.value.targets.indices) {
            _uiState.update { it.copy(selectedTargetIndex = index, errorMessage = null) }
        }
    }

    fun onCustomHostChange(value: String) {
        _uiState.update { it.copy(customHostInput = value, errorMessage = null) }
    }

    fun onCustomPortChange(value: String) {
        _uiState.update { it.copy(customPortInput = value.filter(Char::isDigit).take(5), errorMessage = null) }
    }

    fun addCustomTarget() {
        val host = _uiState.value.customHostInput.trim()
        val port = _uiState.value.customPortInput.toIntOrNull()
        if (host.isEmpty() || host.contains(" ")) {
            _uiState.update { it.copy(errorMessage = "Enter a valid hostname or IP address.") }
            return
        }
        if (port == null || port !in 1..65535) {
            _uiState.update { it.copy(errorMessage = "Port must be between 1 and 65535.") }
            return
        }
        val newTarget = PingTarget(label = host, host = host, port = port, isCustom = true)
        _uiState.update { current ->
            val updated = current.targets + newTarget
            current.copy(
                targets = updated,
                selectedTargetIndex = updated.lastIndex,
                customHostInput = "",
                errorMessage = null
            )
        }
    }

    fun removeCustomTarget(index: Int) {
        _uiState.update { current ->
            if (index !in current.targets.indices || !current.targets[index].isCustom) return@update current
            val updated = current.targets.toMutableList().also { it.removeAt(index) }
            val newIndex = current.selectedTargetIndex.coerceAtMost(updated.lastIndex).coerceAtLeast(0)
            current.copy(targets = updated, selectedTargetIndex = newIndex)
        }
    }

    fun runTest() {
        if (_uiState.value.isTesting) return
        val target = _uiState.value.targets.getOrNull(_uiState.value.selectedTargetIndex) ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isTesting = true, errorMessage = null) }
            val result = gamingToolkitRepository.probeTcpTarget(target.host, target.port, samples = 5)
            val stability = GamingMetrics.calculateStabilityScore(
                latencyMs = result.avgMs,
                jitterMs = result.jitterMs,
                packetLossPercent = result.packetLossPercent,
                signalStabilityPercent = null
            )
            _uiState.update {
                it.copy(
                    isTesting = false,
                    latestResult = result,
                    stability = stability,
                    errorMessage = if (result.avgMs == null) {
                        "No TCP response from ${target.host}:${target.port}. Check network connectivity or firewall."
                    } else null
                )
            }
        }
    }
}
