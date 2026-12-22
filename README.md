# Hikers Home: Android TV Launcher

A custom home-screen launcher for Android TV, built for my Hikers smart TV. It replaces the stock home screen with a fast, remote-friendly grid of apps.

Built with **Kotlin** and **Jetpack Compose for TV**.

## Features

- Clock and date header
- Row of every installed app, with focus animations designed for a TV remote
- Pinned shortcuts row for your favourite apps, in the order you choose
- Apps sorted by most recently used, once you grant Usage Access
- Long-press an app to open it, pin it, move it along the row, hide it, see its App Info or uninstall it
- Newly installed apps appear by themselves, without leaving the home screen
- Home always comes back to the home screen, and Back closes the menu instead of the launcher
- Settings screen with six background colour themes and tile sizes, and hidden apps to bring back
- Registers as a HOME and LEANBACK launcher, so it can be set as the TV's default home screen

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/hikers/tvlauncher/
│   ├── MainActivity.kt          # Screen navigation and system intents
│   ├── data/
│   │   ├── HomeLayout.kt        # Rules for pinning, ordering and hiding (tested)
│   │   ├── AppRepository.kt     # Installed apps, icons, usage stats
│   │   └── LauncherPrefs.kt     # Pinned apps, wallpaper and tile settings
│   └── ui/
│       ├── HomeScreen.kt
│       ├── SettingsScreen.kt
│       └── theme/LauncherTheme.kt
└── res/
```

## Build

You can download the APK without building it yourself. Every push to `main` builds a debug APK through GitHub Actions. Open the **Actions** tab, choose the latest run, and download `hikers-tv-launcher-debug`.

To build it locally, you need JDK 17 and Gradle 8.11+:

```bash
gradle assembleDebug
```

## Install on the TV

1. Turn on **Developer options** and **USB/Network debugging** on the TV.
2. Connect over the network: `adb connect <tv-ip>:5555`
3. Install the APK: `adb install -r app-debug.apk`
4. Press **Home** on the remote and choose **Hikers Home** as the default launcher.

## Tech

Kotlin 2.1 · Jetpack Compose · Compose for TV (tv-material) · Android Gradle Plugin 8.9 · minSdk 26 / targetSdk 35
