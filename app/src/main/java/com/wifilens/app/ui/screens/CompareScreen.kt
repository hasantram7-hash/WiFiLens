package com.wifilens.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wifilens.app.R
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassDivider
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.components.StateBannerCard
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.color
import com.wifilens.app.ui.viewmodels.CompareUiState

@Composable
fun CompareScreen(
    state: CompareUiState,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val selected = state.availableNetworks.filter { it.bssid in state.selectedBssids }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = g.textPrimary)
                    }
                    Column {
                        Text("Compare Networks", style = MaterialTheme.typography.headlineMedium, color = g.textPrimary)
                        Text("Select up to 4 networks (${selected.size}/4)", style = MaterialTheme.typography.labelMedium, color = g.textSecondary)
                    }
                }
                if (selected.isNotEmpty()) {
                    TextButton(onClick = onClearSelection) {
                        Text("Clear", color = g.accent)
                    }
                }
            }
        }

        if (selected.size >= 2) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    selected.forEach { net ->
                        GlassCard(
                            modifier = Modifier.width(210.dp),
                            elevated = true,
                            contentPadding = 14.dp
                        ) {
                            Text(
                                text = net.ssid,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = g.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = net.bssid,
                                style = MaterialTheme.typography.labelSmall,
                                color = g.textTertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            KeyValueRow("Signal", "${net.rssiDbm} dBm", valueColor = net.signalQuality.color())
                            GlassDivider()
                            KeyValueRow("Band", net.band.label)
                            GlassDivider()
                            KeyValueRow("Channel", net.channel?.toString() ?: "—")
                            GlassDivider()
                            KeyValueRow("Width", net.channelWidthMhz?.let { "$it MHz" } ?: "—")
                            GlassDivider()
                            KeyValueRow("Security", net.security)
                        }
                    }
                }
            }
        }

        if (state.availableNetworks.isEmpty()) {
            item {
                StateBannerCard(
                    iconRes = R.drawable.ic_empty_scan,
                    title = "No Scanned Networks",
                    message = "Run a WiFi scan first to compare live or saved networks side by side."
                )
            }
        } else {
            items(state.availableNetworks, key = { it.bssid }) { net ->
                val isSelected = net.bssid in state.selectedBssids
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSelect(net.bssid) },
                    contentPadding = 10.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelect(net.bssid) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = net.ssid,
                                style = MaterialTheme.typography.titleMedium,
                                color = g.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${net.band.label} • Ch ${net.channel ?: "—"} • ${net.security}",
                                style = MaterialTheme.typography.labelMedium,
                                color = g.textSecondary
                            )
                        }
                        Text(
                            text = "${net.rssiDbm} dBm",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = net.signalQuality.color()
                        )
                    }
                }
            }
        }
    }
}
