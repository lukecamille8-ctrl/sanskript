# 23 — ALGORITHMS (pseudocode-level; implement in `:engine-text`, `:engine-math`, `:keyboard-view`, `:spanel`)
Every algorithm below must have a corresponding unit test with the numeric examples given.

## 1. Touch-to-key probability (T01)
```
// Per layout, precomputed once per orientation/size change:
for each key k: gaussian(k) = N(center=k.center + userOffset(k), Σ=diag(0.45*k.w, 0.50*k.h))
// On touch at point p (with pointer size/pressure if available):
P(k|p) = gaussian(k).density(p) * sizeWeight(pointerRadius, k) / normalizer
topK = keys sorted by P(k|p) descending, keep top 4 (threshold P >= 0.02)
```
`userOffset(k)` updated by exponential moving average (α=0.02) from confirmed corrections (T09), clamped to ±25% of key size, never changes rendered key position.

## 2. Word decoder (noisy channel, beam search) — T01–T03
```
Input: sequence of touch distributions [P(k|p_1), P(k|p_2), ...] for one word (ends at space/punct/commit)
Beam = [ (prefix="", logScore=0, trieNode=root) ]
for each touch distribution d_i:
  nextBeam = []
  for (prefix, score, node) in Beam:
    for k, p in top4(d_i):
      child = trieNode.child(k.char)
      if child exists:
        nextBeam.add((prefix+k.char, score + log(p), child))
    // edit operations, cost-weighted by key distance (closer = cheaper):
    for op in [substitute(any neighbor-ish key), insertKey, deleteThisKey, transposeWithNext]:
      apply op with penalty = editCost(op, keyDistance) // see table below
      if resulting trieNode path exists: nextBeam.add(...)
  Beam = top 40 of nextBeam by score   // beam width 40, tune by latency budget
candidates = [complete words in Beam] ranked by:
  finalScore(w) = pathScore(w) + λ1*log P(w | context, bigramLM) + λ2*log langPrior(w)
               + λ3*(w in personalDict ? bonus : 0) - λ4*(w in blacklist ? inf : 0)
return top 3 candidates (R3 row), best = argmax
```
`editCost(op, dist)`: substitution 1-key ≈ 0.4, 2-key ≈ 1.1, ≥3-key ≈ 2.5 (log-prob penalty units, tune empirically); insertion/deletion of a key adjacent to the surrounding letters ≈ 0.6; transposition ≈ 0.5. These are **starting constants**, tuned against the Keyboard Lab corpus (T35) — never hand-tuned per example.
Determinism requirement: identical touch sequence + identical learned state ⇒ identical output (needed for regression tests).

## 3. Glide/shape decoder (T10) — SHARK2-style (public algorithm, implement independently)
```
1. Resample the raw path to N=equal-arc-length points (e.g., N=120).
2. Candidate pruning: word is a candidate only if its "ideal shape" (straight path through its letters'
   key centers) starts near path start and ends near path end (within 1.5 key widths).
3. Shape score = normalized point-to-point distance between resampled user path and resampled ideal
   shape (both scaled/centered the same way) — lower is better.
4. Location score = sum over ideal-shape corner points of min distance to the nearest user-path point
   that is temporally plausible (monotonic alignment) — lower is better.
5. Combined score = w_shape*shapeScore + w_loc*locationScore - w_lm*log P(word|context) - w_freq*log freq(word)
6. Return top 3 by combined score; tie-break by personal usage frequency.
Perform steps 1-2 on the UI thread (cheap); 3-6 on the TextEngine worker thread.
```

## 4. Layout-aware proximity autocorrect — regression fixtures (must pass; from 09§B errata-corrected)
| Layout | Input | Expected | Mechanism |
|---|---|---|---|
| QWERTY | skt | sky | t→y substitution (adjacent) |
| QWERTY | gello | hello | g→h substitution (adjacent) |
| QWERTY | vome | come | v→c substitution (adjacent) |
| QWERTY | doy | dog | y→g substitution (adjacent) |
| QWERTY | aqesome | awesome | q→w substitution (adjacent) |
| QWERTY | jappy | happy | j→h substitution (adjacent) |
| QWERTY | gome to sckool | home to school | g→h; k→h substitution + dictionary rank, NOT an insertion (09§B erratum 1) |
| QWERTY | teh | the | transposition e↔h |
| QWERTY (context) | "Can you tru again?" | tru → try | real-word case, resolved by bigram LM only, not by non-word detection |
| AZERTY | qvec | avec | q→a (q sits under a on AZERTY) |
| AZERTY | auoi | quoi | a→q |
| AZERTY | aebra | zebra | a→z |
| AZERTY | sqlut | salut | q→s |
| QWERTZ | gaus | haus | g→h (adjacent on both layouts) |
| Dvorak | dello | hello | d→h (Dvorak-specific adjacency) |
| Dvorak | rhe | the | r→t (Dvorak-specific adjacency) |
| **Negative** | AZERTY `qvec` run through the **QWERTY** neighbor table | must NOT resolve to `avec` | proves geometry is layout-derived, not a hardcoded letter table |

## 5. Punctuation prediction (T13)
Lightweight per-language classifier (logistic regression or small decision tree over features: last 1–3 tokens, sentence char length, presence of question word at sentence start, time since last punctuation, detected language) outputs `P(,) P(.) P(?) P(!)`. Show chip if max P ≥ threshold (default 0.6, range 0.3–0.85 setting). Auto-insert only if a separate `autoInsert` setting is on (off by default) AND P ≥ 0.85.

## 6. Mistake Memory (T08)
```
key = hash(touchKeySequence)         // not the literal mistyped string, so it generalizes across similar slips
on confirmed correction (user accepted or re-typed differently after an autocorrect):
  MistakeMemory[key].count += 1; MistakeMemory[key].correction = acceptedWord
on next decode: if MistakeMemory[key].count >= 2, boost that candidate's finalScore by a confidence bonus
                 proportional to log(count), capped
Store ≤ 2,000 entries, LRU-evict; cleared on incognito/reset; never stores raw keystroke timing (privacy).
```

## 7. Correction Lock (T31, G06)
```
on autocorrect applied: lastAutocorrect = {original, corrected, position, timestamp}
on Backspace immediately after (within 1 keypress, no intervening cursor move):
  revert to `original`; mark (original → corrected) as "locked" for this session
  → decoder must not re-apply the same correction to the same original within this input session
```

## 8. Suggestion freeze & diversity (T19)
While a pointer is down anywhere on the keyboard, R3 contents are frozen (no re-ranking) to avoid the suggestion a user is about to tap moving. Candidates must be lexically diverse (edit distance ≥1 between any two of the three shown) so the three slots aren't near-duplicates. A candidate the user explicitly dismissed (swiped away) is suppressed for the remainder of that word's typing.

## 9. Calculator parser (TL01) — deterministic, no LLM
Recursive-descent grammar (standard precedence): `expr := bitw`, `bitw := add (('and'|'or'|'xor'|'shl'|'shr') add)*` (integer bitwise, lowest precedence), `add := mul (('+'|'-') mul)*`, `mul := mod (('*'|'/') mod)*`, `mod := unary (('mod') unary)*` (same tier as ×/÷), `unary := ('-')? postfix`, `postfix := power ('!'|'%')*`, `power := primary ('^' factor)?` (right-assoc), `primary := NUMBER | CONST | VECTOR/MATRIX | WORD(args?) | '(' expr ')'`. Arithmetic uses `BigDecimal` with a fixed `MathContext` (34 significant digits); values are complex-capable pairs `(re, im)` — real-only input keeps exact real results, `√` of a negative real yields an imaginary result (errata D-59), and `2+3i`-style arithmetic, magnitude/phase/conjugate are supported. Percent is context-sensitive per spec: `50 + 10%` = `50 + 50·0.10` (= 55), `200 × 10%` = `200·0.10` (= 20), standalone `x%` = `x/100`. Functions take comma-separated arguments (`nPr(n,r)`, `nCr(n,r)`, `gcd(a,b)`, `lcm(a,b)`, `root(x,n)`, variadic statistics `mean(a,b,c,…)`); `mod`/`and`/`or`/`xor`/`shl`/`shr` are infix words; bitwise ops require 64-bit integers. Number literals: decimal, `0x`/`0b`/`0o` radix prefixes, and mixed numbers `a b/c` (integer, space, fraction = `a + b/c`). Errors carry a caret position for the display (docs/25); deterministic golden-file tests cover exact examples. Randomness (`rand`) is injected by a seeded supplier so tests stay repeatable. Display formatting: up to 12 significant digits by default, scientific notation for extreme magnitudes, fraction rendering (`a/b`, mixed `a b/c`, denominator ≤ 10000) and base-N radix rendering (two's-complement 64-bit for HEX/BIN/OCT) selected by the UI. CR-0006 extends this grammar and value model in §9.1.

### 9.1 Extended deterministic calculator (TL01/MF01/AL08, CR-0006)
The calculator remains offline and deterministic. Its value type is `Num(CNum) | Vec(List<CNum>) | Mat(List<List<CNum>>)`. Bracket literals use `[1,2,3]` for a vector and `[1,2;3,4]` for a rectangular matrix; each literal entry is a scalar expression. `+`/`−` operate element-wise on matching shapes; `×` means a 3D cross product for two 3-vectors and conventional matrix product for matrices; scalar multiplication/division broadcasts; `dot(a,b)`, `cross(a,b)`, `norm(v)`, `det(m)`, `inv(m)`, and `transpose(m)` are explicit functions. Invalid shapes/types map to `ARGUMENT`; singular inversion/linear systems map to `DOMAIN`. Formatting preserves a parseable vector/matrix literal.

Calculus functions capture their first argument as expression text through balanced parentheses (not as an eagerly evaluated value), evaluate with `x` bound, and map internal error positions back to the full display: `deriv(expr,a)` uses a central difference; `int(expr,a,b)` uses adaptive Simpson integration; `Σ(expr,a,b)` and `∏(expr,a,b)` iterate integer bounds `ceil(a)…floor(b)` (empty sum/product are 0/1); `solve(expr[,a,b])` brackets and bisects roots; `roots(cn,…,c0)` solves polynomial coefficients highest-degree first; `linsolve(A,b)` uses partial-pivot Gaussian elimination. Search/integration iteration limits are bounded and deterministic. `linreg(xs,ys)` returns `[slope,intercept]`; `corr(xs,ys)` returns Pearson r; list statistics accept either variadic values or a vector. `pchg(a,b)` is `100·(b−a)/a` and rejects `a=0`.

Financial functions use **percent per period** for rate inputs: `si(p,r,t)` returns interest; `ci(p,r,n,t)` returns compound amount; `fv(p,r,n)` and `pv(f,r,n)`; `pmt(P,r,n)` annuity payment; `bal(P,r,n,k)` remaining balance after payment k; `npv(r,c0,c1,…)` discounts cash flows from t=0; and `irr(c0,c1,…)` returns a percent rate. `convert(value,from,to)` accepts unit names as raw identifiers, supports only same-dimension conversions, and covers length, mass, temperature (offset-aware), speed, area, volume, pressure, energy, power, data (SI and IEC prefixes distinguished), time, and angle. Unknown unit names map to `UNKNOWN_TOKEN`; dimensional mismatch maps to `ARGUMENT` with a caret at the unit argument. Currency-rate conversion remains in TL02/TL03 and must not be implied by this offline unit function.

Display precision is a session setting of 6, 10, 12, 15, or 20 significant digits; display rounding is HALF_UP, HALF_EVEN, DOWN, or UP. Internal arithmetic retains 34 significant digits. The `round()` function uses the selected rounding mode. Domain, divide-by-zero, syntax/unbalanced delimiters, unknown token/unit, overflow, underflow, and invalid argument errors remain distinct engine outcomes and render an explanation plus the source caret when available. No calculator expression or history is persisted or logged.

## 10. Currency/units (TL02/TL03)
`convert(amount, fromUnit, toUnit, category)`: same-category check; graph of conversion factors (base-unit normalization, e.g., all length → meters, then meter→target); currency uses a provider-supplied rate table keyed by ISO 4217 with `asOf` timestamp; offline uses last cached rate + staleness badge (">{N}h old"); never silently use a stale rate without the badge.

## 11. HTML sanitizer (CL06, MD02) — allow-list, not block-list
```
allowedTags = {h1..h6,p,br,ul,ol,li,b,strong,i,em,u,s,strike,code,pre,blockquote,a,table,thead,tbody,tr,td,th,span,div}
allowedAttrs = {a:[href(scheme in {http,https,mailto})], span/div:[], table/td/th:[colspan,rowspan]}
strip: script,style,iframe,object,embed,form,input,on*=*, href/src starting with javascript:/data:/vbscript:
strip all other tags but KEEP their text content (don't drop user text)
re-serialize to canonical HTML; derive Markdown by walking the sanitized DOM (headings→#, li→-, strong→**, em→_, a→[text](href), code→`, pre→``` )
```
Fuzz corpus: OWASP XSS cheat-sheet vectors + the sanitizer must neutralize 100% while preserving plain text content (visible-text diff test).

## 12. Discussion/S-Panel transaction model (SP09/SP13, T20)
```
Transaction { id, type, before: Snapshot, after: Snapshot, selBefore, selAfter, source, createdAt }
Snapshot { text(windowed ≤4000 chars around edit, not full doc), cursorPos }
apply(tx): InputConnection.beginBatchEdit(); replace(before.range, after.text); setSelection(after.sel); endBatchEdit()
undo(tx): apply inverse (swap before/after)
History: ring buffer, max 50 ops OR 10 min, whichever first; cleared on secure-field entry, app switch beyond timeout, incognito
```

## 13. Entity extraction + chip generation (T26, TL08 related)
Use ML Kit Entity Extraction per committed sentence (debounced 300ms after last keystroke, not per keystroke): entities {DATE_TIME, ADDRESS, EMAIL, PHONE, URL, MONEY, ISBN, FLIGHT_NUMBER, IATA_AIRPORT_CODE, TRACKING_NUMBER, PAYMENT_CARD(use to WARN not to store — feeds XS01)}. Map each entity type → chip action set (defined per type in a small registry, not scattered ifs).

## 14. Theme contrast validator (TH04)
```
contrast(fg, bg) = (L1+0.05)/(L2+0.05) where L1>=L2, L = relative luminance per WCAG formula
required: keyText/keyBackground >= 4.5 ; keySecondaryText/keyBackground >= 4.5 (warn <7 for small text)
          accent/onAccent >= 4.5 ; spanelText/spanelSurface(at min alpha, with scrim) >= 4.5
on failure: generator nudges L (lightness in HCT/CIELAB space) of the failing foreground token in 2% steps
            toward more contrast, re-checks, max 10 iterations, else reject the theme from the shipped set
```

## 15. Compass heading (GL01)
```
azimuth = atan2(rotationMatrix) via SensorManager.getRotationMatrixFromVector(TYPE_ROTATION_VECTOR)
true heading = magnetic heading + GeomagneticField(lat,lon,alt,time).declination   // requires coarse location
label = nearest of 16-point compass rose; update throttled to 10Hz, sensor unregistered when S-Panel/Glance hidden
```

## 16. Draft/clip expiry scheduler (CL02, T38)
```
on app/keyboard foreground: pruneExpired(now)              // Room query: WHERE expiresAt <= :now AND NOT pinned
daily WorkManager (Constraints: none, battery-aware): pruneExpired(now)
guard: if now < lastKnownMaxTimestampSeen - CLOCK_SKEW_TOLERANCE (e.g. 5 min): skip pruning this run, log once
pin duration change: recompute expiresAt = pinnedAt + newDuration (never retroactively expires already-fine items)
```
