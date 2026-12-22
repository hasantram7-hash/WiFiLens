package com.wifilens.app.ui.viewmodels

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DiscoveredServiceDevice(
    val serviceName: String,
    val serviceType: String,
    val hostAddress: String?,
    val port: Int?
)

data class DeviceDiscoveryUiState(
    val isScanning: Boolean = false,
    val devices: List<DiscoveredServiceDevice> = emptyList(),
    val selectedServiceType: String = "_http._tcp.",
    val statusMessage: String? = null
)

/**
 * Permitted local network service discovery using Android's native NsdManager (mDNS/DNS-SD).
 * Only discovers devices that actively advertise mDNS services on the current WiFi subnet.
 */
class DeviceDiscoveryViewModel(
    context: Context
) : ViewModel() {

    private val nsdManager = context.applicationContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private var activeListener: NsdManager.DiscoveryListener? = null

    private val _uiState = MutableStateFlow(DeviceDiscoveryUiState())
    val uiState: StateFlow<DeviceDiscoveryUiState> = _uiState.asStateFlow()

    val supportedServiceTypes = listOf(
        "_http._tcp." to "HTTP",
        "_googlecast._tcp." to "Cast",
        "_ipp._tcp." to "Printers",
        "_airplay._tcp." to "AirPlay"
    )

    fun selectServiceType(serviceType: String) {
        stopDiscovery()
        _uiState.update { it.copy(selectedServiceType = serviceType, devices = emptyList(), statusMessage = null) }
    }

    fun startDiscovery() {
        val manager = nsdManager ?: run {
            _uiState.update { it.copy(statusMessage = "Local NSD service is unavailable on this device.") }
            return
        }
        stopDiscovery()
        _uiState.update { it.copy(isScanning = true, devices = emptyList(), statusMessage = "Listening for mDNS services…") }

        val serviceType = _uiState.value.selectedServiceType
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {
                _uiState.update { it.copy(isScanning = true, statusMessage = "Scanning $regType on local WiFi…") }
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                try {
                    @Suppress("DEPRECATION")
                    manager.resolveService(service, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                            addOrUpdateDevice(
                                DiscoveredServiceDevice(
                                    serviceName = info.serviceName,
                                    serviceType = info.serviceType,
                                    hostAddress = null,
                                    port = null
                                )
                            )
                        }

                        override fun onServiceResolved(info: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val ip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                info.hostAddresses.firstOrNull()?.hostAddress
                            } else {
                                info.host?.hostAddress
                            }
                            addOrUpdateDevice(
                                DiscoveredServiceDevice(
                                    serviceName = info.serviceName,
                                    serviceType = info.serviceType,
                                    hostAddress = ip,
                                    port = info.port.takeIf { it > 0 }
                                )
                            )
                        }
                    })
                } catch (_: Exception) {
                    addOrUpdateDevice(
                        DiscoveredServiceDevice(
                            serviceName = service.serviceName,
                            serviceType = service.serviceType,
                            hostAddress = null,
                            port = null
                        )
                    )
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                _uiState.update { current ->
                    current.copy(devices = current.devices.filterNot { it.serviceName == service.serviceName })
                }
            }

            override fun onDiscoveryStopped(serviceType: String) {
                _uiState.update { it.copy(isScanning = false, statusMessage = "Discovery stopped.") }
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                _uiState.update { it.copy(isScanning = false, statusMessage = "Failed to start discovery (code $errorCode).") }
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                _uiState.update { it.copy(isScanning = false) }
            }
        }
        activeListener = listener
        try {
            manager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (e: Exception) {
            _uiState.update { it.copy(isScanning = false, statusMessage = e.message ?: "Discovery unavailable.") }
        }
    }

    fun stopDiscovery() {
        val listener = activeListener ?: return
        activeListener = null
        try {
            nsdManager?.stopServiceDiscovery(listener)
        } catch (_: Exception) {
            // Listener may already be stopped
        }
        _uiState.update { it.copy(isScanning = false) }
    }

    private fun addOrUpdateDevice(device: DiscoveredServiceDevice) {
        _uiState.update { current ->
            val filtered = current.devices.filterNot { it.serviceName == device.serviceName }
            current.copy(devices = (filtered + device).sortedBy { it.serviceName.lowercase() })
        }
    }

    override fun onCleared() {
        stopDiscovery()
        super.onCleared()
    }
}
