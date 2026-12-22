package com.wifilens.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.BrandCyan
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalWeak
import com.wifilens.app.ui.viewmodels.DnsBenchmarkUiState
import java.util.Locale

@Composable
fun DnsBenchmarkScreen(
    state: DnsBenchmarkUiState,
    onRunBenchmark: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val maxAvg = state.results.mapNotNull { it.avgMs }.maxOrNull()?.coerceAtLeast(10.0) ?: 100.0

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    Text("DNS Benchmark", style = MaterialTheme.typography.titleLarge, color = g.textPrimary)
                    Text("TCP/53 handshake comparison", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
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
                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = g.accent, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.fastestProvider?.let { "Fastest: $it" } ?: "Ready to Benchmark",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = g.textPrimary
                        )
                        Text(
                            text = "Measures real TCP/53 connect time without changing system DNS settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = g.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onRunBenchmark,
                    enabled = !state.isRunning,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Benchmarking resolvers…")
                    } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run DNS Benchmark (5 Samples)")
                    }
                }
            }
        }

        if (state.errorMessage != null) {
            item {
                GlassCard {
                    Text(state.errorMessage, style = MaterialTheme.typography.bodyMedium, color = SignalWeak)
                }
            }
        }

        if (state.results.isNotEmpty()) {
            item {
                SectionHeader(title = "Resolver Comparison")
            }

            items(state.results, key = { it.resolverIp }) { item ->
                val isBest = item.providerName == state.fastestProvider && item.avgMs != null
                val targetFraction = if (item.avgMs != null) {
                    (item.avgMs / maxAvg).toFloat().coerceIn(0.08f, 1f)
                } else 0f
                val animatedFraction by animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = tween(550),
                    label = "dns_bar"
                )

                GlassCard(cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.providerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = g.textPrimary
                            )
                            Text(item.resolverIp, style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isBest) SignalExcellent.copy(alpha = 0.14f)
                                    else g.accentSoft
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.avgMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "No response",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isBest) SignalExcellent else g.accent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(g.divider.copy(alpha = 0.28f))
                    ) {
                        if (animatedFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedFraction)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (isBest) listOf(SignalExcellent, BrandCyan)
                                            else listOf(BrandCyan, BrandBlue)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    KeyValueRow("Min / Max", "${item.minMs ?: "—"} ms / ${item.maxMs ?: "—"} ms")
                    KeyValueRow("Jitter", item.jitterMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—")
                    KeyValueRow("Success Rate", "${item.successRatePercent}% (${item.samples} samples)")
                }
            }
        }
    }
}
