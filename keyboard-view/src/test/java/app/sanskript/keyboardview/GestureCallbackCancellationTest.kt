package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureCallbackCancellationTest {

    @Test
    fun cancelRemovesEveryRegisteredGestureCallback() {
        val callbacks = List(7) { Runnable {} }
        val removed = mutableListOf<Runnable>()
        val cancellation = GestureCallbackCancellation(
            removeCallback = { callback -> removed.add(callback) },
            keyLongPress = callbacks[0],
            imePickerLongPress = callbacks[1],
            deleteRepeat = callbacks[2],
            backspaceHold = callbacks[3],
            arrowRepeat = callbacks[4],
            calculatorHistoryLongPress = callbacks[5],
            clipboardCardLongPress = callbacks[6]
        )

        cancellation.cancelPending()

        assertEquals(callbacks, removed)
    }
}
