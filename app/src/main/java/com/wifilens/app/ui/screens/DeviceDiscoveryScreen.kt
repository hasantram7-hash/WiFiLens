package com.wifilens.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassChip
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.viewmodels.DeviceDiscoveryUiState

@Composable
fun DeviceDiscoveryScreen(
    state: DeviceDiscoveryUiState,
    serviceTypes: List<Pair<String, String>>,
    onSelectServiceType: (String) -> Unit,
    onStartDiscovery: () -> Unit,
    onStopDiscovery: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(g.cardSurfaceElevated)
                        .border(1.dp, g.cardBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = g.textPrimary, modifier = Modifier.size(19.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("LAN Device Discovery", style = MaterialTheme.typography.titleLarge, color = g.textPrimary)
                    Text("Permitted mDNS / DNS-SD services", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                serviceTypes.forEach { (type, label) ->
                    GlassChip(
                        label = label,
                        selected = state.selectedServiceType == type,
                        onClick = { onSelectServiceType(type) }
                    )
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Text(
                    text = state.statusMessage ?: "Discovers only devices actively advertising mDNS services on your local WiFi network.",
                    style = MaterialTheme.typography.bodySmall,
                    color = g.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = if (state.isScanning) onStopDiscovery else onStartDiscovery,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isScanning) g.textPrimary else BrandBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        if (state.isScanning) Icons.Rounded.Stop else Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isScanning) "Stop Discovery" else "Discover Local Devices")
                }
            }
        }

        item {
            SectionHeader(title = "Discovered Services (${state.devices.size})")
        }

        if (state.devices.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = if (state.isScanning) "Listening for local mDNS responses…"
                        else "No services discovered yet. Tap Discover Local Devices or switch service type.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.textSecondary
                    )
                }
            }
        } else {
            items(state.devices, key = { "${it.serviceName}_${it.serviceType}" }) { device ->
                GlassCard(cornerRadius = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(g.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Devices, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(device.serviceName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = g.textPrimary)
                            Text(
                                text = listOfNotNull(
                                    device.hostAddress,
                                    device.port?.let { "Port $it" }
                                ).joinToString(" • ").ifEmpty { device.serviceType },
                                style = MaterialTheme.typography.labelSmall,
                                color = g.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
