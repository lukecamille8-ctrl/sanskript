# ADR-0003 — Keyboard final visual balance and layout

**Status:** Accepted for the Balanced keyboard contract; functional verification is recorded in CR-0004 · **Date:** 2026-12-15 · **Amends:** `docs/01`, `docs/04`, `docs/11`, `docs/12`, `docs/18`, K01/K03/K05/TB01/UI01

## Context

The owner revoked the earlier direction to remove the dedicated number row and supplied a final six-section default, exact toolbar order, shared letter-column relationships, bottom-row order, and warm Paper surfaces. These requirements conflict with earlier nine-row default and R8 ordering text. The latest explicit owner instruction takes precedence while retaining the optional rows and their existing capabilities.

## Decisions

### D-56 — Seven-action toolbar

R1 defaults to Menu (`apps`), Clipboard (`content_paste`), Translation (`translate`), AI assistant (`auto_awesome`), Calculator (`calculate`), Search (`search`), and Microphone (`mic`) in equal slots. Keep one Material Symbols Rounded visual family, restrained charcoal ink, no permanent AI badge, and the ivory microphone chip. Increase the mic proportions to a 0.82 row-height chip and 0.90 glyph-to-chip ratio. Calculator uses the filled `calculate` glyph.

### D-57 — Balanced default and shared pitch grid

Balanced shows exactly R1, R4, R5, R6, R7, and R8. The permanent number row remains between toolbar and QWERTY. R2 Editorial, R3 Suggestions, and R9 Arrows remain optional; hiding R3 does not disable prediction or autocorrection. Number and QWERTY centers share a ten-column pitch. Home and bottom letters use the same grid, so S/Z through K/M centers coincide. Shift and Backspace fill symmetric remaining widths. Portrait Balanced uses the 305dp stack baseline; landscape collapses R2/R3/R9 while keeping the toolbar and number row.

### D-58 — Bottom-row order, key shape, and proportions

R8 is Symbol Library, Comma, Emoji, Space, Sparkle/AI, Period, Enter. The Space key is approximately 9.8% wider than its prior measured width; the outer key groups have equal total weight. Keycaps are rounded rectangles whose theme radius is capped at 16% of key height and half the key width. Paper retains warm beige, ivory keycaps, charcoal legends, and coral Enter.

## Consequences and limits

- Optional rows and prediction behavior are retained; Balanced no longer reserves a permanent suggestions section.
- Drawing and touch hit testing use the same key-grid and weighted-row geometry.
- SY01's complete Symbols and Characters picker is a separate Stage 6 feature. Its required catalog data and source/license review remain blocked by H-14; the R8 icon is not evidence that the picker works.
- Existing toolbar actions beyond Calculator and existing Emoji/Symbol Library insertion routes remain independently tracked feature work. This layout change must not mark those actions complete.
- Alternate devices, orientations, RTL, accessibility modes, and TalkBack require their own verification evidence; one connected phone does not satisfy that matrix.

## Verification record

CR-0004 records automated results, the installed-device screenshot, interaction checks, registry statuses, and remaining human blockers. The implementation is not a release gate for SY01 or toolbar integrations.
