package com.wifilens.app.data.wifi

import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.os.Build
import java.net.Inet4Address
import java.net.InetAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/**
 * Pure, deterministic helpers for converting IEEE 802.11 / Android WiFi readings
 * without inventing or fabricating missing information.
 */
object WifiUtils {

    fun rssiToPercent(rssiDbm: Int): Int {
        return when {
            rssiDbm >= -50 -> 100
            rssiDbm <= -100 -> 0
            else -> ((rssiDbm + 100) * 2).coerceIn(0, 100)
        }
    }

    fun rssiToQuality(rssiDbm: Int?): SignalQuality {
        if (rssiDbm == null) return SignalQuality.UNAVAILABLE
        return when {
            rssiDbm >= -55 -> SignalQuality.EXCELLENT
            rssiDbm >= -67 -> SignalQuality.GOOD
            rssiDbm >= -75 -> SignalQuality.FAIR
            rssiDbm >= -85 -> SignalQuality.WEAK
            else -> SignalQuality.VERY_WEAK
        }
    }

    /**
     * Converts center frequency in MHz to IEEE 802.11 channel number.
     * Returns null when the frequency does not map cleanly to a standard channel.
     */
    fun frequencyToChannel(frequencyMhz: Int): Int? = when {
        frequencyMhz == 2484 -> 14
        frequencyMhz in 2412..2472 && (frequencyMhz - 2412) % 5 == 0 -> ((frequencyMhz - 2412) / 5) + 1
        frequencyMhz in 5170..5825 && (frequencyMhz - 5000) % 5 == 0 -> (frequencyMhz - 5000) / 5
        frequencyMhz in 5955..7115 && (frequencyMhz - 5950) % 5 == 0 -> (frequencyMhz - 5950) / 5
        frequencyMhz == 5935 -> 2
        else -> null
    }

    fun channelWidthToMhz(channelWidth: Int): Int? = when (channelWidth) {
        ScanResult.CHANNEL_WIDTH_20MHZ -> 20
        ScanResult.CHANNEL_WIDTH_40MHZ -> 40
        ScanResult.CHANNEL_WIDTH_80MHZ -> 80
        ScanResult.CHANNEL_WIDTH_160MHZ -> 160
        ScanResult.CHANNEL_WIDTH_80MHZ_PLUS_MHZ -> 160
        else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            channelWidth == ScanResult.CHANNEL_WIDTH_320MHZ
        ) {
            320
        } else {
            null
        }
    }

    fun parseSecurity(capabilities: String): String {
        if (capabilities.isBlank()) return "Unknown"
        val upper = capabilities.uppercase()
        val hasWpa3 = upper.contains("SAE") || upper.contains("WPA3")
        val hasWpa2 = upper.contains("WPA2") || (upper.contains("RSN") && !hasWpa3 && !hasOwe)
        val hasWpa = upper.contains("WPA-") || upper.contains("[WPA]")
        val hasWep = upper.contains("WEP")
        val hasOwe = upper.contains("OWE")
        val hasEap = upper.contains("EAP")

        return when {
            hasWpa3 && hasWpa2 && hasEap -> "WPA2/WPA3-Enterprise"
            hasWpa3 && hasWpa2 -> "WPA2/WPA3-Personal"
            hasWpa3 && hasEap -> "WPA3-Enterprise"
            hasWpa3 -> "WPA3-Personal"
            hasWpa2 && hasEap -> "WPA2-Enterprise"
            hasWpa2 && hasWpa -> "WPA/WPA2-Personal"
            hasWpa2 -> "WPA2-Personal"
            hasWpa -> "WPA"
            hasOwe -> "Enhanced Open (OWE)"
            hasWep -> "WEP (Legacy)"
            upper.contains("ESS") -> "Open"
            else -> "Unknown"
        }
    }

    fun wifiStandardLabel(standard: Int): String? = when (standard) {
        ScanResult.WIFI_STANDARD_LEGACY -> "802.11a/b/g"
        ScanResult.WIFI_STANDARD_11N -> "Wi-Fi 4 (802.11n)"
        ScanResult.WIFI_STANDARD_11AC -> "Wi-Fi 5 (802.11ac)"
        ScanResult.WIFI_STANDARD_11AX -> "Wi-Fi 6 (802.11ax)"
        ScanResult.WIFI_STANDARD_11AD -> "WiGig (802.11ad)"
        else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            standard == ScanResult.WIFI_STANDARD_11BE
        ) {
            "Wi-Fi 7 (802.11be)"
        } else {
            null
        }
    }

    fun securityTypeLabel(wifiInfo: WifiInfo): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return when (wifiInfo.currentSecurityType) {
            WifiInfo.SECURITY_TYPE_OPEN -> "Open"
            WifiInfo.SECURITY_TYPE_WEP -> "WEP (Legacy)"
            WifiInfo.SECURITY_TYPE_PSK -> "WPA2-Personal"
            WifiInfo.SECURITY_TYPE_EAP -> "WPA2-Enterprise"
            WifiInfo.SECURITY_TYPE_SAE -> "WPA3-Personal"
            WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE -> "WPA3-Enterprise"
            WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT -> "WPA3-Enterprise 192-bit"
            WifiInfo.SECURITY_TYPE_OWE -> "Enhanced Open (OWE)"
            WifiInfo.SECURITY_TYPE_WAPI_PSK -> "WAPI-PSK"
            WifiInfo.SECURITY_TYPE_WAPI_CERT -> "WAPI-CERT"
            WifiInfo.SECURITY_TYPE_PASSPOINT_R1_R2 -> "Passpoint"
            WifiInfo.SECURITY_TYPE_PASSPOINT_R3 -> "Passpoint R3"
            else -> null
        }
    }

    fun cleanSsid(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim().removePrefix("\"").removeSuffix("\"")
        if (trimmed.isBlank() || trimmed.equals("<unknown ssid>", ignoreCase = true)) return null
        return trimmed
    }

    fun cleanBssid(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        if (trimmed == "02:00:00:00:00:00") return null
        return trimmed
    }

    fun intIpToString(ip: Int): String? {
        if (ip == 0) return null
        return try {
            val bytes = ByteBuffer.allocate(4)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(ip)
                .array()
            InetAddress.getByAddress(bytes).hostAddress
        } catch (_: Exception) {
            null
        }
    }

    fun firstIpv4(addresses: List<InetAddress>): String? {
        return addresses.firstOrNull { it is Inet4Address }?.hostAddress
            ?: addresses.firstOrNull()?.hostAddress
    }

    fun calculateStabilityScore(samples: List<SignalSample>): Int? {
        if (samples.size < 2) return null
        val avg = samples.map { it.rssiDbm }.average()
        val variance = samples.map { (it.rssiDbm - avg) * (it.rssiDbm - avg) }.average()
        val stdDev = kotlin.math.sqrt(variance)
        // 0 dB stdDev => 100%, 15 dB stdDev => 0%
        return (100.0 - (stdDev * (100.0 / 15.0))).roundToInt().coerceIn(0, 100)
    }

    fun formatDbm(rssiDbm: Int?): String = if (rssiDbm != null) "$rssiDbm dBm" else "—"
}
