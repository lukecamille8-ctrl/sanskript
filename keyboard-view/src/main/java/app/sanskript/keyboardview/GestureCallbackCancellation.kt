package app.sanskript.keyboardview

/**
 * Removes every delayed action that can outlive the active keyboard touch sequence.
 * The required callback roles make the cancellation inventory explicit at construction.
 */
internal class GestureCallbackCancellation(
    private val removeCallback: (Runnable) -> Unit,
    keyLongPress: Runnable,
    imePickerLongPress: Runnable,
    deleteRepeat: Runnable,
    backspaceHold: Runnable,
    arrowRepeat: Runnable,
    calculatorHistoryLongPress: Runnable,
    clipboardCardLongPress: Runnable
) {
    private val callbacks = listOf(
        keyLongPress,
        imePickerLongPress,
        deleteRepeat,
        backspaceHold,
        arrowRepeat,
        calculatorHistoryLongPress,
        clipboardCardLongPress
    )

    /** Removes all callbacks registered for keyboard gestures and repeats. */
    fun cancelPending() {
        callbacks.forEach(removeCallback)
    }
}
