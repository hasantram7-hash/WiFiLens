package com.wifilens.app.data.repository

import com.wifilens.app.domain.DnsBenchmarkResult
import com.wifilens.app.domain.GamingMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class TcpProbeResult(
    val host: String,
    val port: Int,
    val avgMs: Double?,
    val minMs: Long?,
    val maxMs: Long?,
    val jitterMs: Double?,
    val packetLossPercent: Double,
    val method: String = "TCP handshake (not in-game UDP)"
)

class GamingToolkitRepository {

    /**
     * Benchmarks public DNS resolvers using repeated TCP/53 handshakes so it remains
     * completely permitted on Android without altering system DNS settings.
     */
    suspend fun benchmarkDnsResolvers(attempts: Int = 5): List<DnsBenchmarkResult> =
        withContext(Dispatchers.IO) {
            val resolvers = listOf(
                "Cloudflare" to "1.1.1.1",
                "Google Public DNS" to "8.8.8.8",
                "Quad9" to "9.9.9.9"
            )
            resolvers.map { (name, ip) ->
                val timings = mutableListOf<Long>()
                repeat(attempts) {
                    val ms = tcpConnectMs(ip, 53, timeoutMs = 1500)
                    if (ms != null) timings += ms
                }
                GamingMetrics.buildDnsSummary(name, ip, timings, attempts)
            }
        }

    /**
     * Probes a user-supplied or verified host/port using bounded TCP handshakes.
     * Clearly labeled as TCP handshake time — never equated to in-game UDP latency.
     */
    suspend fun probeTcpTarget(host: String, port: Int, samples: Int = 5): TcpProbeResult =
        withContext(Dispatchers.IO) {
            val timings = mutableListOf<Long>()
            repeat(samples) {
                val ms = tcpConnectMs(host, port, timeoutMs = 2000)
                if (ms != null) timings += ms
            }
            val loss = if (samples <= 0) 100.0 else ((samples - timings.size) * 100.0) / samples
            TcpProbeResult(
                host = host,
                port = port,
                avgMs = if (timings.isNotEmpty()) timings.average() else null,
                minMs = timings.minOrNull(),
                maxMs = timings.maxOrNull(),
                jitterMs = GamingMetrics.calculateJitterMs(timings),
                packetLossPercent = loss
            )
        }

    private fun tcpConnectMs(host: String, port: Int, timeoutMs: Int): Long? {
        val start = System.nanoTime()
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), timeoutMs)
            }
            (System.nanoTime() - start) / 1_000_000L
        } catch (_: Exception) {
            null
        }
    }
}
