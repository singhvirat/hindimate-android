# HindiMate — Technical Decisions Log

## TD-001: Single `:app` Gradle Module for MVP
- **Context:** Clean Architecture benefits from separation of concerns, while excessive Gradle modules slow down small-team MVP iteration.
- **Decision:** Use a single `:app` module with strict package-level boundaries (`domain`, `data`, `core`, `feature`, `ime`, `di`) for MVP, keeping `domain` free of Android UI imports.
- **Consequences:** Faster builds and simpler Hilt wiring now; straightforward extraction into Gradle modules when Phase 2 languages/features grow.

## TD-002: View-Based UI for `InputMethodService`, Jetpack Compose for Main App
- **Context:** Prompt asks to evaluate Compose inside `InputMethodService` vs View-based IME UI.
- **Decision:** Use Jetpack Compose + Material 3 for all application screens and a dedicated Android View-based UI for `HindiMateInputMethodService`.
- **Rationale:** `InputMethodService` lacks native Activity lifecycle/saved-state integration for Compose, and View-based rendering avoids Compose recomposition/memory overhead during instant keyboard popup in third-party apps like WhatsApp on budget Android phones.

## TD-003: Offline-First Kotlin Phonetic + Lexicon Transliteration Engine for MVP
- **Context:** Hinglish-to-Hindi transliteration must work offline, at keystroke speed (< 10 ms), with commercial-friendly licensing and mixed-language support.
- **Decision:** Implement a Kotlin-native phonetic beam-search + weighted Hinglish lexicon + English-preservation engine behind `TransliterationProvider`, avoiding GPLv3 (`Aksharamukha`) and avoiding ~25–30 MB ONNX bundle bloat (`IndicXlit`) in MVP.
- **Consequences:** Instant offline suggestions and < 1 MB overhead; `TransliterationProvider` interface allows dropping in an MIT-licensed quantized `IndicXlit` ONNX adapter later without altering `domain`, `feature`, or `ime`.

## TD-004: Google ML Kit On-Device Translation for MVP Translation
- **Context:** Standalone English<->Hindi translation requires high quality, zero hardcoded API keys in APK, and zero per-request cost for MVP.
- **Decision:** Use `com.google.mlkit:translate` and `com.google.mlkit:language-id` behind `TranslationProvider`.
- **Rationale:** Free for commercial mobile/tablet apps, runs on-device after one-time ~30 MB model download, protects user privacy, and requires no backend server or secrets in the APK. Attribution and mobile-device scope comply with ML Kit ToS.

## TD-005: AGP 8.13.2 + Gradle 8.13 + Kotlin 2.2.21 + minSdk 26 / compileSdk 36
- **Context:** Local Android SDK has `android-36.1` and `build-tools 36.1.0`; Android Studio Panda (`2025.3`) with OpenJDK 21.0.9 is installed.
- **Decision:** Target `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, AGP `8.13.2`, Gradle `8.13`, Kotlin `2.2.21`, Hilt `2.58`, Compose BOM `2026.04.01`.
- **Rationale:** Stable, modern toolchain aligned with `compileSdk = 36` (Hilt `2.60+` and late-2026 AndroidX releases require AGP `9.x` / `compileSdk = 37`).
