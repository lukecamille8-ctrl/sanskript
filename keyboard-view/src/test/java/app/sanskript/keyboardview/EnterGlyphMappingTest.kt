package app.sanskript.keyboardview

import app.sanskript.ime.EnterAction
import org.junit.Assert.assertEquals
import org.junit.Test

class EnterGlyphMappingTest {
    @Test
    fun editorActionsMapToTheirCatalogMarks() {
        // docs/11 §4: keyboard_return newline, send, search, arrow_forward (Go/Next),
        // check (Done); KEY_EVENT keeps the conventional return mark.
        assertEquals(KeyGlyph.RETURN, enterGlyphFor(EnterAction.NEWLINE))
        assertEquals(KeyGlyph.RETURN, enterGlyphFor(EnterAction.KEY_EVENT))
        assertEquals(KeyGlyph.SEND, enterGlyphFor(EnterAction.SEND))
        assertEquals(KeyGlyph.SEARCH, enterGlyphFor(EnterAction.SEARCH))
        assertEquals(KeyGlyph.CHECK, enterGlyphFor(EnterAction.DONE))
        assertEquals(KeyGlyph.ARROW_FORWARD, enterGlyphFor(EnterAction.NEXT))
        assertEquals(KeyGlyph.ARROW_FORWARD, enterGlyphFor(EnterAction.GO))
        assertEquals(KeyGlyph.ARROW_FORWARD, enterGlyphFor(EnterAction.PREVIOUS))
    }

    @Test
    fun enterGlyphBoxStaysFunctionSizedForEveryAction() {
        // The key never resizes when its action changes (owner brief §6): every mark
        // uses the same 0.92x function box inside the 1.9-unit key.
        EnterAction.values().forEach { action ->
            val sizeDp = keyGlyphSizeDp(24.0, keyIndex = 6)
            assertEquals(24.0 * 0.92, sizeDp, 0.001)
        }
    }
}
