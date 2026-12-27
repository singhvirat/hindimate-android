# HindiMate — Google Play Store Listing & Data Safety Guide

## 1. Store Listing Copy

- **App Name:** HindiMate — Hinglish Keyboard & Translator
- **Short Description (max 80 chars):**
  `Type Hindi naturally in English alphabets. Offline keyboard & en↔hi translator.` *(79 chars)*
- **Full Description:**
  **Type naturally. Communicate in your language.**

  HindiMate helps you write proper Hindi (Devanagari) effortlessly using familiar English letters—even without an internet connection.

  **Key Features**
  - **Offline Hinglish → Hindi Keyboard:** Type `namaste`, `aap kaise ho`, or `mujhe ghar jana hai` in WhatsApp, Telegram, Instagram, or SMS and tap instant Devanagari suggestions (`नमस्ते`, `आप कैसे हो`, `मुझे घर जाना है`).
  - **Smart Mixed-Language Typing:** Write mixed sentences like `"Main office ja raha hoon, please call me later."` without forcing English clauses into Hindi.
  - **6 Indian Languages Offline:** Type in Hinglish/Roman letters for **Hindi, Marathi, Gujarati, Tamil, Telugu, and Bengali** (`नमस्ते`, `नमस्कार`, `નમસ્તે`, `வணக்கம்`, `నమస్కారం`, `নমস্কার`), with on-keyboard quick switching (`🌐`).
  - **Quick EN / हिं Switch, Categorized Emoji, Double-Space `।` & Themes:** Switch effortlessly between Indic and English, customize **Midnight Navy** or **AMOLED Black** themes, use adaptive word ranking + next-word suggestions, and translate typed text right from the keyboard strip (`⇄ Translate`).
  - **On-Device Multilingual Translation:** Translate privately on your phone across English, Hindi, Marathi, Gujarati, Tamil, Telugu, and Bengali once offline packs are downloaded.
  - **Share from WhatsApp:** Share any received message directly to HindiMate for instant translation without auto-saving it.
  - **Optional Local History, Filtered Notification Preview & Quick Reply Helper:** Full user control over history deletion, plus strictly opt-in, memory-only notification translation with WhatsApp contact/group/number filtering (no `READ_CONTACTS` permission required) and 1-tap Quick Reply preparation.

  **Privacy First**
  - Never captures passwords or PINs.
  - Never logs or uploads raw keyboard typing.
  - Never uses AccessibilityService.

---

## 2. Google Play Data Safety Form Alignment

- **Does your app collect or share any required user data types?**
  - **User typed keyboard text:** **No** (processed strictly on-device in memory; never logged or transmitted).
  - **Translation text:** **No** (processed on-device via Google ML Kit; manual history stored locally only if user keeps history enabled).
  - **App interactions / diagnostics (ML Kit SDK):** Disclose Google ML Kit's standard SDK operational/model-download telemetry per ML Kit Play Console Data Safety guidance.
- **Is all user data encrypted in transit?** Yes (HTTPS for one-time ML Kit model downloads).
- **Do you provide a way for users to request data deletion?** Yes — users can clear all local history inside **Privacy & Data Safety** or uninstall the app.

---

## 3. Sensitive Permission Declarations (Play Console)

| Permission / Service | Justification for Play Review |
|---|---|
| `BIND_INPUT_METHOD` (`HindiMateInputMethodService`) | Core custom keyboard functionality allowing users to type Hinglish/Hindi across messaging apps. |
| `BIND_NOTIFICATION_LISTENER_SERVICE` (`HindiMateNotificationListenerService`) | Optional, disabled-by-default feature allowing users to view memory-only Hindi translations of incoming notifications from selected messaging apps, filtered locally by user-defined chat/group/number rules (no `READ_CONTACTS`). |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Used solely to download Google ML Kit offline English & Hindi translation language packs (~30 MB). |

---

## 4. Recommended Store Screenshots (1080×1920 or 1080×2400)
1. **Home Dashboard** showing active HindiMate Keyboard status and Quick Tools.
2. **HindiMate Keyboard in WhatsApp** typing `"aap kaise ho"` with `"आप कैसे हो"` in the suggestion bar.
3. **Hinglish → Hindi Screen** demonstrating mixed sentence conversion (`"Main office ja raha hoon, please call me later."`).
4. **On-Device Translation Screen** showing `"I will reach home by 7 PM."` → `"मैं शाम 7 बजे तक घर पहुँच जाऊँगा।"`.
5. **Share-to-HindiMate Flow** from a messaging app into `TranslationScreen`.
6. **Privacy & Data Safety Screen** highlighting zero keystroke logging and one-tap history deletion.
