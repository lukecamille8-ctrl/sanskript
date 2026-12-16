package app.sanskript.keyboardview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the ACTION_UP dispatch policy.
 *
 * Bug: a quick tap on a cursor arrow moved the cursor twice — ACTION_DOWN fired the move,
 * then ACTION_UP re-dispatched the same row. Device evidence: seed "ab" + one left-arrow
 * tap + digit produced "1ab" (cursor jumped to 0) instead of "a1b".
 */
class ArrowUpDispatchTest {

    @Test
    fun arrowRowDoesNotRedispatchOnUp() {
        assertFalse(
            KeyboardStackGeometry.shouldDispatchInputOnUp(
                touchDownRow = KeyboardStackGeometry.ARROW_ROW_INDEX,
                longPressTriggered = false,
                imePickerTriggered = false
            )
        )
    }

    @Test
    fun otherRowsStillDispatchOnUp() {
        for (row in 0..7) {
            assertTrue(
                "row $row should dispatch on UP",
                KeyboardStackGeometry.shouldDispatchInputOnUp(
                    touchDownRow = row,
                    longPressTriggered = false,
                    imePickerTriggered = false
                )
            )
        }
    }

    @Test
    fun longPressAndImePickerStillSuppressUpDispatch() {
        for (row in 0..7) {
            assertFalse(
                KeyboardStackGeometry.shouldDispatchInputOnUp(
                    touchDownRow = row,
                    longPressTriggered = true,
                    imePickerTriggered = false
                )
            )
            assertFalse(
                KeyboardStackGeometry.shouldDispatchInputOnUp(
                    touchDownRow = row,
                    longPressTriggered = false,
                    imePickerTriggered = true
                )
            )
        }
    }

    @Test
    fun strayUpWithoutTouchDownDoesNothing() {
        assertFalse(
            KeyboardStackGeometry.shouldDispatchInputOnUp(
                touchDownRow = -1,
                longPressTriggered = false,
                imePickerTriggered = false
            )
        )
    }

    @Test
    fun movementBeyondSlopSuppressesOriginalKeyTapOnUp() {
        assertFalse(
            KeyboardStackGeometry.shouldDispatchInputOnUp(
                touchDownRow = 4,
                longPressTriggered = false,
                imePickerTriggered = false,
                movedBeyondTouchSlop = true
            )
        )
    }

    @Test
    fun suggestionSelectionIsSuppressedForDraggingOrMovedUpCoordinates() {
        assertTrue(KeyboardStackGeometry.shouldSelectSuggestionOnUp(isDragging = false, movedBeyondTouchSlop = false))
        assertFalse(KeyboardStackGeometry.shouldSelectSuggestionOnUp(isDragging = true, movedBeyondTouchSlop = false))
        assertFalse(KeyboardStackGeometry.shouldSelectSuggestionOnUp(isDragging = false, movedBeyondTouchSlop = true))
    }
}
