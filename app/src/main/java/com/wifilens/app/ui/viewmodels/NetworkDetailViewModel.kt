package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.ScannedNetwork
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NetworkDetailUiState(
    val network: ScannedNetwork? = null,
    val connected: ConnectedWifiInfo,
    val isConnectedNetwork: Boolean = false
)

class NetworkDetailViewModel(
    private val wifiRepository: WifiRepository,
    private val bssid: String
) : ViewModel() {

    val uiState: StateFlow<NetworkDetailUiState> = combine(
        wifiRepository.networks,
        wifiRepository.connectedWifi
    ) { networks, connected ->
        val matched = networks.firstOrNull { it.bssid.equals(bssid, ignoreCase = true) }
        val isCurrent = connected.isConnected &&
            (connected.bssid?.equals(bssid, ignoreCase = true) == true || bssid == "current")
        NetworkDetailUiState(
            network = matched,
            connected = connected,
            isConnectedNetwork = isCurrent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NetworkDetailUiState(connected = wifiRepository.connectedWifi.value)
    )

    fun toggleFavorite() {
        val target = uiState.value.network ?: return
        viewModelScope.launch {
            wifiRepository.toggleFavorite(target)
        }
    }
}
