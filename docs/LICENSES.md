# LICENSES & DATA PROVENANCE

## Application code
- Sanskript™ application code in this repository is original work unless a file states otherwise.
- No GPL/AGPL source (HeliBoard, AnySoftKeyboard, etc.) has been copied into the app. Reference projects listed in the sources were consulted for behaviour only; see `docs/09_DECISIONS_AND_ERRATA.md` §B.10.

## Stage 3 starter text-engine data (`engine-text/.../LexiconData.kt`)
- `BuiltInLexicon` contains small hand-authored starter word and bigram lists for EN, FR, DE and Nigerian Pidgin (`pcm`). They were written for this repository and are not copied from a third-party word list, frequency list or GPL corpus.
- Purpose: exercise and verify the Stage 3 engine (T01–T11, T13–T19, T25, T29, T31, AL01–AL07) with deterministic fixtures.
- Production language packs (larger dictionaries, language models, fonts, sounds) are **not bundled yet**. Each one must complete licence review and be recorded here with its source, licence, version and attribution before shipping (registry row PF03; Stage 7/8). `docs/23_ALGORITHMS.md §TI-12` forbids shipping GPL-derived word lists without legal review.
- Remaining risk: frequency ordering in the starter list is hand-set for fixture resolution (for example contextual `tru → try`) and is not a production frequency model.

## Keyboard layouts (`keyboard-layouts/src/main/assets/layouts/`)
- `qwerty.json`, `azerty.json`, `qwertz.json`, `dvorak.json`, `colemak.json` and `workman.json` are authored in this repository from the public keyboard layout definitions. Layout names are used descriptively; no vendor artwork or proprietary key maps are included.

## Fonts, icons, sounds, models
- Not added in Stage 3. When added, record the exact asset, licence text, source URL, version and attribution here and in the SBOM (Stage 10 gate).
- Toolbar and key glyphs (CR-0002/CR-0004): original vector paths in one **Google Material Symbols Rounded** visual family (`apps`, `content_paste`, `translate`, `auto_awesome`, `calculate`, `search`, `mic`, `emoji_symbols`, `sentiment_satisfied`). The `emoji_symbols` outline is redrawn from Google's Material Icons Round glyph; other custom artwork is original. No font or SVG asset is bundled. Google Material Icons/Symbols are licensed **Apache-2.0**; source: [Google Material Design Icons](https://github.com/google/material-design-icons). Include the Apache-2.0 notice in distribution notices.
