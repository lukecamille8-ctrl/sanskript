package app.sanskript.keyboardview

import app.sanskript.ime.EnterAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnterMenuTest {
    @Test
    fun menuAlwaysOffersNewlineFirstAndDismissLast() {
        EnterAction.values().forEach { action ->
            val items = EnterMenuBuilder.build(action)
            assertEquals(EnterMenuItem.NEW_LINE, items.first())
            assertEquals(EnterMenuItem.DISMISS, items.last())
        }
    }

    @Test
    fun plainEditorsShowOnlyNewlineAndDismiss() {
        // No editor action configured: offering Send/Next would be meaningless.
        assertEquals(
            listOf(EnterMenuItem.NEW_LINE, EnterMenuItem.DISMISS),
            EnterMenuBuilder.build(EnterAction.KEY_EVENT)
        )
        assertEquals(
            listOf(EnterMenuItem.NEW_LINE, EnterMenuItem.DISMISS),
            EnterMenuBuilder.build(EnterAction.NEWLINE)
        )
    }

    @Test
    fun messagingEditorsOfferSubmit() {
        assertTrue(EnterMenuBuilder.build(EnterAction.SEND).contains(EnterMenuItem.SUBMIT))
        assertTrue(EnterMenuBuilder.build(EnterAction.SEARCH).contains(EnterMenuItem.SUBMIT))
        assertTrue(EnterMenuBuilder.build(EnterAction.GO).contains(EnterMenuItem.SUBMIT))
    }

    @Test
    fun doneEditorsOfferSubmitAndDone() {
        assertEquals(
            listOf(EnterMenuItem.NEW_LINE, EnterMenuItem.SUBMIT, EnterMenuItem.DONE, EnterMenuItem.DISMISS),
            EnterMenuBuilder.build(EnterAction.DONE)
        )
    }

    @Test
    fun formEditorsOfferNextField() {
        assertEquals(
            listOf(EnterMenuItem.NEW_LINE, EnterMenuItem.NEXT_FIELD, EnterMenuItem.DISMISS),
            EnterMenuBuilder.build(EnterAction.NEXT)
        )
    }

    @Test
    fun noMenuShowsUnsupportedActions() {
        // Submit never appears on editors without an action; Next never on chat fields.
        assertFalse(EnterMenuBuilder.build(EnterAction.KEY_EVENT).contains(EnterMenuItem.SUBMIT))
        assertFalse(EnterMenuBuilder.build(EnterAction.SEND).contains(EnterMenuItem.NEXT_FIELD))
        assertFalse(EnterMenuBuilder.build(EnterAction.NEXT).contains(EnterMenuItem.SUBMIT))
    }

    @Test
    fun swipeUpInsertsNewlineAndSwipeDownHides() {
        // docs/01 §4.5: threshold 48dp.
        assertEquals(EnterSwipe.NEWLINE, EnterSwipeResolver.resolve(-48f, 48f))
        assertEquals(EnterSwipe.HIDE, EnterSwipeResolver.resolve(48f, 48f))
    }

    @Test
    fun swipesInsideThresholdDoNothing() {
        assertEquals(null, EnterSwipeResolver.resolve(-47.9f, 48f))
        assertEquals(null, EnterSwipeResolver.resolve(47.9f, 48f))
        assertEquals(null, EnterSwipeResolver.resolve(0f, 48f))
    }

    @Test
    fun enterSwipeCommitsOnceOnReleaseAndCancelDiscardsIt() {
        val pending = PendingEnterSwipe()
        assertTrue(pending.capture(EnterSwipe.NEWLINE))
        assertEquals(EnterSwipe.NEWLINE, pending.consume())
        assertEquals(null, pending.consume())

        assertTrue(pending.capture(EnterSwipe.HIDE))
        pending.cancel()
        assertEquals(null, pending.consume())
    }
}
