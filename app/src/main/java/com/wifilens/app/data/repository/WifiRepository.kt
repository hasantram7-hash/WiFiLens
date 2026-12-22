package com.wifilens.app.data.repository

import android.content.Context
import com.wifilens.app.data.local.FavoriteNetworkEntity
import com.wifilens.app.data.local.PreferencesManager
import com.wifilens.app.data.local.ScanDao
import com.wifilens.app.data.local.ScanSessionEntity
import com.wifilens.app.data.local.ScannedNetworkEntity
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.ScanTriggerResult
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.data.wifi.WifiEnvironmentState
import com.wifilens.app.data.wifi.WifiPermissionHelper
import com.wifilens.app.data.wifi.WifiScannerDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class WifiRepository(
    private val context: Context,
    private val dataSource: WifiScannerDataSource,
    private val scanDao: ScanDao,
    private val preferencesManager: PreferencesManager
) {
    private val _environment = MutableStateFlow(buildEnvironmentState())
    val environment: StateFlow<WifiEnvironmentState> = _environment.asStateFlow()

    private val _connectedWifi = MutableStateFlow(dataSource.readConnectedWifiInfo())
    val connectedWifi: StateFlow<ConnectedWifiInfo> = _connectedWifi.asStateFlow()

    private val _networks = MutableStateFlow<List<ScannedNetwork>>(emptyList())
    val networks: StateFlow<List<ScannedNetwork>> = _networks.asStateFlow()

    private var favoriteBssids: Set<String> = emptySet()

    fun updateFavoriteBssids(bssids: Set<String>) {
        favoriteBssids = bssids
        _networks.value = _networks.value.map { it.copy(isFavorite = bssids.contains(it.bssid)) }
    }

    fun observeScanTrigger() = dataSource.observeScanTrigger()

    fun observeConnectivityChanges() = dataSource.observeConnectivityChanges()

    fun refreshConnectionAndState() {
        _connectedWifi.value = dataSource.readConnectedWifiInfo()
        val prev = _environment.value
        _environment.value = buildEnvironmentState().copy(
            isScanning = prev.isScanning,
            isThrottled = prev.isThrottled,
            throttleMessage = prev.throttleMessage,
            lastScanTimeMillis = prev.lastScanTimeMillis,
            statusMessage = prev.statusMessage
        )
    }

    suspend fun refreshFromCache(saveToHistory: Boolean = false) {
        withContext(Dispatchers.IO) {
            val cached = dataSource.readCachedScanResults(favoriteBssids)
            _networks.value = cached
            val now = if (cached.isNotEmpty()) System.currentTimeMillis() else _environment.value.lastScanTimeMillis
            _connectedWifi.value = dataSource.readConnectedWifiInfo()
            _environment.value = buildEnvironmentState().copy(
                isScanning = false,
                isThrottled = _environment.value.isThrottled,
                throttleMessage = _environment.value.throttleMessage,
                lastScanTimeMillis = now,
                statusMessage = if (cached.isEmpty() && WifiPermissionHelper.hasScanPermission(context)) {
                    "No visible networks returned by Android yet."
                } else {
                    null
                }
            )
            if (saveToHistory && cached.isNotEmpty()) {
                val shouldSave = preferencesManager.preferences.first().autoSaveHistory
                if (shouldSave) {
                    persistScan(cached)
                }
            }
        }
    }

    suspend fun triggerScan(): ScanTriggerResult {
        val result = dataSource.requestScan()
        val base = buildEnvironmentState()
        when (result) {
            ScanTriggerResult.Started -> {
                _environment.value = base.copy(
                    isScanning = true,
                    isThrottled = false,
                    throttleMessage = null,
                    lastScanTimeMillis = base.lastScanTimeMillis,
                    statusMessage = "Scanning nearby networks…"
                )
            }
            ScanTriggerResult.Throttled -> {
                _environment.value = base.copy(
                    isScanning = false,
                    isThrottled = true,
                    throttleMessage = "Android throttled this scan request (max 4 foreground scans per 2 min on Android 9+). Showing latest cached results.",
                    lastScanTimeMillis = _environment.value.lastScanTimeMillis
                )
                refreshFromCache(saveToHistory = false)
            }
            ScanTriggerResult.WifiDisabled -> {
                _environment.value = base.copy(
                    isScanning = false,
                    statusMessage = "Turn on WiFi to scan nearby networks."
                )
            }
            ScanTriggerResult.LocationDisabled -> {
                _environment.value = base.copy(
                    isScanning = false,
                    statusMessage = "Turn on Location Services to allow WiFi scanning on this Android version."
                )
            }
            ScanTriggerResult.PermissionDenied -> {
                _environment.value = base.copy(
                    isScanning = false,
                    statusMessage = "Grant Nearby WiFi / Location permission to scan networks."
                )
            }
            ScanTriggerResult.NoHardware -> {
                _environment.value = base.copy(
                    isScanning = false,
                    statusMessage = "WiFi hardware is not available on this device."
                )
            }
            ScanTriggerResult.Failed -> {
                _environment.value = base.copy(
                    isScanning = false,
                    statusMessage = "Scan could not start. Showing latest cached results."
                )
                refreshFromCache(saveToHistory = false)
            }
        }
        return result
    }

    suspend fun onScanBroadcastReceived(updated: Boolean) {
        if (updated) {
            _environment.value = _environment.value.copy(
                isScanning = false,
                isThrottled = false,
                throttleMessage = null
            )
            refreshFromCache(saveToHistory = true)
        } else {
            _environment.value = _environment.value.copy(
                isScanning = false,
                isThrottled = true,
                throttleMessage = "Android returned cached scan results due to scan throttling or system limits."
            )
            refreshFromCache(saveToHistory = false)
        }
    }

    suspend fun toggleFavorite(network: ScannedNetwork) {
        withContext(Dispatchers.IO) {
            if (network.bssid == "Unavailable") return@withContext
            if (network.isFavorite) {
                scanDao.removeFavorite(network.bssid)
            } else {
                scanDao.addFavorite(
                    FavoriteNetworkEntity(
                        bssid = network.bssid,
                        ssid = network.ssid,
                        addedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    private suspend fun persistScan(items: List<ScannedNetwork>) {
        val now = System.currentTimeMillis()
        val session = ScanSessionEntity(
            timestampMillis = now,
            networkCount = items.size,
            strongestRssiDbm = items.maxOfOrNull { it.rssiDbm },
            connectedSsid = _connectedWifi.value.ssid
        )
        val entities = items.map { n ->
            ScannedNetworkEntity(
                sessionId = 0,
                ssid = n.ssid,
                isHidden = n.isHidden,
                bssid = n.bssid,
                rssiDbm = n.rssiDbm,
                frequencyMhz = n.frequencyMhz,
                band = n.band.label,
                channel = n.channel,
                channelWidthMhz = n.channelWidthMhz,
                security = n.security,
                capabilities = n.capabilities,
                timestampMillis = now
            )
        }
        scanDao.insertFullScan(session, entities)
    }

    private fun buildEnvironmentState(): WifiEnvironmentState {
        return WifiEnvironmentState(
            hasHardwareWifi = dataSource.hasHardwareWifi(),
            isWifiEnabled = dataSource.isWifiEnabled(),
            isLocationServiceEnabled = WifiPermissionHelper.isLocationEnabled(context),
            hasScanPermission = WifiPermissionHelper.hasScanPermission(context),
            supports5Ghz = dataSource.supports5Ghz(),
            supports6Ghz = dataSource.supports6Ghz(),
            lastScanTimeMillis = null
        )
    }
}
