# CR-0013 — Bug Fixes, 2-Column Clipboard & Dual-Library Revision 6 Alignment

**Type:** FIX + MODIFY · **Status:** Implemented (host-verified; device pending `H-13`/`H-22`) · **Date:** 2026-12-17  
**Registry IDs:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `SY01`, `L04`, `K05`  
**Owner requests:**
- Fix all build/lint/logic errors, reconcile docs, sync/merge/commit/push.
- Fulfill `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` Revision 6 (§65–§84) deliverables and immediate code polish.
- **2-column Clipboard** with **title max 2 lines** and **body max 4 lines**.
- **Separate icons invariant:** Symbols (`KeyGlyph.SYMBOL_LIBRARY`) and Emoji (`KeyGlyph.EMOJI`) remain two distinct icons and never share an icon.

## Changes
1. **Error fixes:**
   - `LongPressPopup.kt`: API-29 guard on `setIsLaidOutInScreen(true)` (fixed `[NewApi]` lint error & API 24–28 `NoSuchMethodError`; pre-Q relies on `isClippingEnabled = false` without hidden/deprecated APIs). Selected item text uses `tokens.colors.onAccent` (Paper contrast fix).
   - `KeyboardView.kt`: stopped `gestureArbiter.movedBeyondSlop` from prematurely cancelling `backspaceHoldTimer`/`backspaceRepeatRunnable` during gradual upward Backspace drift (8–48dp); removes `backspaceHoldTimer` cleanly when transitioning to `CONSUMED` or `MENU_OPEN`.
   - `KeyboardView.kt`: fixed `EnterSwipe.NEWLINE` to record `"\n"` in `EditingHistoryTracker`.
   - `SanskriptIME.kt`: overrode `onUpdateSelection` to call `rendererKeyboardView?.onExternalCursorMove()`, and replaced clipboard store exception logs with content-free logs (fixed `NoContentInLogs` ER03 lint errors).
   - `MainActivity.kt` + `app/strings.xml`: replaced deprecated `primary_text_light` color with theme-resolved `?android:attr/textColorPrimary`, and replaced `%1$d clips` with `<plurals>` (`feature_clipboard_detail_count`).
   - `KeyboardView.kt`: tapping a disabled chip inside the Backspace Editing Menu no longer dismisses the menu prematurely.
   - `InputTarget.kt`: increased `GRAPHEME_SCAN_LENGTH` to `64`.
   - `keyboard-view/strings.xml` + `KeyboardView.kt`: replaced `clipboard_meta_format` raw `%d chars · %d words` with proper `<plurals>` (fixed `[PluralsCandidate]` lint warning).
   - `KeyboardView.kt`: fixed stale `*0.88` comment and `ToolbarIconPainter.kt` AI-halo comment.
   - `KeyboardView.kt`: fixed pixel-vs-dp mismatch when passing `clipboardScrollPx` into `ClipboardPanelLayout`.
2. **2-column Clipboard (`ClipboardPanelLayout.kt`, `KeyboardView.kt`):**
   - `COLUMN_COUNT = 2`, `COLUMN_GAP = 8dp`, `TITLE_MAX_LINES = 2`, `BODY_MAX_LINES = 4`, `CARD_HEIGHT = 152dp`, bottom action bar with pluralized metadata + Pin/Delete (`40dp` touch zones).
   - Added pure-Kotlin `ClipboardPanelLayout.wrapText`/`fitText` so both multi-word text and long unbroken tokens (URLs/code) wrap across lines cleanly and reserve pin-glyph width on title line 1.
3. **Revision 6 alignment (`KeyboardView.kt`, `LibraryPanelController.kt`, `LibraryPanelLayout.kt`):**
   - Fixed **D-65**: `CHARACTERS` landing highlights `Punctuation` (not `Recent`) when no recents exist.
   - Flat character grid (no heavy per-cell cards on unpressed `CHARACTERS` tiles, Rev 6 §67.3/§69.3).
   - Scoped search placeholder (`Search chars` / `Search emoji`), contextual empty-state copy, quiet transient `"Inserted"` confirmation pill (`1200ms`), localized detail buttons raised to `48dp` height (Rev 6 §74.1), and cached chip label lists per draw frame.
   - System Reduce Motion respected in `drawLongPressPopup`, `drawEnterMenu`, `drawBackspaceMenu`, and library insertion feedback (Rev 6 §74.8).
4. **Tests added:** `ClipboardPanelLayoutTest`, `BottomRowSeparateIconsTest`, `BackspaceEditingCenterScenarioTest`, `LibraryPanelLayoutTest` `>= 48dp` assertion, `ThemeContrastTest` library-panel contrast checks.
5. **Docs & §84 deliverables:** `CR-0012`, `ADR-0011`, `CR-0013`, `ADR-0012`, and the 7 Revision 6 deliverables (`dual_library_design_system.md`, `dual_library_wireflows.md`, `dual_library_ui_state_matrix.md`, `dual_library_accessibility_spec.md`, `dual_library_visual_qa_checklist.md`, `visuals_expressions_onboarding_flow.md`, `dual_library_usability_test_plan.md`); updated registry, checklist, requirements register, index, changelog, decisions log, and progress log.
