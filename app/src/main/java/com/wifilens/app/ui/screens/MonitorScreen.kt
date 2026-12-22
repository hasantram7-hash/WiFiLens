package com.wifilens.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.R
import com.wifilens.app.data.wifi.SignalSample
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.BrandCyan
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalVeryWeak
import com.wifilens.app.ui.theme.SignalWeak
import com.wifilens.app.ui.theme.color
import com.wifilens.app.ui.viewmodels.MonitorUiState

@Composable
fun MonitorScreen(
    state: MonitorUiState,
    onTogglePause: () -> Unit,
    onClearHistory: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val currentRssi = state.connected.rssiDbm
    val beamColor = when {
        currentRssi == null -> g.textTertiary
        currentRssi >= -55 -> SignalExcellent
        currentRssi >= -67 -> BrandCyan
        else -> SignalWeak
    }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Signal Monitor",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = g.textPrimary
                    )
                    Text(
                        text = if (state.isPaused) "Paused" else "Sampling real RSSI every ${state.intervalSeconds}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = g.textSecondary
                    )
                }
                IconButton(onClick = onClearHistory) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear samples",
                        tint = g.textSecondary
                    )
                }
            }
        }

        // Smartphone-to-Router Glowing Signal Beam linked to real RSSI
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Smartphone,
                        contentDescription = "Phone",
                        tint = g.textPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                    Text("Phone", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
                SignalBeamCanvas(
                    beamColor = beamColor,
                    isActive = state.connected.isConnected && !state.isPaused && currentRssi != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .padding(horizontal = 8.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_router_isometric),
                        contentDescription = "Router",
                        modifier = Modifier.size(46.dp)
                    )
                    Text("Router", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = if (currentRssi != null) "$currentRssi dBm" else "—",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = g.textPrimary
                        )
                        Text(
                            text = "Current Signal",
                            style = MaterialTheme.typography.labelMedium,
                            color = g.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(state.connected.signalQuality.color().copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = state.connected.signalQuality.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = state.connected.signalQuality.color()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (state.samples.isEmpty()) {
                    Text(
                        text = if (state.connected.isConnected) {
                            "Waiting for real RSSI readings from Android…"
                        } else {
                            "Connect to a WiFi network to record real-time signal readings."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.textSecondary,
                        modifier = Modifier.padding(vertical = 44.dp)
                    )
                } else {
                    LiveRssiChart(
                        samples = state.samples,
                        showGrid = state.showGridLines,
                        accentColor = BrandCyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("Avg", state.avgRssi?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
                MetricTile("Min", state.minRssi?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
                MetricTile("Max", state.maxRssi?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
                MetricTile("Stability", state.stabilityScore?.let { "$it%" } ?: "—", Modifier.weight(1f))
            }
        }

        item {
            Button(
                onClick = onTogglePause,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = g.cardSurfaceElevated,
                    contentColor = g.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = null,
                    tint = g.accent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isPaused) "Resume Live Monitoring" else "Pause Live Monitoring",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun SignalBeamCanvas(
    beamColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "beam")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beamProgress"
    )

    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    beamColor.copy(alpha = 0.15f),
                    beamColor.copy(alpha = if (isActive) 0.9f else 0.35f),
                    BrandBlue.copy(alpha = if (isActive) 0.7f else 0.25f),
                    beamColor.copy(alpha = 0.15f)
                )
            ),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        if (isActive) {
            val dotX = progress * size.width
            drawCircle(
                color = beamColor.copy(alpha = 0.3f),
                radius = 9.dp.toPx(),
                center = Offset(dotX, midY)
            )
            drawCircle(
                color = beamColor,
                radius = 4.dp.toPx(),
                center = Offset(dotX, midY)
            )
        }
    }
}

@Composable
private fun LiveRssiChart(
    samples: List<SignalSample>,
    showGrid: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (showGrid) {
            for (i in 0..4) {
                val y = h * (i / 4f)
                drawLine(
                    color = g.divider,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        if (samples.size < 2) {
            val y = (((-samples.first().rssiDbm) - 30f) / 70f).coerceIn(0.05f, 0.95f) * h
            drawCircle(color = accentColor, radius = 5.dp.toPx(), center = Offset(w / 2f, y))
            return@Canvas
        }

        val stepX = w / (samples.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()

        samples.forEachIndexed { index, sample ->
            val x = index * stepX
            val normalized = ((sample.rssiDbm + 100f) / 70f).coerceIn(0f, 1f)
            val y = h * (1f - normalized)
            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (index == samples.lastIndex) {
                fillPath.lineTo(x, h)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.30f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(listOf(BrandCyan, BrandBlue)),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    val g = LocalGlassColors.current
    GlassCard(modifier = modifier, cornerRadius = 16.dp, contentPadding = 10.dp) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = g.textTertiary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = g.textPrimary,
            maxLines = 1
        )
    }
}
