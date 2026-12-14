# 26 — THE WORKSHOP (v1.5: scaling to 600 features without clutter)
**Design thesis.** An entire workshop fits in one spot only if most of its tools are put away until you reach for them. Sanskript organizes every non-core capability into **Stations** — self-contained toolkits with one master switch each. A new user sees the same clean 9-row keyboard and 5-icon toolbar as always; a power user can light up a dozen Stations and never see one they didn't ask for. This doc is the second half of the registry: it adds 209 features (IDs below) on top of the 391 already specified, reaching **600**, and it is also where I exercised real editorial judgment — a few existing items were re-homed, not just more items added (§4).

## 1. How a Station works
- **One master toggle** (Settings → Workshop, and the Menu sheet). Off = invisible everywhere (toolbar catalog, Menu sheet, Tools Strip, search) but **data already created is never deleted** by toggling off.
- **Preview before enabling**: "What's in this Station" sheet lists its tools, any permission it needs, and rough storage footprint — no surprises.
- **My Bench**: a personal, cross-Station shelf (up to 12 tools) shown at the top of the Menu sheet, independent of the 5 fixed toolbar slots. This is the real answer to "600 features, zero clutter": the Menu sheet's search finds anything, but the user's own Bench is the only list they see by default.
- **Recommended Stations at onboarding** (WS03): the user picks a profile (Student · Business · Developer · Creative · Multilingual household · Accessibility-first · Minimalist) and 3–5 relevant Stations are pre-enabled; everything else stays off until asked for.
- **Discovery, not memorization**: Station search matches the problem, not just the tool name ("cheque" finds Amount-in-words; "split the bill" finds the trip-cost splitter).
- **Nothing here changes the core promise**: typing, the 9 rows, the toolbar, and the S-Panel work exactly as specified in docs 01/18 with zero Stations enabled.

## 2. Station list (18 stations, 209 features)
Each table below is a Station. Column 1 is the feature ID (goes in `02_FEATURE_REGISTRY.md`), column 2 is what it does. Default Stage (where it's built) is noted once per Station heading; a handful of rows override it.

### WS — Workshop System itself (the meta-Station; Stage 7, WS03/06/07 at Stage 9)
| ID | Feature |
|---|---|
| WS01 | Station architecture: every optional tool belongs to exactly one Station; one master toggle per Station; disabling hides UI only, never deletes data |
| WS02 | **My Bench**: personal cross-Station shelf, up to 12 tools, shown at the top of the Menu sheet |
| WS03 | Recommended Stations by onboarding profile (Student/Business/Developer/Creative/Multilingual household/Accessibility-first/Minimalist) |
| WS04 | Station search indexes tool names, synonyms, and the problem solved, not just the label |
| WS05 | "What's in this Station" preview sheet (tools, permissions, storage) shown before enabling |
| WS06 | After ≥5 uses of a tool, offer to pin it to My Bench — dismissible once, never repeats |
| WS07 | Local Station-usage report; one-tap "tidy up" disables Stations unused in 60 days (never auto-disables without asking) |

### WR — Writing Studio (Stage 5)
| ID | Feature |
|---|---|
| WR01 | Paragraph restructure: turns a wall of text into labeled sections with suggested headings |
| WR02 | Outline builder: bullet notes → intro/body/conclusion structure before drafting |
| WR03 | Active-voice converter for a selection, before/after preview |
| WR04 | Repetition finder: highlights overused words/phrases in a long draft with synonym swaps |
| WR05 | Consistency checker: inconsistent spelling or capitalization of the same term across a draft |
| WR06 | Reading-level target dial: rewrite to a chosen grade/CEFR level, before/after shown |
| WR07 | Email signature manager: multiple signatures, auto-insert by account/app profile |
| WR08 | Letter/document formatter: date line, salutation, closing conventions per country/language |
| WR09 | Pull-quote extractor: finds the most shareable sentence in a draft for captions |
| WR10 | Inline thesaurus (tap a word → ranked synonyms with register/formality tags) |
| WR11 | Draft version compare & restore (last N AI-assisted versions of one draft, diff view) |
| WR12 | Dictation auto-splits into bullets when the speaker pauses or lists items |

### MF — Math & Finance Workshop (Stage 5; MF16 at Stage 6)
| ID | Feature |
|---|---|
| MF01 | Scientific calculator mode (trig, log, exponent, constants) inline |
| MF02 | Graphing calculator: plot a typed function, pinch-zoom, inline in S-Panel |
| MF03 | Statistics pack: mean/median/mode/stdev/variance from a pasted number list |
| MF04 | Amortization schedule generator (loan, rate, term → table + chart, exportable) |
| MF05 | Group expense splitter (who-owes-who from a list of shared costs) |
| MF06 | Payroll/overtime calculator, locale-configurable multiplier |
| MF07 | Discount/markup/margin calculator with before/after price |
| MF08 | Break-even calculator (fixed cost, variable cost, price → units needed) |
| MF09 | Savings-goal calculator (target + timeframe → required monthly amount) |
| MF10 | Currency-move check on demand ("USD/XAF moved >2% since you last looked") — checked on open, never a push notification |
| MF11 | Multi-currency cart total: sum amounts in different currencies to one target |
| MF12 | Tip & service-charge calculator with split-by-people |
| MF13 | Engineering unit pack: pressure, torque, data storage, fuel economy |
| MF14 | Live binary/hex/octal/Roman-numeral converter with inline insert |
| MF15 | Saved named formulas ("Rent split") reusable with your own variables |
| MF16 | Receipt OCR → one-line expense entry (vendor, amount, date, category) |

### LB — Language Lab (Stage 8)
| ID | Feature |
|---|---|
| LB01 | Per-language grammar-rule explainer on an underline (the rule, not just the fix) |
| LB02 | Inline verb-conjugation lookup for the active language |
| LB03 | Gendered-noun helper: flags mismatched articles/adjectives where the language has grammatical gender |
| LB04 | Formality/politeness-level switch per language, with honest per-language coverage labels |
| LB05 | Regional spelling toggle (British/American English, European/Brazilian Portuguese…) |
| LB06 | False-friend warning between the user's enabled languages |
| LB07 | On-device pronunciation coach: record yourself, compare to reference audio |
| LB08 | Minimal-pairs drills for sounds absent from the user's first language |
| LB09 | Idiom/expression explainer with a plain-meaning gloss, not word-for-word |
| LB10 | Fingerspelling reference chart for common greetings (static reference, not recognition) |
| LB11 | Saved language-pair presets ("EN↔FR") for one-tap translate switching |
| LB12 | Script-tracing practice (Arabic/Devanagari/Hanzi letterforms) inside the Drawing module |
| LB13 | Number-naming beyond digits per language (long/short scale, regional number words) |
| LB14 | User-edited honorific/title inserter (Mr./Dr./Chief/Alhaji…), respectful and user-controlled only |
| LB15 | Date/address format localizer applied automatically on insert |
| LB16 | Metric↔imperial hint when a number+unit is typed to a contact known to use the other system |
| LB17 | One word checked against every enabled language at once, with the matching language tagged |
| LB18 | Plain-language lookup for common abbreviations/emoji shorthand across the user's languages |

### DW — Developer Workshop (Stage 5)
| ID | Feature |
|---|---|
| DW01 | JSON/YAML/XML format, validate, minify |
| DW02 | Base64 / URL / HTML-entity encode-decode |
| DW03 | UUID/ULID generator, epoch↔date converter |
| DW04 | Color-code converter (HEX/RGB/HSL/CMYK) reusing the theme color engine |
| DW05 | Regex tester with live match highlighting and named-group breakdown |
| DW06 | Cron-expression plain-English explainer |
| DW07 | SQL formatter (indentation, keyword casing) |
| DW08 | Conventional-commit message helper (type/scope/subject fields) |
| DW09 | Realistic placeholder-data generator (names, emails, dates) for mockups/tests |
| DW10 | Hash generator (SHA-256/512; MD5 shown with a weak-hash warning) |
| DW11 | Diff viewer for two pasted code/text blocks with copy-merged-result |
| DW12 | Pretty-printer for pasted API/JSON responses with collapsible nodes |
| DW13 | Saved terminal-command snippets (with placeholders), separate from text snippets |
| DW14 | Semantic-version bump helper |

### CS — Creative Studio (Stage 6)
| ID | Feature |
|---|---|
| CS01 | Palette extractor from a photo → usable as a custom theme seed |
| CS02 | Gradient generator (2–4 stops, angle) exportable as CSS/SVG/theme background |
| CS03 | Photo markup: arrows, boxes, blur-redact a region, text labels |
| CS04 | Meme/caption templates with platform-aware safe-area guides |
| CS05 | ASCII-art text banner generator |
| CS06 | Typography preview card: one sentence rendered in several bundled display fonts |
| CS07 | Sticker combiner v2: layer up to 4 emoji/shapes with offset/scale, export PNG |
| CS08 | Avatar/favicon cropper (square/circle, multiple export sizes) |
| CS09 | Business-card text layout → image or vCard export |
| CS10 | Watermark stamp (text or small logo) for exported sketches/stickers |
| CS11 | Vector shape library for Drawing: arrows, speech bubbles, callouts, frames |
| CS12 | Handwriting style presets for sketch-to-sticker export (marker, brush, pencil) |
| CS13 | Mood-board grid: arrange up to 6 saved images/colors from the Library |
| CS14 | Styled QR codes (color, embedded logo, rounded modules) |

### HB — Health & Wellbeing (Stage 8; none are medical features, all local, most off by default)
| ID | Feature |
|---|---|
| HB01 | Posture/typing-break reminder (configurable interval, off by default) |
| HB02 | Eye-rest prompt tied to session length |
| HB03 | Hydration reminder (plain interval, no tracking claims) |
| HB04 | Gratitude-journal prompt templates saved as private Notes |
| HB05 | One-tap private mood check-in (emoji scale), explicitly labeled "a personal note, not a medical tool" |
| HB06 | Breathing-pause helper (visual timer) from the Smart Menu |
| HB07 | Local, opt-in "time in Sanskript today" insight |
| HB08 | Private "write it out" scratch note, never synced/exported unless the user chooses to |
| HB09 | Light habit tracker (up to 5 custom habits, local streak) |
| HB10 | Calm/soft key-sound pack bundle (a sound pack, not a wellness claim) |

### FM — Family Station (Stage 8)
| ID | Feature |
|---|---|
| FM01 | Multiple typing profiles on one shared device, PIN-protected |
| FM02 | Homework templates (book-report outline, essay structure, math show-your-work) |
| FM03 | Simple local chore/allowance tracker list (not a payments feature) |
| FM04 | Shared family phrase book (Wi-Fi password, pickup time) as a snippet folder |
| FM05 | Simpler-synonym thesaurus mode for a Kids profile |
| FM06 | Quick-insert for saved family dates, no calendar/contacts permission required |
| FM07 | Curated large-target sticker-only emoji set for Kids Mode |
| FM08 | Kids Mode disables cloud AI/web search by default; local-only tools stay on |

### BC — Business & Commerce (Stage 8)
| ID | Feature |
|---|---|
| BC01 | Invoice line-item builder → PDF/DOCX export with saved business details |
| BC02 | Quotation/estimate template with validity date and terms |
| BC03 | Receipt scan → one-line expense entry (extends MF16 into a running ledger note) |
| BC04 | Editable customer-reply macros by intent (order status, refund policy, hours) |
| BC05 | Price-list snippet: paste a product+price table, auto-align |
| BC06 | Loyalty/points calculator, configurable rate |
| BC07 | Barcode (Code128/EAN) generate/read alongside the existing QR tools |
| BC08 | Opening-hours formatter → consistent multi-language snippet |
| BC09 | Simple inventory-count Note template |
| BC10 | Appointment-slot proposal template (3 clean time options) |
| BC11 | Tone-checked review-reply templates (thank-you, address-concern, neutral) |
| BC12 | Tax-inclusive/exclusive price toggle, jurisdiction rate user-entered and dated |

### TV — Travel & Local Life (Stage 8)
| ID | Feature |
|---|---|
| TV01 | Offline emergency-number reference by country (static, dated dataset) |
| TV02 | Packing-list generator by trip type, editable checklist Note |
| TV03 | Time-zone meeting planner → one clean sentence of overlapping hours |
| TV04 | Trip-cost splitter, multi-currency aware (reuses MF05/MF11) |
| TV05 | Address reformatter for the destination country's convention |
| TV06 | Visa/document reminder note (user-entered facts, not legal advice) |
| TV07 | Local-custom phrase pack per destination (greetings, polite requests) |
| TV08 | Flight/hotel confirmation parser → clean trip-summary note |
| TV09 | Distance & fuel-cost estimator for a simple trip budget |
| TV10 | "Translate the menu" combined OCR+translate mode tuned for short food text |

### SC — Security & Privacy Workshop (Stage 8)
| ID | Feature |
|---|---|
| SC01 | Live password-strength meter in the password generator |
| SC02 | Memorable word-list passphrase generator alongside random-character mode |
| SC03 | 2FA backup-code safe storage in the Vault, biometric-gated, never auto-filled into forms |
| SC04 | Secure-note self-destruct timer (first-view or N-hour expiry) |
| SC05 | "Who can see this" explainer before any cloud-AI call on text with detected personal data |
| SC06 | Device-security checklist in the Privacy dashboard (screen-lock, backup-encryption status) |
| SC07 | One-tap "export everything, then wipe" for someone leaving a shared/borrowed device |
| SC08 | Faster auto-clear timer for secret-looking clipboard content specifically |
| SC09 | Redaction tool: one tap replaces digits/emails/names with placeholders before sharing |
| SC10 | Local, dismissible security-tip bundle, never account-specific |

### AB — Accessibility Workshop (Stage 7)
| ID | Feature |
|---|---|
| AB01 | Color-vision simulation preview in Theme Studio (3 common types) |
| AB02 | Multiple saved TTS voice/speed/pitch profiles, quick-switch |
| AB03 | Word-by-word reading highlight during TTS playback |
| AB04 | Simplified-icon mode: larger, higher-contrast, fewer per row |
| AB05 | One-handed micro layout for very small phones (2-row alphabet cycling) |
| AB06 | Extra-long press-tolerance profile for users who need more time |
| AB07 | Large-subtitle style for the live-caption conversation mode |
| AB08 | Haptic-only mode: strong distinguishable patterns, no sound at all |
| AB09 | "One thing at a time" mode: hides optional chips/suggestions, letters + send only |
| AB10 | Single-task lock: stay in one S-Panel module, hide navigation, for supported-use scenarios |

### SM — Social & Community (Stage 8)
| ID | Feature |
|---|---|
| SM01 | Per-platform caption formatter with live character-limit counter |
| SM02 | Hashtag formatter/cleaner (dedupe, casing, count limit) — no trend discovery |
| SM03 | RSVP/invite reply templates (yes/no/maybe, plus-one, dietary note) |
| SM04 | Editable icebreaker/conversation-starter snippets by category |
| SM05 | Birthday/congratulations generator by relationship tone |
| SM06 | Careful, tone-checked condolence message templates |
| SM07 | Group-chat poll text formatter |
| SM08 | Merge one template + a name list into personalized copies, each reviewed before sending — never auto-sends |
| SM09 | Community/club announcement template pack, localized |
| SM10 | Private "drafts before send" stat for your own messages (local only) |

### ED — Learning & Education (Stage 8)
| ID | Feature |
|---|---|
| ED01 | Pomodoro-style study timer from the Smart Menu, logs to Glance stats |
| ED02 | Exam/deadline countdown chip from a detected date |
| ED03 | Grade/GPA calculator (weighted average) |
| ED04 | Essay scaffolding: thesis → 3 supporting points → conclusion skeleton |
| ED05 | Citation generator (APA/MLA/Chicago) from manually entered fields |
| ED06 | Subject-specific snippet packs (science formulas, citation formats) |
| ED07 | Local language-learning streak and daily goal |
| ED08 | Flashcard quick-create from any selected text, your own definition |
| ED09 | Study-group message templates (meeting proposal, topic split) |
| ED10 | Math show-your-work step formatter |
| ED11 | Reading-comprehension question generator from a pasted short passage |
| ED12 | Vocabulary-of-the-day from the user's own saved word list, spaced-repetition ordered |
| ED13 | Messy class notes → headed outline converter |
| ED14 | Constructive-feedback phrase starters for peer review |
| ED15 | Bibliography/works-cited builder across one writing session |
| ED16 | Extra-conservative classroom-safe writing mode for Teen profiles (no cloud AI by default) |

### AM — Automation & Macros Workshop (Stage 8)
| ID | Feature |
|---|---|
| AM01 | Macro recorder: record a tap/text sequence once, replay with one tap |
| AM02 | Conditional snippets (different text by field type/app/time of day) |
| AM03 | Scheduled snippet placeholders (today's date, week number) resolved at insert time |
| AM04 | Clipboard automation rule (e.g., auto-strip tracking params on copy, extends XT01) |
| AM05 | Multi-step "recipe" chaining existing tools (OCR → Translate → Insert) as one named action |
| AM06 | Trigger-word expansion with a `{cursor}` placeholder mid-sentence |
| AM07 | Quick-reply automation per contact-free label ("Work", "Family") |
| AM08 | One-tap "apply my usual cleanup" (a saved Cleanup Toolkit combination) |
| AM09 | Batch rename/number a list of pasted lines |
| AM10 | Export a macro/recipe as a shareable file, same format family as layout/theme export |
| AM11 | Local macro usage log for your own review |
| AM12 | Safety rail: automations never auto-send or perform an irreversible action without a tap to confirm |

### HI — Hardware Integration (Stage 8; HI12 at Stage 6)
| ID | Feature |
|---|---|
| HI01 | Bluetooth/USB print of a Note or Clip where a print framework is available |
| HI02 | NFC tap-to-share a clip between two Android devices (verify current API support) |
| HI03 | Full external-keyboard shortcut parity for every ActionRegistry binding |
| HI04 | Stylus pressure-sensitive drawing on supported devices |
| HI05 | Stylus hover preview before touch, on supported devices |
| HI06 | Smartwatch companion complication: today's word count/WPM at a glance |
| HI07 | Desktop-mode (DeX/ChromeOS) layout: wider S-Panel, hover states, right-click parity |
| HI08 | Game-controller/D-pad navigation for the companion app |
| HI09 | "Hide sensitive chips" quick toggle when casting/screen-sharing is detected |
| HI10 | Minimal compact-keyboard variant for foldable cover screens |
| HI11 | Wear OS tile: today's stats + one-tap incognito toggle |
| HI12 | Android Auto safety lock: switches to voice-only input while connected, no text entry while driving |

### AN — Analytics & Insights (Stage 9; all local, all opt-in)
| ID | Feature |
|---|---|
| AN01 | Personal key-usage heatmap feeding the thumb-heatmap model (T09) |
| AN02 | Weekly typing report (words, WPM trend, top autocorrect saves), shareable export |
| AN03 | "Most-used tools" ranking feeding My Bench suggestions (WS06) |
| AN04 | Language-mix report (share of typing per enabled language, monthly) |
| AN05 | Autocorrect-accuracy self-report (accepted vs. undone ratio, trend) |
| AN06 | Clipboard usage insight (most-pinned folder, storage trend) |
| AN07 | Session-length and break-adherence insight (ties to HB01/HB02 if enabled) |
| AN08 | Goal-streak calendar view |
| AN09 | Export all personal analytics as CSV/JSON |
| AN10 | Simple "compare to last month" delta view — no leaderboard, no social comparison |
| AN11 | Correction-source breakdown: autocorrect vs. manual vs. AI rewrite, for transparency into how the final text was shaped |
| AN12 | Personal "quietest hours" report — purely descriptive, no behavioral nudging |

### DY — Delight (opt-in, off by default; Stage 7)
A deliberately small, deliberately *optional* Station — see §4 for why this exists as its own Station rather than living in the default toolbar.
| ID | Feature |
|---|---|
| DY01 | Delight Station master toggle (off by default); houses every non-essential flourish so none of it clutters the default experience |
| DY02 | Secret Code mode (leet/upside-down text) — moved here from the default Tools Strip, same accessibility warning as before |
| DY03 | Sound Board (local playback + best-effort share) — moved here from the default toolbar catalog |
| DY04 | Reaction-burst send effect (brief, cosmetic, reduce-motion-safe) |
| DY05 | Quiet one-time milestone acknowledgment (e.g., first 100,000 words typed) — local only, dismissible, never a notification |
| DY06 | Optional seasonal keyboard accent tied to an enabled holiday theme, purely decorative |

## 3. Totals
391 (docs 01–25) + 209 (this doc) = **600 features**, covering ID prefixes `WS WR MF LB DW CS HB FM BC TV SC AB SM ED AM HI AN DY`.

## 4. Editorial changes made while reaching 600 (I used the designer's authority I was given)
- **D-40 — Secret Code and Sound Board demoted to the opt-in Delight Station.** They were previously in the default Tools Strip / toolbar catalog (SY10, 11_ICON_CATALOG). At 600 features, a professional keyboard earns the right to be playful *optionally*, not by default. Their IDs (SY10) and behavior are unchanged; only their default visibility moved. See `09_DECISIONS_AND_ERRATA.md` D-40.
- **D-41 — Stations, not a flat feature list, is the scaling mechanism.** Going from ~390 to 600 features by simply adding more toolbar/menu entries would have produced exactly the clutter the owner warned against. The Station architecture (one toggle, one preview, one search index, one Bench) is the actual design answer to "more features without inconvenience."
- **D-42 — No gamification beyond private streaks.** Explicit scope decision: no mini-games, no points-for-typing, no leaderboards, no social feed. This keeps the "real workshop, not a toy" identity intact even at 600 features.

## 5. What I still deliberately did not add (even at 600)
Mini-games/trivia contests · social feed or leaderboards beyond a private streak · dating/matchmaking tools · astrology/horoscope content · crypto-trading or investment-advice tools · ad-supported anything · a chat-platform replacement · medical diagnosis or dosage tools · legal-advice document generation beyond simple user-filled templates · any autonomous auto-posting/auto-replying without a tap · anything requiring background reading of other apps' notifications or screens. These would either break the privacy/safety rules already set in `AGENTS.md`/`07`, or dilute the product's identity as a serious tool. If the owner wants any of these reconsidered, open a Change Request per `22`.

## 6. Where these land in the UI
- Toolbar (R1) and its catalog: unchanged (01§6, 11§2) — Stations never add a 6th toolbar icon by default.
- **Menu sheet** (18§11): its category rows are now the Station list (searchable, same tile layout); "Pinned & recent" row = My Bench.
- **Tools Strip** (123 layer, 01§4.12): shows only tools from *enabled* Stations plus the always-on core set.
- **Companion app**: new "Workshop" entry point (19§3.19) — station list with toggles, previews, My Bench manager, usage report.
- **Onboarding** (14§2): new step offers Station profiles (WS03) right after the language step.
