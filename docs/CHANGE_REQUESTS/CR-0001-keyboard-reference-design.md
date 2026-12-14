# CR-0001 — Keyboard reference design

**Type:** DESIGN
**Summary / why:** The owner supplied two screenshots: a warm, light, rounded-key keyboard as the visual direction and the current Sanskript keyboard as the problem to address. The current IME still displays the early three-row spike, including a large empty panel, instead of the completed keyboard renderer. The owner wants the light Paper appearance even though the device is in night mode.

**Registry IDs affected:** K01, K03–K06, K30, UI01, IC01, IC05, SP01
**Docs to update:** `docs/04_DESIGN_SYSTEM.md` §2; `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` §1–2; `docs/CHANGELOG.md`
**Modules/files touched:** `:theme`, `:keyboard-view`, `:app` IME service and dependencies
**Feature flag:** None; this applies the existing keyboard and theme contracts rather than adding a feature.
**Data & migration:** None.
**Privacy impact / permissions / Play policy impact:** None. The layout is bundled locally; no editor text is logged or sent.
**Conflicts with Arbiter / gestures / other features:** No new gestures. Preserve the documented 9-row geometry and route text actions through `InputTarget`. Keep the S-Panel out of the default surface when it has no content; do not substitute a blank placeholder for it.

## Acceptance criteria

- The keyboard defaults to the warm Paper palette regardless of system night mode, with white keycaps, clear function-key contrast, and rounded key geometry. Graphite remains an available token set.
- The active IME displays the nine-row custom renderer and QWERTY layout asset, not the Slice 1 three-row spike or its empty overlay slab.
- Letter, number, space, delete, and enter actions continue through `InputTarget`.
- Toolbar and key text use theme tokens for color, dimensions, and typography. Preserve icon-first toolbar treatment and the 18§2 geometry.
- Navigation-bar background matches the keyboard; R8/R9 controls are not obscured by the system navigation area.
- No visual or runtime claim is made for S-Panel modules or toolbar actions that are not implemented.

## Test plan and regression risk

- Add focused tests for light/dark token selection and preserve existing keyboard geometry/input-target tests.
- Run the project verifier and the smallest relevant Gradle build/test selectors.
- On the attached Android device, verify the keyboard is visible and inspect appearance only; do not type into the existing test field because it may contain earlier test data.
- Main risk: IME lifecycle and inset behavior while replacing the spike. Roll back by restoring the previous service view factory and token selection.

**Owner direction:** The owner requested this visual direction with the two screenshots on 2026-12-14. This change intentionally follows Sanskript's 9-row contract rather than copying Gboard's exact layout or assets.
