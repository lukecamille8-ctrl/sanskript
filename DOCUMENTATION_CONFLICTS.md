# Documentation Conflicts & Audit Ledger

**Audit Date:** 2026-12-16  
**Compliance Target:** Gate 0 of `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md`

## Summary
A comprehensive audit of all 66 project Markdown files and the codebase was performed. The keyboard geometry, key positions, icon system, and theme contracts are compatible with `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md`. **However, the deep-dive audit of `docs/01_PRODUCT_SPEC.md` §4.10, `docs/02_FEATURE_REGISTRY.md` (SY01, L04, K05), and `docs/05_MODULE_SPECS.md` (§SY) found genuine contradictions with the master spec's two-library architecture.** They are recorded below and resolved through `docs/CHANGE_REQUESTS/CR-0011-dual-library-architecture.md` and `docs/DECISIONS/ADR-0010-dual-library-architecture.md` per `docs/22_CHANGE_MANAGEMENT_AND_PROMPTS.md`. Where the master spec is more specific (and per owner directive to implement the master spec), the master spec wins; the superseded older text is marked for amendment rather than silently ignored.

## Genuine Contradictions (master spec vs existing contract docs)

3. **Single merged Symbol Hub vs two primary libraries (CONTRADICTS master spec §0)**:
   - *docs/02 SY01*: "Hub: full-screen, tabs (Favorites/Recent/Search; Emoji/Kaomoji/Math/Currency/Punctuation/Other), ⌨ back".
   - *docs/05 §SY*: "Two entry points, never merged: 123 layer (typing, ~20 symbols) vs ☺ Hub (browse/search all)" with "bottom tabs `Emoji | Kaomoji | Math | Currency | Punctuation | Other`".
   - *Master spec §0*: "exactly two primary user-facing categories: 1. CHARACTERS & SYMBOLS … 2. VISUALS & EXPRESSIONS … Do not swap these functions, merge them into one ambiguous picker".
   - *Resolution*: CR-0011/ADR-0010. The merged Hub tab list is superseded by a two-tab `UniversalLibraryPanel` (Characters & Symbols | Visuals & Expressions). `docs/01` §4.10, `docs/02` SY01 and `docs/05` §SY are amended to reference the two-library architecture. The "two entry points never merged" language in docs/05 §SY is reinterpreted: the two library keys are the permanent entry points; the 123 layer remains a typing layer and is not a library.

4. **Kaomojis / text emoticons assigned to the Symbols library (CONTRADICTS master spec §0/§4)**:
   - *docs/01 §4.10*: the Symbol Library key "opens the complete Symbols and Characters library defined in the SY module: math, Greek, currency, punctuation, fractions, superscripts/subscripts, arrows, Unicode symbols, kaomojis, text emoticons, decorative characters…".
   - *Master spec §0*: kaomojis and text emoticons belong to **VISUALS & EXPRESSIONS** ("visual or expressive content: emoji, emoji sequences, kaomojis, text emoticons, stickers…").
   - *Resolution*: Kaomoji/emoticon catalogues (SY03, SY09 kaomoji parts) move under the Visuals & Expressions tab of the shared panel. ASCII/Unicode text art likewise (master spec §33.1).

5. **Full-screen Hub presentation vs in-IME surface (CONTRADICTS master spec §2.1)**:
   - *docs/05 §SY*: "UI: full-screen replacing keyboard".
   - *Master spec §2.1*: "The library should open **inside the keyboard/IME surface** rather than launching an unrelated full-screen activity that loses the active text field."
   - *Resolution*: The library panel replaces the keyboard rows inside the IME input view (same pattern as the CR-0005 calculator panel), preserving the active input connection and stable outer height. "Full-screen" is satisfied only insofar as the panel occupies the keyboard surface area; no separate Activity is used.

6. **Smiley key bound to the merged Hub (PARTIAL CONTRADICTION, master spec §0.1/§12)**:
   - *docs/02 L04*: "☺ Symbol Hub entry key (separate system from 123)".
   - *Master spec §12*: "Keep the smiley/Emoji key; it opens `Visuals & Expressions`."
   - *Resolution*: Bottom-row index 2 opens the shared library panel on the Visuals & Expressions tab. L04 is amended accordingly.

7. **Registry stage mismatch (NO CONFLICT, recorded for the ledger)**:
   - SY01–SY11 are registered at Stage 6 ("Hubs & creative") and SY01 is marked `blocked` by H-14 (human license/source review of kaomoji datasets).
   - *Master spec §13*: P0 requires the two launch buttons, shared shell, UCD pipeline, character/emoji catalogue, offline search, insertion, recents/favorites.
   - *Resolution*: Per AGENTS.md §4 (human-blocker protocol), everything not blocked proceeds now: the UCD/emoji pipeline uses only official, freely redistributable Unicode, Inc. data (Unicode License; see `CHARACTER_DATA_SOURCES.md`), which does **not** require H-14 (H-14 covers third-party kaomoji datasets FontVibe/kaomoji-collection and other licensed content). SY01 is unblocked for the two-library shell + official-data catalogue; the kaomoji dataset ingestion (SY03) remains blocked by H-14 until the owner approves sources. This split is recorded in the registry update and `HUMAN_BLOCKERS.md` H-14 note.

## Identified Implementation Gaps & Clarifications

1. **Bottom Row Launcher Routing (R8 Index 0 & 2)**:
   - *Spec Requirement*: Far-left bottom-row key (index 0) launches `Characters & Symbols`; smiley key (index 2) launches `Visuals & Expressions`.
   - *Current Codebase Status*: Rendered with reference-parity icons in `KeyboardView.kt`, but tap dispatch for index 0 and 2 was previously unhandled.
   - *Resolution*: Wire index 0 to open `Characters & Symbols` and index 2 to open `Visuals & Expressions` inside a shared, stable-height `UniversalLibraryPanel`.

2. **Data Pipeline & Module Scope**:
   - *Spec Requirement*: Offline, data-driven Unicode and Emoji repertoire with CLDR annotations, kaomojis, text emoticons, recents, favorites, and search.
   - *Current Codebase Status*: `:symbols` module exists as an Android library stub with `build.gradle.kts`.
   - *Resolution*: Implement canonical data models, dataset providers, search indexers, and UI components in `:symbols` and `:keyboard-view` cleanly according to `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md`.
