# Things 3 for Android

A Kotlin/Android recreation of Things 3 (v3.20.8) by Cultured Code.

## Overview

This project is a ground-up Android/Kotlin rebuild of the iOS app "Things 3" based on
analysis of the compiled iOS bundle (`Stuff-3/Things3-3.20.8/`). No Swift source code was
available, so the app was rebuilt from:

- Assets extracted from `Assets.car` (icons, splash screens)
- Localized strings from `Localizable.strings`
- UI layout and behavior inferred from the compiled app bundle

## Features

- **Inbox** — capture new to-dos quickly
- **Today** — tasks due today
- **Upcoming** — scheduled and dated tasks
- **Someday** — tasks without a date
- **Logbook** — completed tasks
- **Projects** — group related to-dos
- **Areas** — organize projects into areas
- **Tags** — tag tasks for cross-cutting organization
- **Checklists** — subtasks within each to-do
- **Reminders** — scheduled notifications
- **Dark/Light theme** — matches iOS appearance
- **Local database** — Room persistence

## Project Structure

```
Stuff-3/android/
├── build.gradle.kts           # Top-level Gradle config
├── settings.gradle.kts        # Module declaration
├── gradle.properties          # Gradle settings
├── build-apk.ps1              # PowerShell build script (Windows)
├── gradlew                    # Gradle wrapper (Unix)
├── gradlew.bat                # Gradle wrapper (Windows)
├── gradle/wrapper/
│   └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts       # App-level Gradle config
    ├── proguard-rules.pro
    ├── src/
    │   ├── main/
    │   │   ├── AndroidManifest.xml
    │   │   ├── java/com/things3/android/
    │   │   │   ├── MainActivity.kt
    │   │   │   ├── data/
    │   │   │   │   ├── model/          # Room entities, DAOs, Database
    │   │   │   │   └── repository/     # TaskRepository, ReminderReceiver
    │   │   │   ├── ui/
    │   │   │   │   ├── theme/          # Theme, colors, typography
    │   │   │   │   ├── components/     # TaskItem
    │   │   │   │   └── screens/        # All screens (MainNavigation, Inbox, Today, etc.)
    │   │   └── res/
    │   │       ├── drawable/           # Vector icons, splash screen
    │   │       ├── mipmap-*/           # App icons
    │   │       ├── values/             # Strings, colors (light), themes
    │   │       ├── values-night/       # Colors (dark)
    │   │       ├── navigation/
    │   │       └── xml/                # Backup rules
    │   └── ...
```

## Build Requirements

- **JDK 17** or newer
- **Android SDK** with:
  - API 35 (compileSdk)
  - Build Tools 36.0.0
  - Platform: android-35
- **Gradle** 8.2+ (or use the included wrapper)
- **ANDROID_HOME** or **ANDROID_SDK_ROOT** environment variable set

Your machine already has:
- Android SDK at: `C:\Users\tswix\dev\android-sdk`
- API 35 platform installed
- Build tools 34.0.0 and 36.0.0 installed

## Build Instructions

### Option 1: PowerShell (Windows) — Recommended

```powershell
# Set the Android SDK path
$env:ANDROID_HOME = "C:\Users\tswix\dev\android-sdk"
$env:ANDROID_SDK_ROOT = "C:\Users\tswix\dev\android-sdk"

# Run the build script
pwsh C:\Users\tswix\Desktop\Stuff-3\android\build-apk.ps1
```

### Option 2: Gradle Wrapper directly

```powershell
cd C:\Users\tswix\Desktop\Stuff-3\android

# Set SDK path
$env:ANDROID_HOME = "C:\Users\tswix\dev\android-sdk"

# Build debug APK
.\gradlew assembleDebug
```

The APK will be output to:
```
android/app/build/outputs/apk/debug/app-debug.apk
```

### Install on Device

```powershell
adb install android/app/build/outputs/apk/debug/app-debug.apk
```

## Workflow (Manual)

1. Open PowerShell in the `android/` directory
2. Set `$env:ANDROID_HOME = "C:\Users\tswix\dev\android-sdk"`
3. Run `.\gradlew assembleDebug`
4. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`
5. Install with `adb install app/build/outputs/apk/debug/app-debug.apk`

## Repository Reorganization

Once the Android build is complete, the original iOS files should be removed:

```
Stuff-3/
├── android/          <-- New Android project (keep)
├── Things3-3.20.8/   <-- Original iOS bundle (delete after build)
└── README.md
```

Delete `Things3-3.20.8/` after verifying the APK builds and installs successfully.

## Notes

- This is a clean-room Android implementation; no Swift/Objective-C code was reused
- The UI matches the Things 3 design language (colors, typography, spacing)
- Data persists locally via Room database
- Reminders use Android AlarmManager + NotificationChannel
