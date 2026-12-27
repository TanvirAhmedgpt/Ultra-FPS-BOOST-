# ULTRA FPS — APK Download (v2.9.0)

- **File:** `ULTRA-FPS-v2.9.0-debug.apk`
- **Package:** `com.aistudio.ultrafps.tnaqvx`
- **Version:** `2.9.0` (`versionCode: 20`)
- **Size:** ~30.86 MB (32,360,941 bytes)
- **SHA-256:** `751a2a3e1e58b29d013c768d653ca3b2edce29fe77b15f43323ec4da485717cf`

## What's New in v2.9.0
- **Fixed "Firebase App Check token is invalid" on Real Phones:** Normal launcher launches on phones now automatically use **reCAPTCHA Enterprise App Check** (using the provisioned site key) instead of an unregistered random local debug UUID, while preserving AI Studio harness debug-token testing. Added an honest **Local Hardware Calibrator** button on any network/Play Services error so tuning is never blocked, plus an **AI App Check Provider** diagnostic row in Settings.
- **Friendly Bangla + English Mixed UX & Headshot Feel Guide:** Replaced English-only jargon in **Headshot Feel** (`স্থির (Steady)`, `প্রো লক (Pro)`, `ফাস্ট স্ন্যাপ (Snap)`), Headshot Pro Lab, Game Profile Editor, Owner Preset Dialog, and the Floating HUD with simple Bangla + English Mixed labels and clear **কেন ও কীভাবে কাজ করে (Why & How)** explanations.
- **Interactive Headshot Drag Practice Pad (Boost & HUD tabs):** Practice chest-to-head upward J-drags on an in-app touch pad that measures swipe distance (`dp`), velocity (`dp/s`), and lock `%` to tell you live whether your thumb is overshooting (need `Steady`) or stopping on chest (need `Snap`).
- **1-Glance Pre-Match Readiness Strip & Full-App Audit Fixes:** Added a 4-pill readiness bar (`BOOST`, `Hz/Temp`, `HUD`, `SETUP`) on Home, synced manual DPI boost balancing on Home's Headshot Pro Lab, and wired `PostMatchReportCard` inside Monitor.

## Upload Checklist (GitHub Releases)
1. Go to https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases/new
2. Tag: `v2.9.0` (must match `apkUrl` inside `update-manifest.json`).
3. Scroll to the **bottom** box: **"Attach binaries by dropping them here or selecting them"**.
4. Upload BOTH files from this folder (make sure no duplicate `update-manifest.1.json` exists!):
   - `ULTRA-FPS-v2.9.0-debug.apk`
   - `update-manifest.json`
5. Click **Publish release**.
