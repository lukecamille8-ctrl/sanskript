# Stage 3 Completion Handoff

## 1. SNAPSHOT
- Date: 2026-12-14.
- State: Stage 3 (Engines) host implementation complete: `:engine-text` has geometry touch layouts/model, trie dictionary + unigram/bigram LM, probability-aware beam decoder, correction lock, mistake-memory fast path, suggestion policy, punctuation, glide, typing policy, text tools, predictors, and Keyboard Lab. K22 layout JSON assets added. Full regression fixture table (15 incl. AZERTY negative) passes in CI.
- SDK: app `minSdk=26`, `targetSdk=37`.
- Verification: `python tools\verify_project.py` reports `SUMMARY: PASS | tests=132, registry_features=490, violations=0`; `:keyboard-view:lintDebug` and `:app:assembleDebug` green.
- Host Keyboard Lab: Balanced accuracy@1 1.000, KSPC 1.000, WPM 51.220; `sckool` decode mean 1.145 ms, p95 1.723 ms, max 2.079 ms; low-end device p95 pending H-13. Report: `docs/KEYBOARD_LAB_REPORT.md`.
- Registry ledger: `docs/02_FEATURE_REGISTRY.md` Stage 3 section — 27 `tested`, 8 `implemented` (K09, K10, K31, T09, T10, T40, AL02, AL04), 0 not started.
- Decisions: D-46 diagonal cost band, D-47 AZERTY negative interpretation, D-48 starter lexicon licensing, D-49 restored-word lock protection in `docs/09_DECISIONS_AND_ERRATA.md`.

## 2. STAGE GATE TABLE (Stage 3)
| Gate item | Status |
|---|---|
| Regression suite 05 §TI 4–5 | PASS (host) |
| AZERTY-with-QWERTY-table negative test | PASS |
| Latency budgets on low-end device | NOT VERIFIED (H-13; host p95 1.723 ms) |
| Lab report committed | PASS (`docs/KEYBOARD_LAB_REPORT.md`) |

## 3. NEXT 5 TASKS (Stage 4 — Interaction, plus wiring)
1. Wire `:engine-text` into `:ime`/`:keyboard-view`: EditorInfo → `TypingContext`/`EffectivePolicy`, lock chip, suggestion row using `SuggestionPolicy` + `WordDecoder.decodeTouches`.
2. Implement Gesture Arbiter + touch-script DSL (`G22`) with recorded touch tests.
3. Shift/Command mode (`G01–G03`), long-press popups (`G04`), Delete/Enter/Space/Period gestures (`G05–G11`).
4. Rows/layers: collapse (`K02`), 123 layer + Tools Strip + Developer row + R2 pages (`L01–L07`).
5. Run H-13 device matrix (Xiaomi + other OEMs/tablet/foldable) and convert K31/K09/K10/T09/T10/T40/AL02/AL04 runtime gaps to `tested`.

## 4. DO-NOT-DO LIST
- Do not modify `.baseline.json` or run `--baseline`.
- Do not remove or weaken any tests or lint rules.
- Do not commit unrelated autopilot files (`AGENT_*.md`, `AUTOPILOT.md`, `tools/autopilot.py`, `tools/coord.py`, `tools/seed_stage2.json`) unless intentionally working on that tooling.
- Do not bundle third-party dictionaries/word lists before PF03/H-14 license review.
