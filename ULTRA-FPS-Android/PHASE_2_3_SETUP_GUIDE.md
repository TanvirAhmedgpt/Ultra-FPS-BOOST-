# ULTRA FPS — Phase 2 & 3 GitHub Releases Setup Guide

**Repository:** `https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-`  
**Owner & Developer:** Mohammad Tanvir Ahmed  
**Package ID:** `com.aistudio.ultrafps.tnaqvx`

## Important Note
- Changes made inside Google AI Studio do **not** automatically update already-installed APKs. You must **sync/push** this project to GitHub first, then push to the `release` branch (or tag `v1.0.1`, etc.) to trigger a new signed release.
- **GitHub Releases Visibility:** APKs uploaded to a public GitHub Release can be downloaded by anyone who has the URL. In-app SHA-256 and `packageName` verification ensures only matching, unmodified builds can be installed.

## 1. Create Your Signing Keystore (One-Time, Keep Private!)
Run locally on your computer (NEVER commit `.jks` files to GitHub):

```bash
keytool -genkeypair -v -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Encode it to Base64:
```bash
# macOS / Linux:
base64 -w 0 my-upload-key.jks > keystore.b64
# Windows PowerShell:
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Out-File -Encoding ascii keystore.b64
```

## 2. Add Encrypted GitHub Repository Secrets
Open `https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/settings/secrets/actions` and add:
- `ANDROID_KEYSTORE_BASE64`: contents of `keystore.b64`
- `STORE_PASSWORD`: your keystore password
- `KEY_PASSWORD`: your key password (alias must remain `upload` to match `app/build.gradle.kts`)

## 3. Publish a New Update
1. Increment `versionCode` and `versionName` in `app/build.gradle.kts` (e.g., `versionCode = 2`, `versionName = "1.1.0"`).
2. Sync/push this project to GitHub.
3. Push to the `release` branch (or create a tag like `v1.1.0`, or run the workflow manually from the **Actions** tab).
4. GitHub Actions will:
   - Run unit tests
   - Build & sign `app-release.apk`
   - Verify signature (`apksigner`) and `packageName` (`com.aistudio.ultrafps.tnaqvx`)
   - Generate `update-manifest.json` with SHA-256 checksum
   - Publish `ultra-fps.apk` and `update-manifest.json` to GitHub Releases

## 4. Rollback a Bad Release
1. Open `https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases`.
2. Delete or mark the faulty release as a **pre-release / draft**.
3. Promote the previous known-good release as **Latest** so `.../releases/latest/download/update-manifest.json` immediately points back to it.

## 5. Default In-App Manifest Endpoint
Already configured in `ReleaseConfig.DEFAULT_MANIFEST_URL`:
`https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases/latest/download/update-manifest.json`
