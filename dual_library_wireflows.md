# Dual Library Wireflows (Revision 6 Deliverable)

**Scope:** Navigation, browsing, search, detail, insertion, and back-stack flows for `Characters & Symbols` and `Visuals & Expressions`.

## 1. Entry & tab switching
```text
Keyboard (R8)
 ├─ Tap Symbols icon (idx 0, KeyGlyph.SYMBOL_LIBRARY) ─► UniversalLibraryPanel (tab = CHARACTERS)
 └─ Tap Emoji icon (idx 2, KeyGlyph.EMOJI) ────────────► UniversalLibraryPanel (tab = VISUALS)
```
- The panel replaces the keyboard rows inside the same `KeyboardView`; outer IME height and host `InputConnection` remain unchanged.
- Mutual exclusion: opening the library closes Calculator or Clipboard if open; opening Calculator or Clipboard closes the library.
- Switching tabs inside the header (`Characters & Symbols` ⇄ `Visuals & Expressions`) preserves each tab's session (`query`, `categoryId`, `scrollPx`). Tapping the already-selected tab is a no-op.
- Long-press on R8 index `0` continues to invoke the system IME picker (`resolveBottomRowLongPressAction`).

## 2. Landing & category flow
- On open with `categoryId == null`:
  - If the active tab has recents, display recents and highlight the `Recent` chip.
  - If no recents exist: `CHARACTERS` displays `punctuation` and highlights the `Punctuation` chip (D-65 fix); `VISUALS` displays all non-component RGI emoji.
- Tapping a chip switches `categoryId`, bumps `searchGeneration`, cancels any pending search debounce, and loads the first page off the main thread.
- Horizontal drag on the chip rail scrolls categories; vertical drag on the grid scrolls results and triggers paging (`loadMoreIfNeeded`).

## 3. Search flow
1. Tap the scoped search pill (`Search chars` / `Search emoji`) → `searchMode = true`.
2. Inline compact QWERTY search keyboard slides into the bottom band (`LibraryPanelLayout.regions`); header stays pinned at top.
3. Each character updates `query`, bumps `searchGeneration`, and schedules a 150 ms debounced local FTS4 query (exact pasted glyph and `U+XXXX`/hex code points ranked first for Characters).
4. Stale responses whose generation differs from `state.searchGeneration` are discarded.
5. `Done` dismisses the search keyboard while keeping the query and matching results visible.

## 4. Insertion & detail flow
- **Tap cell:** commits `item.payload` verbatim through `InputTarget.sendText`, records it in `EditingHistoryTracker` (for Undo), records it in `UserLibraryStore` recents on success only, confirms with pressed-state + light haptic only (no pill, Rev 6 §69.5), and keeps the panel open for consecutive insertions.
- **Detail-sheet `Insert` button:** performs the same commit, then shows a quiet, non-blocking `"Inserted"` pill (`1200ms`) anchored to the detail sheet (free band between the code-point line and the action buttons); the grid and keyboard controls are never obscured.
- **Long-press cell:** opens the bottom detail sheet (`DETAIL_HEIGHT = 148dp`) with preview glyph, name, code point(s), and three `48dp`-tall action buttons: `Insert`, `Copy`, `Favorite`/`Unfavorite`.
- **Tap outside detail sheet:** dismisses the detail sheet without inserting or losing scroll position.

## 5. Back / dismissal hierarchy (`K07`, `SanskriptIME.backPressHierarchy`)
```text
Back key / close
 ├─ 1. Backspace editing menu open ──► dismiss menu
 ├─ 2. Clipboard search / panel open ─► exit search → close panel
 ├─ 3. Library detail sheet open ─────► close detail sheet
 ├─ 4. Library search mode active ────► dismiss search keyboard (keep results)
 ├─ 5. Library panel open ────────────► close panel (restore keyboard rows)
 └─ 6. Otherwise ─────────────────────► requestHideSelf(0)
```
Back/close never inserts or deletes text.
