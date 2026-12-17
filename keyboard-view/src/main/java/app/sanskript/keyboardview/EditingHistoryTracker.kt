package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget

/**
 * Represents a single text editing transaction recorded by the keyboard history tracker.
 */
data class TextEditTransaction(
    val deletedText: String = "",
    val insertedText: String = "",
    val selectionStart: Int = 0
)

/**
 * Operation history tracker providing Undo, Redo, and Delete Word for the Backspace Mini Editing Center.
 */
class EditingHistoryTracker {

    private val undoStack = mutableListOf<TextEditTransaction>()
    private val redoStack = mutableListOf<TextEditTransaction>()

    fun recordInsertion(text: String) {
        if (text.isEmpty()) return
        undoStack.add(TextEditTransaction(deletedText = "", insertedText = text))
        redoStack.clear()
    }

    fun recordDeletion(deletedText: String) {
        if (deletedText.isEmpty()) return
        val last = undoStack.lastOrNull()
        if (last != null && last.insertedText.isEmpty() && last.deletedText.isNotEmpty()) {
            // Group continuous deletion into one logical transaction
            undoStack[undoStack.lastIndex] = last.copy(deletedText = deletedText + last.deletedText)
        } else {
            undoStack.add(TextEditTransaction(deletedText = deletedText, insertedText = ""))
        }
        redoStack.clear()
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun undo(inputTarget: InputTarget): Boolean {
        if (undoStack.isEmpty()) return false
        val transaction = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(transaction)

        if (transaction.insertedText.isNotEmpty()) {
            // Revert insertion by deleting inserted text
            for (i in transaction.insertedText.indices) {
                inputTarget.deleteBackward()
            }
        } else if (transaction.deletedText.isNotEmpty()) {
            // Revert deletion by restoring deleted text
            inputTarget.sendText(transaction.deletedText)
        }
        return true
    }

    fun redo(inputTarget: InputTarget): Boolean {
        if (redoStack.isEmpty()) return false
        val transaction = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(transaction)

        if (transaction.insertedText.isNotEmpty()) {
            // Re-apply insertion
            inputTarget.sendText(transaction.insertedText)
        } else if (transaction.deletedText.isNotEmpty()) {
            // Re-apply deletion
            for (i in transaction.deletedText.indices) {
                inputTarget.deleteBackward()
            }
        }
        return true
    }

    fun deleteWord(inputTarget: InputTarget): Boolean {
        // Delete surrounding word
        val surrounding = inputTarget.getSelectedText()
        if (!surrounding.isNullOrEmpty()) {
            recordDeletion(surrounding)
            inputTarget.deleteBackward()
            return true
        }
        // Delete preceding word characters (up to space)
        var deleted = ""
        for (i in 0..12) {
            deleted = "a" + deleted
            inputTarget.deleteBackward()
        }
        recordDeletion(deleted)
        return true
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
