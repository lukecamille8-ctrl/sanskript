# ADR-0005 — Typed values and deterministic extended calculator

**Status:** Accepted · **Date:** 2026-12-15 · **Related:** CR-0006, TL01, MF01, AL08

## Context

The owner requested a complete offline calculator that includes matrices, vectors, numerical calculus and solvers, statistics, financial functions, dimensional conversions, percentage change, and user-configurable display precision. CR-0005 implemented the bimanual keypad and core scientific functions, while recording these capabilities as deferred follow-up work. The current contract needs a durable value model and UX for the expanded surface.

## Decision

1. Keep calculation local and deterministic. No network or LLM is involved in arithmetic.
2. Represent values as scalar/complex number, vector, or rectangular matrix. Preserve expression/result round-tripping. Use elementwise addition/subtraction on matching shapes, scalar broadcasting for multiply/divide, a 3D cross product for vector `×`, and explicit `dot()` for dot products.
3. Use bounded numerical methods for derivative, integration, root finding, polynomial roots, and linear solving. Surface non-convergence and invalid inputs as explicit calculator errors with source caret positions when available.
4. Interpret finance rates as percent per period, expose that beside the functions, and keep `convert()` limited to dimensional units. Currency rates continue through TL02/TL03.
5. Store precision and display rounding in the calculator session state. Keep internal arithmetic at 34 significant digits; clear all calculator state when the panel closes.
6. Add Calc, Mat, Fin, Units, and Set pages to the existing function drawer. Keep the tab strip horizontally scrollable and its page content independent from the bimanual keypad.

## Consequences

- Values that are not scalar cannot be used by scalar-only functions and return a typed argument error.
- Numerical methods are approximations with explicit tolerances and iteration bounds; this surface is not a symbolic algebra system.
- Long drawer labels need measured shrink-to-fit; tabs must not overlap at narrow widths.
- TL01/MF01/AL08 remain `in_progress` until engine, reducer, geometry, automated checks, and on-device app review all pass.

## Alternatives considered

- Keep the advanced list in a later release: rejected because the owner explicitly requested it and the registry forbids silently dropping listed functionality.
- Use a cloud math service: rejected because local deterministic evaluation is fast, works offline, and preserves the project's privacy contract.
- Make `×` a dot product for vectors: rejected because the owner specified paired `×/÷` operator keys and the standard 3D cross product keeps a vector result; `dot()` remains explicit.

## Rollback

Revert CR-0006 and this ADR together if the typed parser causes regressions. CR-0005 keypad and scalar engine behavior remain the compatibility baseline.
