# Release Signing with GitHub Secrets

Never commit `.jks`, `.keystore`, or password files to Git.

## 1. Generate a Release Keystore Locally

```bash
keytool -genkey -v -keystore wifi-lens-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias wifilens
```

## 2. Base64-Encode the Keystore

- **macOS / Linux:**
  ```bash
  base64 -w 0 wifi-lens-release.jks
  ```
- **PowerShell (Windows):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("wifi-lens-release.jks"))
  ```

## 3. Add GitHub Repository Secrets

In your GitHub repo: **Settings → Secrets and variables → Actions → New repository secret**:

| Secret Name | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 output from step 2 |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias (e.g., `wifilens`) |
| `ANDROID_KEY_PASSWORD` | Key password |

When all four secrets are configured, both `.github/workflows/android-build.yml` and `.github/workflows/android-release.yml` automatically decode the keystore into a temporary runner directory and sign the Release APK. Without those secrets, the workflows safely build an **unsigned** Release APK.

## 4. Publish a Release

```bash
git tag v1.0.0
git push origin v1.0.0
```
