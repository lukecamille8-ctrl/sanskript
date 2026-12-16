# 18 — UI SPEC: KEYBOARD & S-PANEL (production-grade, every component, state and dimension)
Reference device = 411×914dp (e.g., Pixel-class). All values are **design tokens** (`:theme` / `dimens`), tuned in Stage 9 with golden screenshots. Nothing here may be hard-coded in UI code.

## 1. Grid, radii, elevation, type
| Token | Value |
|---|---|
| Base grid | 4dp (all spacings multiples of 4, except 2dp hairlines) |
| Key radius / function key radius | 13 (theme-overridable 0–32), capped at 16% of key height and 50% of width; all keycaps are rounded rectangles, never full stadium pills |
| Popup balloon radius / Smart Menu radius | 12 / 16 |
| S-Panel radius / prompt-bar radius / chip radius | 18 / 14 / pill (999) |
| Elevation | keys 0 · popups 6dp soft shadow · S-Panel 8dp (blur 24, y 4, 16% alpha) · menu sheet 12 |
| Key legend | letters 22sp · digits 20sp · function legends (`ABC`, `,`, `.`) 15sp medium · `emoji_symbols` library, Emoji face, Sparkle/AI, and Enter marks draw as vectors at 24dp · hint (long-press symbol) 10sp, top-right, 60% alpha |
| Toolbar icons | one Material Symbols Rounded family; 24–26dp optical glyph size, equal slots and touch bounds, charcoal tint, vertical center; subtle ivory Mic chip 82% of R1 height with glyph at 90% of chip height; AI has no permanent colored badge · R2 22dp · popup icons 24dp |
| S-Panel text | title 15sp medium · body 16/24sp · secondary 13/18sp · chip 13sp medium · caption 12sp |
| Hairlines | 1dp `keyBorder` @ 12–16% alpha between R1/R2/R3 |
| Motion | 150–250ms ease-out, key press 0ms |

Visual direction: the initial keyboard uses the warm Paper palette, with soft rounded-rectangle keycaps and function keys, independent of system night mode. Preserve all nine row capabilities, while the six-section Balanced default shows only R1, R4, R5, R6, R7, and R8. R2, R3, and R9 remain optional. Do not display an empty S-Panel placeholder as a large solid block. The navigation bar uses the keyboard background; the bottom system inset follows the last visible row.

## 2. Keyboard stack — geometry (heights in dp)
```
┌──────────── handle strip 14 ─────────────┐  ▬ (pill 28×3) + 3 dots = which rows are collapsed
│ R1 Toolbar 40   apps paste translate AI calculate search mic    │
│ R4 Numbers 38   1 2 3 4 5 6 7 8 9 0                           │
│ R5 Letters 44   q w e r t y u i o p                           │
│ R6 Letters 44    a s d f g h j k l                            │
│ R7 Letters 44   ⇧ z x c v b n m ⌫                              │
│ R8 Bottom 44    Symbol Library , Emoji Space Sparkle/AI . Enter  │
└──────────────────────────────────────────┘   + bottom system inset (gesture bar)
```
Balanced default rows: R1→R4 gap 5dp, then 7dp between R4–R5, R5–R6, R6–R7, and R7–R8. In Comfort, R2/R3/R9 are also visible; R8–R9 gap is 4dp. The handle is 14dp; side padding 3dp; bottom padding 4dp (+ nav inset).
**Baseline totals including handle/padding:** Comfort 415dp · Balanced 305dp · Minimal 339dp · Focus 299dp. These are starting totals before user height scaling. Balanced keeps row heights at their tokens on a 914dp portrait reference screen; landscape scales the six default sections to available height while retaining R1 and R4. User height scale 70–130%; optional rows stay user-controlled.
**Widths @411 in Paper:** key width = (411 − 2·3 − 9·5) ÷ 10 = **36.0dp**; @360 → **30.9dp**; @600 → **54.9dp**. R4 number centers equal R5 QWERTY centers. Letter left edges use `contentStart + x × (keyWidth + gap)` and key spans include internal gaps. Thus R6 S/D/F/G/H/J/K centers equal R7 Z/X/C/V/B/N/M centers; Shift/Backspace consume the equal remaining side areas. R8 order is Symbol Library 1.8 · Comma 1.0 · Emoji 1.2 · Space 4.5 · Sparkle/AI 1.2 · Period 0.9 · Enter 1.9 units; outer groups are equal, and Space is 9.8% wider than its previous measured width. R9 arrows remain 1.6 key units at the far edges when the optional row is shown.
**Hit areas:** visual key ≠ touch area: letter touch cells tile the full pitch (no dead gaps); Gaussian hit model (T01); R9/R1 targets ≥ 44dp wide; fat-finger scales σ.
**Insets & chin:** keyboard background extends under the nav bar (edge-to-edge); nav-bar color = keyboardBackground (K30); landscape keeps R1/R4, auto-collapses optional R2/R3, and hides optional R9; tablets: dock or float/split.

## 3. Handle strip & Row Switcher (collapsing R1–R3)
Always-visible **14dp handle strip** at the top of the keyboard: centered pill (28×3dp, 40% alpha) + up to 3 dots at right showing collapsed rows (filled = collapsed). **Tap** → Row Switcher popover (three toggle icons R1/R2/R3 with live state, 48dp each, anchored above the handle). **Swipe down** = collapse all three (Focus); **swipe up** = restore previous arrangement. Hit zone = 48dp tall (strip + 34dp into R1 only where R1 is collapsed; when R1 is expanded the zone is the strip only, to protect icon taps). Row animations 200ms (instant under reduce-motion); icon rows fade 100ms before height collapses. Settings: initial rows preset, remember per orientation, auto-collapse (XU01).

## 4. R1 Toolbar (7 icons, one row)
| Slot | Anchor | Default | Spec |
|---|---|---|---|
| 1 (far-left) | fixed | `apps` | opens Menu sheet |
| 2 | fixed | `content_paste` | Clipboard; badge dot for a new clip |
| 3 | flexible | `translate` | Translate; header chip shows `EN→FR` when active; mirrors in RTL |
| 4 (center) | fixed | `auto_awesome` | neutral charcoal; accent only when active |
| 5 | flexible | `calculate` | Calculator |
| 6 | flexible | `search` | Search |
| 7 (far-right) | fixed | `mic` | warm ivory chip, slightly larger than other glyphs; denied/recording states follow capability |
At 411dp, each of seven equal slots is about 58dp wide. The regular glyph box is about 29dp high at the 40dp R1 token. The Mic chip is 82% of row height; its glyph box is 90% of chip height. Interactive areas target 48dp where row geometry permits. Active tool = filled icon + 4dp dot + accent tint. Swipe pages in the middle zone with a dot indicator. Long-press → label bubble; AI long-press → quick-switch chips. R1 background `toolbarBackground`; icon color `toolbarIcon`. Balanced keeps the toolbar and dedicated number row visible.

## 5. R2 Editorial row (icons)
8 icons visible @411 (49dp each, 22dp glyph) in page A: `undo` `redo` `select_all` `content_cut` `content_copy` `content_paste` `match_case` `find_replace`; swipe → `format_bold` `format_italic` `format_strikethrough` `code` `select_word` `select_line` `link` … Page B Developer: `esc` `⇥` `ctrl` `alt` `⌦` `⇱` `⇲` `⇞` `⇟` + symbol keys; Page C Format/Insert. Disabled (e.g., undo with empty history) = 38% alpha; sticky modifiers (Ctrl/Alt) show latched accent fill. In the 123 layer R2 = Tools Strip (see §9) with the same dimensions.

## 6. R3 Smart row
Three equal cells `[ literal | BEST | alt ]` (text 16sp; BEST semibold; typed literal shown in quotes only when different), 1dp×20dp dividers; tap inserts; long-press best = menu (add to dictionary, never correct, show alternatives). **The strip itself paints no background** (D-51, owner request): candidates render as bare `suggestionText` text on `keyboardBackground`; R3 keeps its 40dp height and the R1/R2/R3 hairlines. `suggestionBackground` is reserved for the **chips** below. **Chips** replace cells: pill 28dp, 13sp + 16dp icon, radius 14, `suggestionBackground` +1dp outline. Chip types & colors (always icon+text, not color-only): Undo-autocorrect `undo` "skt → sky" · Punctuation `, . ? !` (pill row) · OTP `pin` · Calc `calculate` "= 600" · Date `schedule` · Emoji row (up to 6 emoji 28dp) · Learned word `check` "Added Douala" · Incognito `visibility_off` · Private field `lock` "Private field — nothing is stored" · Inline autofill (password manager inline suggestion chips) · Selection actions (3 chips) when text is selected · Tone check `tune` · Sensitive guard `shield`. Chips auto-dismiss 3–6s; max 1 transient chip at a time (queue, priority: safety > undo > punctuation > others). Frozen hit targets during touch.

## 7. Keys — visual states
| State | Look |
|---|---|
| Default | `keyBackground`, legend `keyText`, hint `keySecondaryText` |
| Pressed | `keyPressedBackground` instantly (0ms) + scale 0.98 (if effect on) + balloon preview |
| Long-press open | key stays pressed; popup row appears |
| Function key | `functionKeyBackground` |
| Latched | Shift one-shot: accent underline; Caps: filled icon + dot; Ctrl/Alt: accent fill |
| Armed (Command mode) | Shift accent fill; every letter shows function icon (20dp) + small letter corner; unavailable keys dim to 40% |
| Disabled | 38% alpha |
| Focus (TalkBack/Switch) | 2dp accent focus ring |
| Primary-action Enter | `danger` coral fill with white return mark (CR-0002 owner reference; supersedes D-44's function-style note); 1.9 key units wide; drawn return arrow 1.2× the standard key-icon box (28.8dp in the 44dp row); icon follows the IME action (Send/Go/Search/Done) when the editor supplies one |
**Balloon preview** (letters): 56×64dp above key (clamped to screen), radius 12, 28sp legend; hidden for password fields/optionally off. Space shows language name 12sp (fades 1.5s) and first-use hint "Slide to move cursor". Backspace/Shift show no balloon.

## 8. Popups & menus (all in the overlay region above the keyboard, never clipped)
| Popup | Layout | Items | Interaction |
|---|---|---|---|
| Letter long-press | single row (≤6) or 2 rows (≤12), item 44×52dp | PFM icon first (accent tint), then symbols, then accents | glide + release; label bubble over item; tick haptic per item |
| Period hold | 2×4 grid, 48×48dp items | 8 punctuation | glide-select |
| Comma hold | 2×5 grid, 44×48dp | 10 recent emoji (28dp) | glide-select |
| Space Smart Menu | 2×4 grid of icon tiles 56×56dp, radius 16 | language, dictate, date/time, calculate, last clip, snippets, rewrite, fix word | icon-only; label bubble under finger |
| Enter menu | vertical list 4 icon rows 48dp | newline, send, reaction, pre-send check. Stage 4 ships the context-valid subset (newline, submit, done, next field, dismiss — D-54); reaction + pre-send check arrive with XW01/XS01 |
| Delete (glide) | no popup; selection highlight in host + "Undo" chip in R3 | | |
| Shift Command mode | keycap morph overlay (no popup) | | |
| Row Switcher | 3 toggles in a 168×56dp pill | | |
Popups: `popupBackground`, 6dp shadow, selected item scale 1.15 + accent outline; dismiss on up outside; Back closes.

## 9. 123 layer, Tools Strip, Symbol Hub entry
123 layer keeps R4 digits; R5–R7 symbols per spec §4.12; key `ABC` returns; `#+=` toggles page 2; the `#` symbols key long-press = lock layer. **Tools Strip** (R2 in 123) icons 22dp: `draw` `edit_note` `document_scanner` `qr_code_scanner` `calculate` `currency_exchange` `straighten` `mood` `face` `bolt` `emoji_symbols` `code` `dialpad` `password` `schedule` `music_note`; horizontally scrollable; first launch shows a 1-time hint bubble.

## 10. S-Panel — anatomy & dimensions
```
 ┌────────────────────────────────────────────┐ 12dp side margin, 8dp above keyboard
 │ ═══ handle (32×4, 48dp hit)                │
 │ [icon Translate  EN→FR ▾] [🛡 Local] ▤ ⤢ ✕ │ header 40dp
 │ ● ○ ○ (discussion dots)                    │ 12dp (hidden when 1 page)
 │ ┌────────────────────────────────────────┐ │
 │ │  CONTENT CANVAS (module renderer)       │ │ scrolls; min 96dp, grows to cap
 │ └────────────────────────────────────────┘ │
 │ [Insert] [Replace] ⧉ ⤓ ⤴ ↶ ⋯              │ result actions 44dp (icons + 1 primary text button)
 │ [＋] [ text… up to 3 lines          ][🎤][➤]│ prompt bar 48→96dp
 └────────────────────────────────────────────┘
```
Width = screen − 24 (387dp). Heights: **Peek** 56 (header + 1 line) · **Expanded** 112–152 base, grows to cap · **Focus** up to cap · cap default 40% of screen height (20–60%); auto-correction per spec §5.3. **Minimized** = 40×40 reopen chip (module icon) at panel corner.
Primary result action is a filled tonal text button ("Insert"/"Replace"); secondary are 40dp icon buttons (hit 48dp). Privacy chip: pill 22dp, `shield` Local / `cloud` Cloud + provider name on tap.
**Transparency:** background alpha 88% default (20–100%), cards 96%; blur radius 24 (API 31+); contrast guard scrim; Reduce Transparency → opaque.
### 10.1 Prompt bar
Expanded: ＋ (40dp) | field (min 48dp, auto-grow to N lines, default 3 ≈ 96dp, then scroll; 16sp; placeholder = module-specific: "Ask or search…", "Translate…", "Calculate…", "Define…") | mic (40dp) | send (40dp filled `arrow_upward`; disabled when empty; `stop` while generating). Typing target indicator: 2dp accent outline on the bar when it is the active destination + chip "Typing to: Prompt".
**Collapsed:** 48×48dp rounded square (radius 14), `spanelSurface` @ 94% + 1dp outline, glyph = current module icon with a small `edit` badge; sits at the bottom corner of the panel (right by default, left in left-handed mode); expand 160ms (width grows leftward), auto-collapses after idle (default 3s when empty; setting). Tap, typing, or module start expands; swipe-down on it collapses immediately.
＋ menu (icon sheet 4×2): `add_photo_alternate` image · `document_scanner` camera OCR · `attach_file` file · `content_paste` clipboard · `text_select_start` selected text · `edit_note` draft · `mic` voice note · `draw`.
### 10.2 S-Panel states & motion
Open: translateY 16dp + fade 200ms; resize: height anim 200ms; discussion page-turn 220ms with edge shadow (cross-fade in reduce-motion); loading: ≤100ms ack, 2dp indeterminate bar under header + skeleton text lines (no shimmer under reduce-motion); stale responses discarded silently.
### 10.3 Result cards
Answer card (radius 16, 14dp padding, text 16/24, source chips 28dp) · Diff card (inline red/green with strike + underline, not color-only; protected spans lock icon) · Translation card (source collapsed line + target large text, alternatives chips, back-translation toggle) · Definition card (headword 20sp, IPA, POS chips, senses, audio `volume_up`) · Calc card (expression, big result 28sp, history list) · Clip card (§12) · Table card (horizontal scroll) · Chart card (plot 160dp tall) · Error card (icon, cause, Retry + local alternative).

## 11. Menu sheet (☰)
Full-width sheet in S-Panel: top **command search field** (48dp, `search`, placeholder "Search tools, settings, actions…", mic) → **My Bench** (single row of up to 12 icon tiles 56dp, user-curated — see 26§1) → **Stations** (the 18 Stations in `26_WORKSHOP_SYSTEM.md`, only enabled ones shown by default, "+ more Stations" opens the full list with previews) each a horizontally scrolling icon-tile row (tile 64×72: 28dp icon + 12sp one-line label — labels allowed here because it is a discovery surface; Label mode "Icons only" hides them after the user taps "Hide labels") → **Quick toggles** (chips: Incognito, One-handed, Floating, Battery saver, Kids, Hide AI) → footer (Settings, Hide keyboard, Help). Result list while searching shows tool/action/setting rows with the binding ("Select all · Shift-hold+A").

## 12. Module UI specs (S-Panel content)
| Module | Layout (top→bottom) | Primary controls | States |
|---|---|---|---|
| **AI** | context line ("Selected text · 124 chars" or "Draft") · mode chips `Correct · Improve · Generate` · result stream card · diff toggle | chips, Try again `refresh`, tone `tune` menu, length slider (Short↔Long) | empty: greeting once then 3 smart starters ("Fix grammar", "Make friendlier", "Summarize") · loading · preview · applied (Undo snackbar 6s) · error |
| **Translate** | language bar `[EN ▾] ⇄ [FR ▾]` (chips 40dp) · source preview (1 line, tap to edit) · target card · alternatives chips | swap, mic, speaker, copy, Insert/Replace, formality chip, glossary | pack-missing (download card w/ size) · offline OK (badge) · mixed-language · stale discard |
| **Search** | provider chips (`Web` `Wikipedia` `Images` `Contacts`) · result cards (title, domain, snippet, date) · "Open in browser" | prompt bar | first-use privacy notice sheet · private-session badge · no results |
| **Calculator** | display (expression 16sp / result 28sp) · history strip · mini keypad toggle `dialpad` | Insert result, Copy, Pin | error "Can't evaluate" with caret position |
| **Currency/Units** | amount field · from/to chips · swap · result large · rate line "1 EUR = 655.96 XAF · ECB-style source · 2h ago" · favorites | offline badge + staleness | |
| **Dictionary** | headword + IPA + audio · POS tabs · definitions · synonyms chips · examples · "Save" | language selector | not found → suggestions |
| **Clipboard** | search field `search` · tabs `Pins · Recent · Folders · Trash` · list of clip cards · multi-select bar | see below | empty states per tab |
| **Glance** | 2×3 widget tiles (time/date, weather, compass dial, WPM, words/sentences, goal) | tile tap → detail | permission tile for weather (location) |
| **Dialer** | number display · 3×4 pad (T9 letters) · contact search · favorites chips · call `call` FAB (48dp, accent) | | permission rationale · USSD tab |
| **Drawing** | canvas (rounded, theme bg) · tool rail (pen/marker/eraser/color/width) · undo/redo · mode toggle `Handwrite · Sketch · Equation` · candidate strip | insert text / send image | model download state |
| **Markdown** | header [✕ | Markdown | ⇩ Insert] · buffer · preview · layout toggle (buffer/split/preview) | per MD spec | draft restored chip |
| **Universal Library** (CR-0011/ADR-0010: replaces "Symbol Hub full-screen over keys"; opens inside the IME at the keyboard rows, stable outer height, host composer never moves) | header [✕ | two-tab switcher `Characters & Symbols ⇄ Visuals & Expressions`] · search bar · top tabs `⭐ 🕐 🔍` · category chip rail · virtualized grid (44dp cells, density modes later) · `keyboard` return | long-press variants/favorite (in-panel detail; overlay ownership per ADR-0008) | entry: R8 index 0 → Characters tab, index 2 → Visuals tab |
| **OCR/QR** | live camera (rounded 16) · crop box handles · shutter · result sheet | Insert, Copy, Translate | permission rationale |
| **Snippets/Notes/Library/Tasks** | search · list rows 64dp · FAB `add` | | empty states |
| **Voice overlay** | waveform (24 bars) · partial text · timer · pause/stop/cancel icons 56dp | | on-device/online label |
| **Selection panel** | selected text preview (2 lines) · 3 contextual action chips · "Ask Sanskript…" field · More `more_horiz` | | |
### 12.0 Calculator keypad panel (toolbar `calculate`; bimanual contract, CR-0005)
When the toolbar calculator icon opens the panel, it replaces the keyboard rows with a display block + keypad (S-Panel Calculator module stays the full/history surface). Layout follows the **bimanual two-hand alternating flow** — see CR-0005 for the full contract and ADR-0004 for the decision:
- **Display block** (top, surface card): close ✕ · DEG/RAD chip · M chip (only when memory holds a value; tap → Memory page) · radix chip (only when ≠ DEC; tap → Prog page); right-aligned expression line with live evaluation and a 28sp-class result; errors show "Can't evaluate" in danger color plus a `^` caret under the offending character (docs/25 `AMBIGUOUS_INPUT`).
- **Keypad 8×4** — `L1 L2 | N1 N2 N3 | R1 R2 R3`:
  `( ± | 7 8 9 | ) ⌫ C` / `− ^ | 4 5 6 | × ans ↵` / `+ √ | 1 2 3 | ÷ % =` / `⇧ fn | 0 00 . | S⇔D rand =(tall rows 3–4)`.
  Center numpad is equidistant from both thumbs; `( )` and `− ×`, `+ ÷` are mirrored thumb pairs; ⌫/C/↵/= stay grouped in the right-hand action zone; `↵` inserts the evaluated result into the field and closes; `=` is the coral accent tall key.
- **⇧ one-shot** (left thumb): swaps the left flank to `x² 1/x / x³ ʸ√x / ∛ abs` until the next key (Casio-style), then reverts.
- **fn drawer** (left thumb): pages over the keypad, display stays visible — Trig, Math, Stats, Calc, Mat, Fin, Units, Memory, Prog, Frac, Set, History. The 12-tab strip scrolls horizontally; taps switch pages, a drag scrolls without activating a page, and changing pages reveals the active tab. Tabs retain at least 45dp width on a 320dp content width. Page contents: Trig (sin/cos/tan and inverses, sec/csc/cot and inverses, hyperbolics and inverses); Math (ln/log/exp/10^, π/e/τ/φ/γ/C/h/G/NA, !/nPr/nCr/mod/gcd/lcm/rand/round/floor/ceil/trunc); Stats (sum/mean/median/mode/stdev/stdevp/var/varp/count/min/max, abs/conj/re/im/arg, not); Calc (deriv/int/Σ/∏/solve/roots/linsolve/linreg/corr/pchg); Mat (matrix/vector literal help, det/inv/transpose/dot/cross/norm); Fin (si/ci/fv/pv/pmt/bal/npv/irr; rate is percent per period); Units (convert and unit names grouped by dimension); Memory (MC/MR/M+/M− with live readouts); Prog (DEC/HEX/BIN/OCT radix, AND/OR/XOR/NOT/«/», 0x/0b/0o + A–F); Frac (S⇔D, a/b, mixed separator, direct display forms); Set (6/10/12/15/20 significant digits and HALF_UP/HALF_EVEN/DOWN/UP); History (scrollable tape; tap inserts result, long-press restores expression). Drawer labels shrink to fit; scroll remains inside the content region below the tab strip.
- State (expression, ans, memory, history, DEG/RAD, radix) is session-scoped RAM in the IME process; closing the panel clears it; nothing is persisted or logged (docs/PRIVACY_DATA_MAP: no new flows).

### 12.1 Clip card (Clipboard module)
Card radius 16, padding 12: title (15sp medium, 1 line) · body preview (2 lines 14sp; rich preview with bullets/heading styling) · meta row (type icon, "142 chars · 24 words · 2h ago", expiry badge `schedule` "Expires in 6d" / `all_inclusive` forever) · **⋮ more button at the upper-right** (40dp) · pin `push_pin` toggle · tap = paste (default profile), long-press = multi-select. ⋮ menu items (icon + label, labels allowed in menus): Edit title · Pin duration… · Move to folder · Tags · **Metadata** · Copy · Copy as… (Rich/Markdown/Plain) · Re-copy · Export (DOCX/PDF/MD/TXT/HTML) · Translate · Summarize · Delete. Sensitive clips: masked preview + `lock`.

## 13. Feedback mapping (UI event → sound / haptic / visual)
letter tap (key sound class, tick) · space/delete/enter/shift (class sounds) · command armed (arm tick, accent) · long-press open (soft click, popup) · popup detent (tick per item) · autocorrect applied (autocorrect sound, subtle haptic, chip) · undo (undo sound) · error (error sound, double tick, chip) · send (send sound, confirm haptic) · copy/cut/paste · caps on/off · clip saved · voice start/stop · AI done · translate done. Each independently toggleable; visual alternative always present.

## 14. Dark/light/AMOLED/high-contrast rules
Every component defined in tokens; high-contrast theme adds 2dp key borders and underlines for links/active icons; AMOLED uses #000000 background with keys #121212; ensure 3:1 for non-text UI boundaries; icons never lose fill-state cue.

## 15. Accessibility on the keyboard UI
TalkBack: keys are virtual nodes announcing label + state + hint ("Select all, Shift-hold plus A"); touch-explore previews then double-tap/lift-to-type per system setting; R3 suggestions focusable; popups reachable via custom actions ("Show alternatives"); S-Panel order = header → content → actions → prompt; announcements for mode changes ("Command mode on"); large-key mode ≥56dp keys; Switch Access scanning groups per row.
