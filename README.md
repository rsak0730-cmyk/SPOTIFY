# GlassTone — Offline Music Player

GlassTone is an Android music player focused on music already stored on your device. It does not bundle sample/demo songs, stream music, or require an account or network connection for playback.

## Current features
- Scans device audio through Android MediaStore after permission is granted.
- Plays local audio with AndroidX Media3 ExoPlayer.
- Home, Search, Library, and Liked Songs tabs.
- Favourite/like toggles and a compact now-playing bar.
- Play all, pause/resume, and next-track controls.
- Dark liquid-glass-inspired interface.

## Build
- Android Studio with JDK 17 and Android SDK 35, or Gradle 8.9.
- Run `gradle assembleDebug` from the project root.
- APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
Every push to `main` runs `.github/workflows/android-debug.yml`. The workflow builds the debug APK and uploads it as the `GlassTone-debug-apk` artifact.

## Privacy
The app only queries local audio through MediaStore. No audio is uploaded. The app has no internet permission and no bundled music files.
