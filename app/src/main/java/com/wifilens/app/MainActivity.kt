package com.wifilens.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wifilens.app.data.wifi.WifiPermissionHelper
import com.wifilens.app.ui.navigation.WiFiLensNavHost
import com.wifilens.app.ui.theme.WiFiLensTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as WiFiLensApplication).container
        container.consentAndAdsManager.gatherConsentAndInitialize(this)

        setContent {
            val prefs by container.preferencesManager.preferences.collectAsStateWithLifecycle(
                initialValue = com.wifilens.app.data.local.UserPreferences()
            )
            val scope = rememberCoroutineScope()
            var showRationale by remember { mutableStateOf(false) }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                container.wifiRepository.refreshConnectionAndState()
                scope.launch {
                    container.wifiRepository.refreshFromCache(saveToHistory = false)
                    container.wifiRepository.triggerScan()
                }
            }

            // Observe favorite BSSIDs from Room so Scanner stays synchronized
            LaunchedEffect(Unit) {
                container.historyRepository.favoriteBssids.collect { bssids ->
                    container.wifiRepository.updateFavoriteBssids(bssids.toSet())
                }
            }

            // Observe OS scan completion broadcasts
            LaunchedEffect(Unit) {
                container.wifiRepository.observeScanTrigger().collect { updated ->
                    container.wifiRepository.onScanBroadcastReceived(updated)
                }
            }

            // Observe connectivity changes
            LaunchedEffect(Unit) {
                container.wifiRepository.observeConnectivityChanges().collect {
                    container.wifiRepository.refreshConnectionAndState()
                }
            }

            // Initial load (never forces a crash if permissions are denied)
            LaunchedEffect(Unit) {
                container.wifiRepository.refreshConnectionAndState()
                if (WifiPermissionHelper.hasScanPermission(this@MainActivity)) {
                    container.wifiRepository.refreshFromCache(saveToHistory = false)
                }
            }

            WiFiLensTheme(themeMode = prefs.themeMode) {
                if (showRationale) {
                    AlertDialog(
                        onDismissRequest = { showRationale = false },
                        title = { Text("Permissions for WiFi Analysis") },
                        text = { Text(WifiPermissionHelper.permissionRationale()) },
                        confirmButton = {
                            TextButton(onClick = {
                                showRationale = false
                                permissionLauncher.launch(WifiPermissionHelper.requiredScanPermissions())
                            }) {
                                Text("Continue")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showRationale = false }) {
                                Text("Not now")
                            }
                        }
                    )
                }

                WiFiLensNavHost(
                    container = container,
                    onRequestPermissions = { showRationale = true },
                    onShowPrivacyOptions = { container.consentAndAdsManager.showPrivacyOptionsForm(this@MainActivity) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val container = (application as WiFiLensApplication).container
        container.wifiRepository.refreshConnectionAndState()
    }
}
