package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.local.FavoriteNetworkEntity
import com.wifilens.app.data.local.ScanSessionEntity
import com.wifilens.app.data.repository.HistoryRepository
import com.wifilens.app.domain.CsvExporter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val sessions: List<ScanSessionEntity> = emptyList(),
    val favorites: List<FavoriteNetworkEntity> = emptyList()
)

class HistoryViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        historyRepository.sessions,
        historyRepository.favorites
    ) { sessions, favorites ->
        HistoryUiState(sessions = sessions, favorites = favorites)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            historyRepository.deleteSession(sessionId)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            historyRepository.clearAllSessions()
        }
    }

    fun removeFavorite(bssid: String) {
        viewModelScope.launch {
            historyRepository.removeFavorite(bssid)
        }
    }

    suspend fun buildCsvExport(): String {
        val recent = historyRepository.getRecentNetworks()
        return CsvExporter.export(recent)
    }
}
