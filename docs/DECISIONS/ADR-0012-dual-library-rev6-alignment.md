# ADR-0012 — Revision 6 Dual-Library Alignment & Two-Column Clipboard

**Status:** Accepted (2026-12-17) · **Change request:** CR-0013 · **Spec:** `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Rev 6)

## Decision
1. **Separate launch icons enforced by test.** R8 index `0` (`KeyGlyph.SYMBOL_LIBRARY`) opens `LibraryTab.CHARACTERS`; R8 index `2` (`KeyGlyph.EMOJI`) opens `LibraryTab.VISUALS`. They are permanently distinct icons (`BottomRowSeparateIconsTest`).
2. **Flat character grid + accurate landing state.** Unpressed `CHARACTERS` tiles render directly on `spanelBackground` (press tint on interaction only); `categoryId == null` highlights `Punctuation` when `CHARACTERS` has no recents (resolves D-65).
3. **2-column Clipboard cards with bottom action bar.** Cards lay out in 2 equal columns (`CARD_HEIGHT = 152dp`) so up to 2 title lines and 4 body lines remain legible on 360dp-wide phones without squeezing text against side buttons; metadata + Pin/Delete sit along the bottom bar.
4. **Reduced motion & 48dp detail buttons.** Honor system animator-scale settings across custom-canvas popups/menus and size library detail buttons to `48dp` tall.
5. **Honest `onUpdateSelection` integration.** Forward host selection updates directly to `EditingHistoryTracker.onExternalCursorMove(inputTarget)` so external cursor moves proactively prune unsafe history.
