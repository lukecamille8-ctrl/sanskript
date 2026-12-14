# 20 — PLAY STORE READINESS & "REAL APP" POLISH
## 1. Listing package (drafts for human approval; verify limits in Play Console)
| Asset | Spec |
|---|---|
| App name | "Sanskript – Smart Keyboard" (≤30 chars) |
| Short description (≤80) | "Type in 21 languages. Clipboard, AI tools, themes and privacy built in." |
| Full description (≤4000) | Sections: promise ("Every script. Still yours.") · What makes it different (9-row layout with collapsible tools, S-Panel, gestures, clipboard that keeps structure) · Languages · Privacy (modes, what leaves device) · Customization (228 themes, 30 key sounds, haptics) · Accessibility · How to enable (3 steps) · Honest limitations · Support |
| Icon | 512×512 PNG ≤1MB, editorial-cursor mark, no text |
| Feature graphic | 1024×500, key stack + S-Panel mock |
| Screenshots | 8 phone (1080×1920 or 1440×2560) + 2 tablet 7/10-inch; storyboard: 1 Hero keyboard+S-Panel "Every script. Still yours." · 2 Command mode (Shift-hold) · 3 Clipboard with structure/DOCX · 4 Translate EN→FR · 5 Themes & sounds · 6 Privacy modes · 7 Languages & scripts · 8 Accessibility & big keys. Real UI only, localized captions |
| Promo video | optional 30s |
| Category | Tools (primary) — verify; tags: keyboard, clipboard, translate |
| Contact/Policy | website, support email, privacy policy URL, account-deletion URL |
| Content rating | questionnaire (user-generated content/AI features disclosures) |
| Data safety | generated from `PRIVACY_DATA_MAP.md` |
| Localized listings | at least EN, FR, ES, AR, PT, HI (agent drafts; native review H-11) |
## 2. Release engineering
Package id fixed early (`app.sanskript.keyboard` placeholder → owner confirms) · versionName semantic, versionCode auto · AAB + Play App Signing · R8 full mode + keep rules tested · baseline profile · Play Asset Delivery for language packs/models · in-app update prompt (flexible) · staged rollout 5→20→50→100% with kill-switch remote config (no personal data) · crash/ANR monitoring (Android vitals) with targets: user-perceived crash and ANR rates comfortably below Play's "bad behavior" thresholds (verify current numbers) · pre-launch report reviewed · internal → closed → open → production tracks.
## 3. "No prototype smell" checklist (every item must be false before release)
- Placeholder text, lorem ipsum, "TODO", debug overlays, test buttons, default Android/Material blue, default launcher icon.
- Raw exception messages or stack traces shown to users; untranslated strings; hard-coded English in code.
- Inconsistent spacing/typography/iconography; icons from mixed sets; text labels where icon-first rule applies.
- Screens without empty/loading/error states; dead buttons; settings that need restart; settings that don't affect the live preview.
- Permission prompts without rationale; permissions requested at install/first launch.
- Layout breaks at 200% font, RTL, tablets, landscape, split-screen, foldables.
- Animations that ignore reduce-motion; haptics that can't be turned off; sounds with no volume control.
- Crashes/ANRs in soak; lost characters; keyboard jank; slow cold start.
- Missing legal screens: privacy policy, terms, licenses, account deletion.
- Inaccurate store claims ("100% private", "21 languages" without Beta labels).
## 4. Production polish requirements
Micro-interactions (press states, toggles, sliders detents) · consistent iconography · illustration set · copy review (voice: quiet editor; no exclamation spam) · onboarding polish · progressive hints · rating prompt (Play In-App Review, only after ≥7 days, ≥3 successful tasks, never after errors, max 2/year) · "What's new" notes · help center in-app (searchable) · feedback with screenshots excluded of typed content · crash-free soak ≥ 24h · battery profile (no wake locks, sensors only when visible) · storage hygiene (cache limits, cleanup) · accessibility audit report · pseudo-locale and 21-language screenshot sweep · legal review.
## 5. UI quality gates (Stage 9/10)
1) Golden screenshots: keyboard (5 presets × 4 theme families × LTR/RTL × font 1.0/1.3), S-Panel (8 modules × 3 sizes × states), app screens (all in §19 × light/dark × phone/tablet). 2) Design review checklist signed (spacing, alignment, contrast, tap sizes, motion). 3) Usability script: new user types first message < 90s; finds clipboard, translate, theme change within 30s each. 4) Accessibility: Scanner 0 criticals; TalkBack script passes. 5) Performance: frame time p95 < 8.3ms/16.6ms during typing; S-Panel open < 100ms to first frame.
## 6. Human-only release tasks (see 08): developer account, signing, console forms, store assets approval, closed-test participants, legal pages.
