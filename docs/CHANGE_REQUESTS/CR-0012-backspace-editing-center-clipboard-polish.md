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
