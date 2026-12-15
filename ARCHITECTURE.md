# HindiMate — System Architecture

## 1. Architectural Principles

HindiMate follows **MVVM + Clean Architecture** with unidirectional data flow:

1. **UI Layer (`feature/*`, `app/*`)**: Jetpack Compose screens + `@HiltViewModel` ViewModels exposing immutable `StateFlow<UiState>`. UI never touches Room DAOs, Retrofit services, or DataStore directly.
2. **Domain Layer (`domain/*`)**: Pure Kotlin models, repository interfaces, and single-responsibility use cases (`GetTransliterationSuggestionsUseCase`, `TranslateTextUseCase`, etc.). Zero Android UI dependencies.
3. **Data Layer (`data/*`)**: Implements domain repository interfaces, coordinates local Room/DataStore sources, ML Kit / transliteration providers, and maps DTOs/entities to domain models.
4. **IME Layer (`ime/*`)**: Isolated `InputMethodService` subsystem using lightweight Android Views, calling directly into the domain/core transliteration engine and preferences—completely decoupled from the Compose main application UI.
5. **Core Layer (`core/*`)**: Shared design system (`HindiMateTheme`, reusable components), dispatchers, Room database, DataStore preferences, security/privacy helpers, and network primitives.

---

## 2. Package Structure

```text
com.hindimate
├── app
│   ├── HindiMateApplication.kt        # @HiltAndroidApp
│   ├── MainActivity.kt                # Single-activity Compose host + ACTION_SEND handling
│   └── navigation
│       ├── HindiMateDestination.kt    # Typed route definitions
│       └── HindiMateNavHost.kt        # Navigation graph + bottom bar/top-level flow
│
├── core
│   ├── common
│   │   ├── AppDispatchers.kt
│   │   └── Result.kt
│   ├── designsystem
│   │   ├── theme/                     # Color, Type, Shape, Spacing, Theme
│   │   └── component/                 # PrimaryButton, SecondaryButton, AppTextField, etc.
│   ├── database/                      # Room database & DAOs (M6)
│   ├── network/                       # OkHttp / Retrofit base (optional future remote)
│   ├── preferences/                   # DataStore UserPreferencesRepository
│   └── security/                      # InputType sensitivity checks, redaction helpers
│
├── domain
│   ├── model/                         # TransliterationSuggestion, TranslationResult, Language, etc.
│   ├── repository/                    # TransliterationRepository, TranslationRepository, HistoryRepository, PreferencesRepository
│   └── usecase/                       # Business logic use cases
│
├── data
│   ├── transliteration/               # OfflineHindiTransliterationProvider + lexicon/phonetic engine
│   ├── translation/                   # ML Kit translation & language-id adapters
│   ├── local/                         # Room entities & local data source
│   ├── mapper/                        # Entity/Provider -> Domain mappers
│   └── repository/                    # Repository implementations
│
├── feature
│   ├── onboarding/
│   ├── home/
│   ├── keyboardsetup/
│   ├── transliteration/
│   ├── translation/
│   ├── history/
│   ├── settings/
│   └── privacy/
│
├── ime
│   ├── HindiMateInputMethodService.kt
│   ├── KeyboardController.kt
│   ├── KeyboardState.kt
│   ├── KeyboardEngine.kt
│   ├── input/                         # InputConnection & composing text manager
│   ├── suggestion/                    # Async debounced/cancellable suggestion coordinator
│   └── ui/                            # View-based QWERTY/Number/Symbol keyboard + Suggestion bar
│
└── di/                                # Hilt modules (AppModule, ProviderModule, DatabaseModule, etc.)
```

---

## 3. Data Flow

### Main App (Compose)
`Compose Screen` -> `ViewModel (Intent/Action)` -> `UseCase` -> `Repository Interface` -> `Provider / DataSource` -> `StateFlow<UiState>` -> `Compose Screen`.

### Custom Keyboard (IME)
`Key Press` -> `KeyboardController` -> `InputConnectionManager` (updates composing text) + `SuggestionCoordinator` (debounced on `Dispatchers.Default`, cancels stale jobs) -> `GetTransliterationSuggestionsUseCase` -> `SuggestionBarView` -> `User taps suggestion` -> `commitText()`.

---

## 4. Privacy Boundaries

- **Password / Sensitive Inputs:** `InputSensitivityGuard` checks `EditorInfo.inputType` and `IME_FLAG_NO_PERSONALIZED_LEARNING`. When sensitive, transliteration suggestion caching and composing predictions are bypassed or disabled safely.
- **No Raw Keystroke Storage:** Neither Room nor DataStore ever records keystroke streams.
- **Replaceable Providers:** `TransliterationProvider` and `TranslationProvider` are interfaces injected via Hilt, allowing offline-first engines today and optional cloud upgrades in the future without touching domain or UI layers.
