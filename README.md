<p align="center">
  <img src="docs/assets/hindimate-github-banner.png" alt="HindiMate — Understand Any Language with Hindi" width="100%" />
</p>

<h1 align="center">HindiMate</h1>

<p align="center">
  <strong>Type naturally. Communicate in your language.</strong><br/>
  A privacy-first Android Hinglish-to-Hindi custom keyboard and on-device translation assistant.
</p>

## Interactive Web Prototype

Explore the clickable mobile prototype of **HindiMate v1.2.2** (Onboarding, 2-Step Keyboard Setup, Dashboard, Hinglish Keyboard, Translation, and WhatsApp Notification Filter):

- **File:** [`docs/index.html`](docs/index.html)
- **Live URL (after enabling GitHub Pages from `main` / `/docs`):** `https://singhvirat.github.io/hindimate-android/`

---

## What HindiMate Does

Many Indian smartphone users think and chat in Hindi every day using English letters (Hinglish)—for example, typing `namaste`, `aap kaise ho`, or `mujhe ghar jana hai` in WhatsApp, Telegram, Instagram, or SMS.

**HindiMate** turns that natural typing flow into proper Hindi (**Devanagari**) without switching apps or sending keystrokes to the cloud:

1. **Offline Hinglish → Hindi Keyboard (`InputMethodService`)**
   - Type `namaste` in WhatsApp or any Android app and tap `नमस्ते` directly from the suggestion bar.
   - Smart mixed-language handling converts Hinglish clauses while preserving English clauses (`"Main office ja raha hoon, please call me later."` → `"मैं ऑफिस जा रहा हूँ, please call me later."`).
   - Instant `हिं / EN` toggle, QWERTY/Symbols (`₹` included)/Emoji layers, 3D tactile keycaps with floating preview popups, long-press digits (`1–0`) and punctuation, Spacebar cursor swipe, accelerating/word-delete Backspace, optional Number Row & key height presets (`Compact` / `Normal` / `Tall`), and automatic privacy protection in password/PIN fields.

2. **Standalone Hinglish → Hindi Converter**
   - Live offline transliteration with multiple ranked Devanagari candidates, spelling correction (`nmaste` → `नमस्ते`), punctuation/number preservation, and one-tap Copy & Share.

3. **On-Device English ↔ Hindi Translation**
   - Bidirectional English ↔ Hindi translation with automatic language detection powered by Google ML Kit on-device models (works offline after a one-time ~30 MB language pack download).

4. **Share-to-HindiMate (`ACTION_SEND`)**
   - Long-press a message in WhatsApp → **Share → HindiMate** to view an instant Hindi translation in memory—shared messages are never auto-saved.

5. **Optional Local History & Memory-Only Notification Preview**
   - **Translation History:** Optional local Room database with live search, per-item delete, and one-tap clear-all from Settings or Privacy.
   - **Notification Translation (Opt-in):** Disabled by default; when explicitly enabled with Android Notification Access, translates incoming messages from WhatsApp (enabled by default once opted in) or other chosen apps strictly in RAM, posts a silent Hindi preview notification with Copy action, and supports **All Chats / Only Selected / Mute Selected** filtering by contact, group name, or phone number (zero `READ_CONTACTS` permission needed).

---

## Privacy by Design

- **Zero raw keystroke logging** — typed text is never stored or uploaded.
- **No password capture** — sensitive/password fields (`EditorInfo`) automatically pause suggestions.
- **No `AccessibilityService`** — never scrapes other apps or private databases.
- **User-controlled data** — history storage is optional and erasable anytime; shared text and notification previews stay memory-only.

See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for full details.

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin `2.2.21`, Jetpack Compose (Material 3) with lightweight `HindiMateIcons` + `material-icons-core` for the main app, tactile View UI for `InputMethodService`
- **Architecture:** MVVM + Clean Architecture (`domain`, `data`, `core`, `feature`, `ime`, `notifications`, `di`)
- **DI & Async:** Hilt `2.58`, Kotlin Coroutines & `StateFlow`
- **Storage & On-Device ML:** Room `2.8.4`, DataStore Preferences `1.1.7`, Google ML Kit Translation `17.0.3` & Language ID `17.0.6`
- **Build & Verification:** Gradle `8.13` Kotlin DSL, AGP `8.13.2`, `compileSdk 36`, `minSdk 26`, R8 shrinking, per-ABI `staging` split APKs, 78 JVM unit tests across 21 suites

---

## Build & Verify

```bash
# Run unit tests & lint
./gradlew testDebugUnitTest lintDebug

# Build compact per-ABI R8-shrunk test APKs (~9.9 MB arm64-v8a)
./gradlew assembleStaging

# Build debug APK / App Bundle
./gradlew assembleDebug bundleDebug

# Build release App Bundle (configure release.properties from release.properties.example for upload signing)
./gradlew bundleRelease
```

---

## Project Documentation

- [Project Assessment](PROJECT_ASSESSMENT.md)
- [Architecture](ARCHITECTURE.md)
- [Development Plan](DEVELOPMENT_PLAN.md)
- [Technical Decisions](TECHNICAL_DECISIONS.md)
- [Development Status](DEVELOPMENT_STATUS.md)
- [Privacy Policy](PRIVACY_POLICY.md)
- [Play Store Listing & Data Safety](PLAY_STORE_LISTING.md)
- [Release Checklist](RELEASE_CHECKLIST.md)
