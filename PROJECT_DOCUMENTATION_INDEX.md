# Project Documentation Index

This index inventories all Markdown documentation files in the Sanskript™ project in compliance with Gate 0 review protocols.

## Inventory Summary
- **Total Markdown Documents Discovered**: 83 (including Revision 6 §84 deliverables, CR-0012/CR-0013, and ADR-0011/ADR-0012)
- **Total Documents Reviewed**: 82
- **Inaccessible / Excluded**: 0 (Git internals excluded)

---

## Document Index

| File Path | Main Subject / Scope | Architectural / Design Impact |
|---|---|---|
| `.artifacts/a59b9c19-0813-4dd6-830c-e89558e71eef/implementation_plan.artifact.md` | Generated implementation plan | Session planning context |
| `.kilo/plans/1797284526452-advanced-longpress-number-row.md` | Number-row long-press plan | Existing keyboard interaction context |
| `AGENTS.md` | Operating rules, engineering & design standards | Non-negotiable code, UI, and privacy standards |
| `AGENT_COORDINATION.md` | Multi-agent collaboration protocols | Task partitioning and handoff standards |
| `AGENT_PROMPTS.md` | Prompt engineering guidelines | Standardized instructions for agent tasks |
| `AGENT_START.md` | Initialization checklists | Bootstrapping and environment verification |
| `APPLE_HIG_MASTER_GUIDE.md` | Apple HIG principles adapted to Android UI | Clarity, deference, depth, and touch sizing |
| `AUTOPILOT.md` | Automated build & verification guidelines | CI/CD and automated test expectations |
| `HANDOFF.md` | Session handoff status | State tracking between sessions |
| `HUMAN_BLOCKERS.md` | Human action queue | Console clicks, API keys, and device actions |
| `ICON_SYSTEM_STANDARD.md` | Shared icon system standard | Glyph family, optical sizing, and icon accessibility contract |
| `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` | Dual Universal Library Master Specification (Rev 5 & Rev 6) | Authoritative root spec for Characters & Symbols and Visuals & Expressions |
| `dual_library_design_system.md` | Dual-library design system (CR-0013 §84) | Semantic tokens, flat character grid, surface hierarchy, distinct launch icons |
| `dual_library_wireflows.md` | Dual-library wireflows (CR-0013 §84) | Entry routing, tab session isolation, search, detail, and back order |
| `dual_library_ui_state_matrix.md` | Dual-library UI state matrix (CR-0013 §84) | Wired vs pending states across landing, search, empty, error, and secure modes |
| `dual_library_accessibility_spec.md` | Dual-library accessibility spec (CR-0013 §84) | 48dp targets, contrast, reduced motion, non-gesture alternatives, pending matrix |
| `dual_library_visual_qa_checklist.md` | Dual-library visual QA checklist (CR-0013 §84) | Rev 6 19-screenshot gate, 2-column clipboard, Backspace menu checks |
| `visuals_expressions_onboarding_flow.md` | Visuals & Expressions onboarding flow (CR-0013 §84) | Dedicated first-use onboarding spec for the Emoji launch point |
| `dual_library_usability_test_plan.md` | Dual-library usability test plan (CR-0013 §84) | Task scenarios and metrics for library, clipboard, and Backspace editing center |
| `CHARACTER_DATA_SOURCES.md` | Library data provenance (CR-0011 §15 deliverable) | Pinned Unicode/CLDR versions, SHA-256 checksums, pipeline and license notices |
| `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md` | Visuals & Expressions providers and rights (CR-0011 §15) | What ships now; gating rules any future sticker/GIF provider must pass |
| `LIBRARY_DATA_SCHEMA.md` | Library data models and ID strategy (CR-0011 §15) | characters.db schema, stable-ID contract, user store format |
| `LIBRARY_TEST_PLAN.md` | Library test plan (CR-0011 §15) | Data completeness, insertion, search, accessibility, provider tests with execution status |
| `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md` | Dual-library feature checklist (CR-0011 §15) | Missing/partial/implemented/tested accuracy view over the master spec |
| `PROGRESS.md` | Stage and stage-gate tracking ledger | Single status ledger for release readiness |
| `PROJECT_DOCUMENTATION_INDEX.md` | Recursive Markdown inventory | Documentation review scope and completeness |
| `PROJECT_REQUIREMENTS_REGISTER.md` | Owner requirements register | Cross-document traceability |
| `README.md` | Project overview | High-level introduction and module map |
| `docs/01_PRODUCT_SPEC.md` | Product specification | Core vision: local-first, offline typing, privacy |
| `docs/02_FEATURE_REGISTRY.md` | Feature registry (K01–Kxx, Gxx, etc.) | Master tracking of feature implementation status |
| `docs/03_ARCHITECTURE.md` | System architecture | Jetpack Compose UI, IME service, data flow |
| `docs/04_DESIGN_SYSTEM.md` | Design system & ThemeEngine | JSON themes, tokens, haptic event sounds |
| `docs/05_MODULE_SPECS.md` | Module specifications | `:keyboard-view`, `:ime`, `:data`, `:auth`, etc. |
| `docs/06_BUILD_PLAN.md` | Build stages and stage gates | Stage 0 through Stage 11 roadmap |
| `docs/07_QA_SECURITY_PLAY.md` | QA and security playbook | Gesture collision tests, permission audits |
| `docs/08_HUMAN_ACTIONS.md` | Pre-listed human blockers | Developer setup requirements |
| `docs/09_DECISIONS_AND_ERRATA.md` | Decision log (ADR) | Architectural choices and default resolutions |
| `docs/10_TRACEABILITY_AUDIT.md` | Traceability audit ledger | Mapping specs to implementation modules |
| `docs/11_ICON_CATALOG.md` | Icon catalog | Glyph boxes, 80% R1 height ratio, R1 toolbar |
| `docs/12_GESTURE_AND_INTERACTION_TABLES.md` | Gesture & interaction tables | State machine per pointer, popup geometry |
| `docs/13_SETTINGS_CATALOG.md` | Settings catalog | Master toggles, haptic sliders, themes |
| `docs/14_SCREENS_AND_FLOWS.md` | Screens and onboarding flows | First-run setup and coach marks |
| `docs/15_ACCEPTANCE_CRITERIA.md` | Acceptance criteria | Must-pass behaviors for every subsystem |
| `docs/16_RISKS_REFERENCES.md` | Risks and references | Gesture conflicts, memory limits |
| `docs/17_PROPOSED_FEATURES.md` | Post-v1 and proposed features | Roadmap extensions |
| `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` | Pixel-level UI specs | Keyboard geometry, popups, S-Panel |
| `docs/19_UI_SPEC_COMPANION_APP.md` | Companion app UI specs | Settings, haptics intensity sliders |
| `docs/20_PLAY_STORE_AND_POLISH.md` | Play Store polish guidelines | No prototype smell checklist |
| `docs/21_AUTH_SPEC.md` | Authentication spec | Verified email, Credential Manager |
| `docs/22_CHANGE_MANAGEMENT_AND_PROMPTS.md` | Change management | ADR and contract update protocols |
| `docs/23_ALGORITHMS.md` | Core algorithms | Glide typing, layout geometry engines |
| `docs/24_DATA_SCHEMAS.md` | Data schemas | JSON layout schemas, theme schemas |
| `docs/25_ERROR_TAXONOMY.md` | Error taxonomy | Error handling and recovery standards |
| `docs/26_WORKSHOP_SYSTEM.md` | Workshop system | Customization and user tooling |
| `docs/27_SPANEL_AI_CHAT_AND_IMAGES.md` | S-Panel AI chat specs | On-device AI integration and panels |
| `docs/CHANGELOG.md` | Changelog | Version history |
| `docs/PRIVACY_DATA_MAP.md` | Data inventory | Persisted stores, backup behavior, logging policy |
| `docs/CHANGE_REQUESTS/CR-0001-keyboard-reference-design.md` | Change request | Initial reference keyboard design |
| `docs/CHANGE_REQUESTS/CR-0002-keyboard-reference-alignment.md` | Change request | Paper theme and reference alignment |
| `docs/CHANGE_REQUESTS/CR-0003-enter-system-and-transparent-suggestions.md` | Change request | Enter behavior and suggestion-strip appearance |
| `docs/CHANGE_REQUESTS/CR-0004-keyboard-final-visual-balance.md` | Change request | Final keyboard geometry and layout correction |
| `docs/CHANGE_REQUESTS/CR-0005-bimanual-calculator.md` | Change request | Bimanual calculator and first scientific surface |
| `docs/CHANGE_REQUESTS/CR-0006-calculator-deferred-scope.md` | Change request | Extended math, finance, units, precision, and drawer pages |
| `docs/CHANGE_REQUESTS/CR-0007-gesture-slop-arbitration.md` | Change request | Touch-slop and long-press arbitration |
| `docs/CHANGE_REQUESTS/CR-0008-gesture-callback-cleanup.md` | Change request | Gesture callback cleanup on ACTION_CANCEL and detach |
| `docs/CHANGE_REQUESTS/CR-0009-overlay-pointer-ownership.md` | Change request | Overlay pointer ownership latching |
| `docs/CHANGE_REQUESTS/CR-0010-shift-enter-conflict.md` | Change request | Shift-aware Enter dispatch logic |
| `docs/CHANGE_REQUESTS/CR-0011-dual-library-architecture.md` | Change request | Dual universal library architecture and Unicode pipeline |
| `docs/CHANGE_REQUESTS/CR-0012-backspace-editing-center-clipboard-polish.md` | Change request | Backspace Mini Editing Center, Clipboard engine, and UI polish |
| `docs/CHANGE_REQUESTS/CR-0013-dual-library-rev6-polish-and-fixes.md` | Change request | Bug fixes, 2-column Clipboard, and Dual-Library Rev 6 alignment |
| `docs/DECISIONS/ADR-0001-keyboard-paper-default.md` | Decision record | Paper default theme and keyboard choices |
| `docs/DECISIONS/ADR-0002-enter-system-and-r3-strip.md` | Decision record | Contextual Enter and transparent suggestions |
| `docs/DECISIONS/ADR-0003-keyboard-final-balance.md` | Decision record | Six-section Balanced layout and shared key grid |
| `docs/DECISIONS/ADR-0004-bimanual-calculator.md` | Decision record | Two-hand calculator keypad and scientific access |
| `docs/DECISIONS/ADR-0005-calculator-extended-math.md` | Decision record | Typed values and deterministic extended calculator |
| `docs/DECISIONS/ADR-0006-gesture-slop-arbitration.md` | Decision record | Touch slop vs long-press gesture arbitration |
| `docs/DECISIONS/ADR-0007-gesture-callback-cleanup.md` | Decision record | Cancel pending gesture callbacks on window detach |
| `docs/DECISIONS/ADR-0008-overlay-pointer-ownership.md` | Decision record | Latch pointer ownership when overlays are active |
| `docs/DECISIONS/ADR-0009-shift-enter-dispatch.md` | Decision record | Shift-aware Enter key action resolution |
| `docs/DECISIONS/ADR-0010-dual-library-architecture.md` | Decision record | Two-library architecture for symbol/emoji destinations |
| `docs/DECISIONS/ADR-0011-backspace-editing-center-and-clipboard.md` | Decision record | Backspace Editing Center and local checksummed clipboard |
| `docs/DECISIONS/ADR-0012-dual-library-rev6-alignment.md` | Decision record | Revision 6 dual-library alignment and 2-column clipboard |
| `docs/KEYBOARD_LAB_REPORT.md` | Keyboard lab reports | Performance and latency benchmarks |
| `docs/LICENSES.md` | License compliance | SBOM and license verification |
| `sources/01_MASTER_SPEC_formerly_OmniType.md` | Original master specification | Foundational requirements reference |
