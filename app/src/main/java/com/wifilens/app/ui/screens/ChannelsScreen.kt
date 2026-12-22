package com.wifilens.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.data.wifi.FrequencyBand
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.domain.ChannelCongestion
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassChip
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.theme.Band24Color
import com.wifilens.app.ui.theme.Band5Color
import com.wifilens.app.ui.theme.Band6Color
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalFair
import com.wifilens.app.ui.theme.SignalVeryWeak
import com.wifilens.app.ui.viewmodels.ChannelsUiState

@Composable
fun ChannelsScreen(
    state: ChannelsUiState,
    onSelectBand: (FrequencyBand) -> Unit,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val bandColor = when (state.selectedBand) {
        FrequencyBand.BAND_2_4_GHZ -> Band24Color
        FrequencyBand.BAND_5_GHZ -> Band5Color
        FrequencyBand.BAND_6_GHZ -> Band6Color
        FrequencyBand.UNKNOWN -> g.accent
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Channel Analyzer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = g.textPrimary
                    )
                    Text(
                        text = "${state.analysis.visibleNetworkCount} visible on ${state.selectedBand.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = g.textSecondary
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh scan",
                        tint = g.accent
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip(
                    label = "2.4 GHz",
                    selected = state.selectedBand == FrequencyBand.BAND_2_4_GHZ,
                    accentColor = Band24Color,
                    onClick = { onSelectBand(FrequencyBand.BAND_2_4_GHZ) }
                )
                GlassChip(
                    label = "5 GHz",
                    selected = state.selectedBand == FrequencyBand.BAND_5_GHZ,
                    accentColor = Band5Color,
                    onClick = { onSelectBand(FrequencyBand.BAND_5_GHZ) }
                )
                if (state.supports6Ghz) {
                    GlassChip(
                        label = "6 GHz",
                        selected = state.selectedBand == FrequencyBand.BAND_6_GHZ,
                        accentColor = Band6Color,
                        onClick = { onSelectBand(FrequencyBand.BAND_6_GHZ) }
                    )
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = "Channel Overlap & Signal Curves",
                    style = MaterialTheme.typography.titleMedium,
                    color = g.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                ChannelSpectrumChart(
                    networks = state.bandNetworks,
                    band = state.selectedBand,
                    showOverlap = state.showOverlapZones,
                    accentColor = bandColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.analysis.disclaimer,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.textTertiary
                )
            }
        }

        if (state.analysis.bestChannels.isNotEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "Least Congested (Estimated)",
                        style = MaterialTheme.typography.titleMedium,
                        color = g.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.analysis.bestChannels.forEach { ch ->
                            GlassChip(
                                label = "Channel $ch",
                                selected = true,
                                accentColor = SignalExcellent
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Channel Congestion Estimates")
        }

        items(state.analysis.channels.filter {
            it.directCount > 0 || it.overlappingCount > 0 ||
                (state.selectedBand == FrequencyBand.BAND_2_4_GHZ && it.channel in listOf(1, 6, 11))
        }, key = { it.channel }) { item ->
            ChannelRowCard(item)
        }
    }
}

@Composable
private fun ChannelSpectrumChart(
    networks: List<ScannedNetwork>,
    band: FrequencyBand,
    showOverlap: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bottomPad = 18.dp.toPx()
        val usableH = h - bottomPad

        // Horizontal dBm guide lines
        for (i in 0..3) {
            val y = usableH * (i / 3f)
            drawLine(
                color = g.divider,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val (minCh, maxCh) = when (band) {
            FrequencyBand.BAND_2_4_GHZ -> -1f to 15f
            FrequencyBand.BAND_5_GHZ -> 32f to 170f
            FrequencyBand.BAND_6_GHZ -> 0f to 98f
            FrequencyBand.UNKNOWN -> 0f to 1f
        }
        val chSpan = (maxCh - minCh).coerceAtLeast(1f)

        val palette = listOf(accentColor, Color(0xFF5AC8FA), Color(0xFF30D158), Color(0xFFFFD60A), Color(0xFFBF5AF2))
        networks.forEachIndexed { idx, net ->
            val ch = net.channel ?: return@forEachIndexed
            val centerNorm = ((ch - minCh) / chSpan).coerceIn(0f, 1f)
            val centerX = centerNorm * w
            val halfWidthCh = when (band) {
                FrequencyBand.BAND_2_4_GHZ -> if ((net.channelWidthMhz ?: 20) >= 40) 4f else 2f
                else -> when {
                    (net.channelWidthMhz ?: 20) >= 160 -> 14f
                    (net.channelWidthMhz ?: 20) >= 80 -> 6f
                    (net.channelWidthMhz ?: 20) >= 40 -> 3f
                    else -> 2f
                }
            }
            val halfW = (halfWidthCh / chSpan) * w
            val peakFraction = ((net.rssiDbm + 100) / 70f).coerceIn(0.08f, 1f)
            val peakY = usableH * (1f - peakFraction)

            val color = palette[idx % palette.size]
            val path = Path().apply {
                moveTo((centerX - halfW).coerceAtLeast(0f), usableH)
                quadraticBezierTo(centerX - halfW * 0.4f, peakY, centerX, peakY)
                quadraticBezierTo(centerX + halfW * 0.4f, peakY, (centerX + halfW).coerceAtMost(w), usableH)
                close()
            }
            if (showOverlap) {
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.03f)),
                        startY = peakY,
                        endY = usableH
                    )
                )
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.85f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun ChannelRowCard(item: ChannelCongestion) {
    val g = LocalGlassColors.current
    val scoreColor = when {
        item.congestionScore < 35 -> SignalExcellent
        item.congestionScore < 70 -> SignalFair
        else -> SignalVeryWeak
    }

    GlassCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Channel ${item.channel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = g.textPrimary
                )
                Text(
                    text = "${item.directCount} direct • ${item.overlappingCount} overlapping",
                    style = MaterialTheme.typography.labelMedium,
                    color = g.textSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.recommendationLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scoreColor
                )
                Text(
                    text = "Score ${item.congestionScore}/100 (est.)",
                    style = MaterialTheme.typography.labelSmall,
                    color = g.textTertiary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        ) {
            drawRoundRect(
                color = g.divider.copy(alpha = 0.35f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            val fillWidth = size.width * (item.congestionScore / 100f)
            if (fillWidth > 0f) {
                drawRoundRect(
                    color = scoreColor,
                    size = Size(fillWidth, size.height),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
        }
    }
}
