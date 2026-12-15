# ADR-0004 — Bimanual calculator architecture and geometry

**Status:** Accepted (2026-12-15) · **Change request:** CR-0005 · **Registry rows:** TL01, MF01, AL08 · **Spec:** docs/18 §12.0, docs/23 §9

## Context

The owner's calculator brief is explicitly **bimanual**: a shared center numpad "equidistant from both thumbs", complementary operator pairs split left/right (`(` left / `)` right; add-family left / multiply-family right), a dedicated right-hand action zone (⌫ C ↵ =), and layered secondary access behind a left-thumb ⇧ plus an fn drawer. The prior single-file `ScientificCalculator.kt` (6-column grid, no reducer, no geometry tests) could not express these invariants and was superseded.

The 8-column CR-0005 grid (`[2 flank | 3 numpad | 3 right]`) has a geometric tension: in a uniform 8-column grid the 3-wide numpad block is always off-axis by half a key, violating the owner's "equidistant" contract.

## Decision

1. **Module split per docs/03.** The deterministic engine (`CalculatorEngine`: recursive-descent parser, `BigDecimal` 34-digit `MathContext`, complex-capable `(re, im)` values, error codes with caret positions, display forms) lives in **`:engine-math`** — pure Kotlin, golden-tested, no Android imports. The **UI reducer** (`CalculatorState`: key/drawer → new state + effects, memory, history, S⇔D, awaiting-new-number semantics) and **pure geometry** (`CalculatorLayout.kt`: key rects, hit tests, chip/drawer rects) live in **`:keyboard-view`** as testable Kotlin, separate from the view's drawing. The view (`KeyboardView`) only draws rects and dispatches touches through `calculatorHitTarget()`.

2. **Exact numpad centering via asymmetric column widths.** The two left-flank columns are `1.5 × w + g/2` wide while the six numpad/right-zone columns stay `w`; both flank zones become exactly `3w + 3g` deep, so the 3-wide numpad sits on the content axis with identical margins (`CalculatorLayoutTest` asserts equality to 0.01px at 320–1280dp). The wider left flank doubles as a bigger target for the mode keys (⇧, fn, ±), matching the "layered secondary access" ergonomics. Key placement is unchanged from CR-0005's 8×4 contract.

3. **Hit testing covers the whole grid.** `keyAt()` takes exact rect hits first, then a nearest-center pass with radius `g/√2` so every point of the gap lattice resolves (no dead zones — sampled exhaustively in tests).

4. **⇧ is a one-shot layer** (Casio convention): latching swaps the flank to x²/1/x, x³/ʸ√x, ∛/|x| and reverts after the next non-toggle key. The fn drawer carries everything else (7 pages: Trig, Math, Stats, Memory, Prog, Frac, History) so high-frequency keys stay uncluttered.

5. **Result semantics.** `=` evaluates into `ans` + history and sets `awaitingNewNumber`; a new digit replaces the displayed result, an operator continues from it (`ans×`); `↵` inserts the formatted result into the field (`CalcEffect.InsertAndClose`) and closes the panel. Displayed values are always re-parseable: base-N results carry their literal prefix (`0xFF`), fraction forms round-trip through the grammar.

6. **Deferred scope stays tracked.** Matrices, vectors, calculus/sum/product, solvers, finance functions, and unit conversion are **not** implemented in this change; CR-0005 records them as follow-up work — no silent drops (registry rule §2).

## Consequences

- Geometry, reducer, and engine are each independently unit-tested (`CalculatorLayoutTest` 16 tests, `CalculatorStateTest` 31 tests, `CalculatorEngineTest` 37 goldens); bimanual invariants are enforced by tests, not by eyeballing.
- Word-key legends shrink to fit their keys (`calculatorKeyTextSp` measures and steps down), so narrow numpad-width keys never collide with neighbours.
- After `=`, the result renders once (big line); the small expression line is suppressed because the expression *is* the result.
- State is session RAM only — no persistence, no logging (privacy posture §2 unchanged).
- The full device matrix (API 26/31/34/latest, tablet, landscape, RTL, font scale 1.3, TalkBack) remains under H-13; this change is verified on one physical phone.

## Verification

`:engine-math:test`, `:keyboard-view:testDebugUnitTest` (47 calculator tests), `:keyboard-view:lint` (0 errors), `:app:assembleDebug`, and on-device checks on Android 9TRK854H9HRCT4R4: panel opens from the toolbar, `2+2=4`, `5 x² = 25` through the ⇧ layer, `^27` error with caret, ↵ inserts the result and closes, fn drawer pages render (screenshots `autopilot_logs/calc_v2_*.png`).
