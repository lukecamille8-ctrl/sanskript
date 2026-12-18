package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * End-to-end verification of the Backspace Mini Editing Center test scenarios (§8)
 * pairing [BackspaceGestureController], [BackspaceEditingMenu], [EditingHistoryTracker],
 * and [BufferInputTarget].
 */
class BackspaceEditingCenterScenarioTest {

    private fun apply(
        effects: List<BackspaceEffect>,
        target: BufferInputTarget,
        history: EditingHistoryTracker,
        menu: BackspaceEditingMenu
    ) {
        for (effect in effects) {
            when (effect) {
                BackspaceEffect.DeleteOnce -> deleteAndRecord(target, history)
                BackspaceEffect.StartRepeat -> history.openDeleteGroup()
                BackspaceEffect.RepeatTick -> deleteAndRecord(target, history)
                BackspaceEffect.StopRepeat -> history.closeDeleteGroup()
                BackspaceEffect.OpenMenu -> {
                    history.closeDeleteGroup()
                    menu.show(history.canUndo(target), history.canRedo(target))
                }
                BackspaceEffect.ReleaseMenuPointer -> Unit
                BackspaceEffect.DismissMenu -> menu.dismiss()
            }
        }
    }

    private fun deleteAndRecord(target: BufferInputTarget, history: EditingHistoryTracker) {
        val deleted = target.deleteGraphemeBackwardWithText()
        if (!deleted.isNullOrEmpty()) {
            val ctx = target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty()
            history.recordDeletion(deleted, ctx)
        }
    }

    @Test
    fun scenario_holdDeletesTenCharsThenSingleUndoRestoresAllTenAndRedoReDeletes() {
        val target = BufferInputTarget("abcdefghij")
        val history = EditingHistoryTracker()
        val controller = BackspaceGestureController()
        val menu = BackspaceEditingMenu()

        apply(controller.onDown(100f, 200f, 0L, hasSelection = false), target, history, menu)
        apply(controller.onHoldElapsed(400L), target, history, menu) // tick 1
        repeat(9) { deleteAndRecord(target, history) } // ticks 2..10
        apply(controller.onUp(), target, history, menu)

        assertEquals("", target.toString())
        assertEquals(1, history.undoDepth())

        // Swipe up opens menu with Undo enabled, Redo disabled, Delete Word enabled.
        apply(controller.onDown(100f, 200f, 1000L, hasSelection = false), target, history, menu)
        apply(controller.onMove(100f, 180f), target, history, menu) // drift < 48dp: no delete, no cancel
        assertEquals(BackspaceGesturePhase.PENDING, controller.phase)
        apply(controller.onMove(100f, 145f), target, history, menu) // >= 48dp: menu opens
        assertTrue(menu.isShowing)
        assertEquals(listOf(BackspaceMenuAction.UNDO, BackspaceMenuAction.REDO, BackspaceMenuAction.DELETE_WORD), menu.items.map { it.action })
        assertTrue(menu.items[0].enabled)
        assertFalse(menu.items[1].enabled)
        assertTrue(menu.items[2].enabled)

        // Undo restores all 10 chars.
        assertTrue(history.undo(target))
        assertEquals("abcdefghij", target.toString())

        // Redo re-deletes all 10 chars.
        assertTrue(history.redo(target))
        assertEquals("", target.toString())
    }

    @Test
    fun scenario_selectedWordsTapAndHoldDeleteSelectionExactlyOnce() {
        // Tap
        val tapTarget = BufferInputTarget("I love Keyboard OS")
        tapTarget.selectRange(2, 15)
        val tapHistory = EditingHistoryTracker()
        val tapController = BackspaceGestureController()
        val tapMenu = BackspaceEditingMenu()

        apply(tapController.onDown(100f, 200f, 0L, hasSelection = true), tapTarget, tapHistory, tapMenu)
        apply(tapController.onUp(), tapTarget, tapHistory, tapMenu)
        assertEquals("I  OS", tapTarget.toString())
        assertTrue(tapHistory.undo(tapTarget))
        assertEquals("I love Keyboard OS", tapTarget.toString())

        // Hold
        val holdTarget = BufferInputTarget("I love Keyboard OS")
        holdTarget.selectRange(2, 15)
        val holdHistory = EditingHistoryTracker()
        val holdController = BackspaceGestureController()
        val holdMenu = BackspaceEditingMenu()

        apply(holdController.onDown(100f, 200f, 0L, hasSelection = true), holdTarget, holdHistory, holdMenu)
        apply(holdController.onHoldElapsed(400L), holdTarget, holdHistory, holdMenu)
        apply(holdController.onUp(), holdTarget, holdHistory, holdMenu)
        assertEquals("I  OS", holdTarget.toString())
        assertEquals(BackspaceGesturePhase.IDLE, holdController.phase)
    }

    @Test
    fun scenario_deleteWordRemovesWordAndSeparatorAndIsUndoable() {
        val target = BufferInputTarget("I love Keyboard ")
        val history = EditingHistoryTracker()

        val deleted = target.deleteWordBeforeWithText()
        assertEquals("Keyboard ", deleted)
        history.recordDeletion(deleted!!, target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty())
        assertEquals("I love ", target.toString())

        assertTrue(history.undo(target))
        assertEquals("I love Keyboard ", target.toString())
    }
}
