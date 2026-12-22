package com.wifilens.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifilens.app.data.local.PreferencesManager
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.domain.ChannelAnalysisSummary
import com.wifilens.app.domain.ChannelAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChannelsUiState(
    val selectedBand: FrequencyBand = FrequencyBand.BAND_2_4_GHZ,
    val supports6Ghz: Boolean = false,
    val showOverlapZones: Boolean = true,
    val bandNetworks: List<ScannedNetwork> = emptyList(),
    val analysis: ChannelAnalysisSummary = ChannelAnalyzer.analyze(emptyList(), FrequencyBand.BAND_2_4_GHZ)
)

class ChannelsViewModel(
    private val wifiRepository: WifiRepository,
    preferencesManager: PreferencesManager
) : ViewModel() {

    private val _selectedBand = MutableStateFlow(FrequencyBand.BAND_2_4_GHZ)

    val uiState: StateFlow<ChannelsUiState> = combine(
        wifiRepository.networks,
        wifiRepository.environment,
        _selectedBand,
        preferencesManager.preferences
    ) { networks, env, band, prefs ->
        val effectiveBand = if (band == FrequencyBand.BAND_6_GHZ && !env.supports6Ghz) {
            FrequencyBand.BAND_5_GHZ
        } else {
            band
        }
        val filtered = networks.filter { it.band == effectiveBand }
        ChannelsUiState(
            selectedBand = effectiveBand,
            supports6Ghz = env.supports6Ghz,
            showOverlapZones = prefs.showOverlapZones,
            bandNetworks = filtered,
            analysis = ChannelAnalyzer.analyze(networks, effectiveBand)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChannelsUiState()
    )

    fun selectBand(band: FrequencyBand) {
        _selectedBand.value = band
    }

    fun triggerScan() {
        viewModelScope.launch {
            wifiRepository.triggerScan()
        }
    }
}
