package com.wifilens.app.data.wifi

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.net.Inet4Address

@Suppress("DEPRECATION")
class WifiScannerDataSource(private val context: Context) {

    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    fun hasHardwareWifi(): Boolean {
        return wifiManager != null &&
            appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI)
    }

    fun isWifiEnabled(): Boolean = try {
        wifiManager?.isWifiEnabled == true
    } catch (_: SecurityException) {
        false
    }

    fun supports5Ghz(): Boolean = try {
        wifiManager?.is5GHzBandSupported == true
    } catch (_: Exception) {
        false
    }

    fun supports6Ghz(): Boolean = try {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wifiManager?.is6GHzBandSupported == true
    } catch (_: Exception) {
        false
    }

    fun observeScanTrigger(): Flow<Boolean> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                    val updated = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
                    trySend(updated)
                }
            }
        }
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        awaitClose {
            try {
                appContext.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    fun observeConnectivityChanges(): Flow<Unit> = callbackFlow {
        val manager = connectivityManager
        if (manager == null) {
            close()
            return@callbackFlow
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(Unit)
            }

            override fun onLost(network: Network) {
                trySend(Unit)
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(Unit)
            }
        }
        try {
            manager.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
            trySend(Unit)
        }
        awaitClose {
            try {
                manager.unregisterNetworkCallback(callback)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    /**
     * Triggers an OS-level WiFi scan respecting Android scan throttling.
     * Returns true if the scan request was accepted by the OS, false if throttled/denied.
     */
    @SuppressLint("MissingPermission")
    fun requestScan(): ScanTriggerResult {
        val wm = wifiManager ?: return ScanTriggerResult.NoHardware
        if (!isWifiEnabled()) return ScanTriggerResult.WifiDisabled
        if (!WifiPermissionHelper.hasScanPermission(appContext)) {
            return ScanTriggerResult.PermissionDenied
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
            !WifiPermissionHelper.isLocationEnabled(appContext)
        ) {
            return ScanTriggerResult.LocationDisabled
        }

        return try {
            val accepted = wm.startScan()
            if (accepted) ScanTriggerResult.Started else ScanTriggerResult.Throttled
        } catch (_: SecurityException) {
            ScanTriggerResult.PermissionDenied
        } catch (_: Exception) {
            ScanTriggerResult.Failed
        }
    }

    @SuppressLint("MissingPermission")
    fun readCachedScanResults(favoriteBssids: Set<String> = emptySet()): List<ScannedNetwork> {
        val wm = wifiManager ?: return emptyList()
        if (!WifiPermissionHelper.hasScanPermission(appContext)) return emptyList()
        val now = System.currentTimeMillis()
        val rawResults: List<ScanResult> = try {
            wm.scanResults.orEmpty()
        } catch (_: SecurityException) {
            return emptyList()
        } catch (_: Exception) {
            return emptyList()
        }

        return rawResults
            .map { result ->
                val rawSsid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    result.wifiSsid?.toString()
                } else {
                    result.SSID
                }
                val cleanedSsid = WifiUtils.cleanSsid(rawSsid)
                val isHidden = cleanedSsid == null
                val bssid = WifiUtils.cleanBssid(result.BSSID) ?: "Unavailable"
                val freq = result.frequency
                val band = FrequencyBand.fromFrequencyMhz(freq)
                val capabilities = result.capabilities.orEmpty()
                val sampleTimestamp = if (result.timestamp > 0L) {
                    // Convert monotonic microsecond timestamp conservatively only if usable
                    now
                } else {
                    now
                }

                ScannedNetwork(
                    ssid = cleanedSsid ?: "Hidden Network",
                    isHidden = isHidden,
                    bssid = bssid,
                    rssiDbm = result.level,
                    signalPercent = WifiUtils.rssiToPercent(result.level),
                    signalQuality = WifiUtils.rssiToQuality(result.level),
                    frequencyMhz = freq,
                    band = band,
                    channel = WifiUtils.frequencyToChannel(freq),
                    channelWidthMhz = WifiUtils.channelWidthToMhz(result.channelWidth),
                    security = WifiUtils.parseSecurity(capabilities),
                    capabilities = capabilities,
                    timestampMillis = sampleTimestamp,
                    isFavorite = favoriteBssids.contains(bssid)
                )
            }
            .sortedByDescending { it.rssiDbm }
    }

    @SuppressLint("MissingPermission")
    fun readConnectedWifiInfo(): ConnectedWifiInfo {
        val wm = wifiManager
        val cm = connectivityManager
        if (wm == null || !hasHardwareWifi()) {
            return disconnectedInfo("This device does not expose WiFi hardware.")
        }
        if (!isWifiEnabled()) {
            return disconnectedInfo("WiFi is turned off.")
        }

        val activeNetwork = cm?.activeNetwork
        val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val isWifiTransport = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        if (!isWifiTransport) {
            return disconnectedInfo("Not connected to a WiFi network.")
        }

        val linkProperties = activeNetwork?.let { cm.getLinkProperties(it) }
        val info: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (capabilities?.transportInfo as? WifiInfo) ?: try {
                wm.connectionInfo
            } catch (_: Exception) {
                null
            }
        } else {
            try {
                wm.connectionInfo
            } catch (_: Exception) {
                null
            }
        }

        val hasFine = WifiPermissionHelper.hasFineLocation(appContext)
        val rawSsid = info?.ssid
        val ssid = WifiUtils.cleanSsid(rawSsid)
        val bssid = WifiUtils.cleanBssid(info?.bssid)
        val rssi = info?.rssi?.takeIf { it in -126..-1 }
        val freq = info?.frequency?.takeIf { it > 0 }
        val band = freq?.let { FrequencyBand.fromFrequencyMhz(it) } ?: FrequencyBand.UNKNOWN
        val channel = freq?.let { WifiUtils.frequencyToChannel(it) }

        val linkSpeed = info?.linkSpeed?.takeIf { it > 0 }
        val txSpeed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info?.txLinkSpeedMbps?.takeIf { it > 0 }
        } else {
            null
        }
        val rxSpeed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info?.rxLinkSpeedMbps?.takeIf { it > 0 }
        } else {
            null
        }

        val ipAddress = linkProperties?.linkAddresses
            ?.map { it.address }
            ?.let { WifiUtils.firstIpv4(it) }
            ?: info?.ipAddress?.let { WifiUtils.intIpToString(it) }

        val gateway = linkProperties?.routes
            ?.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
            ?.gateway?.hostAddress
            ?: linkProperties?.routes
                ?.firstOrNull { it.isDefaultRoute && it.gateway != null }
                ?.gateway?.hostAddress
            ?: wm.dhcpInfo?.gateway?.let { WifiUtils.intIpToString(it) }

        val dnsServers = linkProperties?.dnsServers
            ?.mapNotNull { it.hostAddress }
            ?.distinct()
            .orEmpty()

        val standard = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && info != null) {
            WifiUtils.wifiStandardLabel(info.wifiStandard)
        } else {
            null
        }

        val security = info?.let { WifiUtils.securityTypeLabel(it) }
        val restricted = ssid == null && !hasFine
        val restrictionNote = if (restricted) {
            "Android hides the connected SSID and BSSID without precise location permission."
        } else {
            null
        }

        val capSummary = buildList {
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) add("Internet")
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true) add("Validated")
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true) add("Captive Portal")
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true) add("Unmetered")
        }.takeIf { it.isNotEmpty() }?.joinToString(" • ")

        return ConnectedWifiInfo(
            isConnected = true,
            ssid = ssid,
            bssid = bssid,
            rssiDbm = rssi,
            signalPercent = rssi?.let { WifiUtils.rssiToPercent(it) },
            signalQuality = WifiUtils.rssiToQuality(rssi),
            frequencyMhz = freq,
            band = band,
            channel = channel,
            linkSpeedMbps = linkSpeed,
            txLinkSpeedMbps = txSpeed,
            rxLinkSpeedMbps = rxSpeed,
            ipAddress = ipAddress,
            gatewayAddress = gateway,
            dnsServers = dnsServers,
            security = security,
            wifiStandard = standard,
            capabilitiesSummary = capSummary,
            isRestricted = restricted,
            restrictionNote = restrictionNote
        )
    }

    private fun disconnectedInfo(note: String): ConnectedWifiInfo {
        return ConnectedWifiInfo(
            isConnected = false,
            ssid = null,
            bssid = null,
            rssiDbm = null,
            signalPercent = null,
            signalQuality = SignalQuality.UNAVAILABLE,
            frequencyMhz = null,
            band = FrequencyBand.UNKNOWN,
            channel = null,
            linkSpeedMbps = null,
            txLinkSpeedMbps = null,
            rxLinkSpeedMbps = null,
            ipAddress = null,
            gatewayAddress = null,
            dnsServers = emptyList(),
            security = null,
            wifiStandard = null,
            capabilitiesSummary = null,
            isRestricted = false,
            restrictionNote = note
        )
    }
}

sealed interface ScanTriggerResult {
    data object Started : ScanTriggerResult
    data object Throttled : ScanTriggerResult
    data object WifiDisabled : ScanTriggerResult
    data object LocationDisabled : ScanTriggerResult
    data object PermissionDenied : ScanTriggerResult
    data object NoHardware : ScanTriggerResult
    data object Failed : ScanTriggerResult
}
