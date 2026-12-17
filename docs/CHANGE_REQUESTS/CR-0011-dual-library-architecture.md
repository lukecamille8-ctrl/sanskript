# CR-0011 — Dual universal library (Characters & Symbols + Visuals & Expressions)

**Type:** ADD + MODIFY · **Status:** In progress (P0 slice) · **Date:** 2026-12-16
**Owner request:** Implement `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Revision 5): the far-left bottom-row Symbols key opens **Characters & Symbols**; the smiley/Emoji key opens **Visuals & Expressions**; one shared, stable-height `UniversalLibraryPanel` inside the IME surface with a two-tab switcher; catalogues generated from official pinned Unicode 18.0.0 / Unicode Emoji 18.0 / CLDR 49 data; offline-first search; tap-to-insert exact text; recents/favorites; Unicode-safe handling.

## Five-line implementation plan
1. Gate 0: read the doc pack + codebase; record contradictions in `DOCUMENTATION_CONFLICTS.md` (done — items 3–7).
2. Update contract docs (this CR, ADR-0010, docs/02 registry, docs/24 schema + `LIBRARY_DATA_SCHEMA.md`, `CHARACTER_DATA_SOURCES.md`, `LIBRARY_TEST_PLAN.md`, `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md`) before code.
3. Build `tools/unicode_import/` (Python 3, stdlib only): download pinned Unicode 18.0.0 UCD files + Unicode Emoji 18.0 files + CLDR 49 English annotations, verify SHA-256, generate `symbols/src/main/assets/library/characters.db` (SQLite + FTS5 read-only) and `unicode_coverage_manifest.json` / `emoji_coverage_manifest.json`.
4. Implement `:symbols` (models, `LibraryRepository`, FTS search, recents/favorites store) and the panel UI + state reducer in `:keyboard-view`, wired into `KeyboardView` draw/touch following the CR-0005 calculator panel pattern; R8 index 0 → Characters tab, index 2 → Visuals tab; stable keyboard height; back hierarchy integration.
5. Unit-test data reconciliation (manifest vs source counts), search behavior, insertion payload exactness, favorites/recents persistence; run `verify_project.py --skip-gradle`, `verify_pack.py`, module lint, `:app:assembleDebug`; update registry/PROGRESS/CHANGELOG honestly.

## Summary / why
The registry's SY rows describe a single merged Hub (Emoji/Kaomoji/Math/Currency/Punctuation/Other tabs) which the master spec explicitly forbids ("Do not swap these functions, merge them into one ambiguous picker"). This CR adopts the two-library architecture, unblocks the official-data portion of SY01/SY02 from H-14 (Unicode, Inc. data is freely redistributable under the Unicode License; H-14 covers third-party kaomoji datasets), and defers only what the human blockers actually block: kaomoji dataset ingestion (SY03), sticker/GIF providers (SY08/SY11, H-8).

## Scope of this slice (P0 per master spec §13)
- Two launch buttons routed to the correct tabs; shared panel shell; stable height (no host-composer jump).
- Pinned data import: `UnicodeData.txt`, `Blocks.txt`, `Scripts.txt`, `NameAliases.txt`, `DerivedAge.txt`, `EastAsianWidth.txt` (UCD 18.0.0); `emoji-test.txt`, `emoji-sequences.txt`, `emoji-zwj-sequences.txt`, `ucd/emoji/emoji-data.txt` (Unicode Emoji 18.0); CLDR 49 English annotations for emoji.
- Character catalogue: all assigned, safe characters, subcategories derived from General_Category/Script/Block; advanced/invisible characters gated (not insertable on casual tap).
- Emoji catalogue: RGI fully-qualified emoji + sequences, CLDR short names, groups/subgroups, skin-tone variants on long-press (SY04), keycaps/flags/ZWJ from official files.
- Offline FTS search (glyph, name, alias, U+ code point, keywords) in both libraries; no cross-library result mixing.
- Tap inserts exact text via `InputTarget.sendText`; long-press detail (name, code point, copy); recents/favorites persisted with stable IDs; clearing recents never touches favorites.
- Kaomoji/text-emoticon/ASCII-art catalogues, sticker/GIF/media, onboarding tour, contextual long-press variant popups (Rev 4), density settings, CLDR non-English locales: **later slices, tracked below** — not claimed as working.

## Registry IDs affected
- **SY01** — unblocked for two-library shell + official-data catalogue (H-14 note added); status → `in_progress`.
- **SY02, SY04, SY05, SY06, SY07** — this slice implements their P0 core; status → `in_progress` (→ `implemented`/`tested` per verification results).
- **SY03, SY08, SY09, SY10, SY11** — unchanged, blocked/not started (H-14/H-8).
- **K05** — note updated: index 0/2 destinations wired; row remains `in_progress` until Sparkle/AI (index 4) route ships.
- **L04** — amended text: "smiley key opens Visuals & Expressions tab of the shared UniversalLibraryPanel".

## Docs to update
`DOCUMENTATION_CONFLICTS.md`, `docs/02_FEATURE_REGISTRY.md`, `docs/24_DATA_SCHEMAS.md` (pointer to LIBRARY_DATA_SCHEMA.md), `docs/01_PRODUCT_SPEC.md` §4.10, `docs/05_MODULE_SPECS.md` §SY, `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` §12 (Symbol Hub → UniversalLibraryPanel contract), `docs/09_DECISIONS_AND_ERRATA.md`, `PROJECT_DOCUMENTATION_INDEX.md`, `PROJECT_REQUIREMENTS_REGISTER.md`, `PROGRESS.md`, `docs/CHANGELOG.md`, `HUMAN_BLOCKERS.md` (H-14 note); add `ADR-0010`, `CHARACTER_DATA_SOURCES.md`, `LIBRARY_DATA_SCHEMA.md`, `LIBRARY_TEST_PLAN.md`, `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md`, `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`.
