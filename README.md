# GAME SPACE X — Android Gaming Center & Game Booster

**Developer:** FALL  
**Package:** `com.fall.gamespacex`  
**Stack:** Kotlin · Jetpack Compose · Material 3 · Room · Jetpack DataStore · Official Android System APIs  

## Included Features (Official Android APIs Only)
- **Game Library**: Scans installed apps via `PackageManager` (`CATEGORY_GAME`, `FLAG_IS_GAME`, plus package recognition for PUBG Mobile, MLBB, Free Fire, Genshin Impact, Honkai: Star Rail, Wuthering Waves, COD Mobile, Minecraft, Roblox, etc.), manual app add/remove, category filtering, favorites, and `getLaunchIntentForPackage` launching.
- **One-Tap Booster & Profiles**: `Power Saving`, `Balanced`, `Performance`, and `Ultra Gaming` profiles persisted in DataStore, reading Android 12+ `GameManager` mode, trimming app caches, and applying DND (`NotificationManager`), Screen Brightness (`Settings.System`), and Media Volume (`AudioManager`).
- **System & Network Monitor**: Live `ActivityManager.MemoryInfo` RAM, `BatteryManager` temperature/voltage/level, `PowerManager.currentThermalStatus` & `getThermalHeadroom`, `Choreographer.FrameCallback` FPS, `TrafficStats` RX/TX throughput, `NetworkCapabilities` transport, and real TCP Socket RTT ping measurement.
- **Floating Gaming Panel**: `WindowManager` (`TYPE_APPLICATION_OVERLAY`) foreground service HUD with draggable handle, live telemetry, quick DND, brightness slider, boost trigger, screenshot, and screen recording.
- **Screenshot & Screen Recorder**: Official `MediaProjectionManager` + `VirtualDisplay` + `ImageReader` / `MediaRecorder` saving directly to `MediaStore.Images` (`Pictures/GAME SPACE X`) and `MediaStore.Video` (`Movies/GAME SPACE X`).
- **Game Statistics**: Room `game_sessions` table recording session duration, profile used, and peak battery temperature.
- **Multi-Language**: English (`values/strings.xml`) and Bahasa Indonesia (`values-in/strings.xml`) via `AppCompatDelegate.setApplicationLocales`.

## Build APK in Android Studio
1. Open the `android-app` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. Let Gradle sync (`compileSdk 35`, `minSdk 26`, JDK 17).
3. Run **Build > Build Bundle(s) / APK(s) > Build APK(s)** or execute `./gradlew assembleDebug`.
