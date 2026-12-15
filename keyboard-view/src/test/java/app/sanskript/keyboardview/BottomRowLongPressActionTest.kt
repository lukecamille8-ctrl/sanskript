package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BottomRowLongPressActionTest {
    @Test
    fun longPressOnSymbolLibraryKeyRequestsInputMethodPicker() {
        assertEquals(
            BottomRowLongPressAction.SHOW_IME_PICKER,
            resolveBottomRowLongPressAction(keyIndex = 0, isLongPress = true)
        )
    }

    @Test
    fun shortTapOnSymbolLibraryKeyDoesNotRequestInputMethodPicker() {
        assertNull(resolveBottomRowLongPressAction(keyIndex = 0, isLongPress = false))
    }

    @Test
    fun longPressOnOtherBottomKeyDoesNotRequestInputMethodPicker() {
        assertNull(resolveBottomRowLongPressAction(keyIndex = 2, isLongPress = true))
    }
}
