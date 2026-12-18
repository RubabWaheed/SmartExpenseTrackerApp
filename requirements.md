# Requirements

Everything you need to build, run and test **Smart Expense Tracker** by Rubab Waheed.

## 1. Development machine

| Item | Needed | Notes |
|------|--------|-------|
| Operating system | Windows 10/11, macOS 12+, or Linux (64-bit) | Any works |
| RAM | 8 GB minimum, 16 GB recommended | Emulator is memory hungry |
| Free disk space | 10 GB | Android Studio + SDK + emulator image |
| Internet | Required for the first Gradle sync | Later builds work offline |

## 2. Software

| Tool | Version | Why |
|------|---------|-----|
| Android Studio | Koala (2024.1) or newer | IDE, SDK manager, emulator |
| JDK | 17 | Bundled with Android Studio (JBR 17) |
| Android SDK Platform | API 34 | `compileSdk` and `targetSdk` |
| Android Build-Tools | 34.x | Installed by SDK Manager |
| Gradle | 8.7 | Downloaded by `gradlew` automatically |
| Android Gradle Plugin | 8.5.2 | Declared in the project |
| Git (optional) | any | For GitHub builds |

## 3. Target device

| Item | Value |
|------|-------|
| Minimum Android | 8.0 (API 26) |
| Target Android | 14 (API 34) |
| Camera | Needed only for receipt photos |
| Internet | Needed only for Firebase login and live currency rates |
| Material You colours | Android 12 or newer |
| Notification permission | Asked on Android 13 or newer |

## 4. Project libraries

All are fetched by Gradle, nothing to install by hand.

| Library | Version | Used for |
|---------|---------|----------|
| androidx.appcompat | 1.7.0 | Activities and theming |
| androidx.activity | 1.9.0 | Permission and camera result APIs |
| androidx.core | 1.13.1 | FileProvider, compat helpers |
| androidx.recyclerview | 1.3.2 | Expense list |
| androidx.exifinterface | 1.3.7 | Correct receipt photo rotation |
| Material Components | 1.12.0 | Material 3 widgets, dynamic colour |
| Firebase BoM | 33.1.2 | Version alignment for Firebase |
| firebase-auth | from BoM | Email and password login |
| JUnit | 4.13.2 | Unit tests |

## 5. External services

| Service | Required? | Setup |
|---------|-----------|-------|
| Firebase Authentication | Optional | Add your own `app/google-services.json` (see README) |
| ExchangeRate-API open endpoint | Optional | No key needed |

Without either one, the app still runs fully using **Continue offline** and the cached rates.

## 6. Permissions the app asks for

| Permission | Reason |
|------------|--------|
| `INTERNET` | Currency rates and Firebase login |
| `POST_NOTIFICATIONS` | 80% and 100% budget alerts |
| Camera (through an intent) | Receipt photos, no direct permission required |

## 7. Quick checklist

- [ ] Android Studio installed
- [ ] SDK Platform 34 installed
- [ ] Project opened and Gradle sync finished
- [ ] Emulator or phone ready (Android 8.0+)
- [ ] *(optional)* `google-services.json` placed in `app/`
- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew assembleDebug` produces `app-debug.apk`
