# 19 — UI SPEC: COMPANION APP (every screen, component, state)
The app must feel like a finished, premium product: consistent, calm, fast, accessible. Built in Jetpack Compose with Material 3 *structure* and Sanskript tokens (never default Material colors). Same ThemeTokens as the keyboard; light/dark/AMOLED follow system or user choice.

## 1. Design language
| Aspect | Spec |
|---|---|
| Grid/spacing | 4dp grid; page margin 16dp (24dp ≥600dp); card gap 12dp; section gap 24dp |
| Type | Manrope (OFL, bundled): Display 32/40 SemiBold · Headline 24/32 SemiBold · Title 18/24 Medium; System sans for Body 16/24, Label 14/20 Medium, Caption 12/16; all `sp`, scale to 200% without clipping |
| Shape | Cards 16dp · buttons 14dp (pill for chips) · dialogs/sheets 24dp top radius · text fields 14dp |
| Color roles | background, surface, surfaceVariant, outline (12–16% alpha), primary = accent (pear, used sparingly), onPrimary, tonal containers; danger/success; focus ring 2dp |
| Buttons | Filled (primary action, 48dp), Tonal (secondary), Outlined (tertiary), Text; one filled button per screen section; loading state replaces label with 20dp spinner (width fixed) |
| Lists | 56dp single-line, 72dp two-line, leading icon 24dp in 40dp tonal circle; dividers inset 72dp |
| Switches/sliders | 48dp targets; sliders show value bubble + min/max labels + reset-to-default icon; haptic detents at defaults |
| Chips | filter/assist 32dp tall; selected = filled tonal + check |
| Dialogs | title + body + 2 actions; destructive in `danger` with confirm text; never more than 2 stacked |
| Snackbars | 6s with Undo for reversible actions; above bottom nav |
| Empty states | 120dp custom line illustration (accent strokes), title, one-sentence body, one primary CTA |
| Loading | skeleton blocks (no spinners longer than 400ms standalone); progress bars for downloads with size/ETA/pause/cancel |
| Icons | Material Symbols outlined 24dp; filled for selected nav |
| Motion | shared-axis transitions 250ms; predictive back supported; reduce-motion = fades |
| Haptics | light tick on toggles/slider detents; confirm on success; none for scrolling |
| Illustration & imagery | original vector set only (no stock); onboarding hero uses the editorial-cursor motif |
| Localization | all strings externalized; RTL mirrored; pseudo-locale tests; long-string tests (+40%) |

## 2. Navigation architecture
Bottom navigation (5 tabs, 80dp, icon + label — labels allowed in the app): **Home** (`home`) · **Customize** (`palette`) · **Clipboard & Library** (`content_paste`) · **Learn** (`school`) · **Settings** (`settings`). Predictive back; deep links: `sanskript://theme/<id>`, `…/settings/<key>`, `…/clipboard`, `…/onboarding`; App shortcuts (long-press launcher icon): Themes, Clipboard, Typing trainer, Settings; Quick Settings tile (incognito / switch keyboard); Android 13+ per-app language.
Tablet/foldable: navigation rail + two-pane (list/detail); Settings live preview docks as a side pane.

## 3. Screens (wireframes + specs)
### 3.1 Home
```
 Good morning ☀                      (title 24sp, greeting by time; name if signed in)
 ┌ Status card ─────────────────────┐   ✔ Sanskript is your keyboard   [Try it]
 └──────────────────────────────────┘   (states: not enabled → [Enable]; enabled not selected → [Select]; ready)
 Quick actions (2×2 tiles 96dp):  Themes · Clipboard · Toolbar · Typing trainer
 ┌ Your typing today ───────────────┐   words · WPM · accuracy (local; sparkline 7d)  [opt-in stats]
 ┌ Tip of the day (dismissible) ────┐   gesture coach card with 6s looping mini-demo
 ┌ What's new ──────────────────────┐
```
### 3.2 Onboarding (9 steps — see 14 §2): full-bleed, one idea per screen, progress dots, Skip/Back always, 16:9 looping demo clips drawn natively (Compose animations, no video assets), permission-free until needed. Step 6 contains the live theme grid + row preset cards (3 cards 96×140 with mini stack drawings) + **"Pick your two favorite toolbar tools"** (a live R1 mock with AI centered; tap slot 2/4 to choose from a sheet).
### 3.3 Customize hub
Cards (full-width, 88dp): Themes (preview strip of 5 swatches) · Layout & rows · Toolbar & Editorial row · Keys & gestures · Sound lab · Haptics lab · S-Panel look · Languages. A **sticky live preview** (collapsible) appears at top of every Customize sub-screen: renders the real keyboard + S-Panel at 100% in a bordered frame (heights 120dp collapsed-peek / 50% / full), plus a test field; toggle "Preview with: Comfort/Balanced/Minimal".
### 3.4 Theme Studio
Grid 2 columns (3 on tablets), cards 160×120: mini keyboard render (rows + toolbar) in that theme, name, badges (Light/Dark/AMOLED/HC/Gradient). Top: search, filter chips (All · Light · Dark · AMOLED · Contrast · Gradient · Pastel · Neon · Color-blind · Mine · Favorites), sort. Tap = preview in live preview (not applied) with bottom bar [Apply] [Customize] [♡]. **Create custom**: stepper (1 Choose 3 colors → 2 Fine-tune → 3 Shape/Typography → 4 Name & save) with auto contrast meter chip ("AA ✓ 7.4:1") and warnings. **Color picker dialog** (bottom sheet 70%): HSV wheel 240dp + brightness/saturation sliders · hex field · RGB/HSL tabs · eyedropper `colorize` (from live preview or photo) · recent & saved swatches (12) · harmony suggestions (analogous, complement, triad) · contrast meter vs paired token · Undo/Reset. **Per-key editor**: tap a key in the live keyboard to edit (color/text/radius/label/long-press list/size span). Import/Export buttons (share sheet, file picker with schema validation errors shown inline). Photo background: crop with keyboard aspect, dim/blur sliders, legibility check.
### 3.5 Layout & rows
Preset cards (Comfort/Balanced/Minimal/Custom) with true-to-scale stack drawings and measured heights (Balanced starts at ≈305dp); toggles for each optional row; height/width sliders; one-handed/split/floating/handedness; landscape behavior; dedicated number row; row-8 arrangement; layout editor entry (grid editor with drag handles, key inspector sheet, macro editor, long-press editor, import/export).
### 3.6 Toolbar & Editorial editor
Top: live R1 preview (5 slots, AI center). Below: "Slots" with drag handles; tap a slot → catalog sheet (searchable, categorized, icons with names); odd-count segmented control **5 · 7 · 9**; "Extra pages" section (reorderable pages of 3/5/7); Menu/AI/Mic show lock icons with tooltip "Fixed for a consistent layout". R2 editor: pages list, drag tiles, add custom macro/snippet tile. Reset to default.
### 3.7 Keys & gestures
Searchable list grouped: Shift & commands (26-letter map editor with icon pickers) · Long-press · Delete · Enter · Space · Period/Comma · Arrows · Gestures (per-gesture toggles) · Timing sliders (T1/T2/hold/repeat) — every row has an animated mini-demo and a "Try here" field below.
### 3.8 Sound lab
List of 30 packs (card rows 64dp: name, 3-bar waveform glyph, ▶ play for each key class chip: Letter/Space/Delete/Enter/Mod), selected radio; master volume slider (independent) with live key-tap test pad (a mini 3-key pad); pitch jitter; per-class volumes; "Event sounds" section (18 rows with toggles + ▶); "Match system" switch; latency indicator "Low-latency path ✓".
### 3.9 Haptics lab
Intensity slider 0–100 with step ticks; duration 1–40ms slider; per-event pattern pickers (Tick, Click, Heavy, Double, Rising, Custom); **Test pad** (large rounded rectangle: tap/hold/slide to feel letter, delete, popup detents, autocorrect, error); device capability banner ("Amplitude control ✓ / Basic haptics only"); presets (Off/Subtle/Standard/Strong).
### 3.10 S-Panel look & behavior
Live S-Panel preview card (real component) with sliders: transparency, size, height cap, corner radius, prompt-bar lines (1–8), collapsed shape (rounded-square/circle), auto-collapse delay, blur, contrast guard; module default; discussions history; gestures enable.
### 3.11 Languages
List of 21+ languages (flag-free: language name in native script + English, script tag); each row: enabled switch, layout picker, pack status chip (Installed 24MB / Download / Update), Beta badge until QA cleared; reorder primary; mixed-language toggle; per-language autocorrect; spoken punctuation; transliteration; number system. Search + filter by script.
### 3.12 Clipboard & Library tab
Segmented: Pins · Recent · Folders · Library · Trash. Search field with filters sheet; list of clip cards (spec in 18 §12.1) with swipe actions (← delete, → pin) + undo; multi-select app bar (Pin, Move, Merge, Export, Delete); storage usage meter with warning; Empty states with CTAs; Library tiles (Answers, Translations, Notes, Bookmarks, Documents, Calculations, Skills, Templates). Detail screen: full content (rich preview), editable title, metadata sheet (all fields), export actions, version history.
### 3.13 Learn tab
Typing Trainer (drills: accuracy, speed, punctuation, multilingual, gestures; results with WPM/accuracy/KSPC charts) · **Keyboard Shortcuts Documentation** (generated; search; category chips; each action row: icon, name, binding pills ("Shift-hold" + "A"), animated demo, "Try it" button) · Tips & tutorials (interactive lessons) · Gesture coach history · What's new · Help center & FAQ · Contact/feedback.
### 3.14 Settings tab
Searchable settings root (see 13 catalog sections A–P as grouped lists with icon tiles). Pinned live preview toggle in header. Per-section "Reset" overflow. Privacy & security section placed prominently with status card ("Mode: Private · Network used today: 0 calls").
### 3.15 Privacy dashboard
Header status card (mode chips Offline/Private/Cloud-assisted) · "Last external call" row · permission list with state + revoke deep links · per-feature network toggles · per-app rules · retention controls · ledger viewer (time, feature, host, bytes; no content) · export/delete all · panic wipe (hold-to-confirm 2s) · plain-language explanations.
### 3.16 Account & sync
Signed-out: three provider buttons (Google, Microsoft, Apple — each following the provider's branding guidelines, 48dp) + "Continue without account"; signed-in: avatar/name/email, linked providers, devices list (revoke), sync scope toggles + status ("Last synced 2 min ago"), backup now/restore, **Delete account & data** (danger zone, re-auth, export-first offer, final confirmation by typing DELETE or biometric), sign out.
### 3.17 AI & Voice & Translate settings; Notes/Tasks; Skills builder (cards of steps with `+` insert, variable chips, test run panel); Typing stats; About (version, build, licenses with search, SBOM link, privacy policy, terms, open-source notices, "Rate", "Share").
### 3.19 Workshop
List of 18 Stations (card rows: icon, name, one-line description, enabled switch, tool count badge); tap a Station → "What's in this Station" sheet (tool list with icons, permissions needed, storage estimate) with an Enable/Disable action; search bar (Station + tool name + synonym search, per WS04); **My Bench manager** (drag to reorder up to 12 tools, remove, "suggest from my most-used" per AN03); Station usage report (last used, tidy-up action per WS07); link out to onboarding's Station-profile picker to re-run it anytime.
### 3.18 System surfaces
Launcher icon (adaptive, monochrome themed) · splash (Android 12 API: icon on theme background, ≤1s) · app shortcuts · Quick Settings tile · Pins widget (2×2 and 4×2: pin list with tap-to-copy) · share-target sheet ("Save to Sanskript") · text-selection menu entries · notification channels (only download progress/sync errors; opt-in) · permission rationale sheets (illustration + 2 lines + [Allow] [Not now]).

## 4. States every screen must implement
Loading · Empty · Populated · Error (cause + Retry) · Offline · Permission-needed · Large font (200%) · RTL · Dark/AMOLED · Tablet two-pane · Reduced motion · TalkBack order · Landscape.

## 5. Interaction rules
Immediate apply with undo snackbar (no Save buttons except forms); destructive actions confirm; long operations show progress and are cancelable; settings changes never require restart; unsaved-changes guard in editors; deep-linkable screens; search everywhere (settings, themes, languages, clips).
