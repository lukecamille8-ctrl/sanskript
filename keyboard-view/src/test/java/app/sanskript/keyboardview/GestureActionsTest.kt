package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureActionsTest {

    @Test
    fun resolveDeleteGestures() {
        assertEquals(DeleteGestureAction.WORD_DELETE, GestureActionResolver.resolveDelete(isSwipeLeft = true, isSwipeUp = false, isHold = false))
        assertEquals(DeleteGestureAction.UNDO_DELETE, GestureActionResolver.resolveDelete(isSwipeLeft = false, isSwipeUp = true, isHold = false))
        assertEquals(DeleteGestureAction.SINGLE_CHAR, GestureActionResolver.resolveDelete(isSwipeLeft = false, isSwipeUp = false, isHold = false))
    }

    @Test
    fun resolveSpaceGestures() {
        assertEquals(SpaceGestureAction.TRACKPAD_LEFT, GestureActionResolver.resolveSpace(isSwipeLeft = true, isSwipeRight = false, isHold = false, isDoubleTap = false))
        assertEquals(SpaceGestureAction.SMART_MENU, GestureActionResolver.resolveSpace(isSwipeLeft = false, isSwipeRight = false, isHold = true, isDoubleTap = false))
        assertEquals(SpaceGestureAction.PERIOD_SPACE, GestureActionResolver.resolveSpace(isSwipeLeft = false, isSwipeRight = false, isHold = false, isDoubleTap = true))
        assertEquals(SpaceGestureAction.SPACE, GestureActionResolver.resolveSpace(isSwipeLeft = false, isSwipeRight = false, isHold = false, isDoubleTap = false))
    }
}
