# HindiMate — Privacy Policy

**Effective Date:** 2026-12-26  
**Application:** HindiMate (`com.hindimate`)

HindiMate is designed from the ground up as a privacy-first keyboard and translation assistant.

---

## 1. Custom Keyboard Privacy (`HindiMateInputMethodService`)
- **Zero Raw Keystroke Logging:** HindiMate does not log, record, store, or upload what you type on the keyboard.
- **No Password or Sensitive Field Capture:** HindiMate inspects Android `EditorInfo` input flags and automatically pauses transliteration suggestions and composing previews in password fields, PIN fields, and fields marked `IME_FLAG_NO_PERSONALIZED_LEARNING`.
- **Offline Transliteration:** Hinglish-to-Devanagari conversion executes 100% locally on your device using bundled lexicon and phonetic models. No network requests are made during typing.

## 2. Translation & Language Detection
- **On-Device Processing:** Standalone English ↔ Hindi translation and language identification run on-device using Google ML Kit.
- **One-Time Language Pack Download:** The `INTERNET` and `ACCESS_NETWORK_STATE` permissions are used solely to download Google ML Kit's offline English and Hindi translation packs (~30 MB on first use) when they are not yet cached on your device. Your translated text is not sent to a HindiMate backend server.

## 3. Share-to-Translate (`ACTION_SEND`)
- Text you explicitly share into HindiMate from apps such as WhatsApp or SMS is processed transiently in memory to display the translation and is **never automatically saved** to local history.

## 4. Optional Translation History
- Manual translations performed inside the Translate screen may be saved locally in an on-device Room SQLite database only when **"Save Translation History"** is enabled.
- You can pause history storage or delete individual entries or all stored history at any time from **History**, **Settings**, or **Privacy & Data Safety**.

## 5. Optional Notification Translation (`NotificationListenerService`)
- Disabled by default and requires explicit Android **Notification Access** permission granted by you.
- Processes notification text **only** from the messaging apps you explicitly select, **strictly in memory** (never saved to disk, database, or logs).
- Ongoing, secret-visibility, hidden lock-screen, and group-summary notifications are skipped.
- HindiMate **never** uses `AccessibilityService` to read other apps' screens or private databases.

## 6. Data Sharing & Third Parties
- HindiMate does not sell, rent, or share user typing or translation content with advertisers or data brokers.
- Google ML Kit on-device SDKs are governed by Google's ML Kit Terms of Service (operational model download & SDK diagnostics only; user text remains on-device).

## 7. Contact & Deletion Requests
All local data resides solely on your device and can be erased via **Privacy & Data Safety → Delete All Translation History** or by uninstalling the application.
