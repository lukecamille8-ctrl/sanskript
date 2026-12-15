# 11 — ICON CATALOG (icon-first UI)
**Owner rule (v1.1): the Toolbar (R1), Editorial row (R2), Tools Strip, S-Panel action bars and Space Smart-Menu show ICONS, not words.** Words remain only where they ARE the content (suggestions, translated text, language codes like `EN→FR`, numbers, previews, Settings screens).

## 1. Rules
1. **One icon set:** Material Symbols Rounded (weight 400, grade 0, optical size 24, FILL axis used for state). Agent must verify each name exists in the current Material Symbols release; if a name is missing, pick the nearest or draw a matching custom vector and record it in `icons.json` (`source: "custom"`). Custom brand glyphs: Sanskript cursor mark, S-Panel, Command-mode, Markdown `M↓`.
2. **Sizing:** glyph box = 80% of the measured row height (≈24dp in the 30dp scaled R1 row at 360dp, ≈27dp at 411dp) and the drawn ink fills 10% more of that box; R2 22dp; popup icons 24dp. AI lens-star = 82% of an accent pill that spans 88% of the R1 row height. Touch target ≥48×40dp horizontally-padded (never < 40dp high in the compact rows; extend hit area into neighbors without overlap), 8dp min gap. Stroke/weight consistent with key text weight.
3. **State without color alone (IC04):** inactive = outlined; active/on = **filled variant + 4dp indicator dot under the icon + accent tint**; disabled = 38% opacity + no ripple; busy = indeterminate ring replacing the glyph; badge = count dot (e.g., clipboard pending).
4. **Discoverability:** long-press (or hover/TalkBack focus) shows a **label bubble** (action name + current binding, e.g., "Select all · Shift-hold+A"); during glide-select in popups the label of the item under the finger floats above it. First-use hint once, dismissible, never repeated.
5. **Accessibility:** every icon has `contentDescription` from `strings.xml` (localized ×21); state described ("Calculator, on"). Settings → *Label mode* (ST05): **Icons only (default) / Icons + small labels / Text only** (for low-vision/cognitive needs and large-key mode).
6. **Single source:** `icons.json` entries `{actionId, iconId, filledIconId, source, labelKey, descKey}`; the ActionRegistry references `iconId`; **build fails** if an action shown in R1/R2/Tools Strip/menus lacks icon + label + description (IC03). Golden screenshot tests for every icon in light/dark/AMOLED/high-contrast at font scale 1.0 and 2.0.
7. Theme tokens color icons (`toolbarIcon`, `accent`, `onAccent`); icons never hard-code colors. RTL: mirror directional icons (undo/redo, arrows, send) but not non-directional ones (search, mic).

## 2. Row 1 — Toolbar defaults and catalog
**Default R1 (7 icons, left→right): Menu · Clipboard · Translate · AI assistant · Calculator · Search · Microphone.** Use one coherent Material Symbols Rounded family at approximately 24–26dp optical size, equal-width slots, equal touch bounds, charcoal tint, and vertical centering. The microphone chip and glyph may be slightly larger than the other glyphs while remaining optically balanced. No permanent colored AI badge; no per-icon circles except the subtle ivory microphone chip. Catalog alternates for flexible slots: Emoji, GIF, Snippets, Dictionary, Drawing, Theme.

| Action | Icon (Material Symbols name) | Notes |
|---|---|---|
| AI assistant | `auto_awesome` | neutral charcoal by default; state accent only when active |
| Clipboard | `content_paste` | second slot; pending badge only when applicable |
| Web search | `search` | sixth slot; magnifier; active state follows IC03 |
| Microphone | `mic` | far-right; subtly larger ivory chip; recording/denied states follow capability |
| Translate | `translate` | third slot; mirrors in RTL |
| **Menu** (far-left anchor) | `apps` | opens Menu sheet |
| Calculator | `calculate` | fifth slot; same rounded icon family as the other actions |
| Currency converter | `currency_exchange` | |
| Unit converter | `straighten` | |
| Dictionary | `menu_book` | |
| Emoji | custom `squircle_face` | catalog alternate for a flexible slot | |
| GIF / sticker / meme | custom `gif_frame` (Material `gif_box` form) | catalog alternate; frame with G I F lettering | |
| Kaomoji | `face` | |
| Symbol Library | `emoji_symbols` | complete Symbols and Characters library entry point; never use a hash-only mark |
| Emoji | `sentiment_satisfied` | Emoji entry point; emoji content itself may use Unicode emoji |
| Sparkle/AI key | `auto_awesome` | after Space; no permanently oversized colored badge |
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

The R8 Symbol Library icon is an entry-point glyph only while SY01 is blocked by H-14; it does not claim that the full catalog or insertion route is available.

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
| Symbol Library | `emoji_symbols` (Material Symbols Rounded) |
| Emoji | `sentiment_satisfied` |
| Symbols layer / ABC | `numbers`; `ABC` stays a text legend |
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
