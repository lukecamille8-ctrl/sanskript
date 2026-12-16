package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IndependentTapTrackerTest {
    private val tracker = IndependentTapTracker(touchSlopDp = 8f, holdDelayMs = 300L)

    @Test
    fun twoThumbTapsRemainIndependentAndKeepTheirOwnKeyAnchors() {
        tracker.onDown(pointerId = 4, x = 40f, y = 80f, row = 4, timestampMs = 0L)
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 30L)

        assertEquals(IndependentPointerTap(9, 70f, 80f, 4), tracker.onUp(9, 70f, 80f, 100L))
        assertTrue(tracker.contains(4))
        assertEquals(IndependentPointerTap(4, 40f, 80f, 4), tracker.onUp(4, 40f, 80f, 140L))
    }

    @Test
    fun leavingSlopCancelsSecondaryTapEvenIfThePointerReturnsToItsKey() {
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 0L)
        tracker.onMove(pointerId = 9, x = 79f, y = 80f)
        tracker.onMove(pointerId = 9, x = 70f, y = 80f)

        assertNull(tracker.onUp(9, 70f, 80f, 100L))
    }

    @Test
    fun cancelDropsAllActiveSecondaryPointers() {
        tracker.onDown(pointerId = 4, x = 40f, y = 80f, row = 4, timestampMs = 0L)
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 0L)
        tracker.cancelAll()

        assertNull(tracker.onUp(9, 70f, 80f, 100L))
        assertNull(tracker.onUp(4, 40f, 80f, 100L))
    }

    @Test
    fun heldSecondaryPointerDoesNotFallThroughAsATap() {
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 0L)

        assertNull(tracker.onUp(9, 70f, 80f, 400L))
    }

    @Test
    fun overlayOwnershipCancelsAnAlreadyTrackedSecondaryPointer() {
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 0L)
        tracker.claimPointerOwnership()

        assertNull(tracker.onUp(9, 70f, 80f, 100L))
    }

    @Test
    fun overlayOwnershipRejectsLaterPointersUntilTheSequenceResets() {
        tracker.claimPointerOwnership()
        tracker.onDown(pointerId = 9, x = 70f, y = 80f, row = 4, timestampMs = 0L)

        assertNull(tracker.onUp(9, 70f, 80f, 100L))

        tracker.cancelAll()
        tracker.onDown(pointerId = 10, x = 90f, y = 80f, row = 4, timestampMs = 110L)

        assertEquals(IndependentPointerTap(10, 90f, 80f, 4), tracker.onUp(10, 90f, 80f, 180L))
    }
}
