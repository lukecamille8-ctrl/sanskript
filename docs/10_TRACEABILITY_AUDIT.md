# 10 — TRACEABILITY AUDIT (second full pass over all 5 attachments + owner briefs)
Attachments audited: **(1)** features / proximity autocorrect / theme-engine prompt / symbol-hub prompt / markdown prompt = "D1"; **(2)** brand + UI/UX guide + evidence-led research = "D2"; **(3)** 30 wishes = "D3"; **(4)** 30 more wishes = "D4"; **(5)** master spec (OmniType) = "M". Plus owner message 1 (U) and message 2 (v1.1: icons, more comprehensive).
Method: every bullet/heading of every source was mapped to ≥1 registry ID; gaps found were added in registry "ADDITIONS (v1.1)". `tools/verify_pack.py` re-proves that all IDs exist and that every registry ID is traced here or in 15.

## A. Gaps found in the first pack and fixed (changelog v1.0 → v1.1)
| Gap | Fix |
|---|---|
| Toolbar/R2 described with words | Icon-first rule + full catalog (IC01–IC05, 11_ICON_CATALOG, ST05) |
| No layout/config export file (D4#30) | K34 |
| Large-keys mode, hardware keyboard, emoji-keyboard/insets recalculation, multi-window (D1,D2,M§15) | K35,K36,K37,K41 |
| iOS-style trackpad anywhere (D3#1) | K39 |
| Compact edit panel, operation history, move/append/prepend (M§2.7) | G24,G25 |
| 5+ simultaneous languages & mixed glide (D3#20) | T36 |
| AI never scans in background (D4#29), hide-AI master switch (D3#25) | T37, AI08 |
| Progressive disclosure levels Basic/Advanced/Custom (M§2.3) | ST04 |
| Command palette (M§2.5) | SP22 |
| Save-to-Library; personal knowledge library (M§3.5, §11.1) | SP19, KL01 |
| Greeting only first time; assistant sizes; AI states Idle/Invoked/Preview/Applied (D2) | SP20,SP21,SP23 |
| Share target / text-selection menu | CL19 |
| Image description/alt-text, audio import, voice→speech, speaker labels (M§6,§14) | AI07,VO07,VO08,VO09 |
| Math beyond calculator (graph, solve, stats, LaTeX) (M§10) | TL19 |
| Work/communication/finance tool lists (M§12,§13) | TL20,TL21,TL22 |
| Spaced repetition (M§9.1) | TL23 |
| Data classification, per-app restrictions, sync key lifecycle (M§19.9,§20) | PR06,PR07,AU04 |
| Skills manifest/builder (M§17) | SK01,SK02 |
| User-study protocol, feature-evaluation suite, risk register, rollout/kill-switch, opt-in metrics, business flags, mandatory docs | PF06–PF11,BZ01,PF09 |
| Anticipated needs: Draft Safe, language-switch suggestion, trainer, Quick tile/shortcuts, widget, dual-script hints, height presets, emoji skin-tone defaults, experience bundles | T38,T39,TL24,TL25,CL20,K38,K40,TL26,TH12 |

## B. Crosswalk — D1 (features list, 12 sections)
| Source item | IDs |
|---|---|
| §1 Layout-aware proximity autocorrect; Change case cycling; Smart backspace; Cursor control (space swipe); Undo/Redo; Number row; One-handed; Split | T01–T03,T20; G01,T34; G05,G06; G08; T20; K03; K11; K12 |
| §2 Multilingual; Contextual autocorrect; Slang & names; Personal dictionary sync; Emoji/sticker prediction; Voice typing w/ punctuation; Handwriting | T04,T36; T05; T06; T32,AU03; T11; VO01; DR02 |
| §3 Swipe; Swipe+proximity; Next-word; Clipboard history w/ pin; Text shortcuts; Quick punctuation | T10; T10; T07; CL01–CL03,CL17; T12; G18,G10 |
| §4 Themes/key size/photo; Haptic control; L/R-handed; Floating; High contrast/Large keys; Dark mode auto | TH01–TH11,K14,K18; FB04; K16; K13; AC02,K35; TH08,TH10 |
| §5 On-device learning; Incognito; No-key-logging indicator; Offline mode | T21; T21; K10; PR01 |
| §6 Translate while typing; Search inside keyboard; Calculator; Calendar insert; Code mode; OTP/password autofill; Emoticon→emoji; Auto-cap control; Fat finger | TR03; SE01; TL01; TL07; L07; TL11; T18; T17; K17 |
| §7 Eye strain; Shake undo; Voice feedback; Key-hold delay; Color-blind themes; TalkBack; Thumb heatmap | TH11; G14; T30; G19; TH10; AC01; T09 |
| §8 App-aware; Contact-aware; Location-aware; Time-aware; Copy from image; Smart date/time | T22,K21; T23; T24; T25; TL08; T26 |
| §9 Meme keyboard; Kaomoji bar; Custom emoji builder; Sound board; Reaction shortcuts; Secret code | SY08; SY09; SY09; SY10; G07,SY10; SY10 |
| §10 Multi-clipboard folders; Cloud clipboard; TTS; Summarize; Tone changer; Grammar on demand; Password generator; QR; Split autocorrect strength | CL07,CL17; CL16; VO05; AI03; AI03; AI03; TL10; TL09; T14 |
| §11 Typing heat; Two-finger swipe; Predictive punctuation; Offline translation memory; Battery saver; Kids mode; Gesture shortcuts | T09; G13; T13; T33; T27; T28; G15 |
| §12 Mistake memory | T08 |
| Proximity spec: layout detection, neighbor maps from physical distance, dictionary + sentence context, non-QWERTY & non-Latin layouts | T01,T03,T04,K22,LG05 + 05§TI |
| Theme prompt (8 points: engine, library, JSON, 10 built-ins, 3-color custom, import/export, settings, reset) | TH01–TH08 |
| Symbol prompt (two entry points, data sources, tabs, search, rendering safety, performance, persistence, deliverables, constraints) | L01,L04,SY01–SY07 + 05§SY |
| Markdown prompt (activation, layout, buffer, preview, insert, drafts, interaction, settings, performance, a11y, deliverables, constraints) | MD01–MD03 + 05§MD |
| "Top 5 make-or-break" (proximity, space cursor, multilingual, clipboard, on-device privacy) | T01,G08,T04,CL01,T21 (Stage gates prioritize) |

## C. Crosswalk — D2 (brand, UI/UX guide, evidence research)
| Source item | IDs |
|---|---|
| Brand concept, palette 75/20/5, Manrope/SF→system, editorial cursor logo, avoid-list, voice, naming caution | 04§1–2, D-26, H-9, H-12 |
| Four AI states Idle/Invoked/Preview/Applied | SP23 |
| 5 keyboard layers; assistant accessory vs extension architectures A/B/C | 03§2 (we are architecture B: IME), SP01 |
| Predictive toolbar prioritizes suggestions; contextual actions in separate menu | T19, TB03, R3 spec |
| Assistant identity bar/message area/input (plus, mic, send), 3 sizes collapsed/expanded/full, greeting once | SP05,SP09,SP20,SP21 |
| Dark tokens, contrast ratios, Liquid Glass sparing, SF Symbols → Material Symbols, type scale, 44pt targets → 48dp | 04§2,§7,§10; IC05; D-27 |
| Motion rules, reduce motion; haptics hierarchy; familiar sound | 04§5–6; FB04,FB05 |
| Accessibility essentials; multilingual layouts; responsive table (small/large/landscape/iPad/split/hardware/emoji/dismissed) | AC01–AC04,K15,K36,K37,K41,LG* |
| Never hard-code position; position relative to keyboard/caret | SP04,SP01 |
| Metrics (WPM, ER, KSPC, completion, accidental taps, abandonment) | T35,PF07,PF10 |
| Evidence: QWERTY preserved; suggestion cost; thumb ergonomics; key size caveat; adaptive hit-testing; haptic study; Human-AI guidelines; ownership/U-shaped assistance | G22,T19,K16–K17,T09,FB04,AI02 |
| Three AI levels Correct/Improve/Generate; Replace/Insert/Copy/Undo/Try again | AI02,AI03 |
| Focus model (Writing vs Ask AI) | SP08 |
| Five adaptive systems (touch, context, personal LM, adaptive AI, sensory) | T09,T14,T07,AI01,FB* |
| Experiments A–E, benchmark criteria | PF07,T35 |
| Research library | 16 references |
| "Two destinations" decision (in-app vs cross-app) | Settled: cross-app IME (B) |

## D. Crosswalk — D3 (30 wishes)
1 spacebar trackpad **G08,K39** · 2 swipe-delete + undo **G05** · 3 desktop shortcuts **G03,G04** · 4 arrow keys **K06,G12** · 5 case cycle **G01** · 6 swipe punctuation **G10** · 7 permanent number row **K03** · 8 remapping/custom layouts **K28** · 9 resizable **K14** · 10 relocatable period **K26** · 11 long-press symbols **K27** · 12 foldable/split/one-hand **K11,K12,K15** · 13 infinite clipboard incl. screenshots **CL01,CL08,CL02** · 14 cross-device clipboard **CL16** · 15 text expander **T12** · 16 password-manager bar **TL11** · 17 calculator/converter in text **TL01,TL02,TL03** · 18 camera OCR **TL08** · 19 context-aware autocorrect **T05,T29** · 20 5+ languages & mixed swipe **T36** · 21 offline voice dictation **VO01,VO03** · 22 never-correct blacklist **T06** · 23 emoji/GIF vibe search **SY08,SY05** · 24 zero telemetry **PR01,PR03** · 25 toggleable AI **AI08** · 26 zero lag **K31** · 27 incognito **T21** · 28 AMOLED/high-contrast **TH10** · 29 backup/sync dictionary **T32,AU03** · 30 no subscriptions/ads **PR05,BZ01**.
## E. Crosswalk — D4 (30 more)
1 swipe secondary symbols **K25** · 2 touch-down **K20** · 3 Colemak/Dvorak/Workman **K22** · 4 3×3 grid **K23** · 5 radial **K24** · 6 auto-select word on copy **G17** · 7 PC modifier row **L05,G23** · 8 Home/End/PgUp/PgDn **L05,G03** · 9 macro keys **TL15** · 10 regex find/replace **TL14** · 11 floating **K13** · 12 per-ms vibration **FB04** · 13 sound volume slider **FB03** · 14 long-press delay **G19** · 15 dead zones **K19** · 16 hide pill **K18** · 17 per-language autocorrect **T15** · 18 letter-by-letter after swipe **G06** · 19 custom speech engine slot **VO03** · 20 live translation **TR03** · 21 standalone "I"/contractions **T16** · 22 chin color **K30** · 23 offline GIF/sticker/kaomoji **SY11** · 24 custom font/keycap **K29** · 25 OCR crop box **TL08** · 26 gesture lock **G16** · 27 quick-swap period **K26** · 28 contextual layouts **K21** · 29 local on-demand AI grammar **T37,AI03** · 30 shareable layout/theme config **K34,TH07**.

## F. Crosswalk — M (master spec, all sections)
| § | Content | IDs |
|---|---|---|
| 0 | Operating contract, first actions, priorities | AGENTS.md, PF09, 06 Stage 0 |
| 1 | Vision, principles | 01§1–2, PR01 |
| 2.1–2.3 | Flow, layers A/B, density, stability, search drawer, progressive disclosure | TB01–TB04,R3 spec,ST04 |
| 2.4 | Context-aware tools by object | SP16 |
| 2.5 | Key behaviors/long-press/haptics/discoverability | G03,G04,G19,G21 |
| 2.6 | Autocorrect modes, Correction Lock, protected names, freeze targets, calibration consent, swipe typing optional, auto-cap/punctuation | T14,T31,T06,T19,T40,T10,T17,T13 |
| 2.7 | Editing/navigation, two histories, Undo model | G24,G25,T20,SP13 |
| 2.8 | Field adaptation, secure mode, compatibility matrix | K09,K10,PF02 |
| 3.1–3.8 | Result window anatomy/states/renderers/actions/book nav/gestures/loading/platform | SP01–SP18,SP19–SP23 |
| 4 | Omni Select | SP16,AI10,AI03 |
| 5 | Translate modes/language behavior/quality/real-time/providers/strategy | TR01–TR04,LG08,P11-05 |
| 6 | Voice | VO01–VO09 |
| 7 | Clipboard & Vault (all 9 subsections) | CL01–CL20 |
| 8 | DOCX/exports | CL18 |
| 9 | Dictionary/writing/style | TL04,AI03,AI04,TL23 |
| 10 | Math | TL01,TL02,TL03,TL19 |
| 11 | Search/knowledge library | SE01–SE03,KL01 |
| 12 | Notes/tasks/comm/work/templates | TL12,TL13,TL20,TL21 |
| 13 | Finance/time/travel | TL05,TL06,TL17,TL22 |
| 14 | Screen lens/OCR/image gen/drawing/music/audio | P11-03,P11-06,TL08,AI07,DR01–DR04,P11-04,VO06,VO07 |
| 15 | Accessibility | AC01–AC04,K15,G20,G21,IC04 |
| 16 | Personalization/appearance | TH*,FB*,K14,K16,ST03,ST06 |
| 17 | Skills | AI06,SK01,SK02,P11-01 |
| 18 | Teams/enterprise | P11-02 |
| 19 | Architecture, object model, actions, routing, DB, backend, sync, repo, iOS shells (deferred) | 03, AU03,AU04,P11-07 |
| 20 | Privacy/security/trust UI | PR01–PR07 |
| 21 | Performance targets, Keyboard Lab, feature evaluation | K31,T35,PF01,PF06 |
| 22 | Acceptance tests | 15, 07 |
| 23 | Roadmap phases | 06 stages (Phase0→S1–S4, Phase1→S5, Phase2→S5/S6/S8, Phase3→S5–S8, Phase4→S8, Phase5→Stage 11) |
| 24 | Business model | BZ01,H-17 |
| 25 | Risks | PF08, 16 |
| 26 | Traceability checklist (all 14 groups) | Registry covers each; see mapping below |
| 27 | References | 16 |
| 29 | Onboarding, switching, discovery, alive-not-annoying | ON01,ON02,ON04,SP20 |
| 30 | Differentiators, 8 signature workflows | 07 §2 (E2E), 14 §3 |
| 31 | Feedback & governance, metrics | ON03,PF10 |
| 32 | Model/pack management | PF03,PF11,LG07 |
| 33 | Data contracts | 03§7 + §12 below |
| 34 | Report format | AGENTS §5 |
**M§26 checklist groups:** Keyboard core→K*,G*,T*,L*; Result Window→SP*; Editing & selection→SP16,AI*,G24,G25; Translation→TR*,LG*; Voice→VO*; Clipboard/Vault→CL*; DOCX→CL18; Dictionary/writing→TL04,AI03,AI04,TL23; Math/research/daily→TL*,SE*,KL01; Media/extensibility→TL08,DR*,AI07,SK*,P11-*; Non-functional→PR*,AC*,PF*.

## G. Owner brief (U) clause check
Tagline suggestion ✔ README · Android-only ✔ · agent-agnostic guide ✔ · unify without losing features ✔ (this audit) · HIG + 10+ sounds + sliding haptics ✔ FB01–FB05,D-27 · auth Google/Microsoft/Apple ✔ AU01 · rows 1–9 definitions ✔ K01–K06 · toolbar icons list ✔ TB01,IC01 · collapsible R1–R3 ✔ K02 · shift chords + more suggested ✔ G02,G03 · delete & enter suggestions ✔ G05,G07 · toolbar ≤9 + swipe ✔ TB02 · S-Panel display of active modes ✔ SP15 · transparency/size/auto-size ✔ SP03,SP04 · prompt bar collapse/3 lines ✔ SP05,SP06 · settings live preview ✔ ST01 · caps=hold-shift ✔ G01 · same color scheme ✔ SP02 · 123 → punctuation + tools row ✔ L01–L03 · long-press power function first ✔ G04 · automatic punctuation ✔ T13 · clipboard retention/pins/title/search/metadata/DOCX/structure ✔ CL01–CL06,CL18 · glance widgets ✔ GL01 · dialer ✔ DL01 · 200+ themes, 30 sounds ✔ TH04,FB01 · human-intervention flags ✔ 08 · onboarding ✔ ON01 · 21 languages ✔ LG01 · color wheel + per-key ✔ TH05,TH06 · drawing panel ✔ DR01 · shortcut documentation in settings ✔ ST02 · no web search (instruction to the author) ✔.
v1.1: icons instead of text ✔ IC01–IC05 · more comprehensive ✔ docs 10–16, verify script.

## H. Data contracts (M§33) → implemented in 03§7 + these fields
Discussion{id,title,created/updated/lastOpened,isFreshDraft,isPinned,isArchived,contextPolicy=isolated,draftInput,attachmentRefs,activeResultId,scroll,windowState,languagePair,privacyMode,provenance}; Event{id,discussionId,role,contentObjectId|payload,createdAt,operationId,source,privacyLabel,status,providerModelVersion}; ActionRequest{actionId@version,inputRefs,instruction,contextScope,permissions,network,local,idempotencyKey,cancelToken,timeout,reversibility,outputs,errorClass}; Transaction{operationId,hostSessionId?,before,after,selBefore/After,type,source,createdAt,undo/redoState,protectedSpans,commitStatus}; Clip{+keyedFingerprint,titleMethod,captureMethod,exportStatus}; SkillExecution{id,skillId@version,signature,inputs,grantedCaps,stepStates,resources,outputs,error,undoSteps}.

## I. v1.2 additions traced
Master-spec scan (1,133 bullets, programmatic keyword check) → gaps: SP24 (chart/table/diagram renderer), TR05 (edit-source→regenerate-target), VO10 (playback↔transcript sync), CL21 (expiration policy shown), TL17/TL19 amendments. Doc 17 merges: XT01–XT09, XI01–XI04, XL01–XL06, XW01–XW02, XA01–XA05, XS01–XS03, XU01–XU03, XD01. Owner toolbar v1.2: TB01–TB05, D-37, D-38.

## J. v1.3 — Authentication detail
Owner brief "authentication with Google, Microsoft and Apple" → AU01–AU13 (docs/21). Change-management request → docs/22.

## K. v1.4 — Algorithms, schemas, error handling, edge cases ("go deeper everywhere")
Owner request "go deeper everywhere": AL01–AL15 (doc 23, pseudocode-level algorithms for every nondeterministic/ambiguous feature), DS01–DS04 (doc 24, exact Room/DataStore/JSON schemas + migration policy), ER01–ER05 (doc 25, full error taxonomy + degradation ladder), plus edge-case appendices added directly to docs 12§9 and 05§Z (gesture races, cross-module conflicts) so no behavior is left to agent improvisation.

## L. v1.5 — The Workshop (600-feature expansion)
Owner request "I want a total of 600 features... an entire workshop into a single spot." All 209 new features (full descriptions + rationale in `26_WORKSHOP_SYSTEM.md`): WS* WR* MF* LB* DW* CS* HB* FM* BC* TV* SC* AB* SM* ED* AM* HI* AN* DY* — every ID appears in doc 26's station tables with a one-line description; the Station architecture itself (WS01–WS07) is the scaling mechanism. Editorial changes made under the owner's "you are the real designer" authorization: SY10 (Secret Code, Sound Board) moved from the default toolbar catalog into the opt-in Delight Station (D-40); no gamification beyond private streaks was added (D-42); a short list of deliberately-excluded categories (mini-games, social feed, crypto trading, medical/legal-advice tools, autonomous auto-posting) is recorded in 26§5, mirroring the 17§12 exclusion pattern.

## M. v1.6 — S-Panel AI chat, research & image results
Owner question "can the AI do research like a regular chatbot, and show images for things like food or places?" → AI11-AI17, IR01-IR10 (full spec in docs/27_SPANEL_AI_CHAT_AND_IMAGES.md), answering both the open-ended-chatbot question and the image-illustration question, with an explicit honesty rule (IR09) against generating fake photos for factual queries.
