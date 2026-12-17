![FreeMind AI banner](assets/banner.svg)

<div align="center">

# 🧠 FreeMind AI

### Your phone, controlled by your voice.

**FreeMind AI** is a Tony Stark-style Android assistant by **Vansh Thakur**.
Talk to it in Hindi, English or Hinglish — it doesn't just answer, it **does the task**:
opens apps, sends WhatsApp messages, plays YouTube, reads your screen, and automates
multi-step phone workflows through Gemini Live + Accessibility.

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Developer](https://img.shields.io/badge/developer-Vansh%20Thakur-orange.svg)
![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-green.svg)
![Kotlin](https://img.shields.io/badge/language-Kotlin-purple.svg)
![Version](https://img.shields.io/badge/version-1.8.7-red.svg)

</div>

---

## 📥 Download APK

| Build | Link |
|---|---|
| Latest debug APK (CI artifact) | [GitHub Actions → Android Build](https://github.com/vanshrajput578/FreeMind-AI/actions) |
| Source code | [github.com/vanshrajput578/FreeMind-AI](https://github.com/vanshrajput578/FreeMind-AI) |

> Release builds are signed with the developer's own keystore. Debug APKs from CI
> install directly for testing.

## ✨ Features

| Area | What FreeMind does |
|---|---|
| 🎙️ Live voice | Real-time Gemini Live conversation, natural interruption, Hindi/English/Hinglish + Indian languages |
| 🗣️ Hotword | Offline "Hey FreeMind" wake word (Vosk on-device), hands-free mode |
| 📱 Phone control | Open any app, tap, scroll, type, back/home/recents via Accessibility |
| 👁️ Screen vision | Screen capture + UI grounding — "screen par kya hai?" answered from what's actually visible |
| 💬 WhatsApp | Find contact, open chat, type and send messages by voice |
| ▶️ YouTube | Search, play, control playback by voice |
| 📞 Calls & contacts | Call by name, contact resolution |
| 🧠 Memory | Room database long-term memory — remembers what you tell it |
| 🎭 Personas | Multiple personalities and voices (FreeMind Prime, Professional, Friendly…) |
| 🫧 Overlay | Floating orb/avatar over other apps, task-progress overlay |
| 🔐 Privacy Shield | On-device privacy controls, encrypted API-key storage |
| 🌐 Built-in browser | In-app Chrome engine for web tasks |
| 📍 Context | Location, weather, battery and device status awareness |

## 📸 Screenshots

> Screenshots will be added from a real device. The UI ships with a premium
> light theme, animated orb states (idle / listening / thinking / speaking),
> chat history, persona picker, permission hub and privacy shield screens.

## 🚀 Setup Guide

1. **Install** the APK. On Android 13+, if Accessibility is greyed out:
   `Settings → Apps → FreeMind AI → ⋮ → Allow restricted settings`.
2. **Get a free Gemini API key** at [aistudio.google.com/apikey](https://aistudio.google.com/apikey).
3. Open **FreeMind AI → Settings → API Connection**, paste your key and save.
   The key is stored encrypted on your device only — never in the cloud, never in code.
4. Open the **Permission hub** and enable what you want FreeMind to control:
   microphone, contacts, phone, overlay, notifications, and **Accessibility**
   (this is the phone-control core).
5. Set battery usage to **Unrestricted** (important on Realme/Oppo/Xiaomi)
   so the hotword service and overlay are not killed.
6. Say **"Hey FreeMind"** or tap the orb and speak:
   *"WhatsApp kholo"*, *"Mummy ko call karo"*, *"YouTube par lo-fi songs chalao"*,
   *"Screen par kya hai?"*

## 🔑 Permissions — why each is needed

| Permission | Why |
|---|---|
| Microphone | Voice conversation + hotword |
| Accessibility | Tap/scroll/type/read screen for automation |
| Display over apps | Floating orb + task progress |
| Contacts / Phone | Call and message people by name |
| Notifications | Foreground service status |
| Camera | Vision features |
| Location | Weather and context answers |
| Battery unrestricted | Keep hotword/overlay alive |

## 🏗️ Architecture

```
app/src/main/java/com/vansh/freemind/
├── audio/        Mic capture, playback, Vosk hotword, owner voice
├── automation/   Accessibility service, agent task engine, WhatsApp/YouTube/phone control
├── background/   Foreground conversation service
├── data/         Room memory, encrypted preferences, models
├── network/      Gemini Live WebSocket
├── security/     Developer identity, app integrity checks
├── ui/           Home orb, chat, settings, personas, privacy shield, overlays
├── util/         Prompt generation, app launcher, themes
└── vision/       Screen capture, UI grounding, visual task orchestration
```

- **Language:** Kotlin · **UI:** XML + ViewBinding · **Min SDK:** 26 · **Target SDK:** 34
- **AI:** Google Gemini Live API (function/tool calling, executed on-device)
- **Hotword:** Vosk offline speech recognition · **Memory:** Room

## 🛠️ Build from source

Requirements: JDK 17, Android SDK Platform 34.

```bash
git clone https://github.com/vanshrajput578/FreeMind-AI.git
cd FreeMind-AI
./gradlew assembleDebug        # debug APK
./gradlew testDebugUnitTest    # unit tests
./gradlew lintDebug            # lint
```

GitHub Actions builds the debug APK on every push to `main` and uploads it as a
downloadable artifact. Release signing uses your own keystore via environment
variables (`FREEMIND_RELEASE_STORE_FILE`, `FREEMIND_RELEASE_STORE_PASSWORD`,
`FREEMIND_RELEASE_KEY_ALIAS`, `FREEMIND_RELEASE_KEY_PASSWORD`,
`FREEMIND_RELEASE_CERT_SHA256`) — see `scripts/build-release.ps1`.

## ⚠️ Honest limits

- Wi-Fi / mobile data / airplane mode cannot be toggled directly by Android apps;
  FreeMind opens the right panel for you.
- Banking apps, password fields and the lock screen are protected by Android
  (`FLAG_SECURE`) — FreeMind cannot read or tap them, by design.
- WhatsApp has no public send API; automation works through the app UI.
- Live voice needs internet + a Gemini API key with Live model access.
- This is a sideloaded APK. A Play Store release would face Accessibility policy review.

## 🔒 Privacy

Voice streams to Google Gemini only during a session you start. Your API key,
memories and chat history stay on your device (encrypted preferences + Room).
No analytics, no tracking, no data sale.

## 📄 License

MIT License — Copyright © 2026 **Vansh Thakur**. See [LICENSE](LICENSE).

---

<div align="center">

**FreeMind AI** · Designed & developed by **Vansh Thakur**

</div>
