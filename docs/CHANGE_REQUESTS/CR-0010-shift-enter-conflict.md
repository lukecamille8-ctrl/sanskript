# CR-0010 — Test Shift and Enter arbitration

**Type:** FIX
**Summary / why:** The Enter dispatcher has separate command-mode, one-shot, caps-lock, and ordinary behavior, but that conflict contract is embedded inside `KeyboardView` and lacks focused regression coverage. Make the decision independently testable and pin each mode's action/state outcome.
**Registry IDs affected:** G22, G07
**Docs to update:** `docs/12_GESTURE_AND_INTERACTION_TABLES.md`, `docs/15_ACCEPTANCE_CRITERIA.md`, `docs/02_FEATURE_REGISTRY.md`, `docs/CHANGELOG.md`, `PROGRESS.md`, add ADR-0009.
**Modules/files touched:** `:keyboard-view` Shift-aware Enter dispatch and unit tests.
**Feature flag:** Existing Enter and Shift behavior; no new persisted setting or flag.
**Data & migration:** None.
**Privacy impact / permissions / Play policy:** None.
**Conflicts with Arbiter/gestures/other features:** Shift state must not make Enter submit unexpectedly or double-fire; command mode exits, one-shot is consumed, and caps lock persists.
**Acceptance criteria:** (1) OFF uses the configured Enter action once. (2) COMMAND_MODE exits and uses the configured action once. (3) ONE_SHOT uses plain newline and transitions to OFF. (4) CAPS_LOCK uses plain newline and remains locked. (5) Normal Enter remains context-aware when Shift is off.
**Test plan + regression risk:** Add failing mode-by-mode tests before extracting the decision from `KeyboardView`, then run keyboard-view/root tests, lint, app builds, and registry verification. Risk is applying Shift state twice or consuming caps lock; tests assert both dispatched action and resulting mode.
**Effort/risk, rollback plan:** Small Stage 4 regression hardening. Revert the resolver and test/contract changes together if device Enter behavior differs from D-53.
**Owner approval:** ☒ Explicitly requested by owner in the current task.
