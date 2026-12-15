# ADR-0002 — Enter key system decisions + backgroundless suggestion strip

**Status:** Accepted · **Date:** 2026-02-14 · **Supersedes:** nothing · **Amends:** `docs/12 §2/§9`, `docs/18 §6/§8`, `docs/01 §4.5`

## Context
`G07` (Stage 4) and the owner's Enter-system brief require a context-aware Enter key; a same-session owner request removes the suggestion strip's backgrounds. The docs reviewer (all 44 `.md` files, this session) found the Enter behavior ~90% pre-specified (`docs/01 §4.5`, `docs/18 §7/§8`, `docs/11 §4/§7`, `docs/12 §1–2`) with two genuine conflicts and one stale-text family.

## Decisions

### D-51 — Suggestion strip (R3) paints no background
**Options:** (a) keep row wash + white pills; (b) keep row wash, drop pills; (c) no row wash and no pill — text on `keyboardBackground`.
**Decision:** (c), per the owner ("it should have no background"). `docs/18 §6` amended: candidates render as bare text (`suggestionText` on `keyboardBackground`); the `suggestionBackground` token is reserved for the chip system (chips keep their pill + 1dp outline per `18 §6`). R3 keeps its 40dp height and hairline separators.
**Consequences:** contrast for strip text is now governed by `keyText`-on-`keyboardBackground` (Paper `#1E1E1E` on `#DACDC5` ≈ 11:1, WCAG AAA; Graphite `#F2F2F7` on `#1C1C1E` ≈ 15.6:1) — comfortably above the 4.5:1 gate; the chip system (T13 etc.) is unaffected. Golden screenshots must be re-captured with the next device run (H-13).
**Rollback:** restore the two background draws in `drawSuggestionRow` (isolated).

### D-52 — Enter action resolution order
**Decision:** multiline (`TYPE_TEXT_FLAG_MULTI_LINE`) > `IME_FLAG_NO_ENTER_ACTION` > explicit `imeOptions` action (SEND/SEARCH/DONE/NEXT/GO/PREVIOUS) > `KEYCODE_ENTER` event fallback (NONE/UNSPECIFIED). Executed once, after `finishComposingText()`; newline via `commitText("\n")`. The host's configuration always wins when it supplies an action; the IME never infers Send from a field's appearance.
**Rationale:** mirrors AOSP/Gboard conventions; satisfies "multiline fields always newline" and "never auto-send" simultaneously. Implemented in `EnterActionResolver` (+7 unit tests).

### D-53 — Shift+Enter inserts a newline (one-shot and caps lock only)
**Conflict:** `docs/12 §2` marks Enter's chord column "—" and `docs/12 §9` says a held shift + Enter "behaves normally".
**Decision:** Shift **one-shot** or **caps lock** armed + Enter tap = plain newline (never submits), consuming the one-shot like a letter tap; caps lock persists. **Command mode** keeps `12 §9`'s rule: it exits cleanly and Enter behaves normally (the Command-mode morph is a hold gesture, not a Shift+Enter chord).
**Amendments:** `docs/12 §2` Enter chord cell → "Shift = newline"; `docs/12 §9` row now distinguishes one-shot/caps (newline) from Command mode (normal Enter). Touch-script test for the pair remains due with `G22` arbiter wiring.
**Rollback:** revert the `dispatchBottomRow` shift block; docs revert with it.

### D-54 — Enter long-press menu: Stage-4 contents
**Decision:** vertical glide-select list above the Enter key (existing popup chrome: `popupBackground`, 12dp radius, 1dp outline, accent pill selection, 90ms scale/fade; 48dp icon rows; 48dp slide dead zone). Items, context-filtered: **New line** (always, first) · **Submit** (only when the editor supplies SEND/SEARCH/GO; executes the editor's action) · **Submit + Done** (only in DONE contexts; "Done" additionally hides the keyboard — explicit user intent) · **Next field** (only on NEXT) · **Dismiss** (always, last). Release without a selection cancels; selection commits exactly once.
**Deferrals (honest, not dropped):** **Send with reaction** (`add_reaction`, ❤️🔥👍 sub-popup) and **Pre-send check** (`rule`/`fact_check`) stay specified in `docs/11 §7`/`docs/18 §8` for their own features — XW01 (Stage 5, `enter.preSendCheck` off by default) and XS01 (Stage 8) — because their AI/reaction machinery does not exist yet. Registry `G07` row does not list them.
**Rollback:** menu items are built by `EnterMenuBuilder`; adding the two items later is additive.

### D-55 — Errata: stale Enter-fill text
`docs/01 §6` ("standard function style, no fill tint") and `docs/15` TB01 ("no accent fill") were superseded by D-50/CR-0002 (coral primary action) but never corrected. **Erratum:** read both as "*coral `danger` primary-action fill with a white mark per D-50*"; the text is left in place with this pointer (history preserved).

## Consequences
- Enter is fully context-aware with predictable visuals; the key never resizes when its action changes (all marks share the 0.92× function box).
- TalkBack/custom-action reachability for popups (incl. the Enter menu) remains a Stage-5 `UI03` item — the canvas popups are not yet exposed as virtual nodes (pre-existing limitation shared with letter popups).
- Device/emulator verification (action icons, menu ergonomics, swipe feel, TalkBack) remains blocked on H-13; unit tests cover all pure logic.
