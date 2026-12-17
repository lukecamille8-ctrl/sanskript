package app.sanskript.keyboardview

import app.sanskript.ime.EnterAction

/** Resolves Shift and Enter together and dispatches exactly one resulting action. */
internal object ShiftAwareEnterDispatcher {

    /** Applies the G07 Shift override and sends exactly one action to [dispatch]. */
    fun dispatch(
        shiftState: ShiftCommandState,
        configuredAction: EnterAction,
        dispatch: (EnterAction) -> Unit
    ) {
        val resolvedAction = when (shiftState.mode) {
            ShiftMode.COMMAND_MODE -> {
                shiftState.armCommandMode(false)
                configuredAction
            }
            ShiftMode.ONE_SHOT -> {
                shiftState.handleLetterComposed()
                EnterAction.NEWLINE
            }
            ShiftMode.CAPS_LOCK -> EnterAction.NEWLINE
            ShiftMode.OFF -> configuredAction
        }
        dispatch(resolvedAction)
    }
}
