# SANSKRIPT™ — Agent Build Pack v1.6 (Android, → Google Play) — 617 features
*v1.6: S-Panel AI deepened into a real chatbot — open-ended multi-turn chat, cited multi-step research, and real (sourced, never fabricated) image results for "what does X look like" questions. +17 features (617 total). See `docs/27_SPANEL_AI_CHAT_AND_IMAGES.md`.*
*v1.5: **The Workshop** — 209 new features organized into 18 opt-in Stations (one toggle, one preview, one search index each) reach exactly 600 total registry rows, with a dedicated "My Bench" quick-access shelf so scale never becomes clutter. Two existing features were deliberately re-homed (not just added) as a real editorial decision. See `docs/26_WORKSHOP_SYSTEM.md`.*
*v1.4: deep-dive pass — algorithms (23), exact data schemas + migration policy (24), full error taxonomy + degradation ladder (25), gesture/cross-module edge-case appendices. 382 registry rows, 100% traced.*
*v1.2: 5-icon toolbar (Menu · Clipboard · AI · Translate · Mic), 34 new approved features (348 rows), full UI specs (docs 18–20), programmatic re-audit of the master spec.*
*v1.1: second full audit of all 5 attachments (311 registry rows, 100% traced), icon-first toolbar/editorial rows, new docs 10–16, verification script.*

**Tagline (chosen): "Every script. Still yours."**
Alternates: "Your words, in every script." · "Type in any script. Sound like yourself." · "The keyboard that writes with you."

## What this is
One unified, conflict-resolved build contract for an AI coding agent (Claude Code, Codex, Cursor, Antigravity, any).
It merges: the OmniType master spec, the 3 pasted research/feature documents (features, symbol hub, markdown mode, theme engine, brand, UX research, 60 community wishes) and the owner's final brief.

## Folder map (read in this order)
| # | File | Purpose |
|---|---|---|
| 0 | `AGENTS.md` | Operating rules for the agent (obedience, diligence, double-check, human-blocker protocol) |
| 1 | `docs/01_PRODUCT_SPEC.md` | THE product: 9-row keyboard, every gesture, S-Panel, toolbar, settings, onboarding |
| 2 | `docs/02_FEATURE_REGISTRY.md` | Every feature with ID, source, stage. Nothing may be dropped. Agent keeps status here |
| 3 | `docs/03_ARCHITECTURE.md` | Stack, modules, window technique, data, security, perf budgets |
| 4 | `docs/04_DESIGN_SYSTEM.md` | Brand, tokens, 200+ themes, 30 key sounds, haptics, motion, accessibility |
| 5 | `docs/05_MODULE_SPECS.md` | Deep specs: clipboard, symbols hub, markdown, drawing, tools, voice, AI, auth, languages, docx |
| 6 | `docs/06_BUILD_PLAN.md` | House-building stages 0→11 with exit gates and the double-check protocol |
| 7 | `docs/07_QA_SECURITY_PLAY.md` | Test plan, security, privacy, Play Store compliance |
| 8 | `docs/08_HUMAN_ACTIONS.md` | Things only a human can do (accounts, keys, legal, native-speaker QA) |
| 9 | `docs/09_DECISIONS_AND_ERRATA.md` | Conflicts resolved + errors found in the source documents |
| 10 | `docs/10_TRACEABILITY_AUDIT.md` | Source→ID crosswalk of all 5 attachments + owner briefs; gaps fixed in v1.1 |
| 11 | `docs/11_ICON_CATALOG.md` | **Icon-first UI**: every toolbar/editorial/tools icon, sizes, states, a11y labels |
| 12 | `docs/12_GESTURE_AND_INTERACTION_TABLES.md` | Numeric thresholds, per-key gesture matrix, Arbiter state machine |
| 13 | `docs/13_SETTINGS_CATALOG.md` | Every setting (keys, defaults, ranges) — "customize everything" |
| 14 | `docs/14_SCREENS_AND_FLOWS.md` | Screen inventory, onboarding detail, 25 E2E flows, microcopy, states |
| 15 | `docs/15_ACCEPTANCE_CRITERIA.md` | Given/When/Then criteria per feature group |
| 16 | `docs/16_RISKS_REFERENCES.md` | Risk register + references |
| 18 | `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` | **Pixel-level UI**: keyboard stack geometry, 5-icon toolbar, popups, S-Panel anatomy, every module's layout & states |
| 19 | `docs/19_UI_SPEC_COMPANION_APP.md` | **App UI**: design language, navigation, every screen with wireframes & states |
| 20 | `docs/20_PLAY_STORE_AND_POLISH.md` | Store listing package, release engineering, "no prototype smell" checklist, UI quality gates |
| 27 | `docs/27_SPANEL_AI_CHAT_AND_IMAGES.md` | **S-Panel AI as a real chatbot**: general chat, multi-step research with citations, and real (never generated) image results for factual questions |
| 26 | `docs/26_WORKSHOP_SYSTEM.md` | **The Workshop**: 18 Stations, 209 features, reaching 600 total — the scaling design that keeps 600 features from ever cluttering the default experience |
| 23 | `docs/23_ALGORITHMS.md` | Pseudocode for every nondeterministic feature: decoder, glide, sanitizer, calculator, undo, entity chips, theme contrast, compass, expiry |
| 24 | `docs/24_DATA_SCHEMAS.md` | Exact Room entities, DataStore layout, JSON wire formats, migration policy |
| 25 | `docs/25_ERROR_TAXONOMY.md` | Every user-facing error: cause code, message, recovery, degradation ladder |
| 21 | `docs/21_AUTH_SPEC.md` | **Authentication in full**: Google/Microsoft/Apple flows, linking, deletion, sessions, backend contract, human setup |
| 22 | `docs/22_CHANGE_MANAGEMENT_AND_PROMPTS.md` | How to add/remove/fix/tweak features safely; change-request template; stage + review prompts |
| 17 | `docs/17_PROPOSED_FEATURES.md` | 80+ **proposed** extra features (not binding until approved) |
| — | `tools/verify_pack.py` | Proves registry IDs exist and are traced (run in CI as registry-lint) |
| — | `schemas/` | Theme JSON schema + example, action registry example |
| — | `sources/` | Original documents. **Put your other 3 attachments here too** (see below) |

## Before you start the agent (2 minutes)
1. Create a new empty folder/repo `sanskript/`; copy this whole pack into it.
2. Save your 3 other attachments into `sources/` as: `02_features_symbols_markdown_theme.md`, `03_brand_ux_research.md`, `04_user_wishlists_60_features.md`. (The master spec is already there.) The registry already captures their content, but the agent must still read them.
3. Open the agent in the repo root and paste the **Kickoff Prompt** below.

## Kickoff Prompt (paste verbatim)
> You are the lead engineer, designer and QA of SANSKRIPT, an Android-only production keyboard. Read `AGENTS.md` first, then every file in `docs/` in order, then everything in `sources/`. Follow the build plan stage by stage; do not skip a stage gate. Every row of `docs/02_FEATURE_REGISTRY.md` must reach `tested` or be explicitly `limited`/`blocked` with a written reason — never silently dropped. After each feature, run your double-check protocol. When something needs a human (accounts, keys, legal, devices, native speakers), write it to `HUMAN_BLOCKERS.md` immediately, build everything around it with interfaces/mocks, and keep going. Start with Stage 0 and report to me at the end of each stage using the report format in `AGENTS.md`.
