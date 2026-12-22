package com.wifilens.app.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.DiagnosticItem
import com.wifilens.app.data.wifi.DiagnosticStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

class DiagnosticsRepository(private val context: Context) {

    suspend fun checkLocalConnectivity(info: ConnectedWifiInfo): DiagnosticItem =
        withContext(Dispatchers.IO) {
            if (!info.isConnected) {
                return@withContext DiagnosticItem(
                    id = "local",
                    title = "Local WiFi Connectivity",
                    status = DiagnosticStatus.FAIL,
                    detail = info.restrictionNote ?: "Not connected to a WiFi network."
                )
            }
            val ip = info.ipAddress
            if (ip.isNullOrBlank()) {
                DiagnosticItem(
                    id = "local",
                    title = "Local WiFi Connectivity",
                    status = DiagnosticStatus.WARNING,
                    detail = "Connected to WiFi, but Android did not expose a local IP address."
                )
            } else {
                DiagnosticItem(
                    id = "local",
                    title = "Local WiFi Connectivity",
                    status = DiagnosticStatus.PASS,
                    detail = "Assigned local IP $ip${info.linkSpeedMbps?.let { " • Link $it Mbps" } ?: ""}"
                )
            }
        }

    suspend fun checkGatewayReachability(gateway: String?): DiagnosticItem =
        withContext(Dispatchers.IO) {
            if (gateway.isNullOrBlank()) {
                return@withContext DiagnosticItem(
                    id = "gateway",
                    title = "Gateway Reachability",
                    status = DiagnosticStatus.WARNING,
                    detail = "No default gateway address exposed by the current connection."
                )
            }
            val start = System.currentTimeMillis()
            val reachable = try {
                InetAddress.getByName(gateway).isReachable(2000)
            } catch (_: Exception) {
                false
            }
            val elapsed = System.currentTimeMillis() - start
            if (reachable) {
                DiagnosticItem(
                    id = "gateway",
                    title = "Gateway Reachability",
                    status = DiagnosticStatus.PASS,
                    detail = "Gateway $gateway responded.",
                    latencyMs = elapsed
                )
            } else {
                // Fallback TCP probe on port 80/443/53 since ICMP may be blocked on some routers
                val tcpLatency = probeTcpPorts(gateway, listOf(80, 443, 53), timeoutMs = 1500)
                if (tcpLatency != null) {
                    DiagnosticItem(
                        id = "gateway",
                        title = "Gateway Reachability",
                        status = DiagnosticStatus.PASS,
                        detail = "Gateway $gateway accepted a TCP probe (ICMP blocked or restricted).",
                        latencyMs = tcpLatency
                    )
                } else {
                    DiagnosticItem(
                        id = "gateway",
                        title = "Gateway Reachability",
                        status = DiagnosticStatus.WARNING,
                        detail = "Gateway $gateway did not respond to ICMP or standard TCP probes."
                    )
                }
            }
        }

    suspend fun checkDnsResolution(): DiagnosticItem = withContext(Dispatchers.IO) {
        val host = "dns.google"
        val start = System.currentTimeMillis()
        return@withContext try {
            val resolved = InetAddress.getAllByName(host)
            val elapsed = System.currentTimeMillis() - start
            val firstIp = resolved.firstOrNull()?.hostAddress
            if (firstIp != null) {
                DiagnosticItem(
                    id = "dns",
                    title = "DNS Resolution",
                    status = DiagnosticStatus.PASS,
                    detail = "Resolved $host → $firstIp",
                    latencyMs = elapsed
                )
            } else {
                DiagnosticItem(
                    id = "dns",
                    title = "DNS Resolution",
                    status = DiagnosticStatus.FAIL,
                    detail = "DNS returned no addresses for $host."
                )
            }
        } catch (e: Exception) {
            DiagnosticItem(
                id = "dns",
                title = "DNS Resolution",
                status = DiagnosticStatus.FAIL,
                detail = "Could not resolve $host: ${e.message ?: "Unknown error"}"
            )
        }
    }

    suspend fun checkInternetStatus(): DiagnosticItem = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@withContext DiagnosticItem(
                id = "internet",
                title = "Internet Connectivity",
                status = DiagnosticStatus.WARNING,
                detail = "Connectivity service unavailable."
            )
        val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val isValidated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val captivePortal = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true

        when {
            captivePortal -> DiagnosticItem(
                id = "internet",
                title = "Internet Connectivity",
                status = DiagnosticStatus.WARNING,
                detail = "Captive portal detected. Sign-in may be required in your browser."
            )
            hasInternet && isValidated -> DiagnosticItem(
                id = "internet",
                title = "Internet Connectivity",
                status = DiagnosticStatus.PASS,
                detail = "Android reports validated internet access."
            )
            hasInternet -> DiagnosticItem(
                id = "internet",
                title = "Internet Connectivity",
                status = DiagnosticStatus.WARNING,
                detail = "Network declares internet capability but is not yet validated."
            )
            else -> DiagnosticItem(
                id = "internet",
                title = "Internet Connectivity",
                status = DiagnosticStatus.FAIL,
                detail = "No internet connectivity reported by Android."
            )
        }
    }

    suspend fun measureLatency(): DiagnosticItem = withContext(Dispatchers.IO) {
        val targets = listOf("1.1.1.1" to 443, "8.8.8.8" to 443)
        for ((host, port) in targets) {
            val rtt = probeTcpPorts(host, listOf(port), timeoutMs = 2000)
            if (rtt != null) {
                val quality = when {
                    rtt < 40 -> "Low latency"
                    rtt < 100 -> "Moderate latency"
                    else -> "High latency"
                }
                return@withContext DiagnosticItem(
                    id = "latency",
                    title = "TCP Latency Check",
                    status = if (rtt < 150) DiagnosticStatus.PASS else DiagnosticStatus.WARNING,
                    detail = "$quality to $host:$port",
                    latencyMs = rtt
                )
            }
        }
        DiagnosticItem(
            id = "latency",
            title = "TCP Latency Check",
            status = DiagnosticStatus.FAIL,
            detail = "Could not complete TCP handshake to public latency endpoints."
        )
    }

    private fun probeTcpPorts(host: String, ports: List<Int>, timeoutMs: Int): Long? {
        for (port in ports) {
            val start = System.currentTimeMillis()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), timeoutMs)
                }
                return System.currentTimeMillis() - start
            } catch (_: Exception) {
                // Try next port
            }
        }
        return null
    }
}
