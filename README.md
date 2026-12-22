<p align="center">
  <img src="assets/branding/wifi_lens_logo.svg" width="96" height="96" alt="WiFi Lens Logo" />
</p>

<h1 align="center">WiFi Lens</h1>
<p align="center"><strong>Pro Gaming Network &amp; WiFi Analyzer</strong><br/>Created by <strong>Hem Narayan</strong></p>

WiFi Lens is an offline-first, native Android WiFi Analyzer and gaming telemetry toolkit built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, and **native Android WiFi APIs**, styled with a **White Frosted Liquid Glass** aesthetic (`#F2F5F9`, `#172B42`, `#718096`, `#35D8CE`, `#438CF4`).

No Firebase. No accounts. No fake data. No unnecessary permissions.

## Core Modules & Features

- **White Frosted Liquid Glass Design System** — Default Light theme (`#F2F5F9`), plus Dark and Follow System themes with tabular numerals for telemetry readouts.
- **Home Dashboard** — Circular precision signal gauge, active SSID/band/channel, link speed, local IP, gateway, security type, last scan time, Gaming Stability Score, and Smart Assistant recommendations.
- **Nearby WiFi Scanner** — Live `WifiManager` scan results with search, band filters (`2.4 GHz`, `5 GHz`, `6 GHz`, `Favorites`, `Open only`), sorting, favorites, and scan-throttling notices.
- **Channel Analyzer** — 2.4 GHz, 5 GHz, and hardware-gated 6 GHz spectrum curves, overlap shading, congestion estimates, and Smart Gaming channel recommendations with manual router guidance.
- **Signal Monitor** — Real-time polled RSSI line graph, min/avg/max readings, variance-based stability score, and pause/resume controls.
- **Pro Gaming Toolkit (`GamingMetrics.kt`, `GamingToolkitRepository.kt`, `SmartAssistant.kt`)** — Transparent Gaming Stability Score (weighted latency, jitter, packet loss, and signal stability), repeated TCP/53 DNS Benchmark (`Cloudflare`, `Google`, `Quad9`), bounded TCP target probing (clearly labeled as TCP handshake time, never equated to in-game UDP latency), and A+ to F Bufferbloat grading thresholds.
- **Network Diagnostics & History** — Permitted local/gateway/DNS/internet/latency checks, Room-backed scan session storage, favorites, and safe RFC-4180 CSV export via `FileProvider`.

## Brand Logo

The master SVG logo lives at `assets/branding/wifi_lens_logo.svg` alongside Android VectorDrawables (`ic_wifi_lens_logo.xml`, `ic_notification_wifi_lens.xml`, `ic_router_isometric.xml`). Replace `assets/branding/wifi_lens_logo.svg` directly with your final master SVG if desired.

## Requirements

- Android 8.0 (API 26) or newer
- JDK 17
- Gradle 8.9+ (or Android Studio Ladybug+)
- Android SDK Platform 35

## GitHub Actions CI/CD

- `.github/workflows/android-build.yml` runs unit tests, builds Debug & Release APKs, and uploads both as artifacts.
- `.github/workflows/android-release.yml` publishes APKs to GitHub Releases on `v*` tags.

See [`docs/BUILD_INSTRUCTIONS.md`](docs/BUILD_INSTRUCTIONS.md), [`docs/PERMISSIONS.md`](docs/PERMISSIONS.md), and [`docs/RELEASE_SIGNING.md`](docs/RELEASE_SIGNING.md).

## License

Released under the [MIT License](LICENSE).
