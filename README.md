# Stuff-3

Things 3 for Android — a Kotlin/Jetpack Compose recreation of the iOS task manager.

## Repository Structure

```
Stuff-3/
├── android/                    # Android Studio project (Kotlin + Jetpack Compose)
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/things3/android/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── model/     # Room entities, DAOs, Database
│   │   │   │   │   └── repository/# TaskRepository, ReminderReceiver
│   │   │   │   ├── ui/
│   │   │   │   │   ├── theme/     # Theme, colors, typography
│   │   │   │   │   ├── components/# TaskItem
│   │   │   │   │   └── screens/   # All app screens
│   │   │   │   └── res/           # Drawables, values, XML
│   │   │   └── AndroidManifest.xml
│   │   ├── build.gradle.kts
│   │   └── proguard-rules.pro
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradlew                  # Gradle wrapper
│   ├── gradlew.bat
│   └── gradle/wrapper/
│       └── gradle-wrapper.properties
├── .github/
│   └── workflows/
│       └── android-build.yml    # GitHub Actions: builds APK on push/PR
├── .gitignore
└── README.md
```

## Features

- Inbox, Today, Upcoming, Someday, Logbook
- Projects, Areas, Tags
- Checklists, reminders, deadlines
- Light / dark theme
- Local Room database persistence

## Build via GitHub Actions

Pushes to `main` and pull requests trigger the GitHub Actions workflow
(`.github/workflows/android-build.yml`), which builds a debug APK and
uploads it as an artifact.

## Local Build

```powershell
$env:ANDROID_HOME = "C:\path\to\android-sdk"
cd android
.\gradlew assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`
