package com.wifilens.app

import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.data.wifi.SignalQuality
import com.wifilens.app.domain.ChannelAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelAnalyzerTest {

    private fun sampleNet(bssid: String, channel: Int, freq: Int, rssi: Int, width: Int = 20): ScannedNetwork {
        return ScannedNetwork(
            ssid = "Test-$channel",
            isHidden = false,
            bssid = bssid,
            rssiDbm = rssi,
            signalPercent = 70,
            signalQuality = SignalQuality.GOOD,
            frequencyMhz = freq,
            band = FrequencyBand.fromFrequencyMhz(freq),
            channel = channel,
            channelWidthMhz = width,
            security = "WPA2-Personal",
            capabilities = "[WPA2-PSK-CCMP][ESS]",
            timestampMillis = 1000L
        )
    }

    @Test
    fun analyze24Ghz_prefersClearNonOverlappingChannel() {
        val nets = listOf(
            sampleNet("00:11:22:33:44:01", 1, 2412, -52),
            sampleNet("00:11:22:33:44:02", 2, 2417, -58),
            sampleNet("00:11:22:33:44:03", 6, 2437, -55)
        )
        val result = ChannelAnalyzer.analyze(nets, FrequencyBand.BAND_2_4_GHZ)
        assertEquals(3, result.visibleNetworkCount)
        assertEquals(11, result.bestChannels.first())
    }

    @Test
    fun analyzeEmpty_returnsClearDisclaimer() {
        val result = ChannelAnalyzer.analyze(emptyList(), FrequencyBand.BAND_5_GHZ)
        assertEquals(0, result.visibleNetworkCount)
        assertTrue(result.disclaimer.contains("visible broadcast"))
    }
}
