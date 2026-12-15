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
