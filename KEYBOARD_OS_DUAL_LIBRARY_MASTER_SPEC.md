# KEYBOARD OS — DUAL UNIVERSAL LIBRARY MASTER SPECIFICATION

**Current version: Revision 6 (2026-12-17)**

**Root-level product and engineering requirement**  
**Primary libraries:** `Characters & Symbols` and `Visuals & Expressions`  
**Reference UI:** The supplied Sanskript/Keyboard OS screenshot showing the symbol-library key at the far left of the bottom row and the smiley/emoji key in the bottom row.  
**Status:** Authoritative root-level implementation specification — Revision 6 supersedes earlier revisions where more specific requirements are added; all prior functional/data requirements remain in force.  
**Data baseline researched:** Unicode 18.0.0, Unicode Emoji 18.0, CLDR 49 (December 16, 2026). Always verify pinned releases at build/release time.

---

## 0. Mission and non-negotiable product decision

Keyboard OS must provide a comprehensive, searchable, well-organized, fast and dependable library for everything a user may want to insert while typing.

The library has **exactly two primary user-facing categories**:

1. **CHARACTERS & SYMBOLS** — anything whose intended insertion is text: letters, scripts, digits, punctuation, currencies, mathematical notation, technical symbols, Unicode characters, combining marks, specialist notation and related text sequences.
2. **VISUALS & EXPRESSIONS** — visual or expressive content: emoji, emoji sequences, kaomojis, text emoticons, stickers, animated stickers, GIFs, reaction images, user-created visual packs and similar expressive media.

These are the only two top-level libraries. All other sections described below are subcategories within one of these two libraries. Do not create a third top-level library for GIFs, stickers, mathematics, Greek, flags, kaomojis or any other collection.

### 0.1 The two existing keyboard buttons are the launch points

Preserve the current Keyboard OS layout and the two buttons visible in the supplied screenshot:

- **Far-left bottom-row Symbols key** opens **Characters & Symbols** directly.
- **Smiley/Emoji key** opens **Visuals & Expressions** directly.

Do not swap these functions, merge them into one ambiguous picker, move them to unrelated toolbar positions, or add keyboard rows to accommodate the library.

The two buttons may open two entry views of one shared library framework. The shared framework must contain a clear two-tab switcher so the user can move between the two primary categories without closing the library.

### 0.2 Product promise and honest limits

The target is the **complete assigned Unicode repertoire supported by the selected Unicode release**, all officially defined emoji characters/sequences in that release, and broad, curated, searchable collections of kaomojis, text emoticons and legally usable visual media.

Do not claim that Unicode contains every symbol ever invented, every historic glyph, every sticker or every GIF. Some glyphs are not encoded in Unicode; some characters are private-use; some encoded characters require specialist fonts; some visual media is copyrighted or licensed by third parties. Represent these limitations honestly in the product and metadata.

The system must never invent a character, mislabel a glyph, silently substitute one character for another, or claim full device rendering where font support is absent.

---

# 1. Mandatory development gates

## Gate 0 — Read the project before making changes

Before any design, audit, code change, refactor, asset addition or feature implementation:

1. Recursively discover and read every project `.md` and `.markdown` file, including nested and hidden project documentation.
2. Read `ICON_SYSTEM_STANDARD.md` and every existing Keyboard OS master feature, architecture, design, input-engine and library specification.
3. Inspect the actual codebase, current keyboard screenshot, symbol key, emoji key, library-related components, data models, navigation, input insertion and persistence systems.
4. Build or update a documentation inventory so agents know what has been reviewed.
5. Compare the proposal with existing requirements and implementation.
6. Record genuine contradictions in `DOCUMENTATION_CONFLICTS.md`; do not silently override prior requirements.
7. Preserve all working keyboard features and the visual identity of the current keyboard.

If a referenced document is missing, report that fact. Do not pretend it was read.

## Gate 1 — Source and licensing verification

Before importing data or connecting a media provider:

- Verify the exact dataset version and source URL.
- Read the license/terms for that dataset, font or provider.
- Preserve required notices and attribution.
- Record the version, retrieval date, source and checksum.
- Do not scrape websites or copy random sticker/GIF collections without permission.
- Do not bundle provider content unless its terms explicitly permit it.

## Gate 2 — Design and implementation compatibility

Every feature must be integrated into the existing Keyboard OS architecture and `ICON_SYSTEM_STANDARD.md`.

Do not duplicate the existing keyboard input engine, key components, theme tokens, navigation state, favorites store or analytics system if suitable shared components already exist.

## Gate 3 — Verify the real application

Do not mark work complete because the code compiles or a static mockup looks correct. Run the real app, open both libraries from their actual keyboard buttons, search, insert content, return to typing and test on supported screen sizes.

---

# 2. Information architecture and entry behavior

## 2.1 Shared library shell

Create one reusable `UniversalLibraryPanel` (name may follow existing project conventions) with two primary tabs:

- `Characters & Symbols`
- `Visuals & Expressions`

Opening the Symbols key starts on `Characters & Symbols`. Opening the Emoji key starts on `Visuals & Expressions`.

Switching between tabs must preserve each tab's search query, scroll position, selected subcategory and temporary browsing state for the current session where practical.

The library should open **inside the keyboard/IME surface** rather than launching an unrelated full-screen activity that loses the active text field. Preserve the active input connection and keyboard session. If the platform or current architecture requires a different presentation, document why and maintain a reliable return-to-keyboard action.

## 2.2 Shared shell layout

Recommended hierarchy:

1. Compact panel header with close/back control and title.
2. Two-tab switcher for the two primary categories.
3. Search field with clear button.
4. Optional context-aware quick access row: Recent, Favorites and frequently used.
5. Horizontally scrollable subcategory chips or a compact category rail.
6. Scrollable, virtualized content grid/list.
7. Optional details/preview sheet for long-pressed items.

Do not overcrowd the limited keyboard height. Use a compact header, responsive grid, predictable scroll behavior and a clear back path. Do not insert a permanent third navigation row into the ordinary keyboard layout.

## 2.3 Shared behavior

Both libraries should support, as appropriate:

- Search.
- Browse by category and subcategory.
- Recently used.
- Favorites.
- Pinning/quick access.
- Copy or insert.
- Clearable search.
- Preview before insertion for complex items.
- Accessible names and focus behavior.
- Empty, loading, offline and error states.
- User customization without changing the two top-level categories.

Do not force the same interaction on all item types. A text character, emoji sequence, static sticker and animated GIF have different insertion and rendering requirements.

---

# 3. LIBRARY ONE — CHARACTERS & SYMBOLS

## 3.1 Definition

This library contains every assigned, supported text character and text sequence that Keyboard OS can safely expose for insertion. It is Unicode-driven, offline-first and searchable by glyph, official name, aliases, code point, script, block, category, language and descriptive keywords.

Emoji are presented primarily in `Visuals & Expressions` because that is the user's intended visual-expression entry point. Avoid duplicating the same emoji in ordinary character browsing unless a specific technical/search view deliberately exposes it. Keep one canonical record per encoded item and allow cross-library search where useful.

## 3.2 Required subcategories

The following are **nested subcategories**, not additional top-level categories. The application may display these as chips, a grid of collections or a category list. Add further categories automatically when the source data or carefully curated metadata supports them.

### A. All characters

A searchable, filterable view of all safe, assigned and supported characters in the pinned Unicode version, with optional inclusion filters for combining marks, controls, specialist characters and private-use areas.

### B. Letters, scripts and alphabets

Import the complete script inventory from Unicode data. Cover, where encoded:

- Latin and Latin extensions.
- Greek and Coptic.
- Cyrillic.
- Armenian and Georgian.
- Hebrew, Arabic, Syriac and related scripts.
- Devanagari and other Indic scripts.
- Thai, Lao, Khmer and Myanmar.
- Tibetan.
- Han, Hiragana, Katakana, Bopomofo and Hangul.
- Ethiopic and other African scripts.
- Canadian Aboriginal syllabics and other Indigenous scripts.
- Historical and ancient scripts.
- Phonetic alphabets and specialist transcription characters.
- Other scripts in the selected UCD release.

Do not manually maintain a short, incomplete list. Build the script inventory from the official data files and expose language/script filters.

### C. Accents, diacritics and combining marks

Include precomposed letters, modifier letters, combining marks, tone marks, vowel signs, diacritics, transliteration marks and supported sequences. Make it clear when a mark combines with a preceding base character. Provide a preview and safe insertion workflow for combining marks so users do not accidentally insert an invisible mark with no base.

### D. Punctuation and typography

Include basic and specialist punctuation: periods, commas, semicolons, colons, exclamation/question marks, inverted marks, apostrophes, quotation marks, guillemets, hyphens, dashes, minus signs, ellipses, slashes, brackets, braces, angle brackets, editorial marks, reference marks, paragraph/section signs, CJK punctuation, Arabic punctuation, Indic punctuation, full-width forms and historic/specialist punctuation.

Keep typographically distinct characters distinct. For example, hyphen-minus, hyphen, non-breaking hyphen, en dash, em dash and mathematical minus must not be silently treated as identical.

### E. Numbers and numeral systems

Include Western digits, Arabic-Indic digits, Extended Arabic-Indic digits, full-width digits, other script digits, Roman numerals, enclosed numbers, circled numbers, parenthesized numbers, fractions, ordinals, historic numeral systems and other encoded number forms.

Preserve the existing Keyboard OS superscript/subscript composition feature. It must remain possible to choose independent digits above and below a base character, including multi-digit sequences, subject to actual Unicode support.

### F. Currency and financial characters

Include currency symbols, monetary signs, historic currency characters, accounting signs and related financial notation. Store a currency symbol separately from currency identity. Where applicable, attach ISO 4217 code, official name, minor-unit metadata, status and version. A symbol such as `$` may represent multiple currencies; never assume a unique currency from a glyph alone.

### G. Mathematics and logic

Include arithmetic operators, comparison, equivalence, set theory, logic, calculus, integrals, summations, products, roots, fractions, superscripts, subscripts, relation symbols, arrows, geometry, algebra, number sets, probability/statistics, matrices, vectors, topology and mathematical alphanumeric characters.

Include specialist mathematical blocks from Unicode. Do not approximate missing characters with visually similar but semantically different glyphs.

### H. Greek and scientific notation

Include uppercase/lowercase Greek, variant Greek forms and scientific symbols used in physics, chemistry, engineering, mathematics, astronomy and statistics. Provide search synonyms such as `pi`, `alpha`, `theta`, `sigma`, `phi`, `omega` and their localized aliases where available.

### I. Arrows and directions

Include simple, double, diagonal, curved, hooked, dashed, harpoon, long, mathematical implication and specialist arrows.

### J. Geometric shapes and drawing characters

Include circles, squares, triangles, diamonds, stars, polygons, enclosed shapes, box-drawing characters, block elements, shading, borders, frames, line-drawing components and geometric patterns.

### K. Technical, computing and control notation

Include computing symbols, keyboard legends, command/control symbols, electrical and electronic notation, circuit symbols, technical drawing marks, OCR characters, APL and specialist technical alphabets. Separate visible printable symbols from control characters and invisible formatting controls.

### L. Units and measurement notation

Include measurement signs, SI unit symbols, prefixes, degree/temperature symbols, time/angle marks, scientific units, electrical units, energy, power, pressure, frequency, radiation and other encoded unit characters. Keep unit meaning metadata separate from glyph data.

### M. Music and sound notation

Include notes, rests, accidentals, clefs and encoded historic or specialist musical notation. Clearly distinguish printable notation symbols from ordinary alphabet letters.

### N. Cards, chess and games

Include playing-card suits, card symbols, chess pieces, draughts/checkers, dominoes, Mahjong tiles and other encoded game notation.

### O. Cultural, religious, historical and traditional signs

Include encoded religious, cultural, astronomical, astrological, alchemical, heraldic, historic, traditional and calendrical signs. Provide accurate neutral descriptions and do not infer cultural meaning from resemblance alone.

### P. Braille, shorthand and specialist systems

Include Unicode Braille patterns, SignWriting, shorthand and other specialist encoded systems. Provide appropriate subcategory-specific browsing and metadata.

### Q. Other Unicode characters

Include all other assigned, permitted and supported Unicode characters not already represented. A category mapping must not be a filter that accidentally discards valid characters.

## 3.3 Official character-data sources

Use the Unicode Character Database (UCD) release pinned by the project. Research baseline for this specification: **Unicode 18.0.0**.

Official source:

- UCD directory: https://www.unicode.org/Public/18.0.0/ucd/
- UAX #44: https://www.unicode.org/reports/tr44/

Import the relevant official files from the pinned release, including (as applicable):

- `UnicodeData.txt` — core character records and names.
- `Blocks.txt` — block assignment.
- `Scripts.txt` — script property.
- `ScriptExtensions.txt` — script extensions.
- `PropList.txt` — binary properties.
- `DerivedCoreProperties.txt` — derived properties.
- `NameAliases.txt` — formal aliases.
- `NamedSequences.txt` and `NamedSequencesProv.txt` — named sequences.
- `StandardizedVariants.txt` — standardized variation sequences.
- `CaseFolding.txt` and `SpecialCasing.txt` — casing behavior.
- `BidiBrackets.txt` and `BidiMirroring.txt` — bidirectional behavior.
- `EastAsianWidth.txt` — width properties.
- `DerivedAge.txt` — age/version metadata.
- Other official UCD files needed by the feature set.

The exact file set must follow the pinned UCD release and its documentation. Do not use an unrelated third-party symbol list as the authoritative source.

## 3.4 Localized names and search annotations

Use Unicode CLDR release data, research baseline **CLDR 49**, for localized names, annotations, keyword synonyms and internationalized labels where available.

Official sources:

- CLDR releases: https://cldr.unicode.org/index/downloads
- CLDR 49 release notes: https://cldr.unicode.org/downloads/cldr-49
- CLDR specification: https://www.unicode.org/reports/tr35/

CLDR 49 release notes state that the release was updated for Unicode 18, including new emoji annotations and sorting updates. CLDR locale coverage varies; do not claim every name is translated into every language. Fall back cleanly to English or the Unicode character name.

## 3.5 Currency reference data

Use the current official ISO 4217 maintenance source (SIX) for currency codes and metadata, separately from Unicode glyph data. Store the source/version and currency status. Do not treat all currency symbols as unique.

---

# 4. LIBRARY TWO — VISUALS & EXPRESSIONS

## 4.1 Definition

This library contains expressive items selected visually rather than browsed primarily as ordinary text characters. It includes emoji, emoticon strings, kaomojis and actual media assets.

### A. Emoji

Import the complete official emoji character and sequence set from the pinned Unicode Emoji release. Research baseline: **Unicode Emoji 18.0**.

Official sources:

- Emoji charts: https://unicode.org/emoji/charts/
- UTS #51: https://www.unicode.org/reports/tr51/
- Emoji sequences: https://www.unicode.org/Public/emoji/18.0/emoji-sequences.txt (verify exact release path before ingestion)

Use the matching official data-file locations published by the selected release. Do not scrape emoji charts as the implementation dataset.

Subcategories:

- Smileys and emotion.
- People and body.
- Gestures and hand signs.
- Animals and nature.
- Food and drink.
- Travel and places.
- Activities and sports.
- Objects.
- Symbols.
- Flags.
- Recently added.
- Emoji components and variants (advanced/internal where appropriate).

Support:

- Fully-qualified emoji.
- Recommended emoji ZWJ sequences.
- Skin-tone modifier sequences.
- Gender/profession/role sequences where defined.
- Family and multi-person sequences.
- Keycap sequences.
- Regional indicator flags.
- Valid tag flag sequences.
- Emoji/text presentation selectors as specified.
- Recently added emoji.

Generate the recommended fully-qualified sequences for normal user insertion. Do not construct arbitrary invalid ZWJ combinations. Unicode UTS #51 defines RGI emoji and sequence classes; use the official files, including `emoji-data.txt`, `emoji-sequences.txt`, `emoji-zwj-sequences.txt`, `emoji-variation-sequences.txt` and `emoji-test.txt` for the relevant version.

Support a long-press skin-tone chooser on applicable emoji. Preserve the chosen modifier preference without forcing it onto emoji that do not support it. Include a clear reset to default.

### B. Kaomojis

Create a curated, searchable offline catalogue of multi-character Japanese-style and international kaomojis. No authoritative universal kaomoji standard/database exists, so maintain source and editorial metadata for each curated pack.

Subcategories may include:

- Happy and friendly.
- Love and affection.
- Sad and crying.
- Angry and frustrated.
- Shocked and surprised.
- Confused and thinking.
- Shrugging.
- Apology and bowing.
- Animals.
- Dancing and celebration.
- Greetings.
- Gestures and actions.
- Sleepy and tired.
- Mischievous.
- Cute and decorative.

Each item is an exact text sequence. Insert it as text with its spacing and punctuation preserved.

### C. Text emoticons

Include classic ASCII and Unicode text emoticons such as `:)`, `:-D`, `;)`, `:P`, `<3`, `T_T`, `O_O` and `¯\\_(ツ)_/¯`. Maintain an editable/curated data pack with language, tone, tags and provenance. Do not assume that a text emoticon is a single Unicode character.

### D. Stickers

Support:

- Static stickers.
- Animated stickers.
- Transparent sticker assets.
- Sticker packs.
- Favorites and recents.
- Pack previews and management.
- User-imported stickers.
- User-created packs where supported.

Potential formats may include PNG, WebP, animated WebP, APNG, GIF and supported vector/animation formats. Validate format support on the actual target platform and editor. Do not assume all host applications accept stickers through the keyboard.

### E. GIFs and animated reactions

Support provider-backed search, trending content, categories, previews, pagination, favorites, recents and share/insert flows. Search should accept the user's exact phrase, use locale where supported and offer safe-search/content-rating filters.

### F. Reaction images and memes

Support legally usable reaction images and template packs with source attribution and content ratings. Do not scrape, rehost or bundle copyrighted media without permission. Provide user-imported images and properly licensed packs.

### G. Personal visual collection

Allow a user to:

- Import supported images/stickers.
- Create custom sticker packs.
- Favorite and pin items.
- Remove personal items.
- Organize personal packs.
- Search personal content.
- Export personal packs when permitted.

This collection remains inside `Visuals & Expressions`.

## 4.2 Media-provider strategy — important current constraint

Build a provider-agnostic media adapter. Do not hardwire the UI or database to one GIF provider.

Provider research as of December 16, 2026:

- Tenor's official quickstart states that, as of January 2026, it is no longer accepting new API clients. Do **not** assume a new Keyboard OS project can obtain a new Tenor API key. Use Tenor only if the project already has valid authorized access and the terms allow the intended use.
- GIPHY documents searchable GIF and sticker catalogues, trending/search endpoints and multiple languages. Its beta keys are rate-limited (the documentation states 100 searches/API calls per hour); higher production access requires an application/review. GIPHY requires conspicuous Powered by GIPHY attribution and compliance with its terms. Follow current platform-specific rules, including client-side search requirements where specified.
- A provider-neutral adapter must allow another licensed provider, an owned catalogue, user-created packs or imported media if a provider is unavailable.

Official provider references:

- Tenor API quickstart: https://developers.google.com/tenor/guides/quickstart
- Tenor attribution: https://developers.google.com/tenor/guides/attribution
- GIPHY API: https://developers.giphy.com/docs/api/
- GIPHY API terms: https://support.giphy.com/hc/en-us/articles/360028134111-GIPHY-API-Terms-of-Service

Do not promise unlimited/free access. Provider keys, rates, quotas, caching, content rating, branding, attribution, analytics and regional availability are provider-controlled. Verify the exact current contract before shipping.

---

# 5. SEARCH — ONE OF THE MOST IMPORTANT FEATURES

A large library without excellent search is not useful. Search must be first-class, fast and available in both primary categories.

## 5.1 Search behavior

- Search updates as the user types, with debounce appropriate to local/remote search.
- Clear button restores the current subcategory.
- Recent searches are optional and user-clearable.
- Search must work offline for local character data, emoji data, kaomojis, text emoticons and saved packs.
- Remote GIF/sticker searches require connectivity; show clear offline state and retain local results.
- Preserve the active primary category. Do not unexpectedly mix media results into character results.
- Offer a deliberate `Search both libraries`/global results mode only if it does not confuse the two-category architecture.

## 5.2 Character search fields

Index:

- Visible glyph or sequence.
- Unicode character name.
- Formal character aliases.
- Code point(s), including `U+XXXX` and hexadecimal input.
- Script and script extensions.
- Block.
- General category and relevant derived properties.
- Localized CLDR names/annotations.
- CLDR keywords and synonyms.
- Language names and transliteration terms where reliable.
- Human-written tags for specialist collections.

Examples of desired search behavior:

- `pi` finds `π` and the appropriate pi-related items.
- `greek omega` finds `Ω` and `ω`.
- `not equal` finds `≠`.
- `em dash` finds `—`.
- `U+221E` finds `∞`.
- `naira` finds `₦`.
- `superscript five` finds `⁵`.
- `subscript three` finds `₃`.
- `arabic comma` finds `،`.
- Search by pasting a symbol finds that exact item and related entries.

Use normalized search keys and aliases, but preserve original characters exactly. Do not normalize inserted output in a way that changes its intended semantics.

## 5.3 Visuals search fields

Index:

- Emoji short name.
- Emoji official annotations and keywords.
- Emotion, expression and action tags.
- Kaomoji meaning and exact text sequence.
- Sticker/GIF provider metadata and tags.
- Language/locale.
- User collection and pack names.
- Source/provider and content rating.

Examples: `happy`, `laughing`, `sorry`, `facepalm`, `celebrate`, `good morning`, `love`, `shrug`, `dancing`, `cat`, `thank you`, `thinking`, `crying`.

Support emoji-to-media discovery where useful: an emoji can suggest related stickers/GIFs, but must not silently replace the user's typed query.

## 5.4 Search ranking

Recommended ranking order:

1. Exact glyph/sequence/code point or exact name.
2. Exact official alias or localized annotation.
3. Exact category and curated tag.
4. Prefix match.
5. Token match.
6. Fuzzy/typo-tolerant match.
7. Related semantic suggestions.

Favorites and recents may personalize ordering, but must not bury exact matches. Provide a predictable way to clear personalization.

---

# 6. REACHABILITY, INSERTION AND USER EXPERIENCE

## 6.1 Character tile interaction

- Tap a character: insert the exact text character/sequence into the active field.
- Long-press: show details and secondary actions such as Copy, Favorite, Pin, Share where appropriate.
- Detail view: display glyph preview, Unicode name, code point(s), script/block, official alias and a concise description if reliable.
- For combining marks: show a base-plus-mark preview and explain that it modifies the preceding base.
- For invisible or formatting characters: show a visible explanatory label and explicit confirmation; never insert invisibly from an ordinary tap.
- For variation selectors, bidi controls, joiners and other format characters: expose only in a clearly marked advanced view unless there is a compelling normal-user case.

## 6.2 Emoji interaction

- Tap inserts the exact official sequence.
- Long-press offers skin-tone/variant options when supported, plus Favorite and Details.
- Recently used and frequently used are accessible near the top.
- Category changes should not reset the user's scroll state unnecessarily.

## 6.3 Kaomoji and text emoticon interaction

- Tap inserts the complete sequence.
- Provide preview of the exact text before insertion.
- Preserve intentional spaces, punctuation and combining characters.
- Long-press can reveal meaning/tags, Favorite, Copy and Share.

## 6.4 Sticker/GIF interaction

- Tap selects a preview; a second clear action sends/inserts it if required by the host/editor.
- Show source and attribution required by the provider.
- Do not pretend media was inserted if the host text field cannot accept it.
- Where supported on Android, use the platform rich-content pathway (`InputConnection.commitContent`/`InputContentInfo`) with the required MIME types, content URI permissions and editor capability checks.
- If the active editor does not support rich content, offer an honest fallback such as Copy, Share, Open in app or a text alternative if one exists. Do not paste a raw remote URL into the user's message without their intent.
- Keep preview renditions lightweight; load full resolution only when needed.

Android references:

- Input method guide: https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- InputConnection API: https://developer.android.com/reference/android/view/inputmethod/InputConnection

## 6.5 Recent, favorites and pins

Separate recent/favorite states by item type and library, while offering a common quick-access view where helpful.

- Recents update only after successful insertion/share, not merely preview.
- Users can clear recents.
- Favorites persist across app restarts.
- Favorites must not be lost when a dataset version updates; use stable identifiers.
- Users can pin frequently used categories or packs.
- Add optional personal collections such as `Math`, `French punctuation`, `Work`, `Kaomojis` or `My stickers`.

---

# 7. DATA ARCHITECTURE

## 7.1 Separate canonical data from presentation

Use two data domains with a shared search/navigation shell:

- Character domain: Unicode character/sequence records and CLDR metadata.
- Visual domain: emoji sequence records, kaomoji/text-emoticon records, sticker/GIF provider records and personal assets.

Do not store all assets as an undifferentiated string list.

## 7.2 Suggested record models

### Character record

- Stable ID (for a scalar, code point-based; for sequence, full sequence-based).
- Exact text payload.
- Code point array.
- Official Unicode name or sequence name where available.
- Formal aliases.
- Unicode version introduced.
- Script and script extensions.
- Block.
- General category and relevant properties.
- Search keywords and localized annotations.
- Display classification (printable, combining, format, control, private-use, etc.).
- Font/rendering support status where determinable.
- Source file/version.
- License/provenance metadata.

### Emoji record

- Stable sequence ID.
- Exact Unicode sequence.
- Code point array.
- Fully-qualified/minimally-qualified/unqualified/component status.
- CLDR short name and annotations.
- Category/subcategory.
- Skin-tone capability and variant links.
- ZWJ/flag/keycap/tag classification.
- Unicode Emoji version.
- Preview/rendering metadata.

### Text expression record

- Stable ID.
- Exact text sequence.
- Display preview.
- Name/meaning.
- Emotion/action tags.
- Locale/cultural notes where known.
- Category.
- Provenance/author/license.

### Media asset record

- Stable provider or local ID.
- Asset type: sticker, animated sticker, GIF, reaction image, user asset.
- Preview URL/local URI.
- Rendition URLs/format/dimensions/duration where provided.
- Provider and source attribution.
- Creator/source metadata where available.
- Search tags and locale.
- Content rating/safety classification.
- Terms/rights status.
- Cache policy and expiry.
- Pack/favorite metadata.

## 7.3 Canonical identity and deduplication

- A Unicode scalar is identified by its code point.
- A Unicode/emoji sequence is identified by its exact ordered code-point sequence plus its data-version context.
- A kaomoji/text emoticon is identified by exact text payload and curated record ID; visually similar strings are not automatically duplicates.
- Remote media is identified by provider ID and source.
- User media has a local UUID and user ownership metadata.

Do not deduplicate distinct characters merely because they look alike. Do not merge `-`, `−`, `–` and `—`. Do not merge different normalization forms without preserving the source representation and semantic distinctions.

## 7.4 Offline-first data

Offline by default for:

- Assigned character metadata.
- Search index for characters.
- Emoji character/sequence catalogue and names.
- Curated kaomojis and text emoticons.
- User favorites, recents and personal text collections.
- Downloaded/saved stickers where permitted.

Online for:

- Trending media.
- Remote GIF/sticker search.
- New media catalogue updates.
- Optional cloud synchronization.

Never require internet connectivity to insert normal Unicode characters or browse the core character catalogue.

## 7.5 Versioned update pipeline

Build a reproducible import/generation tool. Do not download and parse the entire Unicode dataset at every keyboard startup.

Pipeline:

1. Select/pin a Unicode version.
2. Download the official release files.
3. Verify HTTPS, checksums where published, and expected version headers.
4. Parse and validate source files.
5. Generate normalized local data and search indexes.
6. Run completeness and regression tests.
7. Produce a versioned database/assets package.
8. Ship/update it through the app's normal release mechanism or a signed update mechanism.
9. Preserve user favorites/recents using stable IDs.
10. Record import metadata and license notices.

A future Unicode/CLDR update must not silently change an existing character's stored payload.

---

# 8. DATABASE AND SEARCH IMPLEMENTATION

Use the project's existing local persistence/search technology if it is fit for purpose. Do not introduce a second competing database without a documented reason.

Recommended capabilities:

- Full-text search for names, aliases and tags.
- Indexed code point lookup.
- Indexed script/block/category filters.
- Tokenization appropriate for multilingual names.
- Accent-insensitive matching for search only, without modifying inserted content.
- Exact glyph/codepoint search.
- Locale-aware annotation search.
- Fast category pagination.
- Search results virtualized/lazy rendered.

A relational store with full-text search (for example SQLite FTS where compatible with the current stack) is a reasonable baseline. Choose the implementation based on the actual app architecture, not by blindly following this example.

Performance targets:

- Library opens without noticeable keyboard lag.
- Local search feels immediate on ordinary devices.
- Category grid scroll remains smooth with large datasets.
- Search results load incrementally.
- Images are decoded only when visible or near-visible.
- Media cache is size-bounded and evictable.

Measure actual performance; do not claim these targets pass without profiling.

---

# 9. RENDERING, FONT COVERAGE AND UNICODE SAFETY

## 9.1 Unicode is not a font

An encoded character does not guarantee that the active font can draw it. The same character can look different across platforms and fonts.

- Use platform/system fonts where possible.
- Detect or gracefully handle missing glyphs.
- Consider an appropriately licensed fallback font for supported scripts.
- Do not extract font data from Unicode code charts.
- Do not assume a fallback font covers every script or all CJK/ancient ideographs.
- Provide an explanatory placeholder in the library if a glyph cannot be rendered, while retaining its exact code-point data and insertion behavior where appropriate.

Noto Emoji may be considered for emoji/font rendering if it fits the product's needs and licensing/format constraints; verify its current repository license and Android font compatibility before bundling. Do not bundle fonts or glyph artwork without checking the exact file license.

## 9.2 Grapheme clusters and sequences

Use Unicode text segmentation guidance. Emoji sequences can contain multiple code points but behave as one user-perceived grapheme. Combining marks, variation selectors and ZWJ sequences must be handled carefully for cursor movement, deletion, selection, display and insertion.

Use Unicode Standard Annex #29 for grapheme/word segmentation and UTS #51 for emoji sequence behavior.

- UAX #29: https://www.unicode.org/reports/tr29/
- UTS #51: https://www.unicode.org/reports/tr51/

## 9.3 Bidirectional text

Support RTL scripts and mixed LTR/RTL text. Do not reorder the stored code-point sequence based on visual display. Search, preview, insertion, cursor placement and popup alignment must be tested for Arabic, Hebrew and mixed text.

## 9.4 Unsafe or non-user-facing characters

Do not display every code point as if it were a safe printable glyph. Exclude from ordinary browsing or clearly gate:

- Surrogates and noncharacters.
- Unassigned code points.
- Private-use characters without an installed/provider font mapping.
- Control characters and invisible formatting controls.
- Bidi overrides/isolates and other potentially deceptive formatting characters.
- Combining marks that have no base context.
- Deprecated or discouraged characters, unless an advanced category is deliberately provided.

Advanced users may access a clearly marked technical view with name, code point, effect and confirmation. Never insert a dangerous or invisible formatting character on a casual tap.

---

# 10. MEDIA SAFETY, RIGHTS, PRIVACY AND RELIABILITY

- Apply an appropriate content-rating filter for GIFs/stickers/reaction media.
- Provide safe-search behavior and clear controls.
- Do not fetch explicit/adult content by default.
- Do not scrape third-party sites.
- Respect provider branding, attribution, caching, rate limits, analytics and user-content terms.
- Allow users to report/hide inappropriate results.
- Do not upload the user's typed text, clipboard contents or full message to a media provider.
- Send only the explicit search query required for a user-initiated remote media search.
- Make remote search and online content availability clear.
- Store personal collections locally unless the user explicitly enables sync.
- Use platform-approved content URIs/permissions for rich media insertion.
- Do not silently convert a GIF/sticker into an external link.
- If media cannot be inserted into the active editor, offer a truthful fallback.
- Avoid storing remote media indefinitely unless provider terms allow it.

---

# 11. CUSTOMIZATION AND POWER FEATURES

The following should be planned as enhancements without compromising the simple two-library design.

## 11.1 Quick access

- Recent characters.
- Recent emoji.
- Recent kaomojis.
- Recent stickers/GIFs.
- Favorites.
- Pinned subcategories.
- Custom collections.
- Frequently used ranking.

## 11.2 User personalization

- Preferred emoji skin tone.
- Preferred regional/locale search language.
- Favorite scripts and specialist categories.
- Grid density/size if accessibility allows.
- Show/hide advanced technical characters.
- Search history on/off and clear history.
- Media content rating.
- Download/cache settings.
- Haptic feedback preferences.

## 11.3 Character details

For a selected character, optionally show:

- Glyph.
- Official name.
- Code point(s).
- Script and block.
- Category.
- Character aliases.
- Unicode version.
- Normalization notes where relevant.
- Copy character.
- Copy code point.
- Add to favorites.
- Related characters.

## 11.4 Related character suggestions

After selecting a character, optionally show related variants, such as:

- Uppercase/lowercase.
- Accent variants.
- Greek variants.
- Superscript/subscript forms.
- Enclosed number forms.
- Similar punctuation styles.
- Currency variants.

Related results must be semantically/metadata-based and must not imply that lookalike characters are interchangeable.

## 11.5 Collections and saved packs

Allow personal collections inside the relevant main library, e.g.:

- My Mathematics.
- French punctuation.
- Greek letters.
- Currency shortcuts.
- Kaomojis I use.
- Work reactions.
- My sticker packs.

The main library remains exactly two categories.

---

# 12. UI REQUIREMENTS FOR THE EXISTING KEYBOARD

Use the current supplied keyboard screenshot as the reference for entry points and overall keyboard proportions.

1. Keep the far-left bottom-row Symbols key; it opens `Characters & Symbols`.
2. Keep the smiley/Emoji key; it opens `Visuals & Expressions`.
3. Keep both buttons in their current positions unless an existing authoritative layout specification says otherwise.
4. Do not add a new keyboard row to host the libraries.
5. Do not change the seven-icon toolbar to accommodate these panels.
6. Use the existing warm beige/ivory Keyboard OS design system and `ICON_SYSTEM_STANDARD.md`.
7. Keep the library panel compact but readable within the IME surface.
8. Show two clear primary tabs inside the library.
9. Keep search prominent and accessible with one tap.
10. Allow the panel to close/back to the ordinary keyboard without losing the current editor or cursor state.
11. Preserve the last-opened subcategory and useful scroll state.
12. Provide loading, empty, offline and provider-error states that match the design system.

The Symbols key must not open a basic `#` page. It opens the complete text-character catalogue.

The Emoji key must not open only the standard Unicode emoji grid. It opens the complete `Visuals & Expressions` catalogue, including emoji, kaomojis, text emoticons, stickers and GIFs.

---

# 13. IMPLEMENTATION PHASES

Do not attempt to build every remote media capability in one untested change. Deliver the full architecture in controlled, testable phases while keeping the two-library experience coherent.

## P0 — Core library foundations

- Gate 0 documentation review.
- Two launch buttons correctly routed to two primary tabs.
- Shared library shell.
- Search UI.
- UCD import pipeline and local character database.
- Full assigned/safe character catalogue for pinned version.
- Core subcategories and metadata.
- Emoji 18.0 catalogue and sequences.
- Offline search for characters and emoji.
- Tap-to-insert exact text.
- Recent/favorites.
- Unicode-safe handling and basic details sheet.

## P1 — Complete text/expressive catalogue

- Full character subcategory mapping.
- CLDR localized names and keywords.
- Advanced character detail panel.
- Kaomoji catalogue.
- Text emoticon catalogue.
- Skin-tone/variant picker.
- Custom collections.
- Advanced/invisible-character safety behavior.
- Search improvements and ranking.
- RTL, grapheme and font fallback testing.

## P2 — Visual media integration

- Sticker browsing and packs.
- GIF provider adapter.
- Provider approval/keys and attribution.
- Trending and remote search.
- Content ratings and safe search.
- Image/GIF preview and caching.
- Android rich-content insertion and fallbacks.
- User-imported stickers and personal packs.

## P3 — Advanced personalization

- Related character/emoji suggestions.
- Cross-library semantic discovery.
- User-created collections and pack export.
- Optional cloud sync.
- New-version data update pipeline.
- Usage-informed quick access with privacy controls.

A phase may be called complete only when its acceptance tests pass. Do not present an API mock or hardcoded sample grid as a production library.

---

# 14. REQUIRED TEST PLAN

## 14.1 Navigation and entry tests

- Symbols key opens Characters & Symbols.
- Emoji key opens Visuals & Expressions.
- Switching primary tabs works.
- Closing returns to normal keyboard.
- Current text field and cursor are preserved.
- No extra keyboard row is introduced.
- Panel works in light/dark themes and supported orientations.

## 14.2 Character-data completeness tests

- Imported assigned-character count reconciles with the pinned source after documented exclusions.
- Every exposed character has a valid source record and stable ID.
- No duplicate canonical IDs.
- All script/block/category fields parse correctly.
- Search by glyph, name, alias and U+ code point works.
- Combining marks are identified.
- Formatting controls are not casually inserted.
- Currency symbols are not misrepresented as unique currency identities.
- Version upgrade preserves favorites and recent references.

## 14.3 Emoji tests

- Every official RGI emoji sequence in the pinned release is loaded.
- Fully-qualified sequences are preferred for insertion.
- Skin tones work where permitted.
- ZWJ sequences remain intact.
- Flags and keycaps are correct.
- Grapheme-aware deletion removes a complete emoji sequence as one perceived character.
- Search by CLDR short name/keyword works.
- Font fallback and unsupported rendering are graceful.

## 14.4 Visuals and Expressions tests

- Kaomoji insertion preserves every code point and space.
- Text emoticons insert as exact strings.
- Sticker/GIF search handles loading, pagination, empty and error states.
- Provider attribution is displayed correctly.
- Content rating/safe search is enforced.
- Offline saved content remains accessible.
- User imports can be removed and managed.
- Rich-content insertion is tested in compatible and incompatible apps.
- No raw media URL is inserted unexpectedly.

## 14.5 Search and performance tests

- Search exact glyph and code point.
- Search synonyms and localized terms.
- Search typo tolerance.
- Search while offline.
- Search in both primary categories without result leakage.
- Clear query restores the selected category.
- Large category lists scroll smoothly.
- Search and opening the library do not introduce visible typing lag.
- Cache limits and cleanup work.

## 14.6 Privacy and rights tests

- Character search remains local.
- Personal favorites/collections remain local unless sync is explicitly enabled.
- No typed message or clipboard content is sent to media providers.
- Remote query is sent only after the user initiates media search.
- Provider attribution and content policies are honored.
- All bundled assets have recorded source and license status.

---

# 15. REQUIRED PROJECT DELIVERABLES

Create or update the following project documents/artifacts, following existing project naming conventions where equivalent files already exist:

- `PROJECT_DOCUMENTATION_INDEX.md` — include this specification and source documents.
- `PROJECT_REQUIREMENTS_REGISTER.md` — register both libraries and their acceptance criteria.
- `CHARACTER_DATA_SOURCES.md` — exact UCD/CLDR/ISO sources, versions, checksums and license notices.
- `VISUAL_MEDIA_SOURCES_AND_RIGHTS.md` — provider, API approval, terms, attribution, caching and user-import rules.
- `LIBRARY_DATA_SCHEMA.md` — canonical data models and ID strategy.
- `LIBRARY_TEST_PLAN.md` — data completeness, insertion, search, accessibility and provider tests.
- `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md` — mark each feature accurately as missing, partial, implemented or tested.

Do not create duplicate documents if the project already has an authoritative equivalent. Update the existing source of truth instead.

---

# 16. FINAL ACCEPTANCE CRITERIA

The complete feature is accepted only when:

1. There are exactly two primary libraries: Characters & Symbols and Visuals & Expressions.
2. The existing bottom-left Symbols key opens Characters & Symbols.
3. The existing smiley/Emoji key opens Visuals & Expressions.
4. The two libraries have a shared, coherent, searchable interface.
5. The character library is generated from official, versioned Unicode data rather than a manually typed sample list.
6. CLDR names/annotations are used for search where available.
7. All required character subcategories are represented without dropping valid assigned characters.
8. Currency metadata is distinct from glyph metadata.
9. Superscript/subscript composition remains available and is not broken.
10. The emoji catalogue includes official characters and sequences, not just base emoji.
11. Kaomojis and text emoticons are searchable offline text sequences.
12. Stickers and GIFs use authorized sources and correct insertion pathways.
13. Search works by glyph, name, alias, code point, keyword and relevant locale metadata.
14. Favorites, recents and personal collections work.
15. The core character and emoji libraries work offline.
16. Font limitations, invisible controls and unsupported characters are handled honestly and safely.
17. No existing keyboard layout or key function is unintentionally changed.
18. No undocumented provider, licensing or privacy dependency is introduced.
19. The real application has been tested end to end.
20. Documentation and the master feature checklist accurately describe the shipped implementation.

---

# 17. FINAL DIRECTIVE TO EVERY AI CODING AGENT

Do not interpret this as a request to add a small symbol popup or a basic emoji picker.

Build a complete dual-library system for Keyboard OS.

The bottom-left Symbols key is the entrance to the world's assigned and supported text-character repertoire. The smiley/Emoji key is the entrance to expressive visual content.

The user must be able to find what they need by browsing, searching, recents, favorites or personal collections, and insert it without losing the active text field.

Do not substitute a few hardcoded examples for official datasets. Do not pretend that all visual media is part of Unicode. Do not scrape copyrighted content. Do not silently hide unsupported characters. Do not compromise ordinary keyboard typing.

**The two categories are fixed. The catalogues must be data-driven. Search and reachability are core functionality. Insertion must be real. The implementation must be tested.**

---

# 18. OFFICIAL RESEARCH REFERENCES

The following sources informed this specification. The implementation agent must re-check current versions, download locations, terms and API availability before shipping.

## Unicode character data and standards

- Unicode 18.0.0 UCD directory: https://www.unicode.org/Public/18.0.0/ucd/
- UAX #44 — Unicode Character Database: https://www.unicode.org/reports/tr44/
- UAX #29 — Unicode Text Segmentation: https://www.unicode.org/reports/tr29/
- Unicode terms and licensing FAQ: https://www.unicode.org/faq/unicode_license.html

## Emoji

- Unicode Emoji 18.0 charts: https://unicode.org/emoji/charts/
- UTS #51 — Unicode Emoji: https://www.unicode.org/reports/tr51/
- Emoji sequence chart: https://unicode.org/emoji/charts/emoji-sequences.html
- Full emoji list: https://unicode.org/emoji/charts/full-emoji-list.html

## Localization

- CLDR releases/downloads: https://cldr.unicode.org/index/downloads
- CLDR 49 release notes: https://cldr.unicode.org/downloads/cldr-49
- UTS #35 — Unicode Common Locale Data & Rules: https://www.unicode.org/reports/tr35/

## Currency

- SIX — ISO 4217 currency code maintenance: https://www.six-group.com/en/products-services/financial-information/data-standards.html

## Android keyboard and rich content

- Android — Create an input method: https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- Android `InputConnection`: https://developer.android.com/reference/android/view/inputmethod/InputConnection

## GIF and sticker providers

- GIPHY developer documentation: https://developers.giphy.com/docs/api/
- GIPHY API terms: https://support.giphy.com/hc/en-us/articles/360028134111-GIPHY-API-Terms-of-Service
- Tenor API quickstart and availability notes: https://developers.google.com/tenor/guides/quickstart
- Tenor attribution: https://developers.google.com/tenor/guides/attribution

## Emoji font option

- Google Noto Emoji repository and license details: https://github.com/googlefonts/noto-emoji

---

**Document owner:** Keyboard OS product specification  
**Change policy:** Amend only through documented decisions. Keep implementation, data versions, provider terms and tests synchronized with this specification.

---

# REVISION 2 — COMPLETENESS AUDIT, GAP CLOSURE AND ADVANCED CAPABILITIES

**Revision date:** 2026-12-16  
**Purpose:** This section extends and tightens the original specification after a line-by-line coverage audit. It does not remove the original two-library architecture or any existing requirement. If a statement in this addendum is more specific than an earlier statement, use the more specific rule.

## 19. Audit result: gaps found and corrected

The original specification establishes the correct two-library architecture and covers the major Unicode, emoji, kaomoji, sticker and GIF families. However, it was not yet safe to call it complete. The following requirements were missing, too general, or not expressed as verifiable acceptance criteria. They are now mandatory:

1. **Complete Unicode property coverage:** explicitly account for every Unicode General_Category, Script, Block and relevant derived property, rather than relying only on a hand-curated subject list.
2. **Complete official data inputs:** include the wider UCD files and specialist data such as Unihan, Unikemet, named sequences, standardized variants, CJK radical/stroke data and ideographic variant references where relevant.
3. **CJK/ideographic depth:** provide Han character readings, radical/stroke information, variant relationships and lookup by traditional/simplified forms where authoritative data supports it.
4. **Emoji variant depth:** explicitly support all officially listed RGI skin-tone, multi-person, hair-component, direction, gender/role, keycap, flag, tag and ZWJ sequences. Do not invent arbitrary combinations.
5. **Per-emoji skin-tone preferences:** include default tone, per-item override, reset-to-default and valid multi-person variant selection.
6. **Text art:** add ASCII art, Unicode art, text banners, dividers, borders, decorative text compositions and other copyable expressive strings to Visuals & Expressions.
7. **Custom visual creation:** plan user-created sticker packs, image-to-sticker workflows, crop/outline tools where feasible, captions, and custom avatar/character collections. These are optional advanced features and require consent and local privacy controls.
8. **Media format and playback policy:** explicitly specify static/animated formats, reduced-motion behavior, data-saving previews, animation controls, caching and deletion.
9. **Complete recents model:** track recent items separately for characters, emoji, kaomoji, emoticons, stickers, GIFs and custom packs; include clear-history controls and insertion-success semantics.
10. **Search coverage:** support exact code point, code point ranges, Unicode name, alias, sequence, locale annotation, transliteration/search alias, glyph paste, semantic terms and media tags. Add optional voice and visual lookup as experimental enhancements.
11. **Symbol composition tools:** connect existing superscript/subscript composition, combining-mark insertion, multi-character sequences and future formula/snippet builders to the library.
12. **Data completeness manifest:** add machine-generated import reports, source checksums, excluded-range reports, duplicate checks and version-to-version diffs.
13. **Unicode normalization safeguards:** distinguish search normalization from inserted text and never apply compatibility normalization to a user's chosen character without explicit intent.
14. **Security and confusable awareness:** identify dangerous invisible/bidi controls and visually confusable characters in details and advanced views without rewriting ordinary user text.
15. **Accessibility and reduced motion:** add explicit scalable previews, screen-reader labels, keyboard navigation/focus, touch-target, contrast and animation preferences.
16. **Provider-failure behavior:** make remote media failure, rate limits, blocked content, revoked API keys, region restrictions and provider shutdown recoverable without breaking offline content.
17. **Localization quality:** disclose the actual CLDR locale coverage and provide fallback labels; never imply every annotation exists in every language.
18. **User-created data portability:** define export/import and migration for favorites, collections, custom kaomojis, text art and user sticker packs.
19. **Clear distinction between Unicode, font glyphs and media assets:** an encoded character, a rendered glyph and a licensed image are different things; the UI and data model must not conflate them.
20. **Independent library verification:** require data-level, insertion-level, rendering-level, accessibility and rights tests—not merely screenshots or successful compilation.

The previous specification already covered many basics such as the two launcher buttons, the main script families, punctuation, currency, maths, emoji, kaomoji, stickers, GIFs, recents, favorites, offline access, privacy and provider licensing. Keep those requirements. This revision closes the gaps above.

## 20. Unicode repertoire completeness must be measurable

### 20.1 Import the complete assigned repertoire, not a sample catalogue

The character catalogue is generated from the pinned official Unicode Character Database (UCD), not manually entered lists. The displayed categories are curated views over canonical data; they must never determine which assigned characters are imported.

For each pinned Unicode version, generate a `unicode_coverage_manifest.json` (or the project's equivalent) containing:

- Unicode release/version and import timestamp.
- Source file URLs and exact filenames.
- Downloaded file checksums (SHA-256 where feasible).
- Total code-point range considered.
- Counts by General_Category.
- Counts by Script and Script_Extensions.
- Counts by Block.
- Counts of assigned, unassigned, private-use, noncharacter, control, format, combining and reserved code points.
- Counts of named sequences, standardized variants and imported specialist sequences.
- Counts intentionally excluded from ordinary browsing, with reasons.
- Counts exposed only in Advanced/Technical view.
- Missing metadata and missing-font-coverage counts where determinable.
- Duplicate canonical IDs and unresolved records (must be zero or explicitly explained).
- A comparison report against the previous imported release.

A release import must fail validation if assigned printable records are silently dropped, categories do not reconcile with source data, IDs collide, sequence order changes or source files are missing.

### 20.2 General_Category coverage matrix

Explicitly test the Unicode General_Category families:

| Family | Subcategories | Product treatment |
|---|---|---|
| Letters (`L`) | `Lu`, `Ll`, `Lt`, `Lm`, `Lo` | Normal script/letter browsing |
| Marks (`M`) | `Mn`, `Mc`, `Me` | Diacritics, vowel signs, enclosing marks; safe preview/insertion rules |
| Numbers (`N`) | `Nd`, `Nl`, `No` | Decimal digits, letter numbers, other numbers, fractions and enclosed forms |
| Punctuation (`P`) | `Pc`, `Pd`, `Ps`, `Pe`, `Pi`, `Pf`, `Po` | Dedicated punctuation/typography browsing |
| Symbols (`S`) | `Sm`, `Sc`, `Sk`, `So` | Mathematics, currency, modifiers and other symbols |
| Separators (`Z`) | `Zs`, `Zl`, `Zp` | Advanced/clearly labelled spacing and separator characters |
| Other (`C`) | `Cc`, `Cf`, `Cs`, `Co`, `Cn` | Do not treat as normal printable characters; handle with safety rules and advanced views |

`Cn` is unassigned in the pinned version; it is not part of the ordinary insertable catalogue. Surrogates and noncharacters must not be exposed as normal text. Private-use characters require a glyph/font mapping or explicit advanced/raw-code-point presentation. Control and format characters require an explanatory UI and deliberate action.

### 20.3 Do not omit specialist UCD/Unicode data

In addition to the files listed in Section 3, inspect the complete file inventory for the pinned UCD release and consume the files relevant to the product, including as applicable:

- `NamesList.txt` for richer character annotations/cross-references.
- `Unihan.zip` and its readings, variants, numeric values, radical/stroke counts and dictionary-like data.
- `CJKRadicals.txt` and `EquivalentUnifiedIdeograph.txt`.
- `EmojiSources.txt` where needed for source mappings.
- `Unikemet.txt` for Egyptian hieroglyphic metadata where relevant.
- `JurchenSources.txt`, `NushuSources.txt`, `SealSources.txt`, `TangutSources.txt` and other specialist source files in that release.
- All applicable derived properties and property-value alias files.
- Named sequences and standardized variation data.

Use the official Unicode release index as the authoritative file inventory. Do not infer that a character family is absent merely because it is not in the first set of files previously imported.

### 20.4 Ideographic and CJK discovery

For Han ideographs and related CJK characters, add advanced discovery by:

- Character and code point.
- Unicode name/description where available.
- Unihan readings (with language/reading type labels where available).
- Radical and stroke count where authoritative data supports it.
- CJK compatibility/unified relationship metadata.
- Traditional/simplified variant relationships where documented.
- Ideographic variation sequences and registered variation data where supported.

Never assume two regional glyph forms are interchangeable merely because they share a code point or look similar. Clearly distinguish code-point identity, glyph variants, compatibility ideographs and registered variation sequences.

### 20.5 Character metadata completeness

Each record should be able to show, when available:

- Official Unicode name.
- Name aliases.
- Code point(s).
- Unicode version introduced.
- General_Category.
- Script and Script_Extensions.
- Block.
- Canonical combining class.
- Bidi_Class and mirroring/mapping metadata where relevant.
- Decomposition/normalization properties.
- Numeric value/type where relevant.
- East Asian width.
- Emoji properties where relevant.
- Standardized/named sequence membership.
- Related variants.
- Font-rendering availability status.
- Source/version provenance.

Missing fields must be represented as unknown/not supplied, not invented.

## 21. Emoji completeness and personalization — expanded requirements

### 21.1 Official emoji data is the source of truth

For the pinned Emoji version, ingest the official versioned files, including where provided:

- `emoji-data.txt`.
- `emoji-sequences.txt`.
- `emoji-zwj-sequences.txt`.
- `emoji-variation-sequences.txt`.
- `emoji-test.txt`.
- `ReadMe.txt` and other release-specific documentation.

Keep the exact Unicode/Emoji version and source file checksums. Generate normal keyboard insertion primarily from fully-qualified RGI sequences as recommended by UTS #51. Do not manufacture arbitrary ZWJ strings and claim they are standard emoji.

### 21.2 Skin tones — complete interaction model

For emoji that support modifiers:

- Show the default emoji plus all supported skin-tone variants.
- Provide a long-press tone picker or a clear variant affordance.
- Support five standard modifier choices where defined, plus the unmodified default.
- Provide a user-level preferred default skin tone.
- Allow an individual emoji to override the global preference.
- Provide `Reset to default` and `No modifier` choices.
- Do not add a modifier to emoji that do not support it.
- Do not split a multi-code-point sequence while applying a modifier.

For multi-person emoji, only offer combinations listed as valid/recommended in the pinned official sequence data. Follow the exact UTS #51 construction rules: where a multi-person sequence uses skin-tone modifiers, apply modifiers to all applicable person characters as required by the standard; do not create a mixture of modified and unmodified people when the standard disallows it. Where the official data permits independently modified participants, expose only those listed combinations. Never construct a visually plausible but invalid sequence. Generate only fully-qualified RGI sequences for ordinary keyboard insertion.

### 21.3 Other emoji variants

Support, where officially defined in the pinned data:

- Gender-neutral and gender-sign variants.
- Profession and role sequences.
- Hair components (red-haired, curly-haired, white-haired, bald and any new officially listed components).
- Directional variants/indicators.
- Emoji presentation versus text presentation where defined.
- Keycap sequences.
- Regional-indicator flags.
- Valid subdivision/tag flags.
- ZWJ family/couple/group sequences.
- Multi-person handshakes and gestures.
- Emoji components as building blocks only in an advanced/composer interface; do not present modifiers as ordinary standalone emoji if they are not independently useful.

Treat the official sequence data for the pinned version as exhaustive. New Unicode releases may add or revise variant families; the update pipeline must discover them instead of relying on this prose list.

### 21.4 Emoji discovery and quick actions

Add:

- Recently used emoji.
- Frequently used emoji (separate from chronological recents).
- Favorites.
- Custom emoji collections.
- Long-press variants.
- Search by official/localized name, synonym, emotion, activity, object and phrase.
- Search by pasted emoji.
- Recently added section.
- Optional `similar emoji` and `related reactions` suggestions.
- Clear recent history.
- Optional disable personalization/usage ranking.

A preview does not count as use. Update recents only after the insertion succeeds.

### 21.5 Emoji combinations and mashups

Provide two explicitly different capabilities:

1. **Unicode emoji sequence selection:** only official valid sequences and components from Unicode data.
2. **Custom visual mashups:** an optional creator that combines licensed or user-owned visual assets into a new sticker/image. The result is a media asset in `Visuals & Expressions`, not a fabricated Unicode emoji sequence.

Do not copy proprietary Emoji Kitchen or platform-specific artwork. Make the source/license of every creator asset clear.

## 22. Visuals & Expressions — missing content types and creation tools

The previous spec covered emoji, kaomoji, text emoticons, stickers, GIFs, memes, avatars and custom graphics in broad terms. Add these explicit catalogues and workflows.

### 22.1 ASCII art and Unicode text art

Include a curated, searchable collection of copyable multi-line or single-line text compositions:

- ASCII faces and scenes.
- Unicode character art.
- Animals and creatures.
- Hearts and romance.
- Flowers and nature.
- Stars and decorative patterns.
- Borders, separators and dividers.
- Text banners and headings.
- Celebration art.
- Shrug/table-flip/action art.
- Terminal/retro art.
- Minimal message decorations.

Preserve every space, tab and line break. Show an exact preview. Offer `Insert`, `Copy` and `Favorite`. Warn that multi-line art may not align in proportional fonts or narrow fields. Keep these in Visuals & Expressions because their purpose is expressive visual composition, even though their payload is text.

### 22.2 Reaction phrases and quick expressions

Include localized ready-to-send text reactions and short expressive phrases, such as greetings, thanks, apologies, congratulations, agreement, disagreement, encouragement, celebration and common chat responses. These are text snippets, not stickers. Let users create, edit, delete, favorite and organize their own phrases. Do not auto-send them; tapping inserts into the active field.

### 22.3 Custom sticker studio

Plan an optional on-device creation flow:

- Import a user-selected image or take a new photo only with explicit permission.
- Crop subject/region.
- Remove background only if the on-device or selected service can do it reliably.
- Add outline, simple border, caption or decoration.
- Create static sticker and supported animated sticker from user-owned assets.
- Preview on transparent and colored backgrounds.
- Save to a user-owned pack.
- Rename, reorder, export and delete packs.

Do not upload source photos by default. Make any network processing explicit. Do not claim that every animation format is accepted by every host app.

### 22.4 Avatar and character collections

Allow user-owned or licensed avatar/character assets, expressive poses and reaction sets. Do not include proprietary Bitmoji, Memoji or other third-party character packs without authorization. A generic custom avatar creator may be developed as a separate optional feature within Visuals & Expressions.

### 22.5 Media formats and animation control

The media renderer must support a validated allowlist appropriate to the app/platform, potentially including:

- Static PNG, JPEG and WebP.
- Animated GIF.
- Animated WebP.
- APNG where platform support exists.
- Vector assets such as SVG only through a safe, sanitized renderer.
- Lottie only if an approved runtime and asset licensing are present.
- Other platform-native formats only after explicit compatibility tests.

For every format, record what the app can preview, cache, export and actually insert. Sanitize untrusted SVG/vector input. Apply file-size, dimensions, frame-count, duration and decompression limits.

Provide:

- Reduced-motion setting.
- Auto-play on/off.
- Preview only when visible (or near-visible).
- Pause/stop control where practical.
- Data-saver rendition preference.
- Wi-Fi-only download option.
- Maximum cache size and clear-cache action.
- No automatic audio playback.

### 22.6 GIF/sticker provider resilience

The provider adapter must support provider replacement and must expose capability flags for search, trending, stickers, animated stickers, attribution, ratings, locale, analytics and insertion format. Provider-specific behavior must stay inside its adapter.

If an API is unavailable, key is rejected, rate limit is reached, region is unsupported or terms change, show a useful message and keep local libraries operational. Never make the whole Visuals & Expressions panel depend on one vendor.

## 23. Recents, favorites, personalization and reachability — full model

### 23.1 Separate recent feeds

Maintain distinct chronological recents for:

- Characters & Symbols overall.
- Individual character subcategories where helpful.
- Emoji.
- Kaomojis.
- Text emoticons.
- ASCII/Unicode art.
- Stickers.
- GIFs.
- Reaction phrases.
- User collections/packs.

A common `Recent` quick-access view may merge recent items, but must label item types and preserve correct insertion behavior.

### 23.2 Usage semantics

- Preview/open does not count as use.
- Inserted character/text counts only after the input connection confirms or the application can otherwise verify the action.
- Failed insertion must not move an item to the top of recents.
- Media counts as used only after successful handoff/share confirmation to the extent the platform can report it.
- Keep chronological recency separate from frequency-based ranking.
- Do not infer that a user likes sensitive content from a single insertion.

### 23.3 Favorites and collections

- Favorite/unfavorite from grids and detail views.
- Pin subcategories and collections.
- User-created collections within either of the two main libraries.
- Reorder collections.
- Duplicate detection by canonical identity where safe.
- Bulk add/remove.
- Export/import personal text collections and media pack manifests where rights permit.
- Deletion and undo for user-owned collection changes.

### 23.4 Personalization settings

- Preferred emoji skin tone.
- Per-emoji tone override.
- Search language/locale.
- Recently used count/clear policy.
- Enable/disable frequency ranking.
- Show/hide technical characters.
- Grid density and preview size.
- Auto-play/reduced-motion.
- Media content rating/safe-search setting.
- Data-saving/download settings.
- Haptic feedback.
- Search history on/off.
- Personal collection backup/sync opt-in.

All settings must have sensible defaults and be easy to reset.

## 24. Advanced discovery and productivity features

These are recommended differentiators. They must not delay or compromise P0 core insertion and search.

### 24.1 Unicode code-point explorer

Allow browsing by code point, block, script and Unicode version. Support hex entry such as `U+03B1`, ranges and next/previous character navigation. Make unassigned and unsafe records visibly distinct and non-insertable by default.

### 24.2 Character inspector and related forms

Show detailed metadata and safely discover uppercase/lowercase, accent variants, related punctuation, number forms, mathematical variants and official sequence variants. Similar-looking characters must be labelled as visually similar, not semantically identical.

### 24.3 Text/symbol composer

Provide a compact composer that can assemble a multi-character expression before insertion. It should support:

- Independent superscript and subscript sequences (retain the existing feature).
- Combining marks with preview.
- Multiple selected symbols as one insertion transaction.
- Common fraction/ratio and mathematical snippets using actual supported characters.
- User-saved snippets.
- Undo as one logical transaction where supported.

Do not represent a rich mathematical layout as plain text if the target editor cannot render it. Explain when Unicode is a visual approximation rather than semantic math markup.

### 24.4 Multi-select tray

Allow users to temporarily collect several characters, emoji, kaomojis or text-art items and insert/copy them together in a user-controlled order. Keep media items separate from text insertion unless the target editor supports rich content.

### 24.5 Search by voice, draw or image (experimental)

- Voice search may convert a user's spoken request into a local character/emoji/media query, only after explicit microphone action.
- Draw-to-search may identify a glyph only for scripts with a tested recognition model and must show confidence/results for user confirmation.
- Camera/image lookup may help identify a printed symbol, but must be opt-in, privacy-aware and processed on-device where feasible.

These are optional experiments, not prerequisites for the baseline library. Never claim universal recognition across all scripts.

### 24.6 Context-aware recommendations

Offer a small optional quick-access row based on input context (e.g., punctuation in prose, mathematical symbols in a math-related field, currency in numeric/financial entry) only when the platform exposes reliable input-field context. Never inspect or upload the user's message to guess context. User can disable recommendations.

## 25. Unicode correctness, normalization and safety — stricter rules

### 25.1 Normalization

Follow Unicode Standard Annex #15. Search may create normalized keys for matching, but the inserted payload must preserve the canonical record's exact intended character/sequence. Do not apply NFKC/NFKD to inserted characters automatically; compatibility normalization can transform superscripts/subscripts, fractions, width variants and other distinctions. Use normalization only for a documented search or comparison purpose.

Keep original payload and one or more search-normalized indexes separate.

### 25.2 Grapheme and sequence boundaries

Follow UAX #29 for grapheme/word/sentence segmentation and UTS #51 for emoji sequences. Treat supported emoji ZWJ, flag, modifier and keycap sequences as complete insertion/deletion units. Never split a sequence while applying skin tone or inserting an emoji variant.

### 25.3 Bidirectional text

Follow UAX #9. Test RTL and mixed-direction strings. Do not reverse stored code-point order to match visual placement. Ensure previews and copy/insert actions preserve the exact sequence.

### 25.4 Security and deceptive characters

Use Unicode Technical Standard #39 as guidance for identifying confusables and risky mixed-script content. The library must:

- Clearly label invisible controls and format characters.
- Explain the function of bidi controls, isolates, joiners and zero-width characters.
- Warn when a character can make displayed text misleading.
- Never silently insert bidi overrides or other risky invisible controls from ordinary browsing.
- Keep technical insertion behind an explicit advanced action.
- Avoid changing user-authored text automatically based only on confusable detection.

### 25.5 Font fallback and coverage

Maintain a coverage report by script and by representative character/sequence. A single `canDisplay` check is not enough for every complex shaping system; test actual rendering with shaping, combining marks, joining behavior, variation sequences and emoji. Distinguish `encoded`, `font-supported`, `correctly-shaped` and `insertable` states.

## 26. Accessibility and inclusive design

- Screen-reader labels must use localized official/curated names, not announce only a glyph.
- Provide a larger character preview and adjustable grid density.
- Do not rely on color alone to mark selected, favorited, unsafe or unavailable items.
- Ensure clear focus order and focus restoration when opening/closing the library.
- Provide meaningful keyboard/assistive navigation where platform APIs support it.
- Meet relevant platform accessibility requirements and WCAG guidance where applicable; W3C WCAG 2.2 SC 2.5.8 gives a 24×24 CSS-pixel target minimum subject to stated exceptions, while important touch controls should generally be larger.
- Test high contrast, larger font settings, magnification, screen readers and reduced motion.
- Avoid flicker and constant auto-playing media.
- Provide text alternatives for visual media metadata where available.

## 27. Data, media, privacy and reliability controls

### 27.1 Privacy

- Keep character search and local library usage on-device.
- Send only the query explicitly entered for a remote media search.
- Never transmit typed text, password contents, clipboard contents or the current conversation to media services.
- Ask before importing photos, enabling cloud sync or uploading assets for processing.
- Make analytics/provider tracking transparent and comply with provider requirements and applicable law.
- Provide clear data deletion and export controls.

### 27.2 Media safety

- Apply provider content ratings and safe-search filters.
- Offer user reporting and source blocking where provider terms allow.
- Provide conservative default content filtering.
- Do not expose unmoderated third-party media by default.
- Make third-party source/provider identity clear where attribution is required.

### 27.3 Storage and network

- Bound image/video caches by size and age.
- Use low-resolution preview renditions and load higher-resolution assets only when needed.
- Cancel offscreen requests.
- Handle retries, offline errors, rate limits, revoked credentials and schema changes.
- Provide download controls and Wi-Fi-only settings.
- Avoid background media downloads unless user-enabled.

### 27.4 Licensing and provenance

Every bundled/user/remote asset must have a provenance record containing source, creator if available, license/terms, attribution, permitted use, modification permission, storage/caching restriction and deletion policy. Do not infer that an image found online is safe to redistribute. GIPHY or any other provider must be rechecked before release; a previous approval or API key does not guarantee permanent production access.

## 28. Expanded verification matrix and automated coverage

In addition to Section 14, add these test suites.

### 28.1 Data import and completeness

- Reconcile all Unicode 18.0.0 assigned code points in the imported manifest against official UCD data.
- Reconcile scripts, blocks and General_Category counts.
- Report all excluded code points/ranges and reasons.
- Reconcile official emoji RGI sets and sequence counts against the pinned release.
- Verify every multi-person/skin-tone sequence against official sequence data.
- Verify Unihan and specialist data imports where included.
- Validate source checksums, parser version and reproducibility.
- Test upgrade/downgrade migration without losing user-created data.

### 28.2 Normalization and safety

- Test NFC/NFD equivalence in search without changing insertion payload.
- Test that NFKC/NFKD is never applied to insertion by default.
- Test combining mark preview and insertion.
- Test bidi controls and invisible-character warning flows.
- Test confusable warnings without automatic rewriting.
- Test RTL and mixed LTR/RTL examples.

### 28.3 Emoji variants

- Every official RGI skin-tone sequence is available.
- Multi-person combinations are exactly those in the official release files.
- Hair, direction, gender/role and flag variants are available where officially defined.
- Default skin tone and per-item override persist correctly.
- Reset-to-default works.
- Unsupported variants are not displayed as selectable options.

### 28.4 Visual expression data

- Every text art entry preserves whitespace and newlines.
- Custom sticker pack export/import preserves asset IDs and metadata where permitted.
- Imported media is validated for size, format and malformed content.
- Reduced-motion prevents unwanted auto-play.
- Cache quotas and deletion work.
- Provider outage does not break emoji, kaomoji, emoticon or local sticker browsing.

### 28.5 Recents and personalization

- Preview does not modify recents.
- Failed insert does not modify recents.
- Successful insert updates the right type-specific recent feed.
- Clearing recents does not delete favorites.
- Removing a favorite does not remove the source character/asset.
- Pinned collections survive app restart and supported version migrations.
- User can disable usage ranking and clear search history.

### 28.6 Accessibility and performance

- Screen reader announces names and action labels.
- Focus is restored to the active keyboard/editor.
- Touch targets and spacing are tested on small screens.
- Font scaling and high contrast are tested.
- Reduced motion and data saver are tested.
- Opening/searching/scrolling the library does not introduce keyboard typing lag.
- Large datasets are virtualized and never rendered as one enormous eager view.

## 29. New project deliverables — add to the original deliverable list

Create or update the following, without duplicating an existing source of truth:

- `unicode_coverage_manifest.json` — machine-generated Unicode import reconciliation.
- `emoji_coverage_manifest.json` — exact RGI emoji sequence reconciliation.
- `FONT_SCRIPT_COVERAGE.md` — encoded/rendered/shaped coverage and limitations.
- `MEDIA_FORMAT_SUPPORT.md` — preview, insertion, export and platform support by format.
- `MEDIA_RIGHTS_REGISTER.csv` or equivalent — rights/provenance for bundled and curated assets.
- `PERSONALIZATION_AND_RECENTS_SPEC.md` — recent/favorite/skin-tone/custom collection behavior.
- `UNICODE_SECURITY_AND_NORMALIZATION.md` — exact safe handling of normalization, bidi, invisible and confusable characters.

Keep these generated reports synchronized with the data import pipeline.

## 30. Final definition of “complete”

Do not describe the library as “every symbol that exists in the world.” That is not a verifiable technical scope: new characters can be encoded, private-use glyphs vary by font, some historical symbols are not encoded, and stickers/GIFs are licensed media catalogues rather than a finite Unicode set.

Use this precise product claim instead:

> Keyboard OS provides the complete assigned character repertoire and relevant named/standardized sequences for its pinned Unicode release, the official RGI emoji repertoire for its pinned Emoji release, and broad, searchable, curated or licensed collections of text expressions and visual media. It clearly identifies data version, source, rendering support, licensing and any intentional exclusions.

A release may be marked **catalogue-complete for version X** only when:

1. Every required source file for the pinned version is imported or explicitly excluded with a documented reason.
2. The generated coverage manifests reconcile with those sources.
3. All official RGI emoji sequences in the pinned version are tested.
4. All categories are searchable and reachable from the two specified buttons.
5. Characters and emoji insert exactly as intended.
6. Recents, favorites, skin-tone preferences and user collections pass tests.
7. Visual media obeys license/provider terms and has functional insertion/fallback behavior.
8. Accessibility, offline behavior, font coverage and Unicode safety limitations are documented.
9. The actual application passes automated and device-level tests.
10. All project documentation and the master checklist are synchronized.

---

# 31. Updated official references for Revision 2

Implementation agents must verify the current release and the exact contents/terms before each major data import or production release.

## Unicode character database and version inventory

- Unicode 18.0.0: https://www.unicode.org/versions/Unicode18.0.0/
- UCD 18.0.0 files: https://www.unicode.org/Public/18.0.0/ucd/
- UAX #44 — UCD: https://www.unicode.org/reports/tr44/
- UAX #15 — Normalization: https://www.unicode.org/reports/tr15/
- UAX #29 — Text Segmentation: https://www.unicode.org/reports/tr29/
- UAX #9 — Bidirectional Algorithm: https://www.unicode.org/reports/tr9/
- UTS #39 — Security Mechanisms: https://www.unicode.org/reports/tr39/
- UAX #38 — Unihan Database: https://www.unicode.org/reports/tr38/
- Ideographic Variation Database: https://www.unicode.org/ivd/

## Emoji and localization

- UTS #51 — Unicode Emoji: https://www.unicode.org/reports/tr51/
- Official latest emoji data directory: https://unicode.org/Public/emoji/latest/
- Emoji charts: https://unicode.org/emoji/charts/
- CLDR 49 release notes: https://cldr.unicode.org/downloads/cldr-49
- CLDR releases: https://cldr.unicode.org/index/downloads
- UTS #35 — CLDR: https://www.unicode.org/reports/tr35/

## Currency

- SIX — ISO 4217 maintenance information: https://www.six-group.com/en/products-services/financial-information/data-standards.html

## Media and APIs

- GIPHY API documentation: https://developers.giphy.com/docs/api/
- GIPHY API endpoints: https://developers.giphy.com/docs/api/endpoint/
- GIPHY terms: https://support.giphy.com/hc/en-us/articles/360028134111-GIPHY-API-Terms-of-Service
- Tenor API availability/quickstart: https://developers.google.com/tenor/guides/quickstart
- Tenor attribution: https://developers.google.com/tenor/guides/attribution

## Platform insertion and accessibility

- Android input method guide: https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- Android `InputConnection`: https://developer.android.com/reference/android/view/inputmethod/InputConnection
- W3C WCAG 2.2 target size minimum: https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum
- Noto Emoji repository (verify exact licenses/assets before bundling): https://github.com/googlefonts/noto-emoji

---

# 32. Revision history

- **Revision 1:** Established two primary libraries, Unicode/CLDR/emoji data foundations, search, insertion, recents/favorites, offline data, visual media provider strategy, privacy, testing and deliverables.
- **Revision 2 (2026-12-16):** Audited Revision 1 and closed gaps in complete Unicode property/data coverage, Unihan/CJK specialist data, emoji variant/skin-tone behavior, text art, media creation/formats, full recents/personalization, advanced search/composition, normalization/security, accessibility, provider resilience, measurable data manifests and the definition of completeness.

**Change-control rule:** Future agents must read the complete document and the project documentation gate before modifying either library. Any new data source, content provider, character family, visual media type or insertion mechanism must be added to the coverage register and tests before being considered complete.

---

# REVISION 3 — PRODUCT EXPERIENCE, DISCOVERY, PERSONALIZATION AND COMMUNITY-RESEARCH EXPANSION

**Revision date:** 2026-12-16  
**Status:** Authoritative expansion. This revision retains all Revision 1 and Revision 2 requirements and adds product, UX, personalization, platform and verification requirements.  
**Precedence:** Where Revision 3 is more specific than an earlier section, Revision 3 takes precedence. It does not change the two-library architecture or the user's two existing keyboard entry points.

## 33. Revision 3 mission and fixed product decisions

The two library buttons shown in the current Keyboard OS screenshot are the permanent entry points:

- The bottom-left **Characters & Symbols** key opens the text-character library.
- The smiley/Emoji key opens **Visuals & Expressions**.

These are not suggestions. Do not replace, merge, relocate or reinterpret these functions without an explicit product decision.

The product must feel like a premium, fast, compact extension of the keyboard—not a separate app that unexpectedly changes the position of the text field or resizes the host application's composing area.

### 33.1 Exact definition of the two libraries

**Characters & Symbols** contains text that can be inserted as characters or text sequences: letters, scripts, digits, punctuation, currencies, mathematical/scientific notation, technical characters, combining marks, Unicode sequences, text decorations, and user-created text snippets/symbol collections.

**Visuals & Expressions** contains expressive assets: official emoji and emoji sequences, kaomojis, text emoticons, ASCII/Unicode art compositions, stickers, animated stickers, GIFs, reaction images, memes, user-created visual packs, avatars and other authorized visual content.

ASCII art and text-based expressions are technically text, but they belong in Visuals & Expressions because their primary purpose is expressive composition. They may be cross-indexed in Character search when a query matches them, but the canonical record belongs to one library only.

### 33.2 Honest scope

Do not claim “every symbol ever invented” or “every sticker/GIF in existence.” A verifiable promise is:

- Complete assigned Unicode character coverage for the pinned release, with documented treatment of non-printing, private-use, unassigned and noncharacter ranges.
- Complete official emoji sequence coverage for the pinned Emoji release, based on the official data files and the selected RGI policy.
- Comprehensive script-specific and specialist data where Unicode/authoritative sources provide it.
- Broad, curated, searchable kaomoji/text-expression collections.
- Licensed/provider-backed and user-created visual media.
- A pipeline that continuously identifies newly encoded characters, new emoji, new content packs and unavailable assets.

Do not imply that all encoded characters render on every device or that all visual media can be redistributed.

---

## 34. Mandatory stable-height and no-jump library UX

This is a critical usability requirement reinforced by community reports about emoji panels changing keyboard height and moving the host application's text composer.

### 34.1 Stable IME geometry

When the user switches between:

- Normal typing keyboard;
- Characters & Symbols;
- Visuals & Expressions;
- Emoji search;
- Sticker/GIF search;
- Favorites;
- Recents;
- Character detail/preview;

the keyboard panel must preserve its outer height and screen anchor wherever the platform permits. Do not make the host text field jump up or down merely because the user opened emoji search or changed a library tab.

Use a fixed-height library viewport derived from the current keyboard/IME bounds. Reflow the content inside that viewport. Do not add a new permanent row above or below the keyboard to accommodate a library feature.

If a platform forces a resize or changes the available IME bounds, adapt internally and document the platform behavior. Never fight the system in a way that causes a broken or clipped UI.

### 34.2 Stable header and search

Use a compact header that does not expand vertically when search is activated.

Preferred behavior:

- Header contains the two library tabs and a compact search affordance.
- Activating search expands/replaces content within the same header height, not by adding an extra row that increases the panel height.
- Search field remains reachable while results scroll.
- Category navigation remains available or can be returned to with one clear action.
- Search keyboard focus is managed deliberately; opening the library must not unexpectedly steal text-field focus unless the user taps the library search field.

Search visibility may be configurable, but core search must always be reachable.

### 34.3 No-jump transition rules

- Do not change the host app's text input area position when switching tabs.
- Do not animate the whole keyboard height unnecessarily.
- Do not reset scroll position when switching away and back within the same session.
- Do not collapse a search result list unexpectedly after inserting one result.
- Do not reset the active search when switching a subcategory unless the user explicitly clears it.
- Keep panel transitions short, restrained and interruptible.

### 34.4 Compact and comfortable density

Offer user-selectable density modes where screen space permits:

- **Comfortable:** larger item cells and generous spacing.
- **Balanced:** recommended default.
- **Compact:** more visible rows/columns and less scrolling.

Density changes the grid layout, not the outer keyboard height. Do not simply make emoji illegibly small. Respect font scaling and touch-target minimums.

For emoji specifically, provide a row-density preference or an automatic device-size-based layout. A compact view should show more emoji choices per viewport without making each item too difficult to tap. Keep a comfortable setting available.

---

## 35. Refined library information architecture and navigation

The two top-level categories remain exactly as defined in Section 0. Subcategories and quick filters live inside them. Revision 4 adds contextual long-press discovery so compact grids can expose related character variants without displaying every variant at once.

### 35.1 Shared shell

Recommended compact structure:

1. Two-tab switcher: Characters & Symbols | Visuals & Expressions.
2. Compact search control in the same fixed-height header.
3. Quick-access strip: Recent | Most Used | Favorites | Pinned (only show applicable shortcuts; allow the user to customize them).
4. Horizontally scrollable category chips or compact category rail.
5. Virtualized content area.
6. Optional compact detail/preview sheet.

The shell must not require all of these controls to occupy separate vertical rows. Consolidate them intelligently for the available width and height.

### 35.2 Remember the user's place

Maintain separate navigation state for each primary library:

- Last selected subcategory.
- Scroll position.
- Search query.
- Selected filter.
- Density preference.
- Last-used locale/script filter.
- Expanded/collapsed state of quick access.

Restore this state when the user returns during the same session. Persistent restoration across sessions should be configurable and privacy-safe.

### 35.3 Category discovery

Support both:

- A compact horizontal category chip strip for frequent browsing.
- A searchable “Browse all categories” directory for the full inventory.

Do not attempt to squeeze dozens of categories into one horizontal strip. Use search, pinned categories and a browse-all directory. Keep the first level simple; expose specialist material progressively.

### 35.4 Category landing experiences

For Characters & Symbols, show useful entry collections such as:

- Recent;
- Most Used;
- Favorites;
- Punctuation;
- Mathematics;
- Currency;
- Greek;
- Arrows;
- Accents;
- Scripts;
- All Characters.

For Visuals & Expressions, show:

- Recent Emoji;
- Most Used Emoji;
- Favorites;
- Smileys;
- People;
- Animals & Nature;
- Food;
- Activities;
- Travel & Objects;
- Symbols & Flags;
- Kaomojis;
- Stickers;
- GIFs;
- My Packs.

The initial landing set may be personalized, but the full category inventory must remain reachable.

---

## 36. Search and discovery — advanced requirements

Search must be useful even when users do not know the character's official name.

### 36.1 Search modes

Support:

- Search by exact glyph pasted into the field.
- Search by official name.
- Search by common name and synonym.
- Search by description/meaning.
- Search by code point (`U+221E`, `221E`, `0x221E`).
- Search by script, language or writing system.
- Search by Unicode block.
- Search by mathematical/technical domain.
- Search by emotion, intent or action for expressive media.
- Search by creator/pack/provider where metadata permits.
- Search by localized CLDR annotations.
- Search by transliteration when reliable locale data exists.
- Search with common spelling mistakes.

### 36.2 Search scope controls

Default search is scoped to the active library so the user understands the result type. Offer an explicit cross-library search mode or scope toggle, e.g. “Search both”, without blending text and media result tiles in a confusing way.

A cross-library query for “heart” may produce clearly separated sections:

- Characters & Symbols: heart-shaped text symbols and operators.
- Visuals & Expressions: heart emoji, kaomoji, stickers and GIFs.

### 36.3 Search result controls

- Show exact result preview and short label.
- Make exact matches outrank semantic suggestions.
- Show a clear “No results” state with suggestions and alternate spellings.
- Provide a “Browse related categories” action.
- Preserve the query when the user opens a result and returns.
- Support one-tap insertion without opening a detail page.
- Long-press opens details/actions.
- Never auto-correct the actual inserted character or user-entered query without permission.

### 36.4 Character search examples

The following must resolve where source metadata supports them:

- `bullet` → •, ‣, ◦ and related bullet characters.
- `backslash` → `\\`.
- `flat`, `sharp`, `natural` → ♭, ♯, ♮.
- `pi` → π and related pi variants.
- `not equal` → ≠.
- `em dash` → —.
- `naira` → ₦.
- `greek small omega` → ω.
- `U+1F600` → 😀, with a clear result-type label and a cross-library route.
- Pasted `→` → exact arrow record and related arrows.

### 36.5 Visuals search examples

- `laugh`, `happy`, `lol`, `cry`, `sorry`, `apologize`, `shrug`, `facepalm`, `congratulations`, `good morning`, `thank you`, `dancing`, `cat`, `love`, `thinking`.
- Search by emoji glyph should find the canonical emoji entry plus related stickers/GIFs when cross-library search is active.
- Search by kaomoji meaning should find exact text sequences.

### 36.6 Search privacy

Local character/emoji/kaomoji search should remain local. Remote media search sends only the user-entered search query after an explicit search action. Never send the full message, clipboard, selected text or surrounding editor content to search providers.

### 36.7 Recently added and release discovery

Provide a `Recently Added` collection that shows new characters, sequences and emoji introduced in the current pinned Unicode/Emoji release. Each item must display its introduction version and must not be described as new if it existed in an earlier release. Allow users to filter by script, category and release. This view must be generated from version metadata, not manually maintained promotional content.

### 36.8 Discovery without exact terminology

Offer browsable concept groupings and common aliases for users who know what they want visually but do not know the official name. Examples include “tiny number above”, “bullet point”, “music flat”, “long dash”, “currency sign”, “right arrow”, “flower”, “apology face” and “shrug”. Curated aliases must be traceable to their source or marked as editorial search metadata.

---

## 37. Recents, Most Used, Favorites and personal access

Do not treat Recents and Most Used as the same feature.

### 37.1 Separate feeds

Maintain independent lists for:

- Recent Characters.
- Most Used Characters.
- Recent Emoji.
- Most Used Emoji.
- Recent Kaomojis.
- Most Used Kaomojis.
- Recent Text Emoticons/Art.
- Recent Stickers.
- Recent GIFs.
- Recent Custom Assets.
- Recent Searches.

### 37.2 Usage semantics

- **Recent** means latest successful insertion/share, ordered chronologically.
- **Most Used** means frequency-based usage over a configurable period, with sensible decay so an old one-time burst does not dominate forever.
- Previewing, hovering, opening details or scrolling must not count as use.
- Failed insertion must not count as use.
- Users can disable usage tracking, clear individual feeds or clear all history.
- Do not infer emotion or personality from usage.

### 37.3 Favorites and pinning

- Favorite any character, emoji, kaomoji, sticker, GIF or user pack.
- Pin favorite subcategories/collections.
- Reorder pinned collections.
- Create named custom collections.
- Support tags for personal collections.
- Avoid duplicate items within a user collection unless the user intentionally adds duplicates as a sequence/snippet.

### 37.4 Personal quick-access rail

Allow users to choose which quick-access shortcuts appear at the top. Do not force every feature into a fixed strip. The two launch buttons remain fixed as required, but library quick-access contents can be personalized.

### 37.5 Backup and migration

Export/import user-created text collections, favorites and settings in a documented format. For user media, export only where rights and provider terms permit. Preserve stable IDs across Unicode/CLDR upgrades; mark removed/deprecated data without corrupting user collections.

---

## 38. Custom symbols, key mappings and personal text toolkit

Community feedback repeatedly highlights that users want a handful of frequently used symbols one press or long-press away, rather than buried several screens deep.

### 38.1 Personal symbol collection

Add a dedicated `My Symbols` collection inside Characters & Symbols. Users can:

- Add any supported Unicode character/sequence.
- Add a multi-character string.
- Name it.
- Add search aliases and tags.
- Reorder it.
- Favorite/pin it.
- Export/import it.
- Remove it without affecting the canonical Unicode catalogue.

### 38.2 Custom long-press assignments

Allow users to customize secondary characters on eligible keyboard keys.

Examples:

- Put `%` on a frequently used key.
- Put `\\` on `/`.
- Put `•` or `‣` on a punctuation key.
- Put `♯`, `♭`, or `♮` on a music-friendly key or personal symbol shortcut.
- Assign currency symbols used by the user.

Rules:

- Preserve default mappings as a resettable preset.
- Show the primary character and alternative glyphs in the long-press popup.
- Prevent duplicate/ambiguous assignments unless explicitly allowed.
- Permit per-language/layout profiles.
- Allow custom multi-character shortcuts where platform input permits.
- Do not interfere with existing superscript/subscript selection or long-press gesture timing.

### 38.3 Character/snippet shortcuts

Support named snippets such as:

- `;addr` → user-defined address text (stored privately).
- `;sig` → user-defined signature.
- `;math` → a reusable mathematical string.
- `;shrug` → `¯\\_(ツ)_/¯`.

This system belongs in the personal text toolkit. Make it optional and local-first. Do not transmit or sync private snippets without explicit consent.

### 38.4 Multi-character composition tray

Allow a user to collect several characters before insertion. The tray must support:

- Ordered sequence preview.
- Remove last item.
- Remove selected item.
- Reorder items.
- Clear.
- Insert complete sequence once.
- Undo the complete insertion as one logical edit where safely supported.

This is especially useful for mathematical notation, decorated text, sequences and specialist writing.


### 38.5 Contextual long-press variant discovery — compact-by-default character access

**Product objective:** Reduce the amount of screen space consumed by the Characters & Symbols library without hiding the breadth of the character catalogue. Show a clean grid of primary characters; let users press and hold any eligible character to reveal its related variants and useful neighboring forms.

This is a core discovery interaction, not a replacement for search or category browsing. It must work inside the Characters & Symbols library and, where a key has configured alternatives, on eligible physical keyboard keys. Do not make users open a separate full-screen category just to reach common variants.

#### 38.5.1 Default interaction contract

- **Short tap on a character tile:** Insert that exact character or sequence immediately.
- **Long-press on a character tile:** Open a compact contextual variant popup anchored to that tile; do not insert the original character merely because the long-press threshold was reached.
- **Move/slide within the popup:** Highlight and preview the item under the pointer/finger.
- **Release on a selectable variant:** Insert exactly the highlighted variant once, then dismiss the popup.
- **Tap a popup item:** Insert that item once, then dismiss the popup.
- **Tap “More”:** Open a contextual bottom sheet or expanded panel containing the full related family, grouped and searchable.
- **Dismiss without selecting:** Insert nothing and preserve the previous text/cursor state.
- **Long-press on a popup item:** Open details or secondary actions for that item; do not recursively open an identical popup.

A normal tap must remain fast and predictable. A long-press must never cause accidental duplicate insertion. If the user begins scrolling the grid before the long-press threshold, cancel the long-press and allow scrolling. Use the platform's gesture timeout and touch-slop configuration rather than a brittle hardcoded timer. On Android, consult `ViewConfiguration.getLongPressTimeout()` and relevant gesture configuration; respect device accessibility settings. See Android `ViewConfiguration` documentation: https://developer.android.com/reference/android/view/ViewConfiguration.

#### 38.5.2 Compact grid design

The default Characters & Symbols grid should display representative primary characters, not every variant at once.

- Use a compact, consistent tile grid with a selectable density setting (Compact, Balanced, Comfortable).
- A tile shows the glyph prominently and, where useful, a short name or discreet variant indicator.
- Do not add a permanent extra row of tiny alternatives beneath every symbol.
- Do not show dozens of related characters in the default tile.
- Use progressive disclosure: tap inserts; long-press explores variants; More opens the complete family.
- Keep search, category navigation and the two-library top-level architecture unchanged.
- Preserve the library's current height and host-composer position; opening a popup must overlay the library where practical instead of causing the whole keyboard to resize or jump.
- Anchor the popup to the pressed tile, choose the best available side (above/below/left/right), and keep the entire popup inside the visible safe area.
- If a tile is near an edge, reposition or flip the popup rather than clipping it.
- Respect font scale, screen density, landscape mode, split/floating keyboard modes and one-handed layouts.

The visual system must follow `ICON_SYSTEM_STANDARD.md` where icons are used. Character glyphs themselves are content, not decorative icons; render them using appropriate text fonts and script-aware fallback.

#### 38.5.3 Popup structure and selection UX

The contextual popup should be compact and understandable at a glance. It may contain:

1. The pressed character in a small anchor/preview area.
2. A first row or horizontal strip of the most useful direct variants.
3. A clearly labelled group such as **Variants**, **Related**, **Matching pair**, or **Other forms** only when that group exists.
4. A **More** action when the family contains more items than fit comfortably.

Selection behavior:

- Highlight one item at a time.
- Show a readable name/meaning in the preview area where useful (for example “em dash” or “minus sign”).
- Keep the glyph visually dominant.
- Support tap selection and press-drag-release selection.
- Provide a clear pressed/highlighted state that does not rely on color alone.
- Haptic feedback is configurable and must not be required to understand the interaction.
- Avoid a popup so wide that it covers most of the keyboard or so small that variants cannot be selected accurately.
- Use touch targets of approximately 48dp where practical; if space is constrained, expand hit regions without overlapping adjacent actions, and provide an accessible expanded list. Android guidance recommends at least 48dp touch targets and generally 8dp separation: https://support.google.com/accessibility/android/answer/7101858.
- Support TalkBack/screen-reader actions such as “Show variants for [character]” so long-press is not the only route.
- Support keyboard, pointer, mouse secondary-click/context menu and accessibility activation where applicable.

#### 38.5.4 Character relationships: variants versus related symbols

Do not treat every semantically related symbol as a variant or imply that related symbols are interchangeable. The catalogue must distinguish relationship types and label them accurately.

Use a typed relationship model, including where supported:

- `TYPOGRAPHIC_VARIANT`: same character/function in a different typographic form.
- `CASE_VARIANT`: uppercase/lowercase or case-related form.
- `DIACRITIC_VARIANT`: same base letter with a different accent/mark.
- `SCRIPT_VARIANT`: related letter forms in a script-specific context; only when linguistically supported.
- `COMPATIBILITY_VARIANT`: compatibility or presentation form, clearly identified as such.
- `ENCLOSED_VARIANT`: circled, parenthesized, squared or other enclosed form.
- `SUPERSCRIPT_SUBSCRIPT_VARIANT`: superscript/subscript form.
- `DIRECTIONAL_VARIANT`: arrow direction or orientation family.
- `LENGTH_OR_SHAPE_VARIANT`: related dash, line, bar or stroke forms.
- `MATCHING_PAIR`: opening/closing delimiter or paired punctuation.
- `MATHEMATICAL_RELATED`: related mathematical operators that have distinct meanings.
- `CURRENCY_FAMILY`: symbols associated with currencies; do not imply exchange-rate equivalence.
- `SEMANTICALLY_RELATED`: useful nearby symbols with a distinct meaning.
- `USER_DEFINED`: relationship created by the user.

Every displayed relationship must have a data source or a curated editorial rule. Never use an LLM guess at runtime to decide that two code points are equivalent. Related symbols may be suggested, but they must be labelled **Related**, not **Variants**, when their meanings differ.

#### 38.5.5 Required contextual families and examples

Implement and test representative families across the entire Characters & Symbols catalogue. The following are examples of intended behavior, not a closed list.

**A. Dashes, hyphens and minus forms**

Long-press `-` to expose an accurately labelled family such as:

`-  ‐  ‑  ‒  –  —  ―  −`

Labels must distinguish hyphen-minus, hyphen, non-breaking hyphen, figure dash, en dash, em dash, horizontal bar and mathematical minus where applicable. Never imply these characters are typographically or semantically identical.

**B. Quotation marks**

Long-press `'` or `"` to expose appropriate straight, curly, low/high, single, double and guillemet forms, based on locale and writing direction. Examples:

`'  ’  ‘  ‚  ‛  "  “  ”  „  ‟  «  »  ‹  ›`

Locale-appropriate forms should be prioritized. Preserve opening/closing roles and directionality.

**C. Brackets and paired delimiters**

Long-press `(`, `[`, `{` or `<` to show matching pairs and related delimiter forms, such as:

`( )  [ ]  { }  < >  ⟨ ⟩  ⟪ ⟫  ⌈ ⌉  ⌊ ⌋`

Offer a separately labelled **Insert pair** action where safe: insert both delimiters and place the cursor between them. Make automatic pairing configurable and avoid pairing in contexts where it would be harmful (for example code strings/comments or host fields with their own pairing behavior).

**D. Bullet and list markers**

Long-press `•` to show bullet variants and related list markers, for example:

`•  ‣  ⁃  ◦  ∙  ·  ▪  ▫  ■  □  ◆  ◇`

Label stylistic and semantic differences when known. Allow users to pin frequently used bullets such as `•`, `‣`, `◦` and `▪`.

**E. Arrows**

Long-press an arrow to show directional, double-headed, diagonal, hooked, curved, long, dashed and mathematical implication variants as separate labelled groups. For example, right arrow `→` may expose `← ↑ ↓ ↔ ↗ ↘ ⇒ ⇢ ⟶`, but do not imply all are equivalent.

**F. Mathematical operators**

Long-press operators such as `+`, `−`, `×`, `÷`, `=`, `<`, `>`, `≈` or `∑` to expose their genuine notation family and clearly labelled related operators. Examples include plus-minus `±`, minus-or-plus `∓`, multiplication forms `×`/`⋅`/`·`, division forms `÷`/`∕`, inequality forms `≠`/`≤`/`≥`, and approximation/equivalence forms `≈`/`≃`/`≅`/`≡`. Keep distinct mathematical meanings explicit.

**G. Currency**

Long-press a currency symbol to show the relevant currency family and a separately labelled **Other currency symbols** collection. For `$`, the family may include dollar-sign variants and country-specific dollar identities where metadata supports them; other currencies such as `€`, `£`, `¥`, `₦`, `₹`, `₩`, `₽` and `₿` belong in the broader currency group, not as interchangeable dollar variants. Expose ISO 4217 code and currency name in details, not as clutter in the compact popup.

**H. Greek letters**

Long-press a Greek letter to expose uppercase/lowercase counterparts, supported variant glyphs (for example beta/theta/phi/pi/rho forms), and related mathematical forms where metadata is accurate. Distinguish Greek letters from visually similar mathematical alphanumeric or Latin characters.

**I. Latin letters and diacritics**

Long-press a base Latin letter to expose relevant accents and orthographic variants, prioritized by the active language and installed language profiles. For `a`, show appropriate forms such as `á à â ä ã å ā ă ą ǎ`, where valid. Do not show every global combination in the compact popup; show common/locale-relevant forms first and **More** for the full set. Reuse the existing letter long-press system rather than building a duplicate.

**J. Numbers and numeral forms**

Long-press digits to expose supported superscript, subscript, fraction, circled, parenthesized, full-width and locale/script numeral forms where appropriate. Preserve the existing universal superscript/subscript composition feature: users may independently compose any upper and lower digit sequences and must not be restricted to matching digits.

**K. Enclosed alphanumerics and decorative forms**

Long-press a letter or digit to show relevant circled, squared, parenthesized, full-width and mathematical styled forms where they exist. Label compatibility/decorative forms accurately and show a warning in details if a form may be less portable across fonts or applications.

**L. Slash, bars and separators**

Long-press `/`, `\\` or `|` to show genuine related solidus, fraction slash, reverse solidus, vertical bars, double bars, broken bars and other applicable separators with names. Keep programming-sensitive forms clearly labelled.

**M. Tilde, dots, stars and decorative marks**

Long-press `~`, `.`, `*`, `★` or `·` to reveal relevant accent, dot, asterisk, star, bullet and decorative variants. Keep unrelated punctuation and mathematical operators in labelled subgroups.

**N. Script-specific and specialist characters**

For scripts with meaningful variant forms, expose variants only when supported by authoritative script data or a curated language-specific mapping. Do not apply Latin-style accent assumptions to every script. Show script-specific alternatives, combining marks or presentation forms only when valid for that writing system.

#### 38.5.6 Variant relationship data model

Create a reusable, versioned relationship index rather than hardcoding popup lists inside UI components.

Each character/sequence may include:

- Stable item ID.
- Exact Unicode scalar sequence or text sequence.
- Display glyph.
- Official Unicode name(s).
- Localized display label and aliases.
- Unicode version and source dataset.
- Primary category and subcategory.
- Script, language and locale relevance when known.
- Relationship family ID(s).
- Typed relationships and target item IDs.
- Relationship confidence/provenance (official data, script-specific source, curated editorial mapping or user-defined).
- Semantic warning or distinction note when needed.
- Preferred ordering rank for each locale/use case.
- Font/rendering caveat where relevant.
- Insertion payload and normalization policy.

Example conceptual record (adapt to the project's actual schema; this is illustrative, not a mandatory literal JSON schema):

```json
{
  "item": "U+2014",
  "glyph": "—",
  "name": "EM DASH",
  "primaryCategory": "punctuation",
  "families": ["dash-line-family"],
  "relations": [
    {"target": "U+2013", "type": "LENGTH_OR_SHAPE_VARIANT", "label": "En dash"},
    {"target": "U+2212", "type": "MATHEMATICAL_RELATED", "label": "Minus sign", "warning": "Different typographic and mathematical role"}
  ],
  "provenance": "unicode-plus-curated-relations"
}
```

The UI must query this index. The UI must not contain individual hardcoded variant lists.

#### 38.5.7 Ranking and personalization

Rank contextual popup items in this order, subject to accurate relationship type:

1. Exact orthographic/typographic variants.
2. Locale- and language-relevant forms.
3. Commonly used direct alternatives.
4. User-pinned/favorited members of the family.
5. Other semantically related forms, in a separately labelled group.

Personalization requirements:

- Allow the user to pin preferred variants.
- Let users reorder or hide suggestions within a family.
- Learn from successful insertions only if usage personalization is enabled.
- Keep Recent and Most Used semantics separate.
- Never let popularity outrank a semantically exact variant when the user explicitly opens a known variant family.
- Provide **Reset to defaults**.
- Keep local relationship/search data offline-capable.

#### 38.5.8 User-defined variant families

Allow users to create a personal family from any existing character or sequence and assign it to a long-press target. Example: long-press `.` could expose a user's chosen `…`, `·`, `•`, `‧` and custom text sequence.

Support:

- Add/remove variants.
- Reorder variants.
- Rename the family.
- Add aliases and notes.
- Choose whether each item is a direct variant or merely related.
- Import/export personal family mappings.
- Restore original mappings.

Do not modify the canonical Unicode dataset when users customize their personal mappings.

#### 38.5.9 More panel and progressive disclosure

When a family contains many variants:

- The compact popup shows a small, useful subset (typically 4–10 items depending on width and target size).
- A **More** affordance opens a contextual detail panel filtered to the active family.
- The detail panel provides search within the family, group labels, preview, Unicode name/code point and a one-tap insert action.
- The user can still navigate to the full catalogue without losing the original category/search context.
- Avoid nested popups that trap the user in several layers.
- Provide a visible Back/Close action and preserve scroll state.

#### 38.5.10 Gesture conflicts and error prevention

- Use platform long-press timeout and movement thresholds; do not invent a one-size-fits-all delay that conflicts with accessibility settings.
- On Android, use `ViewConfiguration` for long-press timeout and touch slop where appropriate.
- If a touch moves into a scroll gesture before long-press activation, cancel variant discovery and scroll normally.
- Once a popup opens, transfer gesture ownership to the popup so dragging selects variants rather than scrolling the underlying grid.
- Cancel without insertion if the finger releases outside a valid option or the popup is dismissed.
- Prevent double insertion when both pointer-up and click callbacks fire.
- Prevent accidental insertion of the original tile after a variant is selected.
- Provide a settings fallback for users who cannot or do not wish to long-press.
- Use screen-reader custom actions/context actions to expose the same alternatives.

#### 38.5.11 Accessibility and touch targets

- Target approximately 48dp × 48dp interactive areas where practical, with sufficient spacing and without overlapping neighboring actions.
- Keep glyphs visually smaller than their hit areas where needed.
- Provide spoken names, relationship labels and code-point details on demand.
- Support larger system font sizes, high contrast and reduced motion.
- Do not rely on color or haptics alone to indicate selection.
- Ensure that press-drag-release is not the only way to select a variant; tap and accessibility activation must also work.
- Test with TalkBack and keyboard/pointer navigation.

Android touch-target reference: https://support.google.com/accessibility/android/answer/7101858.

#### 38.5.12 Analytics and privacy

Local interaction metrics may be used only with appropriate user controls and privacy requirements.

- Opening a variant popup is not an insertion and must not count as Recent or Most Used.
- Only successful insertion/share actions count as use.
- Do not transmit typed text, clipboard contents, surrounding editor text or private search history to build variant suggestions.
- Keep core variant relationships and search offline.
- Any remote lookup must be explicit and send only the necessary query.
- Permit usage-history disable/clear.

#### 38.5.13 Required tests

Test contextual discovery for at least:

- Dash/hyphen/minus family.
- Single and double quotation marks.
- Opening and closing brackets.
- Bullets and list markers.
- Directional and mathematical arrows.
- Mathematical operators with distinct semantic roles.
- Currency symbols and currency-family distinctions.
- Greek uppercase/lowercase and variant forms.
- Latin accented letters with locale prioritization.
- Superscript, subscript and enclosed numbers.
- Stars, dots, tildes, slash and bar families.
- At least one non-Latin script-specific example.
- User-created custom family.

Interaction tests:

1. Short tap inserts only the original item once.
2. Long-press opens variants without inserting the original.
3. Press-drag-release inserts only the highlighted variant.
4. Tap selects the intended variant.
5. Scroll gesture does not open a long-press popup.
6. Dismissal inserts nothing.
7. Popup near each screen edge remains fully visible.
8. “More” opens the correct family and preserves navigation context.
9. A variant with a different meaning is labelled Related, not Equivalent.
10. User-pinned variants appear in their configured order.
11. Accessibility action exposes the same variants.
12. Long-press never creates duplicate insertion or changes the host editor's text until a selection is confirmed.
13. RTL, large font, landscape and reduced-motion cases work.
14. Search, Recent and Most Used remain accurate.

**Acceptance rule:** A representative sample of the symbol catalogue must demonstrate contextual variants, and the relationship index must be generated/tested against the whole eligible catalogue. Do not claim every character has variants; some characters legitimately have none.

---

## 39. Emoji experience — advanced behavior

### 39.1 Official sequence correctness

Generate emoji using the official, fully-qualified sequences from the pinned Emoji release. Do not invent unsupported ZWJ combinations and label them as official emoji. Emoji Kitchen-style blends, mashups or generated combinations must be labelled as stickers/images, not Unicode emoji, unless they correspond to an official Unicode sequence.

### 39.2 Skin-tone preferences

- Global default tone: None / Light / Medium-light / Medium / Medium-dark / Dark, using official modifier options.
- Per-person/per-component tone selection for official multi-person sequences where valid.
- Per-emoji override when supported.
- A “use global default” action.
- Reset all overrides.
- Preview the exact sequence before insertion.
- Never display unavailable combinations as valid.
- Do not force a tone onto emoji that do not support modifiers.

### 39.3 Emoji presentation and rendering

- Use fully-qualified forms for generated input.
- Respect text-versus-emoji presentation selectors only when required by the official data or deliberately selected by the user.
- Do not add variation selectors indiscriminately to existing text.
- Test flags, tag sequences, keycaps, ZWJ sequences, gender/role variants, skin-tone sequences and newly added release items.
- Provide platform/system-font fallback and clearly label rendering limitations.

### 39.4 Emoji search and browsing

- Category tabs and subcategories.
- Search by name, meaning, activity, object, emotion, synonym and locale.
- Recently added emoji collection.
- Most-used and Recent as separate tabs/filters.
- Favorites.
- Related emoji suggestions.
- A discoverable “Explore all combinations” view for valid official variants.
- Do not hide large variant collections behind only a handful of changing suggestions.

### 39.5 Emoji insertion correctness

- Insert exactly the selected sequence.
- Do not add spaces between consecutive emoji unless the user or host app explicitly requests spacing.
- Do not replace a selected emoji with a nearby cell due to grid virtualization or stale touch coordinates.
- Keep taps aligned with the cell displayed under the finger.
- Do not reorder emoji or alter the selected tone.
- If a predictive emoji suggestion appears, make it optional and allow single-item versus multi-suggestion behavior to be configured.

### 39.6 Emoji suggestion controls

Provide independent controls for:

- Emoji suggestions while typing.
- Emoji prediction in the suggestion strip.
- Emoji replacement of typed words.
- Single emoji versus multiple related suggestions.
- Emoji search affordance visibility.
- Emoji picker grid density.

Never force AI-generated emoji suggestions or replace text with emoji without user action.

### 39.7 Emoji mix / expression lab — optional advanced feature

An optional “Mix” experience may combine selected emoji into an original sticker or visual expression. It must:

- Make clear that the output is an image/sticker, not a standard Unicode character sequence.
- Use original or properly licensed assets and comply with the chosen provider's rules.
- Offer preview and explicit insertion.
- Permit save/favorite.
- Be disabled when it would add unwanted height or latency to the standard picker.

---

## 40. Stickers, GIFs, reaction images and creator tools

### 40.1 Media discovery

Support:

- Search.
- Trending.
- Categories.
- Featured collections.
- Creator/channel discovery where provided.
- Recently used.
- Favorites.
- Packs.
- Content-rating filters.
- Language/locality filters.
- Downloaded/offline assets.
- “Similar results” when provider metadata permits.

### 40.2 Sticker pack management

- Install/add pack.
- Preview pack.
- Add individual sticker to favorites.
- Pin pack.
- Remove pack.
- Update pack where provider supports it.
- Import personal pack.
- Export personal pack if all asset rights permit.
- Show source, author and license/provenance.

### 40.3 Personal sticker studio

Where platform capability and performance permit, support:

- Create sticker from an imported photo.
- Crop and trim.
- Manual cutout/eraser.
- Optional on-device background removal.
- Add outline/border.
- Add text/caption.
- Add decorative elements.
- Resize and position.
- Save to a personal pack.
- Export in supported formats.

Ask permission before photo access or cloud processing. Prefer on-device processing when feasible. Do not upload photos in the background.

### 40.4 Animated sticker/GIF maker

Optional creation workflow from a user-owned/imported short video or image sequence:

- Trim duration.
- Choose loop behavior.
- Crop/resize.
- Add caption where supported.
- Preview.
- Export to a format supported by the target platform.
- Enforce size/duration limits.
- Respect media metadata and privacy.

### 40.5 GIF preview and performance

- Use lightweight thumbnails while scrolling.
- Do not auto-play every visible GIF at once.
- Provide tap-to-preview or controlled autoplay.
- Stop animation when offscreen or picker closes.
- Respect reduced-motion.
- Provide Wi-Fi-only download and data saver.
- Show file size/duration where available.
- Avoid excessive battery/data use.

### 40.6 Content safety and provider resilience

- Keep conservative safe-search defaults.
- Provide hide/report controls.
- Handle removed content, expired URLs, rate limits, key revocation and provider outage.
- Do not make the local library dependent on remote GIF/sticker APIs.
- Never include unlicensed provider content in bundled offline packs.

---

## 41. Advanced character exploration and composition

### 41.1 Full character map

Add an advanced grid/map view with filters for:

- Unicode block.
- Script.
- General_Category.
- Unicode version/age.
- Combining class where applicable.
- Bidirectional class where applicable.
- Numeric value/type where applicable.
- Private-use/technical status.
- Font coverage status where testable.

The standard category browsing interface remains simple; advanced filters are progressive disclosure.

### 41.2 Code point inspector

For every character/sequence, provide:

- Glyph preview.
- Unicode name/sequence label.
- `U+XXXX` code point list.
- Decimal value where useful.
- UTF-8/UTF-16 representation as an advanced technical detail.
- Script, block and category metadata.
- Version introduced.
- Copy glyph.
- Copy code point.
- Copy Unicode escape representation.
- Related variants.

Clearly distinguish a single scalar from a multi-code-point sequence.

### 41.3 Similar-character comparison

Offer comparison for visually similar but semantically different characters, such as:

- Hyphen-minus `-`, hyphen `‐`, en dash `–`, em dash `—`, mathematical minus `−`.
- Latin `A`, Greek `Α`, Cyrillic `А`.
- Latin `o`, Greek `ο`, Cyrillic `о`.
- Multiplication `×` versus Latin `x`.
- Asterisk `*` versus star/dingbat glyphs.

Show names and code points. Do not automatically replace one with another.

### 41.4 Combining-mark builder

Allow selection of a base character and one or more combining marks with a live preview. Show the exact underlying code-point sequence, explain mark order and provide a safe reset. Do not apply NFC/NFKC transformations silently to the final inserted data.

### 41.5 Diacritic/letter builder

Allow a user to:

- Select base letter.
- Select accent/diacritic.
- Preview composed output.
- Choose precomposed versus combining-sequence form where both exist.
- Insert exact result.

### 41.6 Mathematical and typographic composer

Connect the existing superscript/subscript system and support optional helpers for:

- Multi-digit superscript/subscript sequences.
- Independent upper and lower numeric sequences.
- Fractions and common fraction insertion.
- Bracket pairs and cursor placement inside the pair.
- Quotation mark pairs.
- Arrows and relation operators.
- Greek-letter quick sets.
- Matrix/vector notation snippets.
- Common mathematical expression templates.

Do not promise rich two-dimensional equation layout in plain-text fields. Clearly label what is Unicode text versus rich mathematical markup or an image.

### 41.7 Search by image/drawing — experimental

Allow optional image/drawing lookup for a character or symbol only if a reliable local model/service exists. Always show candidate matches and require user confirmation. Do not transmit screenshots or image content without explicit consent. Mark this feature experimental and do not make it a dependency of core search.

### 41.8 Decorative and mathematical text transformations

Provide an optional text-style composer that can transform user-selected or user-entered text into available Unicode-based styles, where a meaningful Unicode mapping exists:

- Mathematical bold, italic, bold italic, script, bold script, Fraktur, bold Fraktur, double-struck, sans-serif, sans-serif bold/italic, monospace and selected letter/digit styles.
- Circled, parenthesized, squared and other enclosed forms where mapped.
- Superscript/subscript letters and digits only where actual Unicode characters exist.
- Full-width forms.
- Small-cap-like or phonetic forms only where the exact mapped characters are valid and labelled accurately.
- Curated upside-down or mirrored text effects only as best-effort transformations, clearly marked as approximate and language-limited.
- Combining-diacritic and decorative overlays as explicit compositions.

Requirements:

- Preview the complete transformed text before insertion.
- Preserve whitespace, punctuation and unsupported characters unchanged unless the user explicitly chooses otherwise.
- Show a coverage report for characters that cannot be transformed.
- Keep the original text available for undo.
- Explain that many styled Latin alphabets are mathematical alphanumeric Unicode characters or compatibility-like symbols, not a universal font-style switch.
- Warn that these transformations can reduce accessibility, searchability, copy/paste compatibility and screen-reader pronunciation.
- Never silently transform normal text or apply these styles to passwords, URLs, email addresses, code or other sensitive/special fields.
- Prefer true rich-text styling in a rich-text editor when available; use Unicode styled characters only when the user explicitly requests copyable text styling.

### 41.9 Developer and encoding utilities

For advanced users, provide optional copy actions for:

- Unicode code point notation (`U+XXXX`).
- JavaScript/JSON escape representation.
- CSS escape representation.
- HTML/XML numeric character references.
- UTF-8 byte sequence.
- UTF-16 code units.
- URL percent-encoding where applicable.
- Unicode normalization forms shown for inspection (NFC, NFD, NFKC, NFKD), without changing inserted text by default.

Clearly label each output format. Do not confuse code-point sequences, UTF-8 bytes, UTF-16 code units and escaped source-code notation. Do not execute or evaluate generated snippets.

### 41.10 Script and font inspection tools

Add optional advanced views for:

- Script/block map.
- Character sample line for a selected font where the platform allows font selection.
- Font fallback availability status.
- CJK radical/stroke lookup.
- Unihan readings where sourced.
- Character age/version.
- Related variants and compatibility mappings.

The system must distinguish “encoded”, “font has a glyph”, “glyph shaped correctly” and “host app can insert/render it”. These are separate capabilities.

---

## 42. UI/UX design quality requirements

### 42.1 Visual hierarchy

- Preserve the Keyboard OS warm beige/ivory visual identity and existing keyboard geometry.
- Use the existing icon system standard for all library controls.
- Use one icon family and consistent optical weight.
- Do not add decorative UI elements that compete with the content.
- Use clear labels where an icon alone is ambiguous.
- Keep the two primary library tabs obvious and visually balanced.

### 42.2 Character grids

- Use consistent cells with adequate touch targets.
- Make symbol glyphs large enough to distinguish visually similar forms.
- Use optional compact/comfortable density.
- Use adaptive column count based on viewport width.
- Avoid horizontal scrolling for ordinary character grids unless the layout specifically requires it.
- Support code point/label display in detail view, not necessarily on every tile.
- Ensure symbols do not collide or clip.

### 42.3 Emoji grids

- Support compact and comfortable density preferences.
- Keep categories and search accessible without pushing the grid into a tiny area.
- Respect emoji aspect ratio and font rendering.
- Avoid selecting adjacent emoji by touch misalignment.
- Keep the picker viewport height fixed.

### 42.4 Stickers and GIFs

- Use visually rich thumbnails but maintain predictable grid dimensions.
- Load progressively.
- Clearly differentiate static sticker, animated sticker, GIF and reaction image.
- Do not autoplay all assets in a large grid.
- Provide preview and an obvious send/insert action.

### 42.5 Empty and error states

Design polished states for:

- Empty recents.
- Empty favorites.
- No search results.
- Offline media search.
- Provider unavailable.
- Asset removed.
- Unsupported media in current editor.
- Missing glyph/font coverage.
- No matching emoji skin-tone variant.

Every state should explain what happened and provide a useful next action. Do not show a blank panel or endless spinner.

### 42.6 Motion and feedback

- Short, subtle transitions.
- No panel-height bounce.
- Haptic feedback only for meaningful selection where enabled.
- Respect system reduced-motion settings.
- Avoid animation that delays insertion.
- Keep focus and scroll stable during tab changes.

### 42.7 Progressive disclosure

Show common content first. Keep specialist scripts, invisible characters, code-point inspection and advanced composition reachable through search or an Advanced category, rather than burdening the default view with every technical capability.

---

## 43. Accessibility and internationalization expansion

- Screen-reader labels must identify the character/asset by meaningful name, not only glyph.
- Provide pronunciation or spoken names only when sourced from reliable locale data; do not invent pronunciation.
- Support font scaling and system accessibility text size.
- Support high contrast and reduced motion.
- Do not encode category meaning only with color.
- Provide visible focus state and keyboard navigation where relevant.
- Respect left-to-right and right-to-left layouts.
- Ensure RTL search terms and previews are correctly shaped and ordered.
- Support mixed-script text and locale-aware annotations.
- Do not assume CLDR provides full translations for all languages; show the fallback language transparently.
- Use appropriate touch targets. The 44 CSS px WCAG 2.2 enhanced target is a useful design goal where practical; platform-specific dp/pt guidance must be evaluated separately.
- Test VoiceOver/TalkBack and platform focus navigation.

---

## 44. Platform-specific insertion and capability matrix

Do not assume every platform supports every media type or system capability.

### 44.1 Android

- Use the existing input method service and `InputConnection` architecture.
- Use `commitText` for text characters/sequences.
- Use platform rich-content insertion such as `commitContent` only when the target editor advertises support and required URI permissions/MIME type handling are correct.
- Use grapheme-aware text handling for deletion/cursor movement.
- Test in messaging apps, browsers, email, notes, social apps and secure fields.
- Do not assume that all applications accept image/GIF rich content.

### 44.2 iOS

- Read Apple's custom keyboard extension restrictions before implementing media, microphone, network or shared storage features.
- Without user-enabled Open Access, custom keyboards have significant sandbox/network/shared-container restrictions; do not assume online GIF search or cloud synchronization will work.
- Request Open Access only when genuinely necessary, explain why, and provide a useful offline mode.
- Respect fields that disable third-party keyboards and system-controlled input contexts.
- Use `UITextDocumentProxy` for supported text interaction; do not assume full document or selection access.
- If a feature cannot be implemented in a custom keyboard extension, document the limitation and provide an appropriate host-app companion flow rather than pretending it works.

### 44.3 Media fallback contract

For every media type, define:

- Can browse?
- Can preview?
- Can insert directly?
- Can copy/share?
- Is Open Access/full permission required?
- Is a companion app required?

Show only actions that are actually supported in the current editor/platform.

---

## 45. Community research and user-problem evidence

This section records qualitative research from public Reddit keyboard communities reviewed on December 16, 2026. Reddit discussions are anecdotal and self-selected; they are useful for discovering pain points and design risks, not for estimating what all keyboard users want.

### 45.1 Custom symbols and secondary-key assignments

A SwiftKey user asked to put frequently used `%` and `\\` within easier reach rather than requiring multiple symbol-panel taps. Another user asked for custom bullet symbols and music notation such as sharp, flat and natural marks. This supports:

- Personal symbol collections.
- Custom long-press assignments.
- Per-key alternative mappings.
- User-reorderable symbol favorites.
- A reset-to-default action.

Sources:

- https://www.reddit.com/r/Swiftkey/comments/1g7xfxm/edit_long_press_symbols_layout_and_add_additional/
- https://www.reddit.com/r/Swiftkey/comments/1ahu99i/add_custom_symbols/

### 45.2 Editing controls and cursor movement

A SwiftKey feature-suggestion thread asked for word-level cursor movement, a swipeable editing bar exposing Cut/Copy/Paste/Select All, and image copy/paste. This supports:

- Word-jump cursor control.
- A compact editing toolbar.
- Swipeable/revealable secondary controls.
- Image clipboard support where platform permits.
- Gesture thresholds that avoid accidental activation.

Source:

- https://www.reddit.com/r/Swiftkey/comments/10pkyms/some_feature_and_improvement_suggestions_for/

### 45.3 Emoji density and Most Used versus Recent

A user of a smaller phone asked for more compact emoji rows and explicitly distinguished a “Most used emoji” section from a chronological recent list. This supports separate Recent and Most Used feeds and user-controlled density.

Source:

- https://www.reddit.com/r/MisterKeyboard/comments/1qbl0rt/more_compact_emoji/

### 45.4 Emoji panel height and host-app movement

SwiftKey users reported that an emoji search bar or expanded emoji panel changed keyboard height and moved the host app's composing area. This supports the stable-height/no-jump requirements in Section 34.

Sources:

- https://www.reddit.com/r/Swiftkey/comments/16p43ko/disable_emoji_search_bar/
- https://www.reddit.com/r/Swiftkey/comments/1b6eoxe/why_the_new_emoji_tab_is_different/
- https://www.reddit.com/r/Swiftkey/comments/1h5htd1/emoji_panel_resizing_the_ui/

### 45.5 Clipboard layout preferences

A SwiftKey thread criticized a large two-column clipboard layout because it showed fewer items and made the order of saved items harder to understand. This supports optional list/grid modes, compact list views, stable ordering and separation between clipboard history and saved snippets.

Source:

- https://www.reddit.com/r/Swiftkey/comments/1394oxx/new_clipboard_layout_really_annoying_please_let/

### 45.6 Toolbar customization and unwanted controls

Some users objected to fixed toolbar items they could not remove or reorder. This supports optional toolbar visibility, reorder and hide controls for non-essential actions, subject to the product owner's fixed seven primary toolbar requirements. Do not remove the two library entry keys from their specified keyboard positions.

Sources:

- https://www.reddit.com/r/Swiftkey/comments/ro63jf/how_do_i_have_fewer_of_these_things/
- https://www.reddit.com/r/Swiftkey/comments/1b7iqz5/let_me_remove_the_keyboard_tips_button_from_the_toolbar/

### 45.7 Emoji variant discovery

A Gboard user reported that discovering a larger set of Emoji Kitchen blends became harder after the interface changed to show only a small number of suggestions. This supports a discoverable browse-all/explore view rather than limiting discovery to a rotating handful of suggestions.

Source:

- https://www.reddit.com/r/gboard/comments/1rsql36/cant_browse_emoji_kitchen_anymore/

### 45.8 Rendering correctness

A FUTO Keyboard discussion reported missing/incorrect visual rendering of some newer or composite emoji on a particular device. This supports device/font coverage testing, fallback handling and clear distinction between an unsupported glyph and an incorrect character sequence.

Source:

- https://www.reddit.com/r/privacy/comments/1goo1vh/anyone_here_using_futo_keyboard_for_android/

### 45.9 Product implications

Do not blindly copy another keyboard's UI. Translate recurring complaints into configurable design principles:

- Keep the standard keyboard and host input field geometrically stable.
- Make frequently used symbols customizable.
- Separate Recent from Most Used.
- Give users control over density and layout style.
- Keep advanced features reachable but not permanently forced into the primary interface.
- Make toolbar customization possible without removing the user's fixed core entry points.
- Make emoji variant exploration discoverable.
- Test real glyph rendering on devices, not only in a development emulator.
- Prevent accidental cursor/backspace gesture conflicts.

---

## 46. Expanded testing, product analytics and release quality

### 46.1 UX acceptance tests

Test with realistic tasks, not just isolated button taps:

- Find and insert a bullet point in under a few interactions.
- Find and insert the musical sharp sign.
- Find Greek lowercase omega by name.
- Find infinity by pasting the glyph.
- Search a currency by common name.
- Set a default emoji skin tone and use it on multiple supported emoji.
- Override the tone for one person in a multi-person sequence.
- Find a kaomoji meaning “shrug”.
- Insert a sticker without moving the host text composer.
- Browse GIFs with a weak network connection.
- Use both libraries with the device offline.
- Switch between the two libraries and return to the same position.
- Use Recent and Most Used and confirm they differ appropriately.
- Customize a long-press symbol mapping and restore the default.

### 46.2 Layout regression tests

- Compare keyboard outer bounds before and after opening each library.
- Confirm the host app's text field does not jump when switching library tabs.
- Confirm the search header does not add a new row or increase keyboard height.
- Test portrait, landscape, split-screen and small-screen layouts where supported.
- Test compact and comfortable density.
- Confirm no grid cell is clipped or selected incorrectly.

### 46.3 Data quality tests

- Reconcile UCD assigned code points and required auxiliary datasets.
- Reconcile Emoji RGI sequences with the pinned release.
- Confirm CLDR annotation coverage per locale and document fallback rates.
- Validate currency metadata against the pinned ISO 4217 source.
- Validate every media asset provenance and rights record.
- Detect broken/expired provider URLs.
- Test database migration and stable user IDs.

### 46.4 Privacy tests

- Confirm local search does not generate network requests.
- Confirm no message text is sent during media searches.
- Confirm user media is not uploaded without explicit consent.
- Confirm usage tracking can be disabled and histories deleted.
- Confirm telemetry avoids recording actual typed characters or private snippets.

### 46.5 Quality metrics (measure, do not fabricate)

Instrument privacy-preserving, aggregate metrics only where permitted and user-consented:

- Time to open a library.
- Local search latency.
- Search success/no-result rate.
- Time to first successful insertion.
- Media load failure rate.
- Font/missing-glyph fallback rate.
- Accidental selection/mis-tap reports.
- Keyboard height/anchor regressions.
- Crash and memory pressure rates.

Do not collect the text users insert, their private kaomojis/snippets, clipboard payloads or search content by default. Prefer local diagnostic counters and opt-in crash reports.

### 46.6 Release gates

Block release if:

- Core offline character/emoji library is unavailable.
- A primary entry button opens the wrong library.
- A character inserts a different code point than the selected item.
- Emoji sequences are malformed.
- The picker causes an avoidable keyboard-height jump.
- The active field/cursor is lost.
- Provider terms/attribution are not satisfied.
- Critical accessibility flows fail.
- Coverage manifests do not reconcile.

---

## 47. Revised implementation priorities

### P0 — Correct foundations and stable UX

- Preserve the two existing launch buttons and correct destinations.
- Shared library shell and two tabs.
- Stable-height/no-jump layout.
- Pinned Unicode/emoji source versions and reproducible import.
- Exact character and emoji insertion.
- Search by glyph/name/code point for local data.
- Recent, Most Used and Favorites foundations.
- Correct skin-tone defaults and valid sequence mapping.
- Device glyph/emoji rendering tests.
- Accessibility and offline core.

### P1 — Everyday discovery and personalization

- Category browsing and localized search.
- Custom symbol collection.
- Custom long-press assignments.
- Kaomoji and emoticon catalogue.
- Independent Recent/Most Used feeds.
- Density preferences.
- Stable search/header behavior.
- Character details and code-point inspector.
- Personal collections and export/import.
- Search cross-library mode.
- Emoji browse-all variants.

### P2 — Rich expression and creator capabilities

- Licensed GIF/sticker provider adapter.
- Packs, trends, favorites and content filtering.
- User-imported images/stickers.
- Personal sticker studio.
- Animated sticker/GIF maker.
- Reaction images, meme templates and text art.
- Rich-content insertion and host-app fallbacks.

### P3 — Advanced and experimental capabilities

- Search by image/drawing.
- On-device semantic recommendations.
- Emoji mix/sticker generation.
- Advanced mathematical/typographic composer.
- Decorative/mathematical text transformation studio.
- Developer encoding/escape utilities.
- Advanced script/font/Unihan explorer.
- Optional encrypted cloud sync.
- Advanced character comparison/font explorer.

Do not let P2/P3 work delay P0 reliability or cause the keyboard to become taller/slower.

---

## 48. Revision 3 research references

### Current Unicode and character data

- Unicode 18.0.0 release page: https://www.unicode.org/versions/Unicode18.0.0/
- UCD 18.0.0 directory: https://www.unicode.org/Public/18.0.0/ucd/
- UAX #44 — UCD: https://www.unicode.org/reports/tr44/
- UAX #60 — Data for East Asian Scripts: https://www.unicode.org/reports/tr60/
- UAX #29 — Text Segmentation: https://www.unicode.org/reports/tr29/
- UAX #9 — Bidirectional Algorithm: https://www.unicode.org/reports/tr9/
- UAX #15 — Normalization: https://www.unicode.org/reports/tr15/
- UTS #39 — Security Mechanisms: https://www.unicode.org/reports/tr39/
- UAX #38 — Unihan Database: https://www.unicode.org/reports/tr38/
- UAX #57 — Unicode Egyptian Hieroglyph Database: https://www.unicode.org/reports/tr57/

### Emoji and localization

- UTS #51 — Unicode Emoji: https://www.unicode.org/reports/tr51/
- Unicode Emoji 18.0 charts: https://unicode.org/emoji/charts/
- Emoji sequences data: https://www.unicode.org/Public/18.0.0/emoji/emoji-sequences.txt
- Emoji ZWJ sequences: https://www.unicode.org/Public/18.0.0/emoji/emoji-zwj-sequences.txt
- Emoji test data: https://www.unicode.org/Public/18.0.0/emoji/emoji-test.txt
- CLDR 49 release notes: https://cldr.unicode.org/downloads/cldr-49
- CLDR releases: https://cldr.unicode.org/index/downloads
- UTS #35 — CLDR: https://www.unicode.org/reports/tr35/

### Currency

- SIX — ISO 4217 maintenance agency: https://www.six-group.com/en/products-services/financial-information/data-standards.html

### Platform and accessibility

- Android input method guide: https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- Android InputConnection: https://developer.android.com/reference/android/view/inputmethod/InputConnection
- Android rich content: https://developer.android.com/reference/android/view/inputmethod/InputConnection#commitContent(android.view.inputmethod.InputContentInfo,int,android.os.Bundle)
- Android EmojiCompat: https://developer.android.com/develop/ui/views/text-and-emoji/emoji2
- Apple custom keyboard text interaction: https://developer.apple.com/documentation/uikit/handling-text-interactions-in-custom-keyboards
- Apple custom keyboard Open Access: https://developer.apple.com/documentation/uikit/configuring-open-access-for-a-custom-keyboard
- WCAG 2.2: https://www.w3.org/TR/wcag/

### Visual media

- GIPHY API documentation: https://developers.giphy.com/docs/api/
- GIPHY API terms: https://support.giphy.com/hc/en-us/articles/360028134111-GIPHY-API-Terms-of-Service
- Tenor API quickstart and new-client availability: https://developers.google.com/tenor/guides/quickstart
- Tenor attribution: https://developers.google.com/tenor/guides/attribution

### Qualitative community research

The following public Reddit threads were reviewed for recurring user pain points. Treat them as anecdotal product research, not statistically representative evidence:

- Custom long-press symbols: https://www.reddit.com/r/Swiftkey/comments/1g7xfxm/edit_long_press_symbols_layout_and_add_additional/
- Custom bullet/music symbols: https://www.reddit.com/r/Swiftkey/comments/1ahu99i/add_custom_symbols/
- Editing controls/cursor and clipboard suggestions: https://www.reddit.com/r/Swiftkey/comments/10pkyms/some_feature_and_improvement_suggestions_for/
- Emoji density and Most Used: https://www.reddit.com/r/MisterKeyboard/comments/1qbl0rt/more_compact_emoji/
- Emoji search bar/keyboard height concern: https://www.reddit.com/r/Swiftkey/comments/16p43ko/disable_emoji_search_bar/
- Emoji panel height/position changes: https://www.reddit.com/r/Swiftkey/comments/1b6eoxe/why_the_new_emoji_tab_is_different/
- Clipboard list/grid preference: https://www.reddit.com/r/Swiftkey/comments/1394oxx/new_clipboard_layout_really_annoying_please_let/
- Toolbar customization: https://www.reddit.com/r/Swiftkey/comments/ro63jf/how_do_i_have_fewer_of_these_things/
- Emoji variant exploration: https://www.reddit.com/r/gboard/comments/1rsql36/cant_browse_emoji_kitchen_anymore/
- Emoji rendering problems: https://www.reddit.com/r/privacy/comments/1goo1vh/anyone_here_using_futo_keyboard_for_android/

---

## 49. Revision 3 final acceptance checklist

The Revision 3 library baseline is accepted only when all previous acceptance criteria and the following additional criteria pass. Revision 4 adds further long-press variant-discovery acceptance criteria in Section 51:

1. The two existing keyboard buttons retain their exact functions and positions.
2. The library viewport does not cause avoidable host-composer/keyboard height jumps.
3. Search activation does not add an extra permanent row or unexpectedly change panel height.
4. Users can choose compact, balanced or comfortable grid density.
5. Recent and Most Used are separate, correct and independently clearable.
6. Custom long-press symbol assignments work and can be reset.
7. Users can create and manage personal symbol collections and snippets.
8. Emoji skin-tone preferences support global defaults and valid per-person overrides.
9. Emoji picker exposes official variants through a discoverable browse-all experience.
10. Emoji insertion adds no unintended spaces and never substitutes an adjacent glyph.
11. Stickers/GIFs do not autoplay excessively and respect reduced-motion/data-saver settings.
12. User sticker creation/import follows privacy and rights requirements.
13. Character inspector and code-point explorer distinguish single scalars from sequences.
14. Similar-looking characters can be compared without automatic substitution.
15. Combining-mark and mathematical composition tools preview exact inserted output.
16. Local search and core catalogues work offline.
17. Provider-backed media failures do not break either core library.
18. Platform-specific media limitations are shown honestly.
19. All community-informed UX safeguards have corresponding tests.
20. Existing normal keyboard typing performance and geometry remain intact.
21. Recently Added is generated from version metadata and correctly distinguishes truly new characters/sequences.
22. Decorative text transformations preview exact output, report unsupported characters and preserve originals for undo.
23. Developer encoding utilities correctly distinguish code points, UTF-8 bytes, UTF-16 units, escapes and normalization views.
24. Font inspection distinguishes encoded character availability from actual glyph coverage and shaping.
25. No decorative transformation or search helper silently changes the user's intended text.

---

## 50. Final directive — build for completeness without clutter

Keyboard OS must make the world's encoded text repertoire and a rich universe of visual expressions reachable from two familiar keys.

It must not overwhelm users with every specialist feature at once. Make the default experience clean and immediately useful; make advanced content discoverable through search, categories, details and personal collections.

Prioritize:

- **Completeness of source data.**
- **Accuracy of exact insertion.**
- **Excellent search and category organization.**
- **Fast, predictable reachability.**
- **Personal control over frequently used symbols and media.**
- **Stable keyboard height and host-app position.**
- **Rendering and accessibility correctness.**
- **Offline availability for core text and emoji data.**
- **Transparent media rights and platform limitations.**

Do not ship a beautiful grid that contains only a sample of the catalogue. Do not ship a huge catalogue that is impossible to search. Do not ship a powerful picker that moves the text field every time it opens. Do not ship remote media features that violate provider terms or leak typed text.

A complete implementation is a coordinated combination of authoritative data, carefully designed discovery, safe text insertion, rich but controlled media, personalization and repeatable quality verification.

**The Symbols key is the gateway to Characters & Symbols. The Emoji key is the gateway to Visuals & Expressions. Keep these two promises clear, and make everything inside them exceptionally findable, insertable and dependable.**

---

# Revision 3 change history

- **Revision 3 (2026-12-16):** Added stable-height/no-jump UX, compact/comfortable density, refined information architecture, advanced search, separate Most Used/Recent feeds, custom long-press symbols, personal text toolkit, richer emoji tone and variant experience, emoji insertion correctness, sticker/GIF creator tools, advanced character inspection/composition, refined UI/UX, accessibility, platform capability matrix, Reddit-based qualitative research, user-task tests, UX metrics and release gates.

---

## 51. Revision 4 — compact contextual character variants through long-press

### 51.1 Product decision

Characters & Symbols must remain visually compact by default. Users should see a clean grid of primary glyphs; long-press reveals related variants only when they ask for them. This makes a very large catalogue reachable without putting every variant permanently on screen.

This behavior is additive to existing category browsing, exact search, full character map, favorites, recents and custom long-press assignments. It does not replace those features.

### 51.2 Scope

Contextual long-press discovery applies to:

- Character tiles inside Characters & Symbols.
- Search results inside Characters & Symbols.
- Eligible keys on the keyboard where an alternative mapping is configured.
- Favorites, Recents and Most Used character tiles.
- Related family entries in the character detail view.

It does not merge Characters & Symbols with Visuals & Expressions. Emoji skin-tone and sequence variations remain in the Visuals & Expressions experience, using their own official emoji variant metadata.

### 51.3 Default behavior

The standard interaction is:

- Tap = insert exact glyph/sequence.
- Long-press = show a compact contextual family popup; insert nothing yet.
- Drag across popup options = preview/highlight.
- Release on an option or tap it = insert that exact option once.
- More = open the complete related family in a contextual panel.
- Dismiss = insert nothing.

The original glyph must not be inserted on long-press. No character may be inserted until the user makes an explicit selection.

### 51.4 Relationship integrity

Build a versioned relation graph based on Unicode metadata and curated specialist mappings. Differentiate true variants, typographic alternatives, paired forms, mathematical relations, currency families and merely related symbols. Never suggest that visually similar or semantically adjacent characters are interchangeable.

### 51.5 Recommended compact UX

- Keep the default grid compact and predictable.
- Do not display all variants as tiny labels inside every tile.
- Show a subtle variant affordance only when a family exists.
- Prefer locale-relevant and commonly used variants in the popup.
- Keep More available for exhaustive access.
- Retain direct search for users who already know the character.
- Preserve keyboard/library viewport height and scroll position.
- Provide an accessible non-gesture route to the exact same actions.

### 51.6 Build strategy

1. Build the relation schema and importer/index first.
2. Seed high-value, verified families: punctuation, quotes, brackets, bullets, dashes, arrows, maths, currencies, Greek, diacritics and number forms.
3. Build a single reusable contextual popup component.
4. Connect character tiles, search results, Recent, Most Used and Favorites.
5. Add keyboard-key mappings only where they do not conflict with existing long-press behavior.
6. Add user customization and usage-based ranking after correctness is established.
7. Test exact insertion and semantic labels before expanding the relation graph to the full catalogue.

### 51.7 Revision 4 acceptance checklist

- [ ] Long-press on any eligible character tile opens its contextual variants.
- [ ] Short tap still inserts the exact primary character.
- [ ] Long-press itself never inserts text.
- [ ] Popup supports both tap selection and press-drag-release.
- [ ] Dismissal inserts nothing.
- [ ] “More” opens a family-specific expanded view.
- [ ] Compact grids do not permanently show every variant.
- [ ] True variants and semantically related items are labelled separately.
- [ ] Dash, quotes, brackets, bullets, arrows, mathematics, currencies, Greek, diacritics and numeral families are represented.
- [ ] Locale relevance is applied where reliable data exists.
- [ ] User-pinned variants and custom families work.
- [ ] Existing custom long-press assignments still work.
- [ ] Emoji variants remain in the Visuals & Expressions library.
- [ ] Android system long-press timeout and touch slop are respected.
- [ ] Touch targets, TalkBack and non-gesture access are tested.
- [ ] Popup placement is correct at every edge and screen orientation.
- [ ] No duplicate insertion, unintended replacement or host-text mutation occurs before selection.
- [ ] Recent and Most Used counts update only after successful insertion.
- [ ] Core variant discovery works offline.
- [ ] The relationship index has provenance and automated integrity tests.

### 51.8 Revision 4 research references

- Android `ViewConfiguration` (long-press timeout, key-repeat timing and touch configuration): https://developer.android.com/reference/android/view/ViewConfiguration
- Android accessibility touch-target guidance (48dp targets and practical spacing): https://support.google.com/accessibility/android/answer/7101858
- Android framework `KeyboardView` long-press popup implementation reference: https://android.googlesource.com/platform/frameworks/base/+/master/core/java/android/inputmethodservice/KeyboardView.java
- Gboard official Google Play description, including long-press symbol hints and number-row preference: https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin
- Gboard long-press symbol behavior overview: https://www.pcworld.com/article/406156/9-nifty-gboard-for-android-tricks-you-need-to-try.html

### 51.9 Revision 4 change history

- **Revision 4 (2026-12-16):** Adds compact contextual long-press variant discovery for Characters & Symbols; differentiates variants from semantically related symbols; specifies popup, gesture, selection, accessibility, ranking, metadata provenance, user-defined families, edge-aware placement, test coverage and integration with existing custom long-press mappings. The two-library architecture and existing bottom-row entry points remain unchanged.


---

# REVISION 5 — FIRST-USE ONBOARDING, COMPLETE DISCOVERABILITY AND END-TO-END EXPERIENCE

**Revision date:** 2026-12-16  
**Purpose:** Make the two libraries understandable on first use, effortless to explore, compact by default, accessible without hidden gestures, and consistent across the full user journey.  
**Authority:** This revision supplements Revision 1–4. It does not remove or weaken any earlier requirement. Where this revision defines a more specific behavior, use the more specific requirement while preserving the original product decisions.

## 52. Revision 5 product principle — teach the system, not just the catalogue

The previous revisions define extensive data, search, insertion, long-press, personalization and media functionality. Revision 5 adds the missing experience layer: users must understand how to discover and use those capabilities without reading a manual or guessing hidden gestures.

The product must satisfy all of these simultaneously:

1. **Discoverable:** Users can find important functions without already knowing their names.
2. **Learnable:** First-time users receive a brief, practical introduction at the moment they enter Characters & Symbols for the first time.
3. **Compact:** The default interface shows useful primary choices, not every variant or technical detail at once.
4. **Progressive:** Long-press, details, More, category pages and advanced tools reveal depth on demand.
5. **Predictable:** Tap, long-press, drag, back, close and insert actions have consistent outcomes.
6. **Recoverable:** Users can undo where supported, cancel a popup, restore defaults, recover onboarding progress and find help again.
7. **Personal:** Users can prioritize the characters, families, categories and actions they actually use.
8. **Accessible:** No essential capability is reachable only through a gesture, color, tiny icon or visual hint.
9. **Respectful:** Do not interrupt typing repeatedly, request unnecessary permissions, or collect typed content to personalize the library.
10. **Honest:** Teach only features currently implemented and available on that platform/editor. Label network-dependent and platform-limited behavior.

Do not equate completeness with showing thousands of glyphs on screen. Completeness belongs in the dataset; clarity belongs in the default UI.

## 53. First-open onboarding for Characters & Symbols — mandatory

### 53.1 Trigger and entry contract

When a user taps the existing **Characters & Symbols** keyboard key for the first time, open the library and present a first-use introduction before expecting the user to understand its advanced interactions.

The first-use experience must:

- Be triggered by the Characters & Symbols entry point, not by an unrelated app launch.
- Appear only once as the full first-use tour for the current onboarding version/profile.
- Use the actual Keyboard OS library components and visual style; do not create a disconnected tutorial mockup.
- Preserve the current keyboard session, active text field, selection and cursor.
- Preserve the library's stable outer dimensions and host-composer position. Do not resize or jump the keyboard to show the tutorial.
- Require no account creation, network connection, media permission or other unrelated permission.
- Offer **Start tour**, **Explore on my own**, and a clearly visible **Skip** or close action.
- Never trap the user. Back, Escape, close and system dismissal must behave predictably.
- Save progress when interrupted and allow the user to resume or restart later.
- Be replayable from Characters & Symbols > Help / Learn, and from Keyboard OS settings.

The first-use tour must not be a forced full-screen sequence. Use a compact welcome surface inside the library panel, followed by short contextual steps. Android's guidance favors contextual, just-in-time education, clear progress, skip and resume options; Apple advises keeping a custom keyboard unobtrusive and placing a more extensive tutorial in its containing app where appropriate. Adapt the presentation to actual platform constraints.

### 53.2 Welcome state — exact initial content

Use concise copy similar to:

**Title:** `Welcome to Characters & Symbols`

**Subtitle:** `Find, explore and insert the characters you need.`

**Body:** `Browse thousands of text characters, search by name or symbol, and long-press a character to discover related forms.`

Primary action: `Show me around`  
Secondary action: `Explore on my own`  
Tertiary action: `Not now` or a clear close icon with an accessible label.

Display a small authentic preview of the library: a character grid containing familiar punctuation, a Greek letter, a mathematical symbol and a currency symbol. Do not use a static image in place of real interactive controls.

### 53.3 Guided tour — four short, practical steps

The guided tour should contain four core steps. Keep the progress indicator explicit (for example, `1 of 4`). Always keep Skip available. Use one primary lesson per step and show a real preview of the feature.

**Step 1 — Browse by category**

Suggested copy: `Browse punctuation, numbers, mathematics, Greek, currencies, arrows, scripts and more. Choose a category to narrow the grid.`

Demonstrate the real category browser and category chips. Explain that the user can scroll within the library without changing the keyboard's outer height. Show only categories actually available in the installed dataset.

**Step 2 — Search in your own words**

Suggested copy: `Search by character, name, meaning, script or Unicode code point.`

Use live search examples such as `infinity`, `bullet`, `Greek omega`, `naira`, or `U+03A9`. The demo must use the actual search index. Make clear that users can also paste a character they have found elsewhere into search. Do not send private typed text from the host field to the search service.

**Step 3 — Tap to insert; long-press to explore**

Suggested copy: `Tap a character to insert it. Press and hold to see its variants and related forms.`

This is the most important lesson. Use a live, safe demonstration with a character such as an em dash, a quotation mark, a bracket, a bullet or a Greek letter. The user should see the contextual popup, see the currently selected item clearly, and learn that **More** opens the complete family. Demonstrate the distinction between a true variant and a related-but-not-interchangeable character.

The tutorial must show the popup offset away from the finger so the finger does not cover the choices. Include both tap selection and press-drag-release, but do not require the user to master the gesture to finish onboarding.

**Step 4 — Keep useful characters close**

Suggested copy: `Save favorites, revisit Recent, discover Most Used, and build your own collections.`

Show the separate meanings of:
- Recent: chronological items successfully inserted.
- Most Used: frequency-ranked items over the defined usage window.
- Favorites: explicitly saved items.
- Pinned: user-selected quick-access items.
- Personal collections: user-created groups such as `Math`, `French punctuation`, `Work` or `Music notation`.

Do not merge these concepts into one ambiguous list.

### 53.4 Optional advanced-tools discovery after the four-step tour

After the core tour, show a compact optional card titled `Explore advanced tools` with links/cards for only the capabilities implemented in the current build:

- Character details and Unicode code-point inspector.
- Similar-character comparison.
- Combining-mark and diacritic builder.
- Multi-character insertion tray.
- Superscript/subscript and mathematical composition.
- Copy character / copy code point / copy escaped representation.
- Custom long-press assignments.
- Custom collections and export/import.

This is optional and must not add several more mandatory tutorial screens. Advanced items can be discovered later through Help, category details and contextual tips.

### 53.5 Interactive practice without accidental insertion

Provide a small onboarding practice area that lets the user try at least one interaction without unexpectedly modifying the host message.

- The practice area uses an isolated preview/draft buffer.
- It can demonstrate search, tap selection and long-press variants.
- The user can clear or reset the practice buffer.
- Nothing is inserted into the host text field until the user explicitly chooses `Insert example`.
- If they choose that action, insert only the visible preview, once, as one logical operation where supported.
- If the user skips practice, do not block access to the actual library.

### 53.6 Onboarding state and persistence

Persist locally:

- `characters_onboarding_version_seen`
- `characters_onboarding_status` (`not_started`, `in_progress`, `completed`, `skipped`)
- `characters_onboarding_step`
- `characters_onboarding_completed_at`
- `characters_onboarding_last_opened_at`
- `characters_tips_enabled`

Rules:

- Do not show the full tour on every library open.
- If the user closes the tour halfway, offer a small `Continue learning` card next time; do not automatically force the full tour again.
- If the user chooses Explore on my own or Skip, open the normal library immediately and preserve a way to replay the tour.
- Do not reset onboarding on every app update.
- When a genuinely major new capability is released, use one dismissible `New`/`Try it` hint for that feature, not a full onboarding restart.
- Allow the user to reset onboarding from Help/Settings.
- If multiple user profiles exist, persist onboarding per profile.
- Do not sync onboarding state to a server unless the user has enabled optional account sync.

### 53.7 Feature-availability truthfulness

Generate onboarding content from runtime feature availability, platform capabilities and feature flags.

Never teach a feature that is:
- Not implemented in the installed build.
- Disabled by configuration.
- Unsupported by the active platform.
- Unavailable in the current editor/host app.
- Dependent on a provider that is currently unavailable without explaining that dependency.

If a feature is platform-limited, show a clear limitation and a supported alternative. Do not show fake or nonfunctional tutorial controls.

### 53.8 Onboarding exit, recovery and replay

Provide a Help entry that contains:

- Replay Characters & Symbols tour.
- How to search.
- How to insert a character.
- How to discover variants.
- How to use Recent, Most Used and Favorites.
- How to use custom collections.
- How to access advanced character tools.
- Troubleshooting missing glyphs and unsupported characters.
- A short explanation of what is offline and what requires a provider/network.

Onboarding must remain available when offline. All text, illustrations and interactive examples required for the core tour must be bundled locally.

## 54. Progressive disclosure and compact-by-default interaction model

### 54.1 Five levels of discovery

Use the same predictable information hierarchy throughout Characters & Symbols:

1. **Level 1 — Primary grid:** a clean, compact view of representative/common characters.
2. **Level 2 — Contextual variant popup:** long-press an eligible character to reveal a short, relevant family.
3. **Level 3 — More / full family:** browse all verified variants and related groups.
4. **Level 4 — Character details:** inspect name, code point, script, block, annotations, relationships and exact sequence.
5. **Level 5 — Advanced tools:** compare, compose, normalize, inspect, export or build a personal mapping.

The user must never have to understand Unicode terminology to use Level 1 or Level 2.

### 54.2 Default landing experience for a new user

Before usage history exists, do not show an empty Recent or Most Used area. Instead show:

- A clear search field.
- A compact set of useful starter categories.
- A small `Start here` set: common punctuation, quotation marks, brackets, bullets, numbers, mathematics, Greek, currencies, arrows and accented letters.
- One small contextual hint: `Press and hold any character to see more forms.`
- A Help/learn affordance.

Do not fill the screen with all Unicode blocks or every specialist script. Keep the full catalogue accessible through All characters, script browsing and search.

### 54.3 Returning-user landing experience

For returning users, prioritize their chosen/pinned categories and quick-access collections. A sensible default order is:

1. Search.
2. Personal quick-access rail (if configured).
3. Recent / Most Used / Favorites tabs or filter.
4. Pinned categories or collections.
5. Category browser and character grid.

Allow the user to customize ordering. Do not force a personalized section if the user disables personalization.

### 54.4 Category navigation

- Keep the two primary library tabs obvious and unchanged.
- Inside Characters & Symbols, show a concise category browser using labels and recognizable icons where helpful.
- Provide `All characters` and `Browse by script` entry points.
- Use collapsible/expandable groups for specialist categories.
- Show category names rather than requiring users to infer an icon's meaning.
- Support category search when the category list becomes large.
- Show item counts only when counts are accurate for the active dataset and filters.
- Preserve scroll position and category selection when switching tabs and returning from detail views.
- Provide a clear back path without forcing the user to restart at the root.

### 54.5 Density and visual comfort

Provide Compact, Balanced and Comfortable grid density modes.

- Compact: more characters visible, still distinguishable, not microscopic.
- Balanced: recommended default.
- Comfortable: larger character previews and expanded touch spacing.

Respect system font scale and display size. Never shrink glyphs below a readable size just to show more items. Keep touch targets separate from glyph size: hit areas can be larger than the visible glyph.

## 55. Contextual variant discovery — refinements to Revision 4

Section 38.5 remains authoritative. Add these additional safeguards and behaviors:

### 55.1 Never let the finger obscure the popup

A popup must not render directly beneath the point of contact when that makes the options impossible to see. Offset it above or sideways from the finger and keep the currently highlighted glyph visible. This is a specific usability requirement, not a cosmetic detail.

### 55.2 Explain secondary symbols on keys

For physical keyboard keys that have configured long-press alternatives:

- Offer a setting to show small secondary-symbol legends.
- Make the setting easy to find under a plainly named control such as `Secondary symbols on keys`.
- Do not hide the feature behind obscure wording.
- Let users preview the layout before applying the setting.
- Support a no-legend/minimal layout for users who prefer clean keys.
- Preserve language-specific accented letters and do not silently replace a needed language character with a generic symbol.
- Allow the user to choose whether language variants or punctuation/symbols receive priority when a key has limited secondary positions.

### 55.3 Explicit alternative access

Long-press must not be the only route. From the character detail panel, include `Show variants`. For accessibility services, expose an equivalent custom action. For keyboard/mouse users, support context-menu activation or an equivalent action.

### 55.4 Popup layout and placement settings

Where supported, allow:

- Horizontal strip or compact grid for large variant families.
- Popup above/side placement when needed for finger visibility.
- Haptic feedback on/off.
- Reduced-motion behavior.
- User-defined preferred variant order.

Do not allow preferences to make selection targets overlap or place the popup outside the safe area.

### 55.5 Relationship labels

Within a family, label groups precisely:

- Exact typographic variants.
- Case variants.
- Diacritic/letter variants.
- Paired forms.
- Superscript/subscript forms.
- Enclosed forms.
- Related but semantically different characters.

For example, a hyphen-minus, en dash, em dash and mathematical minus may appear in a related family, but must retain distinct names and descriptions. Never silently substitute one for another.

## 56. Character insertion and editing experience — end-to-end

### 56.1 Exact insertion feedback

After insertion:

- Insert the selected code point/sequence exactly.
- Keep the library open for repeated insertion unless the user's setting says otherwise.
- Show a subtle, non-blocking confirmation only when useful (for example, a brief `Inserted em dash`).
- Do not display a snackbar after every rapid character if it interrupts selection.
- Update Recent and usage metrics only after successful insertion.
- Keep the host field focused and preserve its cursor/selection behavior.

### 56.2 Multi-select and insertion tray

Provide an optional temporary tray for users composing a sequence of several characters:

- Add character to tray.
- Reorder tray items.
- Remove one item.
- Clear tray.
- Preview exact resulting sequence.
- Insert all once as one logical edit where supported.
- Copy all instead of inserting.
- Preserve intentional spaces and combining sequences.

This must not become the default tap behavior. A normal tap still inserts immediately.

### 56.3 Character detail sheet

For a selected/long-pressed character, provide a concise detail surface with:

- Large glyph preview.
- Official Unicode name.
- Common/searchable aliases when verified.
- Code point(s), such as `U+2014`.
- Script and block, where meaningful.
- General_Category and relevant properties.
- Normalization/sequence information when useful.
- Related variants.
- Copy character.
- Copy code point.
- Add/remove favorite.
- Pin or add to collection.
- Show variants.

Do not expose every technical field on the default grid tile. Keep advanced metadata in the detail surface.

### 56.4 Safe insertion and no accidental transformations

- Search and preview must never mutate the host text.
- Opening/closing the library must never delete or replace selected text.
- Long-press popup cancellation inserts nothing.
- Choosing a variant inserts only that exact variant once.
- Similar-looking symbols must not be substituted automatically.
- Combining marks must not unexpectedly attach to an unrelated preceding character.
- Formatting/control characters require the explicit safety behavior already specified in Section 9 and Revision 2.
- Undo must treat a composed multi-character insertion as one logical transaction where safely supported.

### 56.5 Pair-aware character actions

For verified paired delimiters such as `(` and `)`, `{` and `}`, `[` and `]`, quotation pairs and angle brackets:

- Show the matching partner in details/variants.
- Offer `Insert pair` as an explicit action where useful.
- Do not automatically insert a closing pair on every tap unless the user has explicitly enabled smart-pair behavior.
- Provide independent opening and closing character insertion.
- Respect RTL and script-specific quotation conventions.

## 57. Search and discovery refinements

### 57.1 Search must teach without requiring exact Unicode vocabulary

Support ordinary language, synonyms and task descriptions. For example:

- `long dash` → verified dash forms.
- `bullet point` → bullet characters.
- `math minus` → mathematical minus and related operators.
- `greek omega` → uppercase/lowercase omega and verified variants.
- `curly quotes` → directional quotation marks.
- `small raised 5` → superscript five.
- `tiny lowered 5` → subscript five.
- `money symbol naira` → naira sign and Naira currency metadata.

Search should show the exact character name and a brief distinguishing label so users can choose correctly.

### 57.2 Search controls

Where useful, support filters for:

- Category.
- Script.
- Unicode block.
- Character type/property.
- Recently added.
- Favorites.
- Supported by current font/device.
- Sequence versus single code point.

Keep filters collapsed behind a filter action on small screens. Do not permanently consume a full row with filters.

### 57.3 Search result actions

Each result should support:

- Tap to insert.
- Long-press for contextual variants/details.
- Favorite.
- Copy.
- Add to tray.
- Compare similar forms.

Do not put six tiny icons on every result card. Reveal secondary actions on long-press, overflow or detail view.

### 57.4 No-result recovery

When search finds nothing:

- Offer spelling correction if confident.
- Show related category suggestions.
- Offer search by code point if the query resembles a code.
- Offer search by pasted glyph.
- Explain when a requested character is not in the pinned Unicode release or has no reliable alias.
- Offer `Suggest a character` with the query and optional details; submissions are local/draft until the user explicitly chooses to send.
- Never fabricate a matching glyph.

## 58. Learnability, contextual hints and Help Center

### 58.1 Just-in-time hints

After the first-use tour, use only occasional contextual hints, triggered when a feature is relevant and not already used. Examples:

- After several direct grid insertions: `Press and hold a character to see variants.`
- When the user opens a family the first time: `More opens the full family.`
- When favorites are empty: `Save a character to find it quickly next time.`
- When the user searches by a code point: `You can search by name, symbol or U+ code.`

Rules:

- One hint at a time.
- Never cover the selected character or host text field.
- Dismissible with a clear close action.
- Frequency-capped; do not repeat after dismissal unless the user asks for tips.
- Respect `Tips enabled` setting.
- Do not present a tooltip for a capability the user already uses confidently.

### 58.2 Help Center contents

Add a searchable, offline help section with:

- Getting started with Characters & Symbols.
- Searching by glyph, name, meaning and code point.
- Browsing scripts/categories.
- Tap versus long-press.
- Understanding variant families.
- Using More and character details.
- Favorites, Recent, Most Used, pins and collections.
- Multi-character tray.
- Superscript/subscript and combining marks.
- Copying a character and its code point.
- Missing-glyph troubleshooting.
- Offline data and updates.
- Accessibility controls.
- Privacy and personalization controls.

### 58.3 Feedback and suggestions

Provide a clear optional `Send feedback`/`Suggest a missing character` entry. It must:

- Let users report a missing character, wrong alias, broken relationship or bad rendering.
- Let users attach a code point or local screenshot only after explicit consent.
- Avoid automatically attaching host text or clipboard contents.
- Store drafts locally if offline.
- Explain whether the feedback is sent to Keyboard OS or a third party.

## 59. Accessibility requirements for the first-use journey and contextual discovery

- Every tour slide has a meaningful heading, text and announced progress state.
- Screen readers announce the purpose of each action, not just the visual glyph.
- Focus order is logical and returns to the invoking control after dismissal.
- Skip, Back, Next, Close and Restart are keyboard/switch-access reachable.
- Long-press has an accessible alternative action named `Show variants`.
- Press-drag-release is never the only way to select a popup item.
- Provide visible focus states.
- Respect system font scaling; tour content scrolls rather than clipping.
- High contrast must keep glyphs, labels, selection and disabled states distinct.
- Never rely on color alone to indicate the selected variant.
- Respect reduced motion; animated demonstrations have a static equivalent.
- Haptics are optional and never essential to understanding.
- Touch targets should follow current platform guidance; do not reduce a hit area to make the UI look denser.
- Ensure TalkBack, Voice Access, Switch Access and hardware keyboard navigation can complete the whole journey.
- Localize tour, tips, categories and accessible character names; do not concatenate translated strings mechanically.
- Test right-to-left onboarding and mixed-script search.

## 60. Onboarding and experience verification

### 60.1 First-open functional tests

- First tap of Characters & Symbols triggers the welcome state.
- Welcome state presents Start tour, Explore on my own and Skip.
- The user can complete the four-step tour.
- The user can skip from every step.
- Progress is saved if interrupted.
- Reopening offers resume without forcing it.
- Completed/skipped state prevents repeated full tours.
- Replay is available from Help and Settings.
- Onboarding is offline-capable.
- The host text field, selection, cursor and keyboard bounds remain stable.
- Tutorial sample actions do not alter host text until explicit Insert example.
- Only runtime-available features are described.
- Large text, TalkBack, RTL and reduced-motion modes work.

### 60.2 Usability task tests with new users

Test with participants who have not read the specification. Ask them to:

1. Find and insert an em dash.
2. Find the mathematical minus and distinguish it from a hyphen.
3. Find a bullet point.
4. Discover related quotation mark variants by long-press.
5. Open More and locate the full bracket family.
6. Find lowercase Greek omega.
7. Find the naira symbol.
8. Add a symbol to Favorites.
9. Explain the difference between Recent and Most Used.
10. Find and replay the tutorial.

Observe whether users succeed without hints after onboarding. Record confusion, mis-taps, time, wrong-character insertion and abandoned tasks. Do not treat one successful developer demonstration as usability validation.

### 60.3 Gesture usability tests

- Long-press popup never hides underneath the user's finger.
- A normal scroll does not accidentally trigger long-press.
- A long-press does not accidentally scroll the grid.
- Tap and hold behavior is consistent across tiles and search results.
- Dismissal never inserts a character.
- The popup can be reached at screen edges and in landscape.
- Accessible users can open the same variants without a press-and-drag gesture.

### 60.4 UX metrics — privacy preserving

Where analytics are enabled and consented, measure only aggregate interaction metadata:

- Onboarding start/completion/skip/resume rates.
- Successful task completion rates.
- Search no-result rate.
- Variant popup open/select/dismiss rates.
- Mis-tap and cancellation rates.
- Time to successful insertion.
- Use of Help/replay.

Do not log the actual character typed, search text, host text, clipboard contents or personal collections by default. Prefer local aggregate diagnostics and opt-in telemetry.

## 61. Research basis and product implications

This revision uses official platform guidance and qualitative community reports. Reddit posts are anecdotal, self-selected and not statistically representative. They are useful for identifying failure modes to test, not for claiming universal preferences.

### 61.1 Official onboarding guidance

Android's onboarding guidance recommends contextual, just-in-time education where appropriate, short logical steps, visible progress, and skip/resume paths. It also recommends asking for permissions only when they are needed and explaining their value. This supports the four-step, skippable first-use tour and the use of contextual hints rather than a permanent tutorial overlay.

Source: https://developer.android.com/design/ui/mobile/guides/patterns/onboarding

### 61.2 Platform-specific custom keyboard guidance

Apple's custom keyboard guidance states that users expect common keyboard behavior and that a tutorial may be better suited to the containing app than to the keyboard extension itself. Therefore:

- For Android/IME implementations, show the requested first-use tour inside the Characters & Symbols panel while maintaining stable keyboard geometry.
- For iOS custom keyboard extensions, keep in-keyboard education compact and use the containing app for the full guided tutorial where extension limitations make a multi-step tour unsuitable.
- Do not make the keyboard extension responsible for functionality the platform does not permit.

Sources:
- https://developer.apple.com/documentation/uikit/creating-a-custom-keyboard
- https://developer.apple.com/documentation/uikit/configuring-a-custom-keyboard-interface
- https://developer.apple.com/design/human-interface-guidelines/virtual-keyboards

### 61.3 Community feedback — custom symbols and discoverability

SwiftKey users have asked for custom secondary-key symbols such as bullet points, music notation and frequently used punctuation. This supports custom long-press mappings, a personal symbol set and a clear way to learn that secondary symbols exist.

Sources:
- https://www.reddit.com/r/Swiftkey/comments/1ahu99i/add_custom_symbols/
- https://www.reddit.com/r/Swiftkey/comments/1g7xfxm/edit_long_press_symbols_layout_and_add_additional/

### 61.4 Community feedback — popup visibility and finger occlusion

A November 2026 SwiftKey discussion complained that the user's finger covered the accented-character popup, making the selected alternative difficult to see. This directly supports rendering the popup offset from the touch point and keeping the highlighted glyph visible.

Source:
- https://www.reddit.com/r/Swiftkey/comments/1y53ah7/how_to_switch_back_to_old_popup/

### 61.5 Community feedback — configuration labels and discoverability

Several SwiftKey support discussions show users struggling to locate or understand the setting for long-press symbols, secondary legends and accented characters. This supports plain-language settings, live previews and onboarding that explicitly demonstrates long-press behavior.

Sources:
- https://www.reddit.com/r/Swiftkey/comments/11yqjy2/cant_display_symbols_over_letters/
- https://www.reddit.com/r/Swiftkey/comments/1f5kjsg/cannot_change_simplified_keys/
- https://www.reddit.com/r/Swiftkey/comments/1kcw5ah/how_do_i_enable_the_layout_with_accented_letters/

### 61.6 Community feedback — layout stability and muscle memory

SwiftKey users have complained about symbol-mode layout shifts and unexpected movement of the emoji key. This supports stable library geometry, preserving the two Keyboard OS entry-point positions, and avoiding sudden changes in key location.

Sources:
- https://www.reddit.com/r/Swiftkey/comments/1axaizq/stop_layout_from_shifting_when_symbol_menu_is/
- https://www.reddit.com/r/pixel_phones/comments/1uy6db8/did_they_recently_move_the_emoji_button_closer_to/

### 61.7 Research interpretation

The product decisions derived from these sources are:

- Do not hide core actions behind obscure settings labels.
- Show a visible secondary-character legend where the user prefers it.
- Let users customize which symbol appears on a long-press.
- Keep language-specific accented letters from being displaced by generic symbols without user control.
- Position popups so fingers do not obscure the choices.
- Keep library/keyboard geometry stable and preserve muscle memory.
- Give users direct control over the location and visibility of optional controls.
- Test these as real tasks; do not assume a feature is discoverable merely because it exists.

## 62. Revision 5 final acceptance checklist

Revision 5 is complete only when all of the following pass in the real application:

- [ ] First tap on Characters & Symbols launches the first-use welcome experience.
- [ ] The welcome explains what the library is and what users can do.
- [ ] Start tour, Explore on my own, Skip and Close all work.
- [ ] Four short steps teach Browse, Search, Tap/Long-press variants, and Recent/Favorites/Most Used/Collections.
- [ ] An optional advanced-tools discovery card is available after the tour.
- [ ] A safe practice buffer demonstrates actual controls without changing host text unintentionally.
- [ ] Tutorial progress persists and can be resumed.
- [ ] Full onboarding does not repeat on every open.
- [ ] Replay is available in Help/Settings.
- [ ] Onboarding text is localized and accessible.
- [ ] Features shown in onboarding match runtime availability.
- [ ] The tour does not require network, account or unrelated permissions.
- [ ] Host cursor, selection, keyboard height and composer position remain stable.
- [ ] New users see useful starter categories, not an empty Recent screen.
- [ ] Returning users see their personal quick-access setup.
- [ ] Primary grids remain compact by default.
- [ ] Long-press popups are visible above/away from the finger.
- [ ] The same variants are reachable through an accessible non-gesture action.
- [ ] Secondary symbol legends can be enabled, disabled and previewed.
- [ ] User-configured long-press mappings preserve language-specific needs.
- [ ] A multi-character tray supports safe sequence insertion.
- [ ] Character detail exposes useful metadata without overloading the main grid.
- [ ] Paired-delimiter suggestions are explicit and do not auto-insert unexpectedly.
- [ ] No-result search provides useful recovery paths.
- [ ] Contextual hints are frequency-capped and dismissible.
- [ ] Help is searchable and offline-capable for core documentation.
- [ ] Users can report missing characters without exposing host text.
- [ ] New-user task tests cover at least the ten tasks in Section 60.2.
- [ ] TalkBack, Voice Access, Switch Access, large text, high contrast, RTL and reduced motion pass.
- [ ] All previously required Revision 1–4 tests still pass.

## 63. Required deliverables added by Revision 5

The coding agent must add or update:

- `characters_symbols_onboarding_flow.md` — actual flow, copy, states and replay behavior.
- `characters_symbols_help_content.md` — offline help articles and contextual tips.
- `characters_symbols_ux_test_plan.md` — scenario-based new-user and returning-user tasks.
- `characters_symbols_accessibility_test_matrix.md` — TalkBack/VoiceOver, switch, voice, large text, contrast, RTL and motion testing.
- `characters_symbols_feature_availability.json` — runtime capabilities used to avoid teaching unavailable features.
- `characters_symbols_onboarding_state` persistence model/documentation.
- Updated `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md` and `PROJECT_REQUIREMENTS_REGISTER.md`.

Do not create duplicate documents if equivalent project artifacts already exist; extend the existing authoritative files.

## 64. Revision 5 change history

- **Revision 5 (2026-12-16):** Adds mandatory first-open Characters & Symbols onboarding, four-step interactive tour, safe practice buffer, persistent/resumable/replayable onboarding state, feature-availability-aware education, advanced-tools discovery, compact/new-user and personalized/returning-user landing states, improved category navigation, finger-occlusion-safe popups, secondary-symbol legend discovery and language-aware customization, insertion tray, explicit pair actions, richer search recovery, contextual help, feedback/reporting, expanded accessibility and end-to-end UX testing. Adds official Android/Apple onboarding and custom-keyboard guidance plus fresh Reddit qualitative research. Preserves the two-library architecture and the existing Symbols/Emoji keyboard launch points.

---

**END OF REVISION 5 ADDENDUM — ALL EARLIER SPECIFICATIONS REMAIN IN FORCE.**

# REVISION 6 — END-TO-END VISUAL DESIGN, INTERACTION DESIGN, ACCESSIBILITY AND USABILITY STANDARD

**Revision date:** 2026-12-17  
**Scope:** Both primary libraries — `Characters & Symbols` and `Visuals & Expressions`  
**Design authority:** Keyboard OS design system + Apple Human Interface Guidelines principles + platform-native keyboard constraints + WCAG 2.2 AA as a practical accessibility baseline  
**Precedence:** This addendum expands Revision 5. It does not remove, weaken or replace any data, feature, platform, privacy or functional requirement in Sections 0–64. Where a visual decision conflicts with correct keyboard behavior, accessibility, platform policy or an existing product requirement, preserve the higher-priority requirement and document the resolution.

## 65. Revision 6 mission — native-product quality, not visual decoration

The two libraries must feel like one coherent, carefully art-directed Keyboard OS experience. They must be powerful without appearing complicated, compact without becoming cramped, and discoverable without requiring users to memorize hidden gestures.

Apply the quality principles in Apple's Human Interface Guidelines:

- **Clarity:** controls, hierarchy, labels and outcomes must be understandable at a glance.
- **Consistency:** the same action behaves and looks the same wherever it appears.
- **Familiarity:** use recognizable patterns for search, tabs, grids, menus, selection, dismissal and insertion.
- **Feedback:** show that a tap, insertion, favorite, download, search or media action succeeded or failed.
- **Simplicity:** show the most useful actions first; reveal advanced controls only when relevant.
- **Preservation of context:** opening or closing a library must not unexpectedly move the host composer, lose the cursor, discard selection or reset browsing state.
- **Flexibility:** support touch, assistive technology, hardware input and different device sizes.
- **Accessibility by design:** accessibility must be part of the component and data model, not a last-minute label pass.
- **Craft:** spacing, typography, icon alignment, animation, loading, empty states and error recovery must all be deliberate.

This is a HIG-informed design standard, **not an instruction to copy Apple's interface, use Liquid Glass everywhere, or make the Android keyboard look like an iOS app**. Retain Keyboard OS's established warm beige/ivory/charcoal design language and restrained coral accent. Use native platform behavior where it improves familiarity. On Apple platforms, respect platform conventions and extension restrictions; on Android, respect IME lifecycle and `InputConnection` behavior.

The best interface is not the one with the most controls visible. It is the one that helps a person find and insert the right item with the fewest understandable actions.

## 66. The two-library product experience — shared foundation, distinct content behavior

### 66.1 Preserve two obvious launch points

The existing keyboard buttons remain the permanent entry points:

- The Symbols key opens `Characters & Symbols`.
- The Emoji key opens `Visuals & Expressions`.

Do not make users choose between both libraries every time they tap either key. Each button opens its own library immediately. A compact shared two-tab switcher inside the library may let users cross over without closing it.

### 66.2 Shared shell, separate browsing models

Both libraries share:

- Header and navigation behavior.
- Search field behavior and search affordances.
- Theme tokens, typography, spacing and icon rules.
- Recent/favorite/pinned/collection infrastructure where appropriate.
- Selection feedback and insertion tray patterns.
- Accessibility semantics and focus management.
- Error, loading, empty and offline-state conventions.
- Stable panel geometry and a predictable return-to-keyboard action.

They must **not** be forced into identical grids:

- `Characters & Symbols` is primarily a dense, precise text-character discovery and insertion tool. Use a uniform character grid, compact family previews and detailed metadata only on demand.
- `Visuals & Expressions` contains different visual media types. Emoji and kaomoji can use dense grids; stickers need preview tiles; GIFs need animated/static previews and a detail/insert step; packs need cover art and pack-level controls.

Do not show media cards in the character grid or render all visual content as tiny glyph tiles.

### 66.3 Preserve the user's context

On opening either library, capture a lightweight session context:

- Active host input connection/editor token where platform APIs permit.
- Active input type and editor action.
- Keyboard layout visible immediately before opening.
- Cursor/selection state only to the extent permitted and needed for safe insertion.
- Library tab, subcategory, scroll position and search query.
- Whether a composition tray or preview was open.

On close/back, restore the previous keyboard layout and focus context. Never assume the previous layout was QWERTY. If the host editor loses focus or changes, invalidate stale insertion targets safely and do not insert into the wrong field.

## 67. Visual design direction — Keyboard OS signature applied to both libraries

### 67.1 Design personality

The interface should feel:

- Warm, calm, precise and premium.
- Soft but not childish.
- Minimal but not empty.
- Dense enough for discovery but never crowded.
- Quiet in its default state, expressive when showing user-selected media.
- Familiar and functional before decorative.

Retain the Keyboard OS visual identity established by the keyboard reference:

- Warm beige/taupe surface family.
- Ivory/off-white content surfaces where needed.
- Charcoal primary text and glyphs.
- Muted secondary text.
- Restrained coral for primary accent or selected/active states only where contrast is sufficient.
- Soft, deliberate corner radii.
- Limited elevation; avoid heavy shadows and stacked cards.

Do not invent a second design language for the libraries. Both must look like a natural extension of the keyboard.

### 67.2 Use semantic design tokens

Create or reuse centralized tokens. Do not scatter raw color, radius or spacing values across individual components.

Required token families:

- `surface.keyboard` — base library/keyboard surface.
- `surface.panel` — library content surface.
- `surface.item` — character tile or media item surface, if a surface is needed.
- `surface.subtle` — restrained grouped/selected background.
- `text.primary`, `text.secondary`, `text.tertiary`, `text.disabled`.
- `icon.primary`, `icon.secondary`, `icon.disabled`.
- `accent.primary`, `accent.onPrimary`, `accent.subtle`.
- `state.selected`, `state.focused`, `state.pressed`, `state.error`, `state.success`, `state.offline`.
- `border.subtle`, `border.focus`, `divider.subtle`.
- Spacing scale: 4, 8, 12, 16, 20, 24, 32 logical units, adapted to the platform.
- Radius scale: small controls, tiles, panels and sheets; do not assign an arbitrary radius per component.
- Elevation scale: flat, floating popup and modal surface only.
- Motion tokens: short feedback, view transition and media-preview motion.

Token values must be resolved from the existing Keyboard OS design system. The agent must inspect actual current colors and compute contrast; it must not assume the existing coral or ivory pairing is automatically accessible.

### 67.3 Surface hierarchy and visual restraint

Use the fewest surface layers possible:

1. The keyboard/library base surface.
2. A subtle content grouping only when it clarifies relationships.
3. A floating contextual popup or modal sheet only when an action requires it.

Do not wrap every character in a separate heavy card. The character grid should feel like one clean field of characters. Use selection backgrounds, separators or subtle grouping only where they improve scanning.

Do not use gradients, glass blur, neon outlines, large shadows, decorative borders or permanent colored badges as a substitute for hierarchy.

### 67.4 Typography system

Use one primary interface type family and a compatible glyph fallback strategy.

- Screen/library title: clear, medium or semibold, not oversized.
- Section headings: compact and visually subordinate to the library title.
- Category labels: short, regular/medium, never tiny or low-contrast.
- Character glyphs: large enough to identify quickly and rendered using a font known to contain the glyph where possible.
- Metadata: secondary, concise and not needed for basic insertion.
- Search placeholder: describes what can be searched, not a vague `Search` alone.
- Buttons: verb-first or outcome-clear labels such as `Insert`, `Add to favorites`, `Copy code point`, `Preview`, `Download`.

Do not use thin font weights for small text. Support system text scaling/Dynamic Type where the platform permits. When a specific symbol font cannot scale naturally, provide an adjustable preview size and preserve readable metadata. The glyph itself must never become unreadably small when the interface text is enlarged.

### 67.5 Iconography

Follow `ICON_SYSTEM_STANDARD.md` without exception:

- One coherent icon family per platform/build.
- Consistent optical size, stroke/weight, fill behavior and baseline.
- Use labels for less familiar actions; never rely on an icon alone for a novel action.
- Use outline/neutral icons for passive toolbar actions and a restrained selected/fill state for active navigation where appropriate.
- Avoid mixing SF Symbols, Material Symbols, emoji and miscellaneous SVG sets in the same toolbar.
- Do not use Apple's SF Symbols outside license-permitted Apple-platform contexts. Use the project's approved cross-platform icon family on Android.
- Decorative icons are hidden from screen readers when their containing control already has a correct accessible name.

## 68. Shared library panel layout — exact hierarchy and behavior

### 68.1 Default panel composition

The panel must fit inside the keyboard's established area as far as platform constraints allow. Use this hierarchy:

```text
┌─────────────────────────────────────────────┐
│ [Keyboard/Back]  Library title   [Other tab] │  Header
├─────────────────────────────────────────────┤
│ [ Search characters, symbols or expressions ]│  Search
├─────────────────────────────────────────────┤
│ [Recent] [Favorites] [Most used] [Collections]│ Quick access (contextual)
├─────────────────────────────────────────────┤
│ [Category] [Category] [Category]  [More…]    │ Category filter (where relevant)
├─────────────────────────────────────────────┤
│                                             │
│              Scrollable content             │
│                                             │
└─────────────────────────────────────────────┘
```

This is a logical hierarchy, not a requirement to display every row permanently. In the compact keyboard panel:

- Keep the header and search easy to reach.
- Show either quick-access shortcuts or category chips based on the current view; do not stack multiple navigation strips if doing so leaves too little content area.
- On the landing view, show a compact `Quick access` row and a scrollable category section within content.
- Inside a category, show the category title and its relevant family chips; the global quick-access row may collapse.
- Keep the content grid as the largest area.
- Show the insertion tray only when multi-select, composition or queued insertion is active.

Never add a permanent decorative row just to fill space.

### 68.2 Header

The header contains:

- A predictable Back/Keyboard control on the leading side.
- Current library title, e.g. `Characters & Symbols`.
- Compact switch to the other primary library, if space permits.
- Optional Help/More action only if it fits without crowding; otherwise place Help in the overflow menu.

Requirements:

- The header height remains stable between states.
- The Back/Keyboard control has a clear accessible label and visible hit target.
- Do not show both a redundant close X and keyboard icon if they do the same thing.
- When the library is opened from the other keyboard button, reflect that library as selected.
- Tapping the already selected library tab does not reset its scroll/search state.

### 68.3 Search placement

Search is a clear, always-available primary affordance near the top of each library. It should not be buried inside a category menu.

- Use a standard recognizable search field with magnifying-glass icon, localized hint, clear action and optional voice/dictation affordance only when implemented and permitted.
- Character search hint: `Search characters, names or code points`.
- Visual search hint: `Search emoji, stickers, GIFs and reactions`.
- Preserve current tab scope and communicate it visually/accessibly.
- Search begins updating as the user types, with a brief debounce suitable for local indexing; local character results should feel immediate.
- Do not automatically open a second keyboard or launch an external app.
- If focusing search requires the system keyboard, use an intentional, clearly indicated transition and a one-tap return to the library/IME.
- Search text stays inside its library scope unless the user explicitly switches scope.

### 68.4 Quick-access navigation

The quick-access destinations must remain distinct:

- `Recent` — chronologically ordered successful insertions/views as defined per content type.
- `Most Used` — frequency-based, with a documented rolling or lifetime window and privacy-respecting local computation.
- `Favorites` — explicitly saved by the user.
- `Pinned` — items or categories deliberately pinned to quick access.
- `Collections` — user-created named groups.

Do not combine these into one list. Do not label frequency-ranked content `Recent`.

### 68.5 Scroll behavior

- The header and search remain stable while the results area scrolls.
- Category chips may scroll horizontally; do not make the entire panel horizontally swipe between categories.
- Main content scrolls vertically.
- Do not nest multiple same-direction scroll containers unless there is a clear, tested reason.
- Preserve scroll position when opening and closing a detail view or variant family.
- When search results change, reset to the top only when the query changes materially; never jump the scroll position while the user is browsing an unchanged result set.
- Show a subtle edge fade/continuation cue only when helpful; do not hide items behind overlays.

### 68.6 Stable geometry

Opening either library must not cause accidental layout shifts in the host app's composer, text field or surrounding viewport. Within the keyboard itself, preserve stable outer bounds and avoid rows appearing/disappearing in a way that shifts all content unpredictably. If the platform must resize the IME, animate/transition only as the platform allows and restore the previous state reliably.

## 69. Characters & Symbols — detailed visual and interaction specification

### 69.1 Landing view

The landing view must answer immediately: “What can I find here, and how do I insert it?”

Show:

1. Search field.
2. A compact, optional quick-access strip: Recent, Favorites, Most Used, Collections.
3. A small set of useful category entry cards or compact section rows (not a giant category wall).
4. A `Browse all categories` route.
5. A small `Learn`/Help affordance for first-time or returning users who need it.

Suggested first-use/empty landing content:

- `Find any character` with examples: `π`, `—`, `₦`, `Ω`, `→`.
- `Browse by type` with common categories: Punctuation, Mathematics, Currency, Greek, Arrows, Accents, Numbers, Scripts.
- `Recently used` appears after the user inserts items; before then, show a useful starter set, not a blank box.

Do not put every Unicode block on the landing page. The complete data is reached through Browse all, search and related families.

### 69.2 Category navigation

Use a two-level organization at most in the default flow:

- Level 1: approachable categories (Punctuation, Mathematics, Currency, Letters & Scripts, Numbers, Arrows, Shapes, Technical, Music, Units, Braille, Historic, etc.).
- Level 2: family/block/script subcategories.

For specialist Unicode material that needs deeper hierarchy, use search and a dedicated full-browser/details route rather than endless nested chips.

Category rules:

- Names are plain-language and localized.
- Category order uses a stable curated default, with user pinning/reordering.
- Show a clear selected state and current category title.
- Category chips must be horizontally scrollable and keyboard/screen-reader navigable.
- Provide `All categories` and a way back to the previous category.
- Do not require users to know Unicode block names.
- Expose technical Unicode block/script information in the character detail view.

### 69.3 Character grid

The default character grid should be a clean, calm and highly scannable grid.

- Use adaptive columns based on available width and minimum touch target requirements.
- On a typical phone-width keyboard panel, begin with a 6-column layout if that is what allows the target size and spacing to be met; increase/decrease responsively rather than hardcoding the column count.
- Give each character a generous interaction area even when the glyph is visually small.
- The glyph is centered optically, not merely positioned by its font box.
- Do not add a heavy card border around every cell.
- Use subtle selected/pressed/focused states.
- Keep the grid baseline consistent across Latin, Greek, symbols, combining marks and fallback fonts.
- For visually wide/combining sequences, use a preview container that does not clip marks.
- For inaccessible/invisible control characters, do not display a blank cell. Use a clearly identified placeholder such as `ZWJ` or `No-break space`, with a details explanation and a safe insertion warning.
- Provide a short accessible name, not just the glyph.

### 69.4 Character tile content hierarchy

Default tile:

- Primary: glyph.
- Secondary label: omitted for familiar/common glyphs when the grid is compact; available on detail or accessibility label.
- Do not place code points, long names or multiple badges on every tile.

Search-result tile/list:

- Glyph preview.
- Primary human-readable name.
- Short category/script label.
- Optional tiny code point if it materially helps distinguish similar matches.

Character detail:

- Large preview.
- Official Unicode name where available.
- Common/localized name or annotation.
- Code point(s) and sequence length.
- Script/block/category.
- Unicode version and status.
- Font/rendering warning if necessary.
- Related family variants.
- Actions: Insert, Add to Favorites, Copy, Copy code point, Copy escaped form, Show related variants, Details.

Never overwhelm the normal grid with detail metadata.

### 69.5 Character insertion feedback

On tap:

- Insert the exact selected sequence once.
- Do not silently normalize, replace or alter a semantically distinct character.
- Keep the library open by default so users can insert several characters in succession.
- Give restrained, immediate feedback (brief pressed/selected state and optional haptic if enabled).
- Provide a small, non-blocking `Inserted` confirmation where useful; it must not obscure the next character or keyboard controls.
- Offer Undo only if the operation can be reversed safely by the keyboard's own edit history.
- Preserve cursor placement and host editor state.
- Do not automatically submit/send the message.

Provide an easily discoverable `Return to keyboard` control. A user preference may optionally return to the typing layout after a successful insertion, but the default must favor multiple insertions without repeated reopening.

### 69.6 Multi-character sequence tray

The tray appears only when the user activates sequence-building or multi-select mode.

- Display chosen characters in insertion order.
- Allow removing one item, moving/reordering items, clearing all, previewing and inserting.
- Clearly show whether the tray contains one character or a multi-code-point sequence.
- Show cursor/insertion position only when it can be known safely.
- Prevent accidental loss if the user switches category or closes the library; offer a quiet confirmation or preserve a draft where safe.
- Provide `Insert` and `Clear` as clearly labeled actions.
- Do not display an empty tray permanently.

### 69.7 Contextual variants and family popups

The long-press system from Revision 4/5 is mandatory across eligible character tiles.

- Tap inserts the primary character.
- Long-press reveals the most relevant variants/related forms.
- Place the popup above or offset from the finger so the finger does not obscure the glyphs.
- Show a clear preview of the currently highlighted item.
- Allow tap selection and optional press-drag-release selection.
- Keep the popup compact; expose `More` to open the full family browser.
- If there are many variants, provide a horizontal scroller within the popup or open More; never shrink all glyphs until they are unreadable.
- Distinguish `true variants` (same character's locale/style/diacritic/compatibility forms where applicable) from `related symbols` (similar purpose, different semantics).
- Never imply that hyphen, en dash, em dash and mathematical minus are interchangeable.
- Include a non-gesture way to reach the same alternatives (accessible More/Variants button or details action).
- At screen edges, reposition the popup so it remains entirely visible.
- Close on outside tap, Back/Escape or successful selection, without accidental insertion on dismissal.

### 69.8 Character details and specialist tools

A detail sheet or subview should provide advanced information without turning the default grid into a technical dashboard.

Potential actions, shown only when applicable:

- Copy character.
- Copy Unicode code point(s).
- Copy UTF-8/UTF-16 representation.
- Copy HTML/XML entity.
- Copy JavaScript, Kotlin, Swift, Python or CSS escape form when a valid representation exists.
- Inspect normalized form and combining sequence.
- Compare visually similar characters.
- View related variants/family.
- Add to custom collection.
- Pin to quick access.
- Report missing/incorrect metadata.

Clearly distinguish Unicode scalar values, grapheme clusters, code points and UTF-8/UTF-16 encodings. Do not present them as the same concept.

## 70. Visuals & Expressions — detailed visual and interaction specification

### 70.1 First-use landing view

When the user first taps the Emoji key, open `Visuals & Expressions` and offer its own concise first-use introduction. Do not assume that completing Characters & Symbols onboarding teaches the visual library.

Suggested welcome:

**Title:** `Visuals & Expressions`

**Subtitle:** `Say more with emoji, kaomojis, stickers and GIFs.`

Core tour steps:

1. `Browse emoji` — explain categories and search.
2. `Personalize emoji` — demonstrate skin tone and valid person/hand variants.
3. `Express with text` — show kaomojis and text emoticons.
4. `Use visual media` — explain stickers, GIFs, favorites and the difference between local and online content.

Include Start tour, Explore on my own and Skip. Save/resume/replay state separately from Characters & Symbols onboarding. Do not request photo/media/network permissions during onboarding. Request permissions only at the moment the user chooses a feature that needs them, and only through the narrowest supported platform picker/API.

### 70.2 Visual library navigation

Use the same shared header and search architecture. Within Visuals & Expressions, use clear subcategory filters, for example:

- Emoji
- Kaomojis
- Text emoticons
- Stickers
- GIFs
- Reactions / image expressions
- My items / My packs

These are subcategories under Visuals & Expressions, not third-level primary libraries. Keep labels visible when space allows; use an overflow or horizontally scrollable filter only when needed. Do not replace clear labels with unfamiliar icons.

### 70.3 Emoji browsing grid

- Show a compact but comfortable adaptive grid.
- Use glyph sizes large enough to recognize facial expression and small details.
- Use stable cell positions so the grid does not jump as recent items change.
- Do not make emoji touch targets smaller than accessibility requirements just to fit more columns.
- Show the active category title or recognizable section state.
- Categories can be reached by chips, a category strip or accessible section list; do not require swipe-only navigation.
- Include `Recently used`, `Most used`, `Favorites` and `Frequently used` only as distinct, well-defined concepts.
- Include `Recently added` when release metadata is available.
- Do not permanently reserve a tall row for every recency/favorites category.

### 70.4 Emoji variant and skin-tone interaction

- Long-press an emoji with supported variations to reveal valid variants.
- Show the neutral/default form and available skin-tone variants, gender/profession/hair options and sequence variants only when the Unicode data defines them.
- Use the user's global preferred skin tone as a suggested/default choice, not an irreversible override.
- Allow per-emoji override and explicit reset to default.
- For multi-person/family/couple sequences, present only valid standardized combinations available in the pinned emoji release; do not generate arbitrary invalid ZWJ sequences.
- Make variants reachable through a non-gesture action for assistive technologies.
- The popup must not be hidden under the finger and must show the highlighted result clearly.
- Do not apply a skin tone to emoji that do not support one.
- Never alter an emoji sequence after insertion.

### 70.5 Kaomoji and text emoticon browsing

Kaomojis are multi-character text sequences and must be treated as text, not image media.

- Use a list/grid with a readable full preview; do not crop their long punctuation sequences.
- Show a short emotion/action label, e.g. `Happy`, `Shrug`, `Apology`, `Confused`, `Excited`.
- Tap inserts the complete sequence as one operation where supported.
- Long-press offers Copy, Favorite, Add to collection and Details.
- Provide horizontal overflow handling and scalable text.
- Preserve spaces, punctuation, combining marks and order exactly.
- Provide categories by emotion, action, animal, celebration, apology, affection, surprise and other useful themes.
- Allow users to submit custom kaomoji/text emoticon collections locally.

### 70.6 Sticker browsing

Sticker results need a visual-first experience:

- Use consistent thumbnail aspect ratios or deliberate masonry only if it remains stable and accessible.
- Provide pack cover, pack name, creator/provider and licensing/attribution metadata where required.
- Distinguish installed/downloaded packs from online discoverable packs.
- Show a preview before insertion when the action may be ambiguous or when a pack item is large/animated.
- Provide Add pack, Remove pack, Favorite, Download, Share (where supported), and Report content actions.
- Avoid auto-downloading an entire pack on a preview tap.
- Support pack-level recents and favorites.
- Provide content placeholders and image loading states without layout jumping.
- Use a clear no-preview fallback when a sticker cannot be rendered.

### 70.7 GIF and animated-media browsing

- Show a static thumbnail or paused first frame in the scrolling grid by default, unless a deliberate autoplay preference is enabled.
- If autoplay is enabled, animate only visible items, pause offscreen items and pause when the panel is backgrounded.
- Honor Reduce Motion and Data Saver; provide an option to disable auto-play.
- Never autoplay audio.
- Show a preview/detail surface before inserting a GIF where appropriate.
- Show duration, dimensions and file size when useful and known.
- Provide a clear `Insert GIF` action; do not automatically send/submit the host message.
- Show provider attribution and required labels.
- Handle provider rate limits, API outages, no results, removed content, moderation blocks and unavailable media gracefully.
- Cache thumbnails separately from original media and enforce storage limits.
- Do not prefetch full-resolution media for every result.

### 70.8 Reaction images and user-created content

- Clearly distinguish static reaction images, stickers and animated GIFs.
- Support user-owned/imported images through the OS photo picker or document picker where available.
- Do not request broad photo-library permission when a system picker can provide the chosen item.
- Add crop, transparent-background/outline tools and text overlay only when actually supported.
- Preserve original user files unless the user explicitly chooses a transformation.
- Allow personal packs, pack covers, names, reorder, export and deletion.
- Make licensing and provenance visible for provider content; do not imply that an internet image is free to reuse.

### 70.9 Visual media insertion behavior

- Emoji tap inserts immediately and leaves the library open for additional choices by default.
- Kaomoji tap inserts the complete text sequence and leaves the library open.
- Sticker tap inserts only when the host editor supports rich content and the action is clear; otherwise open a preview with an explicit `Insert`/`Copy`/`Share` fallback.
- GIF tap opens a preview or selection state; a clear `Insert GIF` action commits it when supported.
- Never auto-send, submit, post or publish media.
- When a host field does not support rich-content insertion, explain the limitation and offer only safe supported actions such as copy/share/save. Do not claim successful insertion.
- Keep the host app and text field focused whenever the platform permits.

## 71. Search experience — one consistent model, content-aware results

### 71.1 Search must be the fastest route to a known item

Search is a first-class feature in both libraries.

Characters & Symbols search should support:

- Actual glyph pasted into the field.
- Official Unicode name and aliases.
- Common words and meanings.
- Localized CLDR annotations.
- Script, language, block and category names.
- Code point formats such as `U+03A9`, `03A9`, `0x03A9` and supported programming escapes.
- Common typing terms, e.g. `long dash`, `bullet point`, `degree`, `naira`, `Greek omega`, `superscript two`.
- Related-family and semantic tags.
- Exact sequence search where applicable.

Visuals & Expressions search should support:

- Emoji names/keywords/emotions.
- Natural-language intent such as `laughing`, `facepalm`, `celebration`, `thank you`.
- Kaomoji emotion/action labels.
- Sticker/GIF metadata and provider search.
- Language-localized synonyms.
- Search by pasted emoji or text emoticon where feasible.

### 71.2 Search layout

- Search field is visually obvious and remains in a stable location.
- It has a leading search icon, helpful placeholder, clear button when nonempty and a visible active scope.
- Search focus is visibly indicated.
- Suggestions appear only when helpful; do not fill the screen with suggestions after every keystroke.
- Recent searches are local by default and removable individually/clearable.
- Search filters/scopes are optional and plainly labeled.
- Search results are grouped only where grouping improves understanding; avoid many section headers that push results below the fold.

### 71.3 Search ranking

Rank results in a transparent and testable order:

1. Exact glyph/code point/name match.
2. Exact localized alias or common-name match.
3. Strong semantic/name match.
4. User's favorites/pinned items when genuinely relevant.
5. Frequently used items only as a tie-breaker, not to bury exact matches.
6. Related variants and broader suggestions.

Do not allow personalization to override an exact match.

### 71.4 Search feedback and recovery

- Search updates progressively and quickly for local data.
- Show loading state only when necessary; never show an endless spinner for a local index.
- Show the exact query scope (e.g. `Emoji`, `Stickers`, `All characters`).
- Highlight matching name terms where useful.
- Offer corrections for obvious typos, but preserve the original query.
- No-results state says `No matches found` and offers clear next steps: check spelling, search a related term, browse categories, paste a glyph, broaden to a related collection.
- If remote visual search is unavailable, local emoji/kaomoji/installed sticker results remain available.
- If offline, show a concise offline status and keep local results searchable.
- Do not turn provider errors into empty-result states; distinguish `no results` from `service unavailable`.

## 72. Interaction design — touch, long-press, selection and dismissal

### 72.1 Gesture hierarchy

Use gestures to speed up known tasks, never as the only way to reach core functionality.

- Tap: select/insert/open the obvious item action.
- Long-press: reveal contextually relevant variants/actions.
- Drag within a variant popup: preview/select only where supported and safe.
- Scroll: browse content.
- Swipe: may dismiss a detail sheet only when it does not conflict with scrolling or accessibility navigation.
- Pinch/zoom: optional for detailed visual previews only; never required.

Do not overload a single gesture with conflicting meanings.

### 72.2 Long-press timing and cancellation

- Reuse the keyboard's centralized gesture recognizer and configured threshold.
- Use a movement tolerance to distinguish scroll from long-press.
- Cancel the popup when scrolling begins or the pointer moves outside the allowed gesture zone before activation.
- Avoid opening popups during rapid tapping.
- Ensure long-press release without selection cancels safely.
- Do not insert the original character and an alternative together accidentally.
- Make thresholds configurable within a sensible supported range, but use a consistent default across all character/media tiles.

### 72.3 Finger occlusion and popup geometry

- Never place the selected glyph directly under the finger.
- Offset the popup above and slightly away from the touch point, then clamp it within visible bounds.
- Anchor the popup to the source tile so its relationship remains clear.
- Use a preview/highlight that remains visible while dragging.
- In narrow layouts, use a horizontal strip or small sheet; do not create a popup so wide that it clips.
- If the source tile is near the top edge, place the popup below or in the safest available area.
- Ensure the popup is above the active content but does not cover the search field or navigation controls unnecessarily.

### 72.4 Accessible alternatives to gestures

Every action available through long-press must have an alternative:

- A visible More/Variants control in item details or search results.
- An accessibility custom action for compatible screen readers.
- A focusable overflow/variant button when appropriate.
- Hardware keyboard context action where supported.

Do not make a user discover long-press by accident.

### 72.5 Press feedback

- Provide a restrained pressed state immediately.
- Provide selection feedback when a variant changes.
- Haptic feedback is optional, user-configurable and must honor platform settings.
- Never use sound as the only feedback.
- Avoid repeated strong vibration while scrolling or navigating a grid.

### 72.6 Dismissal and back behavior

Use a predictable navigation stack:

1. Close an open variant popup/detail/preview.
2. Return from a subcategory to its parent category.
3. Return from search results to the prior browse state while retaining the query when useful.
4. Switch/close the library and restore the previous keyboard layout.

Back/Escape must never accidentally insert or delete content. Tapping outside a transient popup may dismiss it; tapping outside a persistent library panel must not silently discard a multi-character tray or creator draft.

## 73. Insertion, previews and state feedback

### 73.1 The insertion contract

Every item must have a clearly defined action type:

- Text character/sequence: commit exact text.
- Emoji: commit exact emoji sequence.
- Kaomoji/text emoticon: commit exact multi-character text.
- Sticker/GIF: commit rich content only when supported by the host/platform; otherwise offer explicit fallback.
- Image/reaction image: use the supported rich-content or sharing path.

Do not treat all items as identical strings or all media as immediately insertable.

### 73.2 Success feedback

Success should be clear but quiet:

- Brief selected/pressed feedback.
- Optional subtle haptic.
- Short confirmation for longer operations, downloads or pack installations.
- No blocking modal after every character.
- Undo affordance only when a safe undo record exists.

### 73.3 Failure feedback

When insertion fails:

- Do not pretend the item was inserted.
- Keep the current selection/preview where possible.
- Explain the failure in plain language.
- Offer a supported recovery (retry, copy text, save locally, share externally, return to keyboard).
- Do not expose stack traces or provider/API error codes to end users.

### 73.4 Multi-item insertion

Allow sequence selection for Characters & Symbols and optionally multi-select emoji where the host input supports plain text. Use an insertion tray only when the user explicitly enters multi-select/composition mode. Do not silently concatenate media items or send a multi-item message.

### 73.5 Editing safety

- Preserve cursor and selection where host APIs allow.
- Do not read surrounding host text merely to personalize library results unless a separately documented, consented feature requires it.
- Do not insert into a stale editor after focus changes.
- Commit a selected sequence as one logical operation where possible, so keyboard Undo can reverse the complete action.
- Keep the library open after text/emoji insertion by default for repeated use.

## 74. Accessibility — mandatory design and engineering criteria

Accessibility is a release gate, not an optional enhancement.

### 74.1 Touch target and spacing

- Android controls: target at least 48 × 48 dp where feasible, following Android accessibility guidance.
- iOS/iPadOS controls: target at least 44 × 44 pt where applicable to platform guidance.
- If a dense grid needs visually smaller glyphs, enlarge the hit region without overlapping neighboring actions.
- Where physical constraints prevent the recommended dimensions, add generous spacing, alternate interaction, accessible focus and real-device testing; document the exception.
- Do not make variants, favorite buttons or close controls tiny merely to fit more on screen.

### 74.2 Contrast and non-color cues

- Meet WCAG 2.2 AA text contrast: 4.5:1 for normal text and 3:1 for qualifying large text.
- Important non-text UI components and focus indicators should meet at least 3:1 against adjacent colors where WCAG criteria apply.
- Never indicate selected/favorite/disabled/downloaded state by color alone; use shape, checkmark, label or semantic state as well.
- Test the real warm beige/ivory/coral palette; do not assume it passes contrast.
- Support high-contrast/system contrast settings where available.

### 74.3 Screen readers

Every interactive control must expose:

- A concise, localized accessible name.
- Correct role (button, tab, search field, grid item, checkbox, switch, etc.).
- State (selected, checked, disabled, expanded, loading) when relevant.
- A useful action/result description without redundant wording.

Character tile announcement example:

`Em dash. Punctuation. Double-tap to insert. Custom actions: variants, details, favorite.`

Emoji tile announcement example:

`Smiling face with hearts. Emoji. Double-tap to insert. Custom action: skin-tone and sequence variants.`

Do not announce meaningless glyph descriptions such as `black squiggly line` when a reliable Unicode/CLDR name exists. When names are unavailable, provide a helpful fallback and code point in details.

- Do not label each decorative icon if the containing control already has a clear name.
- Avoid announcing every grid cell's decorative metadata.
- Maintain logical focus order: header, search, quick access, category controls, results, contextual actions, insertion tray.
- After insertion, do not unexpectedly send focus back to the host app unless the user chooses Return to keyboard.
- When a popup opens, announce its title/context and the number/role of options where possible.
- When a result grid updates, announce result count or a concise status—not every result automatically.

### 74.4 Motor accessibility

- Support switch access and sequential focus through all categories, grid items, search and actions.
- Provide a tap/non-drag alternative to press-drag-release variant selection.
- Avoid requiring double-tap timing, precise swipes or multiple simultaneous fingers.
- Make drag/slide selection optional.
- Support adjustable long-press thresholds and disable-gesture preferences.
- Make controls forgiving without triggering adjacent actions.
- Provide a clear Back/Close/Return-to-keyboard target.

### 74.5 Cognitive accessibility

- Use familiar category names and plain language.
- Use one primary action per surface where possible.
- Keep labels stable; avoid clever, ambiguous names.
- Explain technical terms in character details, not on every tile.
- Keep navigation depth shallow.
- Do not rely on memory of hidden gestures.
- Show current location and selected tab.
- Make destructive actions reversible or confirm only when truly necessary.
- Avoid surprise navigation after insertion.
- Use consistent placements for search, back, close, favorite and more.

### 74.6 Low vision, larger text and display adaptation

- Support platform text scaling/Dynamic Type where possible.
- Prevent clipped labels, cropped variant popups, hidden actions or overlap.
- Keep glyph previews readable at larger settings.
- Offer a `Comfortable` density mode when the platform scale alone cannot meet the user's preference.
- Do not simply scale the entire panel until the grid becomes unusable; reflow columns and scroll instead.
- Support display zoom, magnification and increased contrast.

### 74.7 Hearing and sensory accessibility

- No essential state is communicated only by sound or haptic.
- Sounds are off by default for library browsing.
- Haptics are subtle and optional.
- Honor system haptic/sound settings where accessible.
- Provide a reduced-sensory option that disables optional animation, sound and vibration.

### 74.8 Reduced motion and flashing

- Respect system Reduce Motion / animation preferences.
- Replace large slides, zooms and parallax with simple fades or no motion.
- Avoid repeated bouncing/pulsing decoration.
- Never flash content rapidly.
- Do not autoplay animated media when reduced motion is enabled unless the user explicitly starts playback.
- Ensure animation is never the only way to reveal selected state or feedback.

### 74.9 RTL and localization

- Mirror navigation/layout direction where appropriate for RTL languages.
- Do not mirror the actual Unicode glyph, mathematical meaning, brackets, arrows or content sequence incorrectly.
- Use locale-aware names, sorting and search aliases.
- Handle bidirectional text in mixed-script search results and character details.
- Keep code points and technical representations directionally isolated so RTL rendering does not reorder them.
- Support localized date/time/number metadata where displayed.
- Avoid concatenating localized fragments that break grammar.

### 74.10 Accessibility testing

Test at minimum with:

- TalkBack and VoiceOver (where platform-supported).
- Switch Access / Switch Control.
- Voice Access / Voice Control.
- Largest supported text settings.
- High contrast/increased contrast.
- Color vision simulation.
- Reduced motion.
- RTL locale.
- One-handed use and reachability.
- External hardware keyboard navigation.

Automated scans are helpful but do not replace hands-on assistive-technology tests.

## 75. Motion, feedback and micro-interactions

### 75.1 Purposeful motion only

Motion must explain hierarchy, action and state, not decorate every tile.

Suggested behavior:

- Library open: short transition anchored to the key where possible, or simple fade/slide consistent with platform behavior.
- Tab switch: short crossfade or restrained horizontal transition; keep shell stable.
- Category switch: content changes with no unnecessary full-panel movement.
- Character press: subtle scale/opacity or surface response.
- Long-press popup: concise scale/fade from the source tile, positioned away from the finger.
- Detail/preview: shallow sheet transition; do not use exaggerated spring/bounce.
- Favorite: small check/fill transition.
- Download: clear progress and completion state.

As a starting guideline, keep micro-interactions around 100–180 ms and larger transitions around 160–240 ms, then tune by device performance and actual usability. These are project targets, not universal platform rules. Use platform motion APIs/curves where appropriate.

### 75.2 Motion constraints

- Follow the user's gesture direction where possible.
- Avoid animating the whole library if only a small region changes.
- Avoid layout reflow animations that move the user's target under their finger.
- Avoid large blur/scale effects and layered parallax in a compact keyboard surface.
- Honor Reduce Motion.
- Keep transitions interruptible and state-safe.

### 75.3 Feedback consistency

Every operation must communicate one of: active, selected, inserted, saved, loading, downloaded, unavailable, failed or cancelled. Use visual feedback plus optional haptic; never depend only on color or vibration.

## 76. Responsive design, device configurations and keyboard stability

### 76.1 Adaptive width and height

The libraries must function on:

- Narrow phones.
- Standard phones.
- Large phones.
- Foldables.
- Tablets where keyboard width differs.
- Portrait and landscape.
- Different display density and font scaling.
- Split-screen/multi-window where applicable.

Do not hardcode screenshot pixels. Use density-independent layout constraints, insets, safe areas and measured available space.

### 76.2 Compact and comfortable density

Provide two clear density preferences:

- `Compact`: more results visible, still respects minimum interactive targets and readability.
- `Comfortable`: more breathing room, larger targets and clearer labels.

Default should be the best balanced mode for the actual device width and keyboard height. Do not let Compact bypass accessibility minimums.

### 76.3 Landscape and narrow-height behavior

- Reduce nonessential landing content, not touch target size.
- Allow category chips to scroll.
- Keep search reachable.
- Reduce visible metadata before reducing glyph legibility.
- Preserve current selection/scroll state.
- Ensure the insertion tray can collapse.
- Avoid forcing a new full-screen activity solely to fit the grid unless a platform-specific design requires it.

### 76.4 Tablet and large-screen behavior

When space is abundant:

- Increase the number of columns rather than enlarging every glyph excessively.
- Use optional category sidebar/rail and content grid only when the available size justifies it.
- Keep the two main libraries as the only top-level destinations.
- Avoid leaving content stretched edge-to-edge with long, unreadable rows.
- Preserve touch target size and visual rhythm.

### 76.5 No layout jumps

The UI must not jump because:

- Search suggestion rows appear/disappear.
- Recent items change.
- A GIF thumbnail loads.
- A category has no icon.
- A font fallback is triggered.
- A new result is inserted at the top.
- A media provider returns a different image ratio.

Reserve predictable space, use stable item sizes and use appropriate placeholders.

## 77. Complete UI state matrix

Every major view must define and implement the following states. Do not leave any view with a blank surface or infinite loading indicator.

### 77.1 Shared states

- First open / onboarding.
- Returning user.
- Loading.
- Content ready.
- Search active.
- No results.
- Offline.
- Provider unavailable.
- Permission not yet requested.
- Permission denied.
- Permission permanently denied/restricted.
- Unsupported host/editor.
- Insertion success.
- Insertion failure.
- Empty favorites.
- Empty recents.
- Empty collections.
- Error/retry.
- Accessibility focus.
- Reduced motion.
- Large text.
- RTL.

### 77.2 Empty-state copy and action

Examples:

- Empty Recent: `Your recently inserted items will appear here.`
- Empty Favorites: `Save characters or expressions to reach them quickly.`
- Empty collection: `Add items to this collection as you browse.`
- No character results: `No matching characters. Try a name, symbol, script or code point.`
- No GIF results: `No GIFs found. Try another phrase or browse reactions.`
- Offline media: `Online media isn't available offline. Emoji, kaomojis and saved packs are still available.`
- Missing glyph: `This character may not be supported by the current font or app.`

Each empty/error state should include one relevant recovery action, not a row of unrelated buttons.

### 77.3 Loading states

- Show content immediately when local data is available.
- Use skeleton placeholders only when layout is known and the wait is noticeable.
- Use determinate progress only when progress can be measured.
- Do not use a spinner for fast local category changes.
- Avoid infinite shimmer; honor reduced motion.
- Keep the user able to close/return while remote media loads.

### 77.4 Error and retry states

Separate:

- No matching results.
- Network unavailable.
- Provider rate-limited.
- Provider rejected/unavailable.
- Asset failed to download.
- Asset format unsupported.
- Host editor cannot accept rich content.
- Character glyph not rendered by current font.

State the issue plainly, preserve user input/search and offer a targeted recovery.

## 78. Privacy, permissions and user trust in the interface

- No account is required for core character browsing or local emoji browsing.
- Do not read host text, message contents or clipboard contents to populate library recommendations.
- Search queries inside the library are local by default for Characters & Symbols and local emoji/kaomoji.
- Remote media queries go only to the selected provider under disclosed terms; provide privacy information and clear provider attribution.
- Do not collect typed host text or the actual symbols/emoji inserted for analytics by default.
- Do not upload personal sticker images or packs without explicit user action.
- Use the OS photo picker/document picker instead of requesting broad photo access when possible.
- Ask for network/media permission only at the moment it is necessary; explain the benefit before the system prompt if the platform supports a rationale.
- Make permissions optional when a useful local experience remains possible.
- Provide clear controls to clear search history, recents, downloaded media, favorites and user content.
- Cloud sync must be opt-in, describe what is synchronized and offer local-only mode.
- Password/secure fields must not expose the library's personalized content in a way that leaks private data; honor host/editor restrictions.
- Provider content must be moderated/safety-filtered where required by the provider contract and product policy.

## 79. Settings and personalization — simple defaults, depth on demand

Expose library-specific settings without overwhelming ordinary users.

Recommended groups:

### Appearance and density
- Compact / Comfortable density.
- Follow system appearance (default).
- Existing Keyboard OS theme options where supported.
- Character preview size.
- Optional category label visibility.

### Interaction
- Long-press enable/disable.
- Long-press sensitivity within tested limits.
- Popup placement/size where needed.
- Slide-to-select enable/disable.
- Haptic feedback.
- Keep library open after insertion / return to keyboard preference.

### Discovery
- Show Recent.
- Show Most Used.
- Show Favorites/pinned quick access.
- Manage category order.
- Manage custom collections.
- Replay onboarding.
- Contextual tips on/off.

### Emoji and media
- Default skin tone.
- Per-emoji variant overrides/reset.
- Autoplay GIFs on/off.
- Reduce data usage.
- Media cache limit/clear cache.
- Download on Wi-Fi only where applicable.
- Manage installed sticker packs.

### Privacy and data
- Clear recent searches.
- Clear recents.
- Clear Most Used history.
- Export/import personal collections.
- Local-only vs opt-in sync.
- Privacy and provider information.

Do not expose every advanced preference as an on-screen toggle. Use plain-language grouped settings and safe defaults.

## 80. Platform-specific implementation and HIG interpretation

### 80.1 Apple HIG principles

Use Apple's HIG as a design-quality reference for hierarchy, layout, accessibility, typography, search, menus, context menus, motion, system appearance and feedback. Do not imitate Apple's branded assets or use proprietary SF Symbols outside permitted platform terms.

Key implications:

- Prioritize the most important content and actions.
- Use progressive disclosure for large catalogues.
- Search should be easy to find, update quickly and offer relevant suggestions/filters.
- Context menus should contain relevant actions, not become a dumping ground for every advanced feature.
- Use consistent menu grouping and label verbs clearly.
- Motion should be purposeful, brief and respect Reduce Motion.
- Dark Mode should use a designed dark palette with adequate contrast, not simply invert colors.
- Layout adapts to screen size, orientation, safe areas, reading direction and text scaling.
- Typography remains readable and hierarchy persists at larger accessibility sizes.
- The custom keyboard must respect extension constraints and keep common keyboard behaviors familiar.

### 80.2 Android IME behavior

- Implement the library in the actual `InputMethodService`/IME view and preserve the active `InputConnection` where possible.
- Respect editor input type, IME options, composing text and field restrictions.
- Preserve the keyboard surface lifecycle; do not assume an ordinary activity can be launched without losing context.
- Avoid requiring network access or full-access permissions for offline character browsing.
- Use TalkBack semantics and at least 48dp touch targets where feasible.
- Ensure rich media insertion uses supported input-content APIs and check host support before showing Insert as available.

### 80.3 iOS custom keyboard behavior

- Respect the custom keyboard extension's height, host editor and system restrictions.
- Verify behavior with and without Full Access; do not assume network, shared storage or rich-content capabilities are always available.
- Keep the in-keyboard interface focused and lightweight.
- Put extensive settings and complex media creation in the containing Keyboard OS app where extension constraints make them inappropriate.
- Use the supported text document proxy and keyboard extension APIs; do not promise unsupported host-app control.
- Test security-sensitive/secure input fields and platform keyboard switching.

### 80.4 Cross-platform parity

The product capability model is shared, but the presentation and implementation may differ by platform. Maintain the same conceptual features, names and data model while following platform-native constraints. A feature unsupported on one platform must be visibly labeled as unavailable or supported through an alternative; never silently pretend parity.

## 81. UI component inventory and design ownership

Build/reuse shared components rather than hand-styling each screen.

Required component concepts:

- `LibraryShell`
- `LibraryHeader`
- `LibrarySwitcher`
- `LibrarySearchField`
- `QuickAccessBar`
- `CategoryChipRow`
- `CategorySection`
- `AdaptiveCharacterGrid`
- `CharacterTile`
- `CharacterVariantPopup`
- `CharacterDetailSheet`
- `CharacterSequenceTray`
- `EmojiGrid`
- `EmojiVariantPicker`
- `KaomojiTile`
- `StickerGridTile`
- `StickerPackHeader`
- `GifPreviewTile`
- `MediaPreviewSheet`
- `FavoriteControl`
- `CollectionPicker`
- `InsertionFeedback`
- `EmptyState`
- `OfflineState`
- `ProviderErrorState`
- `LibraryHelpEntry`
- `OnboardingHost`

Component names may differ to match project conventions. The important requirement is shared visual logic, consistent semantics and a clear source of truth for state.

Each component must document:

- Purpose and allowed contexts.
- Inputs/state.
- Interaction behavior.
- Accessibility role/name/state.
- Loading/empty/error states.
- Responsive behavior.
- Theme tokens.
- Test coverage.

## 82. Design verification and usability research gates

### 82.1 Mandatory screenshot set

Capture the actual application (not a design mockup only) at minimum:

1. Characters & Symbols first-open welcome.
2. Characters & Symbols landing view.
3. Character category grid.
4. Search results for `em dash` or `infinity`.
5. Long-press variant popup positioned away from finger.
6. Character detail/Unicode metadata.
7. Multi-character tray.
8. Visuals & Expressions first-open welcome.
9. Emoji landing and category grid.
10. Skin-tone/variant picker.
11. Kaomoji list/grid.
12. Sticker browse/pack detail.
13. GIF search/preview.
14. Empty results.
15. Offline/provider failure.
16. Dark Mode.
17. Large text/accessibility mode.
18. RTL layout.
19. Landscape/narrow-height layout.

### 82.2 Visual critique checklist

For every screenshot, review:

- Is the primary task obvious within one second?
- Is the current library and category clear?
- Is the search affordance obvious?
- Does the content occupy the majority of the useful area?
- Are the grid columns and baselines aligned?
- Are items too cramped or too sparse?
- Are labels readable and not redundant?
- Is the active/selected state clear without relying on color alone?
- Does the panel preserve the host app and keyboard context?
- Does any popup hide under the finger or clip off-screen?
- Does content load without layout jumping?
- Is the interface visually related to the Keyboard OS keyboard?
- Are advanced actions discoverable but not permanently cluttering the screen?

### 82.3 Usability studies

Conduct task-based tests with:

- First-time users unfamiliar with the library.
- Frequent symbol users (writers, students, developers, mathematicians, multilingual users).
- Users of assistive technologies.
- Users who rely on larger text or motor adaptations.

Tasks should include:

- Find and insert an em dash.
- Find mathematical minus and understand it is not the same as a hyphen.
- Find a currency symbol by name.
- Search a Unicode code point.
- Find Greek letters.
- Open variants without the finger covering the popup.
- Save and retrieve a favorite.
- Find a skin-tone emoji variant.
- Find and insert a kaomoji.
- Preview and insert a sticker/GIF where supported.
- Recover from no search results.
- Return to typing without losing the host cursor.

Observe whether users succeed without coaching. Record completion, time, wrong selections, abandoned tasks and requests for help. Do not interpret a small qualitative study as statistical proof.

### 82.4 Quantitative release goals

Set and measure product-specific targets after baseline tests. At minimum track:

- Median time to find common items.
- Search success and no-result rate.
- Wrong-character insertion rate.
- Variant popup selection accuracy.
- First-use tour completion/skip/resume.
- Successful return to keyboard after insertion.
- Media insertion success by host capability.
- Accessibility task completion.
- Crash, ANR and rendering-failure rates.

Only collect aggregate, privacy-respecting telemetry with appropriate disclosure/consent. Never log host text or the exact characters users type by default.

## 83. Revision 6 acceptance checklist — no visual polish without usability proof

Revision 6 is complete only when:

- [ ] Both libraries use one coherent shared shell and retain their separate content models.
- [ ] Each existing keyboard button opens the correct library directly.
- [ ] The two library tabs can switch without losing state.
- [ ] The outer panel/host composer remains stable within platform constraints.
- [ ] Header, search, quick access, category controls and content have deliberate hierarchy.
- [ ] The default view is compact without violating touch/readability requirements.
- [ ] Search is visible, scoped, fast and recoverable.
- [ ] Character grids avoid heavy per-cell cards and preserve glyph alignment.
- [ ] Visual media uses appropriate previews and not a forced character-grid layout.
- [ ] Long-press popups are finger-occlusion-safe and have accessible alternatives.
- [ ] Tap insertion behavior is predictable and does not auto-send.
- [ ] Multi-character tray is contextual and hidden when unused.
- [ ] Emoji variations are based on valid official sequences.
- [ ] Skin tone preferences and per-emoji overrides work as specified.
- [ ] Sticker/GIF previews, provider errors and unsupported host insertions are handled honestly.
- [ ] Both libraries have independent first-use onboarding and replay.
- [ ] Empty, loading, offline, permission and error states are designed.
- [ ] Typography scales and remains legible.
- [ ] Contrast and focus visibility pass tests.
- [ ] Touch targets meet platform guidance or have documented accessible alternatives.
- [ ] TalkBack and VoiceOver interaction paths are tested where supported.
- [ ] Switch/voice/hardware navigation has a usable path.
- [ ] RTL layout does not corrupt glyph/content direction.
- [ ] Reduced Motion and data saver are honored.
- [ ] Light/Dark modes use designed semantic tokens.
- [ ] Privacy/permission prompts occur only when needed.
- [ ] Responsive screenshots pass for standard, narrow, large, landscape and tablet layouts where supported.
- [ ] No layout jump occurs when content loads or categories change.
- [ ] All prior Revision 1–5 functional and data-coverage requirements remain intact.

## 84. Mandatory Revision 6 deliverables

Create or update these artifacts (reuse existing authoritative documents if they already exist):

- `dual_library_design_system.md` — tokens, typography, iconography, surfaces, spacing, component rules.
- `dual_library_wireflows.md` — entry, search, browse, category, detail, variant, insertion, media and back flows.
- `dual_library_ui_state_matrix.md` — loading, empty, error, offline, permission and insertion states.
- `dual_library_accessibility_spec.md` — screen readers, touch, motor, cognitive, low-vision, RTL and motion requirements.
- `dual_library_visual_qa_checklist.md` — screenshot and visual-critique gates.
- `visuals_expressions_onboarding_flow.md` — dedicated first-use education for the Emoji/Visuals entry point.
- `dual_library_usability_test_plan.md` — tasks, participant profiles, metrics and release gates.
- Updated `KEYBOARD_OS_MASTER_FEATURE_CHECKLIST.md` and `PROJECT_REQUIREMENTS_REGISTER.md`.

Do not create duplicate documents if an equivalent project artifact exists; extend the authoritative existing document.

## 85. Apple HIG and accessibility research references

The following references were consulted on 2026-12-17. Use their current versions at implementation time; platform guidelines evolve.

### Apple Human Interface Guidelines

- HIG overview and design foundations: https://developer.apple.com/design/human-interface-guidelines/
- Design principles — clarity, consistency, feedback, flexibility and craft: https://developer.apple.com/design/human-interface-guidelines/design-principles
- Layout — hierarchy, alignment, grouping, progressive disclosure, adaptation and safe areas: https://developer.apple.com/design/human-interface-guidelines/layout
- Search fields — placeholder, suggestions, immediate search, filters and result simplification: https://developer.apple.com/design/human-interface-guidelines/search-fields
- Searching — primary search access, query scope, suggestions and relevant content: https://developer.apple.com/design/human-interface-guidelines/searching
- Accessibility — reduced motion and inclusive interaction: https://developer.apple.com/design/human-interface-guidelines/accessibility
- Typography — legibility, hierarchy, dynamic sizing and scalable icons: https://developer.apple.com/design/human-interface-guidelines/typography
- Motion — purposeful, brief, gesture-consistent motion and reduced-motion alternatives: https://developer.apple.com/design/human-interface-guidelines/motion
- Context menus — relevant actions, contextual placement and avoiding excessive submenu depth: https://developer.apple.com/design/human-interface-guidelines/context-menus
- Menus — grouping, action ordering and clear state labels: https://developer.apple.com/design/human-interface-guidelines/menus
- Dark Mode — semantic dark appearance and system preference: https://developer.apple.com/design/human-interface-guidelines/dark-mode
- Right-to-left — mirrored interface layout while preserving script/content semantics: https://developer.apple.com/design/human-interface-guidelines/right-to-left
- Icons and SF Symbols — system icon semantics and platform-specific licensing: https://developer.apple.com/design/human-interface-guidelines/icons and https://developer.apple.com/design/human-interface-guidelines/sf-symbols
- Custom keyboard interface configuration: https://developer.apple.com/documentation/uikit/configuring-a-custom-keyboard-interface
- Creating a custom keyboard: https://developer.apple.com/documentation/uikit/creating-a-custom-keyboard

### Android and WCAG references

- Android accessibility — contrast, descriptions, touch targets and testing: https://developer.android.com/guide/topics/ui/accessibility/apps
- Android input method — IME view, lifecycle, text insertion, composing text and subtypes: https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- WCAG 2.2 overview: https://www.w3.org/TR/WCAG22/
- WCAG 2.2 target size minimum: https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum
- WCAG 2.2 focus appearance: https://www.w3.org/WAI/WCAG22/Understanding/focus-appearance

### Interpretation and limitations

Apple HIG provides design principles and platform-specific recommendations, not universal pixel values for an Android keyboard panel. Apply principles across Keyboard OS; use exact platform guidance for touch targets, safe areas, text scaling, system APIs and extension restrictions. WCAG is used as an additional measurable accessibility baseline, not as a substitute for native assistive-technology testing. Always verify current API behavior and policy at implementation time.

## 86. Revision 6 change history

- **Revision 6 (2026-12-17):** Adds an extensive end-to-end UI/UX, visual design, interaction design, search, insertion, state management, onboarding, motion, responsive layout and accessibility standard for both primary libraries. Adds shared-shell hierarchy, distinct content models, semantic design tokens, warm Keyboard OS visual direction, typography/iconography, stable geometry, adaptive grids, detailed Characters & Symbols and Visuals & Expressions layouts, search ranking and recovery, finger-safe contextual variants, emoji/sticker/GIF behaviors, insertion contract, comprehensive accessibility criteria, reduced-motion rules, RTL behavior, error/empty/loading states, privacy and settings, platform-specific HIG/IME interpretation, component inventory, screenshot verification, usability research and acceptance criteria. Preserves every requirement in Revisions 1–5.

**END OF REVISION 6 ADDENDUM — ALL EARLIER SPECIFICATIONS REMAIN IN FORCE.**
