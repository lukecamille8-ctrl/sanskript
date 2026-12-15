# CR-0002 — Keyboard visual alignment to the owner's reference keyboard

**Type:** DESIGN
**Summary / why:** The owner supplied a reference keyboard screenshot (warm beige canvas, warm white keycaps, pale rose function keys, small outlined toolbar icons, a round white microphone chip, a single coral accent on the primary action) and asked for Sanskript to share this design language while keeping Sanskript's own layout (number row, suggestion strip, seven-slot toolbar, weighted bottom row).

**Registry IDs affected:** K30 (visual), IC01/IC05 (toolbar icon language), UI01 (keyboard appearance)
**Docs to update:** `docs/04_DESIGN_SYSTEM.md` §2; `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` §1, §4, §6 states; `docs/09_DECISIONS_AND_ERRATA.md` (D-50)
**Modules/files touched:** `:theme` (`ThemeTokens.paper()`), `:keyboard-view` (`ToolbarMetrics`, `ToolbarIconPainter`, `KeyboardView` draw paths), tests
**Feature flag:** None; token and renderer change only.
**Data & migration:** None.
**Privacy impact / permissions / Play policy impact:** None. No new data, network, or permissions; icons are original vector paths in the Apache-2.0 Material Symbols Rounded language (attribution in `docs/LICENSES.md`).
**Conflicts with Arbiter / gestures / other features:** None — drawing-only changes plus the bottom-row Enter render fix (regression test added). Touch targets, hit-testing, and dispatch are unchanged.

## Acceptance criteria

- Paper palette sampled from the reference: canvas `#DACDC5`, keycaps `#F0EBE7`, function keys `#E7DFDA`, ink `#1E1E1E`, hints `#343433`, toolbar icons `#696461`, one coral accent `#FF7276` shared by `accent` and `danger`.
- Keys at least as wide as tall draw as stadium pills; narrower keys use a 13dp radius (reference rounded-square feel).
- Toolbar glyphs read small and airy (ink ≈ 38-40% of the row height); the AI chip (coral wash + ring) and Mic chip (round `keyBackground` with filled mic) read as prominent chips at 74% of the row height, matching the reference microphone chip.
- The Enter key renders as the coral primary action with a white return mark, as in the reference. (Fixes a regression where a shadowed 6-entry label list prevented Enter from drawing.)
- Number hints use `#343433`; long-press popup selection uses `onAccent`; popup border is visible on the light theme.
- Contrast validation still passes (see `ThemeContrastTest`).

## Test plan and regression risk

- `ThemeContrastTest` pins the sampled palette; `ToolbarMetricsTest` pins the 0.55/0.44 glyph box, 1.05 ink gain, 0.74 chip ratios; `BottomRowGlyphTest` adds a regression test that the bottom row draws one key per weight (7, Enter included).
- Verified on the attached device: screenshot compared side-by-side against the reference; canvas/key/function/enter colors match the tokens exactly.
- Main risk: toolbar icon legibility at the smaller proportion; mitigated by the chip emphasis and tested visually on device. Rollback: revert `ThemeTokens.paper()`, `ToolbarMetrics`, `ToolbarIconPainter`, and the `KeyboardView` draw tweaks.

**Owner direction:** The owner supplied the reference screenshot and asked for matching aesthetics (not layout) on 2026-12-15.
