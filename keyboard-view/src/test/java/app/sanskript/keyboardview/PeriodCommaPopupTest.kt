package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodCommaPopupTest {

    @Test
    fun periodAndCommaOptionsAreCorrect() {
        assertEquals(8, PeriodCommaPopupManager.periodPopupOptions.size)
        assertEquals(10, PeriodCommaPopupManager.commaPopupOptions.size)
        assertEquals("?", PeriodCommaPopupManager.periodPopupOptions[0])
        assertEquals("😀", PeriodCommaPopupManager.commaPopupOptions[0])
    }
}
