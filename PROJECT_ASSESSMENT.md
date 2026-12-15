# HindiMate — Project Assessment (Milestone 0)

**Date:** 2026-12-15  
**Workspace:** `/Users/viratsingh/workspace/Android/BhasaMate`

---

## 1. Existing Repository Condition

- **Repository State:** Clean, empty workspace directory (no existing source code, no Gradle files, and no `.git` repository initialized yet).
- **Local Toolchain Findings:**
  - **OS:** macOS (Apple Silicon / Darwin).
  - **JDK:** System `java` is not on default `$PATH`, but **OpenJDK 21.0.9** is available via Android Studio's embedded JBR at `/Applications/Android Studio.app/Contents/jbr/Contents/Home`.
  - **IDE:** Android Studio Panda (`2025.3`, build `AI-253.30387.90.2532.14935130`).
  - **Android SDK:** Installed at `/Users/viratsingh/Library/Android/sdk`:
    - Platforms: `android-34`, `android-36.1`
    - Build Tools: `34.0.0`, `36.1.0`
    - Platform Tools: `adb` installed
    - Emulator & System Images: `android-36.1` system image present
  - **Gradle:** No global `gradle` binary on `$PATH`; Gradle Wrapper (`./gradlew`) will be bootstrapped (targeting Gradle `8.13`, with `gradle-8.5-all` currently cached locally).

---

## 2. Recommended Gradle Configuration

- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`, `settings.gradle.kts`) with a centralized Version Catalog (`gradle/libs.versions.toml`).
- **Gradle Version:** `8.13` (matches AGP `8.13.x` requirements).
- **Android Gradle Plugin (AGP):** `8.13.2` (latest stable 8.x line—avoids AGP 9.0 breaking DSL changes while supporting API 36.1 and Kotlin 2.2/2.3).
- **SDK Targets:**
  - `compileSdk = 36` (matches installed `android-36.1` SDK)
  - `targetSdk = 36`
  - `minSdk = 26` (Android 8.0 Oreo — covers modern IME, NotificationChannel, `java.time`, and adaptive icons cleanly without legacy desugaring overhead; covers >97% of active devices).
- **Java / JVM Target:** Java 17 bytecode compatibility (`compileOptions` & `kotlin.compilerOptions.jvmTarget = JVM_17`), executed on JDK 21.

---

## 3. Kotlin and Compose Versions

| Component | Recommended Version | Notes |
|---|---|---|
| Kotlin | `2.2.21` | Latest stable 2.2.x compatible with AGP 8.13.2 |
| Compose Compiler | `org.jetbrains.kotlin.plugin.compose` (`2.2.21`) | Built-in Kotlin Compose plugin |
| KSP | `2.2.21-2.0.5` | Matches Kotlin `2.2.21` |
| Jetpack Compose BOM | `2026.04.01` | Material 3 + Compose UI (`1.11.x`) for `compileSdk = 36` |
| Hilt | `2.58` | Compatible with AGP `8.13.2` and Kotlin `2.2.21` |
| Room | `2.8.4` | Stable `androidx.room` artifact line with KSP (added in M6) |
| Navigation Compose | `2.9.6` | Compose-native routing for `compileSdk = 36` |
| DataStore Preferences | `1.1.7` | Async Flow-based preference storage |
| Core KTX | `1.17.0` | AndroidX core extensions for `compileSdk = 36` |
| Lifecycle Runtime Compose | `2.10.0` | `collectAsStateWithLifecycle()` |
| Activity Compose | `1.11.0` | `enableEdgeToEdge()` support |
| SplashScreen | `1.2.0` | Fast cold-start splash screen |
| Retrofit / OkHttp | `3.0.0` / `5.5.1` | For optional remote provider adapters (M4+) |
| MockK / Turbine | `1.14.13` / `1.2.1` | Unit & Flow testing with Kotlin coroutines |

*(Exact resolved versions will be verified during Milestone 1 Gradle sync and build.)*

---

## 4. Architecture and Package Structure

For the MVP, a **single `:app` Gradle module** with strict Clean Architecture package boundaries avoids premature multi-module build overhead while remaining easy to extract into feature/core modules later:

```text
com.hindimate
├── app            # Application, MainActivity, Navigation graph
├── core           # designsystem, common, database, network, preferences, security
├── domain         # Pure Kotlin models, repository interfaces, use cases
├── data           # Local/remote data sources, repository impls, mappers
├── feature        # onboarding, home, transliteration, translation, history, settings, privacy, keyboardsetup
├── ime            # Isolated InputMethodService, controller, engine, suggestion, view UI
└── di             # Hilt bindings
```

---

## 5. Recommended Offline Hindi Transliteration Engine

### Evaluated Options

| Option | Approach | License | Offline / Size | Assessment |
|---|---|---|---|---|
| **Aksharamukha** | Rule-based script converter | **GNU GPL v3.0** | Python / port | **Rejected:** GPLv3 copyleft restricts commercial distribution; optimized for IAST/ITRANS rather than casual Hinglish. |
| **libvarnam / govarnam** | C / Go NDK library | **MPL-2.0** | Native `.so` | **Deferred:** Requires NDK cross-compilation across ABIs and CGO maintenance. |
| **AI4Bharat IndicXlit (ONNX INT8)** | 11M-param Transformer | **MIT** | ~12–15 MB model + ONNX Runtime (~15 MB) | **Strong Phase 2 Upgrade:** Permissive MIT license and strong generalization, but adds ~25–30 MB APK size and higher CPU/battery cost per keystroke on budget devices. |
| **Kotlin Phonetic Beam-Search + Hinglish Lexicon Engine** | Deterministic/probabilistic phonetic FST + weighted Hinglish vocabulary + English preservation list | **First-party (Apache-2.0 / proprietary)** | **< 1 MB**, **< 2 ms latency** | **Recommended for MVP:** Zero licensing risk, instant offline typing on budget phones, handles mixed English-Hindi sentences without forcing English words into Devanagari. |

### Decision & Limitations

- Implement `TransliterationProvider` with a **real Kotlin-native Phonetic + Hinglish Lexicon + Context-Aware Beam-Search Engine** (`OfflineHindiTransliterationProvider`) for Milestone 2.
- **Documented Limitations:** Very rare slang or obscure proper nouns outside the weighted lexicon fall back to phonetic rules (e.g., vowel-length ambiguity between *a/aa*, *i/ee*, retroflex vs. dental *t/d*). Multiple ranked candidates are returned so users can pick the exact intended Devanagari word, and `TransliterationProvider` remains cleanly swappable for an ONNX IndicXlit adapter later.

---

## 6. Translation Provider Options & Cost Considerations

| Option | Cost / Quota | License / ToS | Offline? | Assessment |
|---|---|---|---|---|
| **Google ML Kit On-Device Translation + Language ID** | **Free** (no per-char/request fee) | Google APIs & ML Kit ToS (commercial mobile/tablet OK; no embedded/automotive IoT; attribution required) | **Yes** (after ~30 MB model download) | **Recommended for MVP:** Zero runtime cost, privacy-preserving (no user text leaves device), supports `en <-> hi` directly. |
| **Google Cloud Translation / Azure / DeepL** | Paid per character (~$20/1M chars) | Commercial API | No | **Future Optional Tier:** Requires backend proxy (FastAPI) so API keys are never stored in APK. |
| **NLLB-200 / LibreTranslate** | Self-hosted | NLLB is **CC-BY-NC** (non-commercial); LibreTranslate is **AGPLv3** | Heavy | **Rejected for MVP:** Licensing mismatch or heavy backend ops cost. |

- **Decision:** Implement `TranslationProvider` using **Google ML Kit On-Device Translation** (`com.google.mlkit:translate`) + **ML Kit Language Identification** (`com.google.mlkit:language-id`) for Milestone 4, with explicit model-download handling, user-friendly offline/network error states, and Google attribution on the Translation & Privacy screens.

---

## 7. Android Keyboard Implementation Approach

- **UI Technology:** Dedicated **Android View-based UI** inside `HindiMateInputMethodService` (`ime` package), keeping Jetpack Compose strictly for the main application (`app` + `feature` packages).
- **Rationale:** `InputMethodService` does not provide a standard `ComponentActivity` lifecycle. Hosting Compose inside an IME demands custom `LifecycleOwner`/`ViewModelStoreOwner`/`SavedStateRegistryOwner` wiring and incurs higher memory and first-frame latency on low-RAM devices. A lightweight View hierarchy with custom key views and a `RecyclerView`/chip suggestion strip delivers instant keyboard launch in WhatsApp, Telegram, Instagram, and SMS.

---

## 8. Privacy and Platform Risks

1. **Sensitive Input Fields:** Must inspect `EditorInfo.inputType` (`TYPE_TEXT_VARIATION_PASSWORD`, `WEB_PASSWORD`, `VISIBLE_PASSWORD`, `NUMBER_VARIATION_PASSWORD`) and `IME_FLAG_NO_PERSONALIZED_LEARNING` to disable suggestion learning/caching and never retain any input.
2. **Data Persistence:** Raw keyboard typing must never be written to Room, logs, or analytics. Translation history in Room is strictly opt-in/clearable; shared text (`ACTION_SEND`) is never auto-saved without user action/setting.
3. **Edge-to-Edge & Target SDK 36:** Android 15/16 enforces edge-to-edge rendering; all Compose screens must respect system bar and IME window insets.
4. **Play Store Policies (Notification Access):** `NotificationListenerService` (Milestone 7) requires prominent disclosure and strict compliance with Play Store policies; therefore it remains optional, disabled by default, and deferred until after core MVP milestones.

---

## 9. Development Milestones

| Milestone | Scope | Priority |
|---|---|---|
| **M0** | Project Discovery, Assessment, Architecture, Plan | Complete |
| **M1** | Gradle Foundation, Hilt, Navigation, Material 3 Theme, Core UI Components | P0 |
| **M2** | Offline Hinglish→Hindi Transliteration Engine, Use Cases, Compose Screen, Tests | P0 |
| **M3** | Custom `InputMethodService` Keyboard, Layouts, Suggestion Bar, `InputConnection` | P0 |
| **M4** | Translation (`TranslationProvider`, ML Kit adapter, Language ID, Translation Screen) | P1 |
| **M5** | Share Integration (`ACTION_SEND` from WhatsApp/other apps to Translation flow) | P1 |
| **M6** | Room Translation History, DataStore Preferences, Settings & Privacy Screens | P2 |
| **M7** | Optional Notification Translation (`NotificationListenerService` with consent) | P2 |
| **M8** | Polish, Performance, Accessibility, Signing, Privacy Policy, Release Prep | P1 |

---

## 10. Estimated Implementation Complexity

- **Low–Medium (M1, M5, M6):** Standard modern Jetpack Compose, Hilt, Navigation, Room, DataStore, and `ACTION_SEND` handling.
- **High (M2, M3):** High-accuracy Hinglish transliteration with mixed-language preservation and sub-10ms latency; `InputMethodService` lifecycle, composing text (`setComposingText`/`commitText`/`finishComposingText`), cursor/selection edge cases, symbol/number layers, and password-field safety.
- **Medium (M4, M7, M8):** ML Kit model download lifecycle & error handling; Android 13–16 notification privacy rules; R8/ProGuard shrinking and real-device IME profiling.
