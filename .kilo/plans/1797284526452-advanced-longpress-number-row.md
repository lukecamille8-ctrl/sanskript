# Plan: Advanced Long-Press Number Row

## Context
KeyboardView.kt already has long-press plumbing (deleteRepeat, numberLongPress) and midpoint hit-testing. NumberAlternatives data model exists. Need a reusable popup component for number-row long-press with sliding selection.

## Goal
Implement a reusable long-press popup for number keys showing superscript/subscript/circled/fullwidth/fraction alternatives, sliding to select, release inserts, no latency, works light/dark.

## Slices
1. Data model (done): NumberAlternatives.kt
2. Add InputTarget long-press popup API (none needed; reuse sendText)
3. Create reusable `LongPressPopup` view (Rounded rect, shadow, horizontal list, highlight, animation)
4. Wire into KeyboardView: on long-press number, show popup above key; track finger slide; on up insert selected; on move cancel if out of tolerance
5. Haptics on appear/select
6. Edge-clipping avoidance
7. Tests: JVM unit for NumberAlternatives; touch-script for long-press select

## Risks
- Popup rendering on main thread must not block typing; use PopupWindow with lightweight layout
- Unicode insertion via sendText already supports commitText

## Validation
- .\gradlew.bat :keyboard-view:testDebugUnitTest
- python tools\verify_project.py
- device test on Xiaomi

## Open questions
- None
