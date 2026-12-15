# 09 — DECISIONS (conflicts resolved) & ERRATA (errors in the sources)
Agent: record any new decision as an ADR in `docs/DECISIONS/`. Owner can overrule any item below.

## A. Conflict log
| ID | Conflict | Resolution (why) |
|---|---|---|
| D-01 | Row order: master puts suggestions above Dock; owner puts Toolbar (R1), Editorial (R2), Suggestions (R3) | **Owner order wins.** |
| D-02 | Shift hold = Caps Lock AND Shift-hold+letter = commands | Hold ≥250ms arms Command mode; release with no command → Caps Lock; fast chords stay capitals; setting Both/Caps/Commands |
| D-03 | Letter long-press: function first vs accents first (multilingual cost) | Function first (owner), setting to reorder; function slot visually distinct |
| D-04 | Owner: shift+P = Paste; doc D3: V = Paste | P = Paste (owner); V = Paste as plain text (PC Ctrl+Shift+V analog) |
| D-05 | Master: Rust shared core + iOS; owner: Android-only now | Kotlin-first, pure-Kotlin core modules (KMP-ready); Rust only if profiling needs; iOS = stage 11 |
| D-06 | Instant key-trigger (touch-down) vs long-press popups | Instant mode commits into composing region; popup selection replaces it |
| D-07 | Swipe-on-key secondary symbol vs glide typing | Option OFF by default; strict vertical/short/fast criteria; Arbiter tests |
| D-08 | Space hold (Smart Menu) vs space swipe (trackpad) | 8dp slop → trackpad; else hold 350ms → menu |
| D-09 | 123 key vs ☺ Hub (owner lists one "punctuation/emoji/symbols" key; D1 requires two entry points) | R8 has both keys (`123`, `☺`) — 6 keys total; owner's 5 retained; row-8 arrangement configurable |
| D-10 | Number row permanent (R4) vs D1's digits on the 123 layer | R4 permanent; 123 layer holds symbols only |
| D-11 | Default theme: D1 says System Default; D2 says graphite/pear; D2 also says "no unnecessary accents" | Default = System Default mapped to Graphite (dark) / Paper (light) with Pear accent ≤5%; Mono variant provided |
| D-12 | D4 "persistent hide-keyboard pill" vs owner "R9 center must be empty" | Center stays empty by default; pill optional OFF; hide via More/Back/Enter-swipe-down |
| D-13 | Privacy ("no internet permission", "100% offline") vs online features (AI, weather, rates, search, sync, auth) | INTERNET declared; every call through NetworkGate; Offline mode hard-blocks; Privacy Ledger; honest mode language (master §20.1) |
| D-14 | Master "Omni Result Window" vs owner "S-Panel" with prompt-bar collapse/transparency/size | One component: S-Panel = master Result Window + owner features |
| D-15 | Master suggests Omni Dock below suggestions; D3 wants toolbar items always visible | Toolbar R1 customizable, collapsible |
| D-16 | D1 forbids fake-Unicode formatting (Markdown) vs D1 "secret code" fun feature | Secret Code stays isolated, labeled fun, screen-reader warning; never used for formatting |
| D-17 | D3 "remember swear words" vs D1 Kids mode filter | Normal: never override intentional words; Kids profile: filtered suggestions only |
| D-18 | D1 contact-aware/location-aware prediction vs Android not exposing recipient/location context | Heuristic via `EditorInfo.hintText` (+contacts permission) and manual context profiles; user-defined places; honest `limited` labeling |
| D-19 | D1 "Reaction shortcuts" / "Sound board sends sound in chat" vs host-app control | Insert chosen emoji before send; sound: local play + best-effort `commitContent`/share; marked `limited` |
| D-20 | Master: OTP/SMS autofill vs Play SMS-permission policy | No SMS permission; OTP from clipboard + inline autofill suggestions |
| D-21 | Call from keyboard vs Play permission restrictions | `ACTION_DIAL` default; optional `ACTION_CALL` with CALL_PHONE; no call-log access |
| D-22 | Clipboard "persist when phone shut down" | Absolute-timestamp expiry in Room; prune on open + WorkManager; clock-rollback safe |
| D-23 | Rich paste-back impossible via `commitText` | System clipboard (HTML ClipData) + paste action; restore previous clip |
| D-24 | Apple Sign-in on Android | OAuth web flow via Firebase; needs Apple Developer setup (H-5) |
| D-25 | Auth provider vs "typing never needs account" | Sign-in only in companion app; always optional |
| D-26 | Brand name/tagline from D2 was name-TBD "Quiet Editor" | Product = Sanskript™; tagline "Every script. Still yours."; D2's design philosophy retained |
| D-27 | Apple HIG on Android | HIG principles applied (clarity, deference, depth, progressive disclosure, 44pt→48dp, familiar controls, Dynamic Type→font scale); Material components/sizing used |
| D-28 | Master P2 scope (marketplace, enterprise, screen lens, music) vs "everything implemented" + Play-ready v1.0 | Stage 11, hooks built (manifests, permission engine, schemas); listed in registry so nothing is lost |
| D-29 | 9 rows consume height | Rows 1–3 collapsible, presets, height slider, landscape auto-collapse, S-Panel overlay doesn't resize host |
| D-30 | Voice mic permission impossible inside IME UI | Transparent permission Activity, just-in-time |

| D-31 | v1.1 owner request: toolbar shows icons not text | Icon-first rule everywhere (11_ICON_CATALOG); Label mode setting retains accessibility; words only as content |
| D-32 | D3 "no subscriptions/ads" vs master optional premium | Core typing, tools, themes, sounds, local features free forever; no ads; optional paid cloud-AI/credits behind flag (owner decides, H-17); never gate typing |
| D-33 | SF Symbols / Apple pt units in D2 | Material Symbols / dp |
| D-34 | D2 "in-app accessory" vs "systemwide extension" | Systemwide IME (Android) — D2's extension path; in-app accessory not needed |
| D-35 | Master "Omni key" command palette vs owner toolbar | Palette lives in More drawer search + PFM; no extra key |
| D-36 | Owner "AI icon" vs "never sparkle logo" (D2) | Toolbar uses a restrained `auto_awesome` glyph as a *function* icon; brand logo remains the editorial cursor |
| D-37 | Owner v1.2: R1 has 5 icons — Menu far-left, AI center, Mic far-right, + two suggested | Suggested **Clipboard** (left of AI) and **Translate** (right of AI); web Search moves to Menu top row, `Shift-hold+S`, and AI long-press chips; odd-count rule keeps AI centered; swap offered in onboarding/Settings |
| D-38 | Owner v1.2 "more_horiz More" vs "menu" | Far-left icon is a hamburger `menu` opening the Menu sheet (replaces More ⋯) |
| D-39 | Doc 17 proposals vs scope control | 34 proposals with stage 1.0 / top-20 merged as XT/XI/XL/XW/XA/XS/XU/XD rows under the owner's standing "add much more features" authorization; rest stay proposed |
| D-40 | v1.5 editorial decision: Secret Code + Sound Board default visibility | Moved from the default Tools Strip/toolbar catalog into the opt-in Delight Station (off by default); IDs/behavior unchanged, only default visibility moved — a professional keyboard earns playfulness optionally, not by default |
| D-41 | How to add 209 features without clutter | Station architecture (one toggle, one preview, one search index, one "My Bench" shelf per owner's "you are the real designer" authorization) — the actual mechanism, not just more menu rows |
| D-42 | Scope boundary at 600 features | No gamification beyond private streaks; no mini-games/social-feed/crypto-trading/medical-diagnosis/legal-advice-generation/autonomous-auto-posting — listed in full in 26§5, consistent with the 17§12 exclusion list |
| D-43 | Owner's light keyboard reference vs D-11 System Default | CR-0001: initial keyboard appearance uses Paper independent of night mode; Graphite remains available in tokens, with theme selection deferred |
| D-44 | Owner v1.4 toolbar + sizing | R1 = Menu · Clipboard · Translate · AI · Calculator · Search · Mic (Emoji and GIF stay catalog alternates). Glyph box tracks the measured row height (80%, no 22dp phone cap) and ink fills 10% more of the box, so the earlier 26dp/36dp fixed pill numbers become ratios. Enter widens to 1.9 key units and draws a custom return arrow at 1.2× the key-icon size; it keeps the standard function key style (owner explicitly rejected an accent fill). Space keeps 3.5 |
| D-45 | Owner v1.4 bottom-row marks | R8 draws vector key glyphs in the toolbar stroke family instead of font characters: the symbols-layer key shows a `#` mark (the layer carries symbols only; digits stay on R4 per D-10), Symbol Hub shows a line face (the platform font rendered `☺` as a colour emoji), and Enter shows a return arrow 20% larger than standard key icons. The layer names "123 layer" and `ABC` return legend stay |
| D-46 | 23§2's "1-key 0.4 / 2-key 1.1" collapses staggered diagonals into direct neighbours | Added an explicit diagonal band: distance ≤1.05 → 0.4, ≤1.30 → 0.8, ≤2.10 → 1.1, else 2.5. On QWERTY `y` sits diagonally above `g`/`h` (1.118) and `q` sits diagonally above `a`; on AZERTY `q` sits directly under `a` (1.0). Without the band the same physical offset would cost 0.4 on both layouts, hiding the layout-awareness the AZERTY negative fixture is meant to prove. Constants live in `TouchLayout` and are exercised by `TouchLayoutAndDictionaryTest` and the decoder fixture table |
| D-47 | AL03 negative fixture cannot be purely geometric: on QWERTY `qvec`→`avec` is a single diagonal `q→a` edit (1.118), and `avec` is only one plane away | The negative fixture runs AZERTY `qvec` through the **QWERTY layout + English-only lexicon**, so `avec` is absent and the result must stay `qvec`. A second assertion pins the geometry difference: `substitutionPenalty('q','a')` is 0.4 on AZERTY and 0.8 on QWERTY. Documented as an erratum clarification, not a weakened test |
| D-48 | Starter dictionary licensing before PF03 language packs ship | Stage 3 embeds a small **hand-authored** starter lexicon (`BuiltInLexicon`) for EN/FR/DE/Nigerian Pidgin, written for this repository; no third-party word list, frequency list, or GPL-derived data is copied. Production language packs remain gated on PF03 license review (`docs/LICENSES.md`) |
| D-49 | Correction Lock must stop the *next* candidate too | 23§7 only demands that the reverted `(original → corrected)` pair never re-applies. Re-running the decoder after a revert could otherwise apply a different edit (e.g. `teh → he`). The lock therefore also marks the restored original as "keep as typed" for the composing session; suggestions remain available. Covered by `PersonalAndLockTest.correctionLockRevertsOnBackspaceAndBlocksRepeat` |
| D-50 | Owner's second reference keyboard vs D-44's sizing/Enter notes | CR-0002: Paper palette resampled from the owner's reference (canvas `#DACDC5`, keycaps `#F0EBE7`, function `#E7DFDA`, ink `#1E1E1E`, hints `#343433`, toolbar icons `#696461`, single coral accent `#FF7276` = `danger`). Wide keys draw as stadium pills, narrower keys keep a 13dp radius. Toolbar glyphs shrink to ink ≈38-40% of the row (box 55%, ink gain 1.05) with the AI chip and a round white Mic chip at 74% of the row. Enter renders as the coral primary action with a white return mark — the owner's new reference supersedes D-44's "function style (owner rejected accent fill)" note. A stale 6-entry bottom-row label list that shadowed the 7-key weights (Enter never drawn) is fixed with a regression test. Deliberately not copied from the reference: its layout (no number row, no suggestion strip, `FR·EN` spacebar label — Sanskript has no multilingual state to back it yet) and its key drop shadow (flat rendering kept; per-key shadows need software layers, a hot-path cost) |
| D-56 | Original toolbar notes vs latest owner icon direction | The seven default actions remain Menu, Clipboard, Translate, AI assistant, Calculator, Search, Microphone. Use one Material Symbols Rounded family in equal slots; calculator uses `calculate`; AI stays charcoal without a permanent badge. The microphone chip and glyph grow modestly at the owner's direction while preserving visual balance. |
| D-57 | Nine supported rows vs latest six-section default | CR-0004: Balanced shows R1 Toolbar, R4 Number, R5 QWERTY, R6 Home, R7 Shift/letters/Backspace, and R8 Bottom. R2 Editorial, R3 Smart Suggestions, and R9 Arrows remain available as optional rows; prediction and autocorrection continue when R3 is hidden. Balanced keeps R4 permanently visible. Landscape keeps R1/R4 and collapses R2/R3/R9. |
| D-58 | Former R8 order and key identities vs latest owner order | CR-0004: `Symbol Library | Comma | Emoji | Space | Sparkle/AI | Period | Enter`. Use `emoji_symbols` for the library entry point, place comma before emoji, sparkle before period, widen Space 8–10% relative to the previous measured width, and retain coral contextual Enter. The full Symbols and Characters library and Emoji picker stay tracked as SY implementation work; no icon implies an unimplemented module is complete. |

## B. Errata in source documents (do NOT encode these mistakes as tests)
1. D1 Example 8: "sckool→school" is a **substitution k→h** (k,h are two keys apart), not an insertion; the doc's own scratch text ("Wait…") is noise. Treat as a weighted-edit + dictionary case.
2. D1 QWERTZ examples: `yeit→zeit` is wrong (Y is bottom row, Z top row — not adjacent). Correct adjacent pairs: z/u, z/t(left), y/x. Use geometry, not the doc's text. The doc's `ya→ja` scratch is also invalid.
3. D1 says "Dvorak `d` next to `h` in middle row" ✔ (home row d–h adjacent); `rhe→the` r (top row) is diagonal-adjacent to t ✔ — keep these.
4. D1 "doy→dog (y above g/h)" ✔ valid on QWERTY.
5. D1 `tru→try` is a *real-word* case — needs sentence context (LM), not just non-word detection.
6. D1 symbol-panel prompt says "download four Unicode files" but lists five, omits CLDR keywords needed by its own search spec → pipeline adds CLDR.
7. D1 cites Unicode **18.0.0** path — verify it exists; fall back to latest published.
8. D2 ("Quiet Editor") and D3/D4 mention names/products (Raycast, Grammarly…) as market context only; do not copy their branding.
9. D2 contains contrast numbers computed with approximate formulas — recompute in tests.
10. D4 "Open-source keyboards" examples (HeliBoard GPL) — behavior inspiration only; do not copy code.
11. Master spec is multi-platform (iOS sections) — ignore iOS-specific constraints except where they inform shared design.
12. Owner brief typos interpreted: "swift button"=Shift; "l'est"=left; "ltter P"=letter P; "sigh"=sign; "a row of others icons"=Tools Strip; "[ré]oopy"=re-copy.
