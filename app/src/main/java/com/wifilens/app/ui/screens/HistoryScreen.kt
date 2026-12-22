package com.wifilens.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.wifilens.app.R
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.components.StateBannerCard
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalFair
import com.wifilens.app.ui.theme.SignalVeryWeak
import com.wifilens.app.ui.viewmodels.HistoryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onDeleteSession: (Long) -> Unit,
    onClearAll: () -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onBuildCsv: suspend () -> String,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmClear by remember { mutableStateOf(false) }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear scan history?") },
            text = { Text("This deletes all saved scan sessions from your device. Favorites will remain.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    confirmClear = false
                }) {
                    Text("Clear", color = SignalVeryWeak)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancel")
                }
            }
        )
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = g.textPrimary)
                    }
                    Text("Scan History", style = MaterialTheme.typography.headlineMedium, color = g.textPrimary)
                }
                Row {
                    IconButton(onClick = {
                        scope.launch {
                            val csv = onBuildCsv()
                            val shareFile = withContext(Dispatchers.IO) {
                                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                val file = File(dir, "wifilens_scan_history.csv")
                                file.writeText(csv)
                                file
                            }
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                shareFile
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Scan History CSV"))
                        }
                    }) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Export CSV", tint = g.accent)
                    }
                    if (state.sessions.isNotEmpty()) {
                        IconButton(onClick = { confirmClear = true }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear all", tint = SignalVeryWeak)
                        }
                    }
                }
            }
        }

        if (state.favorites.isNotEmpty()) {
            item { SectionHeader("Saved Favorites") }
            items(state.favorites, key = { it.bssid }) { fav ->
                GlassCard(contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SignalFair)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp)
                        ) {
                            Text(fav.ssid, style = MaterialTheme.typography.titleMedium, color = g.textPrimary)
                            Text(fav.bssid, style = MaterialTheme.typography.labelSmall, color = g.textTertiary)
                        }
                        IconButton(onClick = { onRemoveFavorite(fav.bssid) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = g.textSecondary)
                        }
                    }
                }
            }
        }

        item { SectionHeader("Previous Scans (${state.sessions.size})") }

        if (state.sessions.isEmpty()) {
            item {
                StateBannerCard(
                    iconRes = R.drawable.ic_empty_history,
                    title = "No Saved Scans",
                    message = "Completed WiFi scans are stored locally in Room when auto-save is enabled."
                )
            }
        } else {
            items(state.sessions, key = { it.id }) { session ->
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = SimpleDateFormat("MMM d, yyyy • HH:mm:ss", Locale.getDefault())
                                    .format(Date(session.timestampMillis)),
                                style = MaterialTheme.typography.titleMedium,
                                color = g.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${session.networkCount} networks • Peak ${session.strongestRssiDbm?.let { "$it dBm" } ?: "—"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = g.textSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteSession(session.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete session", tint = g.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
