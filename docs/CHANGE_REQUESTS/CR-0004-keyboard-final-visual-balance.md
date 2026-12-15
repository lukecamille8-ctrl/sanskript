# CR-0004 — Final keyboard visual balance and layout correction

**Type:** MODIFY + DESIGN + FIX · **Status:** Geometry implemented and inspected on one Android 16 phone; cross-device matrix pending H-13; SY01 remains blocked by H-14 · **Date:** 2026-12-15
**Owner request:** Reference-faithful keyboard balance; keep the dedicated number row; make the microphone larger and use a different calculator icon.

## Five-line implementation plan
1. Review the complete Markdown pack, `ICON_SYSTEM_STANDARD.md`, keyboard contracts, implementation, tests, and reference/current screenshots.
2. Update the product, keyboard, icon, settings, acceptance, registry, decision, and progress documents before code changes.
3. Use a shared responsive pitch grid for number/QWERTY/home/bottom letters and matching draw/hit-test geometry.
4. Balance the seven-icon toolbar and ordered bottom row; keep the six-section Balanced default without deleting optional rows or prediction behavior.
5. Run geometry/interaction/unit checks, build the app, install on the connected device, capture/compare screenshots, and record limits honestly.

## Summary / why
The committed CR-0004 baseline still shows the prediction row and cursor row in the default Balanced keyboard, keeps the number row, and has uneven key shapes. Row placement and hit testing use separate spacing formulas, so staggered letter anchors and bottom-row targets can drift. The calculator is a hand-drawn outline and the mic remains at its earlier size ratios.

The updated Balanced default contains six sections: R1 Toolbar, R4 Number, R5 QWERTY, R6 Home, R7 Shift/letters/Backspace, and R8 Bottom. R2 Editorial, R3 Smart Suggestions, and R9 Arrows remain available in Comfort/custom settings; prediction and autocorrection continue to run, and suggestions remain accessible when the user reveals R3. The dedicated number row remains present in the reference-matched default.

## Registry IDs affected
- **K01, K03–K06, K15, TB01, IC01, IC05, UI01** — keyboard structure, default rows, responsive layout, toolbar/icon sizing, and geometry.
- **G08–G12, L01, L04, SY01, T19** — preserve existing key actions, optional suggestions, and symbol/emoji entry points while adjusting bottom-row positions.
- Existing `SY01` is Stage 6 and is not implemented yet. This change must not describe a full Symbols and Characters library as working unless it is actually wired and verified; any such gap remains explicit.

## Docs to update
`docs/01_PRODUCT_SPEC.md` §3 and §4.6–4.10; `docs/02_FEATURE_REGISTRY.md`; `docs/04_DESIGN_SYSTEM.md`; `docs/09_DECISIONS_AND_ERRATA.md`; `docs/11_ICON_CATALOG.md`; `docs/12_GESTURE_AND_INTERACTION_TABLES.md`; `docs/13_SETTINGS_CATALOG.md`; `docs/15_ACCEPTANCE_CRITERIA.md`; `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` §1–2 and toolbar/bottom-row details; `docs/LICENSES.md`; `PROJECT_DOCUMENTATION_INDEX.md`; `PROGRESS.md`; `docs/CHANGELOG.md`; add ADR-0003.

## Modules/files touched
- `:keyboard-view`: shared grid geometry, bottom-row order and hit testing, toolbar calculator glyph, microphone sizing, key radius, tests.
- `:theme`: radius/geometry tokens only if required by the shared responsive layout.
- `:app` / `:ime`: only if the existing view needs a layout or action callback update; no fake toolbar or Symbol Hub behavior.

## Feature flag / default
Use the existing row-preset/visibility configuration. Balanced is the default six-section composition. Comfort/custom may reveal R2, R3, and R9. No new remote flag or network dependency is introduced.

## Data, migration, privacy, permissions
No user text, clipboard, prompt, audio, or network behavior changes. No persistent data migration is expected. No new permissions are expected. Update `docs/PRIVACY_DATA_MAP.md` only if inspection shows a data-flow change; otherwise record no change here.

## Conflicts with the current pack
- The existing 9-row default in `docs/01`, `docs/18`, `docs/02`, and `docs/13` conflicts with the latest owner instruction. All nine row capabilities remain available, but Balanced now presents six sections by default.
- The prior R8 order (`#`, Hub, comma, Space, period, sparkle, Enter) conflicts with the latest required order (`Symbol Library`, comma, Emoji, Space, Sparkle/AI, period, Enter). The new order wins; the old hash-only mark is replaced by the library icon.
- K06/R9 arrows stay supported but are hidden in Balanced by default.
- Toolbar order remains Menu, Clipboard, Translate, AI, Calculator, Search, Mic. The AI remains neutral without a permanent badge; mic sizing is intentionally increased at the owner's direction; calculator uses the Material Symbols Rounded `calculate` glyph.
- Existing R3 suggestions and autocorrection are preserved. Only their permanent position in the default stack changes.

## Acceptance criteria
- Balanced displays exactly R1, R4, R5, R6, R7, and R8 in portrait and landscape; it has no permanent R2, R3, or R9 section.
- R4 always shows `1 2 3 4 5 6 7 8 9 0` in the Balanced reference layout, with equal key widths, centered digits, balanced margins, and centers matching the ten QWERTY columns.
- For each `i`, the centers of home-row `S D F G H J K` and bottom-row `Z X C V B N M` match exactly; Shift and Backspace occupy symmetric remaining areas without moving those anchors.
- The toolbar shows exactly Menu, Clipboard, Translate, AI, Calculator, Search, Mic in equally sized slots and touch areas. Mic chip and glyph are visibly larger than before; calculator is a different, consistent Material Symbols Rounded icon; no oversized permanent AI badge appears.
- Keycaps use the same responsive corner-radius proportion (about 16% of key height), warm surfaces, charcoal legends, and coral Enter.
- Bottom row order is exactly `Symbol Library | Comma | Emoji | Space | Sparkle/AI | Period | Enter`; the spacebar is centered and 8–10% wider than its prior measured width, and the outer left/right groups have equal total width.
- Rendering and hit testing share the same rectangles. Regression checks cover number, letters, Shift, Backspace, comma, space, period, Enter, and toolbar calculator tap.
- The app is built and run; before/after screenshots from the actual application are inspected at the connected device size. Do not claim alternate devices or unimplemented toolbar/Symbol Hub actions were tested.

## Test plan / regression risk
Run `:keyboard-view:testDebugUnitTest`, `:theme:testDebugUnitTest`, then the requested full Gradle verification gate. Add geometry tests for exact column-center alignment and Balanced visibility in portrait/landscape, plus bottom-row drawn/hit-test rectangles and spacebar width. Exercise preserved number long-press and current working key interactions on device. Capture and inspect before/after screenshots, then capture the corrected result after any follow-up tweak.

## Effort / risk / rollback
Moderate. The main risk is changing row indexing used by touch dispatch and popup anchors. Keep geometry helpers shared by rendering and dispatch and add regression tests before modifying the formulas. Rollback can restore the previous CR-0004 geometry and toolbar ratios as a unit while leaving the permanent number row intact.

## Verification results and remaining work

- Passed `:keyboard-view:testDebugUnitTest`; `tools/verify_pack.py` reports 617 registry IDs, 617 traced, zero errors.
- Passed module-scoped app/keyboard-view/IME lint, unit tasks, and `:app:assembleRelease` in the module-scoped Gradle run. Android lint reports 18 warnings for `:app` and 1 existing `ViewConstructor` warning for `:keyboard-view` (0 errors each).
- The AGENTS.md root command cannot be selected because this build has no `ktlintCheck` or `detekt` task. Module-scoped connected test tasks reported zero instrumented tests. The first ADB install attempt was canceled; the owner approved a retry and the rebuilt APK installed successfully.
- Before/after app screenshots: `.artifacts/visual-verification/cr0004-before-keyboard.png` and `.artifacts/visual-verification/cr0004-after-keyboard.png`. The after image is from the rebuilt APK at 720×1640 / 320dpi and was inspected against the supplied reference and prior implementation.
- On-device taps verified digits, letters, Shift, Backspace, comma, space, period, and newline Enter; selecting text and tapping Backspace cleared the selection. The toolbar Calculator opened and evaluated `2+2=4` (`.artifacts/visual-verification/cr0004-calculator-result.png`).
- Number-alternative data passes `NumberAlternativesTest`, but the device long-press attempt did not display the alternatives popup; record that interaction as not verified. The full API/device/RTL/landscape/font-scale/TalkBack matrix remains H-13.
- SY01 remains blocked by H-14: the full catalog, navigation, and insertion behavior must not be represented as implemented.
- Toolbar Menu, Clipboard, Translate, AI, Search, Microphone, and bottom-row Symbol Library/Emoji taps remain inert in this branch; Calculator is the only toolbar action with a route. Preserve `in_progress`/`blocked` statuses until those feature integrations are implemented and verified.

## Owner authorization
Authorized by the explicit task request in this session (including the mic and calculator-icon direction).
