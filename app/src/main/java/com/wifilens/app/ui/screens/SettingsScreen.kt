package com.wifilens.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wifilens.app.BuildConfig
import com.wifilens.app.data.local.UserPreferences
import com.wifilens.app.data.wifi.ThemeMode
import com.wifilens.app.data.wifi.WifiPermissionHelper
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassChip
import com.wifilens.app.ui.components.GlassDivider
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.components.SectionHeader
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.SignalWeak

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onIntervalChange: (Int) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit,
    onGridLinesChange: (Boolean) -> Unit,
    onOverlapZonesChange: (Boolean) -> Unit,
    onSignalAlertsChange: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsOfUse: () -> Unit = {},
    onOpenLicenses: () -> Unit = {},
    showAdPrivacyChoices: Boolean = false,
    onOpenAdPrivacyChoices: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val g = LocalGlassColors.current
    val context = LocalContext.current

    val hasNearby = WifiPermissionHelper.hasNearbyWifiPermission(context)
    val hasFine = WifiPermissionHelper.hasFineLocation(context)
    val hasNotif = WifiPermissionHelper.hasNotificationPermission(context)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = g.textPrimary
            )
        }

        item {
            SectionHeader("Appearance")
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard {
                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = g.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        GlassChip(
                            label = mode.label,
                            selected = prefs.themeMode == mode,
                            onClick = { onThemeModeChange(mode) }
                        )
                    }
                }
            }
        }

        item {
            SectionHeader("Scanning & Graphs")
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard {
                Text(
                    text = "Signal Monitor Interval: ${prefs.monitorIntervalSeconds}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = g.textPrimary
                )
                Slider(
                    value = prefs.monitorIntervalSeconds.toFloat(),
                    onValueChange = { onIntervalChange(it.toInt()) },
                    valueRange = 1f..10f,
                    steps = 8
                )
                GlassDivider()
                SwitchRow("Auto-save scan history", "Store scans locally in Room", prefs.autoSaveHistory, onAutoSaveChange)
                GlassDivider()
                SwitchRow("Show monitor grid lines", "Display dBm reference lines", prefs.showGridLines, onGridLinesChange)
                GlassDivider()
                SwitchRow("Shade channel overlaps", "Highlight overlapping curves", prefs.showOverlapZones, onOverlapZonesChange)
                GlassDivider()
                SwitchRow("Signal alert preference", "Enable threshold alerts when supported", prefs.signalAlertsEnabled, onSignalAlertsChange)
            }
        }

        item {
            SectionHeader("Permissions & Privacy")
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(onClick = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }) {
                KeyValueRow(
                    "Nearby WiFi Devices",
                    if (hasNearby) "Granted" else "Not granted",
                    valueColor = if (hasNearby) SignalExcellent else SignalWeak
                )
                GlassDivider()
                KeyValueRow(
                    "Precise Location (SSID/BSSID)",
                    if (hasFine) "Granted" else "Not granted",
                    valueColor = if (hasFine) SignalExcellent else SignalWeak
                )
                GlassDivider()
                KeyValueRow(
                    "Notifications",
                    if (hasNotif) "Granted" else "Optional",
                    valueColor = if (hasNotif) SignalExcellent else g.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap to open Android app permission settings. Scan history stays on device; optional AdMob/UMP ads are subject to your consent.",
                    style = MaterialTheme.typography.labelSmall,
                    color = g.textTertiary
                )
            }
        }

        item {
            SectionHeader("More")
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(contentPadding = 0.dp) {
                NavigationRow("Scan History & CSV Export", onClick = onOpenHistory)
                GlassDivider()
                NavigationRow("Privacy Policy", onClick = onOpenPrivacyPolicy)
                GlassDivider()
                NavigationRow("Terms of Use", onClick = onOpenTermsOfUse)
                GlassDivider()
                NavigationRow("Open-Source Licenses", onClick = onOpenLicenses)
                if (showAdPrivacyChoices) {
                    GlassDivider()
                    NavigationRow("Ad Privacy Choices", onClick = onOpenAdPrivacyChoices)
                }
                GlassDivider()
                NavigationRow("About WiFi Lens (v${BuildConfig.VERSION_NAME})", onClick = onOpenAbout)
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val g = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = g.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = g.textTertiary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NavigationRow(title: String, onClick: () -> Unit) {
    val g = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = g.textPrimary)
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = g.textTertiary)
    }
}
