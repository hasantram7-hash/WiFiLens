package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.data.wifi.WifiEnvironmentState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NetworkSortOrder(val label: String) {
    SIGNAL_DESC("Strongest"),
    SSID_ASC("Name A–Z"),
    CHANNEL_ASC("Channel"),
    SECURITY("Security")
}

enum class BandFilter(val label: String) {
    ALL("All"),
    BAND_2_4("2.4 GHz"),
    BAND_5("5 GHz"),
    BAND_6("6 GHz"),
    FAVORITES("Favorites")
}

data class ScannerUiState(
    val networks: List<ScannedNetwork> = emptyList(),
    val environment: WifiEnvironmentState = WifiEnvironmentState(),
    val searchQuery: String = "",
    val sortOrder: NetworkSortOrder = NetworkSortOrder.SIGNAL_DESC,
    val bandFilter: BandFilter = BandFilter.ALL,
    val showOpenOnly: Boolean = false
)

class ScannerViewModel(
    private val wifiRepository: WifiRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortOrder = MutableStateFlow(NetworkSortOrder.SIGNAL_DESC)
    private val _bandFilter = MutableStateFlow(BandFilter.ALL)
    private val _showOpenOnly = MutableStateFlow(false)

    val uiState: StateFlow<ScannerUiState> = combine(
        wifiRepository.networks,
        wifiRepository.environment,
        _searchQuery,
        _sortOrder,
        combine(_bandFilter, _showOpenOnly) { b, o -> b to o }
    ) { networks, env, query, sort, (bandFilter, openOnly) ->
        val filtered = filterAndSort(networks, query, bandFilter, openOnly, sort)
        ScannerUiState(
            networks = filtered,
            environment = env,
            searchQuery = query,
            sortOrder = sort,
            bandFilter = bandFilter,
            showOpenOnly = openOnly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScannerUiState(environment = wifiRepository.environment.value)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSortOrderChange(order: NetworkSortOrder) {
        _sortOrder.value = order
    }

    fun onBandFilterChange(filter: BandFilter) {
        _bandFilter.value = filter
    }

    fun onToggleOpenOnly() {
        _showOpenOnly.value = !_showOpenOnly.value
    }

    fun triggerScan() {
        viewModelScope.launch {
            wifiRepository.triggerScan()
        }
    }

    fun toggleFavorite(network: ScannedNetwork) {
        viewModelScope.launch {
            wifiRepository.toggleFavorite(network)
        }
    }

    companion object {
        fun filterAndSort(
            networks: List<ScannedNetwork>,
            query: String,
            bandFilter: BandFilter,
            openOnly: Boolean,
            sortOrder: NetworkSortOrder
        ): List<ScannedNetwork> {
            val trimmed = query.trim().lowercase()
            val filtered = networks.filter { net ->
                val matchesQuery = trimmed.isEmpty() ||
                    net.ssid.lowercase().contains(trimmed) ||
                    net.bssid.lowercase().contains(trimmed) ||
                    net.security.lowercase().contains(trimmed)
                val matchesBand = when (bandFilter) {
                    BandFilter.ALL -> true
                    BandFilter.BAND_2_4 -> net.band == FrequencyBand.BAND_2_4_GHZ
                    BandFilter.BAND_5 -> net.band == FrequencyBand.BAND_5_GHZ
                    BandFilter.BAND_6 -> net.band == FrequencyBand.BAND_6_GHZ
                    BandFilter.FAVORITES -> net.isFavorite
                }
                val matchesOpen = !openOnly || net.security.contains("Open", ignoreCase = true)
                matchesQuery && matchesBand && matchesOpen
            }

            return when (sortOrder) {
                NetworkSortOrder.SIGNAL_DESC -> filtered.sortedByDescending { it.rssiDbm }
                NetworkSortOrder.SSID_ASC -> filtered.sortedBy { it.ssid.lowercase() }
                NetworkSortOrder.CHANNEL_ASC -> filtered.sortedWith(compareBy(nullsLast()) { it.channel })
                NetworkSortOrder.SECURITY -> filtered.sortedBy { it.security.lowercase() }
            }
        }
    }
}
