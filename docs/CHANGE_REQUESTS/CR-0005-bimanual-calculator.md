# CR-0005 — Bimanual scientific calculator (keypad panel + engine upgrade)

**Type:** MODIFY + ADD · **Status:** Implemented (host + unit tests); device verification on the connected phone recorded below; full device/accessibility matrix pending H-13 · **Date:** 2026-12-15
**Owner request:** Rebuild the calculator panel around a bimanual (two-hand) alternating flow — shared center numpad, mirrored left/right operator keys, dedicated right-hand action zone, layered secondary access (⇧ + fn drawer) — and extend the calculator to the full scientific feature set (trig/hyperbolic/reciprocal trig, logs, constants, combinatorics/number theory, fractions & S⇔D, memory registers, history tape, complex numbers, base-N/programmer mode, statistics; explicitly error states).

## Five-line implementation plan
1. Read the doc pack (AGENTS, PROGRESS, registry, docs 03/05/18/23/25, APPLE_HIG_MASTER_GUIDE) and the existing CR-0004 calculator panel/engine.
2. Update contract docs (18 §12 keypad panel, 23 §9 grammar, 02 registry, 25 error mapping) before code.
3. Move and extend the deterministic engine into `:engine-math` (pure Kotlin, no Android deps) with golden tests.
4. Rebuild the panel as a pure-Kotlin state reducer + bimanual layout model in `:keyboard-view`, wired into `KeyboardView` draw/touch.
5. Run engine/view unit tests, assemble, install on the connected device, verify and record honest limits.

## Summary / why
The current panel is a dense 6×6 grid (trig row, paren row, digits+operators mixed) that does not follow any hand-flow model, and the engine covers only real-valued scalar math. The owner specified a bimanual layout: digits in a shared center 3×3 numpad equidistant from both thumbs; complementary operators mirrored across the left/right thumbs; ⌫/C/↵/= grouped in a right-hand action zone; ⇧ (one-shot) and an fn drawer for secondary functions. The engine upgrade adds the missing scientific surface (hyperbolic + reciprocal trig, multi-argument functions, constants, combinatorics, modular/bitwise integer ops, statistics over lists, complex arithmetic, fractions/S⇔D, programmer radix display) while keeping arithmetic on `BigDecimal` (34-digit MathContext) per docs/23 §9. Deterministic, offline, never LLM arithmetic.

## Layout contract (panel keypad, 8 columns × 4 rows; display block above)

```
        L1  L2 | N1  N2  N3 | R1  R2  R3
Row 1:  (   ±  | 7   8   9  | )   ⌫   C
Row 2:  −   ^  | 4   5   6  | ×   ans ↵
Row 3:  +   √  | 1   2   3  | ÷   %   =
Row 4:  ⇧   fn | 0   00  .  | S⇔D rand =(spans rows 3–4)
```

- **Shared center numpad (N1–N3):** `7 8 9 / 4 5 6 / 1 2 3` with `0 · 00 · .` below; the 3-column block is centered on the content axis so both thumbs reach it equally.
- **Mirrored flanks:** row 1 pairs `(` (left) with `)` (right); row 2 pairs additive `−` (left) with multiplicative `×` (right); row 3 pairs `+` (left) with `÷` (right). Left-flank secondary column holds `± ^ √`.
- **Right-hand action zone (R1–R3):** `⌫` `C` (row 1), `ans` `↵` (row 2; ↵ = insert result into the field and close), `%` `=` (row 3; `=` is a tall accent key spanning rows 3–4), plus `S⇔D` and `rand` at row 4.
- **⇧ (one-shot, left thumb):** swaps the left flank to secondary operators while latched: `x² 1/x / x³ ʸ√x / ∛ abs` (row 4 keeps `⇧ fn`). Latch clears after the next key (Casio-style), so primary operators are never more than one tap away.
- **fn drawer (left thumb):** replaces the keypad area with paged secondary functions; the display block stays visible. Pages: **Trig** (sin/cos/tan, inverses, reciprocal sec/csc/cot + inverses, hyperbolic + inverses), **Math** (ln/log/exp/10^, constants π e τ φ γ NA, ! nPr nCr mod gcd lcm, rand/round/floor/ceil/trunc, comma), **Stats** (sum/mean/median/mode/stdev/stdevp/var/varp/count/min/max over comma lists, complex helpers abs/conj/re/im/arg, not), **Memory** (MC/MR/M+/M− with live M and ans readouts), **Prog** (DEC/HEX/BIN/OCT display radix, AND/OR/XOR/NOT/«/», 0x/0b/0o and A–F hex literals), **Frac** (S⇔D, a/b, mixed separator, direct decimal/improper/mixed display forms), **History** (scrollable tape; tap inserts the entry's result, long-press restores its expression).
- **Display block:** close ✕, DEG/RAD chip (trig angle mode), M chip (visible when memory ≠ empty, tap → Memory page), radix chip (visible when radix ≠ DEC, tap → Prog page); expression line right-aligned with live evaluation; error renders "Can't evaluate" in danger color plus a `^` caret under the offending character when the parser reports a position (docs/25 `AMBIGUOUS_INPUT`).

## Registry IDs affected
- **TL01** (calculator, inline chip), **MF01** (scientific mode), **AL08** (deterministic grammar + golden tests) — upgraded.
- **K21** (per-app calculator profile `+ −`) — not touched; separate feature.
- **TL02/TL03** (units/currency conversions) — remain their own registry rows; the unit-conversion capability of the owner's calculator brief is tracked there, not silently dropped here.
- Not in this slice (explicit, tracked as remaining work under TL01/MF01): matrices/vectors, calculus (d/dx, ∫, Σ, ∏ over expressions), equation/polynomial solvers, financial functions (interest/PV/FV/EMI/NPV/IRR), physical-unit conversions, graphing (MF02). The engine's function/table structure leaves room for these; none are claimed as working.

## Docs to update
`docs/02_FEATURE_REGISTRY.md` (TL01/MF01/AL08 status + notes), `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` (§12 Calculator keypad panel contract), `docs/23_ALGORITHMS.md` (§9 grammar extension), `docs/09_DECISIONS_AND_ERRATA.md` (errata: √ of a negative real now returns an imaginary result), `docs/25_ERROR_TAXONOMY.md` (calculator error → engine code/caret mapping), `PROGRESS.md`, `docs/CHANGELOG.md`, `PROJECT_DOCUMENTATION_INDEX.md`; add ADR-0004.

## Modules/files touched
- `:engine-math` (new source): `CalculatorEngine` — complex-capable deterministic evaluator, display formatting (fractions, radix, precision), seeded randomness; pure Kotlin/JVM, JUnit tests.
- `:keyboard-view`: `CalculatorState` (reducer), `CalculatorLayout` (bimanual geometry), `KeyboardView` panel draw/touch rewiring; old `calculator/ScientificCalculator.kt` removed (moved to `:engine-math`); `build.gradle.kts` gains `implementation(project(":engine-math"))`.
- `:app`/`:ime`: none (existing `openCalculator()` toolbar route reused).

## Feature flag / default
No flag; the calculator panel replaces the rows while open (existing behavior). No network, no new permissions.

## Data, migration, privacy, permissions
No user text is stored beyond the in-session expression/ans/memory/history held in the view state; history and memory reset when the panel closes (session-scoped, matching "typing always works / nothing stored" posture). No keystroke/clipboard/prompt logging. `docs/PRIVACY_DATA_MAP.md` unchanged (no new data flows; calculator state is ephemeral RAM in the IME process).

## Conflicts with the current pack
- docs/23 §9 described a real-only scalar grammar; this CR extends it (multi-arg functions, infix `mod`/bitwise words, mixed-number literals, 0x/0b/0o literals, complex results) — doc updated before code.
- The prior 6×6 panel geometry in `KeyboardView` is replaced by the bimanual contract above; no pack doc described the old grid, so no other doc conflicts.
- √/ln/log domain errors: negative √ now yields a complex result (Casio-class behavior) instead of a domain error; recorded as errata D-note in docs/09. ln/log of non-positive reals still error.

## Acceptance criteria
- Keypad geometry: the numpad block is centered on the content axis; `(` sits symmetric to `)` on row 1, `−` to `×` on row 2, `+` to `÷` on row 3; ⌫/C/↵/= all lie strictly in the right-hand zone; `=` spans rows 3–4; all key rects fit the stack with no overlap at 320–1280dp widths and both orientations (layout unit tests).
- ⇧ is one-shot: tapping ⇧ shows the secondary flank; the next key applies and reverts; ⇧ twice returns to primary (state test).
- Engine golden tests: ≥80 expressions covering precedence, context %, all functions, constants, combinatorics, bitwise, statistics, complex arithmetic, fractions/radix formatting, mixed numbers, error cases with caret positions — all exact.
- `= ` sets `ans`; `ans` token evaluates; `↵` inserts the evaluated result into the field and closes; M+/M−/MR/MC round-trip; history records each `=` and tap-inserts its result (state tests).
- Privacy: no new data flows; everything offline; `NetworkGate` untouched.
- Device: calculator opens from the toolbar, evaluates `2+2=4`, bimanual layout renders on the connected phone (screenshot); broader matrix remains H-13.

## Verification record (filled during the change)
- `:engine-math:test` — PASS (37 golden tests, `CalculatorEngineTest`)
- `:keyboard-view:testDebugUnitTest` — PASS (47 new: `CalculatorStateTest` 31, `CalculatorLayoutTest` 16; full existing suite green)
- `:keyboard-view:lint` — PASS (0 errors; 1 pre-existing `ViewConstructor` warning, N/A for a programmatic IME view). `ktlintCheck`/`detekt` are not configured in this repo (same as CR-0004).
- `:app:assembleDebug` — PASS
- Device 9TRK854H9HRCT4R4 (Android, 720×1640 @320dpi), screenshots in `autopilot_logs/calc_v2_*.png`:
  - Panel opens from the toolbar `calculate` icon; bimanual 8×4 layout renders: centered numpad, mirrored pairs, right action zone, tall coral `=`, wide left flank.
  - `2 + 2 =` → `4` (single big result line). `↵` inserted `4` into the focused note ("70" → "704") and closed the panel.
  - `⇧` one-shot layer renders x²/1/x, x³/ˣ√x, ∛/|x| and unlatches after one key; `5 ⇧ x² =` → `25`.
  - Error path: `^27 =` → "Can't evaluate" with red caret under the dangling `^` (docs/25).
  - fn drawer: 7 page tabs, Math page grid (ln log eˣ 10ˣ √ ∛ / π e τ φ γ i / ! nPr nCr mod gcd lcm / rand round floor ceil trunc ,) renders; fn closes it.
  - Bugs found and fixed during device verification: keypad floor 210dp blanked the whole panel on 247dp stacks (→160dp); S⇔D/rand legends collided (→ shrink-to-fit); post-`=` result drew twice (→ single line); FRAC `a/b` token inserted `÷` instead of `/`; `=` ignored radix/display form; digit-after-`=` appended instead of replacing.
- Not verified on device: history tape gestures (scroll/long-press), Memory registers UI, Prog page base-N rendering, Frac S⇔D cycle, TalkBack, tablet/landscape/RTL — remain H-13.
