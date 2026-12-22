package com.wifilens.app.domain

import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import kotlin.math.abs

data class ChannelCongestion(
    val channel: Int,
    val directCount: Int,
    val overlappingCount: Int,
    val congestionScore: Int, // 0..100 estimate based solely on visible broadcast scan data
    val recommendationLabel: String
)

data class ChannelAnalysisSummary(
    val band: FrequencyBand,
    val channels: List<ChannelCongestion>,
    val bestChannels: List<Int>,
    val visibleNetworkCount: Int,
    val disclaimer: String
)

object ChannelAnalyzer {

    val CHANNELS_2_4_GHZ = (1..13).toList()
    val NON_OVERLAPPING_2_4 = listOf(1, 6, 11)
    val CHANNELS_5_GHZ = listOf(36, 40, 44, 48, 52, 56, 60, 64, 100, 104, 108, 112, 116, 120, 124, 128, 132, 136, 140, 144, 149, 153, 157, 161, 165)
    val CHANNELS_6_GHZ = listOf(1, 5, 9, 13, 17, 21, 25, 29, 33, 37, 41, 45, 49, 53, 57, 61, 65, 69, 73, 77, 81, 85, 89, 93)

    private const val DISCLAIMER =
        "Estimates reflect visible broadcast networks only. Hidden or non-broadcasting networks and non-WiFi interference cannot be observed."

    fun analyze(networks: List<ScannedNetwork>, band: FrequencyBand): ChannelAnalysisSummary {
        val bandNetworks = networks.filter { it.band == band && it.channel != null }
        val channelList = when (band) {
            FrequencyBand.BAND_2_4_GHZ -> CHANNELS_2_4_GHZ
            FrequencyBand.BAND_5_GHZ -> CHANNELS_5_GHZ
            FrequencyBand.BAND_6_GHZ -> CHANNELS_6_GHZ
            FrequencyBand.UNKNOWN -> emptyList()
        }

        if (channelList.isEmpty()) {
            return ChannelAnalysisSummary(band, emptyList(), emptyList(), 0, DISCLAIMER)
        }

        val results = channelList.map { ch ->
            var direct = 0
            var overlapping = 0
            var rawWeight = 0.0

            for (net in bandNetworks) {
                val netCh = net.channel ?: continue
                val signalWeight = ((net.rssiDbm + 100).coerceIn(5, 70)) / 70.0
                if (netCh == ch) {
                    direct++
                    rawWeight += signalWeight * 1.0
                } else if (band == FrequencyBand.BAND_2_4_GHZ) {
                    val dist = abs(netCh - ch)
                    val span = if ((net.channelWidthMhz ?: 20) >= 40) 8 else 4
                    if (dist < span) {
                        overlapping++
                        rawWeight += signalWeight * (1.0 - (dist.toDouble() / span.toDouble()))
                    }
                } else {
                    val width = net.channelWidthMhz ?: 20
                    val halfSpanChannels = when {
                        width >= 160 -> 14
                        width >= 80 -> 6
                        width >= 40 -> 2
                        else -> 0
                    }
                    if (halfSpanChannels > 0 && abs(netCh - ch) <= halfSpanChannels) {
                        overlapping++
                        rawWeight += signalWeight * 0.45
                    }
                }
            }

            val score = (rawWeight * 28.0).toInt().coerceIn(0, 100)
            val label = when {
                score == 0 -> "Clear"
                score < 35 -> "Low"
                score < 70 -> "Moderate"
                else -> "Crowded"
            }

            ChannelCongestion(
                channel = ch,
                directCount = direct,
                overlappingCount = overlapping,
                congestionScore = score,
                recommendationLabel = label
            )
        }

        val candidates = if (band == FrequencyBand.BAND_2_4_GHZ) {
            results.filter { it.channel in NON_OVERLAPPING_2_4 }
        } else {
            results
        }

        val best = candidates
            .sortedWith(compareBy<ChannelCongestion> { it.congestionScore }.thenBy { it.directCount })
            .take(3)
            .map { it.channel }

        return ChannelAnalysisSummary(
            band = band,
            channels = results,
            bestChannels = best,
            visibleNetworkCount = bandNetworks.size,
            disclaimer = DISCLAIMER
        )
    }
}
