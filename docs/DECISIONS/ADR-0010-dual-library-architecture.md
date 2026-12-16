# ADR-0010 — Two-library architecture for the symbol/emoji destinations

**Status:** Accepted (2026-12-16) · **Change request:** CR-0011 · **Registry rows:** SY01–SY07, K05, L04 · **Spec:** `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Rev 5), docs/01 §4.10, docs/05 §SY

## Context
`docs/02` SY01 and `docs/05` §SY specified a single merged "Hub" whose tabs mix emoji with text symbols (`Emoji | Kaomoji | Math | Currency | Punctuation | Other`), opening full-screen. The owner later supplied `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Revision 5, 2026-12-16) which fixes exactly two primary libraries — **Characters & Symbols** (Unicode-driven text) and **Visuals & Expressions** (emoji, kaomojis, text emoticons, text art, stickers, GIFs) — reached from the two existing bottom-row keys, opened **inside the IME surface** with stable height, and forbids merging them into one ambiguous picker or adding a third top-level library.

## Decision
1. **Two tabs, one shared shell.** A `UniversalLibraryPanel` (state reducer + pure geometry in `:keyboard-view`, catalogue/search/repository in `:symbols`) renders inside the existing custom-canvas `KeyboardView` exactly like the CR-0005 calculator panel: `panelOpen` replaces the keyboard rows, the outer IME height does not change, the host composer does not move, and the active `InputTarget` connection is preserved. No Activity is launched.
2. **Entry routing is fixed.** Bottom-row index 0 opens the panel on *Characters & Symbols*; index 2 opens it on *Visuals & Expressions*; long-press index 0 keeps the IME picker (docs/01 §4.10). The two-tab switcher lives in the panel header so users can move between libraries without closing.
3. **Canonical data is generated, never hand-typed.** `tools/unicode_import/` downloads the pinned official files (UCD 18.0.0; Unicode Emoji 18.0; CLDR 49), verifies SHA-256 checksums recorded in `CHARACTER_DATA_SOURCES.md`, and emits a read-only SQLite + FTS5 database asset plus machine-generated coverage manifests. Runtime code never parses UCD text at startup; favourites/recents survive data upgrades via stable IDs (`U+XXXX` code points; emoji code-point sequences).
4. **Safety gates.** Surrogates, noncharacters, unassigned, control/format and bidi-isolate characters are excluded from ordinary browsing (visible only in the advanced catalogue with explicit confirmation, later slice); insertion always sends the exact stored payload through `InputTarget`; no normalization is applied to inserted text (search normalization is index-only).
5. **Superseded text is amended, not silently ignored.** The merged-Hub tab list (docs/05 §SY, docs/02 SY01) and kaomoji placement in the Symbols library (docs/01 §4.10) are superseded per `DOCUMENTATION_CONFLICTS.md` items 3–6 and amended in those docs.
6. **H-14 scope narrowed honestly.** Official Unicode/CLDR data is freely redistributable (Unicode License) and does not need H-14; kaomoji third-party datasets (SY03) and media providers (SY08/SY11) remain blocked until the owner approves sources.

## Consequences
- The library contributes no new keyboard row and no height change (master spec §12/§34); typing latency is unaffected because catalogue data is opened read-only off the hot path.
- Kaomojis, text emoticons and text art will live under *Visuals & Expressions* even though their payloads are text (master spec §33.1); cross-library search may surface them later as clearly separated sections.
- Emoji rendering uses platform fonts; missing-glyph placeholders explain rather than fake coverage (master spec §9).
- A later slice adds first-use onboarding, contextual long-press variant popups (Rev 4 §38.5), density settings and remaining master-spec deliverables; none are claimed as shipped until tested.
