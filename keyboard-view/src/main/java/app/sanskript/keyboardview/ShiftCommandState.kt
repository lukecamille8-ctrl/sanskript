package app.sanskript.keyboardview

enum class ShiftMode {
    OFF,
    ONE_SHOT,
    CAPS_LOCK,
    COMMAND_MODE
}

class ShiftCommandState {
    var mode: ShiftMode = ShiftMode.OFF
        private set

    fun handleShiftTap() {
        mode = when (mode) {
            ShiftMode.OFF -> ShiftMode.ONE_SHOT
            ShiftMode.ONE_SHOT -> ShiftMode.CAPS_LOCK
            ShiftMode.CAPS_LOCK -> ShiftMode.OFF
            ShiftMode.COMMAND_MODE -> ShiftMode.OFF
        }
    }

    fun handleLetterComposed() {
        if (mode == ShiftMode.ONE_SHOT) {
            mode = ShiftMode.OFF
        }
    }

    fun armCommandMode(armed: Boolean) {
        mode = if (armed) ShiftMode.COMMAND_MODE else ShiftMode.OFF
    }

    fun reset() {
        mode = ShiftMode.OFF
    }
}
