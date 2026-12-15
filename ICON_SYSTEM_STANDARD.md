# KEYBOARD OS — ICON DESIGN & IMPLEMENTATION STANDARD

**File:** `ICON_SYSTEM_STANDARD.md`  
**Scope:** Every icon used in Keyboard OS: keyboard keys, toolbars, menus, buttons, settings, dialogs, suggestions, status indicators, onboarding, notifications, widgets and future features.  
**Status:** Permanent project-wide standard.  
**Priority:** Mandatory for every AI coding agent, designer and developer working in this repository.

---

## 0. NON-NEGOTIABLE RULE

From this point forward, **no icon may be chosen, created, replaced, resized, recolored, animated or implemented casually**.

Every icon must be:

1. Semantically appropriate for the action or meaning it represents.
2. Consistent with the approved icon family and the Keyboard OS visual language.
3. Optically balanced with neighboring icons at its actual rendered size.
4. Legible against its background in every supported theme and state.
5. Accessible to screen readers and other assistive technologies.
6. Implemented as a real, scalable asset or supported system symbol—not as a screenshot or decorative imitation.
7. Connected to the correct behavior when it represents an interactive control.
8. Compatible with all existing project requirements and documentation.

**A visible icon is not proof that its action works. A working action is not an excuse for a visually inconsistent icon. Both design and behavior must be correct.**

Do not add an icon merely because it looks attractive. Do not choose an icon merely because its name sounds appropriate. Inspect the actual rendered glyph and verify what users are likely to understand it to mean.

---

## 1. MANDATORY PROJECT REVIEW BEFORE ICON WORK

Before making any icon-related change, the agent MUST:

1. Recursively discover and read all project `.md` and `.markdown` documentation, including nested and applicable hidden project directories.
2. Read the project's root-level agent instructions and design-system documentation.
3. Read `PROJECT_DOCUMENTATION_INDEX.md`, `PROJECT_REQUIREMENTS_REGISTER.md` and the master feature checklist if these files exist. Do not assume they exist; locate them and report missing files.
4. Inspect the existing icon components, assets, dependencies, theme tokens, typography, keyboard layouts and toolbar implementation.
5. Identify the icon family already used and any previously approved icon decisions.
6. Check the proposed icon against all existing specifications and related features.
7. Preserve established decisions unless a documented conflict is identified and properly resolved.

Do not start by installing a new icon library. First find out what the project already uses.

If documents conflict, record the exact source files and conflicting requirements. Do not silently override a documented decision. Follow the project's established conflict-resolution process.

This review is required for every new icon feature, icon replacement, toolbar redesign, design-system change and shared icon-component refactor—not just once per project.

---

## 2. ICON-SYSTEM HIERARCHY

Use this priority order when selecting an icon source:

### Priority 1 — Existing approved project icon system

If Keyboard OS already has a documented, licensed and sufficiently complete icon family, use it. Search that family for an appropriate symbol before considering anything else.

Do not introduce a second family just because an agent prefers its appearance or knows its API better.

### Priority 2 — Existing platform-native symbol system

Use platform-native symbols only when the project architecture calls for them and the platform-specific appearance is intentional.

- On Apple platforms, SF Symbols may be used through Apple's supported APIs. Check symbol availability for the minimum supported OS version, rendering-mode behavior and Apple's usage restrictions. Maintain a deliberate cross-platform mapping where equivalent functionality exists elsewhere.
- On Android, use the approved project icon assets or a consistent Android-compatible symbol system. Do not assume an iOS-only symbol is available on Android.
- On other platforms, use their native system only when it is an explicit project decision.

Do not mix platform-native and third-party icons within one visual surface without a documented reason and visual review.

### Priority 3 — Project-wide fallback when no system is established

If the project has no approved, coherent icon system, use **Material Symbols Rounded** as the default candidate for Keyboard OS, subject to project compatibility and license review.

Why this is the preferred fallback:

- It offers a broad set of common interface symbols.
- It has a rounded visual style suitable for the soft, rounded Keyboard OS design language.
- It offers adjustable fill, weight, grade and optical-size axes.
- It is available in formats suitable for multiple platforms.
- Google documents Material Symbols under the Apache License 2.0.

Use one style consistently. Do not alternate casually between Material Symbols Outlined, Rounded and Sharp. For the current Keyboard OS visual direction, prefer **Material Symbols Rounded** unless the existing project standard says otherwise.

### Prohibited behavior

Never:

- Mix random icons from Material, Lucide, Font Awesome, Bootstrap, Ionicons, emoji and unrelated SVG packs in the same toolbar or key row.
- Choose an icon from a search-engine image result and paste it into the interface without checking its source, license, quality and consistency.
- use Unicode emoji as substitutes for interface icons.
- use text characters such as `★`, `⌕`, `⚙` or `🎙` as a shortcut for proper UI icons unless the character is intentionally part of the text content.
- use raster screenshots of icons as production UI assets.
- invent an icon identifier and assume the library supports it.
- replace a familiar icon with an obscure artistic metaphor simply to look different.

Emoji content inside the emoji picker is, of course, not covered by the prohibition against using emoji as interface-control icons.

---

## 3. ONE COHERENT VISUAL LANGUAGE

Icons that appear together must look as if they were designed by the same person, for the same product, at the same time.

Maintain consistency in:

- Icon family and style.
- Stroke or fill treatment.
- Stroke weight or visual density.
- Corner treatment.
- Level of detail.
- Perspective and geometry.
- Overall glyph proportions.
- Optical size.
- Color treatment.
- Alignment and baseline.
- State representation.

### 3.1 Outline and filled icons

Do not mix outline and filled icons arbitrarily.

Choose a default treatment for each component family or surface. Use a filled variant only when it intentionally communicates a state such as selected, active, enabled or toggled—and only when that variant exists in the approved icon family.

A toolbar must not contain six thin outline icons and one extremely heavy filled icon unless the seventh icon is intentionally the primary action and the visual hierarchy has been approved.

### 3.2 Rounded versus sharp geometry

The current Keyboard OS direction uses soft, rounded keycaps and a warm, restrained visual style. Rounded icon geometry is therefore the preferred visual language for new icons unless an existing approved design system establishes otherwise.

Do not combine sharply pointed, angular icons with soft rounded icons without a deliberate reason.

### 3.3 Visual weight

Equal numeric dimensions do not guarantee equal visual weight.

A magnifying glass, microphone, calculator and four-square menu have very different natural silhouettes. Compare them at their actual rendered sizes and adjust their optical scale—not their meaning—so they appear balanced together.

Never enlarge an icon simply because its SVG viewBox contains more whitespace. Inspect the visible glyph bounds first.

---

## 4. ICON SELECTION PROCESS

For every new icon, complete this sequence:

### Step 1 — Define the meaning

Write down:

- What concept does this icon represent?
- What exact action happens when it is activated?
- Is it navigation, a command, a toggle, a status indicator or decoration?
- Is it a common action with an established visual metaphor?
- Could users reasonably confuse it with another action in the product?

Do not select an icon until the meaning is clear.

### Step 2 — Search the approved family

Search the existing library using the concept, action and common synonyms. Inspect several plausible candidates where necessary.

Prefer familiar metaphors:

- Search: magnifying glass.
- Settings: gear.
- Microphone: microphone.
- Clipboard: clipboard/document metaphor.
- Translation: language/translation metaphor.
- Calculator: calculator.
- Menu or tools: the project's established menu/grid metaphor.
- Undo and redo: conventional curved directional arrows.
- Backspace: conventional backspace/delete-key metaphor.
- Shift: conventional upward shift arrow.
- Enter/Return: conventional return or enter arrow.

These are semantic examples, not permission to use any icon with a vaguely similar shape.

### Step 3 — Verify the exact glyph

Before implementing:

- Verify the exact icon identifier in the installed library or official icon catalogue.
- Confirm the glyph exists in the version actually used by the project.
- Inspect its real appearance, not only its filename.
- Check whether it is an outline, filled, rounded, sharp, layered or platform-specific variant.
- Check whether it is available on all supported platforms and OS versions.
- Check the asset's license and attribution requirements.

Do not invent icon names or assume a glyph exists because another library uses that name.

### Step 4 — Compare at the real display size

Render candidate icons in the actual component, next to their neighboring icons, at the real target screen density and size.

Judge:

- Immediate recognizability.
- Optical balance.
- Internal whitespace.
- Perceived thickness.
- Legibility at small sizes.
- Similarity to the rest of the family.
- Suitability for the current background.

An icon that looks good at 128 pixels may become unclear at 20–24dp. The actual interface size is the decisive test.

### Step 5 — Select and register

Choose the clearest, most consistent candidate. Register it through the shared icon system described below. Do not scatter raw icon-library identifiers throughout the codebase.

### Step 6 — Verify behavior and accessibility

Confirm that the icon communicates the actual action, has an accessible name, exposes the correct state and triggers the correct functionality.

---

## 5. DEFAULT GEOMETRY AND SIZING

These values are project starting points, not permission to ignore the platform, existing layout or actual available space.

### 5.1 Separate glyph size from touch-target size

The visible icon and the interactive area are different things.

- **Glyph size:** the visible symbol itself.
- **Touch target:** the complete area that responds to a tap.

A small icon must not create a tiny touch target.

### 5.2 Recommended starting sizes

| Context | Starting visible glyph size | Interactive target guidance |
|---|---:|---|
| Keyboard toolbar | 22–24dp | Aim for 48 × 48dp on Android where layout permits |
| Keyboard modifier key | 22–26dp | The complete key is the target |
| Standard compact action | 20–24dp | Follow the relevant platform target-size guidance |
| Standard app toolbar | 20–24dp | Android: aim for 48 × 48dp; iOS/iPadOS: generally 44 × 44pt |
| Larger standalone action | 24–28dp | Use the platform's recommended target size |
| Small inline status symbol | 16–20dp | Do not make it independently interactive unless its target is adequate |

Do not confuse `dp`, `pt` and `CSS px`. They are different platform units and must not be copied as if they were equivalent.

On Android, Google's accessibility guidance recommends touch targets of at least 48 × 48dp and suggests separation between nearby targets. On iOS/iPadOS, Apple's guidance generally recommends a hit region of at least 44 × 44pt. For web surfaces, check WCAG 2.2 Target Size (Minimum), which uses 24 × 24 CSS pixels with defined exceptions. Follow the platform applicable to the component; do not merge these numbers into one universal unit.

### 5.3 Optical alignment

- Center the visible glyph optically, not merely by its SVG or font bounding box.
- Use a consistent visual center across a row.
- Correct icons with unusual silhouettes individually.
- Align symbols with adjacent text baselines where appropriate.
- Ensure no icon is clipped by its viewBox, font metrics, container or edge padding.
- Do not distort icons non-uniformly to make them fit.

### 5.4 Safe area

For custom vector assets, retain enough internal whitespace to prevent clipping at small sizes. If the approved library has a design grid, follow that library's grid rather than inventing a second one.

For a custom 24 × 24 SVG system, use the same viewBox and consistent safe margins across the set. Lucide, for example, documents a 24 × 24 canvas, a 1px safe zone, 2px strokes and rounded joins. Those exact rules apply to a Lucide-style set; do not impose Lucide's 2px stroke specification on a different icon family.

---

## 6. MATERIAL SYMBOLS ROUNDED CONFIGURATION

Use this section only if Material Symbols Rounded is the project's approved icon system.

Material Symbols exposes four variable axes:

- `FILL`: outline-to-filled state.
- `wght`: stroke weight.
- `GRAD`: grade, which can adjust perceived thickness with a smaller effect on size than weight.
- `opsz`: optical size, documented for optical sizes from 20dp to 48dp.

### 6.1 Starting configuration

Use these as starting values for a toolbar, then validate by screenshot:

- Family: `Material Symbols Rounded`.
- Fill: `0` for the default neutral state.
- Weight: start around `400` and adjust consistently if the entire set needs more emphasis.
- Grade: `0` as the neutral starting point.
- Optical size: match the actual icon display size, commonly `24` for a 24dp toolbar glyph.

Use the filled axis (`FILL=1`) only for a meaningful active/selected state or when the approved component design consistently calls for filled icons.

Do not tune each icon independently until the family looks inconsistent. First establish one shared configuration. Make only small optical corrections where a particular glyph genuinely needs them.

### 6.2 Font and asset loading

- Prefer local/self-hosted assets for critical keyboard UI where network availability must not affect rendering.
- Do not require a live Google Fonts network request for the keyboard toolbar to display correctly.
- Subset the font/assets to the symbols actually required when the build system supports it.
- Avoid bundling a complete large icon font if only a small number of glyphs are used and the project can safely subset it.
- Include the correct license and notices in the repository.
- Verify that fonts and vectors render on the minimum supported OS/device versions.
- Provide a tested fallback if font loading or symbol lookup fails.

Google documents Material Symbols under the Apache License 2.0. Preserve the relevant license notices and still verify the exact source of any third-party asset added to the project.

---

## 7. THE KEYBOARD OS TOOLBAR ICON MAP

The current primary Keyboard OS toolbar is intended to contain these seven actions in this exact order:

1. Menu
2. Clipboard
3. Translation
4. AI Assistant
5. Calculator
6. Search
7. Microphone

If Material Symbols Rounded is approved, use the following candidate mapping as the starting point:

| Semantic token | Candidate Material Symbol | Meaning |
|---|---|---|
| `toolbar.menu` | `apps` | Tools/app grid |
| `toolbar.clipboard` | `content_paste` | Clipboard/paste access |
| `toolbar.translate` | `translate` | Translation/language conversion |
| `toolbar.ai` | `auto_awesome` | AI assistant/smart assistance |
| `toolbar.calculator` | `calculate` | Calculator |
| `toolbar.search` | `search` | Search |
| `toolbar.microphone` | `mic` | Voice input |

Before use, verify every identifier in the exact installed Material Symbols version and inspect the rendered glyph. If the project's already-approved icon set uses different identifiers, map the same semantic tokens to that set instead.

### 7.1 Toolbar consistency rules

- All seven icons must use the same approved family and style.
- They must share one default color token.
- They must use one shared optical-size and weight configuration.
- Their visual centers must align.
- Their touch targets must be consistent and sufficiently large.
- Their distribution must be even and responsive.
- Do not add text labels below the icons unless the design specification calls for labels.
- Do not put every icon in an individual decorative card or circle.
- Do not use a permanent accent-colored background for only one icon without a clear state or hierarchy reason.
- The AI sparkle must not be made visually dominant merely because it represents AI.
- The microphone may have a distinct circular button treatment only if that treatment is explicitly part of the approved toolbar design; its glyph must still belong to the same visual family.

The icon does not define the behavior. The toolbar action must connect to its actual feature. A microphone icon must activate voice input; a calculator icon must open the calculator; a search icon must open the implemented search feature, and so forth.

---

## 8. COLOR, THEMES AND CONTRAST

### 8.1 Use design tokens

Never hardcode a one-off color directly into an icon component when a theme token exists.

Use shared semantic tokens such as:

- `icon.default`
- `icon.secondary`
- `icon.active`
- `icon.disabled`
- `icon.destructive`
- `icon.onAccent`
- `surface.keyboard`
- `surface.key`
- `surface.toolbar`
- `color.accent`

Use the actual naming conventions already established in the project; do not create duplicate token systems.

### 8.2 Default treatment

For the current warm Keyboard OS keyboard design:

- Default icons should use the approved neutral foreground color.
- Active/selected states may use a restrained brand accent or a consistent filled variant.
- Destructive actions may use the semantic destructive color.
- Disabled icons must appear disabled without becoming indistinguishable from the background.
- Do not add gradients, glow, shadows or multicolor decoration to icons without a documented visual purpose.

### 8.3 Contrast

For web interfaces, WCAG 2.2 Success Criterion 1.4.11 requires meaningful graphical objects and visual information needed to identify active UI controls/states to achieve at least 3:1 contrast against adjacent colors, subject to the criterion's exceptions.

Use this as a strong accessibility baseline for the product's icon system. Test the actual foreground/background token combination. Do not assume a color is accessible because it looks dark enough on one screen.

Avoid very thin strokes where anti-aliasing makes an icon appear substantially fainter. Prefer a robust weight and adequate contrast over fragile hairline graphics.

### 8.4 Never communicate state by color alone

When an icon's meaning changes—recording, selected, muted, locked, enabled, disabled, loading—also provide an appropriate shape, fill, badge, label, accessible state or other perceivable signal.

---

## 9. ICON BUTTONS, ACCESSIBILITY AND SEMANTICS

Every interactive icon must be implemented as a real button/control with a meaningful action and accessible semantics.

### 9.1 Accessible naming

An icon alone is not an accessible name.

Provide a localized action label appropriate to the platform:

- Android: appropriate `contentDescription` or semantics label.
- iOS/iPadOS: appropriate accessibility label and value where relevant.
- Web: accessible button name, such as `aria-label`, when no visible text label exists.
- Other platforms: use the platform's equivalent accessibility API.

Examples:

- `Open tools menu`
- `Open clipboard`
- `Translate text`
- `Open AI assistant`
- `Open calculator`
- `Search`
- `Start voice input`

Use the project's localization system. Do not hardcode English-only labels into reusable components.

If visible text already fully names the button, avoid redundant screen-reader announcements. If an icon is purely decorative and conveys no extra information, mark it decorative/hidden from assistive technology according to platform conventions.

### 9.2 Interaction states

Every interactive icon button must have correctly designed and implemented states as applicable:

- Default.
- Pressed.
- Focused.
- Hovered (where relevant).
- Selected/active.
- Disabled.
- Loading/busy.
- Error or destructive confirmation (where relevant).

Use a perceptible press response. Do not make a control look interactive if it has no action.

### 9.3 Tooltips and labels

Use a tooltip or short supporting label when an icon is ambiguous, uncommon or not immediately recognizable. A tooltip supplements—not replaces—the accessible name.

On compact keyboard surfaces, avoid permanently displaying labels if they compromise the established layout. Use accessible labels and available help affordances instead.

### 9.4 Keyboard and alternative input

Where the host interface supports non-touch navigation, icon controls must be reachable and operable using keyboard, switch access, pointer and other supported input methods.

---

## 10. ICONS THAT REPRESENT STATES

For toggles or stateful actions, select a consistent icon strategy and document it.

Examples include:

- Microphone: idle / listening / muted / permission denied.
- Shift: lowercase / temporary shift / Caps Lock.
- Clipboard: available / empty / pinned or selected, where relevant.
- Sound: on / off.
- Visibility: visible / hidden.
- Undo/redo: enabled / disabled.
- Search: idle / searching / clear query, where applicable.

Do not randomly swap between unrelated symbols to represent states. Prefer a well-known variant, fill change, slash, badge or carefully designed state pair within the same icon family.

The state must always match the real application state. Never display an active or recording icon when the underlying action has not started.

---

## 11. CUSTOM ICONS — WHEN THE LIBRARY HAS NO SUITABLE SYMBOL

Create a custom icon only after confirming that the approved icon family does not contain a clear, recognizable symbol for the intended concept.

Before drawing a custom icon:

1. Search the current family using synonyms and related actions.
2. Inspect standard platform symbols where appropriate.
3. Explain why the closest existing symbol is unsuitable.
4. Confirm the custom design will be reused enough to justify a new asset.

### 11.1 Custom vector requirements

- Use a scalable vector format supported by the project.
- Follow the approved icon family's grid, stroke/fill style, cap, join, corner and level-of-detail conventions.
- Keep geometry simple and recognizable at the smallest intended size.
- Avoid tiny internal details that disappear at toolbar size.
- Use consistent viewBox dimensions within a custom set.
- Keep shapes editable and name paths/layers meaningfully where practical.
- Avoid embedding raster images inside SVGs.
- Test the result at actual display size, not only in a vector editor.

Do not imitate a proprietary system symbol so closely that it creates licensing, trademark or platform-confusion concerns. Do not use a custom symbol that looks like a different familiar action.

### 11.2 Custom icon review

A custom icon is not approved until it has been compared side by side with the rest of its component family and has passed accessibility, legibility, contrast and asset-license checks.

---

## 12. MOTION AND ANIMATION

Icons may animate only when motion communicates an event or state change.

Good examples:

- A microphone changing into a listening state after voice input actually starts.
- A loading indicator during a real loading operation.
- A fill transition when a toggle is activated.
- A subtle confirmation response after a successful action.

Rules:

- Keep motion brief and restrained.
- Do not animate every toolbar icon continuously.
- Do not use decorative bouncing, pulsing or spinning without a clear purpose.
- Avoid motion that interferes with typing, key repeat or touch accuracy.
- Respect the platform's reduced-motion/accessibility setting.
- Keep the icon's semantic identity clear throughout the animation.
- Stop animations when the underlying state ends or the component leaves the screen.

---

## 13. IMPLEMENTATION ARCHITECTURE: ONE ICON REGISTRY

Do not scatter raw icon identifiers and styling values throughout the project.

Use or create a central icon registry that maps product meaning to the approved library's exact identifier.

The implementation technology and naming convention must follow the existing project architecture.

### 13.1 Required registry concepts

Each registered icon should document, as appropriate:

- Semantic token/key.
- Icon-library name and exact glyph identifier.
- Icon family/style.
- Intended meaning/action.
- Supported platform(s).
- Default visual size or size role.
- Default and active variants.
- Accessibility label key(s).
- Whether it is decorative or interactive.
- Asset/license source where custom or separately bundled.

### 13.2 Illustrative registry (adapt to the project's language)

```ts
// Illustrative structure only. Follow the real project stack and conventions.
export const ICONS = {
  menu: "apps",
  clipboard: "content_paste",
  translate: "translate",
  aiAssistant: "auto_awesome",
  calculator: "calculate",
  search: "search",
  microphone: "mic",

  undo: "undo",
  redo: "redo",
  settings: "settings",
  language: "language",
  shift: "shift",
  backspace: "backspace",
  enter: "keyboard_return",
  emoji: "sentiment_satisfied",
  copy: "content_copy",
  cut: "content_cut",
  paste: "content_paste",
} as const;
```

The identifiers above are candidates for Material Symbols, not a guarantee that every symbol exists in every library or installed version. Verify each one before registering it. If the approved library uses different identifiers, retain the semantic keys and map them correctly.

### 13.3 Shared icon component

Create or reuse one shared icon component that handles:

- Approved icon lookup.
- Consistent family/style.
- Standard size roles.
- Theme-aware color tokens.
- Fill/weight/optical settings where supported.
- Optional state variants.
- Accessibility semantics at the containing control.
- Safe fallback behavior.

The icon component must not silently turn unknown names into arbitrary glyphs. A missing icon should be caught during development, logged or surfaced in tests, and replaced with an approved fallback only when that fallback preserves meaning.

### 13.4 Avoid raw per-screen styling

Do not let each feature independently choose its own icon size, stroke width, fill state, tint, padding and animation. Shared tokens and components must own those decisions.

---

## 14. PERFORMANCE, RELIABILITY AND ASSET HYGIENE

- Prefer vector or native symbol assets over raster images for interface icons.
- Avoid unnecessary large icon-font bundles.
- Bundle required keyboard icons locally when offline/first-render reliability matters.
- Do not fetch icons over the network at the moment the keyboard opens.
- Avoid loading an entire third-party icon pack when only a small subset is used, where tree-shaking or subsetting is supported.
- Prevent layout shifts when an icon font or asset loads.
- Verify icons render correctly on the minimum supported OS and device configurations.
- Remove unused icon assets and dependencies only after checking the whole codebase for references.
- Do not break existing icon references when upgrading a library.
- Keep license files and attribution notices required by the chosen source.
- Do not assume all icons from a package share the same license; inspect the actual package and asset license.

---

## 15. TESTING AND VISUAL QUALITY CONTROL

Every icon-related change must be tested in the real application.

### 15.1 Visual checks

Capture actual screenshots at representative device sizes and densities. Inspect the icon in its real component—not only in a gallery or isolated preview.

Check:

- Correct symbol and meaning.
- Consistent icon family.
- Consistent style and visual weight.
- Optical centering.
- Correct glyph size.
- No clipping or unwanted whitespace.
- Correct default and active appearance.
- Theme adaptation.
- Contrast against the actual adjacent surface.
- Alignment with neighboring icons and text.
- Consistent toolbar spacing.
- No unintended resize or layout shift.

For toolbars, compare all icons side by side at the same scale. Do not approve them one at a time without reviewing the group.

### 15.2 Functional checks

For each interactive icon, verify:

- The touch target responds reliably.
- The correct action executes exactly once.
- The correct state appears after the action.
- Disabled controls do not trigger actions.
- Pressed/focused states are visible.
- The action still works after theme changes and layout changes.
- There are no placeholder or dead controls.

### 15.3 Accessibility checks

Verify:

- Every icon-only button has an accurate localized accessible name.
- Decorative icons are not announced unnecessarily.
- TalkBack/VoiceOver or the platform screen reader announces the intended action and state.
- Touch targets satisfy the applicable platform guidance.
- Meaningful icon/control contrast is adequate.
- Active and selected states are perceivable without relying on color alone.

### 15.4 Regression checks

Before completing an icon change, check that the change did not break:

- Keyboard layout dimensions.
- Key hit areas.
- Toolbar action order.
- Popup positioning.
- Keypress latency.
- Touch/gesture handling.
- Dark and light themes.
- Existing features connected to the icon.

### 15.5 No false completion claims

Do not report an icon as implemented merely because the application compiles or the icon appears in a preview.

Report what was actually tested, on which platform/device or emulator, and which checks remain unverified.

---

## 16. REQUIRED WORKFLOW FOR EVERY FUTURE ICON REQUEST

Whenever a user or another agent requests a new icon, a replacement icon or a toolbar change, follow this exact workflow:

1. **Read:** Review all project Markdown instructions and relevant design documentation.
2. **Inspect:** Examine the current icon registry, installed libraries, existing assets and actual rendered UI.
3. **Define:** State the icon's precise semantic meaning and action.
4. **Search:** Search the approved icon family first; inspect platform-native options only where appropriate.
5. **Verify:** Confirm the exact identifier, style, version, availability and license.
6. **Compare:** Render plausible candidates at actual UI size beside neighboring icons.
7. **Select:** Choose the clearest and most visually consistent option.
8. **Register:** Add it to the central icon registry and use the shared component.
9. **Implement:** Connect the icon to the real feature/action and all required states.
10. **Accessibilize:** Add localized accessible naming, state semantics and a sufficient hit target.
11. **Test:** Run visual, functional, accessibility and regression checks.
12. **Document:** Update the icon registry/catalogue and any relevant feature/design documentation.
13. **Report:** Briefly state the selected icon, family, reason, files changed and tests actually performed.

Do not skip steps because the icon appears simple.

---

## 17. ICON CATALOGUE AND CHANGE LOG

Maintain a project catalogue, preferably named `docs/design/ICON_CATALOGUE.md` or at the location established by the project.

For each icon, record:

| Field | Required information |
|---|---|
| Semantic key | Stable product-level identifier, e.g. `toolbar.search` |
| Current glyph | Exact icon-library identifier |
| Family/style | Approved family and style |
| Meaning | What users should understand it to mean |
| Action | What happens when activated, if interactive |
| States | Default, active, disabled, loading, etc. |
| Accessibility | Localized accessible label key or decorative status |
| Source/license | Source package or asset and relevant license |
| Status | Approved, deprecated or under review |

When replacing an icon:

- Explain why the old icon is being replaced.
- Identify every component that uses it.
- Update all references consistently.
- Check that no feature loses its meaning or functionality.
- Record the change and rationale.
- Remove the old asset only after confirming it is unused.

---

## 18. DEFINITION OF DONE

An icon change is complete only when ALL applicable items are true:

- [ ] Project documentation and existing icon standards were reviewed.
- [ ] The icon's meaning and action are clearly defined.
- [ ] The approved icon family was searched first.
- [ ] The exact glyph identifier was verified in the installed version.
- [ ] The asset source and license were checked.
- [ ] The icon is visually consistent with its neighboring icons.
- [ ] The icon is optically centered and legible at actual size.
- [ ] The icon uses shared theme and sizing tokens.
- [ ] Its interactive target meets the applicable platform guidance.
- [ ] Its accessible name/state is correct, or it is correctly marked decorative.
- [ ] It works in every supported theme and relevant state.
- [ ] The actual application was run and visually inspected.
- [ ] The action was functionally tested if interactive.
- [ ] Relevant regression tests passed.
- [ ] The icon catalogue and relevant documentation were updated.
- [ ] The completion report accurately states what was and was not tested.

If any applicable item is incomplete, do not claim the work is fully complete.

---

## 19. FINAL DIRECTIVE TO ALL AI AGENTS

You are not free to invent a new visual language every time you add an icon.

Keyboard OS must have a recognizable, deliberate and consistent icon system. Every new icon must look as though it belongs to the same product as every icon already approved.

First understand the project. Then use its established icon family. Choose the clearest conventional symbol. Verify the actual glyph. Normalize its visual weight. Implement it through the shared icon system. Make it accessible. Connect it to real behavior. Test it in the real interface. Update the catalogue.

Do not use random icon websites, unrelated icon packs, emoji, text glyphs or arbitrary SVGs as shortcuts.

Do not make one icon unusually colorful, heavy, large or decorative merely to attract attention. Visual emphasis must represent a meaningful interaction state or a deliberate hierarchy.

**Consistency, clarity, accessibility, correct behavior and visual quality are all mandatory.**

When uncertain, investigate the existing project and authoritative icon documentation before making a change. Do not guess.

---

## 20. AUTHORITATIVE REFERENCES

These references inform this standard. Re-check them when selecting a library, changing platform support or revising accessibility requirements.

### Google — Material Symbols

- [Material Symbols guide](https://developers.google.com/fonts/docs/material_symbols) — icon styles, variable axes, optical size, integration and licensing.
- [Material Symbols Library](https://fonts.google.com/icons) — browse and verify actual glyphs.
- [Google Material Design Icons repository](https://github.com/google/material-design-icons) — source assets and project files.

### Android — Touch targets and accessibility

- [Android Accessibility: Touch target size](https://support.google.com/accessibility/android/answer/7101858) — recommends at least 48dp targets and discusses spacing and testing.
- [Jetpack Compose accessibility API defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults) — semantics and minimum touch-target guidance.

### Apple — Symbols and buttons

- [Apple Human Interface Guidelines: SF Symbols](https://developer.apple.com/design/human-interface-guidelines/sf-symbols/) — symbol families, rendering modes, variants, availability and custom symbols.
- [Apple Human Interface Guidelines: Icons](https://developer.apple.com/design/human-interface-guidelines/icons) — simplicity, recognizable metaphors and visual consistency.
- [Apple Human Interface Guidelines: Buttons](https://developer.apple.com/design/human-interface-guidelines/buttons) — button content, familiar icons, hit regions and press states.
- [Apple Accessibility Guidelines](https://developer.apple.com/design/human-interface-guidelines/accessibility) — platform-specific control-size guidance.

### W3C — Web accessibility

- [WCAG 2.2](https://www.w3.org/TR/WCAG22/) — normative accessibility success criteria.
- [Understanding WCAG 2.2: Non-text Contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast) — 3:1 contrast for applicable controls and meaningful graphical objects.
- [Understanding WCAG 2.2: Target Size (Minimum)](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum) — 24 × 24 CSS pixel target guidance and exceptions.

### Lucide — Consistency example, not an automatic project dependency

- [Lucide design principles](https://lucide.dev/contribute/icons/design-principles) — a concrete example of a unified icon grid, safe zone, stroke and join system.
- [Lucide stroke-width guidance](https://lucide.dev/guide/lucide/basics/stroke-width) — explains how changing stroke width affects visual weight and scaling.
- [Lucide license](https://github.com/lucide-icons/lucide/blob/main/LICENSE) — inspect the exact license before adopting or bundling assets.

**Research note:** Platform dimensions and accessibility criteria are not interchangeable. Android `dp`, Apple `pt` and web `CSS px` must be applied in their own contexts. The project's actual supported platforms and existing design decisions take precedence over generic example values in this document.

**Last research review:** 15 December 2026.
