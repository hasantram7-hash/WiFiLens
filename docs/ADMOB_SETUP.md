# Google AdMob & UMP Setup Guide

WiFi Lens uses **Google Mobile Ads SDK (`23.6.0`)** and **Google User Messaging Platform (`3.1.0`)**, configured to match Kotlin `2.0.21` and `compileSdk = 35`.

## Safe Default Behavior (Test Ads)
Debug builds (and release builds without overrides) **automatically use Google's official test AdMob IDs** to prevent accidental invalid traffic and avoid committing live IDs into source code:

- Test App ID: `ca-app-pub-3940256099942544~3347511713`
- Test Banner Unit ID: `ca-app-pub-3940256099942544/6300978111`
- Test Rewarded Unit ID: `ca-app-pub-3940256099942544/5224354917`
- Test Rewarded Interstitial Unit ID: `ca-app-pub-3940256099942544/5354046379`

## Production Configuration (No Hardcoded Secrets)
`app/build.gradle.kts` reads production IDs from **Gradle properties** (e.g., `~/.gradle/gradle.properties` or `-P` flags) or **environment variables / GitHub Actions Secrets**:

| Variable / Secret Name | Ad Format |
| --- | --- |
| `ADMOB_APP_ID` | Android AdMob App ID (`~` format) |
| `ADMOB_BANNER_UNIT_ID` | Banner Ad Unit ID (`/` format) |
| `ADMOB_REWARDED_UNIT_ID` | Rewarded Ad Unit ID (`/` format) |
| `ADMOB_REWARDED_INTERSTITIAL_UNIT_ID` | Rewarded Interstitial Ad Unit ID (`/` format) |

### Option A: Local Release Build (`local` or `~/.gradle/gradle.properties`)
Add these lines to your local **untracked** `~/.gradle/gradle.properties` (never commit live IDs if your repository is public):

```properties
ADMOB_APP_ID=YOUR_ADMOB_APP_ID
ADMOB_BANNER_UNIT_ID=YOUR_BANNER_UNIT_ID
ADMOB_REWARDED_UNIT_ID=YOUR_REWARDED_UNIT_ID
ADMOB_REWARDED_INTERSTITIAL_UNIT_ID=YOUR_REWARDED_INTERSTITIAL_UNIT_ID
```

### Option B: GitHub Actions Secrets
1. Go to **Repository → Settings → Secrets and variables → Actions**.
2. Add the 4 secrets listed in the table above.
3. Pass them as `env:` entries in the `assembleRelease` step of `.github/workflows/android-build.yml`.

## Placement Policy & UMP Consent
- Banner ads appear **only below Network Tools on HomeScreen**, never over gauges, charts, active scans, permission dialogs, or primary action buttons.
- `ConsentAndAdsManager` calls `UserMessagingPlatform` before calling `MobileAds.initialize(...)`.
- If the user is offline or an ad fails to load, `AdMobBannerSlot` collapses cleanly without blank gaps or crashes.
- Rewarded and Rewarded Interstitial loaders are ready in `ConsentAndAdsManager` for optional user-initiated actions only.
