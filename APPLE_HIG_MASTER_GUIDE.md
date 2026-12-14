# Apple-Inspired Product Design & Engineering Master Guide

**Purpose:** A comprehensive, actionable design and engineering standard for building products with the care, clarity, consistency, accessibility, and platform awareness associated with Apple's Human Interface Guidelines (HIG).

**Version:** 1.0  
**Prepared:** 14 December 2026  
**Reference status:** Based on Apple's public HIG and design resources reviewed on the preparation date. Apple's guidance changes over time; always check the live Apple documentation before making platform-specific decisions.

> **Important scope and rights note**  
> This is an original practical synthesis and implementation standard. It is not Apple's official HIG, is not endorsed by Apple, and does not reproduce Apple's complete copyrighted documentation. The official HIG is a living, platform-specific body of guidance. Use the source links throughout this document for the authoritative and most current requirements. Do not describe an independent product as an Apple product, Apple-approved, or “100% Apple compliant.” For a non-Apple product, the appropriate objective is **Apple-caliber craft**, not impersonating Apple's operating systems or copying its protected assets and interfaces.

---

## 0. How an AI coding agent must use this guide

Treat this file as a persistent product-design and implementation standard, not as permission to redesign everything indiscriminately.

### Mandatory working sequence

1. **Inspect before changing.** Read the repository, framework, routes, existing components, tokens, tests, product context, and current visual patterns. Do not assume the stack.
2. **Understand the product.** Identify target users, their primary jobs, highest-value workflows, business constraints, domain language, data sensitivity, and supported devices.
3. **Choose the correct platform model.** Identify whether the product is native iOS/iPadOS/macOS/watchOS/tvOS/visionOS, web, mobile web, or cross-platform. Use the relevant conventions. Do not paste iOS navigation patterns into desktop software or web products without a reason.
4. **Audit before designing.** Record the current UX problems, accessibility defects, visual inconsistencies, broken states, unnecessary steps, and technical constraints.
5. **Define the system.** Establish product-specific design tokens, typography, color roles, spacing, elevation/material rules, component contracts, interaction states, responsive behavior, and accessibility semantics.
6. **Design the task flow.** Design the information architecture and critical user journeys before polishing individual cards or controls.
7. **Implement with reusable primitives.** Reuse and improve the project's existing architecture. Avoid creating a second component system or adding dependencies without a clear benefit.
8. **Test real behavior.** Validate responsive states, keyboard navigation, screen-reader semantics, forms, errors, loading, empty states, motion preferences, and real data lengths.
9. **Review rendered screens.** Use browser/device screenshots at representative sizes. Compare the result with the design intent and fix meaningful defects rather than merely saying the UI looks good.
10. **Report honestly.** State what was inspected, changed, tested, not tested, and still uncertain. Never claim full conformance without evidence.

### Non-negotiable implementation rules

- Preserve the product's identity. Do not make every product look like an Apple app; apply Apple's decision quality to the product's own brand, audience, and task.
- Do not introduce decoration to simulate quality. Every visible element must support content, hierarchy, wayfinding, feedback, or brand expression.
- Do not use fixed dimensions where content, localization, accessibility settings, or viewport changes can make them fail.
- Do not remove useful functionality merely to make a screen minimalist.
- Do not use color, icons, animation, or shape as the only carrier of meaning.
- Do not fake interactivity. A control must work, expose its state, and provide feedback.
- Do not use custom controls when a native semantic HTML or platform component solves the problem better.
- Do not copy Apple's proprietary assets, icons, fonts, product screenshots, or distinctive system UI as if they were your own. Use licensed assets and appropriate platform APIs.
- When a principle conflicts with a real user need, accessibility requirement, domain constraint, or platform convention, explain the trade-off and choose the option that best serves people.

---

# Part I — Design philosophy

## 1. The eight principles

Apple's current HIG presents eight foundational principles. Use them as decision-making tools, not as a rigid visual recipe.

### 1.1 Purpose — make something meaningful

**Intent:** Design around a real human need and make the product's most valuable jobs excellent.

Apply it:
- Write a one-sentence product purpose and identify the primary user outcome.
- Identify the top tasks by user value and frequency; make them easy to discover and complete.
- Remove features, prompts, and content that do not support a user need or a legitimate business requirement.
- Differentiate the product by solving the problem better, not by copying competitors' surfaces.
- Make the first useful action obvious. Do not force account creation, setup, or education before it is genuinely needed.
- Measure task completion, time to value, error rates, retention, and user confidence—not only clicks or time-on-screen.

Questions:
- What is the user trying to accomplish here?
- Is this screen necessary for that task?
- Does the product make its core value apparent?
- What can be removed without reducing capability?

Failure signs: feature accumulation, unclear value proposition, excessive onboarding, vanity metrics, screens built around internal company structure rather than user goals.

### 1.2 Agency — let people do things their own way

**Intent:** Keep people informed and in control. Support exploration, choice, reversibility, and recovery.

Apply it:
- Preserve user control over navigation, timing, preferences, and data where feasible.
- Allow people to cancel, go back, edit, retry, undo, or recover from mistakes.
- Avoid forcing people into unnecessary sequences or blocking modes.
- Explain what an action will do before an irreversible or high-impact action.
- Preserve work and context when navigating, switching tasks, refreshing, or recovering from interruptions.
- Show clear system status for long-running work and allow safe cancellation where possible.
- Make defaults sensible, but do not hide meaningful alternatives.
- Ask for permission at the moment it is useful, with a clear explanation of why it is needed.

Questions:
- Does the user know what is happening?
- Can the user change their mind?
- Can the user safely explore?
- Is the interface taking control away unnecessarily?

Failure signs: dead ends, forced wizards, surprise actions, unannounced destructive operations, hidden opt-outs, lost form input, deceptive urgency.

### 1.3 Responsibility — act in people's best interest

**Intent:** Earn trust through privacy, safety, transparency, reliability, and respect.

Apply it:
- Collect the minimum data needed for a clearly described purpose.
- Explain data collection, retention, sharing, and sensitive permissions in plain language.
- Use secure defaults, least privilege, appropriate authentication, and safe error handling.
- Never expose private data in URLs, logs, analytics, notifications, or screenshots unnecessarily.
- Avoid manipulative patterns, dark patterns, misleading urgency, hidden charges, or confusing cancellation.
- Make financial, health, legal, safety, and other high-impact actions especially clear and deliberate.
- Use confirmations proportionately: protect against serious mistakes without interrupting routine work.
- Design for abuse and misuse, not only ideal users.
- Be honest about automated or AI-generated content and explain meaningful limitations.

Questions:
- What trust is the user placing in this product?
- What could go wrong if the interface is misunderstood or abused?
- Are permissions and data practices understandable?
- Does the product make the user's interests visible in the design?

Failure signs: permission requests without context, overcollection, hidden data sharing, misleading consent, unsafe defaults, unclear financial consequences.

### 1.4 Familiarity — build on what people know

**Intent:** Use established concepts and consistent behavior so people can predict how the product works.

Apply it:
- Use recognizable labels, icons, control behavior, and navigation patterns.
- Prefer platform conventions for the platform being supported.
- Keep the same component behavior consistent across the product.
- Use domain language that users understand; introduce specialist terms only when necessary and explain them.
- Make affordances visible: controls should look and behave like the actions they perform.
- Use familiar patterns as a starting point, not as an excuse to ignore a better domain-specific solution.
- Ensure visual and interaction consistency across states, not just across static screens.

Questions:
- What will a new user expect this control to do?
- Does the label match the result?
- Is this interaction consistent with similar controls elsewhere?

Failure signs: invented gestures, inconsistent buttons, ambiguous icons, changing behavior without explanation, jargon-heavy labels.

### 1.5 Flexibility — adapt to diverse contexts and needs

**Intent:** Support different people, abilities, devices, input methods, environments, and preferences.

Apply it:
- Design responsively for supported viewport sizes, orientations, zoom levels, and text scaling.
- Support keyboard, touch, pointer, screen reader, voice control, and other relevant input methods.
- Respect reduced-motion, high-contrast, dark-mode, increased-text, and other user preferences when available.
- Support localization, right-to-left layouts, long translations, pluralization, locale-aware dates/numbers/currency, and time zones.
- Preserve context when layouts adapt or users switch devices and input modes.
- Provide alternatives when a feature depends on color, sound, motion, precise gestures, or a particular device capability.
- Test with people and assistive technologies, not only automated scanners.

Questions:
- Who cannot use this as currently designed?
- What happens with 200% zoom, long text, keyboard-only input, or a narrow viewport?
- Does the experience remain coherent when the input method changes?

Failure signs: fixed-width layouts, tiny targets, color-only status, hover-only actions, inaccessible custom widgets, untranslated strings overflowing controls.

### 1.6 Simplicity — be clear and direct

**Intent:** Remove needless complexity while preserving meaningful capability.

Apply it:
- Establish a clear hierarchy through grouping, spacing, typography, and contrast.
- Present the essential content and actions first; make secondary functions discoverable without clutter.
- Use concise labels and direct language.
- Prefer one obvious primary action per decision context.
- Reduce steps, repeated data entry, and unnecessary navigation.
- Use progressive disclosure when it reduces cognitive load without hiding critical information.
- Keep interface chrome subordinate to the user's content and task.
- Treat simplicity as clarity and efficiency, not as the absence of useful information.

Questions:
- What should attract attention first?
- Can the user predict what happens next?
- Is the complexity inherent in the task, or introduced by the interface?

Failure signs: competing primary buttons, excessive cards, unnecessary borders, nested menus for common actions, ambiguous hierarchy, minimalist screens that omit needed context.

### 1.7 Craft — care about every detail

**Intent:** Make the whole experience feel considered, coherent, durable, and reliable.

Apply it:
- Refine typography, spacing, alignment, transitions, content, responsiveness, and edge cases.
- Use consistent tokens and component contracts rather than ad hoc values.
- Ensure the interface is fast, stable, and resilient under real network and data conditions.
- Prototype, observe, test, revise, and repeat.
- Validate on real devices and browsers where possible.
- Avoid visual regressions and document important design decisions.
- Maintain quality after launch; revisit outdated patterns and emerging platform guidance.

Questions:
- Does the implementation match the intended design in all important states?
- Are there small inconsistencies that make the product feel unfinished?
- Does the interface remain reliable with slow networks, errors, and large datasets?

Failure signs: inconsistent radii or spacing, layout shifts, broken responsive behavior, rough loading states, untested edge cases, decorative polish over broken workflows.

### 1.8 Delight — make it human

**Intent:** Create a positive emotional quality appropriate to the product, without distracting from the job.

Apply it:
- Choose the emotional tone that fits the product: calm, confident, energetic, focused, reassuring, playful, or another intentional quality.
- Make feedback feel humane and timely.
- Use motion, sound, haptics, illustration, and small moments of personality only when they clarify, reward, or support the task.
- Celebrate meaningful completion without interrupting the user's flow.
- Make errors respectful and helpful, never blaming.
- Ensure delight does not slow the product, obscure meaning, or exclude people.

Questions:
- How should this moment feel?
- Does this flourish help the user or merely show off?
- Is the emotional tone appropriate to the seriousness of the task?

Failure signs: gratuitous animation, confetti for routine actions, cute copy in serious contexts, decorative complexity, sound without user control.

---

## 2. Core experience qualities

These are cross-cutting design qualities that help translate the eight principles into concrete work.

- **Clarity:** People can identify content, hierarchy, available actions, and results.
- **Consistency:** Similar things look and behave similarly; differences are intentional.
- **Feedback:** Every meaningful action receives a timely, perceivable response.
- **Predictability:** Controls behave according to their labels and established conventions.
- **Forgiveness:** Mistakes are recoverable, and destructive actions are guarded proportionately.
- **Efficiency:** Frequent tasks are direct; expert workflows can be accelerated without making novice workflows confusing.
- **Context:** People understand where they are, what they are working on, and how they got there.
- **Continuity:** State and task context survive expected interruptions, resizing, and navigation.
- **Accessibility:** People with different abilities can perceive, understand, navigate, and operate the product.
- **Privacy:** The product communicates and protects the user's information.

# Part II — Product and UX design

## 3. Research, product definition, and information architecture

### 3.1 Understand the people and their context

Before interface design, document:
- Primary user groups and their goals.
- User environments, devices, connectivity, and time pressure.
- Their current workaround and the cost of that workaround.
- Domain knowledge and terminology.
- Accessibility needs and relevant assistive technologies.
- Trust, privacy, safety, and financial sensitivities.
- Most frequent and highest-consequence tasks.

Use interviews, observation, support tickets, analytics, usability tests, and domain research as appropriate. Do not invent user needs and present them as research findings.

### 3.2 Define the task model

For each important workflow, write:
- User intent.
- Starting point and prerequisites.
- Minimum steps to reach the outcome.
- Information needed at each step.
- Decisions and irreversible points.
- Success feedback.
- Failure, retry, cancellation, and recovery paths.
- Permission or authentication requirements.
- Keyboard, touch, assistive technology, and responsive considerations.

### 3.3 Information architecture

- Organize around user mental models and tasks, not backend entities or department names.
- Use clear, concise, distinct labels.
- Keep navigation categories mutually understandable; avoid overlap.
- Avoid deep nesting. Prefer a small number of meaningful levels.
- Show current location and navigation context.
- Do not overload global navigation with low-frequency actions.
- Provide direct entry points for high-frequency workflows when useful.
- Make search and filters available when users need to locate large or dynamic collections.
- Keep navigation stable across screens unless there is a strong, understandable reason to change it.

### 3.4 Onboarding

- Get people to the first useful outcome quickly.
- Explain only what is necessary at the point of need.
- Allow skipping where the explanation is not required for safety or functionality.
- Do not show repeated tours after users have learned the product.
- Ask for permissions contextually, immediately before the feature needs them.
- Explain value before requesting sensitive access.
- Let people revisit help and setup later.
- Support empty first-use states with a clear next step and realistic example where helpful.

### 3.5 Navigation and orientation

- Make the navigation structure visible and consistent.
- Make the primary route obvious without making every action equally prominent.
- Preserve scroll position, filters, selection, and draft state when users return where expected.
- Use breadcrumbs or hierarchical navigation when users need location context in deep structures.
- Provide a clear back or close path for transient presentations.
- Do not use browser history, app navigation, and modal dismissal in contradictory ways.
- Ensure direct links and refreshed pages still resolve to meaningful states in web applications.

### 3.6 Forms and data entry

- Ask only for information needed at this point in the task.
- Group related fields logically and label every input persistently.
- Use the correct input type, keyboard, autocomplete, mask, and input modality.
- Place instructions and examples near the field they explain.
- Clearly distinguish required and optional fields.
- Validate at useful moments; do not punish people for typing incomplete values.
- Preserve valid input after errors and network failures.
- Explain what is wrong and how to fix it in plain language.
- Show format examples and accepted units where ambiguity is likely.
- Use review steps for high-impact or irreversible submissions.
- Never rely on placeholder text as the only label.

### 3.7 Search, browse, and filtering

- Make search easy to discover when content volume justifies it.
- Use labels and examples that explain what can be searched.
- Support useful suggestions, recent searches, typo tolerance, and empty-query behavior when appropriate.
- Keep filters understandable, composable, and removable.
- Display applied filters and result counts when useful.
- Preserve search query and filters when opening a result and returning.
- Distinguish no results from loading, offline, and failed requests.
- Give a constructive next action when search returns no results.

### 3.8 Content, language, and writing

- Write for the user's task, not the internal implementation.
- Use familiar terms, active voice, concrete verbs, and short sentences.
- Put the most important information first.
- Make button labels describe outcomes: “Save changes” is clearer than “OK” for a specific save action.
- Keep labels parallel and consistent.
- Use sentence case unless the product's language style requires otherwise.
- Avoid unexplained jargon, vague “success” messages, blame, sarcasm, and alarmist copy.
- Write meaningful empty, loading, permission, offline, validation, and error states.
- Localize all user-facing content; do not concatenate translated fragments.
- Support plural rules, locale-specific date/time/number/currency formats, and right-to-left direction.

---

# Part III — Visual foundations

## 4. Layout and spatial organization

- Establish a clear content hierarchy before choosing decoration.
- Use a consistent spacing scale and align related items to shared edges.
- Group related controls and content; separate unrelated groups.
- Keep line lengths comfortable for reading.
- Use responsive constraints rather than brittle fixed widths.
- Define breakpoints based on content needs, not popular device names alone.
- Respect safe areas, system bars, notches, home indicators, and platform chrome in native apps.
- On web, use semantic page landmarks and responsive layout techniques.
- Use whitespace to reveal structure, not simply to make a screen look empty.
- Support portrait and landscape when the task and platform benefit from it.
- Preserve a useful content width on large screens; do not stretch long text across an entire desktop display.
- Make dense professional interfaces readable through grouping, alignment, and progressive disclosure rather than excessive empty space.
- Test zoom and text enlargement; layout must grow or reflow.

### 4.1 Practical spacing system

Create semantic spacing tokens such as `space-1`, `space-2`, `space-3`, etc. A 4-point base scale is a useful starting point, not an Apple requirement. Choose values according to content density and platform conventions.

Example starting scale for a web product:

| Token | Example value | Typical use |
|---|---:|---|
| `space-1` | 4px | Icon/text micro-gap |
| `space-2` | 8px | Compact related elements |
| `space-3` | 12px | Form/control internal gaps |
| `space-4` | 16px | Standard component spacing |
| `space-6` | 24px | Group separation |
| `space-8` | 32px | Section separation |
| `space-12` | 48px | Major page rhythm |
| `space-16` | 64px | Large visual section separation |

Do not force every measurement onto this scale if it harms alignment or platform fit.

## 5. Typography

- Choose a highly legible typeface appropriate to the product and platform.
- On native Apple platforms, use the system typography APIs and platform behaviors where appropriate; do not hard-code a static snapshot of a system font into a cross-platform design.
- On the web, use an intentional licensed typeface with a robust system fallback stack.
- Define a type scale by semantic role: display, page title, section title, body, secondary body, caption, label, and data.
- Use weight, size, line height, and spacing to communicate hierarchy consistently.
- Prefer readable body sizes; do not shrink text to make a dense layout fit.
- Support Dynamic Type on Apple platforms and browser zoom/text scaling on the web.
- Allow content to wrap; avoid truncation of essential information.
- Use tabular numerals for aligned data only where it improves scanning.
- Keep long-form line lengths moderate and line-height comfortable.
- Maintain sufficient contrast in all appearances and states.
- Avoid using all caps for long labels or body text.

Do not claim that using the San Francisco typeface alone creates an Apple-quality interface. Typography quality comes from hierarchy, spacing, legibility, behavior, and context.

## 6. Color and appearance

- Define color by semantic role, not by scattered literal values: primary text, secondary text, surface, elevated surface, separator, accent, success, warning, danger, focus, selection, disabled.
- Keep the palette restrained and meaningful.
- Use accent color to communicate action or identity, not to decorate every element.
- Never encode status by color alone; pair color with text, iconography, or shape.
- Check contrast for text, icons, controls, boundaries, and focus indicators.
- Provide deliberate light and dark appearances when supported.
- Test disabled, selected, pressed, focused, hover, and error states in every supported appearance.
- Respect native semantic/dynamic colors on Apple platforms rather than copying hex values from screenshots.
- Avoid pure black on pure white as a universal default without testing glare, brand, and context.
- Do not use gradients, glow, glass, blur, or translucency merely because they are fashionable.

### 6.1 Contrast targets

For web projects, use WCAG 2.2 AA as a baseline target:
- Normal text: at least 4.5:1 contrast.
- Large text: at least 3:1.
- Meaningful UI boundaries and graphical objects: generally at least 3:1 against adjacent colors.
- Visible keyboard focus must be easy to identify.

These are accessibility targets, not a substitute for testing the complete interface or checking applicable local requirements. See the W3C WCAG reference linked below.

## 7. Materials, layering, depth, and effects

- Use layers to communicate hierarchy, context, and relationship.
- Keep the content primary; materials should support rather than compete with it.
- Use shadows, blur, translucency, borders, and elevation consistently and sparingly.
- Ensure text and controls remain legible over variable backgrounds.
- Avoid stacking many semi-transparent surfaces, which can reduce contrast and increase visual noise.
- Do not use glass effects as a universal card style.
- On current Apple platforms, consult the live Liquid Glass guidance and platform APIs. Apply system materials where they belong; do not approximate them with arbitrary CSS blur and claim platform fidelity.
- On the web, use simpler opaque surfaces when they provide better performance, readability, and accessibility.

## 8. Icons, symbols, and imagery

- Use icons that are recognizable, consistent, and appropriate to the platform.
- Pair unfamiliar or ambiguous icons with visible text labels.
- Maintain consistent stroke, weight, proportions, and optical alignment.
- Give icon-only controls accessible names and tooltips where appropriate.
- Use official SF Symbols only under their applicable licensing terms and platform constraints; do not assume SF Symbols are a universal web icon library.
- Create custom icons only when a standard symbol cannot express the concept well.
- Avoid mixing icon families or using emoji as production UI icons.
- Use imagery that adds information, context, or emotion—not generic decoration.
- Crop consistently and provide appropriate alternative text for meaningful images.
- Treat decorative images as decorative in accessibility semantics.
- Optimize asset size and format; prevent layout shift by reserving image dimensions.

## 9. Branding and app identity

- Keep brand identity coherent across icon, color, typography, illustration, tone, and interaction.
- Make the product recognizable without making the brand louder than the user's task.
- Ensure app icons are simple and legible at small sizes, with no unnecessary text or fine detail.
- Follow the actual target platform's current icon and asset templates.
- Do not mimic Apple's logo, icons, system marks, product names, or distinctive system screens.
- Follow third-party trademark, content, and asset licenses.

## 10. Motion, transitions, sound, and haptics

- Motion should explain cause and effect, preserve context, show hierarchy, or provide feedback.
- Use a consistent motion language for entrances, exits, expansion, collapse, selection, and state change.
- Keep routine transitions quick and unobtrusive; reserve longer motion for meaningful context changes.
- Avoid animation that delays task completion or traps attention.
- Respect reduced-motion settings and provide non-motion equivalents.
- Avoid flashing, rapid strobing, and motion that can trigger vestibular discomfort.
- Do not use autoplay sound for routine feedback.
- Use sound and haptics only when they add meaningful information and can be controlled appropriately.
- Ensure core information is not available only through audio or haptics.
- Avoid animating layout properties in ways that cause jank; prefer performant transforms/opacity when appropriate.
- Verify motion under reduced-motion preferences and on lower-powered devices.

## 11. Dark mode and appearance adaptation

- Define dark appearance intentionally; do not simply invert the light palette.
- Adjust surfaces, elevation, borders, imagery, and semantic colors for dark environments.
- Keep text hierarchy and contrast strong in both appearances.
- Preserve brand identity without forcing bright brand colors into every dark surface.
- Respect system appearance preferences where platform support exists.
- Test media, charts, code blocks, maps, overlays, focus rings, and third-party content in dark appearance.

---

# Part IV — Components and interaction standards

## 12. Component system rules

Every reusable component must have:
- A clear purpose and semantic role.
- A small, understandable API.
- Consistent typography, spacing, color, and shape tokens.
- Responsive behavior.
- Accessible name, role, value, and state.
- Keyboard behavior where relevant.
- Focus, hover, pressed, selected, disabled, loading, success, and error states as applicable.
- A documented empty or unavailable state when needed.
- Tests for important interactions and edge cases.

Avoid building a component for every one-off visual arrangement. Reuse when behavior or semantics are genuinely shared; allow exceptions when forced reuse would make the design less clear.

## 13. Common component families

Apple's HIG groups components into areas such as content, layout and organization, menus and actions, navigation and search, presentation, selection and input, status, and system experiences. The following is an implementation-oriented map, not a verbatim inventory or replacement for the live component pages.

### 13.1 Content and data display

- Text and labels
- Images, thumbnails, avatars, and media
- Lists, tables, collections, and grids
- Cards and grouped content
- Charts, metrics, and data visualizations
- Progress and summary indicators
- Empty states and placeholders

Rules:
- Establish a clear primary content object.
- Align repeated values and labels consistently.
- Do not turn every content group into a card.
- Make dense content scannable with meaningful grouping and headers.
- Provide textual equivalents or summaries for complex charts.
- Handle long text, missing values, large values, and localization.

### 13.2 Layout and organization

- App/page structure
- Split views and sidebars
- Toolbars and action areas
- Tabs and segmented navigation
- Scroll views and content regions
- Resizable panels and adaptive columns

Rules:
- Match the layout to the platform and task.
- Keep navigation and content hierarchy understandable.
- Avoid hiding primary actions in overflow menus.
- Use sidebars and multi-column layouts when they improve large-screen workflows.
- On small screens, prioritize the current task and reduce peripheral controls.

### 13.3 Menus and actions

- Buttons and icon buttons
- Context menus
- Dropdown menus and command menus
- Toolbars and overflow actions
- Destructive actions
- Action sheets or equivalent platform presentations

Rules:
- Make primary and secondary action hierarchy unmistakable.
- Use action labels that describe outcomes.
- Group related actions and separate destructive actions.
- Do not overload a control with too many unrelated actions.
- Provide keyboard and pointer behavior where relevant.
- Ensure icon-only controls have accessible names.

### 13.4 Navigation and search

- Navigation bars and title areas
- Tab bars and sidebars
- Back navigation and breadcrumbs
- Search fields and suggestions
- Filters and sort controls
- Navigation links and deep links

Rules:
- Make current location and available destinations clear.
- Use platform-appropriate navigation conventions.
- Keep persistent navigation stable.
- Preserve state when returning from detail views.
- Provide useful empty and error search states.

### 13.5 Presentation and interruption

- Alerts and confirmation dialogs
- Sheets, dialogs, popovers, and panels
- Menus and transient contextual surfaces
- Full-screen experiences
- Toasts, banners, and status messages

Rules:
- Choose the least disruptive presentation that suits the information and risk.
- Do not use a modal for information that can live inline.
- Reserve blocking dialogs for decisions that genuinely require attention.
- Make dismissal and cancellation behavior clear.
- Keep content and actions in a predictable order.
- Avoid nesting modal presentations.
- Never hide critical validation or error information in a fleeting toast.

### 13.6 Selection and input

- Text fields and secure fields
- Search inputs
- Checkboxes and switches
- Radio groups and segmented controls
- Sliders and steppers
- Pickers and date/time controls
- File and media pickers
- Drag handles and reorder controls

Rules:
- Use controls that match the type of choice and its consequences.
- Label inputs persistently.
- Make selected, disabled, invalid, and focus states visible.
- Group related choices and explain consequential choices.
- Support keyboard operation and assistive technology.
- Do not use switches for actions that are not persistent on/off settings.
- Do not use checkboxes for mutually exclusive options.

### 13.7 Status and system feedback

- Progress indicators
- Activity state
- Badges and notification counts
- Validation messages
- Success and failure messages
- Offline and connectivity state
- Permission state

Rules:
- Communicate whether work is not started, in progress, complete, failed, or paused.
- Show progress for operations long enough to make uncertainty costly.
- Use determinate progress when a meaningful estimate exists; otherwise use indeterminate progress.
- Avoid false progress percentages.
- Preserve completed work when a request fails.
- Make retry behavior safe and explain whether duplicate submission is possible.

---

## 14. Interaction states: required state inventory

For each interactive element, consider these states and implement the ones that make sense:

1. Rest/default.
2. Hover (for hover-capable devices only; never make hover the only way to discover or use an action).
3. Focus-visible (keyboard and switch input).
4. Pressed/active.
5. Selected/checked/expanded.
6. Disabled (with a clear reason or alternative when appropriate).
7. Loading/busy.
8. Success/completed.
9. Invalid/error.
10. Empty/unavailable.
11. Offline/reconnecting when network-dependent.
12. Permission-required/denied when capability-dependent.

State changes must be perceivable to sighted users, screen-reader users, and keyboard users. Keep focus in a sensible location after dialogs, route changes, submissions, and dynamic updates.

## 15. Feedback and error handling

- Acknowledge user actions promptly.
- Explain what happened, what did not happen, and what the user can do next.
- Put validation feedback next to the relevant field and summarize form errors when needed.
- Preserve user-entered data after recoverable failures.
- Avoid technical stack traces and internal error codes in user-facing messages.
- Log diagnostic details securely for developers without exposing sensitive data.
- Use inline feedback for local validation and non-blocking status where appropriate.
- Use dialogs for consequential choices, not routine confirmations.
- Make destructive actions reversible when feasible; otherwise use a clear confirmation that identifies the affected object.
- Prevent duplicate submissions and race conditions.

## 16. Undo, redo, and destructive actions

- Prefer reversible actions when feasible.
- Offer undo when the user might reasonably make a mistake and reversal is meaningful.
- Clearly identify the object and consequence before permanent deletion or irreversible changes.
- Do not make undo a substitute for clear interaction design.
- Preserve the original state when a save or update fails.
- Make restore and recovery discoverable for important user data.

## 17. Loading, empty, and offline states

### Loading
- Show structure or progress when waiting is noticeable.
- Avoid flashing skeletons for very short operations.
- Keep layout stable to prevent content jumping.
- Do not block unrelated actions during background work.

### Empty
- Explain why the state is empty where that is not obvious.
- Offer one clear next action.
- Distinguish a new account, no search results, no filtered results, and no data due to permissions.

### Offline and degraded network
- Clearly identify when content may be stale.
- Keep cached or local functionality available where safe.
- Make retries explicit and safe.
- Do not clear unsaved work.
- Show when an action is queued and when it has actually synchronized.

---

# Part V — Inputs and platform behavior

## 18. Input methods

Apple's input guidance covers different control methods across its platforms. For any product, support every input mode that is relevant to its audience and environment.

### Touch
- Place frequent actions where they can be reached comfortably.
- Use sufficiently large touch targets and adequate spacing.
- Avoid precision-dependent gestures for essential actions.
- Provide visible alternatives to swipe, drag, or multi-finger gestures.
- Respect safe areas and system navigation gestures.

### Keyboard
- Ensure every interactive control is reachable and operable.
- Provide a logical tab order and visible focus.
- Support Enter/Space activation according to control semantics.
- Support Escape to dismiss transient interfaces where appropriate.
- Avoid keyboard traps.
- Provide shortcuts only when they are discoverable, consistent, and non-conflicting.
- Do not hijack standard browser or platform shortcuts unnecessarily.

### Pointer, mouse, and trackpad
- Provide hover affordances as supplementary feedback.
- Support accurate selection, resizing, drag and drop, and context menus where useful.
- Do not make hover the only access path.
- Ensure targets are easy to hit and controls do not require pixel-perfect precision.

### Voice and assistive control
- Use programmatic labels and semantic controls.
- Support voice-control names that match visible labels.
- Ensure actions can be triggered without complex gestures.

### Stylus, remote, game controller, gaze, and spatial input
- Add these only when the supported platform and use case justify them.
- Follow the target platform's focus, selection, hit-testing, and confirmation conventions.
- Provide alternatives for precision or spatial input where feasible.

### Sensor-based input
- Clearly communicate when camera, microphone, motion, location, or other sensors are active or required.
- Request permissions only when needed.
- Provide a fallback when sensor access is denied or unavailable.

## 19. Platform-specific design

**Do not treat Apple's platforms as one identical interface.** The HIG explicitly expects an experience to feel at home on each platform.

### iOS / iPhone
- Design for personal, touch-first, often one-handed use and frequent short sessions.
- Prioritize the primary task and content; keep secondary actions discoverable.
- Respect safe areas, system gestures, keyboard behavior, and dynamic text.
- Place frequent actions within comfortable reach when possible.
- Adapt to orientation, device sizes, notifications, and system appearance.
- Integrate system features only when they create clear user value.

### iPadOS
- Take advantage of larger displays without merely stretching a phone layout.
- Consider sidebars, split views, multi-column layouts, drag and drop, keyboard, pointer, trackpad, and Apple Pencil where relevant.
- Support multitasking and changing window sizes where the platform allows it.
- Keep the main content coherent as panels appear or disappear.

### macOS
- Optimize for keyboard, mouse, trackpad, large displays, multiple windows, and sustained work.
- Support resizing, window management, menus, contextual actions, keyboard shortcuts, and appropriate file workflows.
- Use available screen space to reduce unnecessary nesting while retaining readable density.
- Do not force a touch-first phone navigation model onto a desktop app.
- Current Apple guidance also discusses touch input on supported Mac hardware; follow the live platform documentation for the actual target.

### watchOS
- Treat the watch as glanceable, brief, personal, and context-sensitive.
- Focus on one essential piece of information or action at a time.
- Avoid long forms, dense navigation, and workflows better completed on another device.
- Respect the small display, wrist interaction, accessibility settings, and time sensitivity.

### tvOS
- Design for viewing at a distance and remote-based focus navigation.
- Make focus state unmistakable and movement predictable.
- Use large, legible typography and clear hierarchy.
- Avoid relying on pointer hover or small touch targets.

### visionOS / spatial experiences
- Design for spatial context, depth, comfort, and the user's surrounding environment.
- Keep content legible and positioned appropriately in space.
- Avoid unnecessary occlusion, excessive motion, or uncomfortable spatial interactions.
- Use gaze, hand, voice, and other platform interactions according to current platform conventions.
- Treat immersion as a purposeful mode, not as a default for every task.

### iPhone Duo / multi-display and emerging devices
- Adapt to changes in display configuration and continuity between device states.
- Preserve task context as the physical layout changes.
- Reflow or relocate content based on available space and the task rather than simply duplicating the same screen.
- Verify all device-specific claims against the current HIG and official design resources.

### Web and cross-platform applications
Apple's HIG is written for Apple platforms. A web app can adopt its human-centered principles, but should use web conventions and web accessibility standards:
- Use semantic HTML and native browser controls where suitable.
- Respect browser navigation, URLs, focus, keyboard behavior, and responsive web patterns.
- Do not imitate iOS bars, system alerts, native settings screens, or Liquid Glass indiscriminately.
- Make the application feel coherent on the platform where it runs.
- Use platform-specific adaptation rather than forcing one identical layout across desktop, tablet, and phone.

---

# Part VI — Accessibility, inclusion, and internationalization

## 20. Accessibility is a design requirement

Aim for WCAG 2.2 AA for web products unless a stronger applicable standard or legal requirement applies. For native Apple applications, follow current platform accessibility guidance and APIs as well.

### 20.1 Perceivable
- Provide text alternatives for meaningful images and non-text content.
- Provide captions/transcripts for meaningful audio/video where appropriate.
- Do not use color as the only signal.
- Ensure sufficient contrast in every supported appearance and state.
- Support text resizing without clipping or loss of function.
- Respect reduced-motion preferences.
- Avoid flashing or strobing content.

### 20.2 Operable
- Make all functions keyboard accessible where keyboard input is relevant.
- Provide visible focus and logical focus order.
- Avoid keyboard traps.
- Give users enough time; allow extension or pause where required.
- Avoid interactions that depend only on complex path gestures.
- Make touch targets comfortably large and separated.
- Avoid unexpected focus movement and context changes.

### 20.3 Understandable
- Use consistent navigation and labels.
- Identify input purpose and expected formats.
- Explain errors clearly and suggest corrections.
- Avoid unexpected changes on focus or input.
- Keep instructions available when needed.

### 20.4 Robust
- Use semantic HTML and correct platform accessibility APIs.
- Ensure controls expose correct accessible name, role, value, and state.
- Keep dynamic status and error changes available to assistive technology without excessive announcements.
- Test with real screen readers and assistive technologies.

### 20.5 Practical accessibility checks
- Screen-reader labels and reading order are meaningful.
- Headings form a navigable hierarchy.
- Forms have persistent labels, instructions, and linked errors.
- Focus is visible and not obscured by sticky UI.
- Dialogs manage focus correctly and return it on dismissal.
- Charts and complex visuals have text summaries.
- Media controls are keyboard accessible.
- Drag-and-drop has a non-drag alternative.
- Hover content is available on focus/touch.
- Zoom and text enlargement do not hide functionality.
- Reduced-motion mode remains understandable.

## 21. Inclusion and localization

- Avoid assumptions about age, ability, culture, gender, family, or socioeconomic context.
- Use inclusive, respectful language and imagery.
- Do not rely on idioms, color associations, or cultural symbols without considering the audience.
- Support right-to-left layouts with correct mirroring rules; do not mirror logos, media, or directional content blindly.
- Avoid embedding text in images.
- Support longer translations and different word order.
- Format dates, time, currency, numbers, addresses, and names for locale.
- Handle pluralization and grammatical gender through localization systems where needed.
- Ensure accessible language and labels survive localization.

---

# Part VII — Privacy, safety, reliability, and performance

## 22. Privacy and permissions

- Collect the least data necessary.
- Explain the purpose at the point of need.
- Request platform permissions contextually and only when the feature is invoked.
- Provide manual alternatives when permission is denied, where possible.
- Never make permission consent misleading or coercive.
- Explain data retention, sharing, export, deletion, and account closure clearly.
- Do not store secrets or sensitive personal information in client code, URLs, or analytics.
- Mask sensitive values where appropriate and allow reveal when user intent supports it.
- Protect data in transit and at rest according to risk and current security standards.
- Give the user feedback when a privacy-sensitive action completes.

## 23. Security and trust UX

- Use clear authentication and recovery flows.
- Make phishing-resistant and multi-factor approaches available when appropriate.
- Avoid revealing whether a sensitive account exists where that could create risk.
- Explain suspicious activity and recovery steps in understandable language.
- Confirm high-impact actions with specific consequences.
- Do not rely on UI alone for authorization or security; enforce policy server-side.
- Provide session and device management where relevant.

## 24. Performance and resilience

- Optimize for perceived and actual performance.
- Avoid unnecessary bundle weight, render work, image downloads, and blocking requests.
- Keep layout stable during loading.
- Use caching and optimistic updates only when they are safe and reconciled correctly.
- Handle slow, failed, duplicated, interrupted, and offline requests.
- Avoid losing drafts or user data during navigation or failure.
- Use progress indicators honestly.
- Test on realistic lower-powered devices and network conditions.
- Make critical tasks usable when optional services are unavailable.

---

# Part VIII — Common HIG pattern areas to review

The current Apple HIG's Patterns section includes guidance areas such as the following. Treat this as a review map; open Apple's live pattern article when implementing a corresponding feature.

| Pattern area | Product questions and implementation expectations |
|---|---|
| Charting data | Is the visualization truthful, legible, accessible, and useful? Are axes, units, ranges, and uncertainty explained? |
| Collaboration and sharing | Can people understand what is shared, with whom, and with what permissions? Can they revoke access? |
| Drag and drop | Is the drag target clear? Is there a keyboard/accessibility alternative? Is the result reversible? |
| Entering data | Are inputs labeled, validated helpfully, and preserved after errors? |
| Feedback | Does every meaningful action receive timely and perceivable feedback? |
| File management | Are file names, locations, duplicates, conflicts, and destructive operations clear? |
| Going full screen | Does full screen serve the task? Can people exit easily and recover context? |
| Launching | Does the product open into a useful, stable state without unnecessary delay or interruption? |
| Live-viewing apps | Is live information current, legible, appropriately refreshed, and clear about staleness? |
| Loading | Is waiting understandable and proportional? Is progress honest? |
| Managing accounts | Are sign-in, account changes, recovery, privacy, and deletion understandable? |
| Managing notifications | Are notifications useful, timely, user-controlled, and not excessive? |
| Modality | Is interruption necessary? Can people dismiss, cancel, or complete the presented task? |
| Multitasking | Is state preserved when people switch tasks, windows, or contexts? |
| Offering help | Is help contextual, searchable, concise, and available without blocking the main task? |
| Onboarding | Does onboarding create value quickly and avoid forcing unnecessary education? |
| Playing audio | Are playback state, route, queue, controls, and interruptions understandable? |
| Playing haptics | Do haptics add meaningful feedback and remain optional/appropriate? |
| Playing video | Are playback, captions, controls, orientation, and interruption handled well? |
| Printing | Are preview, page setup, output choice, and failure states clear? |
| Ratings and reviews | Are requests timely, honest, non-coercive, and not repeated excessively? |
| Searching | Are suggestions, filters, no-result, and error states useful? |
| Settings | Are settings organized by user mental model, named clearly, and given sensible defaults? |
| Undo and redo | Can people reverse meaningful actions and understand what will be restored? |

---

# Part IX — Apple technology integration decision framework

## 25. Integrate platform technologies only when they improve the experience

Apple's HIG includes technology-specific guidance. The exact set changes. Do not add integrations to make a product seem more Apple-like. Evaluate them against user value, platform support, privacy, and maintenance cost.

Possible areas to investigate when relevant:
- Widgets and glanceable information.
- App Intents, Shortcuts, and system search integrations.
- Notifications and notification actions.
- Live Activities and timely status surfaces.
- Apple Pay and other supported payment flows.
- Sign in with Apple.
- Wallet passes and related experiences.
- Share activities and system sharing.
- Siri and voice experiences.
- Health, fitness, and device sensor integrations.
- Camera, microphone, location, and nearby interactions.
- Continuity and cross-device experiences.
- Accessibility technologies and assistive APIs.

Decision checklist:
1. Does the integration improve a meaningful user task?
2. Is it appropriate for the target Apple platform and OS version?
3. Does it require personal data or sensitive permission? If so, is that truly necessary?
4. Is there a useful fallback when unavailable or denied?
5. Does it preserve the user's control and context?
6. Can the team maintain it reliably?
7. Have the current API and HIG details been verified in Apple documentation?

---

# Part X — Design tokens and implementation guidance

## 26. Build a product-specific design system

Do not copy Apple token values blindly. Define tokens that support the product's own brand and adapt to the platform.

### 26.1 Token groups

At minimum, define:
- Color roles: canvas, surface, elevated surface, primary/secondary text, accent, border, focus, selection, success, warning, danger, disabled.
- Typography: family, weight, size, line height, letter spacing, and semantic text roles.
- Spacing: small, medium, large, section, page, and control gaps.
- Shape: control radius, card radius, dialog radius, pill radius, border width.
- Elevation/material: shadow, overlay, blur, opacity, and layering roles.
- Motion: duration, easing, transition families, reduced-motion alternatives.
- Sizing: control height, touch target, icon size, content width, breakpoints.
- Z-index/layer order: navigation, popover, modal, toast, tooltip, system overlay.

### 26.2 Semantic over literal values

Prefer `color.text.primary` over `#111111`, `space.section` over `37px`, and `radius.control` over repeated arbitrary values. Semantic tokens make themes and product-wide changes safer.

### 26.3 Component governance

- Establish when to use each component and when not to.
- Document variants and states.
- Keep component APIs composable and predictable.
- Avoid many near-identical variants.
- Add visual regression tests for high-value components and flows.
- Deprecate old patterns deliberately rather than leaving duplicates indefinitely.

### 26.4 Framework adaptation

For React/Next.js and similar web stacks:
- Prefer semantic HTML (`button`, `a`, `label`, `input`, `nav`, `main`, `header`, `dialog`, etc.) over clickable generic containers.
- Use a mature accessible primitive when a complex widget needs correct keyboard and focus behavior.
- Keep state and visual state synchronized.
- Keep server/client boundaries and loading behavior intentional.
- Avoid unnecessary client-side JavaScript.
- Preserve browser behavior such as link opening, history, and form semantics.
- Add Playwright or equivalent end-to-end checks and screenshot-based review.

For SwiftUI/UIKit/AppKit:
- Prefer current system APIs and semantic system materials/colors/typography where appropriate.
- Support Dynamic Type, accessibility APIs, system navigation and platform interaction conventions.
- Verify compatibility with the supported OS versions.
- Do not build a custom replica of standard system controls without a compelling reason.

---

# Part XI — Quality assurance and visual critique

## 27. Required review passes

Every important screen and workflow must receive the following reviews.

### Pass A — Product and UX
- Is the purpose of the screen clear?
- Is the primary task obvious?
- Is the information architecture understandable?
- Are there unnecessary steps or interruptions?
- Can the user recover from mistakes?
- Are labels and outcomes predictable?

### Pass B — Visual hierarchy and craft
- Is there one clear focal point?
- Is typography systematic and readable?
- Is spacing consistent and intentional?
- Are alignment and grouping coherent?
- Are color and contrast appropriate?
- Are surface, border, and elevation treatments restrained?
- Does the design belong to this product's brand?
- Are details polished without adding clutter?

### Pass C — Accessibility
- Keyboard-only operation works.
- Focus is visible and logical.
- Screen-reader names, roles, and states are correct.
- Form errors are associated with their inputs.
- Contrast and text scaling are acceptable.
- Reduced motion is respected.
- Touch targets and gesture alternatives are usable.
- Dynamic updates are announced appropriately.

### Pass D — Responsive and platform fit
- Small mobile viewport.
- Typical phone viewport.
- Tablet or intermediate viewport.
- Desktop and large viewport.
- Landscape or orientation change where relevant.
- Text zoom / enlarged content.
- Long localized strings and right-to-left layout when supported.
- Correct platform navigation and input behavior.

### Pass E — States and resilience
- Default, hover, focus, pressed, selected, disabled.
- Loading, success, error, empty.
- Offline, timeout, retry, and duplicate submission.
- Permission denied and unavailable feature.
- Long content, missing content, extreme values.
- Authentication expiry and recovery where relevant.

### Pass F — Technical quality
- No console errors or unhandled exceptions.
- No broken navigation or dead controls.
- No avoidable layout shift.
- No avoidable performance regressions.
- No sensitive data leakage.
- Automated tests pass.
- Visual differences are reviewed and explained.

## 28. Visual review protocol

When screenshot or browser automation is available:
1. Start the app using the repository's documented command.
2. Visit every important route and workflow.
3. Capture screenshots at representative responsive sizes.
4. Include dark/light appearances where supported.
5. Inspect at 100% and with zoom/text scaling.
6. Compare screenshots against the design system and intended hierarchy.
7. Identify defects by severity: blocker, major, moderate, minor.
8. Fix blockers and major issues before polishing minor details.
9. Re-run the affected workflow and capture a new screenshot.
10. Report the routes, viewports, states, and tools actually tested.

Never claim screenshot review, accessibility testing, or real-device verification unless it was actually performed.

## 29. Suggested quality scoring rubric

Score each category from 0 to 5:

| Category | 0 | 3 | 5 |
|---|---|---|---|
| Purpose and task clarity | No clear task | Understandable with friction | Immediate, focused, valuable |
| Information architecture | Confusing | Mostly clear | Predictable and efficient |
| Visual hierarchy | No hierarchy | Adequate | Clear, calm, intentional |
| Consistency | Random | Mostly consistent | Systematic across states |
| Accessibility | Blocking defects | Partial support | Tested, inclusive, robust |
| Interaction feedback | Missing | Basic | Timely, perceivable, recoverable |
| Responsive/platform fit | Breaks | Works with compromises | Adapts naturally to context |
| Content and writing | Ambiguous | Understandable | Direct, useful, humane |
| Performance/reliability | Unreliable | Acceptable | Fast, resilient, stable |
| Privacy/trust | Unsafe/unclear | Adequate | Transparent and protective |
| Craft and polish | Unfinished | Good | Refined in real states |
| Delight | Frustrating | Neutral | Appropriate and memorable |

Interpretation:
- **0–2:** Do not ship the affected workflow.
- **3:** Functional baseline; fix notable friction before release.
- **4:** Strong quality; only limited refinements remain.
- **5:** Excellent and supported by actual testing evidence.

A high average must never hide a critical accessibility, privacy, safety, or reliability failure. Critical release blockers override the numeric score.

---

# Part XII — Release checklist

## 30. Product and UX

- [ ] Product purpose and primary user outcomes are documented.
- [ ] Main workflows are task-based and understandable.
- [ ] Navigation and information architecture are coherent.
- [ ] Onboarding is useful, brief, and skippable where appropriate.
- [ ] User state and work are preserved where expected.
- [ ] Important actions are reversible or protected proportionately.

## 31. Visual design

- [ ] A product-specific token system exists.
- [ ] Typography and spacing are consistent.
- [ ] Visual hierarchy is clear on every important screen.
- [ ] Color is purposeful and not the only carrier of meaning.
- [ ] Surface, border, shadow, and blur use is restrained.
- [ ] Icons and imagery are consistent and licensed.
- [ ] Light/dark appearances are tested if supported.
- [ ] Responsive layouts work at the target sizes.

## 32. Interaction and state

- [ ] Every visible control works and has correct semantics.
- [ ] Focus, pressed, selected, disabled, and loading states are considered.
- [ ] Success, error, empty, offline, and permission states are useful.
- [ ] Forms preserve data and explain errors.
- [ ] Destructive actions are clear and recoverable where feasible.
- [ ] Long-running actions show honest progress and safe cancellation.

## 33. Accessibility and inclusion

- [ ] Keyboard navigation and focus order are correct.
- [ ] Screen-reader names, roles, and states are correct.
- [ ] Contrast is tested.
- [ ] Zoom and text scaling do not break functionality.
- [ ] Reduced motion is respected.
- [ ] Touch targets are adequate and alternatives exist for complex gestures.
- [ ] Localization and right-to-left needs are considered.

## 34. Trust, reliability, and release evidence

- [ ] Data collection and permissions are transparent and minimal.
- [ ] Sensitive information is protected.
- [ ] Network, timeout, and retry behavior is tested.
- [ ] Performance and layout stability are acceptable.
- [ ] Critical workflows have automated or documented tests.
- [ ] Real screenshots or device checks have been reviewed where possible.
- [ ] Known limitations and untested areas are documented.

---

# Part XIII — Required AI agent behavior

## 35. Design-engineering system prompt

Use the following as persistent instructions for the coding agent. Keep this file as the detailed reference and put a short pointer to it in `AGENTS.md`, `CLAUDE.md`, or the equivalent agent configuration.

> You are the product's principal product designer, UX architect, accessibility advocate, and frontend design engineer. Treat `APPLE_HIG_MASTER_GUIDE.md` as the project's design-quality standard. Apply its principles critically to the actual product and target platform. This guide is an original synthesis, not Apple's official HIG.
>
> Before implementation, inspect the existing repository and product. Identify the framework, routes, component patterns, design tokens, tests, brand identity, supported devices, and accessibility constraints. Do not assume or unnecessarily replace the stack.
>
> Design for user purpose, agency, responsibility, familiarity, flexibility, simplicity, craft, and appropriate delight. Understand the user's task before changing visual styling. Prefer clear hierarchy, content-first layouts, concise writing, consistent components, purposeful motion, accessible semantics, robust states, responsive behavior, privacy, and reliability.
>
> Use platform conventions correctly. Native Apple apps should follow the current HIG and native APIs for the actual target platform and OS version. Web apps should follow web conventions, semantic HTML, browser behavior, and WCAG; do not imitate Apple system UI indiscriminately. Do not copy Apple's proprietary assets or claim Apple endorsement.
>
> Every important control must work and expose correct state. Consider default, focus, hover where applicable, pressed, selected, disabled, loading, success, error, empty, and offline states. Preserve user input after recoverable failures. Provide undo or recovery where appropriate.
>
> Accessibility is a release requirement. Ensure keyboard operation, visible focus, correct accessible names/roles/states, contrast, text scaling, reduced motion, and meaningful alternatives to complex gestures. Use automated checks plus manual assistive-technology review where possible.
>
> Build a product-specific semantic token system. Avoid arbitrary one-off styling, gratuitous cards, excessive gradients, glass effects, decorative borders, and generic AI-generated dashboard patterns. Every element must earn its place.
>
> Validate with actual running screens and tests. Use browser/device screenshots at representative sizes when tools are available. Fix the most consequential UX, accessibility, visual, and reliability defects first. Never claim a test or review that was not performed.
>
> At completion, provide a concise evidence-based report: files changed, important decisions, routes and states tested, accessibility checks performed, screenshot/device checks performed, outstanding defects, and known limitations.

---

# Part XIV — Authoritative references

These links are the source of truth. Apple can update the content, platform support, terminology, and recommended APIs. Recheck the relevant pages whenever beginning a new project, targeting a new OS release, or shipping a major redesign.

## Apple Human Interface Guidelines

- [Human Interface Guidelines — main index](https://developer.apple.com/design/human-interface-guidelines/)
- [Design principles](https://developer.apple.com/design/human-interface-guidelines/design-principles)
- [Foundations](https://developer.apple.com/design/human-interface-guidelines/foundations)
- [Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)
- [App icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)
- [Branding](https://developer.apple.com/design/human-interface-guidelines/branding)
- [Color](https://developer.apple.com/design/human-interface-guidelines/color)
- [Dark Mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode)
- [Icons](https://developer.apple.com/design/human-interface-guidelines/icons)
- [Images](https://developer.apple.com/design/human-interface-guidelines/images)
- [Inclusion](https://developer.apple.com/design/human-interface-guidelines/inclusion)
- [Layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- [Materials](https://developer.apple.com/design/human-interface-guidelines/materials)
- [Motion](https://developer.apple.com/design/human-interface-guidelines/motion)
- [Privacy](https://developer.apple.com/design/human-interface-guidelines/privacy)
- [Right to left](https://developer.apple.com/design/human-interface-guidelines/right-to-left)
- [SF Symbols](https://developer.apple.com/design/human-interface-guidelines/sf-symbols)
- [Typography](https://developer.apple.com/design/human-interface-guidelines/typography)
- [Writing](https://developer.apple.com/design/human-interface-guidelines/writing)
- [Patterns](https://developer.apple.com/design/human-interface-guidelines/patterns)
- [Components](https://developer.apple.com/design/human-interface-guidelines/components)
- [Inputs](https://developer.apple.com/design/human-interface-guidelines/inputs)
- [Technologies](https://developer.apple.com/design/human-interface-guidelines/technologies)

## Apple platform-specific guidance and assets

- [Designing for iOS](https://developer.apple.com/design/human-interface-guidelines/designing-for-ios)
- [Designing for macOS](https://developer.apple.com/design/human-interface-guidelines/designing-for-macos)
- [Apple Design Resources](https://developer.apple.com/design/resources/)
- [What's new in Design / WWDC design guidance](https://developer.apple.com/wwdc26/guides/design/)
- [Apple Developer videos](https://developer.apple.com/videos/design/)

## Accessibility and web standards

- [W3C Web Content Accessibility Guidelines (WCAG) 2.2](https://www.w3.org/TR/WCAG22/)
- [WAI-ARIA Authoring Practices Guide](https://www.w3.org/WAI/ARIA/apg/)
- [MDN Accessibility](https://developer.mozilla.org/en-US/docs/Web/Accessibility)

---

# Final operating principle

**The goal is not to make every screen look like an Apple screenshot. The goal is to make every screen feel inevitable: the right information, in the right place, with the right behavior, accessible to the people who need it, and crafted with care.**

Apple-caliber quality comes from the complete experience—purpose, product judgment, interaction design, platform fit, accessibility, privacy, content, performance, and continuous refinement—not from rounded corners, white space, blur, or a particular font.
