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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.data.wifi.DiagnosticItem
import com.wifilens.app.data.wifi.DiagnosticStatus
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalVeryWeak
import com.wifilens.app.ui.theme.SignalWeak
import com.wifilens.app.ui.viewmodels.DiagnosticsUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiagnosticsScreen(
    state: DiagnosticsUiState,
    onRunDiagnostics: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = g.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Network Diagnostics",
                        style = MaterialTheme.typography.headlineMedium,
                        color = g.textPrimary
                    )
                    Text(
                        text = state.lastRunMillis?.let {
                            "Last run ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))}"
                        } ?: "Permitted local, gateway, DNS, and latency checks",
                        style = MaterialTheme.typography.labelMedium,
                        color = g.textSecondary
                    )
                }
            }
        }

        item {
            Button(
                onClick = onRunDiagnostics,
                enabled = !state.isRunning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = g.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isRunning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Running Diagnostics…")
                } else {
                    Text("Run All Checks")
                }
            }
        }

        items(state.items, key = { it.id }) { item ->
            DiagnosticRowCard(item)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "WiFi Lens only runs standard connectivity checks. It does not perform packet capture, interception, or unauthorized testing.",
                style = MaterialTheme.typography.labelSmall,
                color = g.textTertiary
            )
        }
    }
}

@Composable
private fun DiagnosticRowCard(item: DiagnosticItem) {
    val g = LocalGlassColors.current
    GlassCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (item.status) {
                DiagnosticStatus.IDLE -> Icon(
                    Icons.Rounded.HourglassEmpty,
                    contentDescription = "Idle",
                    tint = g.textTertiary,
                    modifier = Modifier.size(24.dp)
                )
                DiagnosticStatus.RUNNING -> CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.2.dp,
                    color = g.accent
                )
                DiagnosticStatus.PASS -> Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Pass",
                    tint = SignalExcellent,
                    modifier = Modifier.size(24.dp)
                )
                DiagnosticStatus.WARNING -> Icon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = "Warning",
                    tint = SignalWeak,
                    modifier = Modifier.size(24.dp)
                )
                DiagnosticStatus.FAIL -> Icon(
                    Icons.Rounded.ErrorOutline,
                    contentDescription = "Fail",
                    tint = SignalVeryWeak,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = g.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = g.textSecondary
                )
            }
            item.latencyMs?.let { ms ->
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$ms ms",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = g.accent
                )
            }
        }
    }
}
