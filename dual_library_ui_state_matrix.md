# Dual Library UI State Matrix (Revision 6 Deliverable)

**Status note:** Distinguishes states currently wired in code vs. states planned for future slices (kaomoji/sticker/GIF providers, onboarding, permissions).

| State | Library / Scope | Current implementation | Copy / recovery action |
|---|---|---|---|
| Landing (returning, has recents) | Both | Wired (`LibraryPanelController.landingItems`) | Shows recents; `Recent` chip highlighted |
| Landing (new user, no recents) | Characters | Wired (D-65 fix) | Shows `punctuation` starter set; `Punctuation` chip highlighted |
| Landing (new user, no recents) | Visuals | Wired | Shows RGI emoji grid (non-component) |
| Loading | Both | Wired (`state.loading`) | `"Loading…"` centered; panel stays closable |
| Content ready | Both | Wired | Flat grid (Characters) / grid (Visuals), paged |
| Search active | Both | Wired (`state.searchMode`) | Inline search keyboard; header pinned; scoped hint (`Search chars` / `Search emoji`) |
| No results (search) | Characters | Wired | `"No matching characters. Try a name, symbol, script or code point."` |
| No results (search) | Visuals | Wired | `"No matching emoji. Try another keyword or browse categories."` |
| Empty recents (explicit chip) | Both | Wired | `"Your recently inserted items will appear here."` |
| Empty favorites | Both | Wired | `"Save characters or expressions to reach them quickly."` |
| Empty default | Both | Wired | `"Nothing here yet — pick a category above."` |
| Missing glyph | Characters | Wired (`Paint.hasGlyph` cache) | Honest `U+XXXX` code-point placeholder |
| Insertion success | Both | Wired (`drawLibraryInsertedFeedback`) | Grid tap: pressed-state + haptic only. Detail-sheet `Insert`: quiet transient `"Inserted"` pill (1200 ms) anchored to the detail sheet; panel stays open |
| Insertion failure | Both | Partial (`onInsert` returns `false`, recents NOT recorded) | Error banner/copy recovery pending |
| Detail sheet open | Both | Wired | Preview, name, code point(s), `Insert` / `Copy` / `Favorite` (`48dp` tall) |
| First-open onboarding | Both | Not started (Rev 5/6 follow-up) | Separate flows for Characters & Visuals |
| Offline / provider unavailable | Visuals media | Blocked (`H-8`, no network code yet) | Offline-only today; emoji search stays local |
| Permission not requested / denied | Visuals media import | Not started (`H-8`) | No broad storage permission requested |
| Reduced motion | Popups, menus, feedback | Wired (`isReducedMotion()`) | Scale/fade skipped; instant visibility |
| Dark mode | Tokens | Wired (`ThemeTokens()`) | Active IME currently defaults to Paper (`D-43`); theme switcher pending Stage 7 |
| RTL & large text | Layout | Partial | Needs on-device verification (`H-13`) |
| Secure field | Keyboard / Clipboard / Undo | Wired (`SanskriptIME.isSecureEditorField`) | Clipboard locked & Undo cleared/disabled in password fields |
