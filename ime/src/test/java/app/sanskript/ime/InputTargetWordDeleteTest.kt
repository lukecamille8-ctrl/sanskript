package app.sanskript.ime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the [InputTarget] default word-deletion behavior used by the accelerated
 * long-hold backspace, including selection-first semantics.
 */
class InputTargetWordDeleteTest {

    /** Records deleteSurroundingText calls; simulates a simple editor buffer. */
    private class RecordingTarget(initialText: String) : InputTarget {
        var text: String = initialText
        var selectionLength: Int = 0

        override fun sendText(text: String): Boolean {
            this.text += text
            return true
        }

        override fun commitEnter(): Boolean = sendText("\n")

        override fun commitSpace(): Boolean = sendText(" ")

        override fun moveLeft(): Boolean = true

        override fun moveRight(): Boolean = true

        override fun moveUp(): Boolean = true

        override fun moveDown(): Boolean = true

        override fun deleteBackward(): Boolean {
            if (selectionLength > 0) {
                text = text.dropLast(selectionLength)
                selectionLength = 0
                return true
            }
            if (text.isEmpty()) return false
            text = text.dropLast(1)
            return true
        }

        override fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean {
            if (leftLength > text.length) return false
            text = text.dropLast(leftLength)
            return true
        }

        override fun getTextBeforeCursor(n: Int): String? = text.takeLast(n).ifEmpty { null }
    }

    @Test
    fun deleteWordBeforeRemovesTheTrailingWordIncludingItsSpaces() {
        val target = RecordingTarget("hello world, ")
        assertTrue(target.deleteWordBefore())
        assertEquals("hello ", target.text)
    }

    @Test
    fun deleteWordBeforeOnWhitespaceOnlyTailClearsIt() {
        // Trailing whitespace belongs to the deleted chunk, so a whitespace-only tail
        // clears entirely.
        val target = RecordingTarget("abc   ")
        assertTrue(target.deleteWordBefore())
        assertEquals("", target.text)
    }

    @Test
    fun deleteWordBeforeOnEmptyBufferReturnsFalse() {
        val target = RecordingTarget("")
        assertEquals(false, target.deleteWordBefore())
    }

    @Test
    fun deleteBackwardClearsASelectionWhole() {
        val target = RecordingTarget("hello")
        target.selectionLength = 5
        assertTrue(target.deleteBackward())
        assertEquals("", target.text)
    }
}
