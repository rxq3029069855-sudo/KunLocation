# Kun Location (Android)

A small native Android sample app that publishes a mock GPS location through Android's official mock-location provider API. No root required.

## Build
- Open this folder in Android Studio (Hedgehog or newer).
- Install Android SDK Platform 35 and JDK 17.
- Sync Gradle and build: Build > Build Bundle(s) / APK(s) > Build APK(s).

## Use
1. Install the APK.
2. Enable Developer options on the phone (Settings > About phone; tap Software version / Build number repeatedly; exact labels vary by vivo/OriginOS version).
3. Open Developer options > Select mock location app > Kun Location.
4. Open Kun Location, enter latitude and longitude, tap Start.
5. Tap Stop to remove the mock provider.

## Scope and limitations
- This sample targets Android GPS_PROVIDER only.
- It does not spoof Wi-Fi scan results, cellular/base-station measurements, Bluetooth beacon observations, or IP geolocation.
- Some apps and services detect or ignore mock locations. Behavior varies by Android version, vivo/OriginOS build, and target app.
- This is a starter project, not a production-hardened release. Test on a spare device first.

## Cloud build with GitHub Actions
A push to `main` automatically builds a debug APK. Open the repository's **Actions** tab, select the latest **Build Android APK** run, and download the `KunLocation-debug-apk` artifact. Extract it to get `app-debug.apk`.

The workflow builds a debug-signed APK for testing. It is not a Play Store release build.
