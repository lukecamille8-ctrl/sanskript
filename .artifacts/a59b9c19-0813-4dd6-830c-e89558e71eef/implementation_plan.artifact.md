# Implementation Plan - Advanced Long-Press Number Row

Implement an intelligent long-press system for every key in the keyboard's top number row (0–9) and extended keys, complete with alternative character families (superscript, subscript, circled, fractions), secondary math/currency symbols, floating popup views with dynamic positioning and touch-glide selection, and context-aware prioritization.

## User Review Required

> [!NOTE]
> The long-press popup architecture leverages floating `PopupWindow` components with rounded corners, subtle shadows, and screen-edge clamping so popups never get clipped off-screen.

## Open Questions

None. All technical requirements and character mappings are specified and validated against the project spec.

## Proposed Changes

### `:keyboard-view` Module

#### [MODIFY] [NumberAlternatives.kt](file:///C:/Sanskript-3/keyboard-view/src/main/java/app/sanskript/keyboardview/longpress/NumberAlternatives.kt)
- Expand default maps for 0–9 with superscript, subscript, circled, full-width numbers, common fractions, and secondary symbols (math, currency, measurements).
- Add `NumberContext` enum (`ORDINARY`, `MATH`, `SCIENTIFIC`, `MEASUREMENT`, `CURRENCY`) for smart context prioritization.
- Provide runtime customization APIs (`setCustomAlternatives`, `getCustomAlternatives`, `resetCustomAlternatives`).

#### [MODIFY] [LongPressPopup.kt](file:///C:/Sanskript-3/keyboard-view/src/main/java/app/sanskript/keyboardview/longpress/LongPressPopup.kt)
- Implement `LongPressPopupView` rendering rounded floating popup with shadow, highlighted item pill (1.15x text scale, accent background), responsive sizing, and 2-row compact wrapping for large alternative sets.
- Implement touch glide tracking (`updateTouchPosition`), dead-zone handling, and haptic feedback on selection change.

#### [MODIFY] [PopupManager.kt](file:///C:/Sanskript-3/keyboard-view/src/main/java/app/sanskript/keyboardview/PopupManager.kt)
- Track active key, options, selection index, and context mode.

#### [MODIFY] [KeyboardView.kt](file:///C:/Sanskript-3/keyboard-view/src/main/java/app/sanskript/keyboardview/KeyboardView.kt)
- Wire long-press detection on number keys (row 3), symbol keys, and letter keys with slop tolerance cancellation.
- Connect touch events (`ACTION_DOWN`, `ACTION_MOVE`, `ACTION_UP`, `ACTION_CANCEL`) to popup display, glide selection, and `InputTarget` text insertion.

## Verification Plan

### Automated Tests
- Run `:keyboard-view:testDebugUnitTest` executing unit tests for `NumberAlternativesTest`, `PopupManagerTest`, and `TextTransformUtilsTest`.
- Verify gradle build succeeds: `./gradlew test assembleDebug`.

### Manual / Device Verification
- Deploy app to connected Android device (`9TRK854H9HRCT4R4`).
- Verify long-press on number keys (0–9) pops up alternatives, slide-to-select inserts the chosen character, and normal taps insert digits.
