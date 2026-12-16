# CR-0007 — Gesture slop arbitration

**Type:** FIX
**Summary / why:** Align the Stage 4 Gesture Arbiter and live keyboard touch routing with the existing 8dp tap-versus-move contract. A 48dp cancellation threshold currently allows a long-press timer to remain active after the pointer has already moved far enough to become a swipe, and the arbiter can later flip a held gesture into a swipe.

**Registry IDs affected:** G22
**Docs to update:** `docs/12_GESTURE_AND_INTERACTION_TABLES.md`, `docs/15_ACCEPTANCE_CRITERIA.md`, `docs/02_FEATURE_REGISTRY.md`, `docs/CHANGELOG.md`, `PROGRESS.md`, add ADR-0006.
**Modules/files touched:** `:keyboard-view` gesture arbiter, keyboard touch routing, and unit tests.
**Feature flag:** Existing default gesture behavior; no new persisted setting or flag. The 8dp default remains sourced from `docs/12` and is expressed in dp at runtime.
**Data & migration:** None.
**Privacy impact / permissions / Play policy:** None; no touch text or coordinates are logged or persisted.
**Conflicts with Arbiter/gestures/other features:** Resolve the long-press-versus-movement conflict. Preserve popup drag selection and Enter's independent 48dp swipe threshold. `ACTION_CANCEL` must reset arbiter state without dispatching a key.
**Acceptance criteria:** (1) A pointer moving more than 8dp before the long-press timeout cancels pending key and IME-picker long presses. (2) A gesture that crossed slop cannot later become a hold or dispatch the original key/suggestion as a tap on release. (3) A stationary hold remains a hold; popup selection may continue after the hold. (4) `ACTION_CANCEL` resets to idle and the next touch is independent. (5) Existing Enter swipe and popup selection paths remain intact; Enter swipe effects commit on release and cancel without side effects. (6) Two simultaneous key pointers resolve independently, including when either pointer lifts first.
**Test plan + regression risk:** Add failing touch-script tests first for 8dp movement, forward-only hold classification, cancellation, tap suppression, and independent two-thumb taps; then run `:keyboard-view:testDebugUnitTest`, module lint, pack verification, and app builds. Risk is accidental suppression of a tap on minor finger drift; the threshold follows the existing 8dp contract, while special gesture paths retain ownership.
**Effort/risk, rollback plan:** Small, localized Stage 4 correction. Revert the code and contract/acceptance evidence together if keyboard touch regressions appear.
**Owner approval:** ☒ Explicitly requested by owner in the current task.
