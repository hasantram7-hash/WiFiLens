package com.wifilens.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wifilens.app.R
import com.wifilens.app.ui.components.AnimatedSignalGauge
import com.wifilens.app.ui.components.AdMobBannerSlot
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.components.StateBannerCard
import com.wifilens.app.ui.theme.BrandCyan
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.color
import com.wifilens.app.ui.viewmodels.HomeUiState
import java.util.Locale

@Composable
fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenDnsBenchmark: () -> Unit = {},
    onOpenGamingTester: () -> Unit = {},
    onOpenDeviceDiscovery: () -> Unit = {},
    onOpenAssistant: () -> Unit = {},
    canRequestAds: Boolean = false,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val context = LocalContext.current
    val info = state.connected
    val env = state.environment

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
        // Header matching reference: Logo + WiFi Lens | Bell + Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_wifi_lens_logo),
                        contentDescription = "WiFi Lens Logo",
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "WiFi Lens",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = g.textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleButton(
                        icon = Icons.Rounded.NotificationsNone,
                        contentDescription = "Refresh and check status",
                        onClick = onRefresh,
                        isBusy = env.isScanning
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings
                    )
                }
            }
        }

        if (!env.hasScanPermission) {
            item {
                StateBannerCard(
                    iconRes = R.drawable.ic_permission_needed,
                    title = "Permission Required",
                    message = "Grant Nearby WiFi and Location permissions to inspect SSID, BSSID, and nearby broadcast networks locally.",
                    actionLabel = "Grant Permission",
                    onActionClick = onRequestPermissions
                )
            }
        } else if (!env.isWifiEnabled) {
            item {
                StateBannerCard(
                    iconRes = R.drawable.ic_wifi_disabled,
                    title = "WiFi is Turned Off",
                    message = "Enable WiFi in Android settings to view connection metrics and scan nearby networks.",
                    actionLabel = "Open WiFi Settings",
                    onActionClick = {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }
                )
            }
        }

        // Connected Network Card with Isometric Router illustration
        item {
            GlassCard(
                elevated = true,
                onClick = if (info.isConnected) {
                    { onOpenDetails(info.bssid ?: "current") }
                } else null,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (info.isConnected) info.signalQuality.color().copy(alpha = 0.14f)
                                    else g.divider.copy(alpha = 0.25f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = if (info.isConnected) info.signalQuality.color() else g.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (info.isConnected) "Connected" else "Disconnected",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = g.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (info.isConnected) SignalExcellent else g.textTertiary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = info.ssid ?: if (info.isConnected) "SSID Restricted" else "No WiFi Link",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = g.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_router_isometric),
                        contentDescription = "WiFi Router",
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Precision Circular RSSI Gauge + Live Ping/Jitter Pill
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedSignalGauge(
                    signalPercent = info.signalPercent,
                    rssiDbm = info.rssiDbm,
                    quality = info.signalQuality,
                    isActive = info.isConnected
                )
                Spacer(modifier = Modifier.height(4.dp))
                val pingLabel = state.pingMs?.let { "$it ms" } ?: if (state.isMeasuringPing) "…" else "—"
                val jitterLabel = state.jitterMs?.let {
                    String.format(Locale.US, "%.1f ms", it)
                } ?: if (state.isMeasuringPing) "…" else "—"

                Box(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(999.dp), ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
                        .clip(RoundedCornerShape(999.dp))
                        .background(g.cardSurfaceElevated)
                        .border(1.dp, BrandCyan.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                        .clickable { onRefresh() }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Timeline,
                            contentDescription = null,
                            tint = BrandCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ping: $pingLabel  •  Jitter: $jitterLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = g.textPrimary
                        )
                    }
                }
            }
        }

        // 2x2 Telemetry Grid matching reference screenshot
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TelemetryTile(
                        icon = Icons.Rounded.Wifi,
                        value = info.band.label,
                        label = "Band",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryTile(
                        icon = Icons.Rounded.Speed,
                        value = info.linkSpeedMbps?.let { "$it Mbps" } ?: "—",
                        label = "Link Speed",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TelemetryTile(
                        icon = Icons.Rounded.Lan,
                        value = info.ipAddress ?: "—",
                        label = "IP Address",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryTile(
                        icon = Icons.Rounded.Router,
                        value = info.gatewayAddress ?: "—",
                        label = "Gateway",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (env.throttleMessage != null) {
            item {
                GlassCard(contentPadding = 12.dp) {
                    Text(
                        text = env.throttleMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.textSecondary
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Network Tools")
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolShortcut("Scanner", "${state.nearbyCount} seen", Icons.Rounded.Refresh, onOpenScanner, Modifier.weight(1f))
                ToolShortcut("Diagnostics", "Ping & DNS", Icons.Rounded.NetworkCheck, onOpenDiagnostics, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolShortcut("Compare", "Side by side", Icons.Rounded.CompareArrows, onOpenCompare, Modifier.weight(1f))
                ToolShortcut("History", "Saved & CSV", Icons.Rounded.History, onOpenHistory, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolShortcut("DNS Bench", "1.1.1.1 / 8.8.8.8", Icons.Rounded.Dns, onOpenDnsBenchmark, Modifier.weight(1f))
                ToolShortcut("Gaming Test", "Custom TCP", Icons.Rounded.SportsEsports, onOpenGamingTester, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolShortcut("LAN Devices", "mDNS services", Icons.Rounded.Devices, onOpenDeviceDiscovery, Modifier.weight(1f))
                ToolShortcut("Assistant", "Live tips", Icons.Rounded.AutoAwesome, onOpenAssistant, Modifier.weight(1f))
            }
        }

        // Non-intrusive banner below tools (never overlaps gauges, charts, or active scans)
        item {
            AdMobBannerSlot(canRequestAds = canRequestAds)
        }
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isBusy: Boolean = false
) {
    val g = LocalGlassColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .shadow(5.dp, CircleShape, ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
            .clip(CircleShape)
            .background(g.cardSurfaceElevated)
            .border(1.dp, g.cardBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isBusy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = g.accent)
        } else {
            Icon(icon, contentDescription = contentDescription, tint = g.textPrimary, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun TelemetryTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    GlassCard(modifier = modifier, cornerRadius = 18.dp, contentPadding = 13.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(g.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = g.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = g.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ToolShortcut(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    GlassCard(modifier = modifier, onClick = onClick, cornerRadius = 18.dp, contentPadding = 13.dp) {
        Icon(icon, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = g.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
    }
}
