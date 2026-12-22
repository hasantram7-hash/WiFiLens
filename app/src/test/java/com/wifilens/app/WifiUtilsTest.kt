package com.wifilens.app

import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.SignalQuality
import com.wifilens.app.data.wifi.SignalSample
import com.wifilens.app.data.wifi.WifiUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WifiUtilsTest {

    @Test
    fun rssiToPercent_mapsBoundsAndMidpoints() {
        assertEquals(100, WifiUtils.rssiToPercent(-30))
        assertEquals(100, WifiUtils.rssiToPercent(-50))
        assertEquals(60, WifiUtils.rssiToPercent(-70))
        assertEquals(0, WifiUtils.rssiToPercent(-100))
        assertEquals(0, WifiUtils.rssiToPercent(-115))
    }

    @Test
    fun rssiToQuality_classifiesAccurately() {
        assertEquals(SignalQuality.EXCELLENT, WifiUtils.rssiToQuality(-45))
        assertEquals(SignalQuality.GOOD, WifiUtils.rssiToQuality(-62))
        assertEquals(SignalQuality.FAIR, WifiUtils.rssiToQuality(-72))
        assertEquals(SignalQuality.WEAK, WifiUtils.rssiToQuality(-80))
        assertEquals(SignalQuality.VERY_WEAK, WifiUtils.rssiToQuality(-92))
        assertEquals(SignalQuality.UNAVAILABLE, WifiUtils.rssiToQuality(null))
    }

    @Test
    fun frequencyToChannel_mapsAllBands() {
        assertEquals(1, WifiUtils.frequencyToChannel(2412))
        assertEquals(6, WifiUtils.frequencyToChannel(2437))
        assertEquals(11, WifiUtils.frequencyToChannel(2462))
        assertEquals(14, WifiUtils.frequencyToChannel(2484))
        assertEquals(36, WifiUtils.frequencyToChannel(5180))
        assertEquals(149, WifiUtils.frequencyToChannel(5745))
        assertEquals(1, WifiUtils.frequencyToChannel(5955))
        assertNull(WifiUtils.frequencyToChannel(1234))
    }

    @Test
    fun bandFromFrequency_detects24_5_6() {
        assertEquals(FrequencyBand.BAND_2_4_GHZ, FrequencyBand.fromFrequencyMhz(2437))
        assertEquals(FrequencyBand.BAND_5_GHZ, FrequencyBand.fromFrequencyMhz(5180))
        assertEquals(FrequencyBand.BAND_6_GHZ, FrequencyBand.fromFrequencyMhz(6115))
        assertEquals(FrequencyBand.UNKNOWN, FrequencyBand.fromFrequencyMhz(900))
    }

    @Test
    fun parseSecurity_handlesCommonCapabilities() {
        assertEquals("WPA2/WPA3-Personal", WifiUtils.parseSecurity("[WPA2-PSK-CCMP][RSN-SAE-CCMP][ESS]"))
        assertEquals("WPA3-Personal", WifiUtils.parseSecurity("[RSN-SAE-CCMP][ESS]"))
        assertEquals("WPA2-Personal", WifiUtils.parseSecurity("[WPA2-PSK-CCMP][ESS]"))
        assertEquals("Enhanced Open (OWE)", WifiUtils.parseSecurity("[RSN-OWE-CCMP][ESS]"))
        assertEquals("Open", WifiUtils.parseSecurity("[ESS]"))
    }

    @Test
    fun cleanSsid_and_bssid_filterPlaceholders() {
        assertEquals("HomeNet", WifiUtils.cleanSsid("\"HomeNet\""))
        assertNull(WifiUtils.cleanSsid("<unknown ssid>"))
        assertNull(WifiUtils.cleanSsid("   "))
        assertNull(WifiUtils.cleanBssid("02:00:00:00:00:00"))
        assertEquals("AA:BB:CC:DD:EE:FF", WifiUtils.cleanBssid("AA:BB:CC:DD:EE:FF"))
    }

    @Test
    fun stabilityScore_reflectsVariance() {
        assertNull(WifiUtils.calculateStabilityScore(emptyList()))
        val flat = listOf(SignalSample(1, -60), SignalSample(2, -60), SignalSample(3, -60))
        assertEquals(100, WifiUtils.calculateStabilityScore(flat))
    }
}
