package com.wifilens.app.data.wifi

enum class FrequencyBand(val label: String) {
    BAND_2_4_GHZ("2.4 GHz"),
    BAND_5_GHZ("5 GHz"),
    BAND_6_GHZ("6 GHz"),
    UNKNOWN("Unknown");

    companion object {
        fun fromFrequencyMhz(frequencyMhz: Int): FrequencyBand = when (frequencyMhz) {
            in 2400..2495 -> BAND_2_4_GHZ
            in 5150..5925 -> BAND_5_GHZ
            in 5926..7125 -> BAND_6_GHZ
            else -> UNKNOWN
        }
    }
}

enum class SignalQuality(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    WEAK("Weak"),
    VERY_WEAK("Very Weak"),
    UNAVAILABLE("Unavailable")
}

data class ScannedNetwork(
    val ssid: String,
    val isHidden: Boolean,
    val bssid: String,
    val rssiDbm: Int,
    val signalPercent: Int,
    val signalQuality: SignalQuality,
    val frequencyMhz: Int,
    val band: FrequencyBand,
    val channel: Int?,
    val channelWidthMhz: Int?,
    val security: String,
    val capabilities: String,
    val timestampMillis: Long,
    val isFavorite: Boolean = false
)

data class ConnectedWifiInfo(
    val isConnected: Boolean,
    val ssid: String?,
    val bssid: String?,
    val rssiDbm: Int?,
    val signalPercent: Int?,
    val signalQuality: SignalQuality,
    val frequencyMhz: Int?,
    val band: FrequencyBand,
    val channel: Int?,
    val linkSpeedMbps: Int?,
    val txLinkSpeedMbps: Int?,
    val rxLinkSpeedMbps: Int?,
    val ipAddress: String?,
    val gatewayAddress: String?,
    val dnsServers: List<String>,
    val security: String?,
    val wifiStandard: String?,
    val capabilitiesSummary: String?,
    val isRestricted: Boolean = false,
    val restrictionNote: String? = null
)

data class WifiEnvironmentState(
    val hasHardwareWifi: Boolean = true,
    val isWifiEnabled: Boolean = false,
    val isLocationServiceEnabled: Boolean = false,
    val hasScanPermission: Boolean = false,
    val isScanning: Boolean = false,
    val isThrottled: Boolean = false,
    val throttleMessage: String? = null,
    val supports6Ghz: Boolean = false,
    val supports5Ghz: Boolean = true,
    val lastScanTimeMillis: Long? = null,
    val statusMessage: String? = null
)

data class SignalSample(
    val timestampMillis: Long,
    val rssiDbm: Int
)

data class DiagnosticItem(
    val id: String,
    val title: String,
    val status: DiagnosticStatus,
    val detail: String,
    val latencyMs: Long? = null
)

enum class DiagnosticStatus {
    IDLE,
    RUNNING,
    PASS,
    WARNING,
    FAIL
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Follow system"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}
