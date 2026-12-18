# KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md

Scope: the dual-library system of `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` (Rev 5 & Rev 6), as adopted
by CR-0011 / ADR-0010 and updated by CR-0013 / ADR-0012. Product-wide feature status lives in `docs/02_FEATURE_REGISTRY.md` (the
single status ledger); this checklist is the spec-specific accuracy view and must never claim
more than the registry. Statuses: **missing · partial · implemented · tested** — "implemented"
means code complete with unit/compile verification; "tested" additionally means executed on the
required device matrix. Anything unverified is labeled as such.

## 1. Architecture

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Exactly two primary libraries (Characters & Symbols, Visuals & Expressions) | §0, §3, §66 | implemented | `LibraryTab`; merged "Symbol Hub" superseded (ADR-0010) |
| Shared coherent interface inside IME surface, stable height, no activity | §3, §5, §68.6 | implemented | `LibraryPanelController`/`Layout`/`State` in `:keyboard-view`; flat character grid + resolved D-65 chip highlight; on-device height check pending |
| Two tabs in one fixed header, icon-first + label on long-press | §4, §68.2, docs/11 | implemented | Draw + hit tests; localized tab/scoped search hints; TalkBack strings present; device verification pending (H-13) |
| Back behavior detail → search → close, IME back hierarchy integration | §6.6, §72.6 | implemented | `handleBack` + `ImeBackLayer.HUB_OR_MODE` wiring |

## 2. Launch points

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Bottom-row Symbols key opens Characters & Symbols (`KeyGlyph.SYMBOL_LIBRARY`) | §3.1, §66.1 | implemented | `dispatchBottomRow` index 0; separate icon enforced by `BottomRowSeparateIconsTest` |
| Smiley/Emoji key opens Visuals & Expressions (`KeyGlyph.EMOJI`) | §3.2, §66.1 | implemented | `dispatchBottomRow` index 2; never shares icon with Symbols (`BottomRowSeparateIconsTest`) |
| Secondary pointers ignored while panel owns the surface (Arbiter) | §4.14, ADR-0008 | implemented | Touch guards; arbiter-table proof test pending |
| No feature dropped silently | §33 | implemented | All deferred items below are recorded here + registry |

## 3. Characters & Symbols data

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Generated from official pinned Unicode 18.0.0, not a hand-typed list | §8, §12 | tested | Generator + reconciliation run 2026-12-16 (172,873 shipped; manifest closes) |
| CLDR 49 names/keywords used for search | §8.2 | implemented | en only; locale rollout later |
| All required subcategories represented without dropping valid characters | §9 | tested | Manifest counts safe/advanced/excluded with reasons; categories: punctuation, math, currency, numbers, marks, arrows, scripts |
| Private-use handling is honest (no fake glyphs) | §9.4 | tested | Co excluded entirely, counted in manifest |
| Advanced/combining gating | §9.4, §20.2 | implemented | `cls` SAFE/COMBINING/ADVANCED; advanced hidden from ordinary browse |
| East Asian Width / eaw data | §9.3 | partial | Parsed but column empty in slice 1 (manifest known_gap) |
| Named sequences / standardized variants / Unihan / IVD | §9 | missing | Deferred slice; manifest known_gaps |
| emoji-variation-sequences | §9 | missing | 404 at Emoji 18.0 upstream — recorded, not silently dropped |

## 4. Visuals & Expressions data

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Official RGI emoji (Unicode Emoji 18.0) with CLDR groups/subgroups | §10 | tested | 5,244 entries; counts by group/status in manifest |
| Emoji search via CLDR keywords/tts | §10.2 | implemented | FTS4 emoji_fts |
| Skin-tone long-press variant picker UI | §10.3 | missing | Variant data present (`emoji_props`); UI is SY04 follow-up |
| Kaomoji/emoticon/text-art catalogues | §10.4 | missing | SY03 blocked on H-14 (dataset license review) |
| Stickers/GIF providers, trending, user import | §11 | missing | SY08/SY11 blocked on H-8; rules pre-recorded in VISUAL_MEDIA_SOURCES_AND_RIGHTS.md |

## 5. Interaction

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Browse grid, virtualized paging | §6.1 | implemented | Paged queries via `LibraryRepository` |
| Category chips + drag, per-tab session memory (query/scroll) | §6.1 | implemented | Reducer + layout hit tests |
| Search pill → inline search keyboard (letters/digits/backspace/done) | §6.2 | implemented | Layout hit tests incl. done/backspace column |
| Search debouncing + stale-result rejection | §6.2 | implemented | 150 ms, generation tags |
| Tap-to-insert exact text, panel stays open | §6.2, §69.5 | implemented | `onInsert` commit path + grid pressed-state/haptic (detail-sheet `Inserted` pill) + Undo tracking; device check pending |
| Recents (FIFO 50) + per-tab favorites | §7 | implemented | `UserLibraryStore`; unit tests pass |
| Detail sheet: preview, Insert/Copy/Favorite, exact-payload copy | §6.4, §74.1 | implemented | `48dp` tall action buttons; localized strings |
| Long-press grid → detail | §6.4 | implemented | |
| Missing-glyph honesty (U+XXXX placeholder, never tofu silently) | §9.4 | implemented | `hasGlyph` cache |
| Rev-5 insertion tray / multi-select | §41, §69.6 | missing | Next slice |
| Rev-5 explicit pair actions (brackets/quotes) | §42 | missing | Next slice |
| Rev-4/6 long-press variant popups on grid | §38.5, §69.7 | missing | Next slice (upward key popups implemented in `LongPressPopup`) |

## 6. Search recovery & education (Rev 5 & Rev 6)

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| Scoped empty/no-result recovery copy | §43, §71.4, §77.2 | partial | Scoped empty messages wired; suggestion chips on empty results pending |
| First-open onboarding, 4-step tour, practice buffer, resumable state | §59–§61, §70.1 | missing | Next slice (Rev 6 visuals onboarding flow doc authored) |
| Onboarding/help/UX/accessibility docs + feature-availability JSON (§63) | §63 | missing | Next slice |
| Compact vs returning-user landing states | §57, §69.1 | partial | Recents-first landing + Punctuation fallback with matched chip highlight (D-65 fix) |
| Language-aware customization of visible categories | §58 | missing | en-only slice |

## 7. Accessibility & quality

| Feature | Spec | Status | Notes |
| --- | --- | --- | --- |
| TalkBack descriptions on every cell/control | §50, §74.3 | implemented | Strings set; virtual accessibility node hierarchy + device verification pending (H-13) |
| Touch targets ≥44 dp grid / 48 dp controls, contrast, reduce-motion, RTL | §51–§52, §74, docs/20 | partial | `48dp` detail buttons, library contrast verified (`ThemeContrastTest`), `isReducedMotion()` wired; emulator matrix not yet run |
| API 26/31/34/latest, phone/tablet/landscape/RTL/font-scale matrix | §56, §74.10 | missing | Requires device/emulator time (H-13) |
| Unit tests for state reducer, layout hit tests, FTS builder, user store, icons | AGENTS §3.3 | implemented | All host unit tests pass (`LibraryPanelStateTest`, `LibraryPanelLayoutTest`, `BottomRowSeparateIconsTest`, `FtsQueryBuilderTest`, `UserLibraryStoreTest`, `LibraryModelsStableIdTest`) |
| Privacy: no keystroke/clipboard logging, offline-only | §13, §78 | implemented | No network code exists in the panel; `NetworkGate` untouched |

## 8. Deliverable documents (spec §15 & Rev 6 §84)

| Document | Status |
| --- | --- |
| PROJECT_DOCUMENTATION_INDEX.md | updated |
| PROJECT_REQUIREMENTS_REGISTER.md | updated |
| CHARACTER_DATA_SOURCES.md | written |
| VISUAL_MEDIA_SOURCES_AND_RIGHTS.md | written |
| LIBRARY_DATA_SCHEMA.md | written |
| LIBRARY_TEST_PLAN.md | written |
| KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md | this file |
| dual_library_design_system.md (§84) | written (CR-0013) |
| dual_library_wireflows.md (§84) | written (CR-0013) |
| dual_library_ui_state_matrix.md (§84) | written (CR-0013) |
| dual_library_accessibility_spec.md (§84) | written (CR-0013) |
| dual_library_visual_qa_checklist.md (§84) | written (CR-0013) |
| visuals_expressions_onboarding_flow.md (§84) | written (CR-0013) |
| dual_library_usability_test_plan.md (§84) | written (CR-0013) |

"Honest" rule: a row above may not say tested while the registry says implemented, or vice versa.
Reconcile both at every stage gate.
