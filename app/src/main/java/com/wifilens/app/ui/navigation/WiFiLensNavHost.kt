package com.wifilens.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wifilens.app.di.AppContainer
import com.wifilens.app.ui.components.LiquidGlassBackground
import com.wifilens.app.ui.screens.AboutScreen
import com.wifilens.app.ui.screens.AssistantScreen
import com.wifilens.app.ui.screens.ChannelsScreen
import com.wifilens.app.ui.screens.CompareScreen
import com.wifilens.app.ui.screens.DeviceDiscoveryScreen
import com.wifilens.app.ui.screens.DiagnosticsScreen
import com.wifilens.app.ui.screens.DnsBenchmarkScreen
import com.wifilens.app.ui.screens.GamingTesterScreen
import com.wifilens.app.ui.screens.HistoryScreen
import com.wifilens.app.ui.screens.LegalDocumentType
import com.wifilens.app.ui.screens.LegalScreen
import com.wifilens.app.ui.screens.HomeScreen
import com.wifilens.app.ui.screens.MonitorScreen
import com.wifilens.app.ui.screens.NetworkDetailScreen
import com.wifilens.app.ui.screens.ScannerScreen
import com.wifilens.app.ui.screens.SettingsScreen
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.viewmodels.AssistantViewModel
import com.wifilens.app.ui.viewmodels.ChannelsViewModel
import com.wifilens.app.ui.viewmodels.CompareViewModel
import com.wifilens.app.ui.viewmodels.DeviceDiscoveryViewModel
import com.wifilens.app.ui.viewmodels.DiagnosticsViewModel
import com.wifilens.app.ui.viewmodels.DnsBenchmarkViewModel
import com.wifilens.app.ui.viewmodels.GamingTesterViewModel
import com.wifilens.app.ui.viewmodels.HistoryViewModel
import com.wifilens.app.ui.viewmodels.HomeViewModel
import com.wifilens.app.ui.viewmodels.MonitorViewModel
import com.wifilens.app.ui.viewmodels.NetworkDetailViewModel
import com.wifilens.app.ui.viewmodels.ScannerViewModel
import com.wifilens.app.ui.viewmodels.SettingsViewModel

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(NavRoute.Home.route, "Home", Icons.Rounded.Home),
    BottomTab(NavRoute.Scanner.route, "Scan", Icons.Rounded.Radar),
    BottomTab(NavRoute.Channels.route, "Channels", Icons.Rounded.Equalizer),
    BottomTab(NavRoute.Monitor.route, "Monitor", Icons.Rounded.Timeline),
    BottomTab(NavRoute.Settings.route, "Settings", Icons.Rounded.Settings)
)

@Composable
fun WiFiLensNavHost(
    container: AppContainer,
    onRequestPermissions: () -> Unit,
    onShowPrivacyOptions: () -> Unit = {}
) {
    val canRequestAds by container.consentAndAdsManager.canRequestAds.collectAsStateWithLifecycle()
    val isPrivacyOptionsRequired by container.consentAndAdsManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    val homeVm = remember { HomeViewModel(container.wifiRepository) }
    val scannerVm = remember { ScannerViewModel(container.wifiRepository) }
    val channelsVm = remember { ChannelsViewModel(container.wifiRepository, container.preferencesManager) }
    val monitorVm = remember { MonitorViewModel(container.wifiRepository, container.preferencesManager) }
    val diagnosticsVm = remember { DiagnosticsViewModel(container.wifiRepository, container.diagnosticsRepository) }
    val compareVm = remember { CompareViewModel(container.wifiRepository, container.historyRepository) }
    val historyVm = remember { HistoryViewModel(container.historyRepository) }
    val settingsVm = remember { SettingsViewModel(container.preferencesManager) }
    val dnsBenchmarkVm = remember { DnsBenchmarkViewModel(container.gamingToolkitRepository) }
    val gamingTesterVm = remember { GamingTesterViewModel(container.gamingToolkitRepository) }
    val deviceDiscoveryVm = remember { DeviceDiscoveryViewModel(context.applicationContext) }
    val assistantVm = remember { AssistantViewModel(container.wifiRepository, container.gamingToolkitRepository) }

    val g = LocalGlassColors.current

    LiquidGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (showBottomBar) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        val shape = RoundedCornerShape(26.dp)
                        NavigationBar(
                            containerColor = g.cardSurfaceElevated,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .clip(shape)
                                .background(g.cardSurfaceElevated)
                                .border(1.dp, g.cardBorder, shape)
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = g.accent,
                                        selectedTextColor = g.accent,
                                        indicatorColor = g.accentSoft,
                                        unselectedIconColor = g.textSecondary,
                                        unselectedTextColor = g.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding: PaddingValues ->
            NavHost(
                navController = navController,
                startDestination = NavRoute.Home.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(NavRoute.Home.route) {
                    val state by homeVm.uiState.collectAsStateWithLifecycle()
                    HomeScreen(
                        state = state,
                        onRefresh = homeVm::refresh,
                        onRequestPermissions = onRequestPermissions,
                        onOpenDetails = { bssid -> navController.navigate(NavRoute.NetworkDetail.createRoute(bssid)) },
                        onOpenDiagnostics = { navController.navigate(NavRoute.Diagnostics.route) },
                        onOpenCompare = { navController.navigate(NavRoute.Compare.route) },
                        onOpenHistory = { navController.navigate(NavRoute.History.route) },
                        onOpenScanner = {
                            navController.navigate(NavRoute.Scanner.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(NavRoute.Settings.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenDnsBenchmark = { navController.navigate(NavRoute.DnsBenchmark.route) },
                        onOpenGamingTester = { navController.navigate(NavRoute.GamingTester.route) },
                        onOpenDeviceDiscovery = { navController.navigate(NavRoute.DeviceDiscovery.route) },
                        onOpenAssistant = { navController.navigate(NavRoute.Assistant.route) },
                        canRequestAds = canRequestAds,
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Scanner.route) {
                    val state by scannerVm.uiState.collectAsStateWithLifecycle()
                    ScannerScreen(
                        state = state,
                        onSearchChange = scannerVm::onSearchQueryChange,
                        onBandFilterChange = scannerVm::onBandFilterChange,
                        onSortChange = scannerVm::onSortOrderChange,
                        onToggleOpenOnly = scannerVm::onToggleOpenOnly,
                        onRefresh = scannerVm::triggerScan,
                        onToggleFavorite = scannerVm::toggleFavorite,
                        onOpenDetails = { bssid -> navController.navigate(NavRoute.NetworkDetail.createRoute(bssid)) },
                        onRequestPermissions = onRequestPermissions,
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Channels.route) {
                    val state by channelsVm.uiState.collectAsStateWithLifecycle()
                    ChannelsScreen(
                        state = state,
                        onSelectBand = channelsVm::selectBand,
                        onRefresh = channelsVm::triggerScan,
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Monitor.route) {
                    val state by monitorVm.uiState.collectAsStateWithLifecycle()
                    MonitorScreen(
                        state = state,
                        onTogglePause = monitorVm::togglePause,
                        onClearHistory = monitorVm::clearHistory,
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Settings.route) {
                    val prefs by settingsVm.preferences.collectAsStateWithLifecycle()
                    SettingsScreen(
                        prefs = prefs,
                        onThemeModeChange = settingsVm::setThemeMode,
                        onIntervalChange = settingsVm::setMonitorInterval,
                        onAutoSaveChange = settingsVm::setAutoSaveHistory,
                        onGridLinesChange = settingsVm::setShowGridLines,
                        onOverlapZonesChange = settingsVm::setShowOverlapZones,
                        onSignalAlertsChange = settingsVm::setSignalAlertsEnabled,
                        onOpenAbout = { navController.navigate(NavRoute.About.route) },
                        onOpenHistory = { navController.navigate(NavRoute.History.route) },
                        onOpenPrivacyPolicy = { navController.navigate(NavRoute.PrivacyPolicy.route) },
                        onOpenTermsOfUse = { navController.navigate(NavRoute.TermsOfUse.route) },
                        onOpenLicenses = { navController.navigate(NavRoute.OpenSourceLicenses.route) },
                        showAdPrivacyChoices = isPrivacyOptionsRequired,
                        onOpenAdPrivacyChoices = onShowPrivacyOptions,
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Diagnostics.route) {
                    val state by diagnosticsVm.uiState.collectAsStateWithLifecycle()
                    DiagnosticsScreen(
                        state = state,
                        onRunDiagnostics = diagnosticsVm::runDiagnostics,
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.Compare.route) {
                    val state by compareVm.uiState.collectAsStateWithLifecycle()
                    CompareScreen(
                        state = state,
                        onToggleSelect = compareVm::toggleSelection,
                        onClearSelection = compareVm::clearSelection,
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.History.route) {
                    val state by historyVm.uiState.collectAsStateWithLifecycle()
                    HistoryScreen(
                        state = state,
                        onDeleteSession = historyVm::deleteSession,
                        onClearAll = historyVm::clearAll,
                        onRemoveFavorite = historyVm::removeFavorite,
                        onBuildCsv = historyVm::buildCsvExport,
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.About.route) {
                    AboutScreen(
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.DnsBenchmark.route) {
                    val state by dnsBenchmarkVm.uiState.collectAsStateWithLifecycle()
                    DnsBenchmarkScreen(
                        state = state,
                        onRunBenchmark = { dnsBenchmarkVm.runBenchmark() },
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.GamingTester.route) {
                    val state by gamingTesterVm.uiState.collectAsStateWithLifecycle()
                    GamingTesterScreen(
                        state = state,
                        onSelectTarget = gamingTesterVm::selectTarget,
                        onCustomHostChange = gamingTesterVm::onCustomHostChange,
                        onCustomPortChange = gamingTesterVm::onCustomPortChange,
                        onAddCustomTarget = gamingTesterVm::addCustomTarget,
                        onRemoveCustomTarget = gamingTesterVm::removeCustomTarget,
                        onRunTest = gamingTesterVm::runTest,
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.DeviceDiscovery.route) {
                    val state by deviceDiscoveryVm.uiState.collectAsStateWithLifecycle()
                    DeviceDiscoveryScreen(
                        state = state,
                        serviceTypes = deviceDiscoveryVm.supportedServiceTypes,
                        onSelectServiceType = deviceDiscoveryVm::selectServiceType,
                        onStartDiscovery = deviceDiscoveryVm::startDiscovery,
                        onStopDiscovery = deviceDiscoveryVm::stopDiscovery,
                        onBack = {
                            deviceDiscoveryVm.stopDiscovery()
                            navController.popBackStack()
                        },
                        contentPadding = innerPadding
                    )
                }

                composable(NavRoute.PrivacyPolicy.route) {
                    LegalScreen(LegalDocumentType.PRIVACY_POLICY, onBack = { navController.popBackStack() }, contentPadding = innerPadding)
                }

                composable(NavRoute.TermsOfUse.route) {
                    LegalScreen(LegalDocumentType.TERMS_OF_USE, onBack = { navController.popBackStack() }, contentPadding = innerPadding)
                }

                composable(NavRoute.OpenSourceLicenses.route) {
                    LegalScreen(LegalDocumentType.OPEN_SOURCE_LICENSES, onBack = { navController.popBackStack() }, contentPadding = innerPadding)
                }

                composable(NavRoute.Assistant.route) {
                    val state by assistantVm.uiState.collectAsStateWithLifecycle()
                    AssistantScreen(
                        state = state,
                        onRunQuickCheck = assistantVm::runQuickCheck,
                        onBack = { navController.popBackStack() },
                        contentPadding = innerPadding
                    )
                }

                composable(
                    route = NavRoute.NetworkDetail.route,
                    arguments = listOf(navArgument("bssid") { type = NavType.StringType })
                ) { entry ->
                    val bssid = entry.arguments?.getString("bssid") ?: "current"
                    val detailVm = remember(bssid) { NetworkDetailViewModel(container.wifiRepository, bssid) }
                    val state by detailVm.uiState.collectAsStateWithLifecycle()
                    NetworkDetailScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = detailVm::toggleFavorite,
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }
}
