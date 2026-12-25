# Bloxium

A Rust-powered Android companion for organizing Roblox-related local settings and profiles.

## Implemented in this build

- Jetpack Compose Android interface with four preset themes and a custom HEX accent color.
- Custom wallpaper picker with persisted Android document permission.
- Custom TTF/OTF font import, stored privately by Bloxium and applied to the app typography.
- Local FastFlags draft manager: add, edit, delete, search, enable/disable, JSON import/export.
- Rust FastFlags format validator through JNI, with Kotlin fallback.
- Typed-prefix catalog and duplicate-name detection.
- Local profiles that save and restore FastFlags draft sets.
- Backup and restore for local flags, profiles, theme, animation preference, and custom accent color.
- Roblox package detection, public package metadata, and safe launch through Android's package-launch API.
- Manual link to the official Play Store listing for Roblox update checks.
- Local history of Roblox versions observed when the user launches Roblox from Bloxium.
- Optional, opt-in history of launches initiated by the Bloxium button.
- Device diagnostics and Bloxium-owned event logs.
- GitHub Actions build for an arm64-v8a debug APK and Rust unit tests.

## FastFlags compatibility boundary

A syntactically valid FastFlag is **not** proof that Roblox recognizes or supports it. The current validator checks only a conservative set of name prefixes and their value formats, and reports the key as support-unconfirmed. There is no claim that an unknown key is valid for the current Roblox version.

Flags remain local drafts. This app does not write into Roblox private storage, patch the Roblox package, inject code, downgrade/replace the client, or bypass Android restrictions. It does not report a FastFlag as applied.

## Integrations not provided

- Discord Rich Presence is not integrated; no false activity is sent.
- Roblox server history is not available through an official interface in this app.
- Activity Tracking only stores opt-in launch events initiated by Bloxium. It does not monitor other apps in the background or measure session duration.
- Roblox updates are checked by opening the official Play Store listing; Bloxium does not install or replace Roblox packages itself.
- Current version history is local and records versions observed through Bloxium launches. It is not a remote Roblox release feed.

## Technology

- Android UI: Kotlin + Jetpack Compose
- Native validation core: Rust + JNI
- Local settings: Android SharedPreferences
- Backup/import/export: Android document picker + JSON
- Wallpapers: Coil Compose
- Minimum Android version: 8.0 (API 26)
- Native APK target: arm64-v8a

## Build

The GitHub Actions workflow builds the Rust JNI library, runs Rust unit tests, assembles the debug APK, and uploads it as the `Bloxium-debug-arm64` artifact.

Open the repository's **Actions** tab and select a successful **Build Bloxium Android** run to download the artifact.
