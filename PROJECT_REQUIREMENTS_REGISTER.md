# Project Requirements Register

Consolidated requirements register for Sanskript™, mapping core product rules to specifications and implementation modules.

## Category 1: Typing & Input Core
- **Offline First**: Typing is strictly offline, no account required, no permission beyond IME enablement (`docs/01_PRODUCT_SPEC.md`).
- **User Text Privacy**: Keystrokes, clipboard, prompts, and audio are never logged or sent without user action (`AGENTS.md`).
- **Network Gate**: All network I/O flows through `NetworkGate`; master offline mode hard-blocks network (`docs/03_ARCHITECTURE.md`).

## Category 2: Keyboard Interaction & Gestures
- **Advanced Long-Press Number Row**: Every key in top number row (0–9) supports long-press popups for superscript, subscript, circled, full-width numbers, fractions, and math operators (`.kilo/plans/*`, `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md`).
- **Advanced Shift & Caps Lock**: Single tap (ONE_SHOT), double tap (CAPS_LOCK), single tap on caps lock (OFF), selection case transformations (UPPERCASE, lowercase, Title Case, Sentence case, Toggle Case), and auto-capitalization (`docs/12_GESTURE_AND_INTERACTION_TABLES.md`).
- **Arrow Key Long-Press Repeat**: Left, right, up, and down arrow keys repeat cursor movement when long-pressed (`docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md`).
- **Pointer State Machine**: One state machine per pointer (`DOWN -> slop/time -> TAP | LONGPRESS | SWIPE_DIR | GLIDE | TRACKPAD`) (`docs/12_GESTURE_AND_INTERACTION_TABLES.md`).

## Category 3: Visual Design & Iconography
- **Icon-First UI**: R1, R2, toolbar strips, and S-Panel action bars show icons, not words (`docs/11_ICON_CATALOG.md`).
- **Toolbar Icons (R1)**: 7 slots with sleek Material 3 vector paths tracked to row height (`docs/11_ICON_CATALOG.md`, `ToolbarIconPainter.kt`).
- **Theme Engine**: JSON themes via `ThemeEngine`, dynamic color derivation (`docs/04_DESIGN_SYSTEM.md`).
- **Haptic Feedback**: Continuous intensity slider 0–100% and duration 1–40ms (`docs/04_DESIGN_SYSTEM.md`, `docs/19_UI_SPEC_COMPANION_APP.md`).

## Category 4: Engineering Standards
- **Kotlin Only**: Strict null-safety, no `!!`, immutable state, unidirectional data flow (`AGENTS.md`).
- **Hot Input Path**: Zero allocations per frame in hot input paths (`AGENTS.md`).
- **Testing**: Comprehensive unit, instrumented, and touch-script test coverage (`AGENTS.md`, `docs/07_QA_SECURITY_PLAY.md`).

## Category 5: Dual Universal Library (CR-0011 / ADR-0010, CR-0013 / ADR-0012; master spec Rev 5 & Rev 6)
- **Exactly Two Libraries**: Characters & Symbols (Unicode-driven text catalogue) and Visuals & Expressions (emoji, later kaomoji/stickers/GIFs) — `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` §0/§3/§66, `LIBRARY_DATA_SCHEMA.md`.
- **Two Separate Launch Icons**: R8 index 0 (`KeyGlyph.SYMBOL_LIBRARY`) opens Characters & Symbols; R8 index 2 (`KeyGlyph.EMOJI`) opens Visuals & Expressions — two distinct icons that never share an icon (`BottomRowSeparateIconsTest`), shared in-IME panel, stable height, never an activity (§3/§66.1, docs/18 §12).
- **Official Versioned Data**: characters/emoji generated from pinned UCD 18.0.0 + Unicode Emoji 18.0 + CLDR 49 with SHA-256 verification and reconciliation manifests — never a hand-typed sample list (`CHARACTER_DATA_SOURCES.md`, `tools/unicode_import/sources.lock.json`).
- **No Silent Drops**: every assigned code point ships or is counted with a reason in the coverage manifest; unrenderable private-use code points are excluded, not faked (§9.4, D-63).
- **CLDR Search**: names/keywords from CLDR annotations drive offline FTS search; code-point and pasted-glyph queries supported; no cross-library mixing (§8.2/§10.2).
- **Tap-to-Insert Exactness**: insertion commits the exact payload (multi-code-point sequences intact), records recents only on success, favorites persist per tab; user text is never logged or auto-sent (§6/§7, AGENTS §2).
- **Honest Statuses**: blocked content (kaomoji H-14, providers H-8) is documented in the registry and `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md`, never mocked.

## Category 6: Backspace Mini Editing Center & Local Clipboard (CR-0012 / ADR-0011, CR-0013)
- **Backspace Three-Mode State Machine**: tap deletes once, stationary hold repeats with bounded acceleration (active selection deletes once only even when held), hold + upward swipe (`48dp`) reveals floating `Undo`, `Redo`, and `Delete word` menu without unintended deletion (`BackspaceGestureController`, `BackspaceEditingMenu`).
- **Unicode-Safe & Validated History**: grapheme-cluster-safe deletion (`GraphemeUtils`), validated 50-entry / 10-min `EditingHistoryTracker` ring buffer cleared on field switches and disabled in secure fields, proactive cursor-move pruning via `SanskriptIME.onUpdateSelection`.
- **Two-Column Local Clipboard**: `ClipboardManager` (250-item unpinned cap, pins, folders, expiry with rollback guard, SHA-256 dedup), `SensitiveContentDetector`, atomic checksummed `ClipboardStore`, `SystemClipboardBridge`, and two-column in-IME panel cards (`ClipboardPanelLayout`: `COLUMN_COUNT = 2`, `TITLE_MAX_LINES = 2`, `BODY_MAX_LINES = 4`).
