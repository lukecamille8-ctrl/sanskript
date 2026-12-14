# SANSKRIPT™ Progress Log

- **Current Stage**: 2 (Frame — Slices 1–2 implemented; Slice 1 runtime verification pending)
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
- **Platform limitations**: Android reference API exposes the required `InputMethodService.Insets` fields and `TOUCHABLE_INSETS_REGION`; no API-level limitation was identified by documentation review. Runtime passthrough/resize and OEM behavior remain unverified; if an OEM fails, use the Stage 2 fallback in `docs/03_ARCHITECTURE.md §2` and mark SP01 `limited` with evidence.
- **Registry status**: SP01 `in_progress` pending runtime verification; K04/UI01 `in_progress` pending keyboard-view integration; registry feature count remains 490.
- **Next Steps**: 1) Integrate QWERTY geometry in the custom keyboard view (Slice 3). 2) Add `InputTarget` abstraction and the 10,000-character soak test (Slice 4). 3) Implement back hierarchy, IME switch, nav-bar color, and default theme (Slice 5); run the Slice 1 device checklist when emulators/devices are available.
- **Handoff**: Stage 2 work paused after Slice 2 because SP01 runtime behavior cannot be verified without a device; see [HANDOFF.md](./HANDOFF.md).
- **Open Blockers**: Human setup actions (`H-1` through `H-20`, `AUTH-H-1` through `AUTH-H-10` in `HUMAN_BLOCKERS.md`)
