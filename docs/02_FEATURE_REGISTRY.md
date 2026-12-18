# 02 — FEATURE REGISTRY v1.1 (traceability; nothing may be dropped)
*v1.1: re-audited against all 5 attachments (see 10_TRACEABILITY_AUDIT.md); 80+ rows added in the "Additions" section at the end; icon-first rule IC01–IC05 added.*
Source codes: **U**=owner brief · **D1**=features/symbol-hub/markdown/theme doc · **D2**=brand+UX research doc · **D3**=30 wishes · **D4**=30 more wishes · **M§n**=master spec section.
Stage codes: 1 Foundation · 2 Frame · 3 Engines · 4 Interaction · 5 S-Panel+core modules · 6 Hubs & creative · 7 Customization · 8 World · 9 Onboarding/polish · 10 Inspection/release · **11 post-1.0 (only rows marked 11)**.
Agent: add a `Status` column in your working copy (`not_started|in_progress|implemented|tested|limited|blocked|deferred_post1`) + evidence link.

## K — Keyboard core
| ID | Feature | Src | Stg |
|---|---|---|---|
| K01 | Nine supported rows (R1–R9); Balanced default has six sections R1/R4/R5/R6/R7/R8, with R2/R3/R9 optional | U, CR-0004 | 2 |
| K02 | R1–R3 independently collapsible via 14dp handle strip + Row Switcher (tap), collapse-all/restore (swipe); persisted | U | 4 |
| K03 | R4 permanent ten-digit number row in Balanced; per-row visibility remains configurable outside that preset | U,D1,D3, CR-0004 | 2 |
| K04 | R5–R7 letter rows from layout JSON (not hard-coded QWERTY) | U,D1 | 2 |
| K05 | R8 order: Symbol Library, Comma, Emoji, Space, Sparkle/AI, Period, Enter; complete Symbols/Characters and Emoji destinations are SY work | U, CR-0004 | 2 |
| K06 | R9 arrows far-left/far-right, center empty | U | 2 |
| K07 | Back behavior hierarchy (popup→hub/modes→S-Panel→hide) | U | 2 |
| K08 | IME switch/globe always reachable; switch-back easy | M§2.5,M§29 | 2 |
| K09 | Field-type adaptation (text/email/URL/search/number/phone/password/code/long-form/chat) | M§2.8,D1 | 3 |
| K10 | Secure-field restricted mode + visible lock indicator + "no key logging" promise | M§2.8,D1 | 3 |
| K11 | One-handed mode (L/R) | D1,D3,M§15 | 4 |
| K12 | Split keyboard (tablet/foldable auto) | D1,D3 | 4 |
| K13 | Floating/undocked keyboard, drag+resize | D1,D4 | 4 |
| K14 | Resizable height/width/bottom padding sliders | D3,U | 7 |
| K15 | Landscape/tablet/foldable adaptive layouts | M§15 | 4 |
| K16 | Left/right-handed profiles | D1,M§16 | 4 |
| K17 | Fat-finger mode (bigger hit areas, stronger proximity) | D1 | 4 |
| K18 | Hide-keyboard action (toolbar More; optional pill, default OFF) | D4 | 4 |
| K19 | Edge dead-zone/palm rejection borders | D4 | 4 |
| K20 | Touch-down instant key trigger option (composing-region safe) | D4 | 4 |
| K21 | Per-app profiles/layouts (browser: @ .com; calculator: + −; chat: emoji) | D4,D1,M§16 | 8 |
| K22 | Layouts: QWERTY, AZERTY, QWERTZ, Dvorak, Colemak, Workman built-in | D1,D4 | 3 |
| K23 | 3×3 big-key grid mode (Thumb-Key/MessagEase style) | D4 | 6 |
| K24 | Radial gesture-wheel typing (8vim style) | D4 | 6 |
| K25 | Swipe-on-key to secondary symbol (optional, glide-safe) | D4 | 4 |
| K26 | Relocatable/quick-swap period key (? ! @) | D3,D4 | 7 |
| K27 | Custom long-press symbols per key + readable hint labels | D3 | 7 |
| K28 | Full key remap / custom layout editor (add/remove/resize/move keys) | D3 | 7 |
| K29 | Custom keycap fonts (.ttf import), per-key border toggle | D4 | 7 |
| K30 | Nav-bar/"chin" color matching, edge-to-edge | D4 | 2 |
| K31 | Zero-lag pop-up; IME first usable p95<200ms | D3,M§21 | 3 |
| K32 | Dynamic type/text scaling in all UI | M§15 | 7 |
| K33 | Emoji/glyph coverage checks (hasGlyph), font fallback stack | D1 | 6 |

## G — Gestures & key actions
| ID | Feature | Src | Stg |
|---|---|---|---|
| G01 | Shift: tap/double/hold=caps lock, selection case cycle (lower→UPPER→Title) | U,D1,D3 | 4 |
| G02 | Shift-hold Command mode with live keycap relabel + thresholds + modes setting | U | 4 |
| G03 | PFM for all 26 letters (A all, C copy, X cut, P paste, V plain-paste, …) | U,D3,D4 | 4 |
| G04 | Long-press popup order: function → symbols → accents | U | 4 |
| G05 | Delete: tap/hold/accelerate/glide-delete/swipe-up undo/swipe-down fwd-del/Shift+Del | U,D1,D3 | 4 |
| G06 | Backspace reverts autocorrect; Correction Lock; glide-word letter-by-letter option | M§2.6,D4 | 4 |
| G07 | Enter: imeOptions action, long-press menu, swipe up newline, swipe down hide | U | 4 |
| G08 | Space: tap, double-tap period, trackpad swipe, hold Smart Menu (8 actions) | U,D1,D3 | 4 |
| G09 | Period hold: 8 punctuation (2×4) glide-select, adaptive+language-aware | U | 4 |
| G10 | Period swipe-up `?`; swipe punct→space = punct+space+cap | D1,D3 | 4 |
| G11 | Comma hold: 10 recent emoji (2×5) glide-select | U | 4 |
| G12 | Arrow keys: repeat, word-wise, selection extend, bidi-aware | U | 4 |
| G13 | Two-finger swipe select (word/paragraph) | D1 | 4 |
| G14 | Shake-to-undo | D1 | 4 |
| G15 | Gesture draw shortcuts (C/V/S/X/Z) | D1 | 6 |
| G16 | Per-gesture enable/disable checkboxes; gesture lock | D4 | 7 |
| G17 | Auto-select word on Copy with no selection | D4 | 4 |
| G18 | Quick punctuation: double-space period etc. | D1 | 4 |
| G19 | Adjustable long-press delay (100–500ms) / key-hold delay | D4,D1 | 7 |
| G20 | Sticky/slow/bounce keys, motor debounce | M§15 | 7 |
| G21 | Every gesture has a visible/accessible alternative | M§15 | 4 |
| G22 | Gesture Arbiter + touch-script tests for every conflicting pair | (decision) | 4 |
| G23 | Ctrl latch sending real key events (terminal/Termux) | D4 | 4 |

## L — Layers
| ID | Feature | Src | Stg |
|---|---|---|---|
| L01 | 123 symbols layer (flat, ~20 common) | U,D1 | 4 |
| L02 | #+= math sub-layer | D1 | 4 |
| L03 | 123 reveals Tools Strip (draw, OCR, QR, calc, convert, emoji maker, kaomoji, snippets, dev row…) | U | 4 |
| L04 | Smiley key opens Visuals & Expressions tab of the shared UniversalLibraryPanel (CR-0011/ADR-0010; separate system from 123) | U,D1,M | 6 |
| L05 | Developer row (Esc Tab Ctrl Alt Del Home End PgUp PgDn + code symbols) | D4,U | 4 |
| L06 | R2 pages (Editorial/Developer/Format), swipeable, customizable | U | 4 |
| L07 | Code mode: no autocorrect, symbols accessible | D1,D4 | 4 |

## T — Text intelligence
| ID | Feature | Src | Stg |
|---|---|---|---|
| T01 | Layout-aware proximity autocorrect from physical key geometry (not letters) | D1 | 3 |
| T02 | Edit model: substitution/insertion/deletion/transposition (teh→the, missing-letter) | D1 | 3 |
| T03 | Dictionary check + sentence-context LM selection | D1 | 3 |
| T04 | Multilingual typing without switching (language-ID prior, no false flags; Pidgin) | D1,D3 | 3 |
| T05 | Contextual autocorrect ("Can you tru again?"→try) | D1,D3 | 3 |
| T06 | Learn names/slang after 2 uses; personal dictionary; never-correct blacklist | D1,D3,M§2.6 | 3 |
| T07 | Next-word prediction (3), personal | D1 | 3 |
| T08 | Mistake Memory (user-specific typo patterns, fast path) | D1 | 3 |
| T09 | Typing heat / thumb heatmap hit-area learning (invisible; no key movement) | D1,D2 | 3 |
| T10 | Glide/swipe typing + proximity-robust | D1 | 3 |
| T11 | Emoji & sticker prediction | D1 | 3 |
| T12 | Text shortcuts/expansion with variables ({date},{clipboard},{cursor}), /commands | D1,M§12.5 | 5 |
| T13 | Predictive + automatic punctuation suggestions | D1,U | 3 |
| T14 | Autocorrect modes Off/Suggest/Conservative/Balanced/Aggressive; split strength per context/app/field | M§2.6,D1 | 3 |
| T15 | Per-language autocorrect toggles | D4 | 3 |
| T16 | Standalone "I" + contraction fixes (dint→didn't) | D4 | 3 |
| T17 | Auto-capitalization control | D1 | 3 |
| T18 | Emoticon→emoji conversion (toggle) | D1 | 3 |
| T19 | Suggestion policy: confidence-based, frozen targets, diverse, no repeated rejected | M§2.6,D2 | 3 |
| T20 | Undo/Redo buttons; undo autocorrect | D1,M§2.7 | 4 |
| T21 | On-device learning only; incognito one-tap; Android no-personalized-learning flag | D1,D3 | 3 |
| T22 | App-aware tone/suggestions (casual/formal), banking: learning off | D1 | 8 |
| T23 | Contact-aware prediction (heuristic via hint text + manual context profiles; honest limits) | D1 | 8 |
| T24 | Location-aware context packs (user-defined places, coarse, on-open only) | D1 | 8 |
| T25 | Time-aware greetings | D1 | 3 |
| T26 | Smart date/time insert ("now","today","tomorrow 3pm") via entity extraction | D1,D3 | 5 |
| T27 | Battery saver mode (no haptics/animation/learning) | D1 | 7 |
| T28 | Kids mode (profanity-filtered suggestions, no clipboard/voice persistence); NOT a children-targeted app | D1 | 7 |
| T29 | Normal mode never overrides intentional slang/swearing | D3 | 3 |
| T30 | Voice feedback (speak corrections) | D1 | 7 |
| T31 | Correction Lock | M§2.6 | 3 |
| T32 | Personal dictionary import/export; backup | D3,M§29 | 8 |
| T33 | Offline translation memory (user's own translations) | D1 | 8 |
| T34 | Change-case cycling on selection (any app) | D1 | 4 |
| T35 | Keyboard Lab: typing metrics harness (WPM, error, KSPC, completion time) | D2,M§21.1 | 3 |

## SP — S-Panel
| ID | Feature | Src | Stg |
|---|---|---|---|
| SP01 | Above-keyboard overlay window via insets technique; host not resized; touch passthrough | U,M§3.8 | 2 |
| SP02 | Same color scheme/tokens as keyboard, always | U | 5 |
| SP03 | Settable transparency (+blur API31+, contrast guard, reduce-transparency) | U | 5 |
| SP04 | Settable size S/M/L/custom + automatic size correction + caret-aware | U | 5 |
| SP05 | Prompt bar: ＋ left, mic+send right, 3 lines (configurable) | U | 5 |
| SP06 | Prompt bar collapses to rounded square, expands on input | U | 5 |
| SP07 | Prompt routing to active module | U | 5 |
| SP08 | Explicit focus model / InputTarget abstraction, drafts preserved | D2 | 5 |
| SP09 | States Closed/Peek/Expanded/Focus/Minimized + handle gestures | M§3.3 | 5 |
| SP10 | Discussion book (swipe L/R, fresh page, isolation, history mgmt) | M§3.6 | 5 |
| SP11 | Gesture zones A/B/C arbitration | M§3.6 | 5 |
| SP12 | Loading/partial/error/retry states, no blank window | M§3.7 | 5 |
| SP13 | Universal result actions (Insert, Replace, Copy, Save, Share, Export, Listen, Undo…) | M§3.5 | 5 |
| SP14 | Renderers: answer, search, calc, language, diff, visual, document, clipboard, audio, skill | M§3.4 | 5 |
| SP15 | Header mode chips (calculator/search/currency/translate EN→FR/dictionary) | U | 5 |
| SP16 | Omni Select: contextual actions per object type + free-form instruction + diff + protected spans | M§4 | 5 |
| SP17 | Privacy chip Local/Cloud on every result | M§20.3 | 5 |
| SP18 | Accessibility: logical focus order, live regions, non-gesture alternatives | M§15 | 5 |

## TB — Toolbar / More
| ID | Feature | Src | Stg |
|---|---|---|---|
| TB01 | R1 = 7 icons in equal slots: Menu, Clipboard, Translate, AI, Calculator (`calculate`), Search, Mic; Material Symbols Rounded family; balanced glyph sizing and modestly larger Mic; odd visible counts 5/7/9; AI always centered; Balanced hides R2/R3; Enter remains coral and 1.9 units | U,v1.4, CR-0004 | 5 |
| TB02 | Customizable: 5/7/9 visible, swipe pages for extra tools, drag reorder into slots, live preview, onboarding "pick your two favorites" | U,v1.2 | 7 |
| TB03 | Pinned anchors (Menu, AI, Mic) stable; contextual badge only on flexible slots; long-press AI quick-switch (Ask/Search/Rewrite/Translate) | M§2.2,v1.2 | 5 |
| TB04 | Menu sheet (☰): command-palette search, pinned & recent, categorized grid of all tools, quick toggles, settings | M§2.2,v1.2 | 5 |
| TB05 | Glance chip in Menu sheet (time/WPM/weather/compass); no ticker in R1 | (addition),v1.2 | 6 |
| TB06 | Full toolbar catalog (spec §6) | U,D1,M | 5–6 |

## CL — Clipboard & Vault (spec 05 §CL)
| ID | Feature | Src | Stg |
|---|---|---|---|
| CL01 | History capture while IME active; persists across reboot; no tiny fixed cap | D3,U,M§7 | 5 |
| CL02 | User-set retention (1h…never) for history AND separate pin durations; wall-clock expiry | U | 5 |
| CL03 | Pins with search bar (FTS) | U | 5 |
| CL04 | Online auto-title (+offline heuristic title, queue) ; manual rename | U,M§7.4 | 5 |
| CL05 | Clip ⋮ menu: metadata, export/copy DOCX, delete, re-copy, chars, words, more | U | 5 |
| CL06 | Preserve HTML/Markdown structure (headings, bullets) and paste it back structured | U | 5 |
| CL07 | Folders/collections, tags, favorites, smart collections, sorts, filters | D1,M§7.6 | 5 |
| CL08 | Types (text, rich, URL, email/phone, code, table, image, file ref, audio, translation, math, note, template) | M§7.3 | 5 |
| CL09 | Sensitive handling (EXTRA_IS_SENSITIVE, secure fields, OTP excluded by default, secret detection, vault+biometric) | M§7.9 | 5 |
| CL10 | Encryption at rest (Keystore AES-GCM), blobs separate, trash/restore | M§7.5,7.9 | 5 |
| CL11 | Multi-select, ordered batch paste, stacks/projects, merge, compare, append/prepend | M§7.7,7.8 | 5 |
| CL12 | Paste plain/rich/Markdown/HTML/CSV/JSON | M§7.7 | 5 |
| CL13 | Duplicate/near-duplicate detect, related clips, versions | M§7.6 | 5 |
| CL14 | Clip actions via AI: translate/proofread/summarize/extract/redact/template | M§7.7 | 5 |
| CL15 | Storage quota + warnings + visible usage | M§7.5 | 5 |
| CL16 | Cross-device cloud clipboard (E2EE) | D1,D3 | 8 |
| CL17 | Pin-able items & multi-folder organization (Work/Family/School/Memes) | D1 | 5 |
| CL18 | Export: DOCX/PDF/TXT/MD/HTML/CSV/JSON, single/multi/collection, preview, local generation | M§8 | 5 |

## SY — Symbols Hub, MD — Markdown, DR — Drawing
| ID | Feature | Src | Stg |
|---|---|---|---|
| SY01 | UniversalLibraryPanel: shared stable-height in-IME panel, two tabs (Characters & Symbols ⇄ Visuals & Expressions), Favorites/Recent/Search, ⌨ back; entry R8 idx 0 → Characters, idx 2 → Visuals (CR-0011/ADR-0010 supersedes merged Hub tab list) | D1,U,M | 6 |
| SY02 | Data pipeline from official pinned files (UCD 18.0.0 UnicodeData/Blocks/Scripts/NameAliases/DerivedAge/EastAsianWidth/emoji-data; Emoji 18.0 emoji-test/sequences/zwj; CLDR 49 annotations) → characters.db SQLite+FTS4 (platform SQLite on minSdk 24 lacks FTS5; ADR-0010) + coverage manifests (tools/unicode_import) | D1,M | 6 |
| SY03 | Kaomoji datasets (FontVibe ~82k, kaomoji-collection ~41k) normalized/deduped; core/ascii_safe default; lazy/paginated | D1 | 6 |
| SY04 | Skin-tone/gender/ZWJ variants only on long-press | D1 | 6 |
| SY05 | Unified search w/ grouped results, debounced, prebuilt index, worker thread | D1 | 6 |
| SY06 | Favorites/Recent (50 FIFO), persisted | D1 | 6 |
| SY07 | Render safety (CJK/math font stack, needs_cjk_font warnings) | D1 | 6 |
| SY08 | Emoji/sticker/GIF/meme search & insert (commitContent; link fallback) | D1,D3 | 6 |
| SY09 | Kaomoji bar, custom emoji builder (combine 2 emoji → sticker) | D1 | 6 |
| SY10 | Sound board (local play + best-effort share), reaction shortcuts, secret code (leet/upside-down; fun only, a11y-warned) | D1 | 6 |
| SY11 | Offline GIF/sticker/kaomoji libs, tracking-free | D4 | 6 |
| MD01 | Markdown composition mode (own buffer/state, live preview, Insert raw, drafts) | D1 | 6 |
| MD02 | Safe renderer (no raw HTML, sanitized, no remote resources), tests for XSS vectors | D1 | 6 |
| MD03 | Honest toast; no fake-Unicode formatting; settings (5) | D1 | 6 |
| DR01 | Drawing panel (finger/stylus, pen/eraser/colors/width, undo/redo, clear) | U,D1 | 6 |
| DR02 | Handwriting→text (on-device ink recognition, per language) | D1,M§14.3 | 6 |
| DR03 | Sketch→image/sticker insert via commitContent / clipboard / share | M§14.3 | 6 |
| DR04 | Handwriting→equation; shape recognition; signature capture; SVG/PNG export | M§14.3 | 6 |

## TH / FB / ST — Themes, feedback, settings
| ID | Feature | Src | Stg |
|---|---|---|---|
| TH01 | ONE theme engine; all UI reads tokens; zero hard-coded colors | D1 | 1,7 |
| TH02 | Themes are JSON; adding theme = adding file | D1 | 7 |
| TH03 | 10 built-ins (Light, Dark, Midnight, Ocean, Forest, Sunset, Pastel Pink, Neon, High Contrast, System Default) | D1 | 7 |
| TH04 | **200+ generated variants** (see 04 §3) with automated contrast validation | U | 7 |
| TH05 | Custom theme from 3 colors (auto text/secondary) ; color wheel/picker, hex/RGB/HSV, eyedropper | D1,U | 7 |
| TH06 | Per-key customization (color, shape, label, size, long-press) | U | 7 |
| TH07 | Import/Export theme JSON; theme packs | D1 | 7 |
| TH08 | Instant apply, default System Default, Reset | D1 | 7 |
| TH09 | Photo/gradient backgrounds, key shapes, borders, shadows, opacity | M§16,D1 | 7 |
| TH10 | Dynamic color (Material You) option; AMOLED pure black; color-blind-safe themes | D3,D1 | 7 |
| TH11 | Eye-strain night mode (bigger keys, softer haptics) | D1 | 7 |
| FB01 | **30 key-sound packs** (5 key classes each, procedurally generated) | U | 7 |
| FB02 | 18 event feedback sounds | U | 7 |
| FB03 | Independent sound volume slider + pitch jitter, low-latency | D4 | 7 |
| FB04 | Haptics: continuous level slider, per-ms duration, per-event patterns, glide detents, fallbacks, test pad | U,D4 | 7 |
| FB05 | Familiar defaults; respects system sound/haptic settings; visual alternative | D2,M§15 | 7 |
| ST01 | Customize everything + live preview pinned | U | 7 |
| ST02 | In-settings full Keyboard Shortcuts Documentation (generated) | U | 7 |
| ST03 | Backup/restore/export/import/reset; searchable settings | M§16 | 7 |

## LG — Languages (05 §LG)
| ID | Feature | Src | Stg |
|---|---|---|---|
| LG01 | 21 languages + Pidgin + extensible language-pack system | U,D1 | 8 |
| LG02 | Scripts: Latin, Cyrillic, Arabic/Nastaliq, Devanagari, Bengali, Gurmukhi, Telugu, Tamil, Han, Kana, Hangul | U | 8 |
| LG03 | CJK engines (pinyin, kana→kanji, hangul composition), Vietnamese Telex/VNI, Indic transliteration | U | 8 |
| LG04 | RTL/bidi everywhere (keyboard, S-Panel, arrows, cursor) | M§5.2,M§15 | 8 |
| LG05 | Per-language layouts, dictionaries, LM, accents, number systems, punctuation | U | 8 |
| LG06 | UI localization into the 21 languages | U | 8 |
| LG07 | Language packs downloadable/removable with size shown; Wi-Fi default | M§32 | 8 |
| LG08 | Language ID, code-switching spans | M§5.2 | 8 |

## AI / TR / VO / SE / TL — Intelligence & tools
| ID | Feature | Src | Stg |
|---|---|---|---|
| AI01 | AI provider router: on-device → BYOK → Sanskript Cloud (optional) ; consent + Local/Cloud chip | M§19.6,U | 5 |
| AI02 | Levels Correct / Improve / Generate; never auto-replace; Replace/Insert/Copy/Undo/Try again | D2 | 5 |
| AI03 | Writing tools: proofread, rewrite, shorten/expand, tone (10+), simplify, summarize, bullets/table, subject/title, reply drafts, continue, grammar-only, custom instruction, compare/diff | M§9.2,D1 | 5 |
| AI04 | Style profile (local, inspectable) | M§9.3 | 8 |
| AI05 | Smart reply from selected message text; email/meeting/report/CV helpers | M§12 | 5 |
| AI06 | Chained transformations; personal Skills (workflow builder) | M§17 | 8 |
| TR01 | Translate modes A composer, B preview, C two-way, D selection, E voice; stable segments; request IDs | M§5 | 5 |
| TR02 | Offline packs (on-device), glossary, tone, alternatives, back-translation, pronunciation/TTS | M§5.3 | 5 |
| TR03 | Live inline translate-while-typing (preview default; opt-in replace) | D1,D4 | 5 |
| VO01 | Voice typing with spoken punctuation ("comma","new line") per language; offline where available | D1,M§6 | 6 |
| VO02 | Voice states UI (waveform, pause/stop/cancel, partials, correct words, long dictation recovery) | M§6.2 | 6 |
| VO03 | Pluggable speech engine slot (system / on-device model) | D4 | 6 |
| VO04 | Voice commands separate from dictation; confirm consequential actions | M§6.2 | 6 |
| VO05 | TTS read-aloud of selection/clip | D1 | 6 |
| VO06 | Voice note → transcript → summary → tasks | M§6.1 | 8 |
| SE01 | Search module: web (keyless providers + open-in-browser), Wikipedia, images, contacts, YouTube/Maps links; privacy notice; query minimization; private session | D1,M§11 | 5 |
| SE02 | Local search across clips/notes/discussions/snippets | M§11 | 5 |
| SE03 | Citations/freshness; never fabricate | M§11 | 5 |
| TL01 | Calculator (basic/scientific, deterministic parser, history), inline "250+350" chip | D1,D3,M§10 | 5 |
| TL02 | Unit converter (all categories) | M§10 | 5 |
| TL03 | Currency converter (timestamped, cached, offline last-rate, XAF/NGN coverage) | D3,M§10 | 5 |
| TL04 | Dictionary: definitions, synonyms, IPA, audio, conjugation, etymology, examples (structured data, not LLM-only) | M§9.1 | 5 |
| TL05 | Finance helpers (percent, discount, tip, split, loan, interest) | M§13.1 | 8 |
| TL06 | Time tools (world clock, tz converter, date diff, countdown) | M§13.2 | 6 |
| TL07 | Calendar quick insert (intent, no permission) | D1 | 6 |
| TL08 | Camera OCR with crop box; paste as text; translate | D1,D3,D4 | 6 |
| TL09 | QR scanner | D1 | 6 |
| TL10 | Password generator (+save to user's password manager via copy; no storage) | D1 | 6 |
| TL11 | OTP chip (from clipboard) + inline autofill suggestions | D1,D3 | 6 |
| TL12 | Notes/tasks (quick note, checklist, markdown, task extraction) | M§12 | 8 |
| TL13 | Snippets/templates w/ dynamic placeholders, versioning, import/export | M§12.5,D1 | 5 |
| TL14 | Regex find-and-replace bar | D4 | 5 |
| TL15 | Multi-character macro keys (`<div></div>`, `() => {}`) | D4 | 7 |
| TL16 | Safe link preview + tracking-param cleanup; sensitive redaction | M§2.4 | 8 |
| TL17 | Travel/shopping helpers (address format, itinerary extract, packing list, flight/hotel/booking organizer) | M§13.3 | 8 |
| TL18 | Learning: flashcards/vocab library | M§9.1 | 8 |
| GL01 | Glance: time, date, weather, compass(°+cardinal), WPM, words, sentences, chars, accuracy, goal/streak, battery, world clock, sun times, timers, char meters, reading time | U | 6 |
| DL01 | Dialer + contacts search + call from keyboard (ACTION_DIAL/CALL) | U | 6 |

## AU / PR / AC / ON / PF — Accounts, privacy, access, onboarding, quality
| ID | Feature | Src | Stg |
|---|---|---|---|
| AU01 | Sign-in Google (Credential Manager), Microsoft (MSAL), Apple (OAuth web flow via Firebase) — optional, never gates typing | U | 8 |
| AU02 | Account screen: profile, sign-out, **in-app account deletion** + data export | (Play policy) | 8 |
| AU03 | Encrypted sync (settings, dictionary, themes, clips opt-in) with visible status | M§19.9 | 8 |
| PR01 | NetworkGate + Privacy Ledger + modes Offline/Private/Cloud-assisted/Sync/Sensitive-field | M§20 | 1 |
| PR02 | Privacy dashboard; per-feature network permissions; export/delete all; panic wipe | M§20.5 | 8 |
| PR03 | Telemetry: crash/latency only, scrubbed, opt-in; no content ever | M§20.4 | 1 |
| PR04 | Biometric/app lock for vault | M§7.9 | 8 |
| PR05 | No-ads/no subscription needed for core; no monetizing typed text | D3,M§24 | — |
| AC01 | TalkBack via AccessibilityNodeProvider on custom key view; announce predictions | D1,M§15 | 4 |
| AC02 | Large keys / high contrast / color-blind themes / dyslexia-friendly font / reduce motion/transparency | D1,M§15 | 7 |
| AC03 | Voice Access, Switch Access compatibility | M§15 | 8 |
| AC04 | Simplified mode | M§15 | 7 |
| ON01 | Onboarding §12 incl. interactive tutorial, resumable | U,M§29 | 9 |
| ON02 | Progressive hints (dismissible, never repeated), tips, what's new | M§29.4 | 9 |
| ON03 | In-app feedback/feature requests lifecycle (no typed content) | M§31 | 9 |
| PF01 | Perf budgets (arch §9), baseline profiles, macrobenchmarks | M§21 | 10 |
| PF02 | Compatibility matrix (WhatsApp, Telegram, Instagram, TikTok, Gmail, Chrome, Notes, Docs, Slack, Discord, Termux, banking) | M§2.8 | 10 |
| PF03 | Model/language-pack registry with license/checksum/version | M§32 | 1,8 |
| PF04 | Play-ready release (AAB, signing, listing, data safety, policy checklist) | U | 10 |
| PF05 | Back/basic functionality never broken; zero lost characters | U,M§21 | 10 |

## Stage 11 — post-1.0 (hooks built earlier; features scheduled)
| ID | Feature | Src |
|---|---|---|
| P11-01 | Third-party Skills marketplace (WASM sandbox, signing, moderation) | M§17.4 |
| P11-02 | Team/enterprise: shared snippets/glossary/skills, SSO, admin, policies | M§18 |
| P11-03 | Screen Lens via MediaProjection (consent flow) | M§14.1 |
| P11-04 | Music notation/MIDI/MusicXML | M§14.4 |
| P11-05 | Specialist/African language partnerships & community packs | M§5.6 |
| P11-06 | Image generation/editing | M§14.2 |
| P11-07 | iOS port (shared pure-Kotlin core → KMP) | M§19 |


---
# ADDITIONS (v1.1 audit) — same rules as above
## Keyboard / gestures / text additions
| ID | Feature | Src | Stg |
|---|---|---|---|
| K34 | Export/import full layout + macros + theme + gesture config as one shareable JSON/zip (FlorisBoard-style packs) | D4 | 7 |
| K35 | Large-keys / simplified-size mode | D1 | 7 |
| K36 | Hardware keyboard attached → hide virtual keys, keep S-Panel usable | D2 | 4 |
| K37 | IME/emoji-keyboard switch, dismissal, rotation → recompute insets, restore layout/state | D2 | 4 |
| K38 | Dual-script keycap hints (e.g., Devanagari + Latin) option | (addition) | 8 |
| K39 | iOS-style trackpad: long-press-hold on keyboard area (setting) in addition to space-swipe | D3 | 4 |
| K40 | Height/width presets per orientation and per hand | (addition) | 7 |
| K41 | Multi-window / split-screen / desktop mode / ChromeOS adaptation | M§15 | 4 |
| G24 | Compact Edit panel (Undo, Redo, Select, cursor L/R, Delete word) via Space menu + Operation-history panel with preview/confirm restore | M§2.7 | 5 |
| G25 | Move selected text, append/prepend text, restore autocorrected word | M§2.7 | 5 |
| T36 | 5+ simultaneous languages incl. mixed-language glide typing | D3 | 8 |
| T37 | On-demand AI/grammar never scans keystrokes in background (enforced by design + test) | D4 | 5 |
| T38 | Draft Safe: opt-in, encrypted, short retention recovery of last typed text; never in secure fields | (addition) | 8 |
| T39 | Language-switch suggestion by app/field/recent language | (addition) | 8 |
| T40 | Touch calibration only with consent; visible key positions never move | M§2.6 | 3 |
| ST04 | UX level: Basic / Advanced / Custom (progressive disclosure of features) | M§2.3 | 7 |
| ST05 | Label mode: Icons only (default) / Icons + labels / Text (accessibility) | U(v1.1) | 4 |
| ST06 | Per-app preferences (layout, rows, autocorrect, S-Panel, privacy) | M§16 | 8 |
## S-Panel / library / clipboard additions
| ID | Feature | Src | Stg |
|---|---|---|---|
| SP19 | Save-to-Library action on every result | M§3.5 | 5 |
| SP20 | Greeting shown only at first activation, then contextual content/collapsed | D2 | 5 |
| SP21 | S-Panel size tokens: compact 52–64dp, expanded 112–152dp (grows with content), full | D2 | 5 |
| SP22 | Command palette: search every action, setting, module, snippet | M§2.5 | 5 |
| SP23 | AI interaction states Idle → Invoked → Preview → Applied (with undo path) | D2 | 5 |
| KL01 | Personal knowledge library (answers, explanations, translations, clips, notes, bookmarks, docs, calculations, skills, templates) with tags/folders/search/export/provenance labels | M§11.1 | 8 |
| CL19 | Android share target ("Save to Sanskript") + `ACTION_PROCESS_TEXT` entries (Translate / Define / Save) | M§7.2,(addition) | 5 |
| CL20 | Pins home-screen widget (one-tap copy) | (addition) | 9 |
## AI / voice / tools additions
| ID | Feature | Src | Stg |
|---|---|---|---|
| AI07 | Image description/Q&A and alt-text (explicit image only; Local/Cloud disclosure) | M§14.2 | 8 |
| AI08 | Master "Hide/disable all AI" switch (clean keyboard) | D3 | 5 |
| AI09 | Provider disclosure/consent screens: exactly what is sent where | M§20 | 5 |
| AI10 | Protected-span change warnings (names, numbers, dates, URLs, quotes) | M§4.6 | 5 |
| TR04 | Regional variants + BCP-47 handling | M§5.2 | 5 |
| VO07 | Audio file / shared recording → transcript → summary → tasks | M§6.1 | 8 |
| VO08 | Voice → translated text and translated speech | M§6.1 | 8 |
| VO09 | Speaker labels (optional; `limited` where unsupported) | M§6.2 | 8 |
| TL19 | Math: solve/simplify/factor/expand, statistics, graphing, LaTeX/Unicode render, natural-language math, dimensional analysis, sig figs/scientific notation, history pin/save | M§10 | 8 |
| TL20 | Work tools: meeting minutes, action items, report/proposal, invoice/quotation lines, CV/cover letter, table generator, CSV/JSON/MD conversion | M§12.4 | 8 |
| TL21 | Communication tools: tone-matched replies, polite refusal, apology, thanks, congratulations, follow-up, signatures | M§12.3 | 8 |
| TL22 | Finance extras: tax scenario (jurisdiction+date+assumptions shown), bill split, tip, loan/interest/savings, receipt extraction, price comparison (`limited` to provided data) | M§13.1 | 8 |
| TL23 | Spaced-repetition flashcards / vocabulary quizzes | M§9.1 | 8 |
| TL24 | Typing trainer / practice mode (user-facing WPM + accuracy) | (addition) | 9 |
| TL25 | Quick Settings tile (incognito / keyboard switch) + launcher app shortcuts | (addition) | 9 |
| TL26 | Emoji skin-tone/gender default preferences | (addition) | 6 |
| TH12 | Theme "experience bundles" (theme + sound pack + haptic profile) | (addition) | 7 |
| SK01 | Skill manifest schema, personal Skill storage, permission declarations | M§17.3 | 8 |
| SK02 | Natural-language Skill creation + visual step builder; variables, branches, retry, undo | M§17.2 | 8 |
## Privacy / accounts / quality additions
| ID | Feature | Src | Stg |
|---|---|---|---|
| PR06 | Data classification (public/personal/sensitive/credential) gating capabilities | M§20.2 | 8 |
| PR07 | Per-app restrictions (disable AI/clipboard/learning per app) | M§20.3 | 8 |
| AU04 | Sync: per-device keys, rotation, revocation, remote wipe, clock-skew & reorder tests | M§19.9 | 8 |
| ON04 | Switching-from-Gboard/SwiftKey guide + user-initiated dictionary/snippet import | M§29.3 | 9 |
| PF06 | Feature-evaluation suite (translation, ASR, proofreading false-positives, rewrite meaning preservation, protected values, DOCX, clipboard expiry, gesture conflicts) | M§21.2 | 10 |
| PF07 | User-study protocol: Experiments A–E (typing efficiency vs stock, cognitive effort/NASA-TLX, ergonomics, AI ownership, 4-week field study) | D2 | 10 |
| PF08 | Risk register maintained (16_RISKS_REFERENCES) | M§25 | 1 |
| PF09 | Mandatory docs: PLATFORM_LIMITATIONS, PRIVACY_DATA_MAP, ROADMAP, SECURITY, QA_PLAN, DECISIONS/ | M§0.2 | 0 |
| PF10 | Opt-in usability metrics (task completion, undo rate, suggestion acceptance…; never raw text) | M§31.1 | 9 |
| PF11 | Staged rollout, kill-switch flags, model/pack rollback & emergency disable | M§32 | 10 |
| BZ01 | Business flags: free core, no ads, no typed-content monetization; optional paid cloud/credits behind feature flag | M§24,D3 | 10 |
## Icon-first UI (v1.1 owner requirement)
| ID | Feature | Src | Stg |
|---|---|---|---|
| IC01 | R1 Toolbar, R2 Editorial row, Tools Strip, S-Panel action bars, Smart-Menu use **icons, not words** (Material Symbols + a few custom glyphs) per 11_ICON_CATALOG | U(v1.1) | 2 |
| IC02 | Long-press on any icon shows a label bubble; every icon has a TalkBack content description | U(v1.1),AC | 4 |
| IC03 | Icon manifest (`icons.json`) = single source; build fails if an action lacks an icon or label | U(v1.1) | 1 |
| IC04 | State never by color alone: active = filled variant + indicator dot + accent | M§15 | 4 |
| IC05 | Icon-only controls ≥ 48dp hit target; 24dp glyph; consistent weight/optical size | D2,M§15 | 2 |
| SP24 | Chart / table / diagram renderer in S-Panel (results, math plots, parsed tables) | M§3.4 | 5 |
| TR05 | Translation composer: editing the source regenerates the target (stable segments) | M§5.1 | 5 |
| VO10 | Audio playback ↔ transcript synchronization (tap word → seek) | M§6.1 | 8 |
| CL21 | Clip card shows expiration policy + actual expiration timestamp | M§7.4 | 5 |

---
# ADDITIONS v1.2 — merged from 17_PROPOSED_FEATURES (owner authorized "add much more features")
| ID | Feature (from N-id) | Stg |
|---|---|---|
| XT01 | Smart Paste rules engine (strip tracking params, trim, phone format, emoji removal…; per-app; preview) (N-001) | 5 |
| XT02 | Cleanup toolkit on selection (spaces, line breaks, join/split, sort, dedupe, number, bullets↔numbers, accents) (N-002) | 5 |
| XT03 | Case & identifier converter (smart Title, camel/snake/kebab/Pascal/CONSTANT) (N-003) | 5 |
| XT04 | Numbers↔words and amount-in-words for cheques/invoices (EN+FR first; XAF/NGN/USD/EUR…) (N-004) | 8 |
| XT05 | Sum/avg/min/max of numbers in selection (N-005) | 5 |
| XT06 | Live word/char/sentence counter on selection with platform limits (N-006) | 5 |
| XT07 | Locale typography engine (French NBSP before : ; ? !, « » „ “ quotes, ¿ ¡, danda, Arabic punctuation, smart dash/ellipsis toggles) (N-008) | 8 |
| XT08 | Auto-pair quotes/brackets; wrap selection (N-009) | 4 |
| XT09 | Detected phone/email/URL/address in selection → one-tap actions (call, add contact, open, map, copy) (N-011) | 5 |
| XI01 | Identity chips vault (name, emails, phones, addresses, IDs, bank/mobile-money numbers, payee chips; biometric; field-type aware; never password autofill) (N-013,N-094) | 8 |
| XI02 | Insert current location as address/map link (opt-in) (N-014) | 6 |
| XI03 | USSD / dial-code shortcuts grouped by carrier (user-managed; ACTION_DIAL with `#` encoded) (N-016) | 6 |
| XI04 | QR generator (clipboard text, URL, Wi-Fi, contact) shown full-size in S-Panel (N-017) | 6 |
| XL01 | Transliteration suite — Hindi (Hinglish↔Devanagari) and Arabic (Arabizi↔Arabic) first; others follow (N-019) | 8 |
| XL02 | Homophone/confusable suggestions + phonetic spelling help (EN/FR first) (N-021) | 8 |
| XL03 | Face-to-face interpreter mode (two-way, large mirrored text) (N-024) | 8 |
| XL04 | IPA / Greek / Hebrew / chemistry / math symbol palettes in Hub (N-025) | 6 |
| XL05 | Sub/superscript helper with screen-reader caveat label (N-026) | 6 |
| XL06 | Calendar conversions & insert: Hijri, Persian, Hebrew, Ethiopian, Chinese lunar, Gregorian (accuracy caveats shown) (N-027) | 8 |
| XW01 | Tone check before send (opt-in, never blocks) (N-029) | 5 |
| XW02 | Industry template packs (support, sales, teaching, landlords, job hunting, community, small shops) editable & localized (N-034) | 8 |
| XA01 | AAC "Speak for me": type→speak, phrase boards, saved voices (N-036) | 8 |
| XA02 | Tremor assist: touch stabilization, accidental multi-touch rejection, hold-to-confirm, bigger hit areas (N-041) | 7 |
| XA03 | Voice editing commands ("select last sentence", "capitalize that", "delete that", "scratch that") (N-044) | 6 |
| XA04 | Sunlight mode: auto high-contrast via ambient-light sensor (N-045) | 7 |
| XA05 | Walking/in-car mode: auto fat-finger + larger keys via accelerometer (N-046) | 7 |
| XS01 | Sensitive-data guard before send (card/ID/secret detectors, one-tap redact) (N-047) | 8 |
| XS02 | Privacy report: stored vs sent, one-tap clear (N-050) | 8 |
| XS03 | Auto-clear sensitive history entries after N seconds/minutes (N-051) | 5 |
| XU01 | Adaptive row auto-collapse (hide R1/R2 while typing fast; reveal on pause/pull; user-controlled) (N-068) | 4 |
| XU02 | Gesture coach (teaches unused gestures gently; dismissible; never repeats) (N-069) | 9 |
| XU03 | In-keyboard quick settings flyout (swipe down on grabber: theme, sound, haptics, height, one-hand) (N-070) | 7 |
| XD01 | Backup/sync via the user's own Google Drive app-data / Microsoft OneDrive app-folder, client-side encrypted (Apple users: file export) (N-076) | 8 |

---
# ADDITIONS v1.2 — Production UI & release polish (docs 18–20)
| ID | Feature | Stg |
|---|---|---|
| UI01 | Keyboard stack built to 18§2 geometry (six-section Balanced layout, responsive grid, row heights/gaps, Paper key widths @360/411/600, four preset totals) | 2 |
| UI02 | Every S-Panel module implements layout + empty/loading/error/offline/permission states per 18§12 | 5 |
| UI03 | Menu sheet, Row Switcher, popups, Smart Menu, selection panel, voice overlay built to 18§4–11 | 5 |
| UI04 | Companion app: all screens in 19§3 with wireframe fidelity, nav (5 tabs, rail on tablets), deep links | 7–9 |
| UI05 | Component library & states per 19§1 (buttons, lists, sliders, dialogs, snackbars, empty states, skeletons, illustrations) | 7 |
| UI06 | Tablet/foldable two-pane layouts; live-preview docking side pane | 9 |
| UI07 | System surfaces: adaptive+monochrome icon, splash, shortcuts, QS tile, pins widget, share target, permission rationale sheets | 9 |
| UI08 | Golden-screenshot matrix & design-review gates (20§5) | 10 |
| UI09 | Store listing package, localized drafts, screenshots storyboard, "no prototype smell" checklist passed | 10 |
| UI10 | Production polish list (20§4): micro-interactions, copy review, rating-prompt rules, help center, accessibility audit | 9 |

---
# ADDITIONS v1.3 — Authentication detail (doc 21)
| ID | Feature | Stg |
|---|---|---|
| AU05 | `IdentityService` abstraction + provider feature flags; Firebase implementation + fake for tests | 8 |
| AU06 | Account linking, collision handling, link/unlink with re-auth; never silent merge | 8 |
| AU07 | Apple quirks: first-time name capture, private-relay email handling, token revocation on deletion | 8 |
| AU08 | Incremental consent for Drive/OneDrive (separate from sign-in) | 8 |
| AU09 | Backend ID-token verification contract, rate limits, no-PII logs (if backend provided) | 8 |
| AU10 | Re-authentication gates for sensitive account actions | 8 |
| AU11 | Non-GMS device behavior: provider availability detection + honest UI | 8 |
| AU12 | Auth test suite: emulator/fake-based + manual matrix + security tests | 8 |
| AU13 | Public account-deletion web page + in-app deletion end-to-end (export, re-auth, server wipe, token revocation) | 8 |

---
# ADDITIONS v1.4 — Algorithms, data schemas, error handling (docs 23–25; "go deeper everywhere")
| ID | Feature | Stg |
|---|---|---|
| AL01 | Decoder implemented exactly to 23§1–2 (Gaussian touch model, beam search, cost table) with determinism test | 3 |
| AL02 | Glide decoder implemented to 23§3 (resample, shape+location score, worker-thread split) | 3 |
| AL03 | Full regression fixture table (23§4) incl. the AZERTY negative test passes in CI every build | 3 |
| AL04 | Punctuation classifier + thresholds (23§5) tunable via settings | 3 |
| AL05 | Mistake Memory keyed by touch-pattern hash, not raw text (23§6) | 3 |
| AL06 | Correction Lock session-scoped exactly as 23§7 | 3 |
| AL07 | Suggestion freeze + lexical-diversity + per-word dismissal suppression (23§8) | 3 |
| AL08 | Calculator deterministic grammar + BigDecimal + golden tests (23§9) | 5 |
| AL09 | Unit/currency conversion graph + staleness badge (23§10) | 5 |
| AL10 | HTML sanitizer allow-list + OWASP fuzz corpus + visible-text-preserved test (23§11) | 5 |
| AL11 | Transaction/undo model exactly as 23§12 (windowed snapshot, batch edit, ring buffer) | 4 |
| AL12 | Entity extraction debounce + type→chip-action registry (23§13) | 5 |
| AL13 | Theme contrast auto-fix loop (23§14) rejects non-convergent themes from the shipped set | 7 |
| AL14 | Compass heading pipeline (23§15): true vs magnetic, throttled, unregistered when hidden | 6 |
| AL15 | Clip/draft expiry scheduler with clock-skew guard (23§16) | 5 |
| DS01 | Every Room entity matches 24§1 exactly incl. 🔒 columns, indices, FTS table | 1 |
| DS02 | DataStore proto sectioned per 24§2 with schemaVersion + deprecated_keys.json | 1 |
| DS03 | All JSON wire formats (theme/layout/icon/action/skill/backup) match 24§3 and validate against schema | 1 |
| DS04 | Migration policy 24§4 enforced: no destructive migration on user-content tables; fixture-based migration tests | 1 |
| ER01 | Every user-facing catch path maps to a 25§1 cause code; no raw exceptions shown (lint-enforced) | 2 |
| ER02 | Retry/backoff, partial-success display, non-blocking network per 25§2 | 2 |
| ER03 | `NoContentInLogs` lint rule fails build on logging of InputConnection/Clip/DiscussionEvent/🔒 fields | 1 |
| ER04 | Each error code has a unit test, a screenshot, and a TalkBack string | 10 |
| ER05 | Degradation ladder (25§3) implemented for every network-backed feature, never a silent wrong result | 5 |

---
# ADDITIONS v1.5 — The Workshop: 209 features across 18 Stations (full descriptions + rationale in docs/26_WORKSHOP_SYSTEM.md)
*Reorg note: SY10 (Secret Code, Sound Board) moved to opt-in Delight Station — see D-40.*
| ID | Feature | Stg |
|---|---|---|
| WS01 | Station architecture: every optional tool belongs to exactly one Station; one master toggle per Station; disabling hides UI only, never deletes data | 8 |
| WS02 | **My Bench**: personal cross-Station shelf, up to 12 tools, shown at the top of the Menu sheet | 8 |
| WS03 | Recommended Stations by onboarding profile (Student/Business/Developer/Creative/Multilingual household/Accessibility-first/Minimalist) | 9 |
| WS04 | Station search indexes tool names, synonyms, and the problem solved, not just the label | 8 |
| WS05 | "What's in this Station" preview sheet (tools, permissions, storage) shown before enabling | 8 |
| WS06 | After ≥5 uses of a tool, offer to pin it to My Bench — dismissible once, never repeats | 9 |
| WS07 | Local Station-usage report; one-tap "tidy up" disables Stations unused in 60 days (never auto-disables without asking) | 9 |
| WR01 | Paragraph restructure: turns a wall of text into labeled sections with suggested headings | 5 |
| WR02 | Outline builder: bullet notes → intro/body/conclusion structure before drafting | 5 |
| WR03 | Active-voice converter for a selection, before/after preview | 5 |
| WR04 | Repetition finder: highlights overused words/phrases in a long draft with synonym swaps | 5 |
| WR05 | Consistency checker: inconsistent spelling or capitalization of the same term across a draft | 5 |
| WR06 | Reading-level target dial: rewrite to a chosen grade/CEFR level, before/after shown | 5 |
| WR07 | Email signature manager: multiple signatures, auto-insert by account/app profile | 5 |
| WR08 | Letter/document formatter: date line, salutation, closing conventions per country/language | 5 |
| WR09 | Pull-quote extractor: finds the most shareable sentence in a draft for captions | 5 |
| WR10 | Inline thesaurus (tap a word → ranked synonyms with register/formality tags) | 5 |
| WR11 | Draft version compare & restore (last N AI-assisted versions of one draft, diff view) | 5 |
| WR12 | Dictation auto-splits into bullets when the speaker pauses or lists items | 5 |
| MF01 | Scientific calculator mode (trig, log, exponent, constants) inline | 5 |
| MF02 | Graphing calculator: plot a typed function, pinch-zoom, inline in S-Panel | 5 |
| MF03 | Statistics pack: mean/median/mode/stdev/variance from a pasted number list | 5 |
| MF04 | Amortization schedule generator (loan, rate, term → table + chart, exportable) | 5 |
| MF05 | Group expense splitter (who-owes-who from a list of shared costs) | 5 |
| MF06 | Payroll/overtime calculator, locale-configurable multiplier | 5 |
| MF07 | Discount/markup/margin calculator with before/after price | 5 |
| MF08 | Break-even calculator (fixed cost, variable cost, price → units needed) | 5 |
| MF09 | Savings-goal calculator (target + timeframe → required monthly amount) | 5 |
| MF10 | Currency-move check on demand ("USD/XAF moved >2% since you last looked") — checked on open, never a push notification | 5 |
| MF11 | Multi-currency cart total: sum amounts in different currencies to one target | 5 |
| MF12 | Tip & service-charge calculator with split-by-people | 5 |
| MF13 | Engineering unit pack: pressure, torque, data storage, fuel economy | 5 |
| MF14 | Live binary/hex/octal/Roman-numeral converter with inline insert | 5 |
| MF15 | Saved named formulas ("Rent split") reusable with your own variables | 5 |
| MF16 | Receipt OCR → one-line expense entry (vendor, amount, date, category) | 6 |
| LB01 | Per-language grammar-rule explainer on an underline (the rule, not just the fix) | 8 |
| LB02 | Inline verb-conjugation lookup for the active language | 8 |
| LB03 | Gendered-noun helper: flags mismatched articles/adjectives where the language has grammatical gender | 8 |
| LB04 | Formality/politeness-level switch per language, with honest per-language coverage labels | 8 |
| LB05 | Regional spelling toggle (British/American English, European/Brazilian Portuguese…) | 8 |
| LB06 | False-friend warning between the user's enabled languages | 8 |
| LB07 | On-device pronunciation coach: record yourself, compare to reference audio | 8 |
| LB08 | Minimal-pairs drills for sounds absent from the user's first language | 8 |
| LB09 | Idiom/expression explainer with a plain-meaning gloss, not word-for-word | 8 |
| LB10 | Fingerspelling reference chart for common greetings (static reference, not recognition) | 8 |
| LB11 | Saved language-pair presets ("EN↔FR") for one-tap translate switching | 8 |
| LB12 | Script-tracing practice (Arabic/Devanagari/Hanzi letterforms) inside the Drawing module | 8 |
| LB13 | Number-naming beyond digits per language (long/short scale, regional number words) | 8 |
| LB14 | User-edited honorific/title inserter (Mr./Dr./Chief/Alhaji…), respectful and user-controlled only | 8 |
| LB15 | Date/address format localizer applied automatically on insert | 8 |
| LB16 | Metric↔imperial hint when a number+unit is typed to a contact known to use the other system | 8 |
| LB17 | One word checked against every enabled language at once, with the matching language tagged | 8 |
| LB18 | Plain-language lookup for common abbreviations/emoji shorthand across the user's languages | 8 |
| DW01 | JSON/YAML/XML format, validate, minify | 5 |
| DW02 | Base64 / URL / HTML-entity encode-decode | 5 |
| DW03 | UUID/ULID generator, epoch↔date converter | 5 |
| DW04 | Color-code converter (HEX/RGB/HSL/CMYK) reusing the theme color engine | 5 |
| DW05 | Regex tester with live match highlighting and named-group breakdown | 5 |
| DW06 | Cron-expression plain-English explainer | 5 |
| DW07 | SQL formatter (indentation, keyword casing) | 5 |
| DW08 | Conventional-commit message helper (type/scope/subject fields) | 5 |
| DW09 | Realistic placeholder-data generator (names, emails, dates) for mockups/tests | 5 |
| DW10 | Hash generator (SHA-256/512; MD5 shown with a weak-hash warning) | 5 |
| DW11 | Diff viewer for two pasted code/text blocks with copy-merged-result | 5 |
| DW12 | Pretty-printer for pasted API/JSON responses with collapsible nodes | 5 |
| DW13 | Saved terminal-command snippets (with placeholders), separate from text snippets | 5 |
| DW14 | Semantic-version bump helper | 5 |
| CS01 | Palette extractor from a photo → usable as a custom theme seed | 6 |
| CS02 | Gradient generator (2–4 stops, angle) exportable as CSS/SVG/theme background | 6 |
| CS03 | Photo markup: arrows, boxes, blur-redact a region, text labels | 6 |
| CS04 | Meme/caption templates with platform-aware safe-area guides | 6 |
| CS05 | ASCII-art text banner generator | 6 |
| CS06 | Typography preview card: one sentence rendered in several bundled display fonts | 6 |
| CS07 | Sticker combiner v2: layer up to 4 emoji/shapes with offset/scale, export PNG | 6 |
| CS08 | Avatar/favicon cropper (square/circle, multiple export sizes) | 6 |
| CS09 | Business-card text layout → image or vCard export | 6 |
| CS10 | Watermark stamp (text or small logo) for exported sketches/stickers | 6 |
| CS11 | Vector shape library for Drawing: arrows, speech bubbles, callouts, frames | 6 |
| CS12 | Handwriting style presets for sketch-to-sticker export (marker, brush, pencil) | 6 |
| CS13 | Mood-board grid: arrange up to 6 saved images/colors from the Library | 6 |
| CS14 | Styled QR codes (color, embedded logo, rounded modules) | 6 |
| HB01 | Posture/typing-break reminder (configurable interval, off by default) | 8 |
| HB02 | Eye-rest prompt tied to session length | 8 |
| HB03 | Hydration reminder (plain interval, no tracking claims) | 8 |
| HB04 | Gratitude-journal prompt templates saved as private Notes | 8 |
| HB05 | One-tap private mood check-in (emoji scale), explicitly labeled "a personal note, not a medical tool" | 8 |
| HB06 | Breathing-pause helper (visual timer) from the Smart Menu | 8 |
| HB07 | Local, opt-in "time in Sanskript today" insight | 8 |
| HB08 | Private "write it out" scratch note, never synced/exported unless the user chooses to | 8 |
| HB09 | Light habit tracker (up to 5 custom habits, local streak) | 8 |
| HB10 | Calm/soft key-sound pack bundle (a sound pack, not a wellness claim) | 8 |
| FM01 | Multiple typing profiles on one shared device, PIN-protected | 8 |
| FM02 | Homework templates (book-report outline, essay structure, math show-your-work) | 8 |
| FM03 | Simple local chore/allowance tracker list (not a payments feature) | 8 |
| FM04 | Shared family phrase book (Wi-Fi password, pickup time) as a snippet folder | 8 |
| FM05 | Simpler-synonym thesaurus mode for a Kids profile | 8 |
| FM06 | Quick-insert for saved family dates, no calendar/contacts permission required | 8 |
| FM07 | Curated large-target sticker-only emoji set for Kids Mode | 8 |
| FM08 | Kids Mode disables cloud AI/web search by default; local-only tools stay on | 8 |
| BC01 | Invoice line-item builder → PDF/DOCX export with saved business details | 8 |
| BC02 | Quotation/estimate template with validity date and terms | 8 |
| BC03 | Receipt scan → one-line expense entry (extends MF16 into a running ledger note) | 8 |
| BC04 | Editable customer-reply macros by intent (order status, refund policy, hours) | 8 |
| BC05 | Price-list snippet: paste a product+price table, auto-align | 8 |
| BC06 | Loyalty/points calculator, configurable rate | 8 |
| BC07 | Barcode (Code128/EAN) generate/read alongside the existing QR tools | 8 |
| BC08 | Opening-hours formatter → consistent multi-language snippet | 8 |
| BC09 | Simple inventory-count Note template | 8 |
| BC10 | Appointment-slot proposal template (3 clean time options) | 8 |
| BC11 | Tone-checked review-reply templates (thank-you, address-concern, neutral) | 8 |
| BC12 | Tax-inclusive/exclusive price toggle, jurisdiction rate user-entered and dated | 8 |
| TV01 | Offline emergency-number reference by country (static, dated dataset) | 8 |
| TV02 | Packing-list generator by trip type, editable checklist Note | 8 |
| TV03 | Time-zone meeting planner → one clean sentence of overlapping hours | 8 |
| TV04 | Trip-cost splitter, multi-currency aware (reuses MF05/MF11) | 8 |
| TV05 | Address reformatter for the destination country's convention | 8 |
| TV06 | Visa/document reminder note (user-entered facts, not legal advice) | 8 |
| TV07 | Local-custom phrase pack per destination (greetings, polite requests) | 8 |
| TV08 | Flight/hotel confirmation parser → clean trip-summary note | 8 |
| TV09 | Distance & fuel-cost estimator for a simple trip budget | 8 |
| TV10 | "Translate the menu" combined OCR+translate mode tuned for short food text | 8 |
| SC01 | Live password-strength meter in the password generator | 8 |
| SC02 | Memorable word-list passphrase generator alongside random-character mode | 8 |
| SC03 | 2FA backup-code safe storage in the Vault, biometric-gated, never auto-filled into forms | 8 |
| SC04 | Secure-note self-destruct timer (first-view or N-hour expiry) | 8 |
| SC05 | "Who can see this" explainer before any cloud-AI call on text with detected personal data | 8 |
| SC06 | Device-security checklist in the Privacy dashboard (screen-lock, backup-encryption status) | 8 |
| SC07 | One-tap "export everything, then wipe" for someone leaving a shared/borrowed device | 8 |
| SC08 | Faster auto-clear timer for secret-looking clipboard content specifically | 8 |
| SC09 | Redaction tool: one tap replaces digits/emails/names with placeholders before sharing | 8 |
| SC10 | Local, dismissible security-tip bundle, never account-specific | 8 |
| AB01 | Color-vision simulation preview in Theme Studio (3 common types) | 7 |
| AB02 | Multiple saved TTS voice/speed/pitch profiles, quick-switch | 7 |
| AB03 | Word-by-word reading highlight during TTS playback | 7 |
| AB04 | Simplified-icon mode: larger, higher-contrast, fewer per row | 7 |
| AB05 | One-handed micro layout for very small phones (2-row alphabet cycling) | 7 |
| AB06 | Extra-long press-tolerance profile for users who need more time | 7 |
| AB07 | Large-subtitle style for the live-caption conversation mode | 7 |
| AB08 | Haptic-only mode: strong distinguishable patterns, no sound at all | 7 |
| AB09 | "One thing at a time" mode: hides optional chips/suggestions, letters + send only | 7 |
| AB10 | Single-task lock: stay in one S-Panel module, hide navigation, for supported-use scenarios | 7 |
| SM01 | Per-platform caption formatter with live character-limit counter | 8 |
| SM02 | Hashtag formatter/cleaner (dedupe, casing, count limit) — no trend discovery | 8 |
| SM03 | RSVP/invite reply templates (yes/no/maybe, plus-one, dietary note) | 8 |
| SM04 | Editable icebreaker/conversation-starter snippets by category | 8 |
| SM05 | Birthday/congratulations generator by relationship tone | 8 |
| SM06 | Careful, tone-checked condolence message templates | 8 |
| SM07 | Group-chat poll text formatter | 8 |
| SM08 | Merge one template + a name list into personalized copies, each reviewed before sending — never auto-sends | 8 |
| SM09 | Community/club announcement template pack, localized | 8 |
| SM10 | Private "drafts before send" stat for your own messages (local only) | 8 |
| ED01 | Pomodoro-style study timer from the Smart Menu, logs to Glance stats | 8 |
| ED02 | Exam/deadline countdown chip from a detected date | 8 |
| ED03 | Grade/GPA calculator (weighted average) | 8 |
| ED04 | Essay scaffolding: thesis → 3 supporting points → conclusion skeleton | 8 |
| ED05 | Citation generator (APA/MLA/Chicago) from manually entered fields | 8 |
| ED06 | Subject-specific snippet packs (science formulas, citation formats) | 8 |
| ED07 | Local language-learning streak and daily goal | 8 |
| ED08 | Flashcard quick-create from any selected text, your own definition | 8 |
| ED09 | Study-group message templates (meeting proposal, topic split) | 8 |
| ED10 | Math show-your-work step formatter | 8 |
| ED11 | Reading-comprehension question generator from a pasted short passage | 8 |
| ED12 | Vocabulary-of-the-day from the user's own saved word list, spaced-repetition ordered | 8 |
| ED13 | Messy class notes → headed outline converter | 8 |
| ED14 | Constructive-feedback phrase starters for peer review | 8 |
| ED15 | Bibliography/works-cited builder across one writing session | 8 |
| ED16 | Extra-conservative classroom-safe writing mode for Teen profiles (no cloud AI by default) | 8 |
| AM01 | Macro recorder: record a tap/text sequence once, replay with one tap | 8 |
| AM02 | Conditional snippets (different text by field type/app/time of day) | 8 |
| AM03 | Scheduled snippet placeholders (today's date, week number) resolved at insert time | 8 |
| AM04 | Clipboard automation rule (e.g., auto-strip tracking params on copy, extends XT01) | 8 |
| AM05 | Multi-step "recipe" chaining existing tools (OCR → Translate → Insert) as one named action | 8 |
| AM06 | Trigger-word expansion with a `{cursor}` placeholder mid-sentence | 8 |
| AM07 | Quick-reply automation per contact-free label ("Work", "Family") | 8 |
| AM08 | One-tap "apply my usual cleanup" (a saved Cleanup Toolkit combination) | 8 |
| AM09 | Batch rename/number a list of pasted lines | 8 |
| AM10 | Export a macro/recipe as a shareable file, same format family as layout/theme export | 8 |
| AM11 | Local macro usage log for your own review | 8 |
| AM12 | Safety rail: automations never auto-send or perform an irreversible action without a tap to confirm | 8 |
| HI01 | Bluetooth/USB print of a Note or Clip where a print framework is available | 8 |
| HI02 | NFC tap-to-share a clip between two Android devices (verify current API support) | 8 |
| HI03 | Full external-keyboard shortcut parity for every ActionRegistry binding | 8 |
| HI04 | Stylus pressure-sensitive drawing on supported devices | 8 |
| HI05 | Stylus hover preview before touch, on supported devices | 8 |
| HI06 | Smartwatch companion complication: today's word count/WPM at a glance | 8 |
| HI07 | Desktop-mode (DeX/ChromeOS) layout: wider S-Panel, hover states, right-click parity | 8 |
| HI08 | Game-controller/D-pad navigation for the companion app | 8 |
| HI09 | "Hide sensitive chips" quick toggle when casting/screen-sharing is detected | 8 |
| HI10 | Minimal compact-keyboard variant for foldable cover screens | 8 |
| HI11 | Wear OS tile: today's stats + one-tap incognito toggle | 8 |
| HI12 | Android Auto safety lock: switches to voice-only input while connected, no text entry while driving | 6 |
| AN01 | Personal key-usage heatmap feeding the thumb-heatmap model (T09) | 9 |
| AN02 | Weekly typing report (words, WPM trend, top autocorrect saves), shareable export | 9 |
| AN03 | "Most-used tools" ranking feeding My Bench suggestions (WS06) | 9 |
| AN04 | Language-mix report (share of typing per enabled language, monthly) | 9 |
| AN05 | Autocorrect-accuracy self-report (accepted vs. undone ratio, trend) | 9 |
| AN06 | Clipboard usage insight (most-pinned folder, storage trend) | 9 |
| AN07 | Session-length and break-adherence insight (ties to HB01/HB02 if enabled) | 9 |
| AN08 | Goal-streak calendar view | 9 |
| AN09 | Export all personal analytics as CSV/JSON | 9 |
| AN10 | Simple "compare to last month" delta view — no leaderboard, no social comparison | 9 |
| AN11 | Correction-source breakdown: autocorrect vs. manual vs. AI rewrite, for transparency into how the final text was shaped | 9 |
| AN12 | Personal "quietest hours" report — purely descriptive, no behavioral nudging | 9 |
| DY01 | Delight Station master toggle (off by default); houses every non-essential flourish so none of it clutters the default experience | 8 |
| DY02 | Secret Code mode (leet/upside-down text) — moved here from the default Tools Strip, same accessibility warning as before | 8 |
| DY03 | Sound Board (local playback + best-effort share) — moved here from the default toolbar catalog | 8 |
| DY04 | Reaction-burst send effect (brief, cosmetic, reduce-motion-safe) | 8 |
| DY05 | Quiet one-time milestone acknowledgment (e.g., first 100,000 words typed) — local only, dismissible, never a notification | 8 |
| DY06 | Optional seasonal keyboard accent tied to an enabled holiday theme, purely decorative | 8 |

---
# ADDITIONS v1.6 — S-Panel AI: general chat, research & image results (full spec in docs/27_SPANEL_AI_CHAT_AND_IMAGES.md)
| ID | Feature | Stg |
|---|---|---|
| AI11 | General chat mode: AI opens as an open-ended assistant with no text selection required, full multi-turn Discussion | 5 |
| AI12 | Research mode: decompose → multi-search → synthesize → cited sources, freshness-aware | 5 |
| AI13 | Automatic intent routing (Edit/Chat/Research/Vision/Show-picture) with manual override chips | 5 |
| AI14 | Follow-up question suggestions after an answer, dismissible | 5 |
| AI15 | Rich answer rendering (headings/lists/tables/code) through the same sanitizer as Markdown/clipboard HTML | 5 |
| AI16 | Context-window management for multi-turn chat (token-budgeted trim, visible "summarized earlier context" note) | 5 |
| AI17 | Citation integrity rule: every externally-sourced claim traceable to a source chip; never a fabricated source | 5 |
| IR01 | Image-results strip in AI/Research answer cards (2-4 real photos, source-labeled) | 6 |
| IR02 | Pluggable ImageSearchProvider behind NetworkGate, with a working null-provider stub until a provider is contracted | 6 |
| IR03 | Relevance classifier: images shown only for visual/concrete questions (food, places, animals, objects), never by default | 6 |
| IR04 | Tap-to-expand full image viewer with source link, Save-as-reference, Insert via commitContent | 6 |
| IR05 | Vision Q&A on a user's own shared photo, honestly hedged for identification-style questions (expands AI07) | 6 |
| IR06 | Optional map/pin preview for place-identifying research answers | 8 |
| IR07 | Offline/Private mode disables image fetch with a clear text-only fallback note | 6 |
| IR08 | Mandatory safe-search + local category filter on every image query | 6 |
| IR09 | Never substitute a generated image for a missing real photo in a factual "what does X look like" answer | 6 |
| IR10 | Low-res-first thumbnail loading, capped at 4 images, never blocks the text answer | 6 |

---
# STAGE 3 STATUS LEDGER (working copy — 2026-12-14)
Statuses: `tested` = host implementation + passing automated tests; `implemented` = host code + tests exist but a listed runtime/device or UI-wiring part is still pending; `not_started` otherwise. Device/emulator checks remain blocked on H-13/H-21 (see `HUMAN_BLOCKERS.md`).

- K09 — implemented — `TypingPolicyResolver` maps text/email/URL/search/number/phone/password/code/long-form/chat profiles (`TypingPolicyAndTextToolsTest`); IME `EditorInfo` wiring pending.
- K10 — implemented — secure/password fields force Off, no suggestions/learning/clipboard/emoji, privacy-lock flag (`TypingPolicyAndTextToolsTest`); visible IME lock-chip rendering pending.
- K22 — tested — six layout JSON assets (`qwerty/azerty/qwertz/dvorak/colemak/workman`) + geometry-derived neighbour tests (`KeyboardLayoutTest`); engine `TouchLayout` parity tests.
- K31 — implemented — host latency pass: `sckool` decode mean 1.145 ms, p95 1.723 ms, max 2.079 ms (report run); low-end device p95 pending H-13.
- T01 — tested — geometry-derived `TouchLayout`, Gaussian `TouchModel`, layout distance/penalty tests + fixture table.
- T02 — tested — substitution/insertion/deletion/transposition edit model and mode limits (`DecoderRegressionTest`, `AutocorrectModesTest`).
- T03 — tested — trie dictionary + unigram/bigram `LanguageModel` ranking (`DecoderRegressionTest`).
- T04 — tested — multilingual union, language prior/momentum, Pidgin lexicon, no false flags (`AutocorrectModesTest`).
- T05 — tested — contextual `tru` → `try` only with bigram context (`DecoderRegressionTest`, `AutocorrectModesTest`).
- T06 — tested — `PersonalStore` 2-use learning, personal words protected, never-correct blacklist (`PersonalAndLockTest`).
- T07 — tested — `NextWordPredictor` bigram + frequency fallback, top 3 unique (`TypingPolicyAndTextToolsTest`).
- T08 — tested — hashed-pattern `MistakeMemory` (≤2000 LRU), repeat threshold, constant-time fast path (`PersonalAndLockTest`, `KeyboardLabTest`).
- T09 — implemented — EMA α=0.02 offsets clamped ±25% of key size, rendered geometry unchanged (`TouchModelTest`); device heatmap UI integration pending.
- T10 — implemented — `GlideDecoder` resample/prune/shape/location/LM rerank, sloppy-hello top-3 (`GlideDecoderTest`); IME worker-thread split and auto-space wiring pending.
- T11 — tested — `EmojiPredictor` cue map + local personal usage (`TypingPolicyAndTextToolsTest`).
- T13 — tested — `PunctuationModel` four-mark probabilities, threshold 0.3–0.85, autoInsert default off and ≥0.85 floor (`PunctuationModelTest`); settings UI binding pending Stage 7.
- T14 — tested — Off/Suggest/Conservative/Balanced/Aggressive thresholds + Lab monotonic false-correction test (`AutocorrectModesTest`, `KeyboardLabTest`).
- T15 — tested — per-language mode overrides take the weaker mode (`AutocorrectModesTest`).
- T16 — tested — standalone `i` and contraction fixes (`TypingPolicyAndTextToolsTest`).
- T17 — tested — `AutoCapitalizer` sentence starts + toggle (`TypingPolicyAndTextToolsTest`).
- T18 — tested — `EmoticonConverter` boundaries + toggle (`TypingPolicyAndTextToolsTest`).
- T19 — tested — `SuggestionPolicy` freeze on pointer down, lexical diversity, top 3, per-word dismissal (`SuggestionPolicyTest`).
- T21 — tested — incognito / no-personalized-learning flags gate learning and clipboard (`TypingPolicyAndTextToolsTest`); zero-DB-write device test pending Room integration.
- T25 — tested — `GreetingModel` day parts + localized suggestions (`TypingPolicyAndTextToolsTest`).
- T29 — tested — slang/swearing in starter lexicon, real-word guard keeps intentional words (`PersonalAndLockTest`, `AutocorrectModesTest`).
- T31 — tested — `CorrectionLock` single-backspace revert window, session pair lock, restored-word protection (`PersonalAndLockTest`).
- T35 — tested — `KeyboardLab` synthetic typist + metrics; report committed at `docs/KEYBOARD_LAB_REPORT.md`.
- T40 — implemented — touch calibration only with explicit consent through `LearningController` (`TypingPolicyAndTextToolsTest`); consent UI pending.
- AL01 — tested — Gaussian top-4 frames feed the beam path score (`decodeTouches`), cost table + 40 beam width, determinism 50 runs (`DecoderRegressionTest`).
- AL02 — implemented — glide decoder algorithm tested (`GlideDecoderTest`); UI-thread resample/prune and worker-thread rerank split pending IME wiring.
- AL03 — tested — all 15 fixtures incl. AZERTY negative + geometry assertions in CI (`DecoderRegressionTest`).
- AL04 — implemented — classifier + thresholds implemented/tested (`PunctuationModelTest`); settings binding pending.
- AL05 — tested — Mistake Memory keyed by SHA-256 touch-pattern hash, never raw mistyped text (`PersonalAndLockTest`).
- AL06 — tested — Correction Lock session-scoped exactly per 23§7 + D-49 clarification (`PersonalAndLockTest`).
- AL07 — tested — suggestion freeze + lexical diversity + per-word dismissal (`SuggestionPolicyTest`).
- G07 — implemented — context-aware Enter (CR-0003/ADR-0002): `EnterActionResolver` maps `EditorInfo` (multiline > NO_ENTER_ACTION > explicit action > KEYCODE_EVENT fallback) with 7 unit tests (`EnterActionResolverTest`); mark follows the action (`docs/11` §4 set, `EnterGlyphMappingTest`); Shift+Enter newline + Command-mode clean exit; swipe up newline / down hide (48dp, no double-fire); vertical long-press menu with only context-valid items (`EnterMenuTest`); executed once after `finishComposingText()` via `InputTarget.performEnter`. Device/emulator verification pending H-13; Send-with-reaction + pre-send check stay with XW01/XS01 (D-54).
- K01/UI01 note — R3 suggestion strip still paints no background per D-51/CR-0003. Balanced hides R3 by default; its prediction/autocorrect behavior remains active and R3 stays available in custom/Comfort row settings.
- K01 — tested — Balanced shows R1/R4/R5/R6/R7/R8; portrait/landscape visibility and stack height have `KeyboardStackGeometryTest` coverage. Updated keyboard screenshot captured on one Android 16 phone at 720×1640.
- K03 — tested — R4 taps inserted digits on the connected phone; ten centers aligned to R5 are covered by `KeyboardStackGeometryTest`. Number long-press alternatives pass `NumberAlternativesTest`; popup selection was not verified on device.
- K04 — tested — home/bottom anchors and symmetric Shift/Backspace widths share the R5 pitch grid (`KeyboardStackGeometryTest`); letter insertion, Shift, and Backspace taps were observed on the connected phone. Alternate layouts and device matrix remain separate evidence.
- K05 — in_progress — R8 drawing, sizing, and hit testing use the required Symbol Library | Comma | Emoji | Space | Sparkle/AI | Period | Enter order. CR-0011 wires index 0 → Characters & Symbols and index 2 → Visuals & Expressions (SY01/L04 implemented, device check pending); index 4 (Sparkle/AI) route still pending.

# STAGE 4 STATUS LEDGER
- G22 — in_progress — CR-0007 fixes the 8dp slop versus 48dp long-press cancellation conflict, keeps hold/swipe/cancel transitions forward-only, stages Enter swipe effects until release, gates suggestion selection after drag/slop, and resolves one secondary thumb as an independent key tap. CR-0008 cancels key hold, IME-picker hold, delete repeat, arrow repeat, and calculator history hold callbacks on cancel/detach. CR-0009 latches overlay ownership for key popups, the Enter menu, and the system IME picker; existing and later secondary pointers are rejected until the sequence resets. CR-0010 makes Shift-aware Enter outcomes independently testable for OFF, command, one-shot, and caps-lock modes. `IndependentTapTrackerTest` covers both already-down and later secondary pointers plus reset to two-thumb typing; CR-0010 tests are in progress. Root unit/lint, keyboard-view lint, app debug/release assembly, and registry verifiers pass; `verify_project.py --skip-gradle` reports 324 tests and zero violations, and `verify_pack.py` traces 617/617 IDs. An earlier installed G22 build on Xiaomi 9TRK854H9HRCT4R4 (320dpi) accepted one ordinary `a` tap and suppressed an 800ms 14dp drag. The latest APK has not been installed after prior MIUI cancellations (H-22); newer slices remain host-only verified. Full conflicting-pair coverage and device matrix remain open for Stage 4.
- TB01 — in_progress — default icon order, `apps` and `calculate` paths, rounded key icon parsing, bigger Menu (86%) and Mic (90%) ratios, lighter non-AI ink (`0.82f`), and highlighted AI halo (`alpha 48`, `0.90f`) are covered by icon/metrics tests. Calculator opened and evaluated `2+2=4` on device; Clipboard opens the full two-column in-IME panel (CR-0012/CR-0013, device check pending H-13/H-22). Menu, Translate, AI, Search, and Mic tap routes remain pending.
- G05 — in_progress — Backspace Mini Editing Center (CR-0012/CR-0013): three-mode state machine (`BackspaceGestureController`), grapheme-cluster deletion (`GraphemeUtils`, `InputTarget`), single-delete selection even when held, accelerating repeat (`90ms→40ms`), gradual upward-drift fix (`KeyboardView`), floating Undo/Redo/Delete-word menu (`BackspaceEditingMenu`). Host unit + scenario tests cover all 12 spec scenarios; on-device verification pending H-13/H-22; composing-span typing path not yet adopted.
- G24 — in_progress — compact Undo/Redo/Delete-word editing panel opened by hold + upward swipe on Backspace (CR-0012/CR-0013); Space-menu trigger and full operation-history preview panel remain pending.
- T20 — in_progress — validated Undo/Redo (`EditingHistoryTracker`) for keyboard-originated insertions, deletions, Shift replacements, Enter newlines, and clipboard pastes (CR-0012/CR-0013); autocorrect-undo UI buttons remain pending.
- AL11 — in_progress — 50-entry / 10-min ring buffer, 64-char `contextBefore` validation, batch edits, grouped hold-delete transactions, field-switch clear, secure-field disable, and `SanskriptIME.onUpdateSelection` proactive pruning (CR-0012/CR-0013). Host tests green; device verification pending H-13/H-22.
- CL01 — implemented — active-IME capture (`SystemClipboardBridge`), atomic checksummed `SKCLP1` persistence (`ClipboardStore`), 250-item unpinned capacity, live clip count on `MainActivity` feature list (CR-0012/CR-0013). Device check pending H-13/H-22.
- CL02 — implemented — wall-clock expiry (24h default history, optional separate pin expiry) with 5-min backward-clock rollback guard in `ClipboardManager`. Retention duration picker UI pending.
- CL03 — implemented — Pins tab and multi-token search across title/content/folder/type (`ClipboardManager`, inline search keyboard in `KeyboardView`). FTS index pending if history grows past 250.
- CL04 — implemented — offline heuristic auto-title and `renameClip` API (`ClipboardManager`). Online auto-title and rename UI pending.
- CL05 — in_progress — card metadata (type, pluralized chars/words, relative age) + Pin/Delete actions live in two-column card bottom bar (`ClipboardPanelLayout`, CR-0013); ⋮ menu and DOCX export pending.
- CL06 — implemented — HTML clip capture and copy-back preserved in `SystemClipboardBridge` and `ClipboardManager`. Rich paste-back UI format chooser pending (`CL12`).
- CL07 — implemented — built-in/custom folders (`All`/`General`/`Work`/`Personal`/`Memes`), Folders tab + horizontal chip rail, `moveToFolder`/`cycleFolder` APIs. Tags/smart collections/sorts pending.
- CL08 — implemented — offline type classification (`TEXT`, `URL`, `EMAIL`, `NUMBER`, `PHONE`, `RICH`, `CODE`) in `ClipboardManager.classifyType`. Media/table/audio types pending.
- CL09 — implemented — `SensitiveContentDetector` blocks `EXTRA_IS_SENSITIVE`, secure fields, incognito mode, OTP patterns, secrets, and Luhn payment cards; IME locks panel in password fields. Biometric vault pending.
- CL17 — implemented — pin-able items and multi-folder organization in two-column Clipboard panel (`ClipboardPanelLayout`: 2 columns, title max 2 lines, body max 4 lines, CR-0013). Device check pending H-13/H-22.
- UI01 — tested — shared number/letter pitch, matching touch geometry, row budget, key-radius token, and balanced outer-group tests pass; updated-APK screenshot was inspected on one Android 16 phone. Other form factors and accessibility modes remain H-13 evidence.
- SY01 — implemented (CR-0011/ADR-0010) — the two-library shell + official-data catalogue is unblocked: Unicode/CLDR data is Unicode-Inc.-licensed and freely redistributable, so H-14 no longer gates it (H-14 continues to gate only the third-party kaomoji datasets, SY03). Shipped: `LibraryPanelState`/`LibraryPanelLayout`/`LibraryPanelController` in `:keyboard-view` with two tabs, chip rail, virtualized grid, inline search keyboard, detail sheet, back order detail → search → close, overlay-ownership touch guards, and `dispatchBottomRow` routes (idx 0 → Characters, idx 2 → Visuals); `:symbols` provides models, FTS4 query builder, read-only asset database, repository, and `UserLibraryStore`. Unit tests cover the reducer, layout hit tests, query grammar, stable IDs and recents/favorites; `:keyboard-view` lint and `:app:assembleDebug` pass; `verify_project.py` 395 tests / 0 violations and `verify_pack.py` 617/617. `implemented`, not `tested`: no on-device execution yet (H-13/H-22); per-tab grouped results (SY05 wording), skin-tone long-press UI (SY04) and Rev-5 onboarding are separate rows.
- SY02 — implemented (CR-0011/ADR-0010) — `tools/unicode_import/fetch_sources.py` pins and SHA-256-verifies 13 Unicode/CLDR artifacts (`sources.lock.json`, retrieval 2026-12-16); `generate_library.py` parses them into `characters.db` (172,873 characters shipped: 172,619 safe / 254 advanced; 5,244 RGI emoji; FTS4) and writes `unicode_coverage_manifest.json` / `emoji_coverage_manifest.json` / `version.json`. Reconciliation closes exactly: 172,873 shipped + 2,048 surrogates + 137,468 private-use (Co, excluded — no bundled font mapping, master spec §9.4) + 12 noncharacters = 312,389 assigned. Known gaps recorded in the manifests: emoji-variation-sequences.txt 404s at Emoji 18.0 upstream; eaw parsed but column empty; named sequences/Unihan/IVD deferred. Provenance in `CHARACTER_DATA_SOURCES.md`; schema in `LIBRARY_DATA_SCHEMA.md`.
- SY05 — in_progress (CR-0011) — scoped per-tab search is live: FTS4 MATCH builder (quoted tokens, prefix, AND), `U+XXXX`/hex code-point queries, pasted-glyph exact lookup, 150 ms debounce with generation-tagged stale-result rejection, background-executor queries (no main-thread I/O), no cross-library mixing. Not done: grouped results across classes and the "unified" cross-tab presentation in the row wording; search tests against a fixture DB / device remain open.
- SY06 — implemented (CR-0011) — `UserLibraryStore`: recents FIFO capped at 50, dedupe on reinsert, per-tab favorites independent of recents, `clearRecents` never touches favorites, stable-ID-only records (hex/U+/space alphabet), atomic persist + corrupt-file fallback. Unit tests cover ordering, cap, tab separation, persistence round-trip and integrity. Device persistence check pending H-13.
- SY07 — in_progress (CR-0011) — grid rendering uses `Paint.hasGlyph` (cached) with an honest `U+XXXX` placeholder for missing glyphs; CJK/math code points render through the platform font stack. Not done: explicit multi-font CJK fallback stack tuning and `needs_cjk_font` warnings; device matrix (CJK/math/script rendering across API levels) pending H-13.
- L04 — implemented (CR-0011) — R8 index 2 (smiley/Emoji key) routes to `LibraryTab.VISUALS` of the shared panel; index 0 routes to `LibraryTab.CHARACTERS` (SY01). Draw + hit-test units pass; on-device route check pending H-13/H-22.
- SY03 — blocked — third-party kaomoji datasets (FontVibe ~82k, kaomoji-collection ~41k) require dataset license review (H-14). No kaomoji content ships in this slice; the Visuals tab ships official RGI emoji only. Nothing fabricated in its place.
- SY08 — blocked — stickers/GIF/meme providers require provider terms + API approval (H-8) and `NetworkGate` routing; rules pre-recorded in `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md`. Emoji search/insert within the Visuals tab is live (SY01/SY02); commitContent media insertion is not started.
- TL01 — in_progress — CR-0005 bimanual keypad remains implemented and phone-checked; CR-0006 adds calculus, matrix/vector, solver, finance, conversion, percentage-change, constants/combinatorics, and configurable precision/rounding. Engine/view tests, Android lint, and debug/release assemblies pass; current-build device screenshot and interactions await H-22.
- AL08 — in_progress — CR-0005 parser/goldens remain; CR-0006 extends the typed value model and deterministic grammar. Existing scalar/complex regressions and new vector/matrix/calculation tests pass; current APK installation remains pending H-22.
- MF01 — in_progress — CR-0005 scientific pages remain; CR-0006 adds Calc/Mat/Fin/Units/Set drawer access and configurable display precision/rounding. Tab geometry/reducer tests and Android lint pass; current-build visual/interactions await H-22.
- PF09 — in_progress — `docs/PRIVACY_DATA_MAP.md` created (persisted stores: clipboard `SKCLP1` plaintext scoped in `files/clipboard/`, `user_library_store.json` stable-IDs only, RAM-only editing history, no network egress, no text logging; auto-backup inclusion recorded as owner 2026-12-18 decision with the `docs/03_ARCHITECTURE.md` tension noted; `docs/PRIVACY_DATA_MAP.md` §5). Mandatory-doc set still missing: `PLATFORM_LIMITATIONS.md`, `ROADMAP.md`, `SECURITY.md`, `QA_PLAN.md`; `LICENSES.md` exists.
