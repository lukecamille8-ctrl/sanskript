# CR-0009 — Keep overlay ownership for the active pointer sequence

**Type:** FIX
**Summary / why:** Popup and Enter-menu paths reject later secondary pointer downs, but the IME-picker long-press only clears secondary pointers that already exist. A later secondary touch can still be tracked and insert text while the system picker owns the primary gesture.
**Registry IDs affected:** G22
**Docs to update:** `docs/12_GESTURE_AND_INTERACTION_TABLES.md`, `docs/15_ACCEPTANCE_CRITERIA.md`, `docs/02_FEATURE_REGISTRY.md`, `docs/CHANGELOG.md`, `PROGRESS.md`, add ADR-0008.
**Modules/files touched:** `:keyboard-view` independent pointer tracker, KeyboardView overlay routing, and unit tests.
**Feature flag:** Existing gesture defaults; no new persisted setting or flag.
**Data & migration:** None.
**Privacy impact / permissions / Play policy:** None; no touch text or coordinates are logged or persisted.
**Conflicts with Arbiter/gestures/other features:** When a popup, Enter menu, or system IME picker takes over the primary pointer, secondary taps must not insert text or change keyboard state until the owning sequence ends.
**Acceptance criteria:** (1) Opening an overlay clears any already-tracked secondary pointer. (2) Secondary pointer downs after overlay ownership begins are ignored. (3) Releasing a blocked pointer cannot dispatch a key. (4) `ACTION_CANCEL` resets ownership and the next sequence may type normally. (5) Two-thumb taps remain independent when no overlay owns the gesture.
**Test plan + regression risk:** Add failing unit cases for both an in-flight secondary pointer and a later pointer down after ownership is claimed; then add cancel/reset and ordinary two-thumb recovery coverage. Run keyboard-view/root tests, lint, app builds, and registry verifiers. Risk is leaving ownership latched after the primary sequence ends; clear it with the same reset path used at touch down and cancel.
**Effort/risk, rollback plan:** Small G22 pointer-arbitration correction. Revert this change request, ADR, and tests together if ordinary two-thumb typing is blocked after overlays close.
**Owner approval:** ☒ Explicitly requested by owner in the current task.
