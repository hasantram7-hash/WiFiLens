# Architecture

WiFi Lens follows **MVVM** with unidirectional data flow (`StateFlow`), manual dependency injection (`AppContainer`), and strict separation between Android framework code, domain logic, persistence, and Compose UI.

## Layers

1. **Data Layer (`data/`)**
   - `wifi/WifiScannerDataSource.kt`: Wraps `WifiManager`, `ConnectivityManager`, `BroadcastReceiver` (`SCAN_RESULTS_AVAILABLE_ACTION`), and `NetworkCallback`. Handles Android version differences (API 26–35) and scan throttling.
   - `wifi/WifiUtils.kt`: Pure conversion helpers for RSSI, IEEE 802.11 channels, channel widths, security strings, IPv4 formatting, and stability score.
   - `local/AppDatabase.kt`, `ScanEntities.kt`, `ScanDao.kt`: Room database storing scan sessions, detected networks, and favorites.
   - `local/PreferencesManager.kt`: Preferences DataStore persisting theme mode, monitor interval, auto-save history, and graph display preferences.
   - `repository/`: `WifiRepository`, `DiagnosticsRepository`, and `HistoryRepository` expose lifecycle-safe `Flow`/`StateFlow` APIs to ViewModels.

2. **Domain Layer (`domain/`)**
   - `ChannelAnalyzer.kt`: Computes direct/overlapping channel counts and congestion estimates per band using only visible broadcast scan data.
   - `CsvExporter.kt`: RFC-4180 compliant CSV serializer for exporting saved Room scan data.

3. **UI Layer (`ui/`)**
   - `theme/`: Liquid Glass color palette, typography, shapes, and `WiFiLensTheme`.
   - `components/`: Reusable `GlassCard`, `GlassChip`, `LiquidGlassBackground`, `AnimatedSignalGauge`, `SignalBarsIndicator`, and `StateBannerCard`.
   - `viewmodels/`: One focused ViewModel per screen.
   - `screens/`: Composable screens collecting state via `collectAsStateWithLifecycle()`.
   - `navigation/`: `NavRoute` and `WiFiLensNavHost` with floating Liquid Glass bottom navigation bar.

## Dependency Injection

`WiFiLensApplication` instantiates a single `AppContainer`, avoiding annotation-heavy DI frameworks and keeping compilation fast and transparent.
