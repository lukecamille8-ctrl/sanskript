# Dual Library Usability Test Plan (Revision 6 Deliverable)

**Status:** Plan defined; human study sessions and on-device runs pending (`H-13` / `H-22`).

## 1. Participant profiles
- First-time users unfamiliar with Sanskript's dual library.
- Frequent symbol users (writers, students, developers, mathematicians, multilingual typists).
- Assistive-technology users (TalkBack, Switch Access, Voice Access).
- Low-vision / large-text users (`fontScale` 1.3–2.0) and one-handed phone users.

## 2. Core task scenarios (no coaching)
1. **Separate launch points:** Identify which bottom-row icon opens Symbols vs. Emoji without mistaking them.
2. **Find & insert em dash:** Open `Characters & Symbols`, search `em dash` (or browse Punctuation), insert `—`, confirm panel stays open.
3. **Distinguish minus vs hyphen:** Locate mathematical minus (`U+2212`) via search/details and note it is distinct from hyphen.
4. **Code-point search:** Search `U+03A9` or `0x03A9` and insert `Ω`.
5. **Currency / Greek browse:** Navigate category chips to find a currency symbol and a Greek letter.
6. **Upward popup safety:** Long-press a letter or number on the top row and verify alternatives appear upward without finger occlusion.
7. **Favorites & recents:** Long-press an item, tap `Favorite`, switch to `Favorites`, confirm persistence.
8. **Empty search recovery:** Enter a nonsense query and recover using the scoped empty-state guidance.
9. **Emoji browse & insert:** Open `Visuals & Expressions`, search `thumbs`, insert an emoji, confirm `Recent` updates.
10. **Two-column Clipboard:** Copy 4+ multi-line snippets, open Clipboard, verify 2 columns, max 2 title lines, max 4 body lines, pin/delete, tap-to-paste + Undo.
11. **Backspace Mini Editing Center:** Verify all 12 scenarios from the Backspace spec (tap, hold accelerate, release stop, selection tap/hold once, hold+swipe-up menu without unintended delete, Undo/Redo, 10-char hold single Undo, complex emoji, external cursor invalidation, field switch).
12. **Return to typing:** Press Back through overlays (`detail → search → panel → hide`) without losing cursor position.

## 3. Metrics (local, privacy-respecting, never logging typed text)
- Median time to locate & insert common symbols/emoji.
- Search success rate vs. no-result rate.
- Wrong-character / accidental insertion rate.
- Backspace editing-menu open accuracy vs. accidental repeat.
- Clipboard pin/paste completion accuracy on 2-column cards.
- Accessibility task completion rate, crash/ANR rate, and rendering-failure rate.
