# WallFlow Android — Phone Wallpaper Changer

A complete **Kotlin + Jetpack Compose + Material 3** Android app that changes your phone's **Home Screen**, **Lock Screen**, or **Both** automatically in the background.

## Features
- **Real Background Auto-Changer** powered by `WorkManager` + `WallpaperManager` (`15 min`, `30 min`, `1 hr`, `3 hr`, `6 hr`, `12 hr`, `Daily`).
- **12 Built-in Offline HD Wallpapers** (Nature, AMOLED, Abstract, Space) rendered procedurally via Android `Canvas` — zero broken links or internet required.
- **Gallery Photo Picker** (`PickMultipleVisualMedia`) — add your own phone photos with persistent URI permissions directly into the rotation queue.
- **Home / Lock / Both Screen Targeting** + **Shuffle Queue** + **Favorites**.
- **Persistent Settings** stored safely via Jetpack `DataStore`.
- **Instant "Change Wallpaper Now"** button for quick testing.

## Project Structure
```text
WallFlowAndroid/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/{strings.xml, themes.xml}
        └── java/com/wallflow/app/
            ├── MainActivity.kt
            ├── data/
            │   ├── WallpaperModels.kt
            │   ├── WallpaperRenderer.kt
            │   └── WallpaperPreferences.kt
            ├── worker/
            │   ├── WallpaperApplier.kt
            │   ├── WallpaperChangeWorker.kt
            │   └── WallpaperScheduler.kt
            └── ui/
                ├── WallFlowScreen.kt
                └── theme/WallFlowTheme.kt
```

## How to Build & Run on Your Phone
1. Open **Android Studio** (Ladybug or newer recommended).
2. Click **Open** and select the `WallFlowAndroid` folder.
3. Let Gradle sync finish (installs Compose BOM, WorkManager, DataStore automatically).
4. Connect your Android phone via USB (with **USB Debugging** enabled) or start an Emulator.
5. Press **Run (▶)** — or go to **Build → Build Bundle(s) / APK(s) → Build APK(s)** to generate an installable `.apk`.

## Notes
- Android `WorkManager` enforces a minimum periodic interval of **15 minutes** to protect battery life.
- On some OEM skins (Xiaomi/MIUI, OnePlus, Samsung), allow **No restrictions** under *App Info → Battery* so background rotation runs right on time.
