# CR-0012 — Backspace Editing Center, Clipboard Engine & UI Polish

**Type:** ADD + MODIFY · **Status:** Implemented (host-verified; device verification pending `H-13`/`H-22`) · **Date:** 2026-12-17  
**Registry IDs:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `TB01`  
**Commits:** `9d6c0ab`, `cfb1a2e`, merged in `56c3d8c` (hardened in CR-0013).

## Summary
1. **Backspace Mini Editing Center** (`BackspaceGestureController`, `BackspaceEditingMenu`, `EditingHistoryTracker`, `GraphemeUtils`, `InputTarget`):
   - Three-mode gesture state machine: single tap deletes once, stationary hold repeats with gradual acceleration (`90ms → 40ms`, factor `0.9f`), hold + upward swipe (`48dp`) opens floating **Undo / Redo / Delete word** menu (no Clear All / Delete Entire Field).
   - Active text selections delete once even when held; release stops immediately; Unicode grapheme-cluster-safe deletion (ZWJ, skin tones, flags, variation selectors, keycaps, combining marks, Hangul Jamo, CRLF).
   - Validated Undo/Redo ring buffer (50 entries / 10 min, 64-char `contextBefore` suffix check); continuous hold grouped into one transaction; cleared/disabled on field switch and secure fields.
2. **Clipboard Engine & Panel** (`:clipboard`, `ClipboardPanelLayout`, `KeyboardView`, `SanskriptIME`, `MainActivity`):
   - `ClipboardManager` (250 unpinned cap, 24h default expiry, pins with optional separate expiry, 5-min clock-rollback guard, SHA-256 dedup, folders, search, type classification, auto-title, rename).
   - `SensitiveContentDetector` (`EXTRA_IS_SENSITIVE`, secure field, incognito, OTP, secrets, Luhn cards).
   - `ClipboardStore` (atomic checksummed `SKCLP1` binary snapshot; encryption at rest deferred to `CL10`).
   - `SystemClipboardBridge` (active-IME capture + HTML copy) and companion-app `MainActivity` feature list displaying live persisted clip count.
3. **UI Polish**:
   - Bigger Menu (`86%`) and Mic (`90%`) toolbar ratios; lighter non-AI icon ink (`MATERIAL_INK_GAIN_LIGHT = 0.82f`, `STROKE = 1.6f`) and lighter keycap typeface weight (Paper `300`, Graphite `400`).
   - Highlighted toolbar AI icon (`accentColor` halo at alpha `48`, `MATERIAL_INK_GAIN = 0.90f`).
   - Upward-only long-press popups (`LongPressPopup` floating window above keyboard; canvas fallback clamps upward).
   - Tighter horizontal key spacing (`3.5dp` Graphite, `4.5dp` Paper) with `8dp` breathing room above R4.
   - Unicode superscript/subscript variants for alphabet letters in `NumberAlternatives` (honest omissions where Unicode lacks glyphs, e.g. superscript `q`).

## §22 Change-management record (docs/22 §3 template)
- **Registry IDs:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `TB01`.
- **Docs updated:** CR-0012, ADR-0011, registry ledgers (STAGE 4), `docs/CHANGELOG.md`, `docs/09_DECISIONS_AND_ERRATA.md`, `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`, `PROGRESS.md`, `HUMAN_BLOCKERS.md` (H-13/H-22 device gates); CR-0013 adds `docs/PRIVACY_DATA_MAP.md`.
- **Modules/files touched:** `:clipboard` (new module: manager/store/bridge/detector/reducer/models), `:keyboard-view` (`KeyboardView.kt`, `ClipboardPanelLayout.kt`, `Backspace*.kt`, `EditingHistoryTracker.kt`, `NumberAlternatives.kt`, `ToolbarIconPainter.kt`, tests), `:ime`/`:app` (`SanskriptIME.kt`, `MainActivity.kt`, strings/colors), `:keyboard-layouts`-adjacent weight/spacing tokens.
- **Feature flag:** none — captures are gated by environment (active IME + non-secure field), not by a feature flag; the clipboard panel always ships.
- **Data & migration:** New store `files/clipboard/clips.dat` (`SKCLP1` v1, atomic rename, SHA-256 checksum). No pre-existing user data migrated; first write creates the file. Deletion path: uninstall clears it; in-app "clear all" via panel action.
- **Privacy impact (`docs/PRIVACY_DATA_MAP.md`):** introduces the only plaintext at-rest user text in the product. Capture disabled in secure/incognito fields; `SensitiveContentDetector` drops EXTRA_IS_SENSITIVE clips, OTPs, secrets, Luhn cards; logs are content-free (ER03); 24 h default expiry; 250 unpinned cap; SHA-256 dedup. Android auto-backup inclusion: owner decision 2026-12-18 (documented, not changed).
- **Conflicts with Arbiter / gestures:** Backspace tap vs hold vs swipe-up is Arbiter-owned (`BackspaceGestureController` + `GestureArbiter`); gradual upward drift (8–48 dp) does not trip the slop/cancel path; hold+swipe opens the editing menu without firing key repeat; tap-vs-hold disambiguation covered by `BackspaceEditingCenterScenarioTest`. Long-press popups (`LongPressPopup`) overlay upward and take touch focus only while visible; Enter swipe/long-press paths unchanged.
- **Acceptance criteria (Given/When/Then):**
  - Given focus in a text field, When the user holds Backspace stationary, Then deletion repeats with acceleration (90 ms → 40 ms) from the first repeat, grapheme-cluster safe, and stops on release.
  - Given a non-empty selection, When Backspace is held, Then the selection is deleted once and no repeat begins.
  - Given text on the clipboard copied while the IME is active, When the panel opens, Then the clip appears (deduped by SHA-256) with title/type/age and pin/delete actions; secure-field copies never appear.
  - Given 250 unpinned clips are stored, When a new clip arrives, Then the oldest unpinned clip is evicted and pinned clips are retained.
  - Given the clipboard wall clock moves backward > 5 min, When pruning runs, Then no clip is expired early.
- **Test plan / regression risk:** Host tests in `:clipboard` (`ClipboardManagerTest`, `ClipboardPanelLayoutTest`, store checksum/round-trip), `:keyboard-view` (`BackspaceEditingCenterScenarioTest`, `EditingHistoryTracker`, `NumberAlternativesTest`, `BottomRowSeparateIconsTest`), `:theme` contrast tests. Risk: new module boundary and `SKCLP1` format — mitigated by corrupt-file rejection, `MAX_*` read guards, atomic writes, and unchanged `CL10` encryption deferral (documented, not silently claimed). Device matrix remains H-13/H-22.
- **Effort/risk / rollback:** Medium. Rollback = revert the CR-0012 commits (or the merge); `:clipboard` module removal leaves no migrations behind (no Room; no other module depends on `:clipboard` except `:keyboard-view`/`:app` UI paths, also reverted). Clipboard data written by the build remains on disk harmlessly; app uninstall clears it.
- **Owner approval:** Owner requested on 2026-12-16..17; host-verified 2026-12-17; device verification explicitly deferred to H-13/H-22 — not claimed as verified.
