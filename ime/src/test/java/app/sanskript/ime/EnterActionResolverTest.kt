package app.sanskript.ime

import android.view.inputmethod.EditorInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class EnterActionResolverTest {
    private fun resolve(inputType: Int, imeOptions: Int): EnterAction =
        EnterActionResolver.resolve(inputType, imeOptions)

    @Test
    fun explicitActionsWinOnSingleLineTextFields() {
        val base = EditorInfo.TYPE_CLASS_TEXT
        assertEquals(EnterAction.SEND, resolve(base, EditorInfo.IME_ACTION_SEND))
        assertEquals(EnterAction.SEARCH, resolve(base, EditorInfo.IME_ACTION_SEARCH))
        assertEquals(EnterAction.DONE, resolve(base, EditorInfo.IME_ACTION_DONE))
        assertEquals(EnterAction.NEXT, resolve(base, EditorInfo.IME_ACTION_NEXT))
        assertEquals(EnterAction.GO, resolve(base or EditorInfo.TYPE_TEXT_VARIATION_URI, EditorInfo.IME_ACTION_GO))
        assertEquals(EnterAction.PREVIOUS, resolve(base, EditorInfo.IME_ACTION_PREVIOUS))
    }

    @Test
    fun actionIdsAreMaskedBeforeMatching() {
        // imeOptions also carries flags (e.g. IME_FLAG_NO_FULLSCREEN): mask them out.
        val withFlags = EditorInfo.IME_ACTION_SEND or EditorInfo.IME_FLAG_NO_FULLSCREEN or
            EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        assertEquals(EnterAction.SEND, resolve(EditorInfo.TYPE_CLASS_TEXT, withFlags))
    }

    @Test
    fun multilineFieldsAlwaysInsertNewlinesEvenWithAnActionSet() {
        // A multiline editor's ime action is a label, not its Enter behavior.
        val multiline = EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE
        assertEquals(EnterAction.NEWLINE, resolve(multiline, EditorInfo.IME_ACTION_SEND))
        assertEquals(EnterAction.NEWLINE, resolve(multiline, EditorInfo.IME_ACTION_DONE))
        assertEquals(EnterAction.NEWLINE, resolve(multiline, EditorInfo.IME_ACTION_NONE))
        assertEquals(EnterAction.NEWLINE, resolve(multiline, EditorInfo.IME_ACTION_UNSPECIFIED))
    }

    @Test
    fun longMessageVariationIsMultiline() {
        val longMessage = EditorInfo.TYPE_CLASS_TEXT or
            EditorInfo.TYPE_TEXT_VARIATION_LONG_MESSAGE or EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE
        assertEquals(EnterAction.NEWLINE, resolve(longMessage, EditorInfo.IME_ACTION_SEND))
    }

    @Test
    fun noEnterActionFlagForcesNewline() {
        // The editor explicitly asked that Enter keep inserting newlines (chat apps).
        val options = EditorInfo.IME_ACTION_SEND or EditorInfo.IME_FLAG_NO_ENTER_ACTION
        assertEquals(EnterAction.NEWLINE, resolve(EditorInfo.TYPE_CLASS_TEXT, options))
    }

    @Test
    fun missingActionFallsBackToEnterKeyEvent() {
        // Never guess Send from a field's looks: NONE/UNSPECIFIED defers to the editor.
        assertEquals(
            EnterAction.KEY_EVENT,
            resolve(EditorInfo.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_NONE)
        )
        assertEquals(
            EnterAction.KEY_EVENT,
            resolve(EditorInfo.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_UNSPECIFIED)
        )
        assertEquals(
            EnterAction.KEY_EVENT,
            resolve(EditorInfo.TYPE_CLASS_NUMBER, EditorInfo.IME_ACTION_UNSPECIFIED)
        )
        assertEquals(
            EnterAction.KEY_EVENT,
            resolve(EditorInfo.TYPE_NULL, EditorInfo.IME_ACTION_UNSPECIFIED)
        )
    }

    @Test
    fun numericAndUriFieldsHonorTheirActionWhenSupplied() {
        assertEquals(
            EnterAction.DONE,
            resolve(EditorInfo.TYPE_CLASS_NUMBER, EditorInfo.IME_ACTION_DONE)
        )
        assertEquals(
            EnterAction.GO,
            resolve(EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_URI, EditorInfo.IME_ACTION_GO)
        )
        assertEquals(
            EnterAction.SEARCH,
            resolve(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_NORMAL,
                EditorInfo.IME_ACTION_SEARCH
            )
        )
    }
}
