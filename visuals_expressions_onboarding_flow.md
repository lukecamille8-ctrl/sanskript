# Visuals & Expressions Onboarding Flow (Revision 6 Deliverable)

**Scope:** Dedicated first-use education for the Emoji / Visuals & Expressions launch point (R8 index `2`, `KeyGlyph.EMOJI`), independent from `Characters & Symbols` onboarding (`KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` §70.1).  
**Implementation status:** Specification authored; interactive onboarding UI is a follow-up slice (tracked in `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`).

## 1. Entry & separation rule
- Triggered only on the user's first open of `Visuals & Expressions` (tapping the distinct smiley icon on R8 index `2`).
- Completing or skipping `Characters & Symbols` onboarding never marks `Visuals & Expressions` onboarding complete.
- Never request network, storage, or photo permissions during onboarding.

## 2. Welcome card copy
- **Title:** `Visuals & Expressions`
- **Subtitle:** `Say more with emoji, kaomojis, stickers and GIFs.`
- **Actions:** `Start tour` · `Explore on my own` · `Skip`

## 3. Four-step interactive tour
1. **Browse emoji** — Show the category chip rail and scoped `Search emoji` bar (`laughing`, `thank you`, etc.).
2. **Personalize emoji** — Explain skin-tone and valid sequence variants (enabled dynamically only once `SY04` ships — never advertise unavailable features).
3. **Express with text** — Introduce kaomoji / text emoticons (enabled dynamically only once `SY03` ships past `H-14`).
4. **Use visual media** — Explain favorites, packs, and local vs. online content (enabled dynamically only once `SY08` ships past `H-8`).

## 4. State persistence & replay
- Persist `visualsOnboardingState` (`NOT_STARTED | IN_PROGRESS(step) | COMPLETED | SKIPPED`) separately from `charactersOnboardingState`.
- Support resumable progress, instant dismissal via Back, and replay from Help/Settings.
- Feature-availability gating ensures the tour skips or clearly defers steps whose backing catalog (`SY03`/`SY04`/`SY08`) is not yet active in the installed build.
