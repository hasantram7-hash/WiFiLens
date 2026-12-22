# Build Instructions

## Option 1: GitHub Actions (Recommended Zero-Setup Build)

1. Push the `WiFiLens` directory to a GitHub repository.
2. Open the **Actions** tab and wait for **Android CI Build** to finish.
3. Download **WiFiLens-debug-apk** (ready to install immediately on Android devices) or **WiFiLens-release-apk** from the workflow run artifacts.

The workflow uses `gradle/actions/setup-gradle@v4` with Gradle **8.9** and Temurin **JDK 17**, so it works even before regenerating `gradle/wrapper/gradle-wrapper.jar`.

## Option 2: Android Studio

1. Open `WiFiLens/` in Android Studio Ladybug (2024.2+) or newer.
2. Allow Gradle Sync to complete (it will download AGP 8.7.2, Kotlin 2.0.21, Compose BOM, Room, and DataStore).
3. Select a physical Android 8.0+ device and click **Run**.

## Option 3: Command Line

If `gradle-wrapper.jar` is not yet present locally, run once with Gradle 8.9+:

```bash
gradle wrapper --gradle-version 8.9
```

Then run tests and builds:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

### APK Output Locations

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk` (or `app-release.apk` when signing environment variables are configured)
