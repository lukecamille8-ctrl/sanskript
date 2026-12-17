# 12 — GESTURE & INTERACTION TABLES (numeric defaults; every value is a setting unless marked fixed)
All distances in **dp**, times in **ms**. Values are starting points to be tuned with Keyboard Lab data; ranges are the allowed setting range.

## 1. Global thresholds
| Parameter | Default | Range |
|---|---|---|
| Touch slop (tap vs move) | 8 | 4–16 |
| Long-press delay (letters, period, comma, enter) | 300 | 100–500 |
| Space hold → Smart Menu | 350 | 200–700 |
| Shift hold → Command mode (T1) | 250 | 150–600 |
| Shift release-after-armed → Caps (T2) | 500 | 300–1000 |
| Double-tap window (shift, space) | 300 | 150–500 |
| Key repeat start / interval / accelerate-to-word | 400 / 50 / 1200 | 200–800 / 20–120 / 600–3000 |
| Popup glide select dead-zone (cancel) | outside popup by 48dp | 24–96 |
| Swipe-up/down key (secondary symbol) min dist / max time | 20 / 180 | 12–40 / 100–300 |
| Delete glide: char→word→sentence step distance | 24 / 64 | 12–60 / 40–160 |
| Space trackpad: px per char (slow / fast multiplier) | 14 / 2.5× above 1.2 dp/ms | 8–30 |
| Edge reserve (no custom swipe starts) | 16 | 8–32 |
| Handle drag (S-Panel resize) hit zone | 48 tall | fixed |
| Two-finger swipe min distance | 32 | 16–64 |
| Shake-to-undo threshold | 2.2 g, 2 peaks/600ms | 1.5–3.5 |
| Glide-typing min path | 2.5 key widths | 1.5–4 |
| Dead-zone edge padding (curved screens) | 0 (user) | 0–24 |
| Fat-finger σ multiplier | 1.35 | 1.0–2.0 |

## 2. Per-key gesture matrix (✔ default on, ○ option, — none)
| Key | Tap | Hold | Swipe ↑ | Swipe ↓ | Swipe ← | Swipe → | Double-tap | Chord |
|---|---|---|---|---|---|---|---|---|
| Letter | ✔ char | ✔ popup (PFM → symbols → accents) | ○ secondary symbol | ○ number/secondary | glide start | glide start | — | Shift-armed: PFM |
| Number | ✔ digit | ✔ symbol popup | ○ | — | — | — | — | — |
| Shift | ✔ one-shot | ✔ arm commands / caps | — | — | — | — | ✔ caps lock | with letter |
| Backspace | ✔ 1 char | ✔ repeat→word | ✔ undo delete | ✔ forward delete | ✔ glide-delete | ○ redo-restore while gliding | — | Shift+Del word |
| Symbol Library (R8 first) | ✔ open Symbols and Characters | ✔ keyboard/language picker | — | — | — | — | — | — |
| Comma (R8 second) | ✔ `,` | ✔ 10 recent emoji | ○ `;` | — | — | ✔ onto Space | — | — |
| Emoji (R8 third) | ✔ open Emoji picker | — | — | — | — | — | — | — |
| Space (R8 fourth) | ✔ space | ✔ Smart Menu (no move) | ○ language next | ○ language prev | ✔ trackpad ← | ✔ trackpad → | ✔ ". " | — |
| Sparkle/AI (R8 fifth) | ✔ AI action | ✔ quick-switch | — | — | — | — | — | — |
| Period (R8 sixth) | ✔ `.` | ✔ 8-punct popup | ✔ `?` | — | — | ✔ onto Space = punct+space+cap | — | — |
| Enter (R8 seventh) | ✔ IME action | ✔ menu | ✔ newline on release | ✔ hide keyboard on release | — | — | Shift = newline (D-53) | — |
| Arrows (optional R9) | ✔ ±1 | ✔ repeat→word | — | — | — | — | — | Shift-held: select |
| R1 icons (Menu, Clipboard, Translate, Mic) | ✔ run | ✔ label bubble (edit mode: reorder) | — | — | middle zone swipes to extra pages (anchors don't scroll) | ← → pages | — | — |
| R1 AI (center) | ✔ open AI | ✔ quick-switch chips (Ask/Search/Rewrite/Translate) | ✔ open Selection panel | — | page swipe | page swipe | — | — |
| R2 icons | ✔ run | ✔ label bubble | — | — | swipe pages | swipe pages | — | — |
| Handle strip | ✔ Row Switcher | — | ✔ restore rows | ✔ collapse all rows | — | — | — | — |

## 3. Arbiter state machine (per pointer)
`IDLE → DOWN(key,t0)`
- on move > slop: classify direction & key class → `SWIPE_*` | `GLIDE` (letters, horizontal-dominant, ≥ min path) | `TRACKPAD` (space) | `GLIDE_DELETE` (delete ←) | `POPUP_SELECT` (if popup open)
- on t ≥ holdDelay without moving: key-class hold (`POPUP`, `SMART_MENU`, `ARM_COMMANDS`, `REPEAT`)
- on up: `TAP` (or finalize swipe/glide/popup selection)
- multi-pointer: second pointer during first → `CHORD` check (Shift armed?) else independent tap (two-thumb typing never blocked)
- cancel on `ACTION_CANCEL`, rotation, window loss: revert any preview (selection highlight, composing) without side effects.
Rules: (1) *tap beats everything if under slop and under hold delay*; (2) a pointer can change state only forward (no flip-flop); crossing the configured 8dp slop cancels pending hold timers and permanently disqualifies the original tap; (3) a held popup may advance to `POPUP_SELECT`, and popups own the pointer until up; (4) S-Panel gestures only start on S-Panel surfaces; (5) system back/home edge gestures reserved by edge margin; (6) all state transitions logged to a debug-only ring buffer (no text).

## 4. Popup geometry
Popups render in the overlay region above the keyboard; clamp to screen edges (never clip); rows 2×4 (period) / 2×5 (comma) / 2×4 (space menu) / single row (letters, up to 12 items wrapping to 2 rows); item min 44×48dp; selected item scales 1.15× + tick haptic per detent; label bubble above; releasing outside = cancel. RTL mirrors order (first item nearest the thumb side).

## 5. Row collapse behavior
Per-row collapsed state persisted per orientation/profile; animating height 200ms; collapsed rows return space to key rows (keys grow up to +8% when ≥1 row is collapsed if "Reclaim space" is on); the 14dp handle strip always remains. 123 layer auto-expands R2 (temporarily) unless user pinned it collapsed.

## 6. Shift/Command visual states
Idle / one-shot (outlined arrow, accent underline) / caps (filled caps icon + dot) / armed (accent fill, keycaps show function icons, haptic tick, announcement "Command mode") / executed (flash on keycap) / exit (return in 120ms).

## 7. Suggestion row timings
Show after ≥1 char or after space; debounce 0 (immediate, from precomputed); freeze targets on finger-down; autocorrect chip lingers 3s with Undo; punctuation chips appear when P ≥ 0.6 (setting); OTP/calc/date chips 6s timeout.

## 8. S-Panel timings
Prompt bar auto-collapse idle 3s (empty field; 1–15s or off); expand 160ms; panel height animate 200ms; discussion page-turn 220ms (cross-fade if reduce motion); loading shows within 100ms of send; stale response discard by request id.


## 9. Edge cases (must have a test each)
| Case | Required behavior |
|---|---|
| Two fingers down simultaneously on two letters | Both register as independent taps (fast two-thumb typing); never interpreted as a chord unless Shift is one of them |
| Finger slides off the keyboard edge during glide | Path clamps to the nearest edge key; glide continues; does not cancel |
| Popup, Enter menu, or IME picker opens, then a second pointer touches elsewhere | Cancel any already-tracked second pointer and ignore later pointer downs until the owning touch sequence ends; the overlay owns the gesture |
| Long-press timer running, then finger moves > 8dp slop before firing | Key and IME-picker hold timers cancel; reclassify as swipe/glide, never fires both or the original tap |
| Pointer crosses slop, then remains down past the hold delay | Gesture stays in its forward swipe/glide classification; it cannot become a hold |
| Suggestion row receives a drag or `ACTION_UP` beyond slop without an intervening move | Do not select the suggestion; keep the scroll/tap outcome exclusive |
| `ACTION_CANCEL` arrives during a gesture | Cancel every scheduled key repeat/hold and calculator drawer hold, then reset without committing the tap, popup choice, or pending Enter swipe action |
| View detaches during a gesture or repeat | Cancel every scheduled gesture callback and clear active pointer/menu state; no later delete, cursor move, hold action, or stale menu may fire |
| Orientation change mid-gesture | Gesture cancels cleanly (no partial insert); the cancel path reverts any preview highlight and removes scheduled callbacks |
| Row collapses while a popup from that row is open | Popup closes first (handle strip ignores taps while a popup/menu is open) |
| Rapid repeated taps on Delete (not hold) | Each tap deletes exactly one grapheme cluster; no acceleration triggers from taps alone |
| Shift armed (Command mode) then user taps a non-letter key (e.g., Enter) | Command mode exits cleanly; Enter uses the configured action exactly once |
| Shift one-shot or caps lock armed then user taps Enter | Shift+Enter = plain newline, never submits (D-53); one-shot is consumed, caps lock persists |
| Glide-delete released exactly at the origin (no net movement) | No deletion; equivalent to a cancelled gesture, not a 1-char delete |
| S-Panel handle drag exceeds max/min height | Clamps with a soft rubber-band visual (8dp max overscroll), snaps back |
| System back gesture (edge swipe) vs a custom edge feature | System gesture always wins inside the reserved 16dp edge margin (12§1); custom gestures never start there |
| Multi-touch accidental palm contact (large touch major/minor) | Palm-rejection heuristic (touch size + isolation from other active keys) ignores the contact; tremor/fat-finger modes widen the rejection threshold |
