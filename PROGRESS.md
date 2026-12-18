# SANSKRIPT™ Progress Log

- **Current Stage**: 3 (Engines — host complete; device latency/runtime wiring pending H-13) / transitioning to Stage 4 (Interaction)
- **Completed Items**: 
  - Stage 0: Site survey, PROGRESS.md, HUMAN_BLOCKERS.md, verify_project.py
  - Stage 1: Foundation
  - Stage 2 Slices 1–5: IME service, QWERTY layout parsing, custom nine-row keyboard view, InputTarget abstraction, Back-press hierarchy, IME switch, navigation-bar matching, Paper theme
  - Keyboard UI polish (v1.4 7-icon toolbar & icon-first bottom row)
  - Stage 3: Host engines (geometry layouts + Gaussian touch model, trie dict/LM, probability-aware beam decoder, regression fixtures, mistake memory, correction lock, suggestion policy, punctuation, glide, typing policy, text tools, Keyboard Lab report) (`T01–T11`, `T13–T19`, `T21`, `T25`, `T29`, `T31`, `T35`, `T40`, `K22`, `K31`, `AL01–AL07`)
  - CR-0002: Paper palette resampled from owner's reference screenshot; stadium-pill key shapes (13dp radius on narrow keys); toolbar glyph proportions (ink ≈38-40% row, AI + Mic chips at 74%); Material-Symbols-Rounded-style icon redraw incl. white Mic chip; coral Enter primary action restored (fixed shadowed 6-entry bottom-row label bug); verified on device (`:theme`, `:keyboard-view`)
  - Reference-parity toolbar icons: grid redrawn as large rounded-square tiles spanning the glyph box; clipboard gains reference's three content bars; translate switched to outlined cut. Verified side-by-side against owner reference on device
  - Bug fix (regression-tested): tapping ⌫ with selected text routed to the Shift transform branch (`pressedHitIndex==-1` fallback) and uppercased instead of deleting; backspace zone now dispatches `deleteBackward()` (deletes whole selection), shift-zone tap alone triggers transform. Verified on device (`:keyboard-view`)
  - Verified on device: backspace hold-repeat (1.5s hold cleared 10 chars), arrow hold-repeat (cursor reached line start), scrollable suggestion strip
  - CR-0003 (Stage 4): suggestion strip paints no background (owner request; D-51) — bare text on keyboard canvas. Context-aware Enter system (G07, ADR-0002): action resolver + action-following mark, Shift+Enter newline, swipe up newline / down hide, vertical long-press menu with context-valid actions, single-execution dispatch (`EnterActionResolverTest`, `EnterMenuTest`, `EnterGlyphMappingTest`; device checks pending H-13)
- **CR-0004 status**: Balanced six-section geometry, permanent number row, shared pitch grid, new R8 order, Paper radius token, `apps`/`calculate` icons, and larger mic are implemented. `:keyboard-view:testDebugUnitTest`, `:theme:test`, module lint, `:app:assembleRelease`, and pack verification passed. The exact root verification command is unavailable because `ktlintCheck`/`detekt` are not configured; connected instrumentation reported zero tests. The rebuilt APK screenshot and reachable tap checks passed on one Android 16 phone; H-13 still covers the broader device/accessibility matrix. SY01 is blocked by H-14; non-calculator toolbar routes and Symbol Library/Emoji destinations remain incomplete.
- **CR-0012 / CR-0013 status**: Backspace Mini Editing Center (`G05`, `G24`, `T20`, `AL11` — three-mode gesture state machine, grapheme-cluster deletion, validated Undo/Redo ring buffer, floating Undo/Redo/Delete-word menu, `onUpdateSelection` cursor-move pruning, fixed gradual upward-drift cancellation bug), Clipboard Engine + Two-Column Panel (`CL01–CL09`, `CL17` — `:clipboard` engine/store/bridge/sensitive detector, full in-IME 2-column cards with max 2 title lines and max 4 body lines, live clip count on `MainActivity` feature list), UI polish (bigger Menu+Mic, lighter non-AI ink, toolbar AI halo, upward `PopupWindow` with API-24–28 safe guard and `onAccent` contrast, tighter spacing, alphabet superscripts/subscripts), and Dual-Library Rev 6 alignment (distinct Symbols vs Emoji icons guarded by `BottomRowSeparateIconsTest`, resolved D-65 chip highlight, flat character grid, scoped search/empty copy, detail-sheet-anchored `"Inserted"` pill (grid taps confirm via pressed-state + haptic), `48dp` detail buttons, `isReducedMotion()`, all 7 §84 deliverables written). Host unit tests, lint, debug/release builds, and pack/project verifiers updated; device verification remains pending `H-13`/`H-22`.
- **CR-0005 status**: Bimanual scientific calculator implemented and device-verified. Engine in `:engine-math` (`CalculatorEngine`, complex-capable, 37 goldens), reducer + pure geometry in `:keyboard-view` (`CalculatorState`, `CalculatorLayout`), panel wired into `KeyboardView` (draw + touch + toolbar route). 47 new unit tests; `:keyboard-view:lint` 0 errors; `:app:assembleDebug` green. On device 9TRK854H9HRCT4R4: opens from toolbar, `2+2=4`, `5 ⇧ x² = 25`, error caret, `↵` insert-and-close, fn drawer pages. Old `ScientificCalculator.kt` deleted. Full device/accessibility matrix remains H-13; matrices/vectors/calculus/finance/unit conversion deferred per CR-0005 (ADR-0004).
- **Next Steps**: Device-verify CR-0011 (panel open from R8 idx 0/2, stable height, insertion, search, recents/favorites, TalkBack) once H-22 install is possible; then continue Stage 4 (`G22`) full conflicting-pair coverage and the documented edge-case matrix.
- **Open Blockers**: Human setup actions (`H-1` through `H-20`, `AUTH-H-1` through `AUTH-H-10`); H-13 broader device/accessibility matrix; H-14 kaomoji dataset license review only (SY03 — Unicode/CLDR data for SY01/SY02 was verified as freely redistributable on 2026-12-16); H-22 latest APK install pending after prior MIUI cancellation on both supported install paths.

## Current session plan
- Item: CR-0013 landed 2026-12-19 (see section below). Next: H-22 device install (Xiaomi 9TRK854H9HRCT4R4 is attached; MIUI install approval needed), then H-13 matrix; CR-0014/library Rev-5 onboarding and remaining TB01 routes are queued. — implement the dual Universal Library per `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Rev 5): `:symbols` data layer, `keyboard-view` panel (state/layout/controller), KeyboardView integration, pinned Unicode 18/CLDR 49 data pipeline, spec §15 deliverable docs, registry/ledger updates.
- Files: `symbols/src/main/java/app/sanskript/symbols/*`, `keyboard-view/src/main/java/app/sanskript/keyboardview/library/*`, `KeyboardView.kt`, `SanskriptIME.kt`, `tools/unicode_import/*`, `docs/CHANGE_REQUESTS/CR-0011-*.md`, `docs/DECISIONS/ADR-0010-*.md`, the five §15 deliverable docs, `docs/02`, `docs/09`, `docs/24`, `docs/CHANGELOG.md`, `docs/LICENSES.md`, `PROGRESS.md`, `PROJECT_DOCUMENTATION_INDEX.md`, `PROJECT_REQUIREMENTS_REGISTER.md`.
- Verification: `:symbols:test`, `:keyboard-view:testDebugUnitTest`, module lint, `:app:assembleDebug`, `python tools/verify_project.py --skip-gradle`, `python tools/verify_pack.py`. Device pass deferred to H-22/H-13.
- Commit: `abc18e9` (CR-0011); `9acc1bc` (CR-0010 dispatcher extraction)
- Inherited evidence: CR-0009/CR-0010 sessions; 324→395 tests this slice; registry baseline 490 rows preserved.
- Remaining: device verification of the panel; Rev-5 onboarding slice (spec §59–§63); SY04 picker UI; SY05 grouped results.

## CR-0012 — Backspace Editing Center + Clipboard Engine + UI Polish (2026-12-17, host-complete)

### Implemented
- **Backspace Mini Editing Center** (G05, G24, T20, AL11): full three-mode gesture state machine (tap = delete once, hold = accelerating repeat with grapheme-cluster safety, hold + swipe-up = floating Undo/Redo/Delete Word menu). Transaction history with validated undo/redo (context window check, ring buffer 50 ops / 10 min, cleared on secure field or field switch). All 12+ unit tests + G22 touch-script conflict tests pass.
- **Clipboard Engine** (`:clipboard` module): `ClipboardManager` with 250-item unpinned capacity, pin/unpin, folders, wall-clock expiry + backward-clock rollback guard, SHA-256 deduplication, sensitive content detector (EXTRA_IS_SENSITIVE, OTP/patterns), `ClipboardStore` for atomic checksummed persistence, `SystemClipboardBridge` for Android clipboard capture, `ClipboardPanelReducer` + `ClipboardPanelLayout` for pure-state UI.
- **UI Polish** (CR-0012 owner request): bigger Menu + Mic icons (86%/90% row height vs 80% standard), lighter key ink via `MATERIAL_INK_GAIN_LIGHT = 0.82f` (AI sparkle unchanged at 0.90f), upward-only long-press popups (`PopupWindow` with `setIsLaidOutInScreen(true)`), tighter key spacing (`ThemeShape.keySpacing = 3.5dp` dark / 4.5dp paper), superscripts/subscripts for all 26 alphabet letters (Unicode-compliant, no fabricated glyphs).
- **IME Integration**: `SanskriptIME` wires clipboard bridge/persistence, secure-field privacy gating, back-order hierarchy (editing menu → clipboard → library → keyboard).

### Verified (host)
- `./gradlew test` — all unit tests pass (395 tests, 0 failures)
- `./gradlew assembleDebug assembleRelease` — both APKs build successfully
- `python tools/verify_pack.py` — 617/617 registry IDs traced, 0 errors

### Limited / not implemented
- Device/emulator pass (API 26/31/34, TalkBack, RTL, font-scale) blocked by H-13/H-22.
- Clipboard encryption at rest (`CL10`), retention duration picker UI, clip rename/move-folder UI, and Rev 5/6 library onboarding/variant popups/multi-char tray remain follow-up slices.

### Blocked
- H-13: broader device/accessibility matrix
- H-22: latest APK install pending

### Risks
- Backspace menu animation timing tuned empirically; may need adjustment on real devices.
- Clipboard persistence is atomic and checksummed (`SKCLP1` + SHA-256) but not encrypted at rest (deferred to `CL10`).

### Registry delta
- G05: in_progress (CR-0012 + CR-0013 gradual upward-drift & scenario test coverage; device pending H-13/H-22)
- G24: in_progress
- T20: in_progress
- AL11: in_progress (added `SanskriptIME.onUpdateSelection` proactive pruning)
- CL01–CL09: implemented (engine + store + bridge + 2-column in-IME panel + live `MainActivity` count)
- CL17: implemented (folders + retention + 2-column layout)
- TB01: note updated (clipboard tap route opens 2-column panel; Menu/Mic/AI/ink updated)
- D-65: resolved in CR-0013

### Next slice
- Device verification pass (H-22 install, then H-13 matrix).
- Library onboarding + variant popups + multi-char tray (Rev 5/6 follow-up).
- Encryption at rest (`CL10`) + clipboard folder-move/rename UI.

### Commit
CR-0012 landed on `master` in `56c3d8c` (`9d6c0ab`, `cfb1a2e`); CR-0013 fixes, 2-column clipboard, and Rev 6 §84 alignment landed in follow-up commit on `master`.
- **Implemented**: two-library `UniversalLibraryPanel` (ADR-0010) fully wired into `KeyboardView` (draw + touch + back hierarchy + R8 routes idx 0/2); new `:symbols` content — `LibraryModels`, `FtsQueryBuilder`, `LibraryDatabase`, `LibraryRepository`, `UserLibraryStore`; `keyboard-view` library package — `LibraryPanelState` (pure reducer), `LibraryPanelLayout` (pure dp geometry), `LibraryPanelController` (executor + 150ms debounce + generation tagging). Data pipeline `tools/unicode_import/` (fetch + generate, 13 pinned sources, SHA-256 verified 2026-12-16). Spec §15 deliverables written: `CHARACTER_DATA_SOURCES.md`, `LIBRARY_DATA_SCHEMA.md`, `LIBRARY_TEST_PLAN.md`, `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md`, `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`.
- **Verified (host)**: `:symbols:test` + `:keyboard-view:testDebugUnitTest` — 61 new tests green (reducer/back-order, layout/hit-test round-trips, FTS grammar incl. two fixed query-builder inconsistencies: `0x`-prefixed code points and digits-only "42"→U+0042 glyph confusion), module lint (0 errors; 1 pre-existing `ViewConstructor` warning), `:app:assembleDebug`, `verify_project.py --skip-gradle` (395 tests, 0 violations, 490 registry rows) and `verify_pack.py` (617/617 IDs). Generator reconciliation closes: 172,873 shipped (172,619 safe / 254 advanced) + 2,048 surrogates + 137,468 private-use + 12 noncharacters = 312,389 assigned; FTS probe 'em dash' returns 5 rows; DB 41.5 MB.
- **Limited / not implemented**: SY04 skin-tone picker UI, SY05 grouped results, SY07 CJK font-stack tuning, Rev-4 popups, Rev-5 onboarding + §63 deliverables, insertion tray, pair actions, non-English CLDR locales, named sequences/Unihan/IVD, eaw column — all recorded in the checklist/manifests, none dropped silently.
- **Blocked**: SY03 (H-14 kaomoji dataset licenses), SY08/SY11 (H-8 provider terms/API). No content mocked.
- **Risks**: 41.5 MB uncompressed asset (APK compression not yet measured); on-device behavior (height stability, glyph rendering, TalkBack, insertion latency) unverified until H-22/H-13.
- **Registry delta**: SY01 not_started→implemented; SY02 not_started→implemented; SY05/SY07 not_started→in_progress; SY06 not_started→implemented; L04 not_started→implemented; SY03/SY08 → blocked (H-14/H-8); K05 note updated. Counts: implemented +5, in_progress +2, blocked +2.
- **Next slice**: device verification pass (H-22 install, then H-13 matrix incl. TalkBack/RTL/font-scale); then Rev-5 onboarding flow (spec §59–§63) as its own CR.
- **Commit**: `abc18e9` (CR-0011, branch `codex/g22-touch-script-matrix`; CR-0010 dispatcher landed separately as `9acc1bc`).

## CR-0013 — Rev 6 alignment, clipboard hardening & compliance docs (landed 2026-12-19)

### Commits (branch codex/cr0013-rev6-alignment, merged --no-ff into master as 9420055, pushed to origin/master)
-  4668ac — feat(ui,library,clipboard): dual-library Rev 6 alignment, 2-column clipboard, editing-center hardening (CR-0012/CR-0013)
- e9fe468 — fix(clipboard,library,docs): CR-0013 review hardening
- 9420055 — Merge branch 'codex/cr0013-rev6-alignment' (CR-0013)

### Implemented
- **Insertion feedback split (Rev 6 §69.5/§73.2):** grid-cell inserts confirm with pressed-state + light haptic only; the quiet 1200 ms Inserted pill now renders only for detail-sheet Insert, anchored to the detail sheet in the free band between the code-point line and the action buttons (never over grid cells or controls). All insert paths emit KEYBOARD_TAP haptic.
- **Clipboard hardening:** clips > 1 MB UTF-8 are refused at capture (oversized HTML payloads are dropped while the plain clip is kept) so a single oversized clip can no longer make ClipboardStore.load() reject the whole history (pins included); SanskriptIME persistence catch widened IOException → Exception.
- **Clip-card rendering:** per-frame ClipboardPanelLayout.WrapMemo for title/body wrapping (no O(n) re-wrap per redraw during scroll).
- **Companion app:** status-active green moved from hard-coded  xFF2E7D32 to R.color.feature_status_active.
- **Docs/compliance:** new docs/PRIVACY_DATA_MAP.md (PF09 partial — persisted stores, logging policy, auto-backup analysis with owner 2026-12-18 decision recorded); CR-0012/CR-0013 gained §22 change-management records (risks, rollback, Given/When/Then acceptance criteria); docs/15_ACCEPTANCE_CRITERIA.md capacity corrected to 250; pill wording synced across wireflows/state-matrix/checklist/changelog/D-67; docs/PRIVACY_DATA_MAP.md indexed in PROJECT_DOCUMENTATION_INDEX.md and registry ledger (PF09 line); changelog review-hardening entry.

### Verified (host, this machine)
- python tools/verify_project.py — 495 tests, 0 violations; registry 490 rows.
- python tools/verify_pack.py — 617/617 IDs traced, 0 errors.
- :app:assembleDebug + :app:assembleRelease OK; :keyboard-view:lint + :app:lint report 0 error-severity findings (lintVitalRelease skipped by config; lint-rules vendor warning pre-existing).
- Device: **not verified** — H-13/H-22 remain open. A device (9TRK854H9HRCT4R4) was attached but no install was attempted this session (MIUI install pending owner action).

### Notes / open items
- .vscode/ and .zcode/ remain untracked by design (agent tooling, not product).
- Owner decision 2026-12-18: clipboard/library stores stay in Android auto-backup despite the plaintext-at-rest tension with docs/03_ARCHITECTURE.md; recorded in docs/PRIVACY_DATA_MAP.md §5 — flagged for future revisit, not changed.
- PF09 remains partial: PLATFORM_LIMITATIONS.md, ROADMAP.md, SECURITY.md, QA_PLAN.md still missing.
