# SANSKRIPT™ Progress Log

- **Current Stage**: 2 (Frame — Slices 1–3 implemented; Slice 1 runtime verification and app-view integration pending)
- **Completed Items**:
  - Stage 0: Site survey, PROGRESS.md, HUMAN_BLOCKERS.md, verify_pack.py
  - Stage 1: Multi-module Gradle skeleton (20 subprojects)
  - Stage 1: `:theme` tokens, ThemeEngine, schema validation, ThemeContrastTest (`TH01`)
  - Stage 1: `:network` NetworkGate, PrivacyLedger, LedgerEntry with zero payload (`PR01`, `PR03`)
  - Stage 1: `:actions` ActionRegistry and IconManifestValidator (`IC03`)
  - Stage 1: `:lint-rules` custom lint detectors and issue registry (`ER03`)
  - Tooling: `tools/verify_project.py` created and baseline established (`.baseline.json`)
- **Stage 2 Slice 1**: Minimal `InputMethodService` + custom `KeyboardView`; computes content/visible insets at the top of the key rows and declares a touchable region for the panel and keys (`SP01`). API 26/34/latest emulator and OEM runtime checks are **NOT RUN** because `adb devices -l` reported no devices. Manual checklist:
  1. Enable/select Sanskript and focus the app test field on API 26, API 34, and the latest stable emulator; repeat on physical OEM devices per H-13.
  2. Confirm the translucent panel is above the key rows, the rows stay at the bottom, and the host does not jump when the keyboard opens.
  3. Tap letter, Space, Backspace, and Enter keys; confirm the host receives each action.
  4. Tap the test field in the visible area above/outside the panel; confirm host focus/caret changes without the IME intercepting the tap.
  5. Tap within the panel and key rows; confirm those regions are consumed by the IME. Repeat with gesture and three-button navigation and record device/OEM results.
- **Slice 1 tests**: Existing JVM suite, debug lint, and debug assembly were run; no focused unit test was added for framework inset/touch behavior, which remains a device/emulator check.
- **Stage 2 Slice 2**: Added the QWERTY letter-row asset, JSON parser with required-field/geometry validation, key-unit-to-pixel conversion, and adjacency sets computed from key rectangles (`K04`, `UI01`). Three focused JVM tests cover the asset, computed neighbors, scaling, duplicate IDs, and invalid dimensions.
- **Slice 2 validation**: `:keyboard-layouts:testDebugUnitTest` passed; `python tools\verify_project.py` reported `SUMMARY: PASS | tests=18, registry_features=490, violations=0`. `:keyboard-layouts:lintDebug`, `:app:lintDebug`, `:app:testDebugUnitTest`, and `:app:assembleDebug` succeeded. Gradle emitted a non-fatal native-library strip warning for `libandroidx.graphics.path.so`.
- **Stage 2 Slice 3**: Added the `:keyboard-view` custom `View` renderer for R1–R9. It accepts a parsed `KeyboardLayout`, draws letter rows from its geometry, and reads all colors, dimensions, and typography from `ThemeTokens`. Added theme keyboard geometry tokens and three pure-JVM measurement tests for the four presets and 411dp/360dp key widths. The `SanskriptIME` service still uses the Slice 1 spike until asset loading and app wiring are completed.
- **Slice 3 validation**: `.\gradlew.bat :keyboard-view:testDebugUnitTest :keyboard-view:lintDebug :app:lintDebug :app:assembleDebug` completed with `BUILD SUCCESSFUL`; `python tools\verify_project.py` reported `SUMMARY: PASS | tests=21, registry_features=490, violations=0`. Runtime rendering and API 26/34/latest device checks are not run; H-13 remains open.
- **Stage 2 Slice 4**: Added the pure `InputTarget` interface and `InputConnectionTarget` adapter in `:ime`; the `:keyboard-view` renderer routes number/letter, punctuation, space, delete, and enter taps through the abstraction. Added a recording fake and tests for operation order, empty deletes, and a 10,000-character mixed-input soak (`SP08`, `K04`, `K05`). The app-local Slice 1 view and `SanskriptIME` remain unchanged for the planned Slice 5 service replacement.
- **Slice 4 validation**: `.\gradlew.bat :ime:compileDebugKotlin :keyboard-view:testDebugUnitTest :keyboard-view:lintDebug :app:lintDebug :app:assembleDebug` completed with `BUILD SUCCESSFUL in 21s`; `python tools\verify_project.py` reported `SUMMARY: PASS | tests=24, registry_features=490, violations=0`. No `InputConnection` reference is present in `:keyboard-view/src/main`. Runtime typing was not tested: the app-local Slice 1 view is still active. Current device snapshot: Xiaomi 2409BRN2CA, Android 16/API 36; API 26/34/latest and H-13 matrix checks remain open.
- **Platform limitations**: Android reference API exposes the required `InputMethodService.Insets` fields and `TOUCHABLE_INSETS_REGION`; no API-level limitation was identified by documentation review. Runtime passthrough/resize and OEM behavior remain unverified; if an OEM fails, use the Stage 2 fallback in `docs/03_ARCHITECTURE.md §2` and mark SP01 `limited` with evidence.
- **Registry status**: SP01 `in_progress` pending runtime verification; K01, K03–K06, and UI01 `in_progress` pending active service integration and visual/device checks; registry feature count remains 490.
- **Next Steps**: 1) Load QWERTY JSON off the main thread and connect `:keyboard-view` to `SanskriptIME`. 2) Add `InputTarget` abstraction and the 10,000-character soak test. 3) Implement Back hierarchy, IME switch, nav-bar color, and default theme; run the Slice 1 device checklist when devices are available.
- **Human blocker**: H-13 remains open for Slice 1 runtime/device verification and blocks the Stage 2 gate.
- **Open Blockers**: Human setup actions (`H-1` through `H-20`, `AUTH-H-1` through `AUTH-H-10` in `HUMAN_BLOCKERS.md`)
