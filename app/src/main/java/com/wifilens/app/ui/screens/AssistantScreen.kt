package com.wifilens.app.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.wifilens.app.domain.RecommendationSeverity
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalWeak
import com.wifilens.app.ui.viewmodels.AssistantUiState
import java.util.Locale

@Composable
fun AssistantScreen(
    state: AssistantUiState,
    onRunQuickCheck: () -> Unit,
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
                    Text("Troubleshooting Assistant", style = MaterialTheme.typography.titleLarge, color = g.textPrimary)
                    Text("Rule-based analysis from live readings", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(g.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = g.accent, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Live Connection Snapshot", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = g.textPrimary)
                        Text(state.connected.ssid ?: if (state.connected.isConnected) "Connected (SSID restricted)" else "Disconnected", style = MaterialTheme.typography.bodySmall, color = g.textSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Signal", state.connected.rssiDbm?.let { "$it dBm" } ?: "—")
                KeyValueRow("Band", state.connected.band.label)
                KeyValueRow("TCP Ping / Jitter", "${state.measuredLatencyMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—"} / ${state.measuredJitterMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—"}")
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRunQuickCheck,
                    enabled = !state.isCheckingLatency,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isCheckingLatency) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Measuring live latency…")
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Latency & Jitter Check")
                    }
                }
            }
        }

        items(state.recommendations) { rec ->
            val (icon, tint) = when (rec.severity) {
                RecommendationSeverity.GOOD -> Icons.Rounded.CheckCircle to SignalExcellent
                RecommendationSeverity.WARNING -> Icons.Rounded.Warning to SignalWeak
                RecommendationSeverity.INFO -> Icons.Rounded.Info to g.accent
            }
            GlassCard(cornerRadius = 18.dp) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(tint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(rec.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = g.textPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(rec.detail, style = MaterialTheme.typography.bodyMedium, color = g.textPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rec.reason, style = MaterialTheme.typography.bodySmall, color = g.textSecondary)
                    }
                }
            }
        }
    }
}
