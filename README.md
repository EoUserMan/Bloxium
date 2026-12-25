# Bloxium

A Rust-powered Android companion for Roblox customization and management.

## Project status

The repository starts with the Android interface foundation. The first milestone is a native Jetpack Compose UI with navigation, dashboard, FastFlags workspace, personalization, profiles, and diagnostics.

## Architecture

- Android UI: Kotlin + Jetpack Compose
- Core engine: Rust (planned; connected through JNI in a later milestone)
- Local preferences and profiles: Android DataStore / SQLite (planned)

## Safety and compatibility

Bloxium is a companion app. It does not modify, inject into, or bypass protections in the Roblox client. FastFlags shown in the interface are locally managed drafts until a supported, documented application mechanism is verified.

## Build

Open this project in Android Studio with Android SDK 35 installed, or use the included GitHub Actions workflow to build a debug APK.
