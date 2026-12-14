# 22 — CHANGE MANAGEMENT & PROMPT LIBRARY (add · remove · fix · tweak features safely with AI agents)

## 1. The rule: docs first, code second
The registry (`02`) + specs (`01,05,12,13,18,19,21`) are the **contract**. Any change = (1) change request, (2) update the contract, (3) code + tests, (4) verify script, (5) ADR. An agent that edits code without updating the contract is violating `AGENTS.md`.

## 2. Files that keep the agent honest across long builds
| File | Purpose |
|---|---|
| `PROGRESS.md` | Living log the agent updates after every feature: current stage, last completed IDs, in-progress ID, next 3 tasks, open blockers, decisions made, commands to resume. **Read first at every session start** (survives context resets) |
| `HUMAN_BLOCKERS.md` | things only you can do |
| `docs/DECISIONS/ADR-xxxx.md` | one per architectural/product decision (template: context, options, decision, consequences, rollback) |
| `docs/CHANGELOG.md` | user-visible changes per version |
| `docs/CHANGE_REQUESTS/CR-0001.md…` | one per change (template §3) |
| `docs/02_FEATURE_REGISTRY.md` (working copy) | status per ID: `not_started|in_progress|implemented|tested|limited|blocked|removed|deferred_post1` |

## 3. Change Request template (agent fills it; you approve)
```
CR-#### | type: ADD | REMOVE | MODIFY | FIX | TWEAK | DESIGN
Summary / why:
Registry IDs affected (new IDs allocated: ):
Docs to update: (01 spec §, 12 thresholds, 13 settings, 18/19 UI, 11 icons, 15 acceptance, 14 flows…)
Modules/files touched:
Feature flag: feature.<ID> (default on/off):
Data & migration: (Room migration? settings key rename/deprecation? clips/themes impact?)
Privacy impact (PRIVACY_DATA_MAP) / permissions / Play policy impact:
Conflicts with Arbiter/gestures/other features:
Acceptance criteria (Given/When/Then):
Test plan + regression risk:
Effort/risk, rollback plan:
Owner approval: ☐
```
## 4. Procedures
**ADD a feature:** allocate ID in registry (new prefix block if a new domain) → write spec (behavior, UI per `18/19`, icon in `11`, settings in `13`, gesture in `12`) → acceptance in `15` → traceability in `10` → implement behind flag `feature.<ID>` → tests → run `python3 tools/verify_pack.py` → enable flag. Respect module boundaries (`03§3`): features talk through `ActionRegistry`, `InputTarget`, `SPanelModule`.
**REMOVE a feature:** never delete silently. Set status `removed` + reason in registry; flag off; remove from toolbar catalog/ActionRegistry/settings UI/icons/docs (generated docs update automatically); keep data migrations (don't strand user data: export prompt or migrate); keep stored-key deprecation list for settings (`deprecated_keys.json`); update acceptance + traceability; delete code only after one release cycle. Removal of anything touching privacy/auth/deletion paths needs explicit owner OK.
**MODIFY a feature:** update the spec text first (what changes, what stays), bump acceptance criteria, keep old behavior behind a setting if users rely on it, write/adjust tests before code, migrate persisted state if shapes change.
**FIX a bug:** reproduce → failing regression test first → root cause note (1–3 lines) in the commit → fix → run the full gate (`lint`, unit, instrumented, golden screenshots if UI) → update registry evidence → add to `CHANGELOG`. For crashes/data loss: hotfix branch, staged rollout pause via kill switch.
**TWEAK (numbers, colors, copy, defaults):** change the *token/setting/threshold* (docs `04`, `12`, `13`, theme JSON, strings) — not code constants. If code needs editing for a tweak, that's a bug in the design: create a CR to make it configurable.
**DESIGN change:** update `18/19` first with new geometry/states; update golden screenshots deliberately (reviewed diffs), never blindly.

## 5. Guard rails that make safe change possible (build these in Stage 1)
Feature flags (`feature.<ID>` local + remote config) · ActionRegistry as single source for bindings/docs/icons · settings schema with versioning + migrations · theme/layout JSON schema validation · `deprecated_keys.json` · golden screenshot + touch-script test suites · `tools/verify_pack.py` (registry-lint) in CI · module boundary lint (no cross-feature imports) · privacy lint (no text logging, NetworkGate-only egress) · Room migration tests · semantic versioning.

## 6. Multi-agent workflow (best output)
1. **Builder agent** implements one registry ID at a time (stage prompt below). 2. **Reviewer agent** (fresh context, different model/tool if possible) gets only: the ID's spec sections + the diff + checklist (`AGENTS §3.4`) and must find defects, spec deviations and missing tests. 3. **QA agent** runs/extends acceptance tests (`15`) and the touch-script suite, files bugs as CRs. 4. You approve stage gates. Keep each task ≤ one feature/module so context stays small; always start a session with: "Read `PROGRESS.md`, `AGENTS.md`, then the spec sections for <ID>."
Tool conventions (⚠verify in your tool's current docs): copy `AGENTS.md` to the file your tool reads (`CLAUDE.md` for Claude Code, `AGENTS.md` for Codex-style tools, `.cursor/rules/*.mdc` for Cursor, the equivalent rules/workflow file for Antigravity).

## 7. Prompt library (copy/paste)
**Session start (always):** "Read PROGRESS.md and AGENTS.md. Then read docs/02 rows for <IDs> and the spec sections they cite. Summarize your plan in 8 lines, then implement. Update PROGRESS.md and the registry when done."
**Stage 0:** "Execute Stage 0 of docs/06. Run tools/verify_pack.py. Seed HUMAN_BLOCKERS.md from docs/08 and docs/21§12. Create PLATFORM_LIMITATIONS, PRIVACY_DATA_MAP, LICENSES, ROADMAP, SECURITY, QA_PLAN, DECISIONS/. Verify current Android/Play/ML Kit/Firebase facts from official docs and record them. Report using AGENTS§5."
**Stage 1:** "Execute Stage 1: module skeleton, CI, lint rules, :theme tokens + ThemeEngine, ActionRegistry, :data, NetworkGate + PrivacyLedger, feature flags, icon manifest + lint, registry-lint. Do not start Stage 2 until the gate tests pass."
**Stage 2:** "Execute Stage 2. Start with the IME window spike (docs/03§2) and prove it on emulators; then build the 9-row KeyboardView to docs/18§2 geometry. Include touch recording tests. Report device/OEM issues."
**Stage 3:** "Execute Stage 3 (engines) per docs/05§TI. Build the Keyboard Lab first, then the decoder, then suggestions; include the AZERTY negative test and latency budgets."
**Stage 4:** "Execute Stage 4. Implement the Gesture Arbiter and the touch-script DSL before any gesture; then follow docs/12 tables exactly. Every conflicting pair needs a passing test."
**Stage 5:** "Execute Stage 5: S-Panel to docs/18§10–12 (all states), toolbar (5 icons, AI centered), Menu sheet, clipboard/vault, AI/translate/search/tools. Run the 8 signature workflows."
**Stage 6:** "Execute Stage 6: Symbol Hub + data pipeline, Markdown, Drawing, Voice, OCR/QR, Glance, Dialer, XI/XL/XA items scheduled there."
**Stage 7:** "Execute Stage 7: Theme Studio + 228 themes with contrast tests, 30 sound packs + 18 events (procedural generator), haptics, Settings with pinned live preview, generated shortcut docs, per docs/04, 13, 19."
**Stage 8:** "Execute Stage 8: languages (docs/05§LG), auth to docs/21 exactly (use FakeIdentityService until credentials exist), sync/backup, privacy dashboard, remaining tools. Log every console step needed in HUMAN_BLOCKERS.md."
**Stage 9:** "Execute Stage 9: onboarding, tips/coach, remaining app screens, tablet two-pane, system surfaces, polish; run the no-prototype-smell checklist (docs/20§3)."
**Stage 10:** "Execute Stage 10: full QA, benchmarks + baseline profile, compatibility matrix, security review, license/SBOM, store package, release checklist. Produce the final registry status report."
**ADD:** "Create CR-#### to ADD: <idea>. Allocate IDs, update docs 01/02/11/12/13/15/18/19 as needed, show me the CR for approval; after I approve, implement behind feature.<ID> with tests."
**REMOVE:** "Create CR-#### to REMOVE <ID/name>. Follow docs/22§4 REMOVE: flag off, migrate data, update docs/ActionRegistry/icons/settings/acceptance, keep deprecation notes. Show impact analysis first."
**FIX:** "Bug: <steps/expected/actual/device>. Write the failing regression test first, find the root cause, fix, run the full gate, update registry evidence and CHANGELOG."
**TWEAK:** "Tweak <value> from X to Y (docs/<n>). Change the token/setting default, update docs/tests/golden screenshots, do not hard-code."
**REVIEWER:** "You are a skeptical reviewer with no prior context. Inputs: spec sections for <IDs>, the diff, AGENTS§3.4. List: spec deviations, missed states, privacy/security issues, gesture conflicts, missing tests, performance risks. Do not write code; rank findings by severity."
**QA:** "Using docs/15 and docs/14§3 flows, execute/extend automated tests for <IDs>. Report pass/fail with evidence; file failures as CRs."
**AUTH-specific:** "Implement docs/21 using IdentityService + FakeIdentityService first; wire Firebase only after google-services.json exists; list every console step in HUMAN_BLOCKERS.md; do not claim sign-in works until tested on a real device."
