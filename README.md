# JARVIS Assistant

A Kotlin/XML Android voice-assistant project using the Gemini Live API over a TLS WebSocket. The app is explicitly conversational: it does not automate Android controls, place calls, send messages, or run background microphone monitoring.

## Current implementation status

This archive contains a source project and an initial implementation of the main screen, settings, local HTML orb, encrypted preferences, microphone capture, PCM playback, WebSocket message handling, and transcript history.

**Important: this archive has not been compiled.** This environment has no installed Gradle, Android SDK, Gradle wrapper JAR, or working DNS/network access to retrieve them. A successful Android build and live Gemini session therefore cannot be claimed. Some integration details—especially device-specific audio timing, model/account access, interruption edge cases, and end-to-end session recovery—still require build and device validation. Treat this as an implementation baseline, not a production-certified release.

## Requirements

- JDK 17
- Android Studio with Android SDK Platform 34 and build tools
- Android device running Android 8.0/API 26 or later
- Internet access
- Gemini API account, API key, and access to a supported Live API model
- Microphone permission for voice conversations

The current official Google model catalog lists `gemini-3.8-live` as the default Live API model. The project uses the raw WebSocket model resource `models/gemini-3.8-live`; API access can still depend on account, region, quota, and current Google terms. Official references:
- https://ai.google.dev/gemini-api/docs/live-api
- https://ai.google.dev/gemini-api/docs/live-api/get-started-websocket
- https://ai.google.dev/api/live
- https://ai.google.dev/gemini-api/docs/models

## Configure API key

1. Open the app and tap **SETTINGS**.
2. Paste your Gemini API key and choose the model, voice, personality, language, and optional name.
3. Tap **SAVE SETTINGS**.
4. Return Home and grant microphone permission when asked.
5. Tap **POWER ON** to start; tap **POWER OFF** to stop.

The key is stored using AndroidX EncryptedSharedPreferences backed by Android Keystore. This protects data at rest, but it does not make a client-side API key impossible to extract from a determined attacker. For public distribution, use a backend that issues short-lived credentials where supported. Never commit a real key to source control. If compromised, revoke it in the Google AI Studio/API credentials console and create a replacement.

## Build

From the extracted project root in Android Studio, allow Gradle to sync, install SDK Platform 34 and the matching build tools, then run:

```bash
./gradlew --version
./gradlew clean
./gradlew test
./gradlew assembleDebug
```

The debug APK, if the build succeeds, is expected at `app/build/outputs/apk/debug/app-debug.apk`.

This delivered archive currently does **not** include `gradle-wrapper.jar`: the build environment could not resolve `raw.githubusercontent.com` or `services.gradle.org` to obtain the genuine wrapper files, and no Gradle installation was present to generate them. Do not replace it with a fabricated JAR. Open the project in Android Studio or generate the wrapper using a compatible Gradle installation before running the commands above.

## Architecture

- `MainActivity`: ViewBinding UI, permission flow, local orb, navigation and state rendering.
- `MainViewModel`: session coordination and centralized UI state.
- `AudioRecorder`: 16 kHz mono PCM16 microphone capture, mute gate, RMS and optional Android echo/noise-suppression effects.
- `AudioPlayer`: 24 kHz mono PCM16 streaming playback with bounded queue and flush generation.
- `GeminiLiveWebSocket`: TLS WebSocket, setup handshake, realtime PCM input, transcript/audio parsing, and server error events.
- `AppPreferences`: encrypted settings and API-key persistence.
- `ChatRepository`: local transcript persistence.
- `assets/orb/index.html`: self-contained Canvas orb, no remote resources.

## Troubleshooting

- **Invalid API key / 401 / 403:** replace the key and verify model access.
- **Model unavailable:** check the current model catalog and API account availability; the app does not silently switch models.
- **Network failure:** check internet connectivity and whether a firewall blocks secure WebSockets.
- **Microphone denied:** enable microphone permission in Android Settings and retry.
- **No audio output:** verify device volume/output route and test on a physical device; Android audio effects are device-dependent.
- **Quota/rate limits:** check usage and billing in the API account; avoid rapid repeated retries.
- **Build failure:** use JDK 17 and a compatible Android Gradle Plugin/Gradle pair; install SDK Platform 34.
- **Interrupted session:** stop and restart the session. Robust session resumption and seamless reconnect behavior are not yet validated.
- **Credential storage fails:** re-enter the key. Keystore invalidation can require replacing stored credentials.

## Test and verification status

- Unit tests are included for PCM RMS and chunk size, but were not executed here.
- Android instrumentation smoke test is included but was not executed.
- `assembleDebug`, Android lint, and device tests were not run because Gradle/Android SDK tooling was absent and network access could not retrieve the wrapper.
- Gemini WebSocket/audio integration was not tested with a real credential.
- No physical Android phone test was performed.
- ZIP integrity is checked separately from Android compilation; a valid ZIP is not evidence of a successful APK build.
