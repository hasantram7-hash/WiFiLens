# Termux APK Build & GitHub Workflow Guide

## Requirements Check (Actual Project Versions)
- **Gradle Wrapper:** `8.9`
- **Android Gradle Plugin (AGP):** `8.7.2`
- **Kotlin:** `2.0.21`
- **Compatible JDK:** **OpenJDK 17** (`compileOptions` & `kotlinOptions.jvmTarget = "17"`)
- **compileSdk / targetSdk:** `35` (`minSdk = 26`, Android 8.0+)

## Quick Termux Setup
```bash
pkg update && pkg upgrade -y
pkg install git openjdk-17 -y
git clone YOUR_GITHUB_REPOSITORY_URL
cd WiFiLens
chmod +x scripts/termux-build.sh
bash scripts/termux-build.sh
```

## Important Termux Limitation
Stock Termux on Android **does not ship official Google Android SDK `platforms;android-35` or `aapt2` ARM64 build-tools out of the box**. Running `scripts/termux-build.sh` will automatically detect whether `ANDROID_HOME` / `ANDROID_SDK_ROOT` exists:
- **If a compatible SDK is installed:** it runs `./gradlew testDebugUnitTest assembleDebug --no-daemon` and outputs:
  `app/build/outputs/apk/debug/app-debug.apk`
- **If no SDK is installed:** it exits cleanly and recommends downloading the ready-built APK from **GitHub Actions**.

## Recommended Reliable Alternative (GitHub Actions Artifact)
1. Upload/push the `WiFiLens/` directory to your GitHub repository.
2. Open the **Actions** tab on GitHub and wait for **Android Build** (`.github/workflows/android-build.yml`) to complete.
3. Download **`app-debug`** (or signed release APK if secrets are configured) directly from your phone browser and install it.

## Installing & Signing Notes
- **Debug APK:** Enable *Install unknown apps* for your browser or file manager, then tap `app-debug.apk`.
- **Release APK Signing:** Never commit `.jks` / `.keystore` files to GitHub. Create a keystore locally with `keytool`, store it safely offline, and pass `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` via GitHub Actions Secrets so future updates stay compatible.
