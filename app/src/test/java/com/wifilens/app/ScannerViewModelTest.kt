package com.wifilens.app

import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.data.wifi.SignalQuality
import com.wifilens.app.ui.viewmodels.BandFilter
import com.wifilens.app.ui.viewmodels.NetworkSortOrder
import com.wifilens.app.ui.viewmodels.ScannerViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class ScannerViewModelTest {

    private val items = listOf(
        ScannedNetwork(
            ssid = "Office_5G",
            isHidden = false,
            bssid = "01:02:03:04:05:06",
            rssiDbm = -55,
            signalPercent = 90,
            signalQuality = SignalQuality.EXCELLENT,
            frequencyMhz = 5180,
            band = FrequencyBand.BAND_5_GHZ,
            channel = 36,
            channelWidthMhz = 80,
            security = "WPA3-Personal",
            capabilities = "[RSN-SAE-CCMP][ESS]",
            timestampMillis = 1L,
            isFavorite = true
        ),
        ScannedNetwork(
            ssid = "Guest_Open",
            isHidden = false,
            bssid = "11:22:33:44:55:66",
            rssiDbm = -76,
            signalPercent = 48,
            signalQuality = SignalQuality.WEAK,
            frequencyMhz = 2412,
            band = FrequencyBand.BAND_2_4_GHZ,
            channel = 1,
            channelWidthMhz = 20,
            security = "Open",
            capabilities = "[ESS]",
            timestampMillis = 1L,
            isFavorite = false
        )
    )

    @Test
    fun filterAndSort_filtersByBandAndOpenOnly() {
        val fiveGhz = ScannerViewModel.filterAndSort(items, "", BandFilter.BAND_5, false, NetworkSortOrder.SIGNAL_DESC)
        assertEquals(1, fiveGhz.size)
        assertEquals("Office_5G", fiveGhz.first().ssid)

        val openOnly = ScannerViewModel.filterAndSort(items, "", BandFilter.ALL, true, NetworkSortOrder.SIGNAL_DESC)
        assertEquals(1, openOnly.size)
        assertEquals("Guest_Open", openOnly.first().ssid)

        val favorites = ScannerViewModel.filterAndSort(items, "", BandFilter.FAVORITES, false, NetworkSortOrder.SIGNAL_DESC)
        assertEquals(1, favorites.size)
        assertEquals("Office_5G", favorites.first().ssid)
    }

    @Test
    fun filterAndSort_sortsByChannelAndName() {
        val byChannel = ScannerViewModel.filterAndSort(items, "", BandFilter.ALL, false, NetworkSortOrder.CHANNEL_ASC)
        assertEquals("Guest_Open", byChannel.first().ssid)

        val byName = ScannerViewModel.filterAndSort(items, "", BandFilter.ALL, false, NetworkSortOrder.SSID_ASC)
        assertEquals("Guest_Open", byName.first().ssid)
    }
}
