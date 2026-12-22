package com.wifilens.app.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassDivider
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalFair
import com.wifilens.app.ui.theme.color
import com.wifilens.app.ui.viewmodels.NetworkDetailUiState

@Composable
fun NetworkDetailScreen(
    state: NetworkDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val net = state.network
    val conn = state.connected

    val title = net?.ssid ?: conn.ssid ?: "Network Details"
    val rssi = net?.rssiDbm ?: if (state.isConnectedNetwork) conn.rssiDbm else null
    val quality = net?.signalQuality ?: conn.signalQuality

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = g.textPrimary
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = g.textPrimary
                    )
                }
                if (net != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (net.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Toggle favorite",
                            tint = if (net.isFavorite) SignalFair else g.textSecondary
                        )
                    }
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Column {
                    Text("Signal Strength", style = MaterialTheme.typography.labelMedium, color = g.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rssi?.let { "$it dBm (${quality.label})" } ?: "Not exposed",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = quality.color()
                    )
                }
            }
        }

        item {
            GlassCard {
                KeyValueRow("SSID", net?.ssid ?: conn.ssid ?: "Not exposed")
                GlassDivider()
                KeyValueRow("BSSID", net?.bssid ?: conn.bssid ?: "Not exposed")
                GlassDivider()
                KeyValueRow(
                    "Band",
                    net?.band?.label ?: if (state.isConnectedNetwork) conn.band.label else "Not exposed"
                )
                GlassDivider()
                KeyValueRow(
                    "Frequency",
                    (net?.frequencyMhz ?: if (state.isConnectedNetwork) conn.frequencyMhz else null)
                        ?.let { "$it MHz" } ?: "Not exposed"
                )
                GlassDivider()
                KeyValueRow(
                    "Channel",
                    (net?.channel ?: if (state.isConnectedNetwork) conn.channel else null)
                        ?.toString() ?: "Not exposed"
                )
                GlassDivider()
                KeyValueRow(
                    "Channel Width",
                    net?.channelWidthMhz?.let { "$it MHz" } ?: "Not exposed"
                )
                GlassDivider()
                KeyValueRow(
                    "Security",
                    net?.security ?: conn.security ?: "Not exposed"
                )
            }
        }

        if (state.isConnectedNetwork) {
            item {
                GlassCard {
                    Text(
                        text = "Active Connection Info",
                        style = MaterialTheme.typography.titleMedium,
                        color = g.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Link Speed", conn.linkSpeedMbps?.let { "$it Mbps" } ?: "Not exposed")
                    GlassDivider()
                    KeyValueRow("Tx / Rx Speed", formatTxRx(conn.txLinkSpeedMbps, conn.rxLinkSpeedMbps))
                    GlassDivider()
                    KeyValueRow("Wi-Fi Standard", conn.wifiStandard ?: "Not exposed")
                    GlassDivider()
                    KeyValueRow("IP Address", conn.ipAddress ?: "Not exposed")
                    GlassDivider()
                    KeyValueRow("Gateway", conn.gatewayAddress ?: "Not exposed")
                    GlassDivider()
                    KeyValueRow(
                        "DNS Servers",
                        conn.dnsServers.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Not exposed"
                    )
                    GlassDivider()
                    KeyValueRow("Capabilities", conn.capabilitiesSummary ?: "Not exposed")
                }
            }
        }

        if (net != null && net.capabilities.isNotBlank()) {
            item {
                GlassCard {
                    Text(
                        text = "Raw Broadcast Capabilities",
                        style = MaterialTheme.typography.titleMedium,
                        color = g.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = net.capabilities,
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.textSecondary
                    )
                }
            }
        }
    }
}

private fun formatTxRx(tx: Int?, rx: Int?): String {
    if (tx == null && rx == null) return "Not exposed"
    return "${tx?.let { "$it" } ?: "—"} / ${rx?.let { "$it" } ?: "—"} Mbps"
}
