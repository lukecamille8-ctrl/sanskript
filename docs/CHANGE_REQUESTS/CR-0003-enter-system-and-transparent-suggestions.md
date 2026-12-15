# CR-0003 — Context-aware Enter key system + backgroundless suggestion strip

**Type:** DESIGN (R3 strip visual) + ADD/MODIFY (Enter behavior) · **Status:** Implemented (Stage 4 slice) · **Date:** 2026-02-14
**Owner request (this session):** "Remove the word suggestions white background. It should have no background." + the advanced Enter/Return key system brief (context-aware actions, long-press menu, Shift+Enter, customization hooks).

## Summary / why
1. The suggestion strip (R3) drew a row wash (`suggestionBackground`) plus one white (`keyBackground`) pill per candidate. The owner wants the words floating directly on the keyboard canvas: **no row background, no pill**. Hairline separators (`docs/18 §1`) remain the R1/R2/R3 boundary spec.
2. The Enter key was a fixed visual return mark with a minimal action path (`sendDefaultEditorAction(true)` when `imeOptions` carried an action, else `\n`). It did not follow the IME action visually, had no long-press menu, no Shift+Enter, and no swipes. `G07` (Stage 4) specifies the full behavior.

## Registry IDs affected
- **G07** — Enter: imeOptions action, long-press menu, swipe up newline, swipe down hide → `implemented` (this CR).
- **K05 / TB01** — unchanged visuals (Enter stays 1.9 key units, coral `danger` fill, white mark at 0.92× function box); mark glyph now follows the action.
- **UI03** (popups) — Enter menu popup shipped; golden screenshots still pending (device checks blocked on H-13).
- **XW01 / XS01** — NOT changed: Send-with-reaction and Pre-send check stay specified for their own stages (`docs/11 §7`, `enter.preSendCheck` default off); the Stage-4 menu is the owner-brief's context-valid subset.
- **K01/UI01** — R3 height (40dp) unchanged; only its paint removed.

## Docs to update
`docs/18` §6 (strip = no background), §8 (Enter menu contents note) · `docs/01` §4.5 (Shift+Enter) · `docs/12` §2 (Enter chord cell), §9 (shift edge case) · `docs/15` (G07 acceptance) · `docs/09` (errata: stale "no accent fill" text in `docs/01` §6 and `docs/15` TB01 — already superseded by D-50/CR-0002) · `docs/02` (ledger) · ADR-0002 · `PROGRESS.md` · `CHANGELOG.md`.

## Modules / files touched
- `:ime` — `EnterAction.kt` (new: `EnterAction` + `EnterActionResolver`), `InputTarget.kt` (`performEnter`, `editorActionId()`).
- `:keyboard-view` — `KeyGlyphPainter.kt` (SEND/SEARCH/CHECK/ARROW_FORWARD/KEYBOARD_HIDE marks + `enterGlyphFor`), `EnterMenu.kt` (new: `EnterMenuItem`, `EnterMenuBuilder`, `EnterSwipe`, `EnterSwipeResolver`), `KeyboardView.kt` (action push, action-aware mark, Shift+Enter, swipes, vertical Enter menu, transparent suggestion row).
- `:app` — `SanskriptIME.kt` (`onStartInput`/`onStartInputView` push resolved action; `onDismissKeyboard`).

## Feature flag
Stage-4 code path; no flag (matches `G07` schedule). Settings `enter.map` / `enter.preSendCheck` / `enter.reactionEmojis` remain Stage 7 (`docs/13 §D`).

## Data & migration
None. No new storage.

## Privacy impact / permissions / Play policy
None. Enter actions execute only on explicit taps (never auto-send, `docs/01 §0.1(8)`); no logging (keystrokes are never logged).

## Conflicts with Arbiter/gestures
- `docs/12 §2` Enter chord "—" changed to "Shift = newline" (one-shot/caps; see ADR-0002). Command-mode edge case (`12 §9`) preserved: Command mode exits cleanly, Enter behaves normally.
- Generic 48dp move-cancel threshold coexists with the 48dp swipe threshold: the swipe check runs first and consumes the gesture, so a completed swipe can't be downgraded to a cancel, and a cancel can't double-fire a tap.

## Acceptance criteria (Given/When/Then)
- Given a multiline field, when Enter is tapped, then `"\n"` is committed (consecutive newlines included) even when the field advertises `IME_ACTION_SEND`.
- Given `IME_FLAG_NO_ENTER_ACTION`, when Enter is tapped, then a newline is inserted.
- Given SEND/SEARCH/DONE/NEXT/GO/PREVIOUS on a single-line field, when Enter is tapped, then exactly one `performEditorAction(action)` fires after `finishComposingText()`; the key's mark matches (`docs/11 §4`).
- Given no usable action (NONE/UNSPECIFIED), when Enter is tapped, then a real `KEYCODE_ENTER` down/up pair is sent (host decides).
- Given a long-press (300ms default), when the menu shows, then it lists only context-valid actions vertically (48dp rows) above the key; slide-select highlights with a tick haptic; release commits once; release with no selection cancels.
- Given Shift one-shot or caps lock armed, when Enter is tapped, then a newline is inserted without submitting; the one-shot is consumed; caps lock persists.
- Given Command mode armed, when Enter is tapped, then Command mode exits cleanly and Enter behaves normally.
- Given a vertical drag ≥48dp on Enter, when released, then swipe up = newline, swipe down = keyboard hidden; the tap never double-fires.

## Test plan + regression risk
`EnterActionResolverTest` (7 cases), `EnterMenuTest` (8 cases), `EnterGlyphMappingTest` (2 cases) all green; full `testDebugUnitTest` green. Regression risk: bottom-row touch flow — existing `BottomRowGlyphTest`, `BottomRowLongPressActionTest`, `GestureArbiterTest` still pass. Device checks (emulator matrix) remain pending H-13.

## Effort / risk / rollback
Small, contained. Rollback: revert the Enter dispatch block and `drawSuggestionRow` (both isolated).
