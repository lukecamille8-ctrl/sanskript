# ADR-0011 — Backspace Editing Center & Local Clipboard Architecture

**Status:** Accepted (2026-12-17) · **Change request:** CR-0012 · **Registry rows:** `G05`, `G24`, `T20`, `AL11`, `CL01–CL09`, `CL17`, `TB01`

## Context
Android's `InputConnection` provides text insertion, deletion, selection, and surrounding-text queries, but no universal host-app Undo/Redo API, and `deleteSurroundingText` operates on UTF-16 `Char` units rather than grapheme clusters. Clipboard history must work offline inside the IME without violating secure-field privacy rules or platform background-read restrictions.

## Decision
1. **Self-tracked validated Undo/Redo (`EditingHistoryTracker`).** Track only keyboard-originated edits (insertions, deletions, replacements, pastes) inside a 50-entry / 10-minute ring buffer validated against a 64-char `contextBefore` window before displaying or applying Undo/Redo. Group continuous Backspace holds into one transaction. Clear and disable history on field switch and secure fields.
2. **Three-mode Backspace state machine (`BackspaceGestureController`).** Keep Backspace feeling like Backspace first: tap deletes once, stationary hold repeats with bounded acceleration (selection deletes once only), hold + upward swipe (`48dp`, vertically dominant) reveals `Undo`, `Redo`, and `Delete word` only.
3. **Grapheme-cluster deletion (`GraphemeUtils`).** Compute UAX #29-style backward boundaries before calling `deleteSurroundingText` so complex emojis and combining sequences never split.
4. **Local checksummed clipboard (`:clipboard`).** Persist clips atomically in internal app storage (`SKCLP1` + SHA-256), gate capture behind `SensitiveContentDetector` and secure-field checks, and observe system clipboard only while the IME is active.

## Consequences
- External host edits or cursor moves safely disable Undo/Redo rather than corrupting text.
- Encryption at rest (`CL10`) remains a separate follow-up (checksums detect corruption, not confidentiality).
- Composing-span-aware deletion remains tracked for when the IME adopts `setComposingText`.
