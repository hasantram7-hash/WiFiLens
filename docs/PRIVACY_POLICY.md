# Privacy Policy — WiFi Lens

**App:** WiFi Lens — Pro Gaming Network & WiFi Analyzer  
**Developer:** Hem Narayan  
**Last Updated:** December 2026

## 1. Local Data Storage
WiFi Lens stores scan history, saved favorite networks, and preferences (theme mode, monitor interval, display toggles) locally on your device using Android Room and DataStore. You can delete scan history at any time in the **History** screen.

## 2. Permissions Used
- **Nearby WiFi Devices** (Android 13+) and **Location** (Android 8–12 / SSID & BSSID access): Required by Android to read nearby WiFi scan results and connection metadata.
- **WiFi / Network State / Internet**: Used to inspect network status, perform user-initiated diagnostics, and load optional ads when consented.
- **Post Notifications** (Optional): Only for signal alert preferences when supported.

WiFi Lens does **not** request contacts, SMS, microphone, or camera access.

## 3. Diagnostic Requests & Local Discovery
- **Diagnostics / DNS Benchmark / Gaming Tester:** Sends direct TCP/DNS requests only when triggered by the user to the gateway or selected host (e.g., `1.1.1.1`, `8.8.8.8`, `9.9.9.9`, or user-supplied host/port).
- **LAN Device Discovery:** Uses Android's native `NsdManager` (mDNS/DNS-SD) strictly on your local WiFi subnet.

## 4. Advertising & Consent (Google AdMob & UMP)
WiFi Lens includes the **Google Mobile Ads SDK (`play-services-ads`)** and **Google User Messaging Platform (`user-messaging-platform`)**.
- Where required by law, a consent form is displayed before initializing advertising requests.
- Subject to consent and regional rules, Google may collect and process advertising identifiers, IP-derived approximate location, device/app diagnostics, and ad interaction data.
- Google Privacy Policy: https://policies.google.com/privacy
- Where applicable, users may revisit consent preferences in **Settings → Ad Privacy Choices**.

## 5. Data Sharing & Deletion
WiFi Lens does **not** transmit your WiFi scan history or favorite network list to a developer-operated server. Clear local data anytime via **History** or Android app storage settings, or uninstall the app. Third-party advertising data is subject to Google's privacy controls and retention policies.

## 6. Contact & Policy Updates
For privacy inquiries, contact the maintainer through the official repository or store listing contact link. Updates to this policy will be reflected in both the repository and the in-app **Privacy Policy** screen.
