# ADR-0006 — Gesture slop and independent pointer arbitration

**Status:** Accepted · **Date:** 2026-12-16 · **Related:** CR-0007, G22, docs/12 §1–3, §9

## Context

The documented tap-versus-move threshold is 8dp. `KeyboardView` previously kept key and IME-picker hold timers alive until 48dp, and the standalone arbiter used a 16dp effective threshold and allowed a held gesture to become a swipe. The view also treated a second finger as part of the primary touch sequence, so two-thumb key taps could be lost or resolved against the wrong key.

## Decision

1. Keep pointer coordinates in dp inside `GestureArbiter`; movement strictly greater than the configured 8dp slop permanently classifies that sequence as movement and cancels pending key/picker/delete timers.
2. A sequence that crossed slop cannot resolve to the original tap or later become a hold. A recognized hold remains stable; when it opens a popup/menu, ownership advances to `POPUP_SELECT` until release.
3. Include final `ACTION_UP` coordinates in slop classification, so a missing intermediate move event cannot turn a moved touch into a tap.
4. Route the primary pointer through the existing key-specific behavior. Track one secondary pointer independently for key taps; its own slop, release duration, row, and key anchor determine whether it inserts. Popup/menu ownership and cancellation clear secondary taps.
5. Preserve key-specific thresholds such as Enter's 48dp swipe, but hold the resulting Enter action until pointer release. System `ACTION_CANCEL` and view detachment reset active arbitration without committing a key or pending Enter swipe.

## Consequences

- Touches that drift beyond 8dp no longer accidentally invoke both a hold and the original key tap.
- Stationary key holds and popup drag selection retain their existing interaction paths.
- Two concurrent letter/number/modifier key taps are resolved independently, including a secondary release before the primary release.
- Enter newline/hide actions commit on release; cancellation after crossing the swipe threshold leaves host text and IME visibility unchanged.
- This is a G22 vertical slice. The full conflicting-pair matrix, multi-device testing, and other Stage 4 gestures remain open; G22 stays `in_progress` until those criteria are met.

## Verification

The first regression test failed against the previous 16dp effective threshold: 9dp movement followed by the hold delay resolved as `HOLD`. After the fix, `:keyboard-view:testDebugUnitTest`, `:keyboard-view:lint`, root `testDebugUnitTest`, root `lint connectedDebugAndroidTest` (one app smoke test), and `:app:assembleDebug`/`:app:assembleRelease` pass. `verify_project.py --skip-gradle` reports 321 tests and no violations; `verify_pack.py` reports all 617 IDs traced. On Xiaomi 9TRK854H9HRCT4R4 (320dpi), a normal `a` tap inserted once; an 800ms 14dp drag from that key left the test field unchanged and opened no popup. SwiftKey was restored afterward. A later source-only guard prevents suggestion selection after slop and is covered by unit tests; MIUI canceled both supported install routes for that latest APK (H-22), so it did not receive final-build device verification. Unit tests cover independent pointer ordering, cancellation, popup ownership, final-UP slop, Enter swipe commit/cancel, suggestion gating, and tap dispatch. The broader device/accessibility matrix and remaining conflicting-pair cases stay open under G22/H-13.

## Alternatives considered

- Keep the 48dp cancellation threshold: rejected because it contradicts the 8dp gesture contract and permits conflicting actions.
- Cancel every gesture at the Android repeat threshold: rejected because keys such as Enter own their larger action-specific swipe distance.
- Block the second pointer while another is active: rejected because two-thumb typing is a required keyboard behavior.

## Rollback

Revert CR-0007, this ADR, and the associated tests together if device checks show dropped ordinary taps or broken popup/Enter behavior.
