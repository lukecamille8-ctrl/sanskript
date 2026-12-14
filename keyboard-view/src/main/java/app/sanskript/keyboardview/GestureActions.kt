package app.sanskript.keyboardview

enum class DeleteGestureAction {
    SINGLE_CHAR,
    WORD_DELETE,
    UNDO_DELETE,
    FORWARD_DELETE
}

enum class SpaceGestureAction {
    SPACE,
    TRACKPAD_LEFT,
    TRACKPAD_RIGHT,
    SMART_MENU,
    PERIOD_SPACE
}

object GestureActionResolver {
    fun resolveDelete(isSwipeLeft: Boolean, isSwipeUp: Boolean, isHold: Boolean): DeleteGestureAction =
        when {
            isSwipeLeft -> DeleteGestureAction.WORD_DELETE
            isSwipeUp -> DeleteGestureAction.UNDO_DELETE
            isHold -> DeleteGestureAction.WORD_DELETE
            else -> DeleteGestureAction.SINGLE_CHAR
        }

    fun resolveSpace(isSwipeLeft: Boolean, isSwipeRight: Boolean, isHold: Boolean, isDoubleTap: Boolean): SpaceGestureAction =
        when {
            isSwipeLeft -> SpaceGestureAction.TRACKPAD_LEFT
            isSwipeRight -> SpaceGestureAction.TRACKPAD_RIGHT
            isHold -> SpaceGestureAction.SMART_MENU
            isDoubleTap -> SpaceGestureAction.PERIOD_SPACE
            else -> SpaceGestureAction.SPACE
        }
}
