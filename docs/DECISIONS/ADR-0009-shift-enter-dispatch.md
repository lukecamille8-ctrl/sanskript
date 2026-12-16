# ADR-0009 — Resolve Shift state before Enter dispatch

**Status:** Accepted · **Date:** 2026-12-16 · **Related:** CR-0010, G07, G22, docs/12 §2 and §9

## Context

`KeyboardView.dispatchBottomRow()` implemented four different Enter outcomes inline. This was difficult to test without an Android view, leaving D-53's command-mode, one-shot, and caps-lock conflict cases unpinned.

## Decision

1. Extract Shift-aware Enter action resolution into a pure `ShiftAwareEnterDispatcher` used by `KeyboardView`.
2. With Shift off, dispatch the configured context action.
3. With command mode armed, exit command mode and dispatch the configured action once.
4. With one-shot Shift or caps lock, dispatch plain newline; consume one-shot only and preserve caps lock.

## Consequences

- The conflict contract is unit-testable without an Android view or host editor.
- The configured Enter action remains context-aware when Shift does not override it.
- G22 remains `in_progress`; other conflicting pairs and the H-13 device/accessibility matrix remain open.

## Verification

Pending CR-0010 implementation and tests.

## Rollback

Revert CR-0010, this ADR, and associated tests together if Enter behavior diverges from D-53 or the configured action is dispatched more than once.
