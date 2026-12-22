# Changelog

All notable changes to WiFi Lens are documented in this file.

## [1.0.0] - 2026-12-23

### Added
- Complete native Android WiFi Analyzer project using Kotlin, Jetpack Compose, Material 3, Room, and DataStore.
- iOS-inspired Liquid Glass design system with Light, Dark, and Follow system themes.
- Custom geometric WiFi Lens branding, SVG source assets, adaptive launcher icon, splash screen, and empty-state VectorDrawables.
- All screens: Home Dashboard, Nearby Scanner, Channel Analyzer (2.4/5/6 GHz), Live Signal Monitor, Network Details, Network Diagnostics, Compare Networks, Scan History & CSV Export, Settings, and About.
- Version-aware permission handling for Android 8.0–15 (`NEARBY_WIFI_DEVICES`, `ACCESS_FINE_LOCATION`, `POST_NOTIFICATIONS`) with rationale dialogs and graceful degradation.
- Unit tests for `WifiUtils`, `ChannelAnalyzer`, `CsvExporter`, and `ScannerViewModel`.
- GitHub Actions CI workflow (`.github/workflows/android-build.yml`) and tag-triggered release workflow (`.github/workflows/android-release.yml`).
