package app.sanskript.keyboardview

enum class ShiftMode {
    OFF,
    ONE_SHOT,
    CAPS_LOCK,
    COMMAND_MODE
}

/**
 * State machine managing Shift, Caps Lock, Command mode, and auto-capitalization behavior.
 */
class ShiftCommandState {
    var mode: ShiftMode = ShiftMode.OFF
        private set

    var doubleTapCapsEnabled: Boolean = true
    var autoCapitalizeEnabled: Boolean = true
    var persistentCapsBetweenSessions: Boolean = false
    var transformSelectedTextEnabled: Boolean = true
    var doubleTapTimeoutMs: Long = 300L

    private var lastShiftTapTimeMs: Long = 0L

    fun handleShiftTap(currentTimeMs: Long = System.currentTimeMillis()) {
        mode = when (mode) {
            ShiftMode.OFF -> {
                lastShiftTapTimeMs = currentTimeMs
                ShiftMode.ONE_SHOT
            }
            ShiftMode.ONE_SHOT -> {
                val isDoubleTap = doubleTapCapsEnabled && ((currentTimeMs - lastShiftTapTimeMs) <= doubleTapTimeoutMs)
                if (isDoubleTap) {
                    ShiftMode.CAPS_LOCK
                } else {
                    ShiftMode.OFF
                }
            }
            ShiftMode.CAPS_LOCK -> ShiftMode.OFF
            ShiftMode.COMMAND_MODE -> ShiftMode.OFF
        }
    }

    fun handleLetterComposed() {
        if (mode == ShiftMode.ONE_SHOT) {
            mode = ShiftMode.OFF
        }
    }

    fun triggerAutoCapitalize() {
        if (autoCapitalizeEnabled && mode == ShiftMode.OFF) {
            mode = ShiftMode.ONE_SHOT
        }
    }

    fun armCommandMode(armed: Boolean) {
        mode = if (armed) ShiftMode.COMMAND_MODE else ShiftMode.OFF
    }

    fun reset(preserveCaps: Boolean = persistentCapsBetweenSessions) {
        if (!preserveCaps || mode != ShiftMode.CAPS_LOCK) {
            mode = ShiftMode.OFF
        }
    }
}
