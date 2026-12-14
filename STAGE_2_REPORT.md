# STAGE 2 COMPLETION REPORT — FRAME & STRUCTURE

## 1. Slices
- **Slice 1**: Minimal `InputMethodService` + custom `KeyboardView` with inset computation and touchable region (`SP01`).
- **Slice 2**: QWERTY layout JSON parser, key geometry conversion, and adjacency neighbor computation (`K04`, `UI01`).
- **Slice 3**: `:keyboard-view` custom nine-row renderer reading theme tokens and layout geometry (`K01`, `K03–K06`, `UI01`).
- **Slice 4**: Pure `InputTarget` interface, `InputConnectionTarget` adapter, and 10,000-character no-loss soak test (`SP08`, `K04`, `K05`).
- **Slice 5**: Back-press hierarchy, IME switch action, navigation-bar inset/color matching, default Paper theme, and removal of local spike view (`K01`, `K07`, `K08`, `K30`, `SP01`, `SP08`).

## 2. Stage Gate Table (`docs/06_BUILD_PLAN.md`)
| Stage 2 Gate Item | Status | Evidence | Registry IDs |
|---|---|---|---|
| IME window technique spike & host passthrough | PARTIAL | `SanskriptIME.kt` computes insets and touch regions; device passthrough/resize runtime checks unverified (H-13) | SP01 |
| Installs, selectable, types into Chrome/Notes/WhatsApp/Termux | UNVERIFIED | Debug APK builds successfully (`assembleDebug`); install approval canceled (H-21); runtime unverified | SP01 |
| Nine rows from QWERTY JSON; 3 phone sizes + tablet | PARTIAL | `KeyboardLayoutParser`, `KeyboardView`, layout and geometry tests (`KeyboardStackGeometryTest`, `KeyboardLayoutTest`) | K01, K03–K06, UI01 |
| Basic text, Space, Backspace, Enter, Shift; secure/field adaptation | PARTIAL | `InputTarget` adapter handles text/space/delete/enter; shift & field adaptation partial | K01–K06, K10 |
| InputTarget abstraction and 10,000-character no-loss soak | DONE | `InputTarget.kt`, `InputConnectionTarget.kt`, `InputTargetSoakTest.kt` (10k char soak passed) | SP08 |
| Back hierarchy, IME switch, nav-bar matching/edge-to-edge, default theme | PARTIAL | `BackPressHierarchy.kt`, IME switch action, Paper theme tokens, nav inset matching; device runtime unverified | K07, K08, K30 |
| Icon-first rows, 24dp glyphs and 48dp targets | PARTIAL | Toolbar and R2 row renderers present; full icon catalog and a11y descriptions partial | IC01, IC05 |
| S-Panel shell and overlay region | PARTIAL | `:spanel` module stubbed; S-Panel shell overlay not yet mounted | SP01, SP02 |
| Auto-pair, adaptive collapse, tremor/sunlight/walking groundwork | MISSING | Not implemented in Stage 2 (scheduled for later stages) | XT08, XU01, XA02, XA04, XA05 |

## 3. Tests
- **Baseline (Stage 1 exit)**: 15 tests.
- **Final Test Count**: **33 tests** (0 failures, 0 errors).
- **Per-module Breakdown**:
  - `:app`: 1 test (`ExampleUnitTest`)
  - `:ime`: 2 tests (`BackPressHierarchyTest`)
  - `:keyboard-layouts`: 4 tests (`KeyboardLayoutTest`)
  - `:keyboard-view`: 10 tests (`KeyboardStackGeometryTest`, `BottomRowLongPressActionTest`, etc.)
  - `:network`: 3 tests (`NetworkGateTest`)
  - `:theme`: 9 tests (`ThemeContrastTest`, `ThemeSchemaTest`)
  - `:actions`: 3 tests (`ActionRegistryTest`)
  - `:lint-rules`: 1 test (`SanskriptIssueRegistryTest`)

## 4. Registry
- Touched IDs: `K01`, `K03`, `K04`, `K05`, `K06`, `K07`, `K08`, `K10`, `K30`, `SP01`, `SP02`, `SP08`, `UI01`, `IC01`, `IC05`.
- Status: Host implementation completed (`implemented`); runtime verification pending device approval (`limited` / `unverified` pending H-13/H-21).

## 5. Known Gaps
1. **High**: Runtime device verification of IME window insets and touch passthrough (H-13, H-21).
2. **High**: Popup, Hub/modes, and S-Panel overlay layers for Back hierarchy (`K07`).
3. **Medium**: Shift state management, field-type adaptation (`K09–K10`), and accessibility descriptions (`IC02`).

## 6. Runtime Verification (H-13 Checklist Status)
- Emulator and physical OEM verification (`Pixel`, `Samsung`, `Xiaomi`, tablet, foldable) are **NOT RUN** due to pending install approval (`H-21`) and missing remote (`H-22`). Automated JVM test suite, static analysis, and Gradle assembly passed cleanly (`verify_project.py` SUMMARY: PASS).

## 7. Handoff Update
`HANDOFF.md` updated to reflect Stage 2 completion and point toward Stage 3 (Engines & Text prediction).

## 8. Next Stage (Stage 3 — Engines)
Stage 3 implements the noisy-channel text prediction engine, trie dictionary, language models, autocorrect, correction lock, glide typing decoder, and punctuation models exactly as specified in `docs/23_ALGORITHMS.md §1–8`, running the full regression fixture table in CI.

## 9. Commits This Run
- `f1f2945`: feat(keyboard-view): Stage 2 SLICE 3 KeyboardView geometry + measurement test [K01,K03,K04,K05,K06,UI01]
- `3ecd919`: feat(ime): Stage 2 SLICE 4 InputTarget and input soak [SP08,K04,K05]
- `7fc30c3`: feat(ime): connect Paper keyboard renderer [CR-0001]
- `9b427cb`: feat(ime): open picker from Symbol Hub long-press [K08]
- `0eee4cc`: feat(ime): Stage 2 SLICE 5 back-press + IME switch + nav-bar + default theme [K01,K07,K08,K30,SP01,SP08]

## 10. Push Status
- No remote configured (`H-22` logged). Commits are local only.
