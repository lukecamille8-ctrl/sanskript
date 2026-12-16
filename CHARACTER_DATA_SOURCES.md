# CHARACTER_DATA_SOURCES.md — Characters & Symbols data provenance

Status: current for CR-0011 / ADR-0010 slice 1. Owner: `tools/unicode_import/`.
Machine-readable twin: `tools/unicode_import/sources.lock.json` (same hashes; `fetch_sources.py --check` re-verifies both URL hash and cached bytes).

## Pinned versions

| Component | Version |
| --- | --- |
| Unicode Character Database (UCD) | 18.0.0 |
| Unicode Emoji (UTS #51 data files) | 18.0 |
| CLDR (common annotations, English) | 49 |
| Retrieval date | 2026-12-16 |

Regeneration is pinned: bumping a version is a change request (docs/22), never a silent re-fetch.

## Exact sources and SHA-256 checksums

| Path under `tools/unicode_import/cache/` | SHA-256 | Bytes |
| --- | --- | --- |
| `cldr-49/cldr-common-49.zip` | `78403d8d6fb1fed6e208bf9001bf5be00bb5abfd9f8110dae062bf49309d6a89` | 37,372,589 |
| `cldr-49/common/annotations/en.xml` | `14d0e9bb5003c085250df4ac7bd7ba1e26d92e74174d7a3a2f42dc16e07fb155` | 296,588 |
| `cldr-49/common/annotationsDerived/en.xml` | `45ad38fe25451712e06e53d8d416a2fadac60526be466788939f58e2711c5a44` | 550,107 |
| `emoji-18.0/emoji-sequences.txt` | `1823dce71f3dd9cb0ad1976797baee4ffbdc1909756f43af8ce4c57f732843a4` | 197,000 |
| `emoji-18.0/emoji-test.txt` | `8f3735cda1f92a779d78af67cf86066bb1f07143dc22f2ac29394d9bc57ab21a` | 671,655 |
| `emoji-18.0/emoji-zwj-sequences.txt` | `f61b5213bdf85a57741a9f903cb38d0f39a3d13be6ff4aca3b39857e859a9191` | 277,215 |
| `ucd-18.0.0/Blocks.txt` | `a58f8d322f3c5e254f9f97b1cbf76a454a7e02de6ac35619a5e4f27aaabfd553` | 11,906 |
| `ucd-18.0.0/DerivedAge.txt` | `58b04334e3a31f9612694bbc3f6bff4a302b7d424565bca9c47e30aa74f8dbac` | 142,568 |
| `ucd-18.0.0/EastAsianWidth.txt` | `a0cf29eacd00cfcaec4381c6b7c281685f18dbb4e7ff82b4076ccb342ca839aa` | 204,705 |
| `ucd-18.0.0/NameAliases.txt` | `3d5cf5e468901b080cd99adf2230061b748083705fe633db43ac8b73ec7a13da` | 16,714 |
| `ucd-18.0.0/Scripts.txt` | `0071fd81b6aeae25f6e8bce8efec3066a6476a91b49bdb2f52dc76e817862a6a` | 196,089 |
| `ucd-18.0.0/UnicodeData.txt` | `0736451de439ae7baf1425136617da495e09ee5afbe6e394374db7009ea08950` | 2,243,593 |
| `ucd-18.0.0/emoji-data.txt` | `80d00f8e616a0ef27fd6b8de3b758c06383b5d917e2977709578e68baf733bf1` | 108,719 |

Notes:
- `cldr-49/cldr-common-49.zip` is the upstream artifact; the two `en.xml` entries are verified extracts from that same zip (`url` uses `zip!member` notation) and have their own recorded hashes.
- `emoji-variation-sequences.txt` is **not** pinned: at Unicode Emoji 18.0 the 18.0.0 URL does not serve this file (HTTP 404, recorded 2026-12-16). Presentation-selector handling is a documented gap (see `unicode_coverage_manifest.json` → `known_gaps`), not silent data loss.

## Pipeline

1. `python tools/unicode_import/fetch_sources.py` — downloads all 13 artifacts, verifies SHA-256 against `sources.lock.json`, refuses to proceed on any mismatch.
2. `python tools/unicode_import/generate_library.py` — parses the verified files and emits:
   - `symbols/src/main/assets/library/characters.db` (read-only SQLite, FTS4),
   - `tools/unicode_import/unicode_coverage_manifest.json`,
   - `tools/unicode_import/emoji_coverage_manifest.json`,
   - `symbols/src/main/assets/library/version.json`.
3. Reconciliation is built into step 2: payload round-trip through `char()`, duplicate-ID check, `PRAGMA integrity_check`, and manifest totals that must sum to the source assigned count. Any failure aborts with a non-zero exit.

## License notices

- UCD files, Unicode emoji data files, and CLDR data files are distributed under the [Unicode License Agreement — Data Files and Software (2022)](https://www.unicode.org/license.txt). Permitted: use, reproduction, modification and redistribution inside software, with the copyright notice retained in `docs/LICENSES.md`. No GPL/AGPL content is involved; these files are not copyleft.
- Generated `characters.db` is a derivative work of the above data files and inherits the same license; it is recorded in `docs/LICENSES.md` and the SBOM.
- No third-party (non-Unicode) datasets, fonts, or scraped tables are used in the Characters & Symbols library. No scraping was performed; every byte ships from the pinned unicode.org artifacts above.

## Integrity commitments

- No character is silently dropped: every assigned code point is either shipped (`safe` or `advanced` class) or listed with a counted reason in `unicode_coverage_manifest.json` → `exclusions`.
- Private-use code points (Co) are excluded entirely (no bundled font mapping exists to draw them; shipping raw U+XXXX chips for 137k unrenderable points would violate the honest-glyph rule, master spec §9.4). The count is recorded in the manifest.
- If `fetch_sources.py --check` reports any hash mismatch, the dataset must not be used to regenerate the library; fix the source or the lock before proceeding. (Runtime, the app pins only the generated `version.json` marker; build-time asset hashing is a planned CI check, not yet implemented.)
