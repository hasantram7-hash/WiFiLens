package com.wifilens.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wifilens.app.BuildConfig
import com.wifilens.app.R
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassDivider
import com.wifilens.app.ui.components.KeyValueRow
import com.wifilens.app.ui.theme.LocalGlassColors

@Composable
fun AboutScreen(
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = g.textPrimary)
                }
                Text("About", style = MaterialTheme.typography.headlineMedium, color = g.textPrimary)
            }
        }

        item {
            GlassCard(elevated = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_wifi_lens_logo),
                        contentDescription = "WiFi Lens Logo",
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("WiFi Lens", style = MaterialTheme.typography.headlineMedium, color = g.textPrimary)
                    Text(
                        text = "Pro Gaming Network & WiFi Analyzer",
                        style = MaterialTheme.typography.labelMedium,
                        color = g.accent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = g.textSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Offline-first native Android WiFi analyzer and gaming telemetry toolkit built for clear, honest visibility into broadcast networks, channel congestion, DNS responsiveness, and local connectivity.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            GlassCard {
                KeyValueRow("Developer / Creator", "Hem Narayan")
                GlassDivider()
                KeyValueRow("Architecture", "MVVM • Clean • Compose • Room")
                GlassDivider()
                KeyValueRow("Account Required", "None")
                GlassDivider()
                KeyValueRow("Cloud / Telemetry", "None (Offline-first)")
                GlassDivider()
                KeyValueRow("License", "MIT License")
            }
        }
    }
}
