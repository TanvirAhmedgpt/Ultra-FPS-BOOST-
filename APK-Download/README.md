# ULTRA FPS v1.2.0 — Installable APK & Ready Manifest

- **APK File:** `ULTRA-FPS-v1.2.0-debug.apk`
- **Package ID:** `com.aistudio.ultrafps.tnaqvx`
- **Version:** `1.2.0` (`versionCode = 3`)
- **Mandatory Update Manifest:** `update-manifest.json` (ready to upload with tag `v1.2.0` on GitHub Releases!)
- **Checksum:** See `SHA256.txt`

## Why Updates Were Not Showing Before
Your GitHub link (`https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-`) IS **100% correct and public** (`HTTP 200`).
However, **no GitHub Release has been published yet** (`releases: []`), so `update-manifest.json` returned `HTTP 404`.

## How to Publish an Update (2 Easy Ways)

### Method A — Fastest Manual Release Test (Right Now!)
1. Go to `https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases/new`
2. Tag version: `v1.2.0`
3. Upload **both files** from this folder (`APK-Download/`):
   - `ULTRA-FPS-v1.2.0-debug.apk`
   - `update-manifest.json`
4. Click **Publish release**.
5. Any older app (`v1.0` or `v1.1.0`) opened afterwards will immediately lock with **"PLEASE UPDATE! • আপডেট করুন প্লিজ!"** and block use until updated!

### Method B — Automated Signed Release (Recommended for Production)
1. Sync this project to GitHub (`main`).
2. Add Secrets at `Settings → Secrets and variables → Actions`:
   - `ANDROID_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`
3. Bump `versionCode`/`versionName` in `app/build.gradle.kts`, then push to the `release` branch (or tag `v1.3.0`).
4. GitHub Actions builds, verifies signature, computes SHA-256, sets `mandatory: true` & `minSupportedVersion`, and publishes automatically.
