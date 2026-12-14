package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BottomRowLongPressActionTest {
    @Test
    fun longPressOnSymbolHubKeyRequestsInputMethodPicker() {
        assertEquals(
            BottomRowLongPressAction.SHOW_IME_PICKER,
            resolveBottomRowLongPressAction(keyIndex = 1, isLongPress = true)
        )
    }

    @Test
    fun shortTapOnSymbolHubKeyDoesNotRequestInputMethodPicker() {
        assertNull(resolveBottomRowLongPressAction(keyIndex = 1, isLongPress = false))
    }

    @Test
    fun longPressOnOtherBottomKeyDoesNotRequestInputMethodPicker() {
        assertNull(resolveBottomRowLongPressAction(keyIndex = 2, isLongPress = true))
    }
}
