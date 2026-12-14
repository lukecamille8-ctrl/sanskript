# OMNITYPE — MASTER PRODUCT, UX, TECHNICAL & IMPLEMENTATION SPECIFICATION

**Document type:** Master product brief + implementation contract for an autonomous AI software engineering agent  
**Product:** OmniType (working product name; preserve unless trademark/domain research requires a change)  
**Version:** 1.0  
**Prepared:** 4 December 2026  
**Status:** Directional product specification; platform feasibility and implementation details must be verified against the current SDKs and target devices before shipping.

---

# 0. INSTRUCTIONS TO THE IMPLEMENTING AI AGENT

You are the autonomous product, design, engineering, QA, security and delivery team responsible for building OmniType. The user is delegating the objective, not a technology recipe. Make sound decisions, inspect the actual repository and environment, select appropriate tools, implement, test, document and deliver working software.

## 0.1 Your operating contract

1. **Inspect before changing.** Examine the repository, current branch, build system, platform targets, existing architecture, tests, dependencies, CI and design assets before proposing changes. Preserve useful existing work. Do not replace an existing working architecture merely because this document proposes a default architecture.
2. **Build, do not only describe.** A plan, mockup, PRD or architecture document is not implementation. Convert the specification into a prioritized backlog and implement the highest-value vertical slices. Continue through code, tests, build validation and documentation within the available execution environment.
3. **Do not ask the user to choose implementation details.** Select frameworks, libraries, data models, component boundaries, architecture and implementation sequence yourself. Ask a question only when a missing fact is genuinely impossible to infer and would make the product materially wrong. Otherwise make a reversible, documented decision.
4. **Do not claim completion without evidence.** Report what builds, what tests pass, what devices/platforms were actually tested, what is mocked, what remains blocked and what was not implemented. Never say a platform capability works unless it was verified.
5. **Respect real platform limits.** Do not use private APIs, undocumented workarounds, accessibility-service abuse, silent recording, clipboard scraping, screen scraping or other techniques that violate platform policies. Implement the best supported experience and a clear fallback.
6. **Protect text by default.** Keyboard input can contain passwords, health, financial, legal and private information. Never log raw keystrokes, prompts, selections, clipboard bodies, audio or screen content in telemetry. Do not send content to a server unless the user has explicitly initiated an operation whose disclosure is clearly explained and authorized.
7. **Typing must always work.** Ordinary keyboard input must never depend on a network request, AI service, model download or account login. A cloud failure must not disable basic typing.
8. **Every transformation is reversible.** Preserve originals and implement a reliable Omni operation undo path. Do not silently rewrite user text or auto-send messages.
9. **The Omni Result Window is central.** Every visual output produced by Omni belongs in the compact, adaptive window directly above the keyboard whenever the platform permits. Do not scatter feature results into disconnected feature-specific interfaces.
10. **Design a coherent system.** All features use shared objects, actions, permissions, result renderers, history and privacy controls. Avoid isolated mini-apps with incompatible interaction patterns.
11. **Validate continuously.** Run formatter, static analysis, unit tests, UI tests, accessibility checks, security checks and builds after meaningful changes. Add regression tests for every bug.
12. **Document decisions.** Maintain an architecture decision record (ADR) for significant choices, a platform capability matrix, a privacy data-flow inventory, a feature status matrix and a release checklist.

## 0.2 First actions

Before implementation:

- Inventory the repository and identify whether it is empty, a prototype or an existing product.
- Identify actual target platforms and build availability (iOS, Android, companion app, web/admin, backend).
- Check available signing credentials, SDK versions, emulators/simulators and CI.
- Create or update `README.md`, `AGENTS.md` (or equivalent repo instructions), `docs/PRODUCT_SPEC.md`, `docs/ARCHITECTURE.md`, `docs/PLATFORM_LIMITATIONS.md`, `docs/PRIVACY_DATA_MAP.md`, `docs/ROADMAP.md` and `docs/DECISIONS/`.
- Create a feature inventory mapped to the requirements in this document. Every requirement must have a status: `not_started`, `in_progress`, `implemented`, `tested`, `blocked`, `deferred` or `not_applicable`.
- Establish a working vertical slice: native keyboard renders, accepts text, sends it to the host field, handles field type changes and has a working Omni Dock and Result Window shell.
- Then implement foundational capabilities in priority order. Do not begin with cloud AI, marketplace or elaborate animation before reliable text entry and keyboard lifecycle management exist.

## 0.3 Priority definitions

- **P0 — Foundational:** required for a production-credible first release. Includes safe text entry, reliable keyboard, result window, core editing, core selection tools, core clipboard, local storage, privacy, accessibility and platform-compliant onboarding.
- **P1 — High-value expansion:** should follow the stable P0 foundation. Includes richer voice/translation, export, notes, search, advanced tools, sync and productivity workflows.
- **P2 — Advanced platform:** requires mature architecture or additional research, partnerships, training data, licensing or backend scale. Includes third-party Skills marketplace, advanced team collaboration, deeper screen/context integrations, specialist models and advanced media creation.
- **Research/experimental:** investigate and prototype; do not market as supported until validated.

---

# 1. PRODUCT VISION

## 1.1 What OmniType is

OmniType is a **universal input and productivity environment delivered primarily through a keyboard**. It starts with an excellent mobile keyboard and expands into a contextual assistant, language tool, text editor, clipboard library, calculation environment, research surface, personal knowledge system and reusable Skills platform.

It is not merely:

- A keyboard with an AI button.
- A translation keyboard.
- A chatbot embedded above keys.
- A clipboard history utility.
- A collection of disconnected mini-apps.

It is a shared system through which users can type, speak, understand, search, calculate, translate, transform, create, organize, save, retrieve and insert information without unnecessarily leaving the application in which they are working.

## 1.2 Product promise

**Type. Think. Do.**

Supporting promise: **One keyboard. A world of possibilities.**

Core UX principle: **Type effortlessly. Access everything. Never lose control.**

## 1.3 Product priorities

1. Make ordinary typing genuinely excellent.
2. Make useful intelligence available without interrupting typing.
3. Make advanced capabilities discoverable through progressive disclosure.
4. Make all visual Omni output appear in one consistent Result Window above the keyboard.
5. Make user text and saved information safe, controllable and recoverable.
6. Grow into a universal productivity environment without making the keyboard feel cluttered.

## 1.4 Main user groups

Design for a broad audience, including:

- Everyday mobile users.
- Multilingual and bilingual users.
- People communicating in a language they do not write fluently.
- Students, teachers and lifelong learners.
- Professionals, office workers and administrators.
- Entrepreneurs, freelancers and small businesses.
- Writers and content creators.
- Researchers and analysts.
- Developers and technical users.
- People with accessibility needs or motor/vision/language challenges.
- Teams and organizations needing shared terminology, snippets and workflows.

Do not assume a single country, language, income level, device size or literacy level. Build inclusive language packs and add regional language support through measured quality work.

## 1.5 Product principles (non-negotiable)

- **Typing first:** basic typing remains available offline and without an account.
- **Local first:** deterministic and on-device operations precede cloud operations wherever practical.
- **User control:** no unrequested replacements, sending, recording, uploads, automatic sharing or silent behavior changes.
- **Progressive disclosure:** simple by default, powerful when requested.
- **Stable muscle memory:** pinned controls and core key positions must not jump unexpectedly.
- **Reversible work:** preview, diff and exact undo for Omni transformations.
- **Honest intelligence:** identify uncertain results, sources and freshness where relevant.
- **Privacy transparency:** show what stays local and what is sent externally.
- **Cross-platform consistency without false parity:** match intent and visual language, not APIs that the OS does not provide.
- **Accessibility is foundational:** essential functions must not require a gesture, color interpretation or tiny target.
- **No dead ends:** every drawer and workspace has a clear one-step return to normal typing.
- **No surprise policy:** never silently change a pinned toolbar, delete pinned clips, switch language unexpectedly, record without activation or replace text without authorization.

---

# 2. THE CORE INTERACTION MODEL

## 2.1 Product architecture as experienced by the user

The universal flow is:

**Keyboard → Omni Dock / selection / voice / clipboard → Omni Runtime → Object + Intent → Action / Skill → Engine or Tool → Omni Result Window → User action (insert, replace, copy, save, share, undo).**

Every capability must reuse this flow wherever appropriate.

## 2.2 The two independent horizontal layers above the keys

### Layer A — Typing Suggestions

Contains:

- Next-word suggestions.
- Autocorrect candidate.
- Alternative spellings.
- Personal vocabulary suggestions.
- Contextual completions when enabled.

This layer can be independently collapsed or hidden.

### Layer B — Omni Dock

A horizontal, swipeable, customizable action strip below the suggestions and above the keys.

It contains user-selected tools, for example:

- Translate.
- Calculator.
- Search.
- Clipboard.
- Voice.
- Notes.
- Dictionary.
- Selection actions.
- More.

Users choose a density:

- Hidden.
- Compact (e.g. 3 visible actions).
- Standard (e.g. 5 visible actions).
- Expanded (e.g. 8+ scrollable actions).
- Custom.

Actual count must adapt to screen width and accessibility text size. The counts are defaults, not rigid caps.

### Dock stability

- Pinned items stay in stable positions.
- Contextual recommendations may occupy designated unpinned slots only.
- Recent actions can update in the unpinned area.
- Contextual changes must never silently reorder pinned actions.
- More opens a searchable action drawer with recent, pinned, categories, Skills and settings.
- Search must return related capabilities, not only literal name matches. Example: searching “French” should surface translation, language layout, dictionary, pronunciation, French learning and related Skills.
- All advanced actions remain accessible by search and categories even if hidden from the Dock.

## 2.3 Progressive-disclosure levels

- **Basic:** ordinary typing, suggestions, small dock, core language and editing actions.
- **Advanced:** calculator, translation settings, clipboard collections, rich text tools, voice and content-specific tools.
- **Custom:** saved action sequences, personal Skills, installed Skills and team workflows.

Do not expose the entire feature inventory simultaneously.

## 2.4 Context-aware tools

When a user selects or focuses a recognized object, recommend relevant actions without moving pinned actions.

Examples:

- Word → Define, Synonyms, Antonyms, Pronounce, Translate, Word family.
- Sentence → Proofread, Translate, Rewrite, Change tone, Explain.
- Paragraph → Summarize, Expand, Shorten, Make bullets, Extract facts.
- Email → Professionalize, Subject, Reply, Summarize, Extract requests.
- Equation → Solve, Explain, Factor, Graph, Convert to LaTeX.
- Amount → Calculate, Percentage, Currency conversion, Format.
- Date → Reformat, Date difference, Time zone, Create reminder text.
- Address → Map preview, Format, Save, Directions.
- URL → Preview, Summarize page, Clean tracking parameters, Save.
- Code → Explain, Debug, Format, Refactor, Document.
- Table → Summarize, Sort, Calculate, Convert to CSV/Markdown.

## 2.5 Keyboard key behavior and gestures

Preserve familiar keys and stable positions: Space, Enter, Backspace, Shift, number toggle, globe/language switch and emoji/accessory controls.

Long-press/gesture affordances (each configurable and with visible alternatives):

- E and other letters expose accents/diacritics and language-specific alternatives.
- Backspace can delete a word or sentence with clear visual preview and adjustable hold behavior.
- Space can open cursor/editing controls or support cursor movement; it must not make ordinary spacebar use unreliable.
- Shift can expose capitalization options or caps lock.
- Omni key can open command palette / Result Window.
- Number/symbol keys expose superscripts, subscripts and specialist characters where relevant.
- Long-press popups remain on screen and do not clip off-screen.
- Include haptic feedback when supported and enabled.
- Configurable long-press delay and gesture sensitivity.
- Avoid accidental invocation and allow reset.
- Every essential action has a visible or accessible alternative.

## 2.6 Typing quality, autocorrect and suggestions

Autocorrect modes:

1. Off.
2. Suggest only.
3. Conservative.
4. Balanced.
5. Aggressive (explicit opt-in).

Additional behavior:

- Autocorrect is distinct from generative rewriting.
- AI must never silently rewrite a sentence.
- Correction Lock: when the user restores a rejected correction, do not immediately reapply the same correction.
- Protect personal names, contacts and user-approved vocabulary.
- Support slang, dialect, informal language, code-switching and custom terms.
- Promote uncertain terms to personal dictionary only after repeated user confirmation or an explicit save.
- Allow undo of autocorrect.
- Show diverse suggestions and avoid repeatedly offering the same rejected candidate.
- Freeze suggestion hit targets during an active touch so suggestions do not move under the user's finger.
- Suggestion row is optional and independently collapsible.
- Calibrate touch geometry based on local error patterns only when user consents; do not unpredictably move visible key positions.
- Support swipe/glide typing as an optional mode, with a non-gesture alternative.
- Support autocapitalization, punctuation spacing, double-space period behavior and configurable smart punctuation.

## 2.7 Editing and navigation controls

- Cursor movement by touch/Space gesture and explicit arrow controls.
- Word/sentence/paragraph selection where the host permits.
- Delete character, word, sentence and selected text.
- Select all where supported.
- Undo and redo.
- Find and replace within available text context.
- Append/prepend text.
- Move selected text where supported.
- Restore an autocorrected word.
- Insert/replace/copy/save/share.
- Respect host-field limitations; never imply that the keyboard has universal access to a complete document.

### Undo/Redo model

Maintain two distinct histories:

1. **Host editing history:** changes the keyboard itself made to the host field through available APIs. Host applications may not expose arbitrary undo history.
2. **Omni operation history:** exact reversible transactions for transformations Omni performed.

Requirements:

- Undo restores exact original text and formatting where available.
- Redo reapplies the exact operation.
- Store before/after snapshots or robust diffs for Omni operations.
- Display a temporary Undo action immediately after rewrite, translate, format, insert, replace or transcription correction.
- Expose Undo/Redo in stable Dock positions and in expanded editing controls.
- Long-press Space may open a compact editing panel containing Undo, Redo, Select, cursor left/right and Delete word.
- More/search must expose Undo/Redo.
- Do not claim universal undo of arbitrary edits in third-party host apps.
- Optional operation-history panel can preview earlier Omni operations; restoring an older operation after subsequent edits requires preview and confirmation to avoid destructive behavior.

## 2.8 App/input-field adaptation

Detect and honor the platform's input type:

- Plain text.
- Email.
- URL.
- Search.
- Numeric.
- Decimal.
- Phone.
- Password/secure entry.
- Code or developer-oriented field where identifiable.
- Math entry where supported.
- Long-form text.
- Messaging/chat.

Password and secure fields must trigger a restricted mode: disable cloud AI, translation, clipboard capture, learned personalization and content telemetry; avoid retaining surrounding text; obey the host's secure-entry signals. Never capture or save passwords automatically.

Support WhatsApp, Telegram, Instagram, TikTok, Gmail, browsers, Notes, Docs, Slack, Discord, code editors and common messaging/productivity apps through a compatibility test matrix. Compatibility is verified per release, not assumed.

---

# 3. OMNI RESULT WINDOW — THE VISUAL HEART OF THE PRODUCT

## 3.1 Universal rule

**Every visual result produced, retrieved, generated, calculated, searched, translated or transformed by Omni must appear in the compact adaptive Omni Result Window immediately above the keyboard whenever the host platform allows.**

Examples include:

- Chatbot answers.
- Explanations and research results.
- Web search results and embedded reading previews.
- Images and image generation previews.
- Calculations and formatted equations.
- Translation output.
- Dictionary results.
- Tables and charts.
- Maps and location previews.
- Audio transcription and playback controls.
- Drawings, handwriting and music notation.
- Document previews and transformation diffs.
- Clipboard history and clip previews.
- Skill execution results.

Do not automatically launch a separate app or browser merely to display an ordinary Omni result. Use embedded/inline renderers in the Result Window when feasible. If a task genuinely needs a larger companion workspace or the platform prevents the required view, provide a clear transition and preserve task state.

## 3.2 Window anatomy

Six conceptual regions, displayed conditionally to save space:

1. **Top bar:** Omni mark, current task/action label, source/privacy indicator, task history, expand, close/collapse.
2. **Context header:** what the user asked or what object is being displayed; source language/target language for translation; current search query, etc.
3. **Content canvas:** specialized, scrollable or interactive result renderer.
4. **Result actions:** Insert, Replace, Copy, Save, Share, Undo, Expand, More, or relevant task-specific controls.
5. **Follow-up/command field:** lets users continue the current task in natural language or by voice/attachment where supported.
6. **Task navigation:** previous/next discussion controls and compact page/history indicator.

Not all six regions must be visible simultaneously. Small tasks should use the smallest possible UI.

## 3.3 Window states

- **Closed:** normal keyboard only; discussion/task preserved.
- **Peek:** compact one-line or small card; quick answer/status.
- **Expanded:** default result display for cards, answers, snippets, search, translations and ordinary visual content.
- **Focus:** largest useful inline area for long documents, maps, charts, images and detailed results while retaining keyboard access when supported.
- **Minimized:** small persistent reopen affordance; state and result preserved.

The window expands when required by content but must not block typing unnecessarily. User can resize/collapse/close. Persist preferred behavior and per-user sizing where the OS permits.

## 3.4 Content renderers

Shared window; specialized components:

- Answer/chat renderer: formatted text, headings, lists, citations, code, math and follow-ups.
- Search renderer: results, snippets, source domains, freshness, previews, image results and embedded reading.
- Calculation renderer: input, expression, solution steps, answer, units and history.
- Language renderer: source/target side-by-side, alternatives, pronunciation, audio and glossary controls.
- Editing renderer: source text, proposed text, inline diff, protected facts and apply controls.
- Visual workspace renderer: image, canvas, charts, diagrams, maps, handwriting, music notation.
- Document renderer: preview, page/section navigation, extracted content and export.
- Clipboard renderer: clip list, search, tags, collections, expiry and batch selection.
- Audio renderer: waveform, play/pause, transcript, speaker markers where available.
- Skill renderer: step progress, permission request, outputs and confirmation.

## 3.5 Universal result actions

Use consistent action labels and placement, when relevant:

- Insert.
- Replace selection.
- Copy.
- Save to Omni Library/Vault.
- Share.
- Export.
- Listen.
- Expand.
- Explain more.
- Retry.
- View sources.
- Undo.
- More.

No action should be decorative. Every visible control must work or be clearly disabled with a reason.

## 3.6 Four-direction interaction — the discussion book

The user wants the Result Window to feel like turning pages in a book.

### Horizontal axis: discussion navigation

- Swipe **right**: previous/older discussion.
- Swipe **left**: next/newer discussion.
- Left arrow control: previous discussion.
- Right arrow control: next discussion.
- While dragging, show a subtle preview of the incoming discussion title/content.
- Use a refined page-slide/edge-shadow transition. A very subtle paper/page effect is acceptable, but never distort text or make the interface slow.
- At the oldest discussion, swiping right applies gentle boundary resistance and does not invent a page.
- At the newest discussion, swiping left opens a **fresh discussion**.
- A fresh discussion starts with no conversational context from the preceding discussion, except explicit user-wide preferences and saved glossary/settings.
- Only one empty fresh discussion is retained. Repeated swipes while it remains blank must not create dozens of empty records.
- Swiping right from a fresh blank page returns to the prior discussion.
- Preserve unsent prompt drafts, attachment drafts, task state, result state, scroll position and window state for each discussion.
- Empty discussions are not persisted as meaningful history until the user submits a prompt or deliberately saves them.
- Provide a visible discussion list/history button, search, rename, pin, archive, delete and export.
- Pinned discussions remain in the library; do not disrupt chronological page-turn order unexpectedly.

### Vertical axis: window presentation

- Swipe/drag **up on the dedicated top handle**: expand the window.
- Swipe/drag **down on the dedicated top handle**: collapse it through Focus → Expanded → Peek → Minimized/Closed.
- Do not use vertical gestures on the content canvas to resize the window. Content vertical movement scrolls the content normally.
- Show a visible grab handle and clear state transition.
- Provide buttons/menu alternatives for every gesture.

### Gesture arbitration

- Define three zones: A) window handle for resize; B) content canvas for content interaction; C) keyboard for typing/keyboard gestures.
- Horizontal navigation begins only on safe non-interactive window surfaces or explicit page-navigation affordances.
- Text selection, map pan, chart inspection, horizontal carousel, table scroll, image zoom and embedded controls take priority over page navigation.
- Use velocity/distance thresholds, touch cancellation and nested gesture arbitration.
- Do not intercept keyboard's swipe typing or system edge gestures.
- Respect reduced-motion settings and haptic preferences.
- Test right-to-left locales; consider logical previous/next semantics and mirror presentation where appropriate without confusing navigation history.

## 3.7 Loading, partial results and errors

- Never present a blank window during long work.
- Show immediate acknowledgement, concise progress and streaming partial result where safe.
- Preserve existing output while refreshing.
- Cancel or pause an operation when user navigates away, with clear state.
- Explain offline, missing model, permission denial, provider error, rate limit and unsupported host field separately.
- Provide retry and alternative local action.
- Do not display fabricated progress or source citations.

## 3.8 Platform reality

The Result Window is an integrated resizable section of the keyboard's own UI, not an unrestricted floating operating-system overlay.

- Android IME owns a system keyboard window and can render a richer adaptive UI, subject to IME lifecycle, insets, screen geometry and OS behavior.
- iOS custom keyboards operate within the extension's permitted input view. Use a resizable keyboard view/controller; do not promise an unrestricted overlay over another app. Use the companion app for larger document/visual work when the extension cannot host it.
- The keyboard must keep a visible way to switch to another keyboard, as required by platform expectations.

---

# 4. OMNI SELECT — UNIVERSAL SELECTION ACTIONS

## 4.1 Purpose

When a user selects accessible text in the host app, surface a context-sensitive action panel in the Omni Result Window. The panel contains recommended actions and a free-form natural-language command field.

## 4.2 Selection behavior

- Read selected text only when the host platform exposes it through supported APIs.
- Preserve source text exactly, including punctuation, whitespace and Unicode.
- Capture minimal context only when available, required and user-permitted.
- If selection is unavailable (app-specific editor, canvas, protected field), provide a user-initiated paste/share/copy-to-Omni fallback.
- Do not inspect arbitrary screen content without permission.
- Support selection of words, phrases, sentences, paragraphs and larger excerpts, subject to host API constraints.
- Provide clear selection-size and truncation handling.

## 4.3 Suggested actions by object/context

### Word
Define, synonyms, antonyms, translate, pronounce, spell, conjugate, etymology, word family, usage examples, register and language learning.

### Sentence
Proofread, translate, rewrite, simplify, clarify, change tone, explain, expand, shorten and generate response.

### Paragraph/document excerpt
Summarize, expand, shorten, make bullets, make table, explain, extract facts, extract names/dates/amounts, rewrite, compare and translate.

### Email
Improve subject, professionalize, soften, make concise, draft reply, identify requests, extract deadlines, translate and format.

### URL
Preview, open safely, summarize page, clean known tracking parameters, extract title, save bookmark and explain domain. Do not declare a URL safe with certainty.

### Address/location
Normalize address, map preview, route/directions, save, format for envelope or form. Do not invent geocoding results.

### Date/time
Parse, reformat, calculate date difference, time-zone convert, generate calendar text, create reminder text. Actual calendar/reminder creation needs a supported integration and explicit permission.

### Number/money
Calculate, percentage, currency conversion, number formatting, rounding and comparison. Live exchange rates require a timestamped external source.

### Equation
Solve, simplify, factor, expand, graph, explain steps, convert to LaTeX/MathML/Unicode and check dimensions where relevant.

### Code
Explain, debug, format, refactor, optimize, document, translate language, generate tests and identify security concerns. Never execute untrusted code without isolation.

### Table/data
Summarize, sort, calculate, validate, transform to CSV/JSON/Markdown, transpose and create chart.

### Message/conversation excerpt
Reply, adjust tone, summarize, translate, make diplomatic, decline politely, apologize, thank, clarify and extract commitments.

## 4.4 Free-form instruction

Always provide “Ask Omni” / “Custom instruction” for supported selection contexts. Users can type or dictate instructions such as:

- “Make this shorter but preserve every important fact.”
- “Translate into Canadian French.”
- “Use an executive tone.”
- “Explain this to a 12-year-old.”
- “Extract every name, date and amount.”
- “Correct grammar without changing my style.”
- “Convert to a Markdown table.”
- “Preserve all numbers and URLs exactly.”
- “Combine translation, shortening and formal tone.”

## 4.5 Recommendation quality

- Show the 3 most relevant actions first by default.
- Show More for the full list.
- Let users pin/hide/reorder suggestions.
- Learn preference locally where possible and with consent.
- Explain why an action is suggested only when helpful.
- Do not turn the selection menu into an advertisement surface.

## 4.6 Transformations and safety

- Preview original and proposed text.
- Highlight changed spans.
- Protect names, amounts, dates, percentages, IDs, URLs, quoted text and user-marked locked spans.
- Show warnings if protected values changed.
- Allow Replace selection, Insert below, Copy, Save, Share and Undo.
- Never replace without explicit user action.
- Provide exact Omni undo transaction.
- For factual claims or external research, show citations/freshness and distinguish inference from source facts.

---

# 5. OMNI TRANSLATE — MULTILINGUAL INPUT AND OUTPUT

## 5.1 Modes

### Mode A: Translate as you type

The user composes in a source language and Omni produces a continuously updated target-language output.

Important implementation detail: do not translate each keystroke independently. Maintain a source draft, detect phrase/sentence boundaries and update a provisional translation incrementally. Stabilize and commit only meaningful segments.

Provide two explicit submodes:

1. **Translation composer:** user types into an Omni-owned source buffer in the Result Window; target language is inserted into the host text field. This avoids sending source text to the recipient's field by mistake.
2. **Translation preview:** user types normally in the host field; Omni displays a separate target preview and only replaces/inserts when the user explicitly commits.

Do not silently send original and translation twice. Never auto-send a message.

### Mode B: Preview translation

- Original remains in the host field.
- Translation appears in the Result Window.
- Actions: Insert translation, Replace original/selection, Copy, Insert both languages, Listen, Edit source and Regenerate.
- Default to preview until the user explicitly enables automatic translated output.

### Mode C: Two-way conversation

- Remember language pair for the active discussion.
- One-tap direction swap.
- Show source and translated text together.
- Preserve source, target and chosen tone in task history.

### Mode D: Translate selected text

Reuse Omni Select. Translate a word, selection, paragraph, clip or supported document excerpt.

### Mode E: Voice translation

Feed speech recognition output into the same translation pipeline. Provide text, audio and translation output based on user-selected mode and platform permissions.

## 5.2 Language behavior

- Auto-detect source language where confidence is adequate.
- User-selected source language.
- Preferred target language.
- Strict language mode.
- Automatic language mode.
- Mixed-language/code-switching mode.
- Regional variants (e.g. French France/Canada, Portuguese Brazil/Portugal, English variants, Spanish variants) as available.
- BCP 47 language tags and Unicode-aware text handling.
- RTL scripts and bidirectional text.
- Script/keyboard layout selector.
- Quick language switching and saved pairs.
- Preserve punctuation, line breaks, emoji, placeholders and formatting when feasible.
- Avoid translating personal names, brand names, identifiers and user-approved glossary terms unless requested.

## 5.3 Translation quality and controls

- Formal, neutral, informal and user-defined tone.
- Preserve original intent and emotional register.
- Idiomatic rather than word-for-word translation by default; offer literal view where helpful.
- Alternative translations for ambiguity.
- Technical and domain glossaries.
- Personal phrasebook and approved terminology.
- Gender, number and grammatical agreement where relevant.
- Transliteration between writing systems where supported.
- Pronunciation/IPA/audio when appropriate.
- Back-translation as a verification aid, clearly labeled as such.
- Confidence/uncertainty indicator when available; never present model confidence as a guarantee of correctness.
- Translation history and searchable saved translations.
- Offline language packs and visible model download/storage controls.

## 5.4 Real-time implementation requirements

- Maintain an immutable source draft and a separate target draft.
- Debounce processing and use incremental segment boundaries; do not create unstable per-character output.
- Use request IDs/version counters so stale responses cannot overwrite newer text.
- Cancel obsolete requests.
- Keep a stable committed prefix and a provisional tail.
- Do not duplicate or reorder text when partial translations arrive.
- Support edit-source → regenerate-target.
- Handle punctuation, sentence completion, paragraph breaks, cursor repositioning and backspace.
- Keep original and translated buffers separate.
- Do not lose text during network change, app switch, keyboard dismissal or model failure.
- If host editor composing/marked text is unreliable, use Result Window preview and explicit insertion.
- No translation work on password/secure fields.

## 5.5 Translation providers/model router

Use an adapter interface; providers are replaceable. Candidate routes:

- Native Apple Translation framework when available for the requested pair and deployment target.
- Google ML Kit on-device translation where supported and licensing/attribution requirements are met.
- Evaluated local model packs.
- Optional cloud translation provider for higher fidelity or specialist languages, with explicit disclosure and permission.

Do not treat a provider's advertised language count as quality evidence. Benchmark every priority language pair, dialect and relevant domain. On-device ML Kit documentation describes 50+ languages but says translation is intended for casual/simple use and warns that non-English pairs may use English as an intermediary. Do not assume equal translation quality across pairs.

Check current provider licensing, attribution, data handling, region availability, latency, offline behavior and commercial rights before adoption. Do not commercially ship research-only/non-commercial models without an appropriate license.

## 5.6 Priority language strategy

Start with a validated set based on user research and practical coverage, likely including English, French, Spanish, Portuguese, German, Arabic, Hindi, Chinese, Japanese and other high-demand languages. Do not make a fixed claim before benchmarking.

Develop a deliberate African-language roadmap, including relevant regional languages and code-switching. Treat datasets as candidate resources, not automatic proof of commercial rights or sufficient quality. Engage native speakers and language communities; obtain rights and consent for all data.

---

# 6. OMNI VOICE — DICTATION, TRANSLATION AND VOICE COMMANDS

## 6.1 Voice modes

1. Voice → text.
2. Voice → translated text.
3. Voice → translated speech.
4. Voice → command/action.
5. Voice note → saved transcript.
6. Audio file/shared recording → transcript, summary and action extraction (within supported app flow).

## 6.2 Voice UX

- Explicit microphone activation only.
- Clear recording indicator, language, elapsed time and stop/pause/cancel controls.
- Live waveform where appropriate.
- Partial transcription in Result Window.
- Correct individual words and regenerate translation.
- Choose source/target language or auto-detect.
- Automatic punctuation and paragraph breaks.
- Commands: “new paragraph”, “delete last sentence”, “undo”, “spell this name”, “insert comma”, “stop recording”.
- Voice command mode must be distinguishable from dictation so spoken content is not accidentally executed as an instruction.
- Confirm consequential actions (send, delete, purchase, external share, reminder creation).
- Support long dictation with chunking, resumability and loss prevention.
- Optional speaker labels/diarization only where technically supported and user-consented.
- Audio retention is off by default after transcription unless user explicitly saves it.
- Show whether audio processing is on-device or external.

## 6.3 Platform constraints and honest fallback

**iOS keyboard extension:** Apple's current custom-keyboard open-access documentation says the keyboard extension itself does not have microphone or speaker access, even though Open Access can add network/shared-container capabilities. Do not attempt unsupported microphone workarounds. Implement:

- Full recording/dictation inside the Omni companion app.
- Native iOS Dictation as a user-driven path in third-party apps, followed by Omni Select translation/editing of resulting text.
- User-initiated share/import of audio or transcript into the companion app.
- Consistent visual language and task continuity, but an explicitly documented iOS limitation.

**Android:** integrate supported microphone permission and speech recognizer in the IME/companion architecture. Check whether on-device recognition is actually available before selecting it. Android's on-device SpeechRecognizer APIs require availability checks; the standard recognizer may use a remote service. Destroy recognizer resources correctly. Handle OEM-specific behavior and lifecycle interruptions.

No background/always-on recording. No hidden recording. No false “offline” label unless the specific recognizer/model is local.

## 6.4 Speech quality and evaluation

- Word error rate by language/accent/noise profile.
- Punctuation and segmentation quality.
- Names/numbers/date/technical term accuracy.
- Voice translation adequacy reviewed by bilingual humans.
- Latency to first partial and final transcript.
- Long-session memory and recovery tests.
- Test quiet speech, fast speech, accents, code-switching, noisy settings and microphone interruptions.

---

# 7. OMNI CLIPBOARD & VAULT

## 7.1 Product concept

The system clipboard is a transient OS transfer mechanism. Omni Clipboard is a user-controlled, encrypted, searchable personal library of saved clips. Do not confuse the two.

The user asked to save as many clips as possible. Implement a scalable collection with **no arbitrary tiny fixed clip count**. Use configurable retention, storage quotas, large-file policies and visible storage usage. Never promise infinite storage.

## 7.2 Capture and platform limitations

- Automatically capture only when supported and permitted by the OS, user setting and active keyboard context.
- Provide explicit Save to Omni, Share to Omni, paste/import and in-app save flows.
- Android IME may access the current primary clip in supported active-IME conditions, but the platform clipboard is not a historical database. Build Omni's own history. Respect background restrictions, sensitive-clip metadata and OS auto-clear behavior.
- iOS pasteboard access is user-mediated and privacy-sensitive. Use explicit paste controls/user actions, share extension/import, and Omni-owned content. Do not promise silent capture of every copy event from every app.
- Explain platform differences in onboarding and settings.

## 7.3 Clip types

- Plain text.
- Rich text/HTML.
- URL/bookmark.
- Email/address/phone (sensitive classification possible).
- Code snippet.
- Table/CSV/JSON.
- Image.
- File/document reference or imported file.
- Audio/transcript.
- Translation.
- Math/equation.
- User note.
- Structured record/template.

## 7.4 Clip metadata

Each clip should support:

- Stable ID.
- Title/name (automatic suggestion and user-editable).
- Original content/payload.
- Content type/MIME type.
- Preview/snippet.
- Created/copied/saved timestamp.
- Last used timestamp.
- Expiration policy and actual expiration timestamp.
- Pinned flag.
- Favorite flag.
- Collection/folder.
- Tags.
- Source app/URL when safely and explicitly available.
- Language metadata.
- Sensitive classification and protection status.
- Duplicate/fingerprint metadata.
- Version/edited state.
- Storage size.
- Sync status.

Automatic titles must not change original clip content. Use deterministic local heuristics first (URL domain/title if available, first meaningful phrase, detected type, date or known template). Optional AI-generated title is user-controlled, preferably local; never upload clip bodies just to name them.

## 7.5 Retention and capacity

Default policies should be user-configurable; sensible initial defaults can be tested with users:

- Recent clips: configurable retention (e.g. 1 hour, 24 hours, 7 days, 30 days, 90 days, 1 year, never).
- Pinned clips: do not expire automatically.
- Templates and saved snippets: retain until manual deletion by default.
- Sensitive clip class: do not auto-capture by default; explicit save requires clear confirmation and secure handling.
- Per-clip custom expiry date/time.
- Per-collection retention policy.
- Storage quota and warnings.
- Large media stored separately from the main database, with thumbnails/previews and lifecycle cleanup.
- Expiry operation is auditable and recoverable within a short trash window where feasible.
- Never automatically expire pinned items unless the user explicitly configures that policy.

## 7.6 Organization and discovery

- Search across title, body, tags, source and OCR/transcript where allowed.
- Full-text search and filters.
- Pinned, Recent, Favorites, Sensitive, Documents, Links, Images, Code, Notes, Translations and user collections.
- User-created folders/collections.
- Tags and bulk tagging.
- Automatic categorization with user override.
- Duplicate and near-duplicate detection.
- Related clips.
- Sort by newest, oldest, recently used, title, type and size.
- Smart collections (e.g. Work, Travel, Finance, Study) with transparent rules.
- Batch selection and batch actions.
- Recently deleted/trash and restore.
- Multi-device sync if user enables it.

## 7.7 Clipboard actions

- Copy/paste.
- Paste plain text/remove formatting.
- Paste rich text.
- Paste as Markdown/HTML/CSV/JSON where applicable.
- Multi-clip selection and ordered batch paste.
- Clip stack for research or project collection.
- Append/prepend to selected text.
- Edit saved clip.
- Rename.
- Translate.
- Proofread/rewrite/summarize.
- Extract names/dates/amounts/tasks.
- Redact sensitive information.
- Compare clips.
- Merge clips into structured notes/documents.
- Create reusable template from clip.
- Share/export selected clips.
- Pin/unpin, tag, move, duplicate, delete, expire now.
- Save current transformed result as a new version; do not overwrite the original silently.

## 7.8 Clipboard stacks and project collections

Allow users to collect multiple clips into a stack such as “Research: Inflation” containing articles, definitions, statistics, copied tables and notes. Then ask Omni to deduplicate, categorize, summarize and combine into a structured document. Keep source provenance for each item and distinguish original copied facts from generated summaries.

## 7.9 Security

- Encrypt saved clips at rest.
- Use separate Vault protection for sensitive items.
- Do not include clipboard content in telemetry, crash logs or analytics.
- Exclude passwords, one-time codes and secure-field contents by default.
- Detect likely secrets and warn before saving/sharing.
- Redact previews on lock screen/notifications.
- Provide app-level lock/biometric protection as optional.
- Local-only mode and explicit sync controls.
- User can export and permanently delete data.

---

# 8. DOCX AND DOCUMENT EXPORT

## 8.1 Supported exports

P0/P1 targets:

- DOCX (genuine Office Open XML Word document).
- PDF.
- TXT.
- Markdown.
- HTML.
- CSV (for tabular data).
- JSON (for structured data).

## 8.2 DOCX workflows

- Export one clip to DOCX.
- Export multiple selected clips to one DOCX.
- Export an entire collection/stack.
- Export a selected text transformation or transcript.
- Preview before save/share.
- Save to local files or invoke system share sheet/document picker.

## 8.3 DOCX formatting controls

- Document title.
- Heading hierarchy.
- Clip titles as headings.
- Original content.
- Optional creation dates, tags, category and source information.
- Page breaks or section breaks.
- Page numbers and headers/footers for larger documents.
- Table of contents when appropriate.
- Images and hyperlinks.
- Tables with appropriate styles.
- Code blocks with monospaced styling.
- Math equations as supported by OOXML/rendering approach.
- Language metadata and correct RTL handling.
- Clean professional, simple or compact templates.

Generate valid `.docx` packages using an appropriate Open XML library or tested package generator. Do not merely rename text/HTML as `.docx`. Test in Microsoft Word and at least one other compatible editor. Preserve Unicode, accents, RTL scripts, tables, images and hyperlinks. Prefer local generation so clip content does not need to be transmitted to a server.

---

# 9. OMNI DICTIONARY, LANGUAGE LEARNING AND WRITING

## 9.1 Dictionary and language tools

For words and phrases:

- Definitions and senses.
- Synonyms and antonyms.
- Pronunciation and IPA.
- Audio pronunciation where permitted.
- Syllabification/stress where supported.
- Conjugation (present, past, perfect, future and relevant language-specific forms).
- Grammar role and inflections.
- Etymology.
- Word family and derivations.
- Collocations and common phrases.
- Register/formality.
- Regional usage and dialect.
- Frequency/level where trustworthy data exists.
- Examples in context.
- Translation and transliteration.
- Personal vocabulary and saved words.
- Spaced repetition/flashcards as an optional learning layer.

Use structured dictionary/licensed lexical data for authoritative definitions and inflection tables wherever possible. Do not use a general LLM as the sole dictionary source.

## 9.2 Writing assistant

- Proofread grammar, spelling and punctuation.
- Improve clarity and coherence.
- Rewrite while preserving meaning.
- Make concise/shorter or expand/longer.
- Change tone: professional, friendly, formal, informal, confident, diplomatic, empathetic, persuasive, academic, simple and custom.
- Simplify for a selected reading level.
- Elaborate or explain.
- Paraphrase.
- Summarize at selectable length.
- Convert prose to bullets/checklist/table.
- Generate title/subject/headline.
- Continue a draft.
- Draft email/message/reply.
- Remove repetition/filler.
- Improve structure and transitions.
- Preserve author's style.
- Grammar-only mode.
- Custom instruction mode.
- Compare versions.
- Highlight every change.

Never silently replace text. Preserve claims, names, figures, dates and references unless the user explicitly authorizes changes.

## 9.3 Personal writing style

Optional, user-controlled style profiles:

- Preferred formality.
- Conciseness.
- Sentence length.
- Regional spelling.
- Preferred terminology.
- Signature phrases.
- Avoided words/phrases.
- Preferred punctuation and formatting.

Store locally by default. Let user inspect/edit/delete profile data. Never infer sensitive attributes.

---

# 10. OMNI MATH, SCIENCE, CALCULATIONS AND CONVERSIONS

- Basic calculator.
- Scientific calculator.
- Expression parsing with clear operator precedence.
- Algebraic equation solving.
- Simplification, factorization and expansion.
- Fractions, ratios and proportions.
- Percentages, discounts, margins and growth rates.
- Statistics and descriptive summaries.
- Unit conversions: length, area, volume, mass, speed, temperature, pressure, energy, power, data/storage and time.
- Currency conversion with source and timestamp.
- Date/time arithmetic and time-zone conversion.
- Loan, interest, repayment and savings calculators.
- Tax/fee calculators with jurisdiction and date clearly specified; never assume tax rate.
- Tip and bill splitting.
- Scientific notation and significant figures.
- Dimensional analysis where feasible.
- Graphing and interactive plots in Result Window.
- Equation recognition from supported handwriting/image inputs.
- Natural-language math, e.g. “two root four”, with ambiguity handling.
- Unicode, LaTeX, MathML and SVG equation rendering.
- Calculation history, pin/save/copy.

Use deterministic math libraries/parsers for calculation, not an LLM's free-form arithmetic. Show assumptions and units. Never silently round or omit important precision.

---

# 11. OMNI SEARCH, RESEARCH, WEB AND KNOWLEDGE

- Natural-language web search.
- Search result cards in the Result Window.
- Source title/domain/snippet and publication date where available.
- Embedded page preview/reader when technically and legally feasible.
- Search across saved clips, notes, discussions, snippets, documents and Skills.
- Explain, compare and summarize search results.
- Extract claims, facts, names, dates, tables and citations.
- Show source freshness and distinguish source data from model inference.
- Open external browser only when required, user-selected or unsupported inline; preserve task and provide return path.
- Do not scrape/redistribute content unlawfully or bypass paywalls/access controls.
- Never fabricate citations or pretend a search happened offline.
- User-visible privacy notice before sending search query/text to an external provider.
- Query minimization: search only the text necessary for the task.
- Search history controls and private session.

## 11.1 Local personal knowledge library

Save:

- Answers.
- Explanations.
- Translations.
- Clips.
- Notes.
- Web bookmarks.
- Documents.
- Calculations.
- Custom Skills.
- Templates.

Support title, tags, folders, collections, search, related items, export and delete. Distinguish local content, imported source content and generated content.

---

# 12. OMNI NOTES, TASKS, MESSAGES AND EVERYDAY PRODUCTIVITY

## 12.1 Notes and capture

- Quick note from keyboard.
- Voice note and transcript.
- Note from selection/clip/result.
- Tags, folders, pins and search.
- Rich text and checklists.
- Markdown.
- Attachments where supported.
- Auto-title suggestions.
- Convert note to message/email/report/document.
- Export/share.
- Optional reminder text generation.

## 12.2 Task extraction and organization

- Extract tasks from selected text, copied email, meeting notes or transcript.
- Identify action, owner, due date and status only when present or user-confirmed.
- Generate checklists.
- Prioritize with user input; do not invent deadlines.
- Convert to task text or integrate with supported task/calendar provider after explicit authorization.
- Track in Omni local task list as an optional capability.

## 12.3 Communication tools

- Smart replies from selected message text.
- Tone-matched replies.
- Professional, concise, warm, diplomatic and assertive replies.
- Polite refusal.
- Apology.
- Thank-you and appreciation.
- Congratulations and well-wishes.
- Follow-up reminders/drafts.
- Email composer and subject generator.
- Email signatures.
- Message templates.
- Reusable snippets and dynamic placeholders.
- Voice reply composer.
- Conversation excerpt summarization.
- Translation preserving intended tone.

## 12.4 Work/professional tools

- Meeting notes/minutes formatter.
- Action-item extractor.
- Report writer.
- Proposal generator.
- Invoice line/description helper.
- Quotation text generator.
- CV/resume improvement.
- Cover letter and job application answer assistance.
- Table generator.
- CSV/JSON/Markdown conversion.
- Text expansion shortcuts.
- Signatures and reusable blocks.
- Structured document compilation from clips.

## 12.5 Templates and snippets

- User-defined abbreviations such as `/address`, `/signature`, `/meeting`, `/invoice`.
- Dynamic fields: current date, name, company, phone, email, amount, reference, deadline and other user-defined variables.
- Preview before insertion.
- Personal and team snippets.
- Variables validated before insertion.
- Versioning and import/export.

---

# 13. OMNI FINANCE, SHOPPING, TIME AND TRAVEL UTILITIES

## 13.1 Everyday money tools

- Percentage, discount, markup, margin and commission calculator.
- Currency converter with timestamp and source.
- Price comparison when current product data is available.
- Loan and repayment estimator.
- Compound/simple interest calculator.
- Savings goal calculator.
- Tax scenario calculator with jurisdiction, effective date and assumptions explicitly shown.
- Bill splitter and tip calculator.
- Expense/receipt text extraction from user-provided image/file.
- Budget formatting and category organization.
- Invoice/quotation wording and structured export.

Do not present a tax/financial estimate as professional advice or a verified current legal obligation. Display inputs and assumptions.

## 13.2 Time and date

- World clock.
- Time-zone converter.
- Meeting time comparison.
- Date difference and day count.
- Add/subtract dates.
- Date format conversion.
- Countdown and deadline helper.
- Calendar event text builder.
- Reminder text builder.
- Localization-aware formats.

## 13.3 Travel and navigation

- Address parsing/formatting.
- Map preview and directions through supported map providers.
- Travel phrasebook.
- Translation of user-provided menu/sign/photo.
- Itinerary extraction from copied/selected text.
- Flight/hotel/booking information organizer.
- Packing list builder.
- Travel message composer.
- Currency/unit conversion.
- Time-zone assistance.

Do not infer live location unless the user grants it. Do not invent routes, prices, schedules or availability.

---

# 14. OMNI MEDIA, VISUAL INPUT AND CREATION

## 14.1 Screen Lens / contextual capture

Concept: user circles/selects something visible on screen and asks Omni about it.

Capabilities may include:

- Explain visible text/image.
- Extract text.
- Translate.
- Identify UI text/controls.
- Summarize a visible passage.
- Interpret chart/table.
- Save selected information.

Platform constraints:

- Android screen capture requires supported MediaProjection flow, explicit user consent and current foreground-service/lifecycle rules; re-consent requirements apply on current Android versions.
- iOS third-party keyboards cannot freely inspect the entire host screen. Use explicit user-provided screenshots, share-sheet, companion app or supported OS capture workflow.
- No silent screen recording or capture.
- Explain exactly what image/screen region is sent to a cloud model.

## 14.2 OCR and images

- OCR from explicitly provided images.
- Image description and Q&A.
- Text extraction from screenshots/photos.
- Translate recognized text.
- Extract tables/receipts/forms.
- Alt-text generation.
- Image crop/rotate and user-controlled selection.
- Image generation/editing only where supported and explicitly initiated.
- Result preview in Omni Result Window.

## 14.3 Drawing and handwriting

- Canvas accessible within Result Window/companion workspace.
- Stylus/finger drawing, pressure and timestamp where supported.
- Handwriting-to-text.
- Handwriting-to-equation.
- Diagram/shape recognition.
- Signature capture and export.
- Sticky-note/whiteboard sketch.
- Stroke editing and undo.
- Convert output to text, SVG, PNG or supported structured format.

## 14.4 Music tools

- Music notation input and display.
- Chord recognition/lookup where supported.
- Rhythm and note entry.
- Music handwriting recognition as a research feature.
- MusicXML and MIDI import/export where licensed libraries permit.
- Audio rendering/playback only for original/user-provided or appropriately licensed material.
- Preserve distinction between generated/original content and copyrighted source material.

## 14.5 Audio tools

- Voice note.
- Transcription.
- Translation.
- Summarization.
- Speaker segmentation where available and consented.
- Extract tasks and decisions.
- Timestamps.
- Playback and transcript synchronization.
- Save transcript/audio separately with clear retention choice.

---

# 15. ACCESSIBILITY AND INCLUSIVE DESIGN

Support:

- Larger keys and controls.
- Adjustable keyboard height/width.
- One-handed left/right layouts.
- Thumb reach and reduced-reach layout.
- Floating keyboard/tablet/foldable layouts where platform supports them.
- Landscape and split keyboard behavior where supported.
- High contrast.
- Light/dark/system themes.
- Screen-reader semantics and logical focus order.
- Dynamic type/text scaling.
- Dyslexia-friendly options (spacing/font choices without overstating efficacy).
- Reduced motion.
- Haptics on/off and intensity where supported.
- Visual feedback alternative to haptics.
- Motor filtering/debounce and adjustable touch sensitivity.
- Simplified mode.
- Voice input where platform allows.
- RTL and bidirectional layout.
- Non-gesture alternatives for all essential functions.
- Sufficient touch target sizes and spacing.
- No information conveyed by color alone.

Gesture-heavy navigation must be usable through buttons/accessibility actions. WCAG 2.2 includes requirements concerning dragging alternatives and minimum target size for web content; use those as useful design targets, while also following native platform accessibility standards.

---

# 16. PERSONALIZATION AND APPEARANCE

- Light, dark and system theme.
- Keyboard themes and user color schemes.
- Key shapes, borders, shadows and backgrounds.
- Background opacity where legibility remains acceptable.
- Key sound and haptic settings.
- Font choices within the keyboard UI.
- Note: keyboard cannot force a font in arbitrary host applications. It can affect its own UI and generated content where the destination supports styling.
- Key size, spacing, row spacing, radius, height and width.
- Toolbar density and action ordering.
- Suggestions row visibility.
- Per-language layout and preferences.
- Per-app preferences where platform signals support them and privacy allows.
- Left/right hand profiles.
- Landscape/tablet/foldable behavior.
- Backup/export of settings.
- Reset-to-default.

### Proposed visual identity direction

Working brand: **OmniType**. Product signature: **Type. Think. Do.**

Design direction: confident, intelligent, clear, modern and approachable. Use a distinctive input/cursor/open-space symbol that can function as app icon, toolbar mark and keycap. Avoid a generic infinity-loop or translation-only visual metaphor unless user research establishes it as distinctive. The visual identity direction previously explored included deep ink/navy, warm ivory, signal lime, jade and electric blue accents. Treat the exact logo, palette and typography as a design-system task to validate, not as an already finalized trademark system.

UI design principles:

- Keyboard-first and high legibility.
- Compact, adaptive Omni Result Window.
- Clear hierarchy and consistent action surfaces.
- Use motion sparingly and purposefully.
- Keep keyboard key locations stable.
- Avoid excessive glow/glass effects that reduce contrast or text readability.
- Every state must look coherent in light/dark themes.
- Create tokens for color, typography, spacing, radius, elevation, key sizing and motion.

---

# 17. OMNI SKILLS AND AUTOMATION PLATFORM

## 17.1 What a Skill is

A Skill is a reusable, permission-declared workflow combining objects, actions, tools and transformations. It may be built-in, personal, team-shared or third-party.

Examples:

- Select text → Translate to French → Make formal → Copy.
- Select email → Summarize → Extract tasks/deadlines → Create checklist.
- Copy clips → Deduplicate → Organize by topic → Compile DOCX.
- Dictate French → Translate English → Improve tone → Insert.

## 17.2 Skill capabilities

- Natural-language creation of personal Skills.
- Visual step-by-step builder for advanced users.
- Variables and placeholders.
- Conditional branches.
- Multiple outputs.
- Error handling and retry.
- Undo/rollback where possible.
- Local-only/cloud-required declarations.
- Explicit network, microphone, location, file and external-service permissions.
- Import/export and versioning.
- Personal, team and marketplace catalogs.

## 17.3 Skill manifest

Each Skill manifest must declare:

- ID, name, version, description, author and license.
- Input object types and schema.
- Output object types and schema.
- Permissions/capabilities required.
- Local/offline capability.
- Network endpoints or provider needs.
- Data retention and memory behavior.
- Execution limits (time, memory, output size).
- Supported platforms.
- Locale/language support.
- Dependency list and hashes/signatures.
- Minimum Omni runtime version.

## 17.4 Third-party Skills security

- Do not execute arbitrary third-party native code inside the keyboard process.
- Prefer a sandboxed declarative workflow or WASM/WASI runtime with explicit host capabilities.
- Require code/package signing, integrity verification, dependency review, resource limits and revocation.
- Treat all Skill input/output as untrusted.
- No ambient network, filesystem, clipboard, microphone, location or host-app access.
- Ask for least-privilege permissions at time of use and show why they are needed.
- Provide Skill review, reporting, updates and uninstall controls.
- Marketplace moderation and security review are required before public distribution.

---

# 18. TEAM AND ENTERPRISE CAPABILITIES

Later-phase capabilities:

- Shared team snippets/templates.
- Shared glossary and approved translations.
- Team terminology and brand voice.
- Shared Skills/workflows.
- Shared document templates.
- Team knowledge collections.
- Admin policy and permission controls.
- SSO and enterprise identity.
- Managed device configuration where platform supports it.
- Team data retention policies.
- Audit logs for administrative events, not raw keystrokes.
- Role-based access control.
- Organization-specific language packs and vocabulary.
- Secure collaboration on selected documents or notes.
- E2EE collaboration where practical; do not claim E2EE if server can access plaintext.

---

# 19. TECHNICAL ARCHITECTURE — RECOMMENDED DEFAULT

The implementing agent must inspect the actual repository first and adapt. The following is the preferred greenfield architecture, not permission to ignore an existing good codebase.

## 19.1 Platform-native keyboard shells

### Android

- Kotlin.
- `InputMethodService`.
- `InputConnection` for editing and composing text.
- `EditorInfo`/inputType adaptation.
- Native Views/Canvas or appropriately lightweight UI for the keyboard hot path.
- Compose for companion app/settings/workspaces where appropriate.
- Respect IME lifecycle, configuration changes, window insets, process death and OEM differences.

### iOS

- Swift + UIKit for `UIInputViewController` keyboard extension and latency-sensitive keyboard UI.
- SwiftUI for companion app/settings/richer workspaces where appropriate.
- `UITextDocumentProxy` for supported text interactions.
- App Group/shared container only with proper permissions and data design.
- RequestsOpenAccess only when justified; basic keyboard must remain useful without it.
- Never assume the extension can use microphone/speaker or arbitrary host screen context.

Do not use Flutter/React Native as the core system keyboard implementation. Cross-platform frameworks may be used for a web/admin surface or non-keyboard tools only if justified.

## 19.2 Shared core

Prefer Rust for shared deterministic logic where it materially helps:

- Unicode/text normalization.
- Tokenization and segmentation.
- Language and script metadata.
- Object schemas and serialization.
- Intent/action contracts.
- Math parsing and deterministic calculation helpers.
- Clipboard metadata/search adapters.
- Privacy rules and policy decisions.
- Skill manifest validation.
- Workflow execution core.
- Sync protocol and conflict resolution.
- Shared ranking logic.

Use UniFFI (or a currently supported equivalent) to expose Rust APIs to Swift and Kotlin. Verify the current state of bindings/toolchain. Do not force Rust into code that is simpler and safer natively.

## 19.3 Runtime modules

- Context Engine.
- Object Engine.
- Intent Engine.
- Action Engine.
- Tool Router.
- Skill Runtime.
- Permission Engine.
- Model Router.
- Memory Router.
- Privacy/Disclosure Engine.
- Result Renderer protocol.
- Transaction/Undo Engine.
- History/Discussion Manager.
- Sync Engine.
- Telemetry scrubber.

## 19.4 Object model

First-class object types:

- Text.
- Selection.
- Word.
- Sentence.
- Paragraph.
- Document.
- Number.
- Money.
- Date.
- Time.
- Location.
- Person.
- Contact reference.
- URL.
- Equation.
- Code.
- Table.
- Chart.
- Image.
- Audio.
- Transcript.
- Video reference.
- Music/notation.
- Drawing.
- Note.
- Task.
- Event.
- Clip.
- Collection.
- Search result.
- Translation.
- Skill/workflow.

Every object has stable identity, type, payload/schema, provenance, privacy label, creation/update times and permitted actions.

## 19.5 Action vocabulary

Use a typed action catalog (extend as needed):

`UNDERSTAND`, `FIND`, `SEARCH`, `DEFINE`, `EXPLAIN`, `ANALYZE`, `CHECK`, `VERIFY`, `CREATE`, `GENERATE`, `TRANSFORM`, `CONVERT`, `CALCULATE`, `SOLVE`, `COMPARE`, `TRANSLATE`, `TRANSCRIBE`, `PRONOUNCE`, `EXTRACT`, `CAPTURE`, `EDIT`, `FORMAT`, `ORGANIZE`, `SAVE`, `REMEMBER`, `SHARE`, `INSERT`, `REPLACE`, `APPEND`, `PREPEND`, `DELETE`, `ACT`, `AUTOMATE`, `UNDO`, `REDO`, `EXPORT`, `IMPORT`, `PLAY`, `READ_ALOUD`, `ROUTE`, `SUMMARIZE`, `PROOFREAD`, `EXPAND`, `SHORTEN`, `REWRITE`.

Actions require typed input/output schemas, permission requirements, network/local declaration, reversibility declaration and result renderer metadata.

## 19.6 Local model/tool routing

Order of preference:

1. Deterministic local operation (calculator, format, unit conversion, local dictionary lookup, text template, local search).
2. Specialized on-device ML/model.
3. Platform-native service.
4. Optional cloud model/provider only if necessary and user-authorized.
5. Web search/external integration when requested and disclosed.

No synchronous network on the normal typing path. Model downloads are explicit, signed, versioned and removable. Show storage usage and model availability.

Candidate runtime categories (validate licenses and device support):

- ONNX Runtime Mobile for suitable cross-platform inference.
- Core ML/Vision/Speech/Translation on Apple platforms where APIs match the task.
- ML Kit/LiteRT on Android where suitable.
- Local LLM runtime (e.g. llama.cpp) only after device/memory/latency testing and license review.
- Local ASR/TTS models only after language-quality and commercial-license review.

Do not try to force all model classes into one runtime.

## 19.7 Local database

Use SQLite for:

- Preferences/settings.
- Personal dictionary/glossary.
- Clipboard metadata and content where appropriate.
- Notes/snippets.
- Discussions and task metadata.
- Skill manifests.
- Operation/undo metadata.
- Local search indexes.
- Translation history if enabled.

Use FTS5 or a suitable platform full-text engine for on-device search. Encrypt sensitive content and consider a logically separate Vault database/store. Large media should be stored as separate encrypted files/blobs, not oversized database rows.

## 19.8 Backend (only where needed)

Suggested services for a greenfield backend:

- Auth/account/device management.
- Encrypted sync relay/storage.
- Team/enterprise management.
- Subscription/billing entitlement.
- Optional privacy gateway for external web/search providers.
- Skill registry/marketplace.
- Model/language pack distribution metadata.
- User-requested cloud inference gateway (with strict retention policy).

Possible stack: Go services, PostgreSQL for account/device/team/billing/metadata, S3-compatible object storage for ciphertext, Redis only where a measured need exists, REST externally and gRPC internally if useful. These are defaults, not hard requirements.

Backend should not store plaintext clipboard, private notes or discussion content when E2EE design is intended. Metadata minimization is essential because metadata can still reveal sensitive patterns.

## 19.9 Sync architecture

- Local-first operation log.
- E2EE for user content.
- Per-device keys and key rotation.
- Deterministic conflict resolution for single-user data.
- Consider CRDTs only for collaboration features that require concurrent shared editing.
- Offline queue and retry.
- Visible sync status.
- Remote wipe/account-device revocation.
- Export/deletion semantics.
- Test device clock skew and duplicated/reordered events.

## 19.10 Suggested monorepo structure

Adapt to existing repo; possible greenfield layout:

```text
/apps
  /ios-app
  /ios-keyboard
  /android-app
  /android-ime
  /web
  /admin
/core
  /rust
  /schemas
  /protocols
/models
  /registry
  /language-packs
/skills
  /built-in
  /examples
/backend
  /auth
  /sync
  /teams
  /billing
  /search-gateway
  /skill-registry
/infra
  /terraform
  /docker
  /monitoring
/docs
  PRODUCT_SPEC.md
  ARCHITECTURE.md
  PLATFORM_LIMITATIONS.md
  PRIVACY_DATA_MAP.md
  SECURITY.md
  QA_PLAN.md
  ROADMAP.md
  /DECISIONS
```

Use Protobuf or equivalent typed contracts for cross-process/network APIs; JSON Schema for Skill manifests and object/action validation where useful.

---

# 20. PRIVACY, SECURITY AND TRUST

## 20.1 Privacy promise

Do not use an absolute “100% private” or “nothing ever leaves your device” promise if live cloud AI, web search, weather, exchange rates, sync or third-party services exist.

Use precise modes:

- **Offline/local mode:** supported operations remain on-device; no external query.
- **Private mode:** disable cloud processing and avoid retaining current task beyond configured needs.
- **Cloud-assisted mode:** clearly identify which content is sent to which provider and for what operation.
- **Sync mode:** explain E2EE status and what metadata the service can see.
- **Sensitive-field mode:** reduce capabilities and retain nothing.

## 20.2 Data classification

- Public/non-sensitive.
- Personal.
- Sensitive.
- Highly sensitive/credential.

Use content and field context to disable unsafe actions. Never infer health, political, religious or other sensitive user attributes for personalization.

## 20.3 Required controls

- Per-feature network permissions.
- Clear cloud/local indicator in Result Window.
- User-initiated microphone/camera/screen capture only.
- Per-app restrictions where supported.
- Password/secure field detection.
- Exclude raw text from analytics.
- No ad targeting from typing behavior.
- User data export and deletion.
- Clipboard retention and clear-all controls.
- Local-only dictionary/glossary.
- E2EE sync if cloud content sync is offered.
- Secure key storage with platform Keychain/Keystore support.
- TLS for network traffic.
- Audited cryptographic libraries and protocol review.
- Key rotation, device revocation and backup/recovery strategy.
- Permission audit for third-party Skills.
- Dependency/SBOM and vulnerability management.
- Security incident and disclosure process.

## 20.4 Logging and analytics

Allowed by default only in aggregate/minimized form:

- Crashes without user content.
- Latency measurements.
- Feature invocation counts without text payloads.
- Model version and performance metrics.
- Opt-in usability telemetry.

Never log raw typed content, selected text, prompts, clipboard bodies, audio, screenshots, passwords, private URLs or document contents. Scrub crash reports and breadcrumbs. Provide telemetry opt-out.

## 20.5 Trust UI

Privacy dashboard should show:

- What is processed locally.
- What requires network.
- Last external operation and provider.
- Current permissions.
- Model downloads.
- Clipboard/notes retention.
- Sync state and encryption model.
- Delete/export controls.
- App-specific restrictions.
- Private/offline mode.

---

# 21. RELIABILITY, PERFORMANCE AND PRODUCT QUALITY TARGETS

The following are initial engineering targets, not existing measured results. Benchmark on a defined representative device fleet and revise based on evidence.

- Keyboard first usable p95: < 200 ms where platform lifecycle permits.
- Local suggestion latency p95: < 75 ms target on reference devices.
- Key visual response: within one 60 Hz frame where feasible.
- No synchronous network dependency for ordinary typing.
- Crash-free sessions target > 99.9% after stabilization.
- Zero lost committed characters in supported test scenarios.
- Zero unrequested text replacements.
- AI/network operations never block core keyboard input.
- Window state transitions feel responsive and do not cause layout jumps.
- Avoid keyboard process memory growth and extension termination.
- Predictable memory budget; large models remain in companion/background service where possible.
- Resource limits for Skills and media processing.

## 21.1 Typing lab

Create a Keyboard Lab with synthetic and consented human typing sequences measuring:

- Character/word error rate.
- Autocorrect accuracy and false correction rate.
- Suggestion acceptance and dismissal.
- Swipe typing accuracy.
- Touch latency and geometry errors.
- Language switching errors.
- Code-switching behavior.
- Accented character access.
- Long-text stability.
- Keyboard resizing and orientation behavior.

## 21.2 Feature evaluation

- Translation quality by language pair/domain/dialect.
- ASR word error rate and semantic preservation.
- Proofreading false-positive rate.
- Rewrite meaning preservation.
- Numeric/name/date/URL protection.
- Clipboard loss/expiry correctness.
- DOCX structure and rendering compatibility.
- Search freshness and citation validity.
- Result Window gesture conflicts.
- Accessibility task completion.

---

# 22. TESTING AND ACCEPTANCE CRITERIA

## 22.1 Keyboard fundamentals

- Can type, delete, move cursor, capitalize, switch layouts and enter punctuation in supported fields.
- Correctly adapts to email/URL/number/password/search fields.
- Can switch to system keyboard.
- Core typing works without network, account or full-access permission.
- App background/foreground, rotation, interruption and process restart do not lose committed text.

## 22.2 Result Window

- Every Omni-produced visual result is displayed inline above keyboard when supported.
- Peek/Expanded/Focus/Minimized transitions work.
- Handle drag does not conflict with content scroll.
- Horizontal page navigation works with gestures and arrow alternatives.
- Swiping left from newest opens one clean discussion.
- Swiping right returns to previous discussion.
- Blank-page repeated swipe does not generate infinite empty pages.
- Draft and scroll position restore exactly.
- Interactive content gestures do not trigger page navigation.
- Reduced-motion and accessibility alternatives work.

## 22.3 Selection and transformations

- Suggested actions adapt to content category.
- Custom instruction accepts natural language.
- Original remains recoverable.
- Diff preview works.
- Replace requires user confirmation/action.
- Undo restores exact original text.
- Password fields suppress content actions.
- Unsupported host selection displays clear fallback.

## 22.4 Translation

- Source and target buffers remain separate.
- Incremental updates do not flicker, duplicate or reorder segments.
- Old requests cannot overwrite newer text.
- Editing source regenerates correct target.
- Offline model state is accurate.
- Translation quality benchmark meets release threshold for advertised language pairs.
- User can copy/insert/replace/listen/save.
- No translation auto-send.

## 22.5 Voice

- Explicit recording state and permissions.
- Pause/resume/stop/cancel.
- iOS keyboard does not claim unsupported microphone access.
- Android on-device capability checked before offline promise.
- Long-session loss/recovery test.
- Correct language/partial result state.
- No recording without user activation.

## 22.6 Clipboard

- Multiple clips stored and searchable.
- Title edit and auto-title work without modifying content.
- Pinned clips do not expire unexpectedly.
- Per-clip expiry and default expiry work.
- Sensitive data excluded by default.
- Batch selection/merge/export functions.
- iOS explicit import/paste/share path works.
- Android current-clip ingestion path respects OS restrictions.
- Delete, restore and clear-all work.

## 22.7 DOCX

- One and multiple clips export.
- Unicode, accented text, RTL, headings, tables, links and images tested.
- Generated DOCX opens in Microsoft Word and another compatible editor.
- File share/save works.
- Export is local unless user explicitly chooses cloud processing.

## 22.8 UX/accessibility

- “Find calculator” task achievable quickly without training.
- “Translate selected text” task is discoverable.
- “Find saved clip by title/content” works.
- “Undo last Omni transformation” obvious.
- Essential functions accessible without gestures.
- Screen-reader navigation is logical.
- Touch targets and contrast adequate.
- Text scales and RTL layout work.

---

# 23. ROADMAP AND DELIVERY STRATEGY

Do not attempt to ship every P2 capability in the first build. Establish a dependable platform and add capability in vertical slices.

## Phase 0 — Repository and platform foundation

- Repository audit, build pipelines, coding standards and architecture.
- Native keyboard shells.
- Keyboard lifecycle and field adaptation.
- Basic typing and key layout.
- Local storage and typed contracts.
- Minimal companion app/settings.
- Result Window shell and Omni Dock.
- Basic privacy/permission/onboarding.
- CI, unit/UI tests and device matrix.

**Exit gate:** keyboard is usable as a normal keyboard and passes core platform tests.

## Phase 1 — Core Omni experience

- Two-layer suggestion + Omni Dock.
- Result Window states and universal renderer contract.
- Discussion history/book navigation and fresh-discussion behavior.
- Basic text editing and Undo/Redo for Omni operations.
- Omni Select and contextual actions.
- Local dictionary/basic writing transformations.
- Calculator and deterministic converters.
- Local clipboard database, manual save/import, names, retention, pinning and search.
- Export DOCX for stored clips.
- Privacy dashboard and no-content telemetry rules.

**Exit gate:** everyday keyboard + core intelligence + clipboard + document export are demonstrably usable.

## Phase 2 — Multilingual and voice

- Translation preview and composer modes.
- Priority language packs/providers.
- Translation glossary and user preferences.
- Android voice dictation/translation, with on-device availability checks.
- iOS companion-app voice and native dictation integration.
- Text-to-speech/pronunciation where supported.
- Mixed-language handling after measured validation.

**Exit gate:** supported language pairs meet documented quality and privacy thresholds.

## Phase 3 — Productivity suite

- Rich clipboard stacks and batch tools.
- Notes, templates, snippets and task extraction.
- Email, meeting and document workflows.
- Research/search and source-aware summarization.
- Image/OCR and file import.
- More exports and document compiler.
- Advanced math, charts and visual workspace.

## Phase 4 — Personal knowledge and automation

- Personal Skills builder.
- Multi-step workflows.
- Local knowledge library and semantic retrieval where justified.
- Cross-device E2EE sync.
- Team snippets and terminology foundations.

## Phase 5 — Platform ecosystem

- Sandboxed third-party Skills.
- Marketplace and revenue share.
- Enterprise administration.
- Advanced screen/visual context workflows within platform rules.
- Specialist language packs and underserved language partnerships.
- Advanced music/handwriting/media tools.

Each phase requires a release gate, performance/security review, user testing and updated platform compatibility docs.

---

# 24. BUSINESS MODEL AND PRODUCT ECONOMICS

Potential model:

### Free

- Excellent core keyboard.
- Basic suggestions/autocorrect.
- Essential local tools.
- Basic selection actions.
- Limited but useful local clipboard.
- Basic translation or a defined starter allowance, subject to model licensing/cost.

### Premium subscription

- Advanced AI writing and transformations.
- Extended translation/cloud usage.
- Advanced voice where platform supports it.
- Enhanced Vault, sync and backup.
- Premium themes and personalization.
- Advanced document and workflow tools.
- More powerful Skills.

### Optional usage credits

Only for expensive, clearly optional cloud operations. Show cost before use or use transparent quotas. Do not make basic typing or essential local tools credit-dependent.

### Marketplace

- Paid Skills, themes, specialist language packs and templates.
- Transparent revenue share.
- Review and security controls.

### Teams/enterprise

- Shared Skills, snippets, terminology and policies.
- Admin controls, SSO and managed deployment.

**Never monetize typed content by selling it, using it for advertising profiles or sharing it with advertisers.** This would undermine the core privacy proposition.

Pricing, willingness to pay and cost model require separate current market research and should not be invented.

---

# 25. RISKS AND MITIGATIONS

| Risk | Mitigation |
|---|---|
| Keyboard becomes overloaded | Progressive disclosure, stable Dock, contextual actions, search |
| Keyboard typing latency | Native hot path, local suggestions, no network dependency |
| iOS and Android diverge | Shared interaction contract, platform-specific implementation/fallbacks |
| iOS microphone restriction | Companion app/native Dictation path; no unsupported workaround |
| iOS clipboard permission friction | Explicit Paste/Share/Save to Omni; clear explanation |
| Android clipboard/OEM variance | Capture current clip only when allowed; internal history; device testing |
| Translation instability | Source/target buffers, segment stabilization, preview/commit |
| Translation mistranslates meaning | Benchmark, glossary, alternative, uncertainty and user review |
| AI changes facts | Protected spans, diff, warnings and undo |
| Sensitive text leaks | Local-first, field detection, explicit external consent, zero-content logs |
| Result Window gestures conflict | Dedicated handle/zones, nested gesture arbitration, button alternatives |
| Clipboard storage grows | User quotas, retention, pinned protection, large-file storage strategy |
| DOCX incompatibility | OOXML validation and cross-editor test suite |
| Third-party Skill abuse | Sandbox, manifest, least privilege, signatures and review |
| Model licenses prohibit sale | License audit/SBOM before shipping |
| Feature scope becomes unmanageable | P0/P1/P2 roadmap and vertical slices |
| Cloud providers change policy | Provider adapters, legal review, fallback/local modes |

---

# 26. REQUIREMENT TRACEABILITY — MASTER FEATURE INVENTORY

This checklist is intended to prevent feature omissions. The implementing agent must import it into issue tracking or a machine-readable feature matrix and maintain status for every item.

## Keyboard core

- [ ] Excellent native keyboard.
- [ ] Multilingual layouts and language switch.
- [ ] Suggestions layer.
- [ ] Independent suggestions collapse.
- [ ] Omni Dock layer.
- [ ] Independent Dock collapse.
- [ ] Configurable Dock density.
- [ ] Pinned stable actions.
- [ ] Recent unpinned actions.
- [ ] Searchable More/action drawer.
- [ ] Contextual suggestions without pinned reordering.
- [ ] Autocorrect modes.
- [ ] Correction Lock.
- [ ] Personal dictionary/names protection.
- [ ] Slang/dialect/code-switching.
- [ ] Undo autocorrect.
- [ ] Swipe typing (optional).
- [ ] Long-press alternates.
- [ ] Word/sentence delete.
- [ ] Cursor movement.
- [ ] Customizable geometry/touch calibration.
- [ ] One-handed/floating/tablet/landscape layouts.
- [ ] Field type adaptation.
- [ ] Password-safe mode.
- [ ] Keyboard switch support.

## Result Window

- [ ] Above-keyboard integrated window.
- [ ] All Omni visual output uses it when feasible.
- [ ] Top/context/content/actions/follow-up/navigation regions.
- [ ] Closed/Peek/Expanded/Focus/Minimized states.
- [ ] Independent content scroll.
- [ ] Dedicated vertical resize handle.
- [ ] Swipe up expansion.
- [ ] Swipe down collapse.
- [ ] Swipe right previous discussion.
- [ ] Swipe left next discussion.
- [ ] Previous/next arrow controls.
- [ ] Fresh discussion after newest page.
- [ ] No infinite blank pages.
- [ ] Page-turn transition and preview.
- [ ] Preserve draft, scroll, task and result state.
- [ ] Context isolation between discussions.
- [ ] Discussion history, rename, pin, archive, delete and search.
- [ ] Accessibility alternatives/reduced motion.
- [ ] Specialized renderers for all content types.
- [ ] Loading/partial/error/retry states.
- [ ] One-step return to typing.

## Editing and selection

- [ ] Selected-text actions.
- [ ] Word-level recommendations.
- [ ] Sentence-level recommendations.
- [ ] Paragraph/document recommendations.
- [ ] Email/message recommendations.
- [ ] URL/address/date/number/equation/code/table actions.
- [ ] Free-form custom instruction.
- [ ] Chained transformations.
- [ ] Saved personal Skills.
- [ ] Original/proposed diff.
- [ ] Protected names/numbers/dates/URLs.
- [ ] Insert/Replace/Copy/Save/Share.
- [ ] Exact Omni undo/redo.
- [ ] Host API limitation fallback.

## Translation and languages

- [ ] Translate as you type.
- [ ] Translation composer with separate source buffer.
- [ ] Preview mode.
- [ ] Two-way conversation.
- [ ] Selected-text translation.
- [ ] Voice translation.
- [ ] Auto language detection.
- [ ] Strict/Automatic/Mixed modes.
- [ ] Span-level code-switching.
- [ ] Regional variants.
- [ ] Formality/tone control.
- [ ] Glossary and protected names.
- [ ] Alternatives for ambiguity.
- [ ] Transliteration.
- [ ] Pronunciation/IPA/TTS where supported.
- [ ] Offline language packs.
- [ ] Source/target separation.
- [ ] Stable segment updates/no duplication.
- [ ] Provider routing and licensing review.
- [ ] Language-pair benchmarks.
- [ ] African/regional language research path.

## Voice

- [ ] Voice-to-text.
- [ ] Voice-to-translation.
- [ ] Translation-to-speech.
- [ ] Voice commands.
- [ ] Dictation/command separation.
- [ ] Live partial transcript.
- [ ] Waveform/recording state.
- [ ] Pause/resume/stop/cancel.
- [ ] Punctuation/paragraph commands.
- [ ] Correct transcript words.
- [ ] Long dictation recovery.
- [ ] Speaker separation where supported.
- [ ] Voice note save/transcript.
- [ ] Audio summary/task extraction.
- [ ] Explicit recording/privacy disclosure.
- [ ] iOS supported fallback.
- [ ] Android on-device availability check.

## Clipboard and Vault

- [ ] Multiple clips/no arbitrary tiny limit.
- [ ] Configurable capacity/storage warning.
- [ ] Per-clip expiry.
- [ ] Default retention settings.
- [ ] Never-expire option.
- [ ] Pinned clips protected.
- [ ] Sensitive clips excluded by default.
- [ ] Auto naming.
- [ ] User rename.
- [ ] Tags/folders/collections.
- [ ] Search title/body/source/tags.
- [ ] Type classification.
- [ ] Duplicate detection.
- [ ] Related clips.
- [ ] Batch selection/actions.
- [ ] Multi-clip paste.
- [ ] Clipboard stacks/project collections.
- [ ] Paste plain/rich/Markdown.
- [ ] Edit/translate/proofread/summarize/redact.
- [ ] Version history.
- [ ] Import/export/share.
- [ ] Trash/restore.
- [ ] E2EE sync option.
- [ ] iOS explicit import/paste/share.
- [ ] Android active-IME/current-clip integration.

## DOCX/document export

- [ ] One clip → DOCX.
- [ ] Multiple clips → one DOCX.
- [ ] Collection/stack → DOCX.
- [ ] Export preview.
- [ ] Save/share picker.
- [ ] Titles/headings.
- [ ] Dates/tags/source optional.
- [ ] Tables/images/hyperlinks.
- [ ] RTL/Unicode.
- [ ] PDF/TXT/Markdown/HTML/CSV/JSON formats.
- [ ] Genuine OOXML package.
- [ ] Word and second-editor compatibility tests.
- [ ] Local generation by default.

## Dictionary, writing and education

- [ ] Definitions/senses.
- [ ] Synonyms/antonyms.
- [ ] Pronunciation/IPA/audio.
- [ ] Conjugations.
- [ ] Grammar.
- [ ] Etymology.
- [ ] Word families/collocations.
- [ ] Regional/register/frequency information.
- [ ] Examples.
- [ ] Personal glossary.
- [ ] Proofreading.
- [ ] Rewrite/clarity.
- [ ] Expand/shorten.
- [ ] Tone adjustment.
- [ ] Simplify/reading level.
- [ ] Summarize.
- [ ] Bullets/table conversion.
- [ ] Email/reply/subject generator.
- [ ] Style profile.
- [ ] Flashcards/quizzes/study notes.

## Math, research and daily tools

- [ ] Basic/scientific calculator.
- [ ] Algebra/solve/factor/graph.
- [ ] Percent/ratio/statistics.
- [ ] Units and currency.
- [ ] Loan/interest/savings.
- [ ] Date/time/timezone.
- [ ] Search/web results and embedded reader.
- [ ] Sources/citations/freshness.
- [ ] Local search over clips/notes/discussions.
- [ ] Notes and knowledge library.
- [ ] Task/action-item extraction.
- [ ] Meeting/report/proposal/invoice tools.
- [ ] Templates and dynamic snippets.
- [ ] Shopping/travel helpers.
- [ ] Safe link preview and tracking cleanup.
- [ ] Sensitive-data detection/redaction.

## Media/visual and extensibility

- [ ] Explicit screenshot/image OCR.
- [ ] Screen Lens with platform-compliant capture.
- [ ] Image description/translation.
- [ ] Chart/table/diagram rendering.
- [ ] Drawing/handwriting/equation recognition.
- [ ] Music notation/MIDI/MusicXML research path.
- [ ] Audio transcription/summarization.
- [ ] Personal Skills.
- [ ] Sandboxed third-party Skills.
- [ ] Skill permissions/signatures/versioning.
- [ ] Team snippets/glossary/Skills.
- [ ] Enterprise admin/SSO roadmap.

## Non-functional and trust

- [ ] Offline ordinary typing.
- [ ] Local/cloud disclosure.
- [ ] Privacy dashboard.
- [ ] No content logs.
- [ ] Secure local storage.
- [ ] E2EE sync where claimed.
- [ ] Permission least privilege.
- [ ] Accessibility.
- [ ] Performance benchmarks.
- [ ] Compatibility matrix.
- [ ] Security review/SBOM.
- [ ] User export/delete.
- [ ] Feedback and feature request lifecycle.

---

# 27. RESEARCH REFERENCES AND PLATFORM VALIDATION

The following primary documentation informs this brief. The implementing agent must revisit the latest versions before coding/release because APIs, review rules and supported languages change.

## Apple keyboard and text interaction

- [Apple — Configuring open access for a custom keyboard](https://developer.apple.com/documentation/uikit/configuring-open-access-for-a-custom-keyboard): keyboard sandbox, Open Access, network/shared-container implications and restrictions including no microphone/speaker access from the keyboard extension.
- [Apple — Handling text interactions in custom keyboards](https://developer.apple.com/documentation/uikit/handling-text-interactions-in-custom-keyboards): text proxy interaction model.
- [Apple — UITextDocumentProxy](https://developer.apple.com/documentation/uikit/uitextdocumentproxy): selected text, surrounding context, marked text and cursor movement.
- [Apple — Configuring a custom keyboard interface](https://developer.apple.com/documentation/uikit/configuring-a-custom-keyboard-interface): adaptive layout and input-type support.
- [Apple — App Extension Programming Guide: Custom Keyboard](https://developer.apple.com/library/archive/documentation/General/Conceptual/ExtensibilityPG/CustomKeyboard.html): historical extension design guidance; verify against current docs.
- [Apple — App Store Review Guidelines](https://developer.apple.com/app-store/review/guidelines/): current networked-keyboard and extension review rules.

## Android keyboard, text, voice and screen access

- [Android — Create an input method](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method): InputMethodService, lifecycle, UI and input delivery.
- [Android — InputConnection reference](https://developer.android.com/reference/android/view/inputmethod/InputConnection): selected text, composing text, commitText, selection and surrounding text.
- [Android — SpeechRecognizer reference](https://developer.android.com/reference/android/speech/SpeechRecognizer): availability and on-device recognition APIs.
- [Android — Behavior changes for Android 14](https://developer.android.com/about/versions/14/behavior-changes-14): MediaProjection session consent requirements.
- Review current Android clipboard documentation, Android 13+ sensitive clip behavior and OEM policies before designing capture. Implement internal history rather than assuming the OS provides history.

## Translation and language

- [Google ML Kit — On-device translation](https://developers.google.com/ml-kit/language/translation): current on-device language coverage and limitations.
- [Google ML Kit — Translation language support](https://developers.google.com/ml-kit/language/translation/translation-language-support): supported languages; verify live list at implementation time.
- [Google ML Kit — Android translation](https://developers.google.com/ml-kit/language/translation/android): model lifecycle and explicit model management.
- [Apple — Translation framework](https://developer.apple.com/documentation/translation/): in-app translation, sessions and availability.
- [Apple — Speech recognition on device](https://developer.apple.com/documentation/speech/sfspeechrecognitionrequest/requiresondevicerecognition): on-device recognition requirements and accuracy trade-offs.

## Clipboard and privacy

- [Apple — UIPasteControl](https://developer.apple.com/documentation/uikit/uipastecontrol): user-initiated paste access.
- [Apple — Open Access keyboard privacy guidance](https://developer.apple.com/documentation/uikit/configuring-open-access-for-a-custom-keyboard): explicit permission and data responsibilities.
- [OWASP — Mobile Application Security Verification Standard](https://mas.owasp.org/MASVS/): storage, cryptography, authentication, network, platform, code, resilience and privacy controls.

## Data, search and document format

- [SQLite — FTS5](https://www.sqlite.org/fts5.html): local full-text search.
- [SQLite — Write-Ahead Logging](https://www.sqlite.org/wal.html): concurrency and durability considerations. Review current SQLite release notes, including fixes relevant to the selected version, before enabling WAL in multi-connection/process designs.
- [Microsoft — Structure of a WordprocessingML document](https://learn.microsoft.com/en-us/office/open-xml/word/structure-of-a-wordprocessingml-document): DOCX structure and OOXML parts.
- [UniFFI User Guide](https://mozilla.github.io/uniffi-rs/): Rust bindings for Swift/Kotlin/Python.
- [WASI Component Model features](https://github.com/WebAssembly/WASI/blob/main/docs/ComponentModelFeatures.md): inspect currently adopted WASI features before selecting the plugin runtime.

## Accessibility

- [W3C — WCAG 2.2](https://www.w3.org/TR/WCAG22/): target sizes and other accessibility requirements.
- [W3C — Understanding Dragging Movements](https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements): provide non-drag alternatives.

## Research caveat

This is a researched product/engineering brief, not a completed market-sizing study, clinical/linguistic quality study, security audit, legal opinion or usability study. Do not convert proposed feature priorities or performance targets into claims of measured user demand or proven quality. The agent must run user research, platform prototypes, language benchmarks, licensing checks and security review before release.

---

# 28. FINAL PRODUCT DEFINITION

OmniType succeeds when a user can remain in the app where they are working and use one familiar interface to:

- Type naturally and accurately.
- Switch languages or translate while typing.
- Dictate and translate speech where the platform permits.
- Select text and choose intelligent actions or write a custom instruction.
- Undo any Omni transformation.
- Search, calculate, define, explain, convert and research.
- Save multiple clips with titles, tags, collections and flexible expiration.
- Retrieve clips quickly and combine them into useful documents.
- Export genuine DOCX and other useful formats.
- Create notes, snippets, tasks and personal Skills.
- See all Omni visual results in the Result Window above the keyboard.
- Navigate discussions as pages in a book: left/right for discussions, up/down on the window handle for size.
- Keep private work local and understand exactly when an operation uses an external service.

The product must feel like one coherent tool, not a folder of unrelated features.

**The final principle: The keyboard is the input surface. The Omni Result Window is the workspace. The Omni Runtime is the intelligence connecting everything.**


# 29. ONBOARDING, ADOPTION AND FIRST-USE EXPERIENCE

## 29.1 First-run objective

The user should understand the value of OmniType quickly and be able to use it as a normal keyboard without first configuring dozens of advanced features.

## 29.2 Recommended onboarding sequence

1. Introduce OmniType as a keyboard first, intelligent workspace second.
2. Demonstrate ordinary typing and language switching.
3. Explain the two independent layers: typing suggestions and Omni Dock.
4. Demonstrate that the Omni Result Window appears above the keyboard.
5. Explain local processing versus optional cloud processing before requesting any expanded permission.
6. Guide the user through platform-native keyboard installation/enablement and selection.
7. Offer (do not force) a small number of optional personal preferences: language(s), light/dark, suggestion mode and Dock density.
8. Demonstrate one high-value “wow” moment: select a sentence → proofread/translate → preview → insert → undo.
9. Explain advanced permissions only when the user first invokes the related capability.

## 29.3 Switching from an existing keyboard

Design a low-friction migration path for users coming from Gboard, SwiftKey or the system keyboard:

- Clear step-by-step OS instructions.
- No misleading system-level prompts.
- A working baseline without account creation.
- Import user dictionary/snippets only through supported, user-initiated mechanisms; do not promise unrestricted import from another keyboard.
- Preserve familiar layout and key positions by default.
- Offer a one-minute guided tour that can be skipped.
- Make it easy to switch back to the previous keyboard.
- Do not demand cloud/full-access permissions before showing basic value.

## 29.4 Progressive discovery

- Contextual hint on first use of a capability.
- Long-press discovery hints where applicable.
- Searchable More drawer.
- Optional onboarding tour.
- Opt-in tips based on unused available features.
- Tips must be dismissible and must not reappear repeatedly after dismissal.
- Never modify pinned layout or activate a tool merely to advertise it.

## 29.5 “Alive, not annoying” product behavior

OmniType should feel responsive and context-aware without being intrusive:

- Offer an action only when context is strong enough to make it useful.
- Do not interrupt ordinary typing with unsolicited popups.
- Do not animate the Dock when suggestions update.
- Do not surface the same dismissed hint repeatedly.
- Avoid recommendations that expose private text on screen unexpectedly.
- Let users reduce or disable contextual suggestions.
- Keep the user's current task and interaction stable while background recommendations are recalculated.

---

# 30. PRODUCT DIFFERENTIATION AND “WOW” MOMENTS

The product must be more than a long list of features. Its differentiators should emerge from how capabilities work together.

## 30.1 Defensible experience principles

- A consistent Result Window across translation, search, math, editing, media and clipboard.
- Discussion navigation that behaves like a book, preserving independent task contexts.
- Universal selection actions with a custom instruction field.
- Reliable translation composer that separates source and recipient output.
- Clipboard as a personal library with retention, naming, collections and document compilation.
- Cross-feature workflows that chain actions without forcing app switching.
- Local-first everyday operations and transparent external processing.
- Strong keyboard fundamentals and predictable muscle memory.

## 30.2 Signature workflows to prototype

1. **Language bridge:** compose in French → preview English continuously → refine tone → insert translation → preserve original draft.
2. **Select and transform:** highlight email sentence → “make more diplomatic, 20% shorter, retain dates and amounts” → see diff → replace → undo.
3. **Research collector:** save several copied snippets/URLs → stack into a project → deduplicate → summarize with source attribution → export DOCX.
4. **Voice-to-workflow:** dictate a note → transcribe → extract tasks → create checklist → save to library.
5. **Learn anything:** select word/paragraph → define/explain → generate examples/flashcards → save to vocabulary library.
6. **One-tap snippet:** type shortcut → preview dynamic template → insert personalized message.
7. **Math in context:** select equation → solve and explain → insert rendered result → preserve original.
8. **Discussion book:** swipe between separate work contexts; swipe forward past latest to open a clean new discussion; return without losing drafts.

## 30.3 Product proof, not marketing claims

For each signature workflow, record:

- Task completion time.
- Error rate.
- Number of app switches.
- Text loss/duplication rate.
- Undo/recovery success.
- User-reported usefulness.
- Privacy comprehension.

Only market outcomes demonstrated by testing.

---

# 31. FEEDBACK, FEATURE REQUESTS AND PRODUCT GOVERNANCE

Provide an in-product feedback system with a transparent lifecycle:

`submitted → acknowledged → under_review → planned → in_development → released` or `declined/duplicate` with a brief reason where appropriate.

Requirements:

- Allow users to submit feedback without attaching typed content by default.
- Attach diagnostics only with explicit consent and automatic content scrubbing.
- Allow users to vote on public feature requests without exposing private account data.
- Collect opt-in task usability metrics, not raw text.
- Track requests by theme (typing, language, editing, clipboard, accessibility, privacy, workflow, performance).
- Publish release notes and meaningful change history.
- Distinguish user votes from actual adoption, feasibility, accessibility and security considerations.
- Provide in-product bug report ID and status where account infrastructure exists.
- Never promise a requested feature will be built before it is approved.

## 31.1 Product analytics and north-star metrics

Possible product metrics (privacy-preserving and opt-in where needed):

- Successful typing sessions.
- Crash-free sessions.
- Text insertion failure rate.
- Accidental replacement/undo rate.
- Suggestion acceptance/dismissal.
- Translation task completion and correction rate.
- Selection-action completion.
- Clipboard retrieval success.
- Export success.
- Time to reach an action.
- Keyboard abandonment/return rate.
- Accessibility task completion.

Do not use “minutes spent” or number of AI requests as a proxy for user value. The north star should be reliable completion of user-intended input/productivity tasks with minimal interruption and no data loss.

---

# 32. MODEL, LANGUAGE-PACK AND RELEASE MANAGEMENT

- Maintain a model registry with model ID, version, license, source, checksum, supported languages/tasks, memory/compute requirements, device compatibility, quantization, benchmark results, attribution and deprecation status.
- Verify model/package signatures before installation.
- Support staged rollout, rollback and emergency disablement.
- Never update a model in the middle of a critical typing/recording/transaction without safe handoff.
- Allow users to download/delete language packs and see their size.
- Prefer Wi-Fi downloads by default for large packs; let user override.
- Check storage before download.
- Keep a minimum functional fallback when model download fails.
- Include model-specific privacy/data-flow declaration.
- Do not ship model weights or datasets unless commercial use, redistribution and training restrictions are understood.
- Maintain test sets per language/domain; avoid regressions when updating a model.
- Record version in local result provenance for reproducibility/debugging without logging content.

---

# 33. ADDITIONAL DATA MODEL AND TRANSACTION CONTRACTS

The implementation agent should produce complete typed schemas. The following describes the minimum logical entities.

## 33.1 Discussion

- `discussion_id` (stable UUID).
- `title`.
- `created_at`, `updated_at`, `last_opened_at`.
- `is_fresh_draft`, `is_pinned`, `is_archived`.
- `context_policy` (isolated by default).
- `messages[]` or event references.
- `draft_input` and attachment draft references.
- `active_result_id`.
- `scroll_position`.
- `window_state`.
- `language_pair` if relevant.
- `privacy_mode`.
- `source/provenance references`.

## 33.2 Omni message/task event

- `event_id`.
- `discussion_id`.
- `role` (user, assistant, tool, system status; keep internal system events out of user-visible content where appropriate).
- `content_object_id` or typed payload.
- `created_at`.
- `operation_id`.
- `source` (user input, local tool, platform, web provider, cloud model, imported clip, voice).
- `privacy_label`.
- `status` (pending, streaming, complete, failed, canceled).
- `provider/model version` when relevant.

## 33.3 Action request

- `action_id` and version.
- Input object references and schema.
- User instruction/parameters.
- Context scope.
- Permission set.
- Network requirement.
- Local capability.
- Idempotency key.
- Cancellation token.
- Timeout/resource budget.
- Reversibility and transaction metadata.
- Output object(s).
- Error classification.

## 33.4 Omni operation transaction

- `operation_id`.
- Host document/session identifier if available (not a globally identifying app user ID).
- Before snapshot or minimal reversible diff.
- After snapshot/diff.
- Cursor/selection before and after where available.
- Operation type and source.
- Created time.
- Undo state and redo state.
- Protected spans.
- Commit status.

Do not retain full host text snapshots indefinitely. Use minimal snapshots necessary for exact local undo, apply retention and purge on secure/private fields or session end where appropriate.

## 33.5 Clip

Use the metadata in Section 7.4 plus:

- `clip_id`.
- encrypted payload locator.
- content hash for duplicate detection (protect against dictionary attacks on short secrets; use keyed HMAC or avoid fingerprints for sensitive types).
- title generation method.
- source capture method (manual, share, active IME, Omni internal).
- export permissions/status.

## 33.6 Skill execution

- `execution_id`.
- Skill ID/version/signature.
- Input object references.
- Granted permission tokens/capabilities.
- Step states.
- Resource usage.
- Output references.
- Error and cancellation state.
- Undo/compensation steps.

---

# 34. AGENT DELIVERABLES AND FINAL REPORT FORMAT

At the end of each substantial work cycle, deliver:

1. **Implemented:** precise feature list and relevant files/modules.
2. **Verified:** commands/tests/builds run, target devices and outcomes.
3. **Not yet implemented:** explicit remaining requirements with priority.
4. **Blocked:** concrete platform, credential, dependency or environment blockers; include best supported fallback.
5. **Risk:** known security, privacy, reliability or product risks.
6. **Next execution slice:** the next most valuable implementation task, chosen autonomously.

At project milestones, produce:

- Working iOS and/or Android build as applicable.
- Companion app and settings where in scope.
- Architecture and API documentation.
- Feature traceability matrix.
- Platform capability matrix.
- Privacy data-flow inventory.
- Threat model and security review results.
- Accessibility report.
- Device compatibility and performance results.
- Translation/speech benchmark results for advertised languages.
- User guide/onboarding content.
- Release notes and known limitations.

Do not report the entire master specification as “done” merely because some screens or mock data exist. Each feature must be classified honestly as implemented, mocked, prototype, tested or blocked.


### Additional policy and clipboard references

- [Android — Features and APIs in Android 13: Clipboard preview](https://developer.android.com/about/versions/13/features): standard clipboard confirmation and preview.
- [Android — Behavior changes in Android 13: Hide sensitive clipboard content](https://developer.android.com/about/versions/13/behavior-changes-all): mark sensitive ClipData so previews do not expose it.
- [Apple — UIPasteboard](https://developer.apple.com/documentation/uikit/uipasteboard): pasteboard APIs and privacy behavior.
- [Google Play — User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311): transparency, disclosure, consent, secure handling and deletion requirements for personal/sensitive data.

