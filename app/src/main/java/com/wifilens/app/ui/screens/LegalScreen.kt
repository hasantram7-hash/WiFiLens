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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifilens.app.BuildConfig
import com.wifilens.app.ui.components.GlassCard
import com.wifilens.app.ui.components.GlassDivider
import com.wifilens.app.ui.theme.LocalGlassColors

enum class LegalDocumentType(val title: String) {
    PRIVACY_POLICY("Privacy Policy"),
    TERMS_OF_USE("Terms of Use"),
    OPEN_SOURCE_LICENSES("Open-Source Licenses")
}

@Composable
fun LegalScreen(
    type: LegalDocumentType,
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
                    Text(type.title, style = MaterialTheme.typography.titleLarge, color = g.textPrimary)
                    Text("WiFi Lens v${BuildConfig.VERSION_NAME} • Updated December 2026", style = MaterialTheme.typography.labelSmall, color = g.textSecondary)
                }
            }
        }

        item {
            GlassCard(cornerRadius = 20.dp) {
                when (type) {
                    LegalDocumentType.PRIVACY_POLICY -> PrivacyPolicyContent()
                    LegalDocumentType.TERMS_OF_USE -> TermsOfUseContent()
                    LegalDocumentType.OPEN_SOURCE_LICENSES -> OpenSourceLicensesContent()
                }
            }
        }
    }
}

@Composable
private fun LegalSection(heading: String, body: String) {
    val g = LocalGlassColors.current
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(heading, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = g.textPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = g.textSecondary)
    }
}

@Composable
private fun PrivacyPolicyContent() {
    LegalSection(
        "1. Information Stored Locally on Your Device",
        "WiFi scan history, saved favorite networks, and app settings (theme mode, monitor interval, display preferences) are stored locally using Android Room and DataStore. You can delete scan history at any time inside History."
    )
    GlassDivider()
    LegalSection(
        "2. Permissions & WiFi Access",
        "Nearby WiFi Devices (Android 13+) and Location (Android 8–12 or when reading SSID/BSSID) are required by Android for reading nearby WiFi scan results. WiFi Lens does not request contacts, SMS, microphone, or camera access."
    )
    GlassDivider()
    LegalSection(
        "3. Network Diagnostics & Local Discovery",
        "When you manually run Diagnostics, DNS Benchmark, or Gaming/TCP Tester, the app sends direct TCP/DNS network requests to your gateway or the host you choose (such as 1.1.1.1, 8.8.8.8, 9.9.9.9, or custom targets). LAN Device Discovery uses Android's native mDNS (NsdManager) on your local WiFi network only."
    )
    GlassDivider()
    LegalSection(
        "4. Advertising & Third-Party SDKs (Google AdMob & UMP)",
        "WiFi Lens integrates the Google Mobile Ads SDK (AdMob) and Google User Messaging Platform (UMP) to support optional, non-intrusive ads. Subject to your consent choices and region, Google may collect and process advertising identifiers, IP-derived approximate location, device/app diagnostics, and ad interaction data in accordance with Google's Privacy Policy."
    )
    GlassDivider()
    LegalSection(
        "5. Consent, Control & Data Deletion",
        "Where required, WiFi Lens displays a consent dialog before initializing advertising requests. You can review or update privacy choices in Settings when available, revoke permissions in Android system settings, or clear all local scan history from the History screen."
    )
}

@Composable
private fun TermsOfUseContent() {
    LegalSection(
        "1. Permitted Use",
        "WiFi Lens is designed solely for analyzing networks you own or are authorized to inspect. It does not perform password cracking, packet interception, deauthentication, or unauthorized access."
    )
    GlassDivider()
    LegalSection(
        "2. Measurement Accuracy",
        "Signal readings, channel congestion estimates, and TCP handshake latency measurements depend on Android API limits, hardware support, and network conditions. TCP handshake times are not identical to in-game UDP latency."
    )
    GlassDivider()
    LegalSection(
        "3. No Warranty",
        "WiFi Lens is provided on an \"as is\" basis without warranties of uninterrupted availability, fitness for a particular purpose, or compatibility with every device manufacturer's WiFi restrictions."
    )
}

@Composable
private fun OpenSourceLicensesContent() {
    LegalSection(
        "Core Android & Kotlin Libraries",
        "Kotlin Standard Library & Coroutines (Apache 2.0) • Jetpack Compose & Material 3 (Apache 2.0) • AndroidX Room, DataStore, Navigation & Lifecycle (Apache 2.0) • JUnit 4 (Eclipse Public License)."
    )
    GlassDivider()
    LegalSection(
        "Third-Party SDKs",
        "Google Play Services Ads (AdMob) and Google User Messaging Platform (UMP) — governed by Google's Android SDK Terms of Service."
    )
    GlassDivider()
    LegalSection(
        "Project License",
        "WiFi Lens source code is provided under the MIT License in this repository. Developer: Hem Narayan."
    )
}
