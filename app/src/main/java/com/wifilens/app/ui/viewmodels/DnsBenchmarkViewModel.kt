package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.GamingToolkitRepository
import com.wifilens.app.domain.DnsBenchmarkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DnsBenchmarkUiState(
    val isRunning: Boolean = false,
    val results: List<DnsBenchmarkResult> = emptyList(),
    val fastestProvider: String? = null,
    val lastRunTimestamp: Long? = null,
    val errorMessage: String? = null
)

class DnsBenchmarkViewModel(
    private val gamingToolkitRepository: GamingToolkitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DnsBenchmarkUiState())
    val uiState: StateFlow<DnsBenchmarkUiState> = _uiState.asStateFlow()

    fun runBenchmark(attempts: Int = 5) {
        if (_uiState.value.isRunning) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRunning = true, errorMessage = null) }
            try {
                val results = gamingToolkitRepository.benchmarkDnsResolvers(attempts = attempts)
                    .sortedBy { it.avgMs ?: Double.MAX_VALUE }
                val fastest = results.firstOrNull { it.avgMs != null }?.providerName
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        results = results,
                        fastestProvider = fastest,
                        lastRunTimestamp = System.currentTimeMillis()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        errorMessage = e.message ?: "Unable to complete DNS benchmark."
                    )
                }
            }
        }
    }
}
