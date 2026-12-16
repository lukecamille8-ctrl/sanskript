# ADR-0008 — Overlay ownership blocks secondary taps

**Status:** Accepted · **Date:** 2026-12-16 · **Related:** CR-0009, G22, docs/12 §3 and §9

## Context

Opening a key popup or Enter menu cleared active secondary taps, and the UI also rejected new secondary pointers while those overlays were visible. The system IME picker path only cleared active taps. A later pointer down could therefore be tracked and dispatched as a key tap while the picker owned the primary gesture.

## Decision

1. Make secondary pointer tracking remember when the active primary sequence has transferred ownership to an overlay.
2. Claim ownership when opening a key popup, Enter menu, or system IME picker. Claiming clears already-tracked secondary pointers.
3. Ignore all later secondary downs, moves, and ups while ownership is claimed.
4. Reset ownership only when the primary sequence is canceled or a new primary touch begins.

## Consequences

- Existing and later secondary touches cannot insert keys while an overlay owns the active gesture.
- Ordinary two-thumb key taps remain available after the sequence resets.
- G22 stays `in_progress`; remaining conflict-pair coverage and H-13 device/accessibility testing remain open.

## Verification

`IndependentTapTrackerTest` first failed because the tracker had no overlay-ownership state. After implementation, the in-flight secondary pointer is canceled, later secondary downs are ignored, cancel/reset restores two-thumb typing, and the existing independent pointer tests pass. `testDebugUnitTest`, root `lint`, `:keyboard-view:lint`, and app debug/release assembly pass. `verify_project.py --skip-gradle` reports 324 tests, 490 registry rows, and zero violations; `verify_pack.py` traces all 617 IDs. The current APK was built but not installed after the earlier CR-0007 install attempts were canceled by MIUI (H-22); device verification remains open.

## Rollback

Revert CR-0009, this ADR, and associated tests together if two-thumb typing does not resume after the pointer sequence ends.
