# HindiMate — Development Plan

## Milestone Roadmap

### Milestone 0 — Project Discovery (Complete)
- Assess environment, SDK, Gradle/Kotlin/Compose compatibility, transliteration & translation libraries, licensing, and privacy risks.
- Produce `PROJECT_ASSESSMENT.md`, `ARCHITECTURE.md`, `DEVELOPMENT_PLAN.md`, `TECHNICAL_DECISIONS.md`, `DEVELOPMENT_STATUS.md`, and `README.md`.

### Milestone 1 — Project Foundation (Next)
- Initialize Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`).
- Configure Hilt, Compose BOM, Material 3, Navigation Compose, SplashScreen, and JUnit/MockK/Compose test infrastructure.
- Implement `HindiMateTheme` (Deep Indigo primary, Saffron secondary, Soft White light surface, Deep Charcoal dark surface) and all reusable design system components (`PrimaryButton`, `SecondaryButton`, `AppTextField`, `LanguageSelector`, `TranslationCard`, `SuggestionChip`, `EmptyState`, `LoadingIndicator`, `AppTopBar`, `SettingsItem`).
- Implement base `MainActivity`, `HindiMateNavHost`, and screen shells for Onboarding, Home, Keyboard Setup, Transliteration, Translation, History, Settings, and Privacy.
- Verify `./gradlew assembleDebug` and unit tests pass.

### Milestone 2 — Transliteration Engine
- Define `TransliterationProvider`, `TransliterationSuggestion`, repository, and use cases.
- Build offline Kotlin-native Hinglish-to-Hindi transliteration engine (phonetic beam search + Hinglish dictionary + English word preservation + punctuation/number handling + multi-candidate ranking).
- Build full Transliteration Compose screen (live suggestions, convert, copy, share, clear, EN/HI toggle).
- Write comprehensive domain, engine, and UI tests (including all benchmark phrases like `namaste` -> `नमस्ते`, mixed sentences).

### Milestone 3 — Custom Keyboard (`InputMethodService`)
- Implement `HindiMateInputMethodService`, `method.xml`, manifest declaration, and View-based QWERTY/Number/Symbol/Emoji-shortcut keyboard layouts.
- Implement `InputConnectionManager` (`setComposingText`, `commitText`, `finishComposingText`, `deleteSurroundingText`, cursor/selection/enter/editor action handling, password field protection).
- Integrate async debounced/cancellable offline transliteration suggestions and EN/HI toggle.
- Connect Keyboard Setup screen with live `InputMethodManager` status checks and system settings deep links.
- Write unit/instrumentation tests for keyboard state, text insertion/deletion, cursor handling, and switching.

### Milestone 4 — Translation
- Define `TranslationProvider`, `TranslationResult`, language detection, repository, and use cases.
- Integrate Google ML Kit On-Device Translation (`en <-> hi`) and Language ID with model download progress and offline/network error states.
- Build Translation Compose screen (source/target selection, swap, translate, copy, share, retry, attribution).
- Write unit and UI tests including error/empty/long-input cases.

### Milestone 5 — Share Integration
- Add `ACTION_SEND` (`text/plain`) intent filter on `MainActivity`.
- Validate shared content (empty, whitespace, very long text truncation/guard), route directly to Translation screen without auto-persisting shared text.
- Write unit/instrumentation tests for share intent parsing.

### Milestone 6 — History and Settings
- Implement Room `TranslationHistory` database + migrations + DAO + repository.
- Implement DataStore `UserPreferences` (default language, keyboard mode, theme, haptics, sound, suggestions, history enabled).
- Complete History, Settings, and Privacy screens (search, delete item, clear all, opt-in toggle, privacy policy).
- Write Room DAO, DataStore, and ViewModel tests.

### Milestone 7 — Notification Translation (Optional / Secondary)
- Implement opt-in `NotificationListenerService` with clear permission rationale, per-app filter, transient memory-only processing (no persistent storage of notifications), and safe handling of missing/grouped payloads.

### Milestone 8 — Release Preparation
- App icon & splash polish, R8/ProGuard rules, signing config template, accessibility audit, performance/memory profiling, privacy policy & Play Store data safety documentation, final test suite pass.
