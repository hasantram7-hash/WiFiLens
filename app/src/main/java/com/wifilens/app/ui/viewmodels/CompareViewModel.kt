package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.HistoryRepository
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.data.wifi.WifiUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CompareUiState(
    val availableNetworks: List<ScannedNetwork> = emptyList(),
    val selectedBssids: Set<String> = emptySet()
)

class CompareViewModel(
    wifiRepository: WifiRepository,
    historyRepository: HistoryRepository
) : ViewModel() {

    private val _selectedBssids = MutableStateFlow<Set<String>>(emptySet())

    val uiState: StateFlow<CompareUiState> = combine(
        wifiRepository.networks,
        historyRepository.recentNetworks,
        _selectedBssids
    ) { live, stored, selected ->
        val byBssid = LinkedHashMap<String, ScannedNetwork>()
        for (n in live) {
            byBssid[n.bssid] = n
        }
        for (entity in stored) {
            if (!byBssid.containsKey(entity.bssid)) {
                byBssid[entity.bssid] = ScannedNetwork(
                    ssid = entity.ssid,
                    isHidden = entity.isHidden,
                    bssid = entity.bssid,
                    rssiDbm = entity.rssiDbm,
                    signalPercent = WifiUtils.rssiToPercent(entity.rssiDbm),
                    signalQuality = WifiUtils.rssiToQuality(entity.rssiDbm),
                    frequencyMhz = entity.frequencyMhz,
                    band = FrequencyBand.fromFrequencyMhz(entity.frequencyMhz),
                    channel = entity.channel,
                    channelWidthMhz = entity.channelWidthMhz,
                    security = entity.security,
                    capabilities = entity.capabilities,
                    timestampMillis = entity.timestampMillis
                )
            }
        }
        val list = byBssid.values.sortedByDescending { it.rssiDbm }
        CompareUiState(
            availableNetworks = list,
            selectedBssids = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CompareUiState()
    )

    fun toggleSelection(bssid: String) {
        val current = _selectedBssids.value.toMutableSet()
        if (current.contains(bssid)) {
            current.remove(bssid)
        } else if (current.size < 4) {
            current.add(bssid)
        }
        _selectedBssids.value = current
    }

    fun clearSelection() {
        _selectedBssids.value = emptySet()
    }
}
