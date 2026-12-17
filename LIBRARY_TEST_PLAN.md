# LIBRARY_TEST_PLAN.md — Characters & Symbols + Visuals & Expressions

Status: current for CR-0011 / ADR-0010 slice 1. Registry rows: SY01, SY02, SY04–SY07, L04 (docs/02).
Executed checks are recorded in `PROGRESS.md` with dates; anything not executed is marked NOT YET RUN.

## A. Data completeness (offline, JVM)

| # | Test | Level | Status |
| --- | --- | --- | --- |
| A1 | Generator reconciliation: safe + advanced + excluded == assigned (312,389 for UCD 18.0.0); payload round-trip `char(cp)`; zero duplicate ids; `integrity_check` = ok | Build step | PASS (generator aborts on failure; run logged in PROGRESS.md) |
| A2 | Every assigned code point is shipped or counted in manifest `exclusions` with a reason | Manifest audit | PASS (PUA Co, surrogates, noncharacters counted) |
| A3 | FTS probe queries return expected rows (`em dash`, `infinity`, `arrow`) | Build step | PASS (probe output in generator run) |
| A4 | Emoji counts match emoji-test.txt; every shipped emoji has CLDR name or documented fallback; groups/subgroups complete | Manifest audit | PASS (`emoji_coverage_manifest.json`) |
| A5 | Asset opens read-only on device; version marker mismatch forces re-extract | Instrumented | NOT YET RUN (needs device, H-13) |
| A6 | Known gap: emoji-variation-sequences.txt absent at Emoji 18.0 (404) — presentation selectors not importable | Documented gap | Recorded |

## B. Insertion (behavior)

| # | Test | Level | Status |
| --- | --- | --- | --- |
| B1 | Tap inserts exact payload at cursor; multi-code-point sequences (ZWJ, skin tone) insert unbroken | Unit (LibraryController) + Instrumented | Unit covered; instrumented NOT YET RUN |
| B2 | Insert records recents (FIFO 50, dedupe) and only after successful commit | Unit | see B-tests in `:symbols` / `:keyboard-view` |
| B3 | Insert never auto-sends, never replaces user text, panel stays open per spec §6.2 | Instrumented | NOT YET RUN |
| B4 | Detail sheet: Insert / Copy / Favorite actions; copy puts exact payload on clipboard | Unit + Instrumented | Unit covered; clipboard instrumented NOT YET RUN |
| B5 | Bmp/ astral payloads survive IME commit (surrogate-pair safety) | Unit (payload == `String(intArray, 0, len)`) | covered by A1 round-trip + B1 |

## C. Search (offline)

| # | Test | Level | Status |
| --- | --- | --- | --- |
| C1 | Name search (`infinity`, `em dash`), alias search, keyword search (CLDR annotations) return relevant rows | Unit (FtsQueryBuilder) + fixture DB | Unit covered |
| C2 | Code-point query `U+221E`, `221E` finds the exact character | Unit | covered |
| C3 | Pasted glyph as query resolves to its own record | Unit | covered |
| C4 | No cross-library mixing: Characters query never returns emoji and vice versa | Unit | covered (scoped queries) |
| C5 | Empty query restores browse state; debounce (150 ms) collapses bursts; stale generations rejected | Unit | covered (generation tagging) |
| C6 | CJK ideographs reachable via script/block browse and code-point query despite empty FTS rows | Fixture DB test | planned with fixture |

## D. Accessibility (spec §50–§52)

| # | Test | Level | Status |
| --- | --- | --- | --- |
| D1 | Every grid cell has contentDescription (name + code point); tabs/chips/actions have labels; TalkBack order header → chips → grid → keys | Instrumented (TalkBack service) | NOT YET RUN (H-13) |
| D2 | Grid cells ≥44 dp touch target; 48 dp for non-letter controls | Layout unit + lint | Layout constants unit-covered; lint run at stage gate |
| D3 | Long-press label bubble announces instead of only showing text | Instrumented | NOT YET RUN |
| D4 | Reduce-motion: no decorative animation in panel; panel open/close respects animator scale | Code audit + instrumented | Code audit done; instrumented NOT YET RUN |
| D5 | High contrast + font scale 1.3: header/chips/detail legible | Emulator matrix (API 26/31/34/latest, phone/tablet/landscape/RTL) | NOT YET RUN |

## E. Provider/media tests (later slices)

- Stickers/GIF providers (SY08/SY11) are blocked on H-8 (terms + API approval). When unblocked,
  add: remote-query-only-after-user-action test, NetworkGate routing test, cache eviction test,
  attribution-visible test. Nothing here pretends a provider is wired.

## F. Regression discipline

Every bug found in the panel adds a unit test reproducing it before the fix lands (per AGENTS §3.3).
Test files live beside their module's existing style (`keyboard-view/src/test/…/calculator/` is the
template; `:symbols` uses plain JVM JUnit).
