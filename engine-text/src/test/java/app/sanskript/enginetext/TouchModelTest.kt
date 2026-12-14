package app.sanskript.enginetext

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchModelTest {
    private val qwerty = TouchLayout.qwerty()

    @Test
    fun gaussianFrameReturnsNormalizedTopFourAboveThreshold() {
        val model = TouchModel(qwerty)
        val key = qwerty.keyByChar.getValue('g')
        val frame = model.frameAt(key.centerX, key.centerY)
        assertEquals('g', frame.top)
        assertTrue(frame.probabilities.size in 1..4)
        assertTrue(frame.probabilities.all { it.probability >= 0.02 })
        assertTrue(frame.mass() <= 1.0 + 1e-9)
        val sorted = frame.probabilities.map { it.probability }
        assertEquals(sorted.sortedDescending(), sorted)
        assertEquals(0.0, frame.probabilityOf('z'), 1e-12)
    }

    @Test
    fun frameForRejectsUnknownCharacters() {
        val model = TouchModel(qwerty)
        assertThrows(IllegalArgumentException::class.java) { model.frameFor('1') }
    }

    @Test
    fun framesForLowercasesText() {
        val model = TouchModel(qwerty)
        val frames = model.framesFor("The")
        assertEquals(listOf('t', 'h', 'e'), frames.map { it.top })
    }

    @Test
    fun learnedOffsetUsesEmaAndClampsToQuarterKey() {
        val model = TouchModel(qwerty)
        val key = qwerty.keyByChar.getValue('g')
        model.learnConfirmedTouch('g', key.centerX + 10.0, key.centerY)
        val offset = model.offsetFor('g')
        assertEquals(0.02 * 10.0, offset.x, 1e-9)
        assertEquals(0.0, offset.y, 1e-9)

        repeat(1000) { model.learnConfirmedTouch('g', key.centerX + 10.0, key.centerY + 10.0) }
        val clamped = model.offsetFor('g')
        assertEquals(0.25, clamped.x, 1e-9)
        assertEquals(0.25, clamped.y, 1e-9)
        // Rendered geometry never moves.
        assertEquals(key.centerX, qwerty.keyByChar.getValue('g').centerX, 0.0)
        assertEquals(key.centerY, qwerty.keyByChar.getValue('g').centerY, 0.0)
    }

    @Test
    fun clearingOffsetsRestoresZero() {
        val model = TouchModel(qwerty)
        val key = qwerty.keyByChar.getValue('a')
        model.learnConfirmedTouch('a', key.centerX + 2.0, key.centerY)
        assertTrue(abs(model.offsetFor('a').x) > 0.0)
        model.clear()
        assertEquals(0.0, model.offsetFor('a').x, 0.0)
    }
}
