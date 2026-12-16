# 01 — SANSKRIPT PRODUCT SPEC (the owner's brief, resolved and complete)

Platform: **Android only** (minSdk 26; targetSdk = the level Google Play requires at submission — verify). Kotlin. Companion app + IME in one APK/AAB. iOS is out of scope (keep domain logic pure-Kotlin so it can be ported later).

## 1. Identity
- Name **Sanskript™** (verify trademark/domain: HUMAN_ACTIONS). Tagline **"Every script. Still yours."** Promise: *You remain the author. Sanskript helps you find the words.* (source D2). Master tagline "Type. Think. Do." is retired.
- Personality: intelligent, premium, human, precise, confident, quiet. Never playful-childish, robotic, or "AI-sparkle". Voice examples: "Make this clearer." "Your original is still here."

## 2. Product principles (all binding)
Typing first (offline, no account) · local first · user control (no unrequested replacement/sending/recording) · progressive disclosure · stable muscle memory (QWERTY geometry preserved; pinned controls never move) · reversible (preview, diff, exact undo) · honest intelligence · privacy transparency · accessibility foundational · no dead ends (one-step return to typing; Back works everywhere) · "alive, not annoying" (no unsolicited popups, dismissed hints never return).

## 3. Keyboard anatomy — 9 supported rows; six-section Balanced default
| Row | Name | Content | Balanced default |
|---|---|---|---|
| R1 | **Toolbar — ICONS ONLY, 7 icons by default** | Menu · Clipboard · Translate · AI assistant · Calculator · Search · Microphone, in that order | Yes |
| R2 | **Editorial row — ICONS ONLY** | Undo · Redo · select-all · Cut · Copy · Paste · case-cycle · find/replace · bold/italic · cursor tools (paged) | Optional |
| R3 | **Smart row** | Suggestions, autocorrect feedback, punctuation/emoji predictions, OTP/calc/date chips, inline autofill | Optional |
| R4 | **Dedicated number row** | 1 2 3 4 5 6 7 8 9 0; long-press alternatives remain available | Yes |
| R5 | Letters row 1 | Q W E R T Y U I O P (active layout's top row) | Yes |
| R6 | Letters row 2 | A S D F G H J K L (active layout's home row) | Yes |
| R7 | Letters row 3 | Shift/Caps Lock · Z X C V B N M · Backspace | Yes |
| R8 | Bottom row | **Symbol Library · Comma · Emoji · Space · Sparkle/AI · Period · Enter** | Yes |
| R9 | Arrow row | Left and right cursor arrows; center intentionally empty | Optional |

Rules:
- R1–R3 remain independently available through the **always-visible 14dp handle strip**: tap → Row Switcher, swipe down = collapse, swipe up = restore; dots show collapsed optional rows. Balanced starts with R2 Editorial and R3 Smart hidden. Its default composition is exactly six sections: R1, R4, R5, R6, R7, R8. R2/R3 and R9 remain available in Comfort/custom row settings; the number row is on in Balanced. Prediction/autocorrection continue to run when R3 is hidden. 123 layer may temporarily reveal R2 as the Tools Strip (§4.12).
- Row heights (starting tokens, user-scalable 70–130%; exact geometry and totals in 18_UI_SPEC §2): R1 40dp, R2 36, R3 40, R4 38, R5–R7 44 each, R8 44, R9 30 + 14dp handle strip. Baseline totals including handle, gaps, and bottom padding: Comfort 415dp, Balanced 305dp (R2/R3/R9 hidden), Minimal 339dp, Focus 299dp. Landscape keeps R1 and R4 visible; it auto-collapses R2/R3 and hides R9.
- Letter rows come from the active **layout JSON** (QWERTY/AZERTY/QWERTZ/Dvorak/Colemak/Workman/Cyrillic/Arabic/Indic/…); "Q to P" is the QWERTY default only. Physical key geometry (x,y,w,h) in the layout drives proximity logic.
- R9 center is a deliberate dead zone (protects the system gesture-bar area from accidental taps). Optional hide-pill there is OFF by default (see decisions log D-12).
- Back press order: close popup → close Symbol Hub/Markdown/Drawing → collapse S-Panel overlay → hide keyboard.

## 4. Key behaviors (single source of truth: `ActionRegistry`; docs screen is generated from it)

### 4.1 Shift / Caps Lock (R7 left)
- Tap: one-shot shift. Double-tap: Caps Lock (underlined icon). Tap while Caps: off.
- With a text selection: tap cycles **lower → UPPER → Capitalized/Title** (D1, D3).
- **Hold (≥ T1 = 250ms, setting 150–600)**: enters **Command mode** (see 4.2). Release without executing a command ≥ T2 (500ms) → toggles **Caps Lock** ("pressed and maintained = caps lock").
- Hold-Shift behavior setting: *Both (default) / Caps only / Commands only*.
- Fast two-thumb capital (letter pressed within T1 of shift-down) = normal capital letter.

### 4.2 Command mode (Shift-hold chords)
When armed: Shift turns accent color, haptic "arm" tick, all letter keycaps morph to command glyphs (live hint). Pressing a letter runs its **Power Function (PFM)** from the table below; letters with no function behave as capitals. Esc/Q or lifting Shift exits.

### 4.3 Power Function Map (PFM) — also the FIRST item in each letter's long-press popup (owner requirement), then secondary symbols, then accents
Execution order for actions: `performContextMenuAction` / `setSelection` / `sendKeyEvent(META_CTRL)` with fallbacks.
| Key | Primary function | Extra popup items (shown after primary) |
|---|---|---|
| A | **Select All** (owner) | Select line |
| B | Bold wrap (destination-aware: `*x*` WhatsApp, `**x**` Markdown) | Strikethrough |
| C | **Copy** (owner); no selection → auto-select word then copy | Copy as Markdown |
| D | Forward **Delete** (Del) | Delete word fwd |
| E | **End** (line end) | Doc end |
| F | Find & Replace bar (S-Panel) | — |
| G | Grammar fix (on demand) | — |
| H | **Home** (line start) | Doc start |
| I | Italic wrap | Monospace wrap |
| J | Jump doc start/end toggle | — |
| K | **Keep**: save selection to Pinned clips | — |
| L | Select line | Select paragraph |
| M | Open Markdown composer | — |
| N | **Page Down** (Next) | — |
| O | Open S-Panel (last module) | — |
| P | **Paste** (owner) | Paste plain, Paste last 5 clips |
| Q | **Esc** / cancel (closes panels, cancels composition) | — |
| R | Rewrite with AI (Improve) | Tone menu |
| S | Search selection (S-Panel web search) | Save snippet |
| T | Translate selection | Swap language pair |
| U | **Page Up** | — |
| V | Paste as plain text | — |
| W | Select word | — |
| X | **Cut** (owner) | — |
| Y | Redo | — |
| Z | Undo | — |
Number-row long-press: symbol first. All maps remappable in Settings → Keys & Gestures; per-key disable. Letter long-press order setting: *Function → Symbols → Accents (default)*, *Accents → Function*, *Function off*.

### 4.4 Delete (R7 right)
Tap: delete 1 grapheme cluster (emoji/ZWJ/combining safe); if selection exists, delete it; if last action was an autocorrect, first tap **reverts the correction** (Correction Lock: same fix not re-applied). Hold: repeat, accelerating; after 1.2s deletes word-by-word. **Swipe left (glide-delete):** live-highlights text by word (further = sentence), release deletes, slide back shrinks selection, drag to origin cancels; "Undo" chip appears. **Swipe up:** undo last deletion. **Swipe down:** forward-delete. Shift+Delete: delete word. After glide-typing a word, Backspace deletes last letter (default) or whole word (setting). All remappable.

### 4.5 Enter (R8 right)
Tap: IME action from `EditorInfo.imeOptions` (Send/Go/Search/Next/Done/newline) with matching icon/label. Long-press popup (glide-select): **New line** (forces `\n`/Shift+Enter where Enter sends), **Send/Action**, **Send with reaction** (❤️ 🔥 👍 appended then send), **Pre-send check** (AI tone/typo check, opt-in). Swipe up = new line. Swipe down = done/hide keyboard (threshold 48dp). Never auto-send without an explicit tap. Shift+Enter (shift one-shot or caps lock armed) inserts a newline without submitting (D-53); Command mode exits cleanly and Enter behaves normally. Only context-valid actions appear in the popup; an editor with no action gets a real `KEYCODE_ENTER` event, never an inferred Send.

### 4.5b Space
Tap: space. Double-tap: ". " (setting). **Swipe horizontally (> 8dp slop): trackpad cursor** (character; slow-drag fine, fast = coarse; vertical drag moves lines). **Hold without moving (350ms): Smart Menu** (2×4 glide-select): Switch language · Dictate · Insert date/time · Calculate selection/number · Paste last clip · Snippets · Rewrite/Tone · Fix last word. Slop distinguishes the two; Arbiter test required.

### 4.6 Period `.` (R8, sixth key) — hold: **8 most-used punctuation, 2 rows × 4**, glide to select, release inserts. Defaults `? ! , : ; ' " …`, adaptive to the user's top-8 over 30 days, language-aware (¿ ¡ ، ؟ 。 ， ！ ।). Swipe-up quick = `?`. Swipe from `.`/`,` onto Space = punctuation + space + next-capital (D3).
### 4.7 Comma `,` (R8, second key) — hold: **10 most recent emojis, 2 rows × 5**, glide-select (defaults to popular until history exists).
### 4.8 Arrows (R9) — tap: ±1 char; hold: repeat then word-wise; with Shift-held or "select" toggle: extends selection; works across bidi (logical direction in RTL).
### 4.9 Letters — tap, glide typing, long-press popup (4.3), optional swipe-up/down for secondary symbol (OFF by default; conflicts with glide, Arbiter handles), touch-down commit option (uses composing region to remain undoable/replaceable).
### 4.10 Symbol Library and Emoji (R8, first and third keys)
*Amended by CR-0011/ADR-0010 (2026-12-16) per `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md`: the two keys open the two primary libraries of one shared, stable-height `UniversalLibraryPanel` inside the IME surface — never a merged picker.* The first key opens **Characters & Symbols** (Unicode-driven text: scripts, math, Greek, currency, punctuation, fractions, superscripts/subscripts, arrows, technical symbols, decorative characters, special typography). The third key opens **Visuals & Expressions** (official emoji + sequences, kaomojis, text emoticons, text art; stickers/GIFs arrive with SY08/SY11). Kaomojis and text emoticons live in Visuals & Expressions, not here. A two-tab switcher in the panel header moves between libraries without closing. The adjacent keys are Comma (second), Space (fourth), Sparkle/AI (fifth), Period (sixth), and Enter (seventh). Long-pressing the Symbol Library key retains the keyboard/language picker entry point. The full library integrations remain gated by their SY registry implementation; the key labels/icons do not imply those modules are already shipped.
### 4.11 Two-finger swipe left/right: select word-wise; up/down: select paragraph. Shake-to-undo (setting). Draw-gesture shortcuts: draw **C** copy, **V** paste, **S** save-to-pins, **X** cut, **Z** undo on the keyboard surface in Gesture Draw mode.
### 4.12 `123` layer
Primary symbols (R5: `[ ] { } # % ^ * + =` · R6: `- / : ; ( ) $ & @ "` · R7: `#+=` `. , ? ! '` ⌫). `#+=` page: `[ ] { } # % ^ * + = _ \ | ~ < > € £ ¥ • ° ± × ÷ ≠ ≈`. R4 stays digits. **Tools Strip**: while in 123, R2 becomes a scrollable strip of tool icons — Draw/Handwrite, Camera-OCR, QR, Calculator, Converter, Emoji Maker, Kaomoji, Snippets, Symbol Hub, Dev row, Dialer, Password generator, Date/Time, Secret code, Sound board. Max 20 symbols on flat layers; the rest live in the Hub (D1 constraint).
### 4.13 Letter/key hit logic
Visual key size ≠ touch target: probabilistic hit-testing (Gaussian per key, user-adaptive offsets), fat-finger mode, edge dead-zones, key-hold delay, sticky/slow/bounce keys.
### 4.14 GESTURE ARBITER (mandatory component) — priority & disambiguation
One state machine per pointer: `DOWN → (slop/time) → {TAP | LONGPRESS | SWIPE_DIR | GLIDE | TRACKPAD | CHORD}`. Rules: Space: movement>8dp→trackpad else hold 350ms→Smart Menu. Shift: hold≥T1→Command mode. Letter: horizontal-dominant multi-key path→glide; short vertical path (<1.2 keys, ≤180ms)→secondary symbol only if enabled; hold≥delay (default 300ms, 100–500)→popup. Delete: horizontal drag→glide-delete, vertical→up/down actions. Period/Comma: hold≥300ms→popup; quick up→`?`. R1/R2/S-Panel horizontal swipes only start on their own surface; never intercept glide/system edge gestures (reserve 16dp edge margins). Each pair above needs an automated touch-script test.

## 5. S-Panel (our flagship; spec derived from owner brief + master "Result Window")
**Concept:** the single workspace above the keyboard where EVERY visual result lives (AI answers, translations, search, calculator, currency, dictionary, clipboard, glance widgets, drawing, markdown preview, dialer, OCR results, diffs). It must look exceptional: same theme tokens as the keyboard (one color scheme; the two always match).
### 5.1 Anatomy (regions shown only when needed)
1 **Handle + header** (drag handle, module chip e.g. "Translate EN → FR", privacy chip Local/Cloud, history ▤, size ⤢, close ✕) · 2 **Context line** · 3 **Content canvas** (module renderer, own scroll) · 4 **Result actions** (Insert · Replace selection · Copy · Save · Share · Undo · Retry · Sources · More) · 5 **Prompt bar** · 6 **Discussion pager** (◀ ● ● ▶).
### 5.2 States: Closed · Peek (one line) · Expanded (default) · Focus (largest inline) · Minimized (small reopen chip). Vertical drag only on the handle; content scrolls normally. Persisted per module.
### 5.3 Settable size & auto-correction
User sets size: S / M / L / Custom (drag), height % cap (20–60% of screen, default 40%). **Auto size correction**: shrinks/collapses for landscape, split-screen, small displays, high font scale, tall keyboard; keeps the host caret visible using `InputConnection.requestCursorUpdates` (CursorAnchorInfo) when the app supports it; else caps height at 35%.
### 5.4 Settable transparency
Panel background alpha 20–100% (default 88%), separate content-card alpha, optional blur on API 31+ (graceful solid fallback), **contrast guard** auto-adds scrim so text always ≥4.5:1. Honors Reduce Transparency.
### 5.5 Prompt bar
Layout: `[＋]  [ text field, shows 3 lines (setting 1–8) ]  [🎤][➤]`. **Collapsed state = small rounded-corner square** (≈48dp, shows ＋ glyph/last-module icon) so the content behind stays readable; **expands** on tap, on typing in S-Panel focus, or on module-start; auto-collapses after idle (default 3s when empty; setting). ＋ menu: attach image/screenshot, camera OCR, file, clipboard item, selected text/draft as context, voice note. Mic = dictation into the bar. Send routes to the **active module** (AI→ask, Translate→translate, Search→search, Calculator→evaluate, Dictionary→define…). Empty = send disabled; generating = stop button; error = inline retry.
### 5.6 Focus model (D2)
One explicit typing destination at all times: **Host field** | **Prompt bar** | **Markdown buffer** | **Search field** | **Drawing text**. A small "Typing to: Message / Prompt" chip with accent outline on the active target; tapping switches; drafts of every target are preserved; keyboard never dismisses on switch. Implemented by `InputTarget` abstraction (no feature talks to `InputConnection` directly).
### 5.7 Discussion book (master §3.6)
Swipe right = previous discussion, left = next; ◀▶ buttons; page-slide transition with edge shadow (no text distortion); newest + swipe-left = one fresh blank discussion (never more than one blank); context isolated per discussion (except global prefs/glossary); drafts, scroll, task state restored; history list with search/rename/pin/archive/delete/export; gestures start only on non-interactive surfaces; reduced-motion = cross-fade.
### 5.8 Window technique (see architecture §2): overlay region above keyboard, `onComputeInsets` so the host does NOT resize for the S-Panel, touchable-region passthrough so the host stays tappable outside the panel/keys.
### 5.9 Module list (each = renderer + prompt router): AI, Translate, Search, Calculator/Units, Currency, Dictionary, Clipboard/Vault, Glance (time/date/weather/compass/stats), Dialer/Contacts, Drawing/Handwriting, Markdown, Symbol results, Snippets/Templates, Notes/Tasks, OCR/QR results, Diff/Selection actions, Typing stats, Settings quick-panel.
### 5.10 Selection panel (Omni Select): when text is selected the S-Panel (or R3) offers the 3 most relevant actions by object type (word/sentence/paragraph/email/URL/address/date/number/equation/code/table/message — master §4.3), a free-form "Ask Sanskript" instruction, diff preview with protected spans (names, numbers, dates, URLs, quotes), Replace/Insert below/Copy/Save/Share, exact undo.

## 6. Toolbar (R1) — 7 icons, AI at the center (owner v1.4)
**Default layout (left → right):** Menu · Clipboard · Translate · AI · Calculator · Search · Mic.
- **Anchors:** Menu is always far-left, Clipboard is always the second slot, Mic always far-right, AI always the center slot. The three flexible slots are the highest-frequency actions that are not already anchored: **Translate** (signature of a 21-script keyboard), **Calculator** (instant answers while typing), and **Search** (web + on-device lookups). Alternates offered in onboarding and Settings: Emoji, GIF, Snippets, Dictionary, Drawing, Stickers, Theme. Web search is pinned by default and still reachable from the Menu top row and long-press AI → quick-switch chips (Ask · Search · Rewrite · Translate).
- **Icon size:** the glyph box is 80% of the measured R1 row height (≈24dp on a 360dp phone, ≈27dp at 411dp) and the ink fills 10% more of that box ([`ToolbarMetrics`]); the AI lens-star sits at 82% of an accent pill that spans 88% of the row height. Enter is 1.9 key units wide with a drawn return arrow at 1.2× the standard key-icon size, in the standard function style (no fill tint).
- **One tools row:** the default preset is Balanced, so R2 Editorial is collapsed. Comfort still reveals it. The tools row itself is a single row of seven icons, not two strips.
- **Odd-count rule:** visible slots = 7 (default), 5 or 9 → AI always centered; Menu, Clipboard, and Mic stay anchored. Slot width = (usable width − 16dp) ÷ N, min 44dp (5 slots ≈ 79dp @411dp; 7 ≈ 56dp; 9 ≈ 44dp). Count is clamped to what fits the current width/font scale.
- **Extra pages:** tools beyond the visible set live on **swipe pages** of the middle zone (home page = the 7; page 2, 3… = extra tools, 3/5/7 per page, dot indicator under the row); Menu, Clipboard, and Mic never scroll away. Home page is restored after 4s idle or on tap of the dots.
- **Menu (☰):** opens the **Menu sheet** in the S-Panel: command-palette search field (top), "Pinned & recent" icon row, full categorized grid of every tool (catalog in 11_ICON_CATALOG), quick toggles (Incognito, One-handed, Floating, Battery saver, Kids, Hide AI), Settings, Hide keyboard. Semantic search ("french" → Translate, French layout, Dictionary).
- **Contextual slot (optional, off by default):** a small unpinned badge on slot 2 or 4 may temporarily suggest a relevant tool (e.g., foreign text selected → Translate); never moves pinned icons.
- Tapping an icon opens its S-Panel module (or toggles it); active modes show in the S-Panel header (calculator on, search on, currency converter on, translation `EN→FR`, dictionary on, …). Long-press any icon = label bubble; long-press AI = quick-switch chips; long-press in edit mode = reorder.
- Customization (Settings → Toolbar): choose 5/7/9, drag icons into slots, preview live; pinned anchors can't be removed but Menu/Mic position is fixed by design; reset to default.
- Optional right-end **ticker** is replaced by a Glance chip inside the Menu sheet (no clutter in R1).

## 7. R2 Editorial row (pages)
Page A: Undo · Redo · Select all · Cut · Copy · Paste · Case cycle · Find/Replace · Bold · Italic · Word/Line select. Page B **Developer**: Esc · Tab · Ctrl(latch) · Alt · Del · Home · End · PgUp · PgDn · `{ } [ ] ( ) ; < > / \ | ` ~`. Page C **Format/Insert**: heading, bullet, number list, quote, code, link, date, time, snippet. Two distinct histories: Host edit history and Sanskript operation history (master §2.7) — Undo/Redo expose both with exact snapshot diffs.

## 8. R3 Smart row
Layout `[ literal | BEST | alt ]` (center bold); only high-confidence suggestions (ambiverted policy, D2 research: suggestions cost attention); suggestion targets frozen while a finger is down; rejected candidates not re-offered; **Feedback chips**: "skt → sky ⟲ Undo", "Caps lock", "Incognito", "Private field — nothing stored" (lock icon), "Learned: 'Douala'". **Automatic punctuation suggestions**: when P(punct) ≥ threshold, chips `, . ? !` appear first; optional auto-insert (setting, off). Inline autofill (password managers) renders here via `InlineSuggestionsRequest`. Context chips: OTP from clipboard, calculation result, date/time, URL clean-up.

## 9. Text intelligence (summary; full list in registry T*)
Layout-aware proximity autocorrect (spec in 05 §TI), contextual LM, multilingual w/o switching, glide typing with proximity, next-word (3), mistake memory, thumb-heatmap hit-area learning, personal dictionary (learn after 2 uses), never-correct blacklist, per-language & per-context strength (Off / Suggest / Conservative / Balanced / Aggressive), predictive & automatic punctuation, emoji prediction, shortcuts/expansion with variables, auto-cap control, standalone "I"/contraction fixes, code mode, kids mode, battery saver.

## 10. Productivity extras (owner additions)
**Glance widgets** (S-Panel Home + toolbar ticker): time, date, weather (coarse location), compass (heading ° + N/NE/E…, true/magnetic), typing speed (WPM live), words typed, sentences, characters, accuracy %, daily writing goal/streak, battery, world clocks, sunrise/sunset (offline calc), countdown/stopwatch, char-limit meters (X 280 / SMS 160 / custom), reading time, language detected. **Dialer**: number pad + contact search in S-Panel; `ACTION_DIAL` default, optional direct `ACTION_CALL` with CALL_PHONE (confirm dialog); emergency numbers always via dialer. Full module spec in 05.

## 11. Settings (everything customizable) + LIVE PREVIEW
Searchable settings; a **pinned, collapsible live preview** (real `KeyboardView` + S-Panel instance + test text field) updates instantly on any change (theme, size, rows, toolbar, sounds test, haptics test). Sections: Appearance · Layout & Rows · Toolbar & R2 · Keys & Gestures · Typing & Autocorrect · Languages · Sound · Haptics · S-Panel · Clipboard · Tools & Glance · AI & Translate · Privacy & Security · Account & Sync · Accessibility · Backup/Restore/Reset · **Keyboard Shortcuts Documentation** (generated from ActionRegistry: every chord, long-press, gesture, with animations/examples) · About/Licenses. Reset-to-default per section and global; export/import settings JSON.

## 12. Onboarding (first run)
Splash → promise ("Every script. Still yours.") → enable IME (deep-link `ACTION_INPUT_METHOD_SETTINGS`, detect state) → select IME (`showInputMethodPicker`) → try-it field with live coach marks (rows, collapse, shift commands, space trackpad, period/comma popups, S-Panel) → choose languages (21) → pick theme (live) & row preset → privacy modes explained (Offline/Private/Cloud-assisted; no permissions asked yet) → optional sign-in (Google/Microsoft/Apple; "Continue without account") → optional import wishes (dictionary file) → "wow" moment: select sentence → proofread → preview → insert → undo → done. Skippable, resumable, permissions requested just-in-time with rationale screens. Switching-from-Gboard guidance; easy way back to previous keyboard.


## 13. ICON-FIRST RULE (owner v1.1) — binding for the whole UI
R1 Toolbar, R2 Editorial row, Tools Strip, Smart Menu, Enter menu, S-Panel action bars and header controls use **icons, not words** (full catalog + sizes + states in `11_ICON_CATALOG.md`). Words appear only where they are content (suggestions, translations, language pair `EN→FR`, numbers, previews, Settings text) or conventional keycap legends (`ABC`, `esc`, `ctrl`). Discoverability: long-press label bubble; state shown by filled icon + dot (never color alone); TalkBack descriptions; *Label mode* setting (Icons only default / Icons + labels / Text) for accessibility.

## 14. Anticipated needs — additional features included in v1.0 (agent must implement; IDs in registry additions)
Draft Safe recovery (T38) · language-switch suggestions (T39) · typing trainer (TL24) · Quick Settings tile + launcher shortcuts (TL25) · pins widget (CL20) · text-selection menu entries + share target (CL19) · hardware-keyboard/multi-window/ChromeOS adaptation (K36,K41) · command palette (SP22) · personal library (KL01) · compact Edit panel + operation history (G24) · dual-script keycap hints (K38) · height presets per hand/orientation (K40) · skin-tone/gender defaults (TL26) · experience bundles theme+sound+haptics (TH12) · UX level Basic/Advanced/Custom (ST04) · per-app preferences & restrictions (ST06,PR07) · layout/config export-import (K34).

## 15. Quality bar summary
Ultra-fast (budgets 03§9), bug-free (regression test per bug, soak/fuzz), safe (privacy architecture 03§8), clean/neat/lovely (04 design system, golden screenshots), ergonomic (D2 evidence), accessible (AC*), usable (onboarding, tips, trainer, documented shortcuts).


## 16. The Workshop (v1.5)
Everything beyond the core keyboard, S-Panel and toolbar lives in 18 opt-in **Stations** (Writing Studio, Math & Finance, Language Lab, Developer Workshop, Creative Studio, Health & Wellbeing, Family, Business & Commerce, Travel & Local Life, Security & Privacy, Accessibility Workshop, Social & Community, Learning & Education, Automation & Macros, Hardware Integration, Analytics & Insights, and an off-by-default Delight Station) — full feature list, rationale, and the "My Bench" quick-access design in `docs/26_WORKSHOP_SYSTEM.md`. This is the mechanism that lets Sanskript carry 600 features while a new user still sees exactly the clean 9-row keyboard and 5-icon toolbar described in §3–6.
