# CR-0006 — Calculator deferred scope: matrices/vectors, calculus & solvers, finance, units, precision

**Type:** MODIFY + ADD · **Status:** In progress · **Date:** 2026-12-15
**Owner request:** Build the remaining calculator brief from the session: **matrices, vectors, calculus (d/dx, ∫, Σ, ∏), equation/polynomial/linear-system solvers, regression/statistics, financial math, dimensional unit conversion, expanded error/precision handling, combinatorics, and constants**. Existing complex numbers, base-N, scientific functions, memory, fractions, and core arithmetic are preserved; percentage change is also included.

## Five-line implementation plan
1. Read the doc pack (AGENTS, PROGRESS, docs 01/02/03/18/23/25/22, APPLE_HIG_MASTER_GUIDE) and the CR-0005 engine/reducer/geometry/view code — done before this file was written.
2. Update contract docs first (18 §12.0 drawer pages + tab strip, 23 §9 grammar, 02 registry notes, 09 decision note, 25 error note) — this CR is the change request step.
3. Extend `:engine-math`: value model (scalar/vector/matrix), matrix & vector grammar + ops, lazy-expression functions (deriv/int/Σ/∏/solve), roots/linsolve/linreg, finance, `convert()` unit registry, `pchg`.
4. Extend `:keyboard-view`: reducer (ans as a value, precision/rounding state), five new fn-drawer pages (Calc, Mat, Fin, Units, Set), horizontally scrollable tab strip, shrink-to-fit drawer legends.
5. Run engine/view unit tests + lint + assemble, `tools/verify_pack.py`, install on an emulator/device if one is available, record honest limits.

## Summary / why
CR-0005 built the bimanual panel and the first half of the feature list; ADR-0004 §6 recorded matrices, vectors, calculus, solvers, finance and unit conversion as deferred follow-up "no silent drops". This CR discharges that debt — the owner's brief lists them as required capabilities, and the registry rule (AGENTS §2) forbids leaving them untracked-and-unbuilt.

## Design decisions (contract for the code)

### 1. Value model (docs/23 §9 extension)
The engine's single value type `(re, im)` cannot express a matrix or a vector, so `evaluate` now returns a **`Val`**: `Num(CNum)` · `Vec(items)` · `Mat(rows)`. Operators dispatch per type:

| Operator | Num | Vec | Mat |
|---|---|---|---|
| `+ −` | scalar | element-wise (equal length) | element-wise (equal shape) |
| `×` | scalar | 3-vector → **cross product**; other lengths → `ARGUMENT` (use `dot(a,b)`) | matrix product; `Mat×Vec` / `Vec×Mat` per linear-algebra convention |
| `÷` | scalar | ÷ scalar (element-wise) | ÷ scalar |
| `^ ! % i` | as today | `ARGUMENT` (use `inv(m)` for inverse) | `ARGUMENT` |

Literals: `[1, 2, 3]` = vector, `[1, 2; 3, 4]` = matrix (`;` separates rows). No nesting (elements are scalar expressions). Formatting renders `[a, b, c]` / `[a, b; c, d]`, so results stay re-parseable (CR-0005 round-trip rule). All existing scalar goldens must pass unchanged.

### 2. Lazy-expression functions (free variable `x`)
`deriv`, `int`, `Σ`, `∏`, `solve` take the first argument as **expression text** (captured by balanced-delimiter scan, never evaluated eagerly), then evaluate it with `x` bound per sample point. Errors inside a sub-expression are re-thrown with the caret offset back into the full expression so the display's `^` stays correct.

### 3. New function surface (all deterministic, offline)
- **Calculus:** `deriv(expr, a)` central difference (h = 1e-5·max(1,|a|)); `int(expr, a, b)` adaptive Simpson (tol 1e-9, depth 20); `Σ(expr, a, b)` / `∏(expr, a, b)` integer loops `ceil(a)…floor(b)` (empty → `0` / `1`); `solve(expr)` scans [−100, 100], `solve(expr, a, b)` brackets [a, b] — sign-change scan then bisection to 1e-12, else `DOMAIN` "No root in range".
- **Algebra:** `roots(c0, c1, …)` polynomial roots, **highest degree first**, Durand–Kerner iteration in engine arithmetic, returned as a vector sorted by (Re, Im); `linsolve(A, b)` Gaussian elimination with partial pivoting, `b` a vector or n×1 matrix, singular → `DOMAIN`.
- **Statistics:** `linreg(xs, ys)` → `[slope, intercept]`, `corr(xs, ys)` → Pearson r; the existing list statistics also accept a vector argument (`mean([1,2,3])`).
- **Percentage:** `pchg(a, b)` = percent change from a to b (a = 0 → `DOMAIN`).
- **Finance** (rate in **percent per period**, documented on the drawer page): `si(p,r,t)` simple interest · `ci(p,r,n,t)` compound amount · `fv(p,r,n)` / `pv(f,r,n)` · `pmt(P,r,n)` EMI/annuity payment (`r = 0` → `P/n`) · `bal(P,r,n,k)` remaining balance after k payments (amortization point query; the full schedule remains MF04) · `npv(r,c0,c1,…)` cash flows from t=0 · `irr(c0,c1,…)` percent rate, sign-change scan + bisection.
- **Units:** `convert(value, from, to)` — the two unit words are read raw (no grammar pollution, no clash with `c`/`deg`/`rad` constants and functions). Categories: length, mass, temperature (offset-aware: celsius/fahrenheit/kelvin), speed, area, volume, pressure, energy, power, data (decimal KB vs binary KiB both defined), time, angle. Same-category check per docs/23 §10; mismatched categories → `ARGUMENT` with caret at the offending unit word; unknown unit → `UNKNOWN_TOKEN`.
- **Precision:** display precision (6/10/12/15/20 significant digits) and rounding mode (HALF_UP, HALF_EVEN, DOWN, UP) become **state** passed to `format()`; engine arithmetic stays at 34 digits (more internal precision never changes a correctly rounded display).
- **Combinatorics and constants:** `nPr`, `nCr`, `gcd`, `lcm`, factorial, `π`, `e`, `τ`, `φ`, Euler–Mascheroni `γ`, and supported physical constants are available from the Math page. Integer-only functions reject fractional inputs explicitly and enforce bounded factorial/permutation sizes.

### 4. UI: five new fn pages + a scrollable tab strip
New drawer pages (enum order): `TRIG · MATH · STATS · CALC · MAT · FIN · UNITS · MEMORY · PROG · FRAC · SET · HISTORY`.
- **Calc:** `deriv`, `int`, `Σ`, `∏`, `solve`, `roots`, `linsolve`, `linreg`, `corr`, `pchg`.
- **Mat:** `[ ]`, `;`, `,`, `det`, `inv`, `transpose`, `dot`, `cross`, `norm` + an Info line documenting `×` semantics.
- **Fin:** `si`, `ci`, `fv`, `pv`, `pmt`, `bal`, `npv`, `irr` + Info "rate = % per period".
- **Units:** `convert(` plus a scrollable grid of unit words per category + Info lines.
- **Set:** precision chips (6/10/12/15/20) and rounding chips (half/even/down/up) as direct setters + Info.

12 tabs no longer fit the one-row strip at 48dp-class widths, so the tab row becomes a **horizontally scrollable strip** (six visible tabs at ≥45dp on a 320dp phone): fixed tab width, clamped scroll, active tab scrolled into view on page change, horizontal drag scrolls (tap still switches pages; a drag never switches). Vertical drawer scrolling and all CR-0005 gestures are unchanged. Drawer legends gain the same shrink-to-fit used by the keypad so long words (`transpose`, `fahrenheit`) never collide.

## Registry IDs affected
- **TL01** (calculator), **MF01** (scientific mode), **AL08** (deterministic grammar + goldens) — upgraded; status stays `tested`, notes extended.
- **TL02** (unit converter module) — unchanged status; `convert()` is calculator-local deterministic math (docs/23 §10 graph/currency/staleness remain the S-Panel module's job).
- **TL05 / TL22** (finance helpers), **MF03** (statistics pack), **MF04** (amortization schedule) — unchanged; this CR adds engine functions the panel can use, not those surfaces.
- No new registry rows: every capability here is inside existing rows TL01/MF01/AL08.

## Docs to update
`docs/02_FEATURE_REGISTRY.md` (TL01/MF01/AL08 evidence), `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` (§12.0 pages + tab strip), `docs/23_ALGORITHMS.md` (§9 grammar/value model; §10 cross-reference), `docs/09_DECISIONS_AND_ERRATA.md` (decision note: vector `×` = cross, empty Σ/∏, rate-in-percent), `docs/25_ERROR_TAXONOMY.md` (unit/solver mappings under existing codes), `PROGRESS.md`, `docs/CHANGELOG.md`, `PROJECT_DOCUMENTATION_INDEX.md`; add `docs/DECISIONS/ADR-0005-calculator-value-model.md`.

## Modules/files touched
- `:engine-math` — `CalculatorEngine.kt` (Val model, grammar, new functions, unit registry, format) + `CalculatorEngineTest.kt`.
- `:keyboard-view` — `CalculatorState.kt` (ans/Val, precision/rounding, five pages), `CalculatorLayout.kt` (tab strip geometry), `KeyboardView.kt` (tab draw/touch, drawer legend fit), `CalculatorStateTest.kt`, `CalculatorLayoutTest.kt`.
- `:app`/`:ime` — none.

## Feature flag / default
No flag (same posture as CR-0005): the panel is already reachable from the toolbar; new pages are additional drawer tabs. No network, no new permissions.

## Data, migration, privacy, permissions
Unchanged from CR-0005: expression/ans/memory/history/precision live in IME-process RAM only, reset on close; no logging, no persistence, `NetworkGate` untouched, `docs/PRIVACY_DATA_MAP.md` needs no new flow.

## Conflicts with the current pack
- docs/23 §9 described scalar-only results — extended here (documented before code, per docs/22 §1).
- docs/18 §12.0 listed exactly 7 drawer pages — extended to 12 with the scrollable strip.
- No gesture/Arbiter conflict: new gestures are confined to the drawer tab row (horizontal drag), which previously had no drag behavior; vertical drawer scroll still starts only below the tab row.

## Acceptance criteria
- **Value model:** `2+2`, all 37+ existing engine goldens, and all CR-0005 state/layout tests pass unchanged in behavior; `[1,2;3,4]` evaluates to a matrix that formats back to the same literal; `det`, `inv`, `transpose` are exact on integer inputs; `dot`/`cross`/`norm` match hand values; `Mat×Vec` and `Vec×Vec(3)` cross behave per the table; illegal combos raise `ARGUMENT`.
- **Calculus:** `deriv(x^2, 3)` ≈ 6, `int(x^2, 0, 3)` ≈ 9, `Σ(x, 1, 100)` = 5050, `∏(x, 1, 5)` = 120, `solve(x^2−4, 1, 3)` = 2; caret offsets inside sub-expressions are correct.
- **Solvers:** `roots(1,0,−4)` = [−2, 2]; `linsolve([2,1;1,3], [3,5])` = [0.8, 1.4]; singular system → `DOMAIN`. Matrix literals use the documented semicolon-separated rows; nested array syntax is not supported.
- **Statistics:** `linreg([1,2,3],[2,4,6])` = [2, 0]; `corr` of a perfect line = 1; `mean([1,2,3])` works.
- **Finance:** `si(1000,5,2)` = 100; `pmt(100000,1,12)` matches the annuity formula; `irr(−100,60,60)` ≈ 13.0662386292%.
- **Units:** `convert(1, km, mi)` = 0.621371192237; `convert(100, celsius, fahrenheit)` = 212; category mismatch and unknown unit are explicit errors with caret.
- **Precision:** `Set` page changes displayed digits and rounding mode live; `round(2.5)` under HALF_EVEN = 2, under HALF_UP = 3.
- **Math utility:** `nPr(5,2)` = 20; `nCr(5,2)` = 10; `gcd(-54,24)` = 6; `lcm(-54,24)` = 216; `τ` and `φ` parse as constants; fractional combinatorics inputs return `ARGUMENT`.
- **UI:** 12 tabs never overlap; six 48dp-class tabs are visible at 320dp; horizontal drag scrolls the strip and clamps; the active tab is revealed on page change; drawer legends shrink instead of colliding.
- **Gates:** `:engine-math:test`, `:keyboard-view:testDebugUnitTest`, `:keyboard-view:lint`, `:app:assembleDebug`, `python tools/verify_pack.py` all pass.

## Test plan + regression risk
New engine goldens (≥60 assertions: matrices, vectors, calculus, solvers, regression, finance, units, precision/rounding, error codes); new reducer tests (ans round-trip for vectors, precision/rounding setters, new page tokens insert cleanly); new geometry tests (tab strip scroll math, hit tests at non-zero scroll, no overlap). Regression risk concentrated in the Val refactor of the parser — mitigated by keeping every existing golden as-is.

## Effort/risk, rollback plan
Medium-high (one large engine refactor + UI strip). Rollback: revert the two module commits; CR-0005 behavior is untouched on any earlier revision.

## Verification record (filled during the change)
- Passed: `:engine-math:test` (48 tests), `:keyboard-view:testDebugUnitTest` (140 tests), `:app:lint`, `:keyboard-view:lint`, `:app:assembleDebug`, `:app:assembleRelease`, `py -3 tools/verify_pack.py` (617 IDs traced, 0 errors), and `git diff --check`.
- Not configured in this checkout: root `ktlintCheck` and `detekt`; `:engine-math:lint` is unavailable because `:engine-math` is a JVM library. Android lint for `:app` and `:keyboard-view` passed.
- On-device screenshot/interactions: pending H-22. The owner accepted the MIUI confirmation, but the package manager still returns `INSTALL_FAILED_USER_RESTRICTED`; the installed APK hash remains the previous build. The configured Pixel AVD image is an incomplete SDK stub without its kernel.

## Owner authorization: ☑ — the owner's brief in this session is the instruction to build; work is authorized by the session request.
