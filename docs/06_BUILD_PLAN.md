# 06 — BUILD PLAN (build it like a house: foundation first, furniture last)
Rule: never start a stage before the previous exit gate is green. Each stage ends with the AGENTS.md report. The **Double-Check Protocol** (AGENTS §3.4) runs after every feature and again at every gate.

## Stage 0 — Site survey (no code)
Read AGENTS, all docs, all `sources/`. Inspect repo/env (JDK, SDK, emulators). Create: `docs/PLATFORM_LIMITATIONS.md`, `docs/PRIVACY_DATA_MAP.md`, `docs/LICENSES.md`, `docs/DECISIONS/` (ADRs), `HUMAN_BLOCKERS.md`, working copy of the registry with Status column. Verify current SDK/Play/API facts from official docs (targetSdk requirement, 16KB page size, Credential Manager, ML Kit APIs, inline suggestions). Seed `HUMAN_BLOCKERS.md` from `08_HUMAN_ACTIONS.md`.
**Gate:** registry imported (600 rows; `python3 tools/verify_pack.py` passes); schemas in docs/24 match the initial Room/DataStore scaffolding, toolchain builds an empty app, blockers list seeded.

## Stage 1 — Foundation
Gradle multi-module skeleton + version catalog; CI (lint/ktlint/detekt/tests/SBOM); custom lint rules (no hard-coded colors/dp, no text logging); `:theme` tokens + ThemeEngine core + schema validator (TH01); `:actions` ActionRegistry skeleton; `:data` (Room/DataStore/crypto); `:network` **NetworkGate + PrivacyLedger** (PR01, PR03); model/language-pack registry (PF03); telemetry scrubber; design tokens (04); Keyboard Lab skeleton.
Also: icon manifest + lint (IC03), risk register (PF08), mandatory docs (PF09 at Stage 0).
**Gate:** CI green on clean checkout; a unit test proves NetworkGate blocks egress in Offline mode and logs ledger entries without payload; lint rules fail on a seeded violation.

## Stage 2 — Frame (structure)
*UI source of truth: `18_UI_SPEC_KEYBOARD_AND_SPANEL.md`; build to its geometry (UI01).*
**Spike first (SP01):** IME window technique (arch §2) proven on emulators + devices. Then: `InputMethodService`, manifest/subtypes/`supportsInlineSuggestions`, settings activity, `InputTarget` abstraction, `KeyboardView` rendering the **9 rows** (K01–K06) from layout JSON (QWERTY first), basic commit text, backspace/enter/space/shift, field-type adaptation basics, IME switch, Back hierarchy (K07), nav-bar color/edge-to-edge (K30), default theme applied, S-Panel shell + overlay region.
Also: icon-first rows with 24dp glyphs/48dp targets (IC01,IC05).
Also: auto-pair (XT08), adaptive row auto-collapse (XU01), tremor/sunlight/walking modes groundwork (XA02,XA04,XA05).
**Gate:** installs, selectable, types into Chrome/Notes/WhatsApp/Termux; rows render at 3 phone sizes + tablet; host not resized by S-Panel; zero lost chars in a 10k-char soak test; frame budget met.

## Stage 3 — Engines (plumbing & wiring)
*Implement decoder/glide/punctuation/mistake-memory/correction-lock/suggestion-freeze exactly to `23_ALGORITHMS.md §1–8`; run the full regression fixture table (23§4) in CI from this stage onward.*
Layout geometry + proximity model (T01); dictionary/trie + LM (EN first); decoder + autocorrect + correction lock (T02–T06, T14–T19, T31); suggestion row logic (T19); learning stores (T06,T08,T09,T21); punctuation model (T13); glide decoder (T10); more layouts AZERTY/QWERTZ/Dvorak/Colemak/Workman (K22) with layout-awareness tests; secure-field restricted mode (K10); Keyboard Lab metrics (T35); performance pass (K31).
Also: touch-calibration consent (T40).
**Gate:** regression suite from 05 §TI items 4–5 passes; AZERTY-with-QWERTY-table negative test passes; latency budgets met on low-end device; Lab report committed.

## Stage 4 — Interaction (walls & doors)
Gesture Arbiter + touch-script DSL (G22); Shift/Command mode (G01–G03); long-press popups with PFM-first ordering (G04); Delete (G05–G06); Enter (G07); Space/trackpad/Smart Menu (G08); Period/Comma popups (G09–G11); arrows (G12); row collapse (K02); 123 layer + Tools Strip + Developer row + R2 pages (L01–L07); one-handed/split/floating/handedness/landscape/fat-finger/dead-zones (K11–K20, K25); undo/redo transactions (T20, T34); two-finger, shake, Ctrl latch (G13,G14,G23); TalkBack node provider (AC01); visible alternatives for every gesture (G21).
Also: hardware keyboard, insets/rotation/IME switch, multi-window (K36,K37,K41,K39); label bubbles + a11y descriptions + non-color states (IC02,IC04); Label mode (ST05).
**Gate:** every Arbiter pair has a passing touch-script test; TalkBack can type a sentence; all registry G/L rows `tested`.

## Stage 5 — S-Panel & core modules (the rooms)
*Build every module to 18§10–12 incl. all states (UI02, UI03).*
S-Panel full: states, handle, prompt bar (collapse/expand/3 lines), routing, focus model, transparency/blur/contrast guard, size + auto-correction + caret-awareness, discussion book, renderers, header chips, privacy chip (SP01–SP18). Toolbar R1 + More + customization runtime (TB). Clipboard/Vault complete (CL01–CL18 except sync). Modules: AI router + writing tools + Omni-Select (AI01–AI03, AI05), Translate (TR), Search (SE), Calculator/Units/Currency/Dictionary (TL01–TL04), Snippets (T12/TL13), regex find/replace (TL14), smart date insert (T26).
Also: Edit panel & move/append/prepend (G24,G25); Save-to-Library, greeting, size tokens, command palette, AI states (SP19–SP23); share target + text-selection menu (CL19); hide-AI, provider consent, protected-span warnings, background-scan guard (AI08–AI10,T37); regional variants (TR04).
Also: Menu sheet + 5-icon toolbar (TB01–TB05), chart/table renderer (SP24), source→target regeneration (TR05), clip expiry badge (CL21), Smart Paste, cleanup toolkit, case converter, selection sum/counter, entity one-tap actions, tone check, auto-clear (XT01–XT03,XT05,XT06,XT09,XW01,XS03).
**Gate:** all 8 signature workflows (master §30.2) from master §30.2 (language bridge, select-and-transform, research collector (clipboard→DOCX), snippet, discussion book) pass scripted E2E; clipboard retention survives reboot test; DOCX opens in LibreOffice (+Word by human).

## Stage 6 — Hubs & creative (specialty rooms)
Symbol Hub + data pipeline (SY01–SY11), Markdown (MD01–MD03), Drawing (DR01–DR04, G15), Voice (VO01–VO05), OCR/QR/password/OTP/autofill (TL08–TL11), Glance widgets + ticker (GL01,TB05), Dialer (DL01), time/calendar tools (TL06–TL07), alt input modes (K23–K24), Emoji/GIF/sticker/meme/sound board/secret code (SY08–SY10), emoji glyph checks (K33).
Also: skin-tone defaults (TL26).
Also: location insert, USSD shortcuts, QR generator, IPA/sub-superscript palettes, voice editing commands (XI02,XI03,XI04,XL04,XL05,XA03).
**Gate:** all hub/markdown/drawing/voice acceptance tests pass; XSS vectors neutralized; pipelines reproducible from scratch.

## Stage 7 — Customization (finishing)
*Build the Station toggle system (WS01,WS02,WS04,WS05,WS07) here, alongside theme/sound/haptic customization — Stations are a customization-layer concept.*
*App UI per `19_UI_SPEC_COMPANION_APP.md`: component library (UI05) and customization screens first (UI04 part).*
Theme Studio + generator + **228 themes** validated (TH01–TH11); sound packs ×30 + 18 events (FB01–FB05); haptics system; Settings app complete with searchable sections, **pinned live preview**, per-section reset, backup/restore, **generated Shortcuts Documentation** (ST01–ST03); toolbar/R2 customization UI (TB02); size/height sliders (K14); key remap/layout editor/long-press editor/fonts (K26–K29); battery saver/kids/eye-strain/simplified/high-contrast (T27,T28,TH11,AC02,AC04); macros (TL15); voice feedback (T30); K32 text scaling.
Also: layout/config export-import (K34), large-keys (K35), height presets (K40), UX level (ST04), experience bundles (TH12).
Also: quick-settings flyout (XU03).
**Gate:** `ThemeContrastTest` 100% pass; every setting changes the live preview; docs screen auto-matches ActionRegistry (test fails if a registered action is undocumented).

## Stage 8 — World (utilities for everyone)
*Build the bulk of the 18 Stations' tools here (most WR/MF/LB/DW/HB/FM/BC/TV/SC/SM/ED/AM/HI/AN rows default to this stage per doc 26) — implement them module-by-module behind their Station flag, exactly like any other feature (22§4 ADD procedure), not as a special bulk exception.*
*Authentication: implement exactly per `21_AUTH_SPEC.md` (AU01–AU13); FakeIdentityService first, Firebase wiring after human setup.*
21 languages + Pidgin + pack system, RTL, CJK/Hangul/Telex/Indic engines, UI localization (LG01–LG08); accounts (Google/Microsoft/Apple) + deletion + sync + cloud clipboard (AU01–AU03, CL16); privacy dashboard/panic wipe/biometric vault (PR02,PR04); per-app profiles, context-aware (K21,T22–T24); personal dictionary import/export (T32); translation memory (T33); style profile (AI04); Skills builder (AI06); notes/tasks, finance, travel, learning, link tools (TL05,TL12,TL16–TL18); voice notes (VO06); Voice/Switch Access (AC03).
Also: knowledge library (KL01), image description/alt-text (AI07), audio import/voice translation/speaker labels (VO07–VO09), math suite (TL19), work/communication/finance tools (TL20–TL23), Skills manifest+builder (SK01,SK02), data classification & per-app restrictions (PR06,PR07,ST06), sync key lifecycle (AU04), 5+ language mixing (T36), Draft Safe (T38), language-switch suggestion (T39), dual-script hints (K38).
Also: numbers↔words, locale typography, identity vault, transliteration, homophones, interpreter mode, calendar conversions, template packs, AAC, sensitive guard, privacy report, Drive/OneDrive backup, playback↔transcript sync (XT04,XT07,XI01,XL01,XL02,XL03,XL06,XW02,XA01,XS01,XS02,XD01,VO10).
**Gate:** per-language checklist (layout, glyph rendering, RTL, accents, dictionary, LM, spoken punct, UI strings, emoji keywords) complete; native QA queued/blocked in HUMAN_BLOCKERS and languages labeled Beta until cleared; sync round-trip test across two devices; account deletion verified.

## Stage 9 — Onboarding & polish (furnishing)
*Add the Station-profile onboarding step (WS03), the Workshop screen in the companion app (19§3.19), and the Analytics Station (AN*) here.*
*Remaining app screens, tablet two-pane, system surfaces, production polish (UI04,UI06,UI07,UI10 per docs 19–20).*
Onboarding with interactive tutorial (ON01), hints/tips/what's-new (ON02), feedback system (ON03), empty/error states, motion polish, icon/brand assets, copywriting, accessibility pass (Accessibility Scanner + TalkBack scripts), micro-interactions within motion rules.
Also: switching guide + dictionary import (ON04), trainer (TL24), Quick tile + shortcuts (TL25), pins widget (CL20), opt-in usability metrics (PF10).
Also: gesture coach (XU02).
**Gate:** first-run → typing in < 90 seconds usability script; no gesture without a visible alternative; all strings externalized.

## Stage 10 — Inspection & release (house inspection → keys)
*Golden-screenshot matrix, design review, store package, prototype-smell checklist (UI08,UI09; doc 20).*
Full QA (07), perf/benchmarks + baseline profile (PF01), compatibility matrix (PF02), security review (MASVS-oriented), privacy data map final, license/SBOM audit, Play compliance pack (data safety, permissions declarations, policy checks), release AAB signed, staged rollout plan, store listing text/assets drafts, known-limitations doc, user guide.
Also: feature-evaluation suite (PF06), user-study protocol (PF07), rollout/kill-switch (PF11), business flags (BZ01). Run `python3 tools/verify_pack.py` and registry status audit.
**Gate = Definition of Done:** registry has zero `not_started/in_progress`; every row `tested` or `limited`/`blocked` with written justification; release checklist (07 §6) green; HUMAN_BLOCKERS reviewed with the owner.

## Stage 11 — Post-1.0 (scheduled, hooks already present)
P11-01…07 (marketplace, enterprise, screen lens, music, language partnerships, image gen, iOS).

## Cross-stage rules
- Vertical slices; keep `main` always releasable.
- Every bug → regression test. Every stage updates PRIVACY_DATA_MAP, PLATFORM_LIMITATIONS, LICENSES.
- Re-verify platform facts when touching permissions, Play policy, or ML Kit.
