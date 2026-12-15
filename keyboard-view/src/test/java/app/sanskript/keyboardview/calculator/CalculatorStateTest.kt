package app.sanskript.keyboardview.calculator

import app.sanskript.enginemath.calculator.CalculatorEngine
import app.sanskript.enginemath.calculator.CalculatorEngine.DisplayForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * Reducer tests for the bimanual calculator panel (CR-0005, docs/18 §12.0).
 * Covers ⇧ one-shot behavior, operator composition rules, memory registers,
 * history tape, S⇔D cycling and the =/↵ semantics the view depends on.
 */
class CalculatorStateTest {

    private fun typed(vararg keys: CalcKeyId): CalculatorState =
        keys.fold(CalculatorState()) { state, key -> state.onKey(key).first }

    private fun expression(vararg keys: CalcKeyId): String = typed(*keys).expression

    // -- core arithmetic ---------------------------------------------------

    @Test
    fun `two plus two equals four and records history`() {
        val state = typed(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS)
        assertEquals("4", state.expression)
        assertEquals(0, BigDecimal(4).compareTo((state.ans as CalculatorEngine.Val.Num).value.re))
        assertEquals(1, state.history.size)
        assertEquals("2+2", state.history[0].expression)
        assertTrue(state.awaitingNewNumber)
        assertNull(state.error)
    }

    @Test
    fun `digit after equals replaces the result`() {
        val state = typed(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS, CalcKeyId.D7)
        assertEquals("7", state.expression)
    }

    @Test
    fun `operator after equals continues from the result`() {
        val state = typed(
            CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS,
            CalcKeyId.TIMES, CalcKeyId.D3, CalcKeyId.EQUALS
        )
        assertEquals("12", state.expression)
    }

    @Test
    fun `enter inserts the result into the field and closes the panel`() {
        val (state, effect) = CalculatorState()
            .onKey(CalcKeyId.D2)
            .first.onKey(CalcKeyId.PLUS)
            .first.onKey(CalcKeyId.D3)
            .first.onKey(CalcKeyId.ENTER)
        assertTrue(effect is CalcEffect.InsertAndClose)
        assertEquals("5", (effect as CalcEffect.InsertAndClose).text)
        assertEquals(0, BigDecimal(5).compareTo((state.ans as CalculatorEngine.Val.Num).value.re))
    }

    @Test
    fun `enter on empty expression inserts the last answer`() {
        val seeded = CalculatorState()
            .onKey(CalcKeyId.D9)
            .first.onKey(CalcKeyId.ENTER)
            .first.reset()
            .copy(ans = CalculatorEngine.Val.Num(CalculatorEngine.CNum(BigDecimal(9), BigDecimal.ZERO)))
        val (state, effect) = seeded.onKey(CalcKeyId.ENTER)
        assertTrue(effect is CalcEffect.InsertAndClose)
        assertEquals("9", (effect as CalcEffect.InsertAndClose).text)
        assertEquals(0, BigDecimal(9).compareTo((state.ans as CalculatorEngine.Val.Num).value.re))
    }

    @Test
    fun `division by zero surfaces an engine error state`() {
        val state = typed(CalcKeyId.D5, CalcKeyId.DIVIDE, CalcKeyId.D0, CalcKeyId.EQUALS)
        assertTrue(state.error != null)
        assertEquals(CalculatorEngine.ErrorCode.DIVIDE_BY_ZERO, state.error?.code)
        // The failing expression stays on screen so the caret can point at the problem.
        assertEquals("5÷0", state.expression)
    }

    // -- ⇧ one-shot layer --------------------------------------------------

    @Test
    fun `shift swaps the left flank to the secondary layer`() {
        assertEquals(CalcKeyId.SQUARE, CalcKeyId.PAREN_OPEN.resolve(shiftLatched = true))
        assertEquals(CalcKeyId.RECIPROCAL, CalcKeyId.PLUS_MINUS.resolve(shiftLatched = true))
        assertEquals(CalcKeyId.CUBE, CalcKeyId.MINUS.resolve(shiftLatched = true))
        assertEquals(CalcKeyId.YROOT, CalcKeyId.CARET.resolve(shiftLatched = true))
        assertEquals(CalcKeyId.CBRT, CalcKeyId.PLUS.resolve(shiftLatched = true))
        assertEquals(CalcKeyId.ABS, CalcKeyId.SQRT.resolve(shiftLatched = true))
        // No swap on the numpad, right zone or toggles.
        assertNull(CalcKeyId.D5.shiftSwap)
        assertNull(CalcKeyId.EQUALS.shiftSwap)
        assertNull(CalcKeyId.SHIFT.shiftSwap)
        assertEquals(CalcKeyId.D5, CalcKeyId.D5.resolve(shiftLatched = true))
    }

    @Test
    fun `shift layer is one shot - reverts after the next key`() {
        val shiftThenSquare = CalculatorState().onKey(CalcKeyId.SHIFT).first
        assertTrue(shiftThenSquare.shiftLatched)
        val afterSquare = shiftThenSquare.onKey(CalcKeyId.SQUARE).first
        assertFalse("⇧ must unlatch after a secondary key", afterSquare.shiftLatched)
        assertEquals("^2", afterSquare.expression)
    }

    @Test
    fun `shift does not unlatch on the fn toggle`() {
        val state = CalculatorState()
            .onKey(CalcKeyId.SHIFT).first
            .onKey(CalcKeyId.FN).first
        assertTrue(state.shiftLatched)
        assertEquals(CalcDrawerPage.MATH, state.drawerPage)
    }

    @Test
    fun `secondary keys compose into an evaluatable expression`() {
        // 5 x² = 25 through the ⇧ flank.
        val state = typed(CalcKeyId.D5, CalcKeyId.SHIFT, CalcKeyId.SQUARE, CalcKeyId.EQUALS)
        assertEquals("25", state.expression)
    }

    // -- operator composition ---------------------------------------------

    @Test
    fun `trailing operator is replaced by the next operator`() {
        assertEquals("2×", expression(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.TIMES))
    }

    @Test
    fun `unary minus is allowed after an operator`() {
        assertEquals("5×−3", expression(CalcKeyId.D5, CalcKeyId.TIMES, CalcKeyId.MINUS, CalcKeyId.D3))
    }

    @Test
    fun `leading multiply is rejected but leading minus is unary`() {
        assertEquals("", expression(CalcKeyId.TIMES))
        assertEquals("−", expression(CalcKeyId.MINUS))
    }

    @Test
    fun `implicit multiplication is explicit before operand-start tokens`() {
        // 2 ( 3 ) → 2×(3): nothing is silently multiplied.
        val state = typed(CalcKeyId.D2, CalcKeyId.PAREN_OPEN, CalcKeyId.D3, CalcKeyId.PAREN_CLOSE)
        assertEquals("2×(3)", state.expression)
        assertEquals("6", state.liveResult().value?.let { CalculatorEngine.format(it) })
    }

    @Test
    fun `percent is a postfix operator`() {
        val state = typed(CalcKeyId.D2, CalcKeyId.D0, CalcKeyId.PERCENT, CalcKeyId.EQUALS)
        assertEquals("0.2", state.expression)
    }

    @Test
    fun `backspace removes whole function tokens`() {
        val state = typed(CalcKeyId.D5, CalcKeyId.TIMES, CalcKeyId.SQRT, CalcKeyId.BACKSPACE)
        assertEquals("5×", state.expression)
    }

    // -- memory registers ---------------------------------------------------

    @Test
    fun `memory round trip - M+ then MR after clear`() {
        val stored = typed(CalcKeyId.D5, CalcKeyId.PLUS, CalcKeyId.D5, CalcKeyId.EQUALS)
        var state = stored
        state = state.onDrawerItem(
            CalcDrawerPage.MEMORY,
            CalcDrawerContent.items(CalcDrawerPage.MEMORY, state).first { it is CalcDrawerItem.MemoryAction && it.op == MemoryOp.ADD }
        ).first
        assertEquals(0, BigDecimal(10).compareTo(state.memory))
        state = state.onKey(CalcKeyId.CLEAR).first
        state = state.onDrawerItem(
            CalcDrawerPage.MEMORY,
            CalcDrawerContent.items(CalcDrawerPage.MEMORY, state).first { it is CalcDrawerItem.MemoryAction && it.op == MemoryOp.RECALL }
        ).first
        assertEquals("10", state.expression)
    }

    @Test
    fun `M-subtract subtracts the live result from memory`() {
        var state = CalculatorState().copy(memory = BigDecimal(10))
        state = state.onKey(CalcKeyId.D3).first
        state = state.onDrawerItem(
            CalcDrawerPage.MEMORY,
            CalcDrawerContent.items(CalcDrawerPage.MEMORY, state).first { it is CalcDrawerItem.MemoryAction && it.op == MemoryOp.SUBTRACT }
        ).first
        assertEquals(0, BigDecimal(7).compareTo(state.memory))
    }

    @Test
    fun `MC clears memory`() {
        var state = CalculatorState().copy(memory = BigDecimal(3))
        state = state.onDrawerItem(
            CalcDrawerPage.MEMORY,
            CalcDrawerContent.items(CalcDrawerPage.MEMORY, state).first { it is CalcDrawerItem.MemoryAction && it.op == MemoryOp.CLEAR }
        ).first
        assertNull(state.memory)
    }

    // -- history ------------------------------------------------------------

    @Test
    fun `history keeps newest first and is reusable`() {
        var state = typed(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS)
        state = state.onKey(CalcKeyId.D3).first
            .onKey(CalcKeyId.TIMES).first
            .onKey(CalcKeyId.D3).first
            .onKey(CalcKeyId.EQUALS).first
        assertEquals(2, state.history.size)
        assertEquals("3×3", state.history[0].expression)
        assertEquals("2+2", state.history[1].expression)

        // Tap a history row → inserts the recorded result into the expression.
        val items = CalcDrawerContent.items(CalcDrawerPage.HISTORY, state)
        val row = items.filterIsInstance<CalcDrawerItem.HistoryEntry>().first { it.index == 1 }
        val reused = state.onDrawerItem(CalcDrawerPage.HISTORY, row).first
        assertEquals("4", reused.expression)
    }

    @Test
    fun `long-pressing a history row restores its expression`() {
        var state = typed(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS)
        state = state.onKey(CalcKeyId.D5).first
        val items = CalcDrawerContent.items(CalcDrawerPage.HISTORY, state)
        val row = items.filterIsInstance<CalcDrawerItem.HistoryEntry>().first()
        val restored = state.onDrawerItem(CalcDrawerPage.HISTORY, row, longPress = true).first
        assertEquals("2+2", restored.expression)
    }

    @Test
    fun `reset clears everything including memory and history`() {
        val state = typed(CalcKeyId.D2, CalcKeyId.PLUS, CalcKeyId.D2, CalcKeyId.EQUALS)
            .onDrawerItem(
                CalcDrawerPage.MEMORY,
                CalcDrawerContent.items(CalcDrawerPage.MEMORY, CalculatorState())
                    .first { it is CalcDrawerItem.MemoryAction && it.op == MemoryOp.ADD }
            ).first
        val cleared = state.reset()
        assertEquals(CalculatorState(random = state.random), cleared)
    }

    // -- S⇔D and display forms ----------------------------------------------

    @Test
    fun `S-and-D cycles decimal to fraction and back`() {
        var state = typed(CalcKeyId.D0, CalcKeyId.DOT, CalcKeyId.D5, CalcKeyId.EQUALS)
        assertEquals("0.5", state.expression)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals(DisplayForm.IMPROPER_FRACTION, state.displayForm)
        assertEquals("1/2", state.expression)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals(DisplayForm.DECIMAL, state.displayForm)
        assertEquals("0.5", state.expression)
    }

    @Test
    fun `fraction display form handles thirds`() {
        // 1/3 has exactly two forms (the engine normalizes "0 1/3" to "1/3").
        var state = typed(CalcKeyId.D1, CalcKeyId.DIVIDE, CalcKeyId.D3, CalcKeyId.EQUALS)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals("1/3", state.expression)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals("0.333333333333", state.expression)
    }

    @Test
    fun `improper fractions cycle to mixed numbers when a whole part exists`() {
        // 4/3 has all three forms: decimal → improper → mixed → decimal.
        var state = typed(CalcKeyId.D4, CalcKeyId.DIVIDE, CalcKeyId.D3, CalcKeyId.EQUALS)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals("4/3", state.expression)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals("1 1/3", state.expression)
        state = state.onKey(CalcKeyId.SD).first
        assertEquals("1.33333333333", state.expression) // 12 significant digits
    }

    @Test
    fun `mixed number entry through the Frac page evaluates`() {
        val frac = CalcDrawerContent.items(CalcDrawerPage.FRAC, CalculatorState())
        val mixedSep = frac.filterIsInstance<CalcDrawerItem.Token>().first { it.label == "a b/c" }
        val over = frac.filterIsInstance<CalcDrawerItem.Token>().first { it.label == "a/b" }
        var state = CalculatorState()
            .onKey(CalcKeyId.D1).first
            .onDrawerItem(CalcDrawerPage.FRAC, mixedSep).first
            .onKey(CalcKeyId.D1).first
            .onDrawerItem(CalcDrawerPage.FRAC, over).first
            .onKey(CalcKeyId.D2).first
        assertEquals("1 1/2", state.expression)
        assertEquals("1.5", state.liveResult().value?.let { CalculatorEngine.format(it) })
    }

    // -- DEG/RAD, base-N, rand ----------------------------------------------

    @Test
    fun `angle chip toggles degrees and radians`() {
        val state = CalculatorState()
            .onDrawerItem(CalcDrawerPage.MATH, CalcDrawerItem.AngleChip).first
        assertFalse(state.degrees)
        val back = state.onDrawerItem(CalcDrawerPage.MATH, CalcDrawerItem.AngleChip).first
        assertTrue(back.degrees)
    }

    @Test
    fun `sine of 30 degrees through the drawer`() {
        var state = CalculatorState()
        state = state.onDrawerItem(CalcDrawerPage.TRIG, CalcDrawerItem.Token("sin", "sin(")).first
        state = state.onKey(CalcKeyId.D3).first
            .onKey(CalcKeyId.D0).first
            .onKey(CalcKeyId.PAREN_CLOSE).first
        val value = state.liveResult().value
        assertEquals("0.5", value?.let { CalculatorEngine.format(it) })
    }

    @Test
    fun `hex radix renders equals results in base 16`() {
        var chained = CalculatorState().onDrawerItem(CalcDrawerPage.PROG, CalcDrawerItem.BaseChip(16, "HEX")).first
        chained = chained.onKey(CalcKeyId.D2).first
            .onKey(CalcKeyId.D5).first
            .onKey(CalcKeyId.D5).first
            .onKey(CalcKeyId.EQUALS).first
        assertEquals("0xFF", chained.expression)
    }

    @Test
    fun `rand with an injected source is deterministic`() {
        var state = CalculatorState(random = { 0.25 })
        state = state.onKey(CalcKeyId.RAND).first
        assertEquals("0.25", state.liveResult().value?.let { CalculatorEngine.format(it) })
    }

    // -- drawer plumbing ----------------------------------------------------

    @Test
    fun `fn opens the math page and tapping fn again closes it`() {
        var state = CalculatorState().onKey(CalcKeyId.FN).first
        assertEquals(CalcDrawerPage.MATH, state.drawerPage)
        state = state.onKey(CalcKeyId.FN).first
        assertNull(state.drawerPage)
    }

    @Test
    fun `every drawer token inserts without corrupting the expression`() {
        var state = CalculatorState()
        for (page in CalcDrawerPage.entries) {
            for (item in CalcDrawerContent.items(page, state)) {
                if (item is CalcDrawerItem.Token && item.token != ",") {
                    state = state.onDrawerItem(page, item).first
                    assertNull("token ${item.token} produced an error", state.error)
                }
            }
        }
        assertTrue(state.expression.isNotEmpty())
    }

    @Test
    fun `precision and rounding drawer choices affect displayed results`() {
        var state = CalculatorState(expression = "1÷3")
        val precision = CalcDrawerContent.items(CalcDrawerPage.SET, state)
            .filterIsInstance<CalcDrawerItem.PrecisionChip>().first { it.digits == 6 }
        state = state.onDrawerItem(CalcDrawerPage.SET, precision).first
        assertEquals("0.333333", state.format(state.liveResult().value))

        state = state.copy(expression = "round(2.5)")
        val halfEven = CalcDrawerContent.items(CalcDrawerPage.SET, state)
            .filterIsInstance<CalcDrawerItem.RoundingChip>().first { it.mode == java.math.RoundingMode.HALF_EVEN }
        state = state.onDrawerItem(CalcDrawerPage.SET, halfEven).first
        assertEquals("2", state.format(state.liveResult().value))
        val halfUp = CalcDrawerContent.items(CalcDrawerPage.SET, state)
            .filterIsInstance<CalcDrawerItem.RoundingChip>().first { it.mode == java.math.RoundingMode.HALF_UP }
        state = state.onDrawerItem(CalcDrawerPage.SET, halfUp).first
        assertEquals("3", state.format(state.liveResult().value))
    }

    @Test
    fun `ans recall preserves a typed vector result`() {
        val vector = CalculatorEngine.evaluate("[1,2]")
        val state = CalculatorState().copy(ans = vector).onKey(CalcKeyId.ANS).first
        assertEquals("[1, 2]", state.liveResult().value?.let(CalculatorEngine::format))
        val evaluated = state.onKey(CalcKeyId.EQUALS).first
        assertEquals(vector, evaluated.ans)
        assertEquals("[1, 2]", evaluated.expression)
    }
}
