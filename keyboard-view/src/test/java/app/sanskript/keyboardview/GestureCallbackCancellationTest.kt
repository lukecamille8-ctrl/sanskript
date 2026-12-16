package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureCallbackCancellationTest {

    @Test
    fun cancelRemovesEveryRegisteredGestureCallback() {
        val callbacks = List(5) { Runnable {} }
        val removed = mutableListOf<Runnable>()
        val cancellation = GestureCallbackCancellation(
            removeCallback = { callback -> removed.add(callback) },
            keyLongPress = callbacks[0],
            imePickerLongPress = callbacks[1],
            deleteRepeat = callbacks[2],
            arrowRepeat = callbacks[3],
            calculatorHistoryLongPress = callbacks[4]
        )

        cancellation.cancelPending()

        assertEquals(callbacks, removed)
    }
}
