# Dual Library Design System (Revision 6 Deliverable)

**Scope:** `Characters & Symbols` and `Visuals & Expressions` (`UniversalLibraryPanel` in `:keyboard-view`, backed by `:symbols`).  
**Spec authority:** `KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md` Revision 6 (§65–§84), `ICON_SYSTEM_STANDARD.md`, `docs/04_DESIGN_SYSTEM.md`, `docs/11_ICON_CATALOG.md`, `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md`.

## 1. Two launch points, two distinct icons
- Bottom-row index `0`: `KeyGlyph.SYMBOL_LIBRARY` (Material `emoji_symbols` character/music/percent vector) → opens `LibraryTab.CHARACTERS` (**Characters & Symbols**).
- Bottom-row index `2`: `KeyGlyph.EMOJI` (line smiley face vector) → opens `LibraryTab.VISUALS` (**Visuals & Expressions**).
- **Non-negotiable invariant:** Symbols and Emoji are **two different icons and never share an icon**, enforced by `BottomRowSeparateIconsTest`.

## 2. Visual personality & surface restraint
- Warm, calm, precise, flat — no glass blur, neon borders, gradients, or heavy per-cell shadows.
- Surface hierarchy:
  1. Base panel surface: `tokens.colors.spanelBackground` (Paper `#DACDC6`, Graphite `#242426`).
  2. Subtle grouped/control surface: `tokens.colors.spanelSurface` (Paper `#F5F1ED`, Graphite `#303034`).
  3. Flat character grid (Rev 6 §67.3/§69.3): unpressed `CHARACTERS` cells render directly on `spanelBackground`; `keyPressedBackground` appears on press only.
  4. Accent reserved for active tab, active category chip, and selected control (`tokens.colors.accent` / `tokens.colors.onAccent`).

## 3. Semantic token mapping (current Android tokens)
| Rev 6 semantic role | Current token (`ThemeTokens`) | Paper | Graphite |
|---|---|---|---|
| `surface.keyboard` | `colors.keyboardBackground` | `#DACDC6` | `#1C1C1E` |
| `surface.panel` | `colors.spanelBackground` | `#DACDC6` | `#242426` |
| `surface.item` / sheet | `colors.spanelSurface` | `#F5F1ED` | `#303034` |
| `text.primary` | `colors.spanelText` | `#252321` | `#F2F2F7` |
| `text.secondary` | `colors.spanelSecondaryText` | `#5A5756` | `#AEAEB2` |
| `accent.primary` | `colors.accent` | `#F3767D` | `#D6F36A` |
| `accent.onPrimary` | `colors.onAccent` | `#252321` | `#111411` |
| `state.pressed` | `colors.keyPressedBackground` | `#E5DCD5` | `#3A3A3D` |
| `state.error` | `colors.danger` | `#F3767D` | `#FF6B6B` |
| `state.success` | `colors.success` | `#7BD88F` | `#7BD88F` |

All paired text/background combinations (`spanelText` on `spanelBackground`/`spanelSurface`, `spanelSecondaryText` on `spanelBackground`/`spanelSurface`, `onAccent` on `accent`) are checked by `ThemeContrastTest`. Selected popup items in `LongPressPopup` use `onAccent` (never hard-coded white).

## 4. Typography & iconography
- UI legends consume `ThemeTokens.typography.weight` (Paper `300`, Graphite `400`; API 28+ exact weight, older APIs regular sans-serif, `isFakeBoldText = false`).
- Panel metrics (dp): Header `44`, Chip rail `34`, Chip pill `26`, Grid cell `>= 44` (adaptive columns via `LibraryPanelLayout.gridSpec`), Detail sheet `148` with three `48dp`-tall action buttons (`Insert`, `Copy`, `Favorite`/`Unfavorite`).
- Icons follow `ICON_SYSTEM_STANDARD.md` / Material Symbols Rounded family; toolbar non-AI glyphs use `MATERIAL_INK_GAIN_LIGHT = 0.82f`, while the toolbar AI mark keeps `MATERIAL_INK_GAIN = 0.90f` with a restrained translucent accent halo (`alpha = 48`). Key marks use `STROKE = 1.6f` (`STROKE_AI = 1.9f`).
- Missing glyphs never silently render tofu: `Paint.hasGlyph` (cached) falls back to `U+XXXX`.

## 5. Component inventory (mapped to code)
| Rev 6 concept | Current implementation |
|---|---|
| `LibraryShell`, `LibraryHeader`, `LibrarySwitcher`, `LibrarySearchField`, `CategoryChipRow`, `AdaptiveCharacterGrid`, `CharacterDetailSheet`, `InsertionFeedback`, `EmptyState` | `KeyboardView.kt` (`drawLibraryPanel*`, `libraryTouch*`), `LibraryPanelLayout.kt`, `LibraryPanelState.kt`, `LibraryPanelController.kt` |
| `CharacterVariantPopup` / `EmojiVariantPicker` / `CharacterSequenceTray` / `OnboardingHost` | Pending slices (tracked in `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md`) |
| `KaomojiTile`, `StickerGridTile`, `GifPreviewTile`, `MediaPreviewSheet` | Blocked on `H-14` (kaomoji licenses) / `H-8` (media providers) |
