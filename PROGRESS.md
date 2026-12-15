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
- **Next Steps**: Stage 4 (Interaction): Wire `:engine-text` into IME/KeyboardView and implement Gesture Arbiter (`G22`).
- **Open Blockers**: Human setup actions (`H-1` through `H-20`, `AUTH-H-1` through `AUTH-H-10`); H-13 updated-APK device install/matrix; H-14 SY01 catalog source/license review.

## Current session plan
- Item: CR-0004 geometry implementation complete, host- and single-phone verified. Next: remaining H-13 device/accessibility matrix; SY01 full library remains separately blocked by H-14.
- Files to create/change: `:theme` tokens, `:keyboard-view` geometry/toolbar/spacebar
- Test: geometry/toolbar/theme unit tests + rendered screenshots
- Commit message: `feat(theme,keyboard-view): reference-matched keyboard visual system [CR-0004]`
