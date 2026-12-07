# HexNFC Pixel 2.0
Independent read-only NFC viewer; not a modification of the original APK. No write or fare functionality. Scans UID, technology, NFC-A metadata, cached NDEF data and Ultralight header pages 0–3. Export via Android document picker. Does not require internet permission.

## Build
Open this folder in Android Studio with JDK 17, Android SDK 35, and Gradle 8.11.1. Sync and choose Build APK(s), or run `gradle :app:assembleDebug`. Output: app/build/outputs/apk/debug/app-debug.apk. Alternatively upload all project files, including .github, into your own private GitHub repository and run the Build Android APK workflow. Download its artifact and extract the APK.

## Install
Transfer the debug APK to the phone, open it, and permit installation from that source if prompted. Enable NFC and open the application before scanning. Only install APKs you trust.

## Limitations
Source created but not compiled or device-tested in the authoring environment. Targets API 35, with intended forward compatibility, not verified Pixel 11 Pro or Android 17 certification. Ultralight support depends on handset and tag. No transit balance interpretation, full protected-memory dump, or tag writing. The APK uses a different package name and can coexist with the old app if installed.
