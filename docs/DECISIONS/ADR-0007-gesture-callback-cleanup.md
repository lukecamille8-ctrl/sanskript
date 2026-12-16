# ADR-0007 — Cancel all pending gesture callbacks

**Status:** Accepted · **Date:** 2026-12-16 · **Related:** CR-0008, G22, docs/12 §3 and §9

## Context

`KeyboardView.onDetachedFromWindow()` removed key hold, IME-picker hold, and arrow-repeat callbacks, but omitted Backspace repeat and calculator history long-press. The calculator `ACTION_CANCEL` branch bypassed the existing calculator cancellation helper, leaving a delayed history action queued.

## Decision

1. Maintain one typed cancellation inventory for the keyboard key hold, IME-picker hold, delete repeat, arrow repeat, and calculator history hold callbacks.
2. Cancel all of them when a non-calculator gesture receives `ACTION_CANCEL` or when the view detaches.
3. Route calculator `ACTION_CANCEL` through its cancellation helper so it removes the history callback and resets pressed, scrolling, and long-press state.
4. On detach, also reset the arbiter, pointer tracker, pending Enter swipe, popup, Enter menu, and active row/pointer markers.

## Consequences

- A detached held Backspace can no longer continue deleting host text.
- A canceled or detached calculator history press cannot later open its reuse action.
- The callback inventory is explicit, so adding another gesture timer requires wiring it into the cancellation constructor and its unit test.
- G22 remains `in_progress`; full conflicting-pair coverage and H-13 device/accessibility testing remain open.

## Verification

The new `GestureCallbackCancellationTest` first failed because the cancellation inventory did not exist. After implementation, it passes alongside `testDebugUnitTest`, `:keyboard-view:lint`, root `lint`, and app debug/release assembly. `verify_project.py --skip-gradle` reports 322 tests, 490 registry rows, and zero violations; `verify_pack.py` traces all 617 IDs. No final APK was installed: MIUI had canceled both supported install routes for the preceding build (H-22), so detach/cancel interactions were verified on the host only. The root `ktlintCheck` and `detekt` tasks are not configured; connected Android tests were not rerun because the device install blocker remains open.

## Rollback

Revert CR-0008, this ADR, and associated tests together if callback cancellation breaks normal key release behavior.
