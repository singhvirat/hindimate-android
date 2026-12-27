# HindiMate — Phase 3 & Phase 4 Monetization & Backend Architecture

This document defines the **HindiMate Pro** subscription model, **Google Play Billing** integration contract, **FastAPI + PostgreSQL** backend verification architecture, and **Phase 3 Cloud AI** privacy safeguards.

---

## 1. Free vs. HindiMate Pro Tier Split

### Free Tier (Always ₹0, 100% On-Device)
All core v1.4.0 functionality runs locally with zero server dependency or per-user API cost:
- Offline Hinglish/Roman keyboard across **Hindi, Marathi, Gujarati, Tamil, Telugu, and Bengali**
- Adaptive frequency ranking, next-word predictions, double-space `।`/`.`, categorized emojis, and all 5 keyboard themes (`Match App`, `Editorial Light`, `Midnight Navy`, `AMOLED Black`, `Classic Dark`)
- On-device ML Kit translation (`en` ↔ `hi/mr/gu/ta/te/bn`), Share-to-HindiMate, optional Room history, and memory-only WhatsApp notification previews + Quick Reply Helper
- On-device rule-based **Writing & Tone Helper** (basic punctuation `।`, offline Hinglish normalization, `आप`/`तुम` register switching, template replies)

### HindiMate Pro (Subscription Tier)
Features requiring recurring cloud AI inference, audio compute, or cross-device sync:
- **Cloud AI Grammar & Tone Rewriting:** Context-aware formal, friendly, concise, or polished Hindi/English rewrites
- **Smart Contextual Replies:** Context-aware bilingual WhatsApp reply generation
- **Cloud Voice-to-Translated-Text:** High-accuracy Indian accent transcription + instant Hindi/Indic translation
- **Encrypted Cloud Sync & iOS Parity:** Sync learned phrase preferences and saved translations across Android & iOS devices

### Pricing & Quota Guardrails
| Plan | Product ID (Suggested) | Suggested INR Price | AI Quota Policy |
|---|---|---|---|
| **Pro Monthly** | `hindimate_pro_monthly` | ₹49 / month | 500 cloud AI rewrites/month + fair-use burst limit |
| **Pro Annual** | `hindimate_pro_annual` | ₹399 / year | 600 cloud AI rewrites/month (32% savings vs monthly) |
| **Supporter / Non-AI Lifetime** *(Optional)* | `hindimate_themes_lifetime` | ₹799 one-time | Unlocked Pro UI themes & offline packs only *(never uncapped LLM calls)* |

> **Why keep cloud AI off Lifetime SKUs:** Uncapped recurring LLM inference costs exceed a one-time ₹799 payment for active daily users. Keeping AI rewrites strictly on monthly/annual plans guarantees sustainable unit economics.

---

## 2. Google Play Billing & Entitlement Flow

1. **Android Client (`EntitlementRepository`):**
   - Connects via Google Play Billing Library (`com.android.billingclient:billing-ktx`).
   - Queries active `BillingClient.ProductType.SUBS` SKUs (`hindimate_pro_monthly`, `hindimate_pro_annual`) and current purchases on app foreground.
   - Emits `EntitlementStatus(tier, activePlan, monthlyAiQuotaRemaining, isBillingConfigured)` via `StateFlow`.
2. **Backend Purchase Verification (`POST /v1/billing/verify`):**
   - Client sends `purchaseToken`, `productId`, and `packageName` over HTTPS.
   - FastAPI calls Google Play Developer API (`purchases.subscriptionsv2.get`) using a service account stored strictly on the server.
   - Server stores verified `subscription_state`, `expiry_time_ms`, and allocates monthly AI credits in PostgreSQL, returning a signed short-lived session/entitlement token.
   - Client calls `acknowledgePurchase` only after verified entitlement (or immediately in Play Billing flow followed by server reconciliation via Real-Time Developer Notifications / Pub/Sub).

---

## 3. FastAPI + PostgreSQL Backend Blueprint

No backend runs in the initial offline MVP. When deploying Phase 3/4 cloud features:

- **API Stack:** FastAPI (Python 3.12+, Pydantic v2), PostgreSQL (SQLAlchemy async + Alembic), Redis (optional sliding-window rate limiting).
- **Security & Secret Hygiene:**
  - LLM / Speech-to-Text API keys live **exclusively** in server environment variables / Secret Manager — **never** inside the Android APK.
  - All traffic requires TLS 1.2+ HTTPS.
- **Endpoints:**
  - `POST /v1/billing/verify` — Validates Google Play purchase token and issues entitlement claims.
  - `GET /v1/entitlement` — Returns active tier, renewal timestamp, and remaining monthly AI credits.
  - `POST /v1/writing/rewrite` — Runs grammar/tone/smart-reply prompt when user taps an explicit rewrite action (never per keystroke). Enforces `max_chars <= 1500` and decrements quota transactionally in PostgreSQL.
  - `POST /v1/voice/transcribe` — Transcribes explicit voice clip and returns translated/polished text.
- **PostgreSQL Schema (Minimal Privacy-First):**
  - `users(id UUID PK, install_hash TEXT UNIQUE, created_at TIMESTAMPTZ)`
  - `subscriptions(id UUID PK, user_id UUID FK, product_id TEXT, purchase_token_hash TEXT UNIQUE, status TEXT, expiry_at TIMESTAMPTZ, auto_renewing BOOLEAN)`
  - `ai_usage_ledger(user_id UUID FK, billing_period TEXT, requests_used INT, monthly_limit INT, PRIMARY KEY(user_id, billing_period))`
  - **Zero content table:** User input/output sent to `/v1/writing/rewrite` is processed transiently in memory and **never persisted** to PostgreSQL or application logs.

---

## 4. Privacy & Play Store Data Safety Rules for Phase 3

1. **Opt-In Cloud Disclosure:** Cloud AI endpoints are called **only** when the user is a verified Pro subscriber (or uses a free preview quota with explicit dialog notice) and explicitly taps **Rewrite / Grammar / Smart Reply**.
2. **Never Per Keystroke:** Regular typing in `HindiMateInputMethodService` stays 100% offline. Sensitive/password fields remain excluded from all suggestions and writing actions.
3. **Provider Replaceability:** Both Android ([`WritingAssistantProvider`](app/src/main/java/com/hindimate/domain/repository/WritingAssistantProvider.kt) and [`EntitlementRepository`](app/src/main/java/com/hindimate/domain/repository/EntitlementRepository.kt)) isolate UI and use cases from implementation details so swapping in the Retrofit FastAPI + Play Billing adapters requires changing only DI bindings.
