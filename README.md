# Eny Discount Calculator

Native Android app source project (Kotlin).

## Features
- Integer-only current price input.
- Integer discount percentage input (0–100).
- Read-only calculated final price.
- Responsive native layout.
- Footer: `Produced for Eny❤️`.

## Calculation
`final price = current price × (100 − discount percentage) ÷ 100`

The result is rounded to the nearest integer.

## Build an APK
1. Open this folder in Android Studio.
2. Allow Gradle sync to finish (Android SDK Platform 35 is required).
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Android Studio creates the APK at:
   `app/build/outputs/apk/debug/app-debug.apk`

This source project has not been compiled in this environment because Android SDK/Gradle build tools are not installed here; therefore no APK binary is included.
