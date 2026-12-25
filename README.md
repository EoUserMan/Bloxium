# Bloxium

A Rust-powered Android companion for organizing Roblox-related local settings and profiles.

## Included in the current implementation

- Jetpack Compose Android interface with four color themes.
- Local FastFlags draft manager: add, edit, delete, search, enable/disable, JSON import/export.
- FastFlags format validator implemented in Rust through JNI, with Kotlin fallback.
- Local profiles that save and restore FastFlags draft sets.
- Full backup and restore for local flags, profiles, and appearance preferences.
- Roblox package detection and safe launch through Android's package launcher.
- Device diagnostics and Bloxium-owned event logs.

## Important compatibility boundary

A syntactically valid FastFlag is **not** proof that Roblox recognizes or supports it. The current manager validates only the name/value format. It does not write to Roblox's private app storage, patch the Roblox package, inject code, or bypass Android restrictions. For this reason, flags are stored as local drafts and the app never reports them as applied to the game.

The Android app can detect the official Roblox package and launch it using Android's public package-launch API. It does not inspect private game data or collect Roblox logcat output.

## Technology

- Android UI: Kotlin + Jetpack Compose
- Native validation core: Rust + JNI
- Local settings: Android SharedPreferences
- Backup/import/export: Android document picker + JSON
- Minimum Android version: 8.0 (API 26)
- CI target for the current native APK: arm64-v8a

## Build

The GitHub Actions workflow builds the Rust JNI library, runs the Rust unit tests, assembles a debug APK, and uploads it as the `Bloxium-debug-arm64` artifact.

Open the repository's **Actions** tab and select the latest **Build Bloxium Android** run to find the APK artifact after a successful build.
