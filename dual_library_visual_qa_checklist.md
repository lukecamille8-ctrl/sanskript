# Dual Library Visual QA Checklist (Revision 6 Deliverable)

**Status:** Host verification complete once Gradle green; **on-device screenshot captures are pending `H-13` / `H-22`**.

## 1. Mandatory screenshot set (spec §82.1)
1. [ ] Characters & Symbols first-open welcome (pending onboarding slice)
2. [ ] Characters & Symbols landing view (verify `Punctuation` chip active when no recents — D-65 fix)
3. [ ] Character category grid (verify flat cells, optical centering, no heavy card borders)
4. [ ] Search results for `em dash` or `infinity`
5. [ ] Long-press variant popup positioned upward above key/finger (and readable `onAccent` selection on Paper)
6. [ ] Character detail sheet (`48dp` tall Insert / Copy / Favorite buttons)
7. [ ] Multi-character sequence tray (pending slice)
8. [ ] Visuals & Expressions first-open welcome (pending onboarding slice)
9. [ ] Emoji landing and category grid (verify separate smiley icon from Symbols icon on R8)
10. [ ] Skin-tone/variant picker (pending `SY04` slice)
11. [ ] Kaomoji list/grid (blocked `H-14`)
12. [ ] Sticker browse/pack detail (blocked `H-8`)
13. [ ] GIF search/preview (blocked `H-8`)
14. [ ] Empty results (both Characters & Visuals scoped copy)
15. [ ] Offline / provider failure (blocked `H-8`)
16. [ ] Dark Mode (`Graphite`)
17. [ ] Large text / accessibility mode (`fontScale` 1.3 and 2.0)
18. [ ] RTL layout
19. [ ] Landscape / narrow-height layout

## 2. Two-column Clipboard visual checks (owner request)
- [ ] Clipboard panel renders exactly **2 equal columns** with clean outer padding and center gap.
- [ ] Card titles wrap cleanly to **max 2 lines** (ellipsis on overflow, pin icon aligned when pinned).
- [ ] Card bodies wrap cleanly to **max 4 lines** (ellipsis on overflow).
- [ ] Bottom bar shows compact pluralized metadata on left and `Pin` / `Delete` icons on right without clipping or overlapping text.
- [ ] Scrolling odd card counts stops cleanly at the last row with no ghost slot hit.

## 3. Backspace Mini Editing Center visual checks
- [ ] Swipe up shows floating **Undo / Redo / Delete word** menu above Backspace with icons + labels.
- [ ] Unavailable Undo/Redo chips show at `38%` opacity and ignore taps.
- [ ] Toolbar Menu and Mic icons read larger than passive icons; toolbar AI icon displays its subtle accent halo; Symbols and Emoji bottom-row icons are unmistakably distinct.

## 4. Visual critique gates (spec §82.2)
- Primary task obvious within 1 second; current library and category unambiguous.
- Header and search remain pinned while content scrolls; zero layout jump.
- Active state never relies on color alone; contrast `>= 4.5:1`.
- No prototype smell (`docs/20_PLAY_STORE_AND_POLISH.md` §3).
