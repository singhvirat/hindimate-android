<p align="center">
  <img src="docs/assets/hindimate-github-banner.png" alt="HindiMate — Understand Any Language with Hindi" width="100%" />
</p>

<h1 align="center">HindiMate</h1>

<p align="center">
  <strong>Type naturally. Communicate in your language.</strong><br/>
  A privacy-first Android Hinglish-to-Hindi custom keyboard and on-device translation assistant.
</p>

## Interactive Web Prototype

Explore the clickable mobile prototype of **HindiMate v1.5.0** (Onboarding, 2-Step Keyboard Setup, 6 Indic Languages, Midnight Navy & AMOLED Black Keyboard Themes, Quick Translate & Quick Reply, Writing & Tone Helper, HindiMate Pro Blueprint, Translation, and WhatsApp Notification Filter):

- **File:** [`docs/index.html`](docs/index.html)
- **Live URL (after enabling GitHub Pages from `main` / `/docs`):** `https://singhvirat.github.io/hindimate-android/`

---

## What HindiMate Does

Many Indian smartphone users think and chat in Hindi every day using English letters (Hinglish)—for example, typing `namaste`, `aap kaise ho`, or `mujhe ghar jana hai` in WhatsApp, Telegram, Instagram, or SMS.

**HindiMate** turns that natural typing flow into proper Hindi (**Devanagari**) without switching apps or sending keystrokes to the cloud:

1. **Offline Hinglish → Indic Keyboard (`InputMethodService`)**
   - Type `namaste` in WhatsApp or any Android app and tap `नमस्ते` directly from the suggestion bar.
   - **6 Offline Indic Scripts:** Switch on-the-fly between **Hindi**, **Marathi**, **Gujarati**, **Tamil**, **Telugu**, and **Bengali** from the keyboard strip (`🌐`) or long-pressing the language pill.
   - **Smart Keyboard Ergonomics:** Adaptive frequency ranking (disabled in password fields), next-word predictions (`कैसे` → `हो`), double-space period (`। ` / `. `), categorized Emoji tabs, Voice IME shortcut (`🎤`), and in-keyboard **⇄ Translate** button powered by on-device ML Kit.
   - **5 Custom Keyboard Themes:** `Match App`, `Editorial Light`, `Midnight Navy`, `AMOLED Black`, and `Classic Dark`, plus tactile keycaps, long-press digits (`1–0`), Spacebar cursor swipe, optional Number Row, and Compact/Normal/Tall height presets.

2. **Standalone 6-Language Converter**
   - Live offline transliteration for Hindi, Marathi, Gujarati, Tamil, Telugu, and Bengali with mixed English preservation (`"Main office ja raha hoon, please call me later."` → `"मैं ऑफिस जा रहा हूँ, please call me later."`), spelling correction (`nmaste` → `नमस्ते`), and one-tap Copy & Share.

3. **On-Device Multilingual Translation**
   - Bidirectional translation across **English, Hindi, Marathi, Gujarati, Tamil, Telugu, and Bengali** with automatic script/language detection via Google ML Kit on-device models (works offline after one-time ~30 MB language pack downloads).

4. **Share-to-HindiMate (`ACTION_SEND`)**
   - Long-press a message in WhatsApp → **Share → HindiMate** to view an instant Hindi translation in memory—shared messages are never auto-saved.

5. **Optional Local History, Memory-Only Notification Preview & Quick Reply Helper**
   - **Translation History:** Optional local Room database with live search, per-item delete, and one-tap clear-all from Settings or Privacy.
   - **Notification Translation (Opt-in):** Disabled by default; when explicitly enabled with Android Notification Access, translates incoming messages from WhatsApp or selected apps strictly in RAM, posts a silent Hindi preview notification with Copy & shade deep-link, supports **All Chats / Only Selected / Mute Selected** filtering by contact, group name, or phone number (zero `READ_CONTACTS` permission needed), and includes a **Quick Reply Helper** to compose Hinglish/English replies and copy them back in 1 tap.

6. **Phase 3 & 4 Architecture: Offline Writing & Tone Helper + HindiMate Pro Blueprint**
   - **Writing & Tone Helper:** On-device formal (`आप`), casual (`तुम`), punctuation polish (`।`), and contextual smart-reply generator via a replaceable `WritingAssistantProvider` contract.
   - **HindiMate Pro (`EntitlementRepository`):** Honest Free-forever vs planned Pro (`₹49/month`, `₹399/year`) plan comparison preview and documented Play Billing + FastAPI verification architecture (`MONETIZATION_AND_BACKEND_ARCHITECTURE.md`), keeping regular keyboard typing strictly offline with zero server secrets in the APK.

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
- **Build & Verification:** Gradle `8.13` Kotlin DSL, AGP `8.13.2`, `compileSdk 36`, `minSdk 26`, R8 shrinking, per-ABI `staging` split APKs, 101 JVM unit tests across 28 suites, GitHub Actions CI (`.github/workflows/android-ci.yml`)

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
- [Monetization & Backend Architecture (Phase 3 & 4)](MONETIZATION_AND_BACKEND_ARCHITECTURE.md)
- [Privacy Policy](PRIVACY_POLICY.md)
- [Play Store Listing & Data Safety](PLAY_STORE_LISTING.md)
- [Release Checklist](RELEASE_CHECKLIST.md)
