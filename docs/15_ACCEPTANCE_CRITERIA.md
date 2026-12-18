# 15 — ACCEPTANCE CRITERIA (Given/When/Then, concise). A registry row is `tested` only when its criteria pass (automated where possible).
## Frame & rows (K01–K10, K30, K36, K37, K41, SP01, IC01–IC05)
- K01: Balanced renders exactly R1/R4/R5/R6/R7/R8 in portrait and landscape, including 360×800, 411×914, and 600×960 tablet; optional R2/R3/R9 remain revealable. Each visible row height stays within ±2dp of scaled tokens.
- K03: Balanced always retains R4 with `1 2 3 4 5 6 7 8 9 0`; all ten keys have equal width and centered digits, and their centers match the ten R5 QWERTY columns. Long-press alternatives remain available.
- K04/K05: R5–R7 use one responsive pitch grid; S/Z, D/X, F/C, G/V, H/B, J/N, and K/M centers coincide. R8 order is Symbol Library | Comma | Emoji | Space | Sparkle/AI | Period | Enter; Space remains centered and 8–10% wider than its prior measured width, with equal outer groups.
- UI01: Paper keycaps are rounded rectangles with shared theme radius capped at 14–18% of key height and half key width; typography and warm beige/ivory/charcoal/coral surfaces remain consistent.
- K02: collapse R1 then R3 → persists after process death and per orientation; keys never jump horizontally.
- K03/K04: layout switch QWERTY→AZERTY changes R5–R7 legends only; R4 stays.
- K06: R9 has exactly two touch targets (far left/right); taps in the center do nothing.
- K07: Back closes popup → Hub/mode → S-Panel overlay → keyboard, in that order.
- K09/K10: email field shows `@` accessible; password field → lock chip, no suggestions/learning/clipboard capture/AI.
- K30/K36/K37/K41: nav-bar color matches theme; hardware keyboard attached hides keys; rotation/split-screen/emoji-IME switch restores state with no lost text.
- SP01: S-Panel visible/expanded → host layout not resized; tapping host above panel works.
- IC01–IC05: screenshot test finds no word labels in R1/R2/Tools Strip; long-press label ≤500ms; TalkBack announces action+state.
## Gestures (G01–G25, L01–L07)
- G01/G02: Shift down 100ms + `a` → "A" (capital); Shift hold 300ms (keycaps morph) + `a` → select-all; hold 600ms and release without chord → caps lock on.
- G03: each of 26 PFM actions executes in EditText, WebView, Compose TextField, Termux (Ctrl events), and a rich editor; unsupported → graceful toast, no crash.
- G04: long-press `a` → first item is Select-all, then symbols, then accents; glide + release selects; outside cancels.
- G05: glide-delete left across 3 words highlights 3 words; release deletes; Undo chip restores exact text; slide back to origin cancels.
- G06: autocorrect then Backspace → original word restored and not corrected again (Correction Lock).
- G07: Enter in WhatsApp-like field: tap = IME action; long-press menu offers New line; swipe up inserts `\n` on release. Extended (CR-0003): key mark follows the action (`docs/11` §4 set); multiline always inserts `\n` even with an action set; `IME_FLAG_NO_ENTER_ACTION` forces `\n`; NONE/UNSPECIFIED sends `KEYCODE_ENTER`; menu shows only context-valid actions; Shift one-shot/caps + Enter = newline; Command mode + Enter = normal Enter after clean exit; swipe down hides the keyboard on release; `ACTION_CANCEL` after crossing threshold performs no Enter swipe action; no double-fire on any path.
- G08: Space drag 20dp → cursor moves; Space hold 400ms stationary → Smart Menu; both never fire together (touch-script).
- G09/G10: Period hold → 2×4 popup; glide to `?` + release inserts; Period→Space swipe inserts ". " and arms capital.
- G11: Comma hold shows 10 most recent emojis in recency order (2×5).
- G12/G13/G14/G15: arrows repeat then word-wise; Shift-held extends selection; two-finger swipe selects; shake undoes last transaction; drawing "C" copies.
- G16/G17/G18/G19/G20/G21/G22/G23: disabling a gesture removes it everywhere and docs; copy with no selection copies the word; double-space→period; delay sliders change thresholds live; sticky/slow/bounce keys function; every gesture has a button route; every Arbiter pair test green; Ctrl latch + `c` sends a real Ctrl+C key event. G22 specifically: movement beyond 8dp cancels pending key/IME-picker holds and disqualifies the original tap; later time cannot flip a swipe into a hold; stationary holds work; an opened popup, Enter menu, or IME picker owns the pointer sequence and blocks existing and later secondary taps; `ACTION_CANCEL` and view detach clear all scheduled gesture callbacks without an action; Enter's 48dp swipe remains independent; two simultaneous key pointers resolve independently even if the secondary pointer lifts first; Shift command mode exits and uses the configured Enter action once, while one-shot/caps Enter inserts a newline and consumes only one-shot.
- G24/G25: Edit panel works; move/append/prepend/restore ops are undoable.
- L01–L07: 123 shows ≤20 symbols + Tools Strip (R2) icons; Hub unaffected; dev row keys emit correct key events; code mode disables autocorrect.
## Text intelligence (T01–T40)
- T01–T03: regression set `skt→sky, gello→hello, vome→come, doy→dog, aqesome→awesome, jappy→happy, gome→home, sckool→school, teh→the` passes at ≥ 95% on synthetic noise; AZERTY `qvec→avec, sqlut→salut, aebra→zebra`; applying the QWERTY neighbor table on AZERTY fails the negative test.
- T04/T36: "Je vais at the market" with EN+FR enabled → no wrong flag; 5 languages enabled keeps latency budget.
- T05: "Can you tru again?" → `try` (context) while "It is tru" stays unless confidence high.
- T06–T08: word typed twice is learned; blacklist word never suggested; mistake memory speeds repeat fix (measure ≤ half latency).
- T09/T40: heatmap shifts hit probability only after consent; visible keys unchanged.
- T10: glide "hello" resolves top-3 with sloppy path ±0.5 key; non-glide fallback present.
- T13: punctuation chips appear after question-like sentence; auto-insert off by default.
- T14–T19: mode changes alter false-correction rate monotonically; rejected suggestion not re-offered; suggestion targets don't move during a touch.
- T20–T21: undo autocorrect; incognito stops learning (assert DB unchanged).
- T22–T26: banking app profile disables learning; hint-text heuristic only with contacts permission; "tomorrow 3pm" chip creates calendar intent.
- T27–T35, T37–T39: saver mode disables haptics/animation; kids mode filters; Lab produces WPM/ER/KSPC report; background-scan test proves no AI call without tap; Draft Safe never stores secure fields.
## S-Panel & modules (SP02–SP23, TB01–TB06, AI01–AI10, TR01–TR04, SE01–SE03, TL01–TL26, KL01)
- SP02/SP03: switching themes recolors keyboard and S-Panel in one frame; alpha 20% still yields ≥4.5:1 text via scrim.
- SP04: landscape/split-screen shrinks panel; caret never covered (when CursorAnchorInfo available).
- SP05/SP06: prompt bar collapses to ~48dp rounded square after idle; tapping or typing expands; shows 3 lines (setting changes to 5 and live preview updates); ＋ left, mic+send right.
- SP07/SP15: Send in Translate mode translates; header chip reads `EN→FR`; calculator on shows calc chip.
- SP08: switching typing target preserves both drafts; only one target active with visible indicator.
- SP09–SP12/SP18: handle drag resizes; content scroll doesn't resize; page swipe L/R works with arrow buttons; one blank page max; reduced-motion = cross-fade; no blank states.
- SP16/AI10: select sentence → 3 actions + custom instruction → diff with protected spans → Replace → Undo restores exact text.
- SP19–SP23: Save-to-Library works; greeting once; palette finds "french"→translate+layout+dictionary; AI states visible.
- TB01–TB06: default exactly 7 icons (Menu | Clipboard | Translate | AI | Calculator | Search | Mic) with equal slot centers at 360/411/600dp widths; Menu far-left, Clipboard second, Mic far-right; icons use one Material Symbols Rounded family at 24–26dp optical size and equal bounds; the mic chip/glyph are modestly larger than before; 5/9 modes keep AI centered; extra tools on swipe pages while Menu, Clipboard, and Mic stay fixed; drag-reorder into flexible slots; pinned anchors never move; Menu sheet search is semantic; long-press AI shows quick-switch chips. The calculator mark is `calculate`; AI has no permanent colored badge. The `emoji_symbols` mark replaces the hash-only symbol mark; the complete Symbols and Characters library remains tracked by SY01 and is blocked by H-14 pending source/license review. Enter is coral, 1.9 units wide, with its contextual return/action mark.
- XT01–XT09/XI01–XI04/XL01–XL06/XW01–XW02: each opens as an S-Panel module or action with preview + undo; offline unless stated; golden tests for numbers↔words (EN/FR), typography rules (fr/de/es/ar/hi), transliteration samples, calendar conversions (known date pairs), tone-check never blocks send, identity vault biometric-gated and field-type aware, USSD code dials via dialer with `#` preserved.
- XA01–XA05/XS01–XS03/XU01–XU03/XD01: AAC speaks typed text offline; tremor assist ignores accidental touches in test script; voice edit commands operate on last sentence; sensitive guard flags test card numbers before send; auto-collapse hides R1/R2 during fast typing and restores on pause; quick-settings flyout changes live preview; Drive/OneDrive backup restores on a clean install.
- SP24/TR05/VO10/CL21: chart/table renders; editing source regenerates target; transcript word-tap seeks audio; clip shows expiry policy + timestamp.
- AI01/AI08/AI09: Offline mode → AI uses on-device only or is disabled with reason; Hide-AI removes all AI UI; consent screen lists provider + data.
- TR01–TR04: stale response never overwrites newer text; source/target buffers separate; no auto-send; fr-CA vs fr-FR variant selectable.
- SE01–SE03: first external query shows notice; private session leaves no history.
- TL01–TL04: `250+350`→600 chip; `50 usd to eur` with timestamp; dictionary offline entry; deterministic results equal reference values (golden file).
- CR-0006/TL01/MF01/AL08: matrices/vectors parse and round-trip; determinant/inverse/transpose/dot/cross/norm and matrix/vector arithmetic match goldens; derivation/integration/summation/product/root solvers and linsolve return reference values with caret-safe errors; vector statistics and linear regression/correlation match reference values; percentage change, finance functions, and dimensional conversion match the calculator contract; precision and rounding settings update display live; all 12 drawer pages remain reachable without overlapping tabs.
- TL05–TL26: each tool opens in S-Panel, has empty/loading/error states and Insert/Copy/Save.
- KL01: library items keep provenance label (local/imported/generated).
## Clipboard (CL01–CL20)
- CL01/CL02: 250 clips stored (unpinned cap); reboot device → pins and history present; expiry honors absolute time; moving clock back doesn't delete early.
- CL03/CL04: pin search finds by title/body; offline title heuristic immediate; online title queued and applied without altering body.
- CL05: ⋮ menu top-right shows: metadata, copy/export DOCX, delete, re-copy, chars, words, + listed actions.
- CL06: copy heading+bullets in Docs → paste into Gmail keeps structure; into plain field pastes text; Markdown profile pastes `# …`/`- …`.
- CL09: `EXTRA_IS_SENSITIVE` clip, secure-field copy, OTP not stored by default.
- CL18: DOCX opens in LibreOffice (Word verified by human); RTL + table + link golden tests pass.
- CL19: Chrome text selection → menu shows Sanskript entries; share image/text saves a clip.
## Hub / Markdown / Drawing (SY01–SY11, MD01–MD03, DR01–DR04, TL26)
- SY: all emoji base-only grid; long-press shows skin tones; search "integral"→∫; "happy" finds emoji+kaomoji; Recent cap 50; Kaomoji "show all" toggle; pipeline reruns from scratch; index prebuilt.
- MD: `<script>` and `javascript:` neutralized; Insert sends exact buffer; draft survives exit; Hub inserts into buffer.
- DR: handwriting "hello" → text; sketch exports PNG; undo/redo/clear; local-only.
## Customization (TH, FB, ST)
- TH04: 228 themes load; contrast test 100%; instant apply; 3-color custom meets contrast or warns; per-key override persists; JSON import rejects invalid schema.
- FB01–FB05: 30 packs × 5 classes + 18 events present, ≤120ms each, latency p95 < 40ms from touch; volume independent of system; haptic level/ms sliders alter pattern (instrumented amplitude test) with fallback.
- ST01–ST06: each setting in 13 changes the live preview; reset works; shortcut docs auto-complete vs ActionRegistry (test fails on any undocumented action).
## World (LG, AU, PR, AC, ON, PF)
- LG: per language checklist (layout, glyphs, RTL, accents, dictionary hit-rate, spoken punctuation, UI strings).
- AU01–AU04: three providers sign in on device; sync round-trip two devices; account deletion removes server data; revoked device stops syncing.
- PR01–PR07: Offline mode → zero outbound (verified by network inspector); ledger lists calls without content; panic wipe clears all stores; per-app restriction honored.
- AC01–AC04: TalkBack types a sentence end-to-end; Switch Access reaches all rows; large-key mode ≥ 56dp keys.
- ON01–ON04/CL20/TL24/TL25: onboarding resumable; typing within 90s; trainer scores; tile toggles incognito.
- PF01–PF11/BZ01: budgets met; compat matrix filled; rollout flags work; no paywall on typing.

## Production UI (UI01–UI10)
- UI01: overlay measurement test: stack heights equal 18§2 totals ±4dp for all four presets; Paper key width 36.0dp ±0.5 @411, 30.9 ±0.5 @360; number/QWERTY centers align; each S/D/F/G/H/J/K home key center equals the corresponding Z/X/C/V/B/N/M bottom key center; R9 center stays non-interactive when shown.
- UI02/UI03: each module has screenshot tests for empty, loading, success, error, offline, permission-needed; popup geometry never clips at screen edges (tested at 4 anchor positions); Row Switcher toggles persist.
- UI04–UI06: every screen in 19§3 exists, passes states checklist (19§4: 13 states), supports 200% font + RTL + tablet two-pane; deep links open correct screens; predictive back works.
- UI07: adaptive/monochrome icon renders; QS tile toggles incognito; widget copies a pin; share-target saves a clip; rationale sheets precede every runtime permission.
- UI08–UI10: golden matrix complete & approved; "no prototype smell" checklist all-false (20§3); rating prompt rules enforced; store assets approved by owner (H-12,H-16).

## Authentication (AU01–AU13)
- AU01/AU05: with `FakeIdentityService`, all states render (signed-out, signing-in, signed-in, each error); real providers verified on device when credentials exist; feature flag hides a provider live.
- AU02/AU13: Delete account → export offer → re-auth → server data wiped → Apple token revoked (if linked) → local session cleared; works for each provider; offline deletion is queued with clear messaging; public deletion page URL reachable.
- AU03/AU04: sync round-trip across two devices; revoked device stops syncing; passphrase-wrapped key recovery works; no E2EE claim in UI unless server can't decrypt.
- AU06: collision flow links Microsoft→Google account without data loss; unlink last provider is blocked; unlink requires recent re-auth.
- AU07: Apple first-login name is captured and persisted; private-relay email displays as "Private email"; email is never used as the identity key.
- AU08: Drive/OneDrive connect is a separate consent after sign-in; disconnect works; backups are encrypted before upload.
- AU09: backend rejects expired/forged/wrong-audience tokens (test vectors); logs contain no tokens or PII.
- AU10: sensitive actions force re-authentication.
- AU11: on a non-GMS device unavailable providers are hidden/explained and the app remains fully usable.
- AU12: auth tests run in CI against the emulator/fake; scrubber test proves no tokens in logs/crash reports; no WebView used for OAuth.

## Algorithms, schemas, errors (AL01–AL15, DS01–DS04, ER01–ER05)
- AL01–AL03: decoder regression suite (23§4 table, 15 fixtures incl. the AZERTY negative test) passes at 100% in CI on every build; identical input+state → identical output (determinism test, 50 runs).
- AL04–AL08: punctuation chip threshold changes live with the setting; Mistake Memory keyed by hash (inspect DB, confirm no raw mistyped string stored verbatim as the key); Correction Lock does not re-apply within one session (scripted test); suggestion row never changes while `ACTION_DOWN` is active (frame-by-frame test); calculator golden file (50 expressions) matches exactly.
- AL09–AL15: currency result shows staleness badge when cache > 1h old (configurable); sanitizer fuzz corpus (≥100 XSS vectors) 100% neutralized with visible text preserved (diff test); undo restores exact prior text+selection (byte-for-byte); entity chip opens correct action per type; theme generator either converges within 10 iterations or the theme is excluded (assert excluded themes = 0 in the shipped catalog); compass unregisters its sensor listener when Glance/S-Panel is hidden (battery test).
- DS01–DS04: schema diff tool confirms Room/DataStore/JSON match doc 24 exactly; a migration test loads a v(n-1) fixture of each entity and asserts a correct v(n) result with no data loss; destructive migration is absent from build config for the five protected tables.
- ER01–ER05: a fault-injection test suite forces each of the 20 cause codes and asserts the correct message, recovery action, and a content-free log entry; `NoContentInLogs` lint fails on a seeded violation; a network-call test proves typing latency is unaffected while a provider call is in flight or failing.

## The Workshop (WS*, and all 18 Stations: WR MF LB DW CS HB FM BC TV SC AB SM ED AM HI AN DY)
- WS01–WS07: disabling a Station hides every one of its tools from the toolbar catalog, Menu sheet, Tools Strip and search within one frame, while existing data from that Station's tools remains intact and reappears unchanged if the Station is re-enabled; the "What's in this Station" preview lists every tool + permission before the toggle is switched on; My Bench holds up to 12 cross-Station tools and survives Station toggling (a Benched tool from a disabled Station shows a "Station off" badge rather than disappearing silently); onboarding's Station-profile step pre-enables exactly the Stations listed for the chosen profile and no others.
- **Per-feature policy** (applies to every one of the 209 rows, same bar as every other module in this pack — not restated 209 times): local-first/offline unless the feature's own description says otherwise; any action that edits host text goes through the Transaction model (23§12) with preview + exact undo; every control is icon-first with a label bubble and TalkBack description (11§1); every module implements the five states in 18§12 (empty/loading/success/error/offline); nothing auto-sends without an explicit tap (AM12 states this as a hard rule for the whole Automation Station); nothing in the Health & Family & Kids rows (HB*, FM*) makes a diagnostic or medical claim — copy review confirms this at Stage 9.
- A sampling audit at Stage 10 implements full Given/When/Then tests for at least 2 features per Station (36+ scripted tests) chosen by the QA agent across easy/medium/hard complexity, plus the full WS01–WS07 suite; any Station failing its sample is not shipped enabled-by-default (if it was meant to be) until fixed.
