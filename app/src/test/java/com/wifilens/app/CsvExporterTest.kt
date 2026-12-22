package com.wifilens.app

import com.wifilens.app.data.local.ScannedNetworkEntity
import com.wifilens.app.domain.CsvExporter
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {

    @Test
    fun export_escapesCommasAndQuotes() {
        val entity = ScannedNetworkEntity(
            id = 1,
            sessionId = 1,
            ssid = "Cafe, \"North\"",
            isHidden = false,
            bssid = "AA:BB:CC:DD:EE:FF",
            rssiDbm = -64,
            frequencyMhz = 2437,
            band = "2.4 GHz",
            channel = 6,
            channelWidthMhz = 20,
            security = "WPA2-Personal",
            capabilities = "[WPA2-PSK-CCMP][ESS]",
            timestampMillis = 1700000000000L
        )
        val csv = CsvExporter.export(listOf(entity))
        assertTrue(csv.contains("Timestamp (ISO-8601),SSID"))
        assertTrue(csv.contains("\"Cafe, \"\"North\"\"\""))
    }
}
