# CR-0013 — Bug Fixes, 2-Column Clipboard & Dual-Library Revision 6 Alignment

**Type:** FIX + MODIFY · **Status:** Implemented (host-verified; device pending `H-13`/`H-22`) · **Date:** 2026-12-17 · **Reviewed:** 2026-12-18  
**Registry IDs:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `SY01`, `L04`, `K05`  
**Owner requests:**
- Fix all build/lint/logic errors, reconcile docs, sync/merge/commit/push.
- Fulfill `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` Revision 6 (§65–§84) deliverables and immediate code polish.
- **2-column Clipboard** with **title max 2 lines** and **body max 4 lines**.
- **Separate icons invariant:** Symbols (`KeyGlyph.SYMBOL_LIBRARY`) and Emoji (`KeyGlyph.EMOJI`) remain two distinct icons and never share an icon.

## Changes
1. **Error fixes:**
   - `LongPressPopup.kt`: API-29 guard on `setIsLaidOutInScreen(true)` (fixed `[NewApi]` lint error & API 24–28 `NoSuchMethodError`; pre-Q relies on `isClippingEnabled = false` without hidden/deprecated APIs). Selected item text uses `tokens.colors.onAccent` (Paper contrast fix).
   - `KeyboardView.kt`: stopped `gestureArbiter.movedBeyondSlop` from prematurely cancelling `backspaceHoldTimer`/`backspaceRepeatRunnable` during gradual upward Backspace drift (8–48dp); removes `backspaceHoldTimer` cleanly when transitioning to `CONSUMED` or `MENU_OPEN`.
   - `KeyboardView.kt`: fixed `EnterSwipe.NEWLINE` to record `"\n"` in `EditingHistoryTracker`.
   - `SanskriptIME.kt`: overrode `onUpdateSelection` to call `rendererKeyboardView?.onExternalCursorMove()`, and replaced clipboard store exception logs with content-free logs (fixed `NoContentInLogs` ER03 lint errors).
   - `MainActivity.kt` + `app/strings.xml`: replaced deprecated `primary_text_light` color with theme-resolved `?android:attr/textColorPrimary`, and replaced `%1$d clips` with `<plurals>` (`feature_clipboard_detail_count`).
   - `KeyboardView.kt`: tapping a disabled chip inside the Backspace Editing Menu no longer dismisses the menu prematurely.
   - `InputTarget.kt`: increased `GRAPHEME_SCAN_LENGTH` to `64`.
   - `keyboard-view/strings.xml` + `KeyboardView.kt`: replaced `clipboard_meta_format` raw `%d chars · %d words` with proper `<plurals>` (fixed `[PluralsCandidate]` lint warning).
   - `KeyboardView.kt`: fixed stale `*0.88` comment and `ToolbarIconPainter.kt` AI-halo comment.
   - `KeyboardView.kt`: fixed pixel-vs-dp mismatch when passing `clipboardScrollPx` into `ClipboardPanelLayout`.
2. **2-column Clipboard (`ClipboardPanelLayout.kt`, `KeyboardView.kt`):**
   - `COLUMN_COUNT = 2`, `COLUMN_GAP = 8dp`, `TITLE_MAX_LINES = 2`, `BODY_MAX_LINES = 4`, `CARD_HEIGHT = 152dp`, bottom action bar with pluralized metadata + Pin/Delete (`40dp` touch zones).
   - Added pure-Kotlin `ClipboardPanelLayout.wrapText`/`fitText` so both multi-word text and long unbroken tokens (URLs/code) wrap across lines cleanly and reserve pin-glyph width on title line 1.
3. **Revision 6 alignment (`KeyboardView.kt`, `LibraryPanelController.kt`, `LibraryPanelLayout.kt`):**
   - Fixed **D-65**: `CHARACTERS` landing highlights `Punctuation` (not `Recent`) when no recents exist.
   - Flat character grid (no heavy per-cell cards on unpressed `CHARACTERS` tiles, Rev 6 §67.3/§69.3).
   - Scoped search placeholder (`Search chars` / `Search emoji`), contextual empty-state copy, `48dp` detail buttons (Rev 6 §74.1), and cached chip label lists per draw frame.
   - Insertion feedback split per Rev 6 §69.5/§73.2: grid taps confirm with pressed-state + light haptic only; the quiet `1200ms` `"Inserted"` pill renders only for detail-sheet `Insert`, anchored to the detail sheet in the free band between the code-point line and the action buttons (never over grid cells or controls).
   - System Reduce Motion respected in `drawLongPressPopup`, `drawEnterMenu`, `drawBackspaceMenu`, and library insertion feedback (Rev 6 §74.8).
4. **Tests added:** `ClipboardPanelLayoutTest`, `BottomRowSeparateIconsTest`, `BackspaceEditingCenterScenarioTest`, `LibraryPanelLayoutTest` `>= 48dp` assertion, `ThemeContrastTest` library-panel contrast checks.
5. **Review-hardening (2026-12-18):** clips larger than 1 MB are rejected at insertion and oversized HTML payloads are dropped while the plain-text clip is kept (plain clips can never brick `ClipboardStore`'s read guard); `SanskriptIME` persistence catch widened from `IOException` to `Exception` so a corrupt-store failure can't crash the IME; clip-card line wrapping memoized per frame (`ClipboardPanelLayout.WrapMemo`) to avoid O(n²) re-wrapping during scroll redraws; companion-app status-active green moved from a hard-coded literal to `R.color.feature_status_active`; clipboard empty-state capacity copy corrected to 250; detail-sheet-only `"Inserted"` pill per Rev 6 §69.5/§73.2 (grid taps: pressed-state + haptic).
6. **Docs & §84 deliverables:** `CR-0012`, `ADR-0011`, `CR-0013`, `ADR-0012`, and the 7 Revision 6 deliverables (`dual_library_design_system.md`, `dual_library_wireflows.md`, `dual_library_ui_state_matrix.md`, `dual_library_accessibility_spec.md`, `dual_library_visual_qa_checklist.md`, `visuals_expressions_onboarding_flow.md`, `dual_library_usability_test_plan.md`); updated registry, checklist, requirements register, index, changelog, decisions log, and progress log.

## §22 Change-management record (docs/22 §3 template)
- **Registry IDs:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `SY01`, `L04`, `K05` (no new IDs; statuses live in `docs/02_FEATURE_REGISTRY.md` ledgers).
- **Docs updated:** CR-0012/CR-0013, ADR-0011/ADR-0012, `docs/CHANGELOG.md`, `docs/09_DECISIONS_AND_ERRATA.md` (D-65/D-67), `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`, `docs/PRIVACY_DATA_MAP.md` (new), `dual_library_*.md` deliverables, `PROGRESS.md`, `docs/15_ACCEPTANCE_CRITERIA.md` (250-clip capacity).
- **Modules/files touched:** `:keyboard-view` (`KeyboardView.kt`, `ClipboardPanelLayout.kt`, `library/*`, tests), `:clipboard` (`ClipboardManager.kt`, `ClipboardStore.kt`, tests), `:ime`/`:app` (`SanskriptIME.kt`, `MainActivity.kt`, resources), `:symbols` (unchanged APIs), docs only otherwise.
- **Feature flag:** none — bug fixes and Rev 6 alignment ride existing shipped surfaces; no new user-facing surface is gated.
- **Data & migration:** No schema change. `clips.dat` format unchanged (`SKCLP1` v1); existing stores load unchanged. The oversize limit is enforced at clip-creation time only; persisted clips are untouched.
- **Privacy impact (`docs/PRIVACY_DATA_MAP.md`):** clipboard history stays plaintext at rest in `files/clipboard/clips.dat` (250 unpinned cap, 24 h expiry, sensitive-content detector); owner decision 2026-12-18 keeps it in Android auto-backup (documented in §5 of the map). No text logging added; persistence failures remain content-free. No new egress; no permissions added. Secure-field capture remains disabled.
- **Conflicts with Arbiter / gestures:** None added. Backspace hold/swipe-up path fixes a timer-cancellation conflict *with* the Arbiter (drift no longer cancels hold tracking); the upward menu remains behind `backspaceGesture` phase checks; overlay ownership (`GestureCallbackCancellation`) unchanged. Library detail Insert/Copy/Favorite are ordinary taps hit-tested by `LibraryPanelLayout.detailButtonAt`; no new long-press surface.
- **Acceptance criteria (Given/When/Then):**
  - Given a letter key is held and the finger drifts 8–48 dp upward, When the hold exceeds the repeat delay, Then accelerating grapheme-cluster deletion repeats and releasing stops it (regression: `BackspaceEditingCenterScenarioTest`).
  - Given the clipboard holds clips at the 250-item unpinned cap, When a new clip is captured, Then the oldest unpinned clip is evicted and pinned clips are retained.
  - Given a clip whose UTF-8 size exceeds 1 MB, When captured, Then the clip is rejected; given an oversized HTML payload on a ≤1 MB plain clip, Then the clip is stored without HTML.
  - Given the library grid is visible, When a grid cell is tapped, Then the payload is inserted verbatim, recents record it, the panel stays open, and no overlay pill is drawn (pressed-state + haptic only).
  - Given the detail sheet is open and Insert is tapped, Then the payload is inserted and a quiet `Inserted` pill (1200 ms) renders anchored to the detail sheet in the band between the code-point line and the action buttons, never over grid cells.
  - Given the Symbols and Emoji keys on R8, Then they render distinct glyphs (`BottomRowSeparateIconsTest`).
- **Test plan / regression risk:** Host unit/Robolectric-style tests: `ClipboardManagerTest` (capacity, oversize rejection, oversized-HTML drop, dedup, pin expiry), `ClipboardPanelLayoutTest` (2-column layout, wrap/fit, `WrapMemo`), `LibraryPanelLayoutTest` (`48dp` buttons), `BackspaceEditingCenterScenarioTest`, `BottomRowSeparateIconsTest`, `ThemeContrastTest`, plus existing suites (`:clipboard`, `:keyboard-view`, `:symbols`, `:theme`). Regression risk: clipboard persistence format unchanged (load path untouched); detail-sheet pill anchoring is draw-only. Device matrix (`H-13`/`H-22`) still required before claiming device-verified.
- **Effort/risk / rollback:** Low risk; isolated to the panel draw path and clip ingestion. Rollback = revert the CR-0013 commit(s); no data migration involved. Full release rollback via normal `git revert` + rebuild; clipboard store remains forward-readable.
- **Owner approval:** Fix batch requested by the owner on 2026-12-17; review hardening and this CR record completed 2026-12-18 in the CR-0013 landing session (see PROGRESS.md log).
