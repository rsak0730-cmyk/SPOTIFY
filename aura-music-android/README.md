# Aura Music (Android)

A fresh Kotlin + Jetpack Compose Android client starter for a unified music-service interface.

## Project scope
- Native Android application built with Kotlin and Jetpack Compose.
- Custom dark, flowing-gradient interface with translucent surfaces (no blur dependency).
- Home, Search, and Library navigation.
- Provider integration is intentionally not connected yet.

## Important service limitations
- Spotify Web API provides permitted catalogue metadata and account features; it does not provide unrestricted audio streams.
- Spotify playback control is subject to Spotify's current SDK, account, device, and policy requirements.
- YouTube Music has no official public API for its full consumer music catalogue and playback experience.
- This starter does not scrape services, extract streams, or bypass subscriptions. Provider adapters must use supported official flows.

## Open in Android Studio
1. Open the `aura-music-android` directory.
2. Allow Gradle sync.
3. Run the `app` configuration on an Android device or emulator (min SDK 26).

## Next implementation steps
1. Add Spotify OAuth Authorization Code with PKCE.
2. Add permitted Spotify Web API search and metadata.
3. Add supported Spotify playback handoff/control.
4. Add YouTube Music link handoff and supported metadata only.
5. Add persistent library and playback state.

Do not commit API secrets. A public Android app should not contain a Spotify client secret.
