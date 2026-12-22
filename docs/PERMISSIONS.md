# Permissions & Privacy

WiFi Lens is **offline-first** and never collects, uploads, or shares personal data. No account, analytics SDK, or Firebase dependency is included.

| Permission | Android Version | Purpose |
| --- | --- | --- |
| `ACCESS_WIFI_STATE` | All (API 26+) | Read WiFi enabled state, connection info, and cached scan results. |
| `CHANGE_WIFI_STATE` | All (API 26+) | Request foreground OS WiFi scans via `WifiManager.startScan()`. |
| `ACCESS_NETWORK_STATE` | All (API 26+) | Inspect active WiFi transport, validated internet status, link properties, and DNS servers. |
| `INTERNET` | All (API 26+) | Used strictly by the user-initiated Diagnostics screen (gateway reachability, DNS resolution, TCP latency). |
| `ACCESS_FINE_LOCATION` | All (API 26+) | Required by Android to read SSID/BSSID and broadcast WiFi scan results on API 26–32 and for connected SSID/BSSID on API 33+. |
| `ACCESS_COARSE_LOCATION` | API 26–32 | Paired with fine location on older Android versions. |
| `NEARBY_WIFI_DEVICES` | API 33+ | Allows WiFi scanning without deriving physical location (`usesPermissionFlags="neverForLocation"`). |
| `POST_NOTIFICATIONS` | API 33+ | Optional permission for signal alert notifications. |

## Android Scan Throttling

Starting in Android 9 (API 28), the OS limits foreground apps to 4 `startScan()` calls per 2 minutes. WiFi Lens never attempts to bypass throttling; when throttled, it informs the user clearly and displays the latest OS-cached results.
