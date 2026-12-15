package app.sanskript.ime

/**
 * The Enter action the keyboard resolves for the active editor (owner brief §4.5,
 * `G07`): tap dispatches this action, the key icon follows it (`docs/11` §4:
 * `keyboard_return`, `send`, `search`, `arrow_forward` (Go/Next), `check` (Done)).
 */
enum class EnterAction {
    /** Insert a newline (multiline fields, `IME_FLAG_NO_ENTER_ACTION`, swipe up). */
    NEWLINE,

    /** Submit: `IME_ACTION_SEND`. */
    SEND,

    /** Trigger search: `IME_ACTION_SEARCH`. */
    SEARCH,

    /** Complete input: `IME_ACTION_DONE`. */
    DONE,

    /** Advance focus: `IME_ACTION_NEXT`. */
    NEXT,

    /** Navigate / open URL: `IME_ACTION_GO`. */
    GO,

    /** Move focus back: `IME_ACTION_PREVIOUS` (rare; honored when supplied). */
    PREVIOUS,

    /**
     * The editor supplies no usable action: send a real `KEYCODE_ENTER` pair and let
     * the host application decide what Enter means (the conventional fallback).
     */
    KEY_EVENT,
}

/**
 * Resolves [EnterAction] from raw `EditorInfo` fields (pure logic, unit-testable).
 *
 * Resolution order (Android IME conventions):
 * 1. Multiline text editors (`TYPE_TEXT_FLAG_MULTI_LINE`) always take [EnterAction.NEWLINE]
 *    — an action set on a multiline field is its *label*, not its Enter behavior.
 * 2. `IME_FLAG_NO_ENTER_ACTION` forces [EnterAction.NEWLINE] (the editor explicitly
 *    asked that the action key keep inserting newlines).
 * 3. Otherwise the explicit `imeOptions` action (SEND/SEARCH/DONE/NEXT/GO/PREVIOUS) wins:
 *    the host application's configuration takes priority.
 * 4. No explicit action (`NONE`/`UNSPECIFIED`): fall back to [EnterAction.KEY_EVENT] —
 *    never guess Send from a field's appearance.
 */
object EnterActionResolver {
    /** Resolves the Enter action for the given `EditorInfo.inputType`/`imeOptions` pair. */
    fun resolve(inputType: Int, imeOptions: Int): EnterAction {
        val isMultiline = (inputType and android.view.inputmethod.EditorInfo.TYPE_MASK_CLASS) ==
            android.view.inputmethod.EditorInfo.TYPE_CLASS_TEXT &&
            (inputType and android.view.inputmethod.EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        if (isMultiline) return EnterAction.NEWLINE
        val noEnterAction = (imeOptions and android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (noEnterAction) return EnterAction.NEWLINE
        return when (imeOptions and android.view.inputmethod.EditorInfo.IME_MASK_ACTION) {
            android.view.inputmethod.EditorInfo.IME_ACTION_SEND -> EnterAction.SEND
            android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH -> EnterAction.SEARCH
            android.view.inputmethod.EditorInfo.IME_ACTION_DONE -> EnterAction.DONE
            android.view.inputmethod.EditorInfo.IME_ACTION_NEXT -> EnterAction.NEXT
            android.view.inputmethod.EditorInfo.IME_ACTION_GO -> EnterAction.GO
            android.view.inputmethod.EditorInfo.IME_ACTION_PREVIOUS -> EnterAction.PREVIOUS
            else -> EnterAction.KEY_EVENT
        }
    }
}
