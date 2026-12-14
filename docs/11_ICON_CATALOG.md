# 11 — ICON CATALOG (icon-first UI)
**Owner rule (v1.1): the Toolbar (R1), Editorial row (R2), Tools Strip, S-Panel action bars and Space Smart-Menu show ICONS, not words.** Words remain only where they ARE the content (suggestions, translated text, language codes like `EN→FR`, numbers, previews, Settings screens).

## 1. Rules
1. **One icon set:** Material Symbols (outlined, weight 400, grade 0, optical size 24, FILL axis used for state). Agent must verify each name exists in the current Material Symbols release; if a name is missing, pick the nearest or draw a matching custom vector and record it in `icons.json` (`source: "custom"`). Custom brand glyphs: Sanskript cursor mark, S-Panel, Command-mode, Markdown `M↓`.
2. **Sizing:** glyph 24dp (22dp inside 40dp-high R1/R2 rows), touch target ≥48×40dp horizontally-padded (never < 40dp high in the compact rows; extend hit area into neighbors without overlap), 8dp min gap. Stroke/weight consistent with key text weight.
3. **State without color alone (IC04):** inactive = outlined; active/on = **filled variant + 4dp indicator dot under the icon + accent tint**; disabled = 38% opacity + no ripple; busy = indeterminate ring replacing the glyph; badge = count dot (e.g., clipboard pending).
4. **Discoverability:** long-press (or hover/TalkBack focus) shows a **label bubble** (action name + current binding, e.g., "Select all · Shift-hold+A"); during glide-select in popups the label of the item under the finger floats above it. First-use hint once, dismissible, never repeated.
5. **Accessibility:** every icon has `contentDescription` from `strings.xml` (localized ×21); state described ("Calculator, on"). Settings → *Label mode* (ST05): **Icons only (default) / Icons + small labels / Text only** (for low-vision/cognitive needs and large-key mode).
6. **Single source:** `icons.json` entries `{actionId, iconId, filledIconId, source, labelKey, descKey}`; the ActionRegistry references `iconId`; **build fails** if an action shown in R1/R2/Tools Strip/menus lacks icon + label + description (IC03). Golden screenshot tests for every icon in light/dark/AMOLED/high-contrast at font scale 1.0 and 2.0.
7. Theme tokens color icons (`toolbarIcon`, `accent`, `onAccent`); icons never hard-code colors. RTL: mirror directional icons (undo/redo, arrows, send) but not non-directional ones (search, mic).

## 2. Row 1 — Toolbar defaults and catalog
**Default R1 (5 icons, left→right): `menu` · `content_paste` (Clipboard) · `auto_awesome` (AI, center hero) · `translate` · `mic` (far-right).** Alternates for flexible slots: `search`, `calculate`, `mood`, `bolt`, `menu_book`, `draw`.

| Action | Icon (Material Symbols name) | Notes |
|---|---|---|
| AI assistant | `auto_awesome` | filled when AI panel active; subtle, not "sparkle logo" |
| Clipboard | `content_paste` (badge for pending) | opens Clipboard module |
| Web search | `search` | **magnifying glass** (owner); filled+dot when search mode on |
| Microphone | `mic` (`mic_off` when denied) | recording → pulsing-free filled + timer chip |
| Translate | `translate` | header chip shows `EN→FR` |
| **Menu** (far-left anchor) | `menu` | opens Menu sheet (command palette + all tools) |
| Calculator | `calculate` | |
| Currency converter | `currency_exchange` | |
| Unit converter | `straighten` | |
| Dictionary | `menu_book` | |
| Emoji | `mood` | |
| GIF / sticker / meme | `gif_box` (fallback `sticky_note_2`) | |
| Kaomoji | `face` | |
| Symbol Hub | `emoji_symbols` | same as ☺ key |
| Markdown | custom `markdown` glyph | `M↓` |
| Drawing | `draw` | |
| Handwriting | `edit_note` | |
| Camera OCR | `document_scanner` | |
| QR scanner | `qr_code_scanner` | |
| Snippets | `bolt` | |
| Notes | `sticky_note_2` | |
| Tasks | `checklist` | |
| Dialer | `dialpad` | |
| Contacts | `contacts` | |
| Date / time insert | `schedule` | |
| Calendar insert | `event` | |
| Weather | `partly_cloudy_day` | |
| Compass | `explore` | |
| Typing stats | `speed` | |
| Password generator | `password` | |
| OTP / autofill | `pin` | |
| Theme quick switch | `palette` | |
| Incognito | `visibility_off` | active = filled + dot + R3 chip |
| One-handed | `pan_tool` or custom hand glyph | |
| Floating keyboard | `open_in_full` | |
| Battery saver | `battery_saver` | |
| Kids mode | `child_care` | |
| Language switch | `language` | |
| Read aloud (TTS) | `volume_up` | |
| Tone | `tune` | |
| Grammar | `spellcheck` | |
| Summarize | `summarize` | |
| Sound board *(Delight Station — off by default)* | `music_note` | |
| Secret code *(Delight Station — off by default)* | `enhanced_encryption` | |
| Library | `bookmarks` | |
| History | `history` | |
| Hide keyboard | `keyboard_hide` | |
| Settings | `settings` | |
| Command palette | `search_check` or `manage_search` | |

## 3. Row 2 — Editorial row (page A / B / C)
| Action | Icon |
|---|---|
| Undo | `undo` |
| Redo | `redo` |
| Select all | `select_all` |
| Cut | `content_cut` |
| Copy | `content_copy` |
| Paste | `content_paste` |
| Paste plain | `content_paste_off` (or `format_clear`) |
| Case cycle | `match_case` (fallback `text_fields`) |
| Find & replace | `find_replace` |
| Bold | `format_bold` |
| Italic | `format_italic` |
| Strikethrough | `format_strikethrough` |
| Monospace/code | `code` |
| Word select | custom `select_word` (or `text_select_move_forward_word`) |
| Line select | custom `select_line` |
| Heading | `title` |
| Bullet list | `format_list_bulleted` |
| Number list | `format_list_numbered` |
| Quote | `format_quote` |
| Link | `link` |
| Date | `calendar_today` |
| Time | `schedule` |
| Snippet | `bolt` |
| Dev page: Esc / Tab / Ctrl / Alt / Del / Home / End / PgUp / PgDn | key-caps with **short glyph labels** `esc`, `⇥` (`keyboard_tab`), `ctrl`, `alt`, `⌦` (`backspace` mirrored), `⇱` (`first_page`), `⇲` (`last_page`), `⇞` (`keyboard_double_arrow_up`), `⇟` (`keyboard_double_arrow_down`) — keycap legends are conventional symbols, acceptable |
| Page switch (dots) | pager dots, `chevron_right` |

## 4. Keys and system controls
| Key | Icon |
|---|---|
| Shift / Caps | `arrow_upward` / `keyboard_capslock` (filled when on; underline dot = caps lock); Command-mode shows `bolt` overlay on keycaps |
| Delete | `backspace` |
| Enter variants | `keyboard_return` (newline), `send`, `search`, `arrow_forward` (Go/Next), `check` (Done) — follows IME action |
| Space | `space_bar` hint on long idle only; otherwise language label small |
| Symbol Hub | `emoji_symbols` (☺ key) |
| 123 / ABC | text legends `123` / `ABC` (universal) |
| Arrows R9 | `keyboard_arrow_left` / `keyboard_arrow_right` |
| Close / Back | `close` / `arrow_back` |
| S-Panel size | `open_in_full` / `close_fullscreen` |
| S-Panel collapse | `expand_more` / `expand_less` |
| Prompt ＋ / mic / send | `add` / `mic` / `arrow_upward` (send), `stop` while generating |
| Discussion pager | `chevron_left` / `chevron_right` |

## 5. Command-mode keycap morph (Shift-hold)
Each letter keycap temporarily shows its function icon (A `select_all`, B `format_bold`, C `content_copy`, D `backspace` fwd, E `last_page`, F `find_replace`, G `spellcheck`, H `first_page`, I `format_italic`, J `swap_vert`, K `push_pin`, L `select_line`, M markdown glyph, N `keyboard_double_arrow_down`, O `dock_to_bottom`/S-Panel glyph, P `content_paste`, Q `cancel`, R `auto_fix_high`, S `search`, T `translate`, U `keyboard_double_arrow_up`, V `content_paste_off`, W `select_word`, X `content_cut`, Y `redo`, Z `undo`). Small letter remains at corner for orientation.

## 6. Space Smart Menu (hold) — 2×4 icons
`language` switch · `mic` dictate · `schedule` date/time · `calculate` calculate · `content_paste_go` last clip · `bolt` snippets · `auto_fix_high` rewrite/tone · `spellcheck` fix last word. Label bubble follows the finger.

## 7. Enter long-press — icons
`keyboard_return` new line · `send` send · `add_reaction` send + reaction (❤️🔥👍 sub-popup) · `rule`/`fact_check` pre-send check.

## 8. Acceptance (IC01–IC05)
Screenshot tests show no text labels in R1/R2/Tools Strip (except dev-page legends and conventional keycap legends); label bubble appears ≤ 500ms on long-press; TalkBack reads "<action>, <state>, <binding>"; Label-mode switch changes all rows live in the preview; golden tests for all icons × 4 themes × 2 font scales; icons.json lint passes.
