# 03 — ARCHITECTURE

## 1. Stack decisions
| Concern | Decision | Why / trade-off |
|---|---|---|
| Language/build | Kotlin, Gradle KTS, version catalog, AGP current, JDK 17+ | Standard. Java forbidden |
| Min/target | minSdk 26; targetSdk = Play-required at submission (verify); test API 26,31,34,35,36 | 98%+ devices; blur needs 31 (fallback) |
| Keyboard hot path | **Custom `View`** (Canvas, hardware-accelerated, pre-rendered key layer, dirty-rect invalidation, pooled objects) | Compose recomposition risks jank at 120Hz; custom view gives deterministic frame cost |
| S-Panel, popups, settings, onboarding | **Jetpack Compose** (hosted in `ComposeView` inside the IME with manual `ViewTreeLifecycleOwner/SavedStateRegistryOwner`) | Rich UI, rapid iteration; proven pattern in open-source IMEs |
| DI | Hilt (manual DI in `:keyboard-view` hot path) | |
| Async | Coroutines/Flow; single-threaded `TextEngine` dispatcher; never block main | |
| Storage | Room + FTS5 (SQLite), DataStore (prefs, proto), Keystore-backed AES-GCM (Tink) for clips/vault; blobs as encrypted files | Offline-first, searchable |
| Native code | None initially; NDK only if profiling proves need (then 16 KB page-size aligned) | Avoid toolchain risk |
| Shared core | Pure-Kotlin modules (no Android imports) so KMP/iOS is possible later | Rust from master spec deferred (D-05) |
| ML | ML Kit (Translate, Language ID, Entity Extraction, Digital Ink, Text Recognition, Barcode, GenAI/Gemini Nano where available), SpeechRecognizer (on-device when `isOnDeviceRecognitionAvailable`) | On-device first |
| Auth | Firebase Auth (Google, Microsoft `microsoft.com`, Apple `apple.com` OAuth) + Credential Manager + MSAL optional | One identity (UID) for sync/AI |
| Network | OkHttp/Ktor behind `NetworkGate` | Single choke point |
| Testing | JUnit5, Turbine, Robolectric, Compose UI tests, Espresso, UiAutomator, Macrobenchmark, Paparazzi/Roborazzi screenshots, Firebase Test Lab | |

## 2. IME window technique (Stage 2 SPIKE — prove first)
Goal: S-Panel, popups, floating keyboard drawn above keys without resizing the host app, host stays tappable.
1. `InputMethodService.onCreateInputView()` returns a root `FrameLayout` taller than the keyboard (keyboard rows at bottom + transparent overlay region above sized to S-Panel max).
2. Override `onComputeInsets(outInsets)`: `contentTopInsets = visibleTopInsets = top of keyboard rows` (host does not resize for S-Panel; when user wants the host pushed up set insets to panel top); `touchableInsets = TOUCHABLE_INSETS_REGION`; `touchableRegion` = union(keyboard rect, S-Panel rect, popups rect). Everything else passes to host.
3. Floating mode: same technique, keyboard rect at user position, `contentTopInsets` = screen bottom.
4. Edge-to-edge/Android 15+: draw behind nav bar, apply `WindowInsets` for gesture/3-button nav; match nav bar color (K30).
5. Verify on AOSP + Samsung One UI + Xiaomi HyperOS + Oppo/vivo + Huawei-style skins; if an OEM breaks it, ship the documented fallback (panel inside input view, host resized) and record in `PLATFORM_LIMITATIONS.md`.
Exit: spike app proves overlay + passthrough + resize-free on API 26–36 emulators and ≥3 physical devices (human, see HUMAN_ACTIONS H-13).

## 3. Module map (Gradle)
```
:app                    companion app: onboarding, settings, account, theme studio, privacy dashboard
:ime                    InputMethodService, window/insets, lifecycle, InputTarget router, editor-info adaptation
:keyboard-view          custom KeyboardView, layout renderer, touch engine, Gesture Arbiter, popups, row collapse
:keyboard-layouts       layout JSON schema/parser, geometry, per-language layouts, proximity neighbor/Gaussian model
:actions                ActionRegistry (single source for keys, chords, gestures, docs generation, remapping)
:engine-text            decoder (noisy-channel), dictionary/trie, LM, glide decoder, learning, mistake memory, punctuation model, correction lock
:engine-lang            language packs, ID, transliteration, CJK/Hangul/Telex engines, RTL utils, number systems
:engine-math            deterministic parser/evaluator, units, finance (pure Kotlin)
:spanel                 S-Panel host, prompt bar, discussion book, module API, renderers, transaction/undo engine
:spanel-modules:*       ai, translate, search, calculator, currency, dictionary, clipboard, glance, dialer, drawing, markdown, notes, snippets, ocr-qr, stats
:symbols                Hub UI + data (generated), kaomoji, emoji, search index
:clipboard              capture, store, retention, FTS, structure (html/md), export (docx etc.)
:theme                  ThemeEngine, tokens, JSON schema, generator verification, color utils, contrast checks
:feedback               sound packs (SoundPool/Oboe), haptics, event→feedback mapping
:data                   Room, DataStore, crypto, repositories, backup
:network                NetworkGate, PrivacyLedger, providers (weather, rates, search, dictionary, AI, translate-cloud)
:auth  :sync            Firebase/MSAL/Credential Manager; E2EE sync
:a11y                   AccessibilityNodeProvider, announcements, large-key helpers
:tools (JVM/Python)     themegen, soundgen, unicode/kaomoji pipelines, dictionary builders, docs generators
:benchmark :testing     macrobenchmarks/baseline profiles; fakes, touch-script DSL, golden tests
```
Dependency rule: `engine-*`, `actions`, `theme` (core), `engine-math` have **no Android deps**. UI modules depend downward only. Feature modules communicate through `InputTarget`, `ActionRegistry`, `SPanelModule`, never directly.

## 4. Input pipeline
`MotionEvent → TouchEngine (multi-pointer) → Gesture Arbiter (state machine) → KeyEvent/ActionRequest → InputTarget (Host | PromptBar | MarkdownBuffer | Search | Drawing) → InputConnection (batchEdit; composing region for the current word)`.
- Host edits only through `InputTarget.Host`; all text mutations by Sanskript are `Transaction`s (before/after minimal snapshot, selection before/after, undo/redo state) stored in Operation History (ring, purged on secure fields/session end).
- Autocorrect uses composing text so it is revertible; commit on space/punctuation; Correction Lock recorded.
- Never retain full host text; read only `getTextBeforeCursor(≤ N)`/selection when needed.

## 5. Text engine (see 05 §TI)
Noisy-channel: `argmax_w P(touches|w)·P(w|context)·langPrior`. Touch likelihood from Gaussians over key geometry with user offsets; trie beam search; edit ops; unigram+bigram (+tiny on-device NN optional) LM; async on single `TextEngine` thread; results versioned (stale discarded); budgets in §9.

## 6. Runtime model (from master §19.3–19.5, adapted)
Objects (Text, Selection, Word, Sentence, Paragraph, Number, Money, Date, URL, Email, Address, Equation, Code, Table, Clip, Translation, Audio, Drawing…) carry id/type/payload/provenance/privacy label. Actions (`SEARCH, DEFINE, EXPLAIN, TRANSLATE, TRANSCRIBE, CALCULATE, CONVERT, EXTRACT, SUMMARIZE, PROOFREAD, REWRITE, EXPAND, SHORTEN, FORMAT, SAVE, SHARE, INSERT, REPLACE, APPEND, PREPEND, DELETE, UNDO, REDO, EXPORT, IMPORT, READ_ALOUD, …`) declare input/output schema, permissions, local/network, reversibility, renderer. Components: ContextEngine, ObjectEngine (ML Kit Entity Extraction + rules), IntentRouter, ActionEngine, ToolRouter, PermissionEngine, ModelRouter (deterministic → on-device ML → platform → cloud, per master §19.6), PrivacyEngine, TransactionEngine, DiscussionManager, SyncEngine, TelemetryScrubber. Skills (workflows) = declarative manifests executed by the ActionEngine; sandboxed third-party runtime is stage 11.

## 7. Data model (Room; encrypted columns/files)
Discussion, DiscussionEvent, Transaction, Clip (id, title, titleMethod, payloadLocator, mime, html, markdown, plain, preview, createdAt, lastUsedAt, expiresAt, pinned, pinExpiresAt, favorite, folderId, tags, sourceHint, lang, sensitivity, keyedFingerprint(HMAC), version, sizeBytes, syncState, entities, stats{chars,words,sentences,lines}), Folder, Snippet, Note/Task, Theme, SoundPack, UserDictionary, MistakeMemory, TouchModel, GlanceStats (aggregates only), AiCacheless (no prompt retention by default), LedgerEntry (what/where/when, no content), ModelRegistry. Fingerprints keyed (HMAC) per master §33.5. Trash window 30 days.

## 8. Security & privacy architecture
- `NetworkGate`: sole egress; per-feature allow flags; Offline mode = deny all; every call writes `LedgerEntry(feature, host, bytes, timestamp)` (no payload); TLS only, cert pinning for own backend; secure-field → gate denies content-bearing calls.
- Keystore keys (StrongBox if available), biometric-bound vault key. Backups: exclude sensitive DB from Android Auto Backup; in-app encrypted export instead.
- Crash reports scrubbed (no breadcrumbs with text). R8 + resource shrinking; no logging of text (lint rule bans `Log` with text vars in `:ime`, `:engine-text`, `:clipboard`).
- Secure fields: `TYPE_*PASSWORD`, `NO_PERSONALIZED_LEARNING`, `IME_FLAG_NO_*` → restricted mode (no learning, no suggestions, no clipboard capture, no AI/translate/voice/search content).
- Sensitive clip: honor `ClipDescription.EXTRA_IS_SENSITIVE`; never capture.
- Dependency audit + SBOM (CycloneDX) in CI.

## 9. Performance budgets (initial targets → measure and tighten; devices: low-end 3GB/API 26, mid, flagship 120Hz)
| Metric | Target |
|---|---|
| Key press → visual feedback | ≤ 1 frame (≤16.6ms @60Hz; ≤8.3ms where 120Hz) |
| Touch → commit text | p95 < 20ms |
| Suggestion update | p95 < 75ms (stretch 50ms) |
| Glide decode after lift | p95 < 100ms |
| IME first usable (`onStartInputView`→interactive) | p95 < 200ms warm / < 600ms cold |
| S-Panel open/transition | 60fps, no layout jump |
| Memory (IME process, no LLM) | steady < 150MB (measure; adjust) |
| Frame jank during typing | < 1% janky frames |
| Base AAB | lean; languages/models via Play Asset Delivery/on-demand; target base ≤ 60MB (measure) |
| Crash-free sessions | > 99.9% post-stabilization; zero lost committed characters |
Tools: Macrobenchmark + Baseline Profile (mandatory), Perfetto traces, StrictMode in debug.

## 10. Build/CI
GitHub Actions (or equivalent): ktlint, detekt, Android lint (custom rules: no hard-coded colors/dp, no text logging), unit tests, Robolectric, instrumented tests on Gradle Managed Devices, screenshot tests, macrobenchmark nightly, dependency/license scan, SBOM, `bundleRelease` signed in CI with secrets. Reproducible builds; `versionCode` automation.

## 11. Network providers (all behind interfaces; keyless where possible; ToS/commercial terms verified → HUMAN_ACTIONS)
Image search (see 27§6.3/8; ships with a null-provider stub), Maps (optional, see 27§6.7), Weather (coarse location; cache 30min), Currency rates (must cover XAF/NGN/etc.; timestamp+source shown), Search (keyless instant-answer/Wikipedia + open-in-browser), Dictionary (structured open data + optional online), GIF/sticker provider, AI cloud proxy (optional), Sync backend (optional). Provider swaps must not touch UI.

## 12. Data classification (PR06) & capability gating
| Class | Examples | Allowed |
|---|---|---|
| Public | emoji, symbols, theme JSON | all features |
| Personal | typed prose, clips, notes | local features; cloud only on explicit user action |
| Sensitive | health/finance/legal text detected, vault clips | no auto-capture; no cloud AI without per-item confirmation; redacted previews |
| Credential | passwords, OTP, secure fields | restricted mode: nothing stored/sent/learned |
Classification uses field type + detectors (never infers sensitive personal attributes for personalization).
## 13. Sync design (AU03/AU04)
Local-first op-log with Lamport/hybrid timestamps; per-device keys (Keystore), account data key wrapped by recovery passphrase (Argon2id/scrypt) — ADR with owner; key rotation; device list & revocation; remote wipe; deterministic last-writer-wins per field for single-user data; tombstones; offline queue with retry; tests for clock skew, duplicated and reordered events; visible status; no E2EE claim unless the server cannot read plaintext.
## 14. Model & language-pack registry (PF03,PF11)
Entries: id, version, license, source, checksum, languages/tasks, memory/compute, device compatibility, quantization, benchmark results, attribution, deprecation. Signed packages; staged rollout, rollback, emergency disable; Wi-Fi-only default; storage check before download; minimal fallback if download fails; record model version in result provenance (no content).
