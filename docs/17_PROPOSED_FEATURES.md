# 17 — PROPOSED FEATURES
> **v1.2 update:** under the owner's standing "add much more features" authorization, these are now **approved and merged** into the registry (IDs in parentheses): N-001 (XT01) N-002 (XT02) N-003 (XT03) N-004 (XT04) N-005 (XT05) N-006 (XT06) N-008 (XT07) N-009 (XT08) N-011 (XT09) N-013+N-094 (XI01) N-014 (XI02) N-016 (XI03) N-017 (XI04) N-019 (XL01) N-021 (XL02) N-024 (XL03) N-025 (XL04) N-026 (XL05) N-027 (XL06) N-029 (XW01) N-034 (XW02) N-036 (XA01) N-041 (XA02) N-044 (XA03) N-045 (XA04) N-046 (XA05) N-047 (XS01) N-050 (XS02) N-051 (XS03) N-068 (XU01) N-069 (XU02) N-070 (XU03) N-076 (XD01). **Everything else below remains `proposed` and must not be built until approved.**

(original header follows)
# 17b — Proposal list (rows marked above are approved)
Status of every row = `proposed`. The agent must NOT build these until the owner replies with IDs (e.g., "approve N-001…N-020", "approve all ★★★") — then they are merged into `02_FEATURE_REGISTRY.md` with real IDs and stages.
Legend: Value ★ (1–3) · Effort S/M/L · Stage: **1.0** (before Play launch) / **1.1** / **1.2+** · "Needs" = permissions/data/legal flags.

## 0. Top 20 recommended first (best value ÷ effort, low policy risk)
N-001 Smart Paste rules · N-002 Cleanup toolkit · N-004 Numbers↔words & amount-in-words · N-008 Locale typography engine · N-011 Phone/email/URL one-tap actions · N-013 Identity chips vault · N-016 USSD/dial-code shortcuts · N-019 Transliteration suite · N-021 Homophone & phonetic spelling help · N-024 Face-to-face interpreter · N-027 Calendar conversions (Hijri/Persian/Hebrew/Ethiopian…) · N-029 Tone check before send · N-034 Template packs · N-036 AAC "Speak for me" · N-041 Tremor assist · N-044 Voice editing commands · N-047 Sensitive-data guard · N-068 Adaptive row auto-collapse · N-070 In-keyboard quick settings · N-076 Backup via your own Drive/OneDrive.

## 1. Text power tools (everyday)
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-001 | **Smart Paste rules engine**: built-in + user rules run on paste (strip tracking params, trim, collapse spaces, format phone numbers, remove emoji, sentence-case, convert curly quotes); per-app rules; preview | everyone | 3 | S | local; extends CL12 | 1.0 |
| N-002 | **Cleanup toolkit** on selection: remove extra spaces/line breaks, join/split lines, sort, de-duplicate, number lines, bullets↔numbers, remove accents, reverse | everyone, pros | 3 | S | all undoable transactions | 1.0 |
| N-003 | Case & identifier converter: smart Title Case, Sentence, camel/snake/kebab/Pascal/CONSTANT | devs, writers | 2 | S | extends G01 | 1.0 |
| N-004 | **Numbers ↔ words** + **amount in words** for cheques/invoices (EN/FR/ES/AR/PT…; XAF, NGN, USD, EUR…) | business, banking | 3 | M | needs per-language rules + native QA | 1.0 (EN/FR), 1.1 rest |
| N-005 | Sum/avg/min/max of numbers found in selection | shoppers, accountants | 2 | S | | 1.0 |
| N-006 | Live word/char/sentence counter on selection with platform limits | writers, creators | 2 | S | extends GL01 | 1.0 |
| N-007 | Thread/SMS splitter: split long text into numbered parts (1/5) within limits | social, SMS | 2 | S | | 1.1 |
| N-008 | **Locale typography engine**: French non-breaking spaces before `: ; ? !`, « » „ “ quote styles, ¿ ¡, Hindi danda, Arabic punctuation spacing, smart dash/ellipsis toggles | all languages | 3 | M | native QA (H-11) | 1.0 |
| N-009 | Auto-pair quotes/brackets; wrap selection with quotes/brackets | everyone | 2 | S | | 1.0 |
| N-010 | Compare two clips/versions with highlighted diff | pros, students | 2 | M | reuse diff renderer | 1.1 |
| N-011 | **Detected phone/email/URL/address in selection → one-tap actions** (call, add contact, open, map, copy) | everyone | 3 | S | ML Kit Entity Extraction | 1.0 |
| N-012 | Business-card / contact-text scan → "Add contact" intent | sales, networking | 2 | M | camera + OCR | 1.1 |
| N-093 | Paste with attribution (append source URL/title) & quote formatting (`>` email quoting) | researchers | 1 | S | | 1.1 |
| N-095 | Bidi fixer: insert/clean directional marks for mixed Arabic/Hebrew + Latin/numbers | RTL users | 2 | S | | 1.1 |

## 2. Identity, local-life & quick insert
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-013 | **Identity chips vault**: name, emails, phones, addresses, ID numbers, bank/mobile-money numbers, tax IDs; offered by field type (email field → my emails); biometric; never auto-fills passwords | everyone | 3 | M | encrypted vault; no autofill-service policy risk | 1.0 |
| N-014 | Insert my current location as address/map link (opt-in; coarse or precise choice) | messaging | 2 | S | location perm just-in-time | 1.0 |
| N-015 | Contact chips: type `@name` → insert phone/email | everyone | 2 | M | READ_CONTACTS opt-in | 1.1 |
| N-016 | **USSD / dial-code shortcuts** (balance, mobile-money, data bundles) saved & grouped by carrier; one tap opens dialer with code (`#` encoded) | emerging markets | 3 | S | uses `ACTION_DIAL`; user-managed codes (no carrier claims) | 1.0 |
| N-017 | QR generator: clipboard text, URL, Wi-Fi credentials, contact card; big QR in S-Panel | everyone | 2 | S | local lib | 1.0 |
| N-018 | Timers/alarms/reminders from text ("remind me in 10 min") via system intents | everyone | 2 | S | alarm intents; entity extraction | 1.1 |
| N-094 | Quick payee/recipient chips for transfers (names + numbers; no payments made) | mobile-money users | 2 | S | folds into N-013 | 1.0 |

## 3. Language, culture & learning
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-019 | **Transliteration suite**: Hinglish↔Devanagari, Arabizi↔Arabic, romanization (pinyin/romaji/hangul), Cyrillic | multilingual | 3 | M | extends LG03 | 1.0 (Hindi, Arabic), 1.1 rest |
| N-020 | "Why this correction?" tap-to-explain (spelling/grammar rule) | learners | 2 | M | local rules + optional AI | 1.1 |
| N-021 | **Homophone/confusable suggestions** (their/there, ses/ces) + phonetic spelling help ("fone"→"phone") for dyslexia & learners | many | 3 | M | per-language data | 1.0 EN/FR, 1.1 rest |
| N-022 | Word lookup → examples → auto vocabulary builder → spaced repetition | learners | 2 | M | extends TL23 | 1.1 |
| N-023 | Offline travel phrasebook by situation with TTS | travelers | 2 | M | content + native QA | 1.1 |
| N-024 | **Face-to-face interpreter mode**: two-way speech/text, large mirrored text, auto-detect speaker side | travel, clinics, shops | 3 | M | extends TR01 mode C; ASR quality caveats | 1.1 |
| N-025 | IPA / Greek / Hebrew / chemistry / math palettes | students, linguists | 2 | S | Hub data | 1.0 |
| N-026 | Sub/superscript helper (H₂O, x², m/s²) with screen-reader caveat label | students | 2 | S | Unicode limits | 1.0 |
| N-027 | **Calendar conversions & insert**: Hijri, Persian, Hebrew, Ethiopian, Chinese lunar, Gregorian; religious/regional date formats | many cultures | 3 | M | verify algorithm accuracy; Hijri sighting variance disclosed | 1.1 |
| N-028 | Roman numerals, base converter, script-digit insertion | students, devs | 1 | S | | 1.1 |
| N-035 | Name tools: McDonald/O'Neil capitalization, spell-out via phonetic alphabet, pronunciation TTS | support, reception | 1 | S | | 1.2 |

## 4. Writing assistance
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-029 | **Tone check before send** (opt-in): flags harsh/ambiguous text, offers softer version; never blocks | everyone | 3 | M | on Enter long-press/menu; local-first | 1.0 |
| N-030 | Sentence completion "ghost text" (on-device, opt-in, accept by gesture) | writers | 2 | L | ownership caution (D2); off by default | 1.2 |
| N-031 | Readability & style lens (level, passive voice, repeats, filler, long sentences) | students, pros | 2 | M | English first | 1.1 |
| N-032 | Subject/headline/hashtag/caption helpers | creators | 2 | S | | 1.1 |
| N-033 | Citation helper (APA/MLA/Chicago from URL/DOI metadata) | students | 1 | M | network, privacy notice | 1.2 |
| N-034 | **Template packs** by industry (customer support, sales, teaching, landlords, job hunting, church/community, small shops) editable, localized | SMEs | 3 | S | content; native QA | 1.0 |
| N-096 | Voice search for emoji/GIF/symbol | everyone | 1 | S | | 1.2 |

## 5. Accessibility & inclusion (highest social impact)
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-036 | **AAC "Speak for me"**: type → speak aloud, phrase boards, quick phrases, saved voices/speeds | speech impairment, non-verbal | 3 | M | on-device TTS | 1.0 |
| N-037 | Live-caption conversation mode (large text, speaker turns) | deaf/hard of hearing | 3 | M | ASR limits; honest labeling | 1.1 |
| N-038 | **Braille input** (6-dot touchscreen) | blind users | 3 | L | follow TalkBack braille conventions; user testing with blind users | 1.1 |
| N-039 | Switch scanning, dwell typing, one-switch access | motor impairment | 3 | L | extends AC03 | 1.1 |
| N-040 | Stylus handwriting in any text field (IME stylus-handwriting API; Android 14+) | tablet/S-Pen | 2 | M | verify API behavior | 1.1 |
| N-041 | **Tremor assist**: touch stabilization, ignore accidental multi-touch, hold-to-confirm, bigger hit areas | tremor, elderly | 3 | M | extends G20 | 1.0 |
| N-042 | Cognitive-ease mode: icon+word phrase boards, step-by-step prompts, fewer choices | cognitive disability, low literacy | 2 | M | | 1.1 |
| N-043 | Head/face-gesture typing via front camera (research) | severe motor impairment | 2 | L | research; camera privacy | 1.2+ |
| N-044 | **Voice editing commands** ("select last sentence", "capitalize that", "delete that", "scratch that") | hands-busy, RSI | 3 | M | extends VO04 | 1.0 |
| N-045 | Sunlight mode: auto high-contrast via ambient-light sensor | outdoors | 2 | S | no permission | 1.0 |
| N-046 | Walking/in-car mode: auto fat-finger + larger keys via accelerometer | commuters | 2 | S | no permission | 1.0 |

## 6. Safety & privacy
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-047 | **Sensitive-data guard** (opt-in): warns before sending card/ID/secret-looking text; one-tap redact | everyone | 3 | M | local detectors; runs only on Enter | 1.0 |
| N-048 | Link safety: lookalike-domain & suspicious-pattern warnings, tracking-param strip | scam targets | 2 | M | local heuristics; never "safe" claims | 1.1 |
| N-049 | Secure Notes in keyboard (biometric) for short secrets | everyone | 2 | S | extends CL09 | 1.1 |
| N-050 | Privacy report: what's stored, what left the device (ledger visual), one-tap clear | privacy-minded | 2 | S | extends PR02 | 1.0 |
| N-051 | Auto-clear sensitive history entries after N seconds/minutes | everyone | 2 | S | | 1.0 |

## 7. Productivity & professional
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-052 | Developer pack: JSON prettify/validate, base64/URL encode, UUID, epoch, hex/RGB/HSL, regex tester, lorem ipsum, SHA hash, git/shell snippets | devs | 2 | M | extends L05 | 1.1 |
| N-053 | Table tools: pasted sheet → Markdown/CSV/JSON; transpose; column sum | office | 2 | M | | 1.1 |
| N-054 | Meeting mode: record → transcribe → summarize → tasks (local when possible) | pros | 2 | L | extends VO06 | 1.2 |
| N-056 | Business helpers: VAT/tax packs by country (dated, assumptions shown), invoice numbering, price-list snippets, receipt→expense CSV | SMEs | 2 | M | extends TL22; jurisdiction data owner-verified | 1.1 |
| N-058 | Daily briefing in S-Panel Home (weather, time, next calendar event) | everyone | 1 | S | calendar opt-in | 1.2 |
| N-059 | Downloadable offline reference packs (dictionary, Wikipedia extracts) | low-connectivity | 2 | L | data licenses | 1.2 |
| N-060 | Reader-mode mini browser in S-Panel (sandboxed WebView, JS off by default) | researchers | 2 | L | security risk; strict review | 1.2 |

## 8. Social & fun
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-061 | Sticker maker: photo cut-out/draw/emoji mashup → packs; `commitContent` | social | 2 | L | extends SY09 | 1.2 |
| N-062 | Caption/bio styling & separators with accessibility warning | creators | 1 | S | | 1.2 |
| N-064 | Theme scheduler & seasonal/holiday themes by locale/time/battery/app | everyone | 2 | S | extends TH04 | 1.1 |
| N-065 | Typing insights & gentle achievements/weekly report (opt-in, local; no nag) | everyone | 2 | S | extends GL01 | 1.1 |
| N-066 | Import your own sound samples as a custom key-sound pack | personalizers | 1 | M | user-owned files only | 1.2 |

## 9. Ergonomics & UX innovation
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-067 | **Thumb-arc layout** (curved rows) for one-handed typing | big-phone users | 3 | L | prototype + user study | 1.1 |
| N-068 | **Adaptive row auto-collapse**: hide R1/R2 while typing fast, reveal on pause/pull | everyone | 3 | M | solves 9-row height; user-controlled | 1.0 |
| N-069 | Gesture coach: gently teaches unused gestures; dismissible; never repeats | new users | 2 | M | extends ON02 | 1.0 |
| N-070 | **In-keyboard quick settings** (swipe down on grabber: theme, sound, haptics, height, one-hand) | everyone | 3 | S | | 1.0 |
| N-071 | Reach-map calibration wizard (user taps targets → thumb arc → key offsets) | ergonomics | 2 | M | consent (T40) | 1.1 |
| N-072 | Foldable posture awareness (tabletop/book modes) | foldables | 1 | S | extends K41 | 1.2 |
| N-073 | Edge swipe to summon S-Panel | power users | 2 | S | must not conflict with system gestures | 1.1 |

## 10. System integration
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-075 | System spell-checker service using Sanskript dictionaries (underlines in other apps) | everyone | 2 | M | Android spell-checker framework | 1.1 |
| N-076 | **Backup/sync via the user's own Google Drive (app-data folder) / Microsoft OneDrive (app folder)**, client-side encrypted — works with their Google/Microsoft sign-in and reduces backend need | everyone | 3 | M | verify current APIs/quotas; Apple sign-in users use file export | 1.0/1.1 |
| N-077 | Device-to-device migration (selective) | upgraders | 1 | S | | 1.1 |
| N-079 | Automation intents for Tasker-style tools (permission-guarded) | power users | 1 | M | | 1.2 |
| N-082 | Desktop pairing: send clip/text to PC browser (E2EE) | office | 2 | L | needs backend/relay | 1.2 |
| N-083 | Community theme/pack gallery (moderated) | personalizers | 2 | L | = stage 11 marketplace family | 11 |

## 11. Wellbeing
| ID | Idea | Helps | ★ | Eff | Notes | Stage |
|---|---|---|---|---|---|---|
| N-085 | Gentle break reminders for long typing sessions (opt-in; suggests voice typing) | heavy typists | 1 | S | | 1.2 |

## 12. Deliberately NOT proposed (and why)
Reading incoming notifications/messages or other apps' screens (AccessibilityService/NotificationListener = policy & privacy risk) · cloud keystroke logging/"full typing history" · ads or monetizing typed text · auto-sending messages · fake-Unicode "bold/italic" as default formatting (breaks screen readers/search) · SMS/call-log reading for OTP/recents (Play restricted) · "100% private" claims while online features exist · unverified medical/legal/financial advice features · scraping paywalled content.

## 13. How to approve
Reply with IDs or groups: e.g., **"approve top 20"**, **"approve all ★★★"**, **"approve section 5"**, or **"approve everything for 1.0 + 1.1"**. The agent (or I) will then assign registry IDs, stages, acceptance criteria and add them to the build plan; effort in the build grows accordingly — see stage gates.
