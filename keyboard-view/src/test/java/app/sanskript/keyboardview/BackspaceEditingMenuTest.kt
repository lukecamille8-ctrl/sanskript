package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackspaceEditingMenuTest {

    private class FakeInputTarget : InputTarget {
        val buffer = StringBuilder()

        override fun sendText(text: String): Boolean {
            buffer.append(text)
            return true
        }

        override fun deleteBackward(): Boolean {
            if (buffer.isNotEmpty()) {
                buffer.deleteCharAt(buffer.length - 1)
            }
            return true
        }

        override fun getSelectedText(): String? = if (buffer.isNotEmpty()) buffer.toString() else null

        override fun replaceSelectedText(transformedText: String): Boolean {
            buffer.clear()
            buffer.append(transformedText)
            return true
        }

        override fun commitSpace(): Boolean {
            buffer.append(" ")
            return true
        }

        override fun commitEnter(): Boolean {
            buffer.append("\n")
            return true
        }

        override fun moveLeft(): Boolean = true
        override fun moveRight(): Boolean = true
        override fun moveUp(): Boolean = true
        override fun moveDown(): Boolean = true
    }

    @Test
    fun backspaceMenuOptionsAndLabelsAreCorrect() {
        val menu = BackspaceEditingMenu()
        menu.show()
        assertTrue(menu.isShowing)

        val options = menu.options()
        assertEquals(3, options.size)
        assertEquals("↶ Undo", menu.labelFor(BackspaceMenuAction.UNDO))
        assertEquals("↷ Redo", menu.labelFor(BackspaceMenuAction.REDO))
        assertEquals("✂ Delete Word", menu.labelFor(BackspaceMenuAction.DELETE_WORD))

        menu.updateSelection(BackspaceMenuAction.UNDO)
        assertEquals(BackspaceMenuAction.UNDO, menu.selectedAction)

        menu.dismiss()
        assertFalse(menu.isShowing)
    }

    @Test
    fun editingHistoryTrackerUndoAndRedoWork() {
        val input = FakeInputTarget()
        val tracker = EditingHistoryTracker()

        input.sendText("Hello")
        tracker.recordInsertion("Hello")
        assertTrue(tracker.canUndo())

        tracker.undo(input)
        assertEquals("", input.buffer.toString())
        assertTrue(tracker.canRedo())

        tracker.redo(input)
        assertEquals("Hello", input.buffer.toString())
    }
}
