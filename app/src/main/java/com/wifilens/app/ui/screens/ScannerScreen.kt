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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wifilens.app.R
import com.wifilens.app.data.wifi.ScannedNetwork
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassChip
import com.wifilens.app.ui.components.SignalBarsIndicator
import com.wifilens.app.ui.components.StateBannerCard
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalFair
import com.wifilens.app.ui.theme.color
import com.wifilens.app.ui.viewmodels.BandFilter
import com.wifilens.app.ui.viewmodels.NetworkSortOrder
import com.wifilens.app.ui.viewmodels.ScannerUiState

@Composable
fun ScannerScreen(
    state: ScannerUiState,
    onSearchChange: (String) -> Unit,
    onBandFilterChange: (BandFilter) -> Unit,
    onSortChange: (NetworkSortOrder) -> Unit,
    onToggleOpenOnly: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (ScannedNetwork) -> Unit,
    onOpenDetails: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Nearby Scanner",
                    style = MaterialTheme.typography.headlineMedium,
                    color = g.textPrimary
                )
                Text(
                    text = "${state.networks.size} visible network${if (state.networks.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = g.textSecondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassChip(
                    label = state.sortOrder.label,
                    selected = false,
                    onClick = { showSortMenu = true }
                )
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    NetworkSortOrder.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                onSortChange(option)
                                showSortMenu = false
                            }
                        )
                    }
                }
                IconButton(onClick = onRefresh) {
                    if (state.environment.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = g.accent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Scan again",
                            tint = g.accent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text("Search SSID, BSSID, or security") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = g.accent,
                unfocusedBorderColor = g.cardBorder,
                focusedContainerColor = g.cardSurface,
                unfocusedContainerColor = g.cardSurface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BandFilter.entries.forEach { filter ->
                GlassChip(
                    label = filter.label,
                    selected = state.bandFilter == filter,
                    onClick = { onBandFilterChange(filter) }
                )
            }
            GlassChip(
                label = "Open only",
                selected = state.showOpenOnly,
                onClick = onToggleOpenOnly
            )
        }

        if (state.environment.throttleMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentPadding = 12.dp
            ) {
                Text(
                    text = state.environment.throttleMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = g.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!state.environment.hasScanPermission) {
                item {
                    StateBannerCard(
                        iconRes = R.drawable.ic_permission_needed,
                        title = "Scan Permission Needed",
                        message = "WiFi Lens needs permission to read nearby broadcast networks from Android.",
                        actionLabel = "Grant Permission",
                        onActionClick = onRequestPermissions
                    )
                }
            } else if (!state.environment.isWifiEnabled) {
                item {
                    StateBannerCard(
                        iconRes = R.drawable.ic_wifi_disabled,
                        title = "WiFi is Off",
                        message = "Turn on WiFi to scan nearby access points."
                    )
                }
            } else if (state.networks.isEmpty()) {
                item {
                    StateBannerCard(
                        iconRes = R.drawable.ic_empty_scan,
                        title = "No Matching Networks",
                        message = "No visible networks matched your current filters. Tap refresh to request a new scan.",
                        actionLabel = "Scan Now",
                        onActionClick = onRefresh
                    )
                }
            } else {
                items(state.networks, key = { "${it.bssid}_${it.frequencyMhz}" }) { network ->
                    NetworkListCard(
                        network = network,
                        onClick = { onOpenDetails(network.bssid) },
                        onToggleFavorite = { onToggleFavorite(network) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkListCard(
    network: ScannedNetwork,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val g = LocalGlassColors.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SignalBarsIndicator(
                signalPercent = network.signalPercent,
                quality = network.signalQuality
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (network.isHidden) "Hidden Network" else network.ssid,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (network.isHidden) g.textSecondary else g.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = network.bssid,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.textTertiary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = network.band.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = g.accent
                    )
                    Text(
                        text = network.channel?.let { "Ch $it" } ?: "${network.frequencyMhz} MHz",
                        style = MaterialTheme.typography.labelMedium,
                        color = g.textSecondary
                    )
                    if (network.channelWidthMhz != null) {
                        Text(
                            text = "${network.channelWidthMhz} MHz",
                            style = MaterialTheme.typography.labelMedium,
                            color = g.textSecondary
                        )
                    }
                    Text(
                        text = network.security,
                        style = MaterialTheme.typography.labelMedium,
                        color = g.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${network.rssiDbm} dBm",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = network.signalQuality.color()
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (network.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (network.isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (network.isFavorite) SignalFair else g.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
