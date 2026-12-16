# CR-0008 — Cancel gesture callbacks on cancellation and detach

**Type:** FIX
**Summary / why:** `onDetachedFromWindow()` omits the Backspace repeat callback and calculator history long-press callback. The calculator `ACTION_CANCEL` path clears the pressed target but leaves the delayed callback queued. Cancel all scheduled gesture work before the touch owner goes away.
**Registry IDs affected:** G22
**Docs to update:** `docs/12_GESTURE_AND_INTERACTION_TABLES.md`, `docs/15_ACCEPTANCE_CRITERIA.md`, `docs/02_FEATURE_REGISTRY.md`, `docs/CHANGELOG.md`, `PROGRESS.md`, add ADR-0007.
**Modules/files touched:** `:keyboard-view` callback cancellation, calculator cancellation routing, and unit tests.
**Feature flag:** Existing gesture defaults; no new persisted setting or flag.
**Data & migration:** None.
**Privacy impact / permissions / Play policy:** None; no touch text or coordinates are logged or persisted.
**Conflicts with Arbiter/gestures/other features:** Window detach and `ACTION_CANCEL` must cancel repeats and delayed actions before any later callback can affect text, cursor, popup, calculator history, or keyboard visibility.
**Acceptance criteria:** (1) Canceling or detaching a held Backspace removes its repeat callback before another deletion can run. (2) Canceling or detaching during a calculator history long-press removes the pending action and resets calculator gesture state. (3) Detach also clears popup/menu and pointer state. (4) A fresh touch after cancellation starts independently. (5) Cancellation never synthesizes a key or Enter action.
**Test plan + regression risk:** Add a failing unit test for the central scheduled-callback cancellation list, then wire the same cancellation path into system cancel and window detach. Run keyboard-view unit tests/lint, app debug/release builds, project and pack verifiers. Risk is leaving a gesture callback outside the cancellation inventory; use a constructor that requires each callback role explicitly.
**Effort/risk, rollback plan:** Small Stage 4 lifecycle fix. Revert code and contract/acceptance evidence together if callback removal affects normal releases.
**Owner approval:** ☒ Explicitly requested by owner in the current task.
