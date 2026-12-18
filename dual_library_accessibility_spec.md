# Dual Library Accessibility Specification (Revision 6 Deliverable)

**Baseline:** WCAG 2.2 AA + Android accessibility guidance + `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` §74.

## 1. Touch targets & spacing
- Controls inside `UniversalLibraryPanel` detail sheet (`Insert`, `Copy`, `Favorite`/`Unfavorite`): `48dp` height (`LibraryPanelLayout.detailButtonRects`, asserted in `LibraryPanelLayoutTest`).
- Header height: `44dp` (close target `36×44dp` — note for Stage 9 polish: expand close hit zone to `>= 48dp` width when space allows).
- Grid cells: `>= 44dp` min width/height (`LibraryPanelLayout.GRID_CELL = 44f`, `GRID_GAP = 4f`), verified across 200–420dp panel widths in `LibraryPanelLayoutTest`.
- Backspace Editing Center menu rows: `48dp` height; Enter long-press menu rows: `48dp` height.

## 2. Contrast & non-color cues
- Text contrast `>= 4.5:1` for Paper and Graphite across key labels, suggestion strip directly on canvas, `spanelText` on `spanelBackground`/`spanelSurface`, `spanelSecondaryText` on `spanelBackground`/`spanelSurface`, and `onAccent` on `accent` (`ThemeContrastTest`).
- `LongPressPopup` selected item uses `tokens.colors.onAccent` (fixing the prior hard-coded `Color.WHITE` contrast issue on Paper's coral `#F3767D`).
- Active/disabled states never rely on color alone: disabled Backspace menu chips render at `38%` alpha and ignore taps; Backspace/Enter/Clipboard buttons use distinct vector iconography; Symbols and Emoji keys use two completely separate icons (`KeyGlyph.SYMBOL_LIBRARY` vs `KeyGlyph.EMOJI`).

## 3. Motion, flashing & sensory accessibility
- `KeyboardView.isReducedMotion()` checks `ValueAnimator.areAnimatorsEnabled()` (API 26+) or `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` (API 24–25).
- When active: long-press popup, Enter menu, and Backspace editing menu appear immediately without scale/fade motion; library insertion feedback pill stays solid instead of fading.
- No flashing or rapid pulsing elements exist in either library.

## 4. Accessible alternatives to gestures
- Long-press popup drag-to-select is optional for the Backspace Editing Center: releasing without hovering keeps the menu open for direct tapping on `Undo`, `Redo`, or `Delete word`.
- All library items insert on single tap; long-press opens detail sheet (accessible non-gesture detail button remains a follow-up item alongside TalkBack virtual nodes).

## 5. Pending verification (blocked on `H-13` / `H-22`)
- Custom-canvas TalkBack virtual view hierarchy (`ExploreByTouchHelper` / `AccessibilityNodeProvider`) for grid cells, chips, and clipboard cards.
- Switch Access / Voice Access / hardware keyboard traversal.
- Live tests at font scale 1.3–2.0, RTL locales (verifying code points remain LTR-isolated), API 26/31/34/latest, landscape, and tablet widths.
