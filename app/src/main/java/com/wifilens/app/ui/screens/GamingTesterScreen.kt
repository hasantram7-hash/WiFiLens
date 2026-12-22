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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.domain.StabilityGrade
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassChip
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.BrandCyan
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalVeryWeak
import com.wifilens.app.ui.theme.SignalWeak
import com.wifilens.app.ui.viewmodels.GamingTesterUiState
import java.util.Locale

@Composable
fun GamingTesterScreen(
    state: GamingTesterUiState,
    onSelectTarget: (Int) -> Unit,
    onCustomHostChange: (String) -> Unit,
    onCustomPortChange: (String) -> Unit,
    onAddCustomTarget: () -> Unit,
    onRemoveCustomTarget: (Int) -> Unit,
    onRunTest: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val selected = state.targets.getOrNull(state.selectedTargetIndex)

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
                    Text("Gaming & Ping Tester", style = MaterialTheme.typography.titleLarge, color = g.textPrimary)
                    Text("Verified & custom TCP endpoints", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
            }
        }

        item {
            SectionHeader(title = "Select Target")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.targets.forEachIndexed { idx, target ->
                    GlassChip(
                        label = "${target.label}:${target.port}",
                        selected = idx == state.selectedTargetIndex,
                        onClick = { onSelectTarget(idx) }
                    )
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(g.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = g.accent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(selected?.label ?: "No target", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = g.textPrimary)
                            Text(
                                text = selected?.let { "${it.host}:${it.port} • TCP handshake" } ?: "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = g.textSecondary
                            )
                        }
                    }
                    if (selected?.isCustom == true) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove target",
                            tint = g.textSecondary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onRemoveCustomTarget(state.selectedTargetIndex) }
                                .padding(6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onRunTest,
                    enabled = !state.isTesting && selected != null,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Probing target…")
                    } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Measure TCP Latency (5 Samples)")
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

        if (state.latestResult != null) {
            val result = state.latestResult
            val stability = state.stability
            val gradeColor = when (stability?.grade) {
                StabilityGrade.EXCELLENT -> SignalExcellent
                StabilityGrade.GOOD -> BrandCyan
                StabilityGrade.FAIR -> SignalWeak
                StabilityGrade.POOR -> SignalVeryWeak
                else -> g.textSecondary
            }

            item {
                GlassCard(cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Stability Score", style = MaterialTheme.typography.titleMedium, color = g.textPrimary)
                            Text(result.method, style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                        }
                        Text(
                            text = stability?.score?.let { "$it / 100" } ?: "—",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = gradeColor
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    KeyValueRow("Average TCP Time", result.avgMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—")
                    KeyValueRow("Min / Max", "${result.minMs ?: "—"} ms / ${result.maxMs ?: "—"} ms")
                    KeyValueRow("Jitter", result.jitterMs?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—")
                    KeyValueRow("Packet Loss", String.format(Locale.US, "%.0f%%", result.packetLossPercent))
                    KeyValueRow("Grade", stability?.grade?.label ?: "Unavailable", valueColor = gradeColor)
                }
            }
        }

        item {
            SectionHeader(title = "Add Custom Ping Target")
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.customHostInput,
                        onValueChange = onCustomHostChange,
                        label = { Text("Host or IP") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.customPortInput,
                        onValueChange = onCustomPortChange,
                        label = { Text("Port") },
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onAddCustomTarget,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = g.accentSoft, contentColor = g.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Target")
                }
            }
        }
    }
}
