package com.wifilens.app.domain

import com.wifilens.app.data.wifi.ConnectedWifiInfo
import com.wifilens.app.data.wifi.FrequencyBand

object SmartAssistant {

    fun generate(
        connected: ConnectedWifiInfo,
        channelSummary: ChannelAnalysisSummary?,
        latencyMs: Double? = null,
        jitterMs: Double? = null
    ): List<SmartRecommendation> {
        val list = mutableListOf<SmartRecommendation>()

        if (!connected.isConnected) {
            list += SmartRecommendation(
                title = "Connect to WiFi",
                detail = "No active WiFi connection detected.",
                reason = "Live RSSI, latency, and gaming telemetry require an active WiFi link.",
                severity = RecommendationSeverity.INFO
            )
            return list
        }

        val rssi = connected.rssiDbm
        if (rssi != null) {
            when {
                rssi < -75 -> list += SmartRecommendation(
                    title = "Move Closer to Your Router",
                    detail = "Current signal is weak ($rssi dBm).",
                    reason = "RSSI below -75 dBm commonly increases retransmissions and latency spikes.",
                    severity = RecommendationSeverity.WARNING
                )
                rssi >= -55 -> list += SmartRecommendation(
                    title = "Strong Signal Coverage",
                    detail = "Current signal is strong ($rssi dBm).",
                    reason = "RSSI of -55 dBm or better gives optimal headroom for low-latency gaming.",
                    severity = RecommendationSeverity.GOOD
                )
            }
        }

        if (connected.band == FrequencyBand.BAND_2_4_GHZ) {
            list += SmartRecommendation(
                title = "Compare 5 GHz Coverage",
                detail = "You are currently connected on 2.4 GHz.",
                reason = "2.4 GHz has wider reach but higher channel overlap and interference than 5 GHz.",
                severity = RecommendationSeverity.INFO
            )
        }

        if (channelSummary != null && channelSummary.bestChannels.isNotEmpty() && connected.channel != null) {
            val best = channelSummary.bestChannels.first()
            val curCongestion = channelSummary.channels.firstOrNull { it.channel == connected.channel }?.congestionScore ?: 0
            val bestCongestion = channelSummary.channels.firstOrNull { it.channel == best }?.congestionScore ?: 0
            if (best != connected.channel && curCongestion - bestCongestion >= 20) {
                list += SmartRecommendation(
                    title = "Consider Channel $best",
                    detail = "Channel $best appears less congested among visible networks.",
                    reason = "Estimated score on Ch $best ($bestCongestion/100) is lower than Ch ${connected.channel} ($curCongestion/100). Change channels manually in your router admin page.",
                    severity = RecommendationSeverity.INFO
                )
            }
        }

        if (latencyMs != null && latencyMs > 80) {
            list += SmartRecommendation(
                title = "Elevated Latency Detected",
                detail = "Measured TCP round-trip averaged ${latencyMs.toInt()} ms.",
                reason = "Values above 80 ms can feel sluggish in fast-paced multiplayer games.",
                severity = RecommendationSeverity.WARNING
            )
        }

        if (jitterMs != null && jitterMs > 20) {
            list += SmartRecommendation(
                title = "High Jitter Variation",
                detail = "Measured jitter is ${jitterMs.toInt()} ms.",
                reason = "Jitter above 20 ms often indicates wireless contention or bufferbloat under load.",
                severity = RecommendationSeverity.WARNING
            )
        }

        if (list.isEmpty()) {
            list += SmartRecommendation(
                title = "Network Looks Balanced",
                detail = "No obvious RF or connectivity issues detected in current readings.",
                reason = "Run Diagnostics, DNS Benchmark, or a consented Bufferbloat test for deeper insight.",
                severity = RecommendationSeverity.GOOD
            )
        }

        return list
    }
}
