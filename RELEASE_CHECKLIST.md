# HindiMate — Release Checklist & Verification Guide

## 1. Automated Pre-Release Checks
Run the full verification suite:
```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
  ./gradlew testDebugUnitTest compileDebugAndroidTestKotlin lintDebug bundleRelease assembleRelease
```

---

## 2. Signing Configuration (Upload Keystore)
1. Generate an upload keystore (store securely **outside** Git):
   ```bash
   keytool -genkey -v -keystore release-keystore.jks \
     -keyalg RSA -keysize 2048 -validity 10000 -alias hindimate
   ```
2. Copy `release.properties.example` to `release.properties` (already in `.gitignore`) and fill in `storeFile`, `storePassword`, `keyAlias`, and `keyPassword` (or set `HINDIMATE_STORE_FILE`, `HINDIMATE_STORE_PASSWORD`, `HINDIMATE_KEY_ALIAS`, `HINDIMATE_KEY_PASSWORD` in CI).
3. Build signed release App Bundle:
   ```bash
   ./gradlew bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`

---

## 3. Real-Device MVP Acceptance Checklist (Section 22)
Verify on a physical Android phone (and budget-tier device if available):
- [ ] **Install & Launch:** Release APK/AAB installs cleanly and splash → onboarding opens quickly.
- [ ] **Keyboard Setup:** Enable **HindiMate Keyboard** in Android Settings and select it as active input method.
- [ ] **WhatsApp Typing Test:**
  - Open WhatsApp chat → HindiMate keyboard appears smoothly without lag or gesture-bar overlap.
  - Type `namaste` → suggestion bar shows `नमस्ते`; tapping inserts `नमस्ते`.
  - Type `aap kaise ho` → inserts `आप कैसे हो` and sends normally.
  - Toggle `हिं` / `EN` → English typing works without forcing Devanagari.
  - Test Backspace (single tap, long press, emoji/matra deletion), `?123` (`₹`), `=\<`, Shift/Caps Lock, and Emoji picker.
  - Tap a password field → verify `"Private field — suggestions paused"` appears and suggestions do not trigger.
- [ ] **Offline Transliteration:** Turn on Airplane Mode → verify `Hinglish → Hindi` screen and keyboard continue working offline.
- [ ] **On-Device Translation:** Download offline English/Hindi packs once → translate `"I will reach home by 7 PM."` → verify offline translation works in Airplane Mode too.
- [ ] **Share Integration:** Long-press a message in WhatsApp → Share → HindiMate → opens `TranslationScreen` directly, shows non-save notice, Copy & Share work, and message is NOT added to History.
- [ ] **History & Privacy:** Verify manual translations save only when enabled, search/delete/clear-all work, and Notification Translation stays disabled unless explicitly granted and toggled on.
- [ ] **Instrumentation Tests:** Run `./gradlew connectedDebugAndroidTest` on emulator/device (`HindiMateShellUiTest`, `TransliterationScreenUiTest`, `TranslationScreenUiTest`, `HistoryScreenUiTest`, `NotificationTranslationScreenUiTest`, `HindiMateDatabaseTest`).
