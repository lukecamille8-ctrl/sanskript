package app.sanskript.keyboardview.calculator

import app.sanskript.keyboardview.calculator.ScientificCalculator.AngleMode.DEGREES
import app.sanskript.keyboardview.calculator.ScientificCalculator.AngleMode.RADIANS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

/**
 * Golden-file tests for the deterministic calculator grammar (docs/23 §9: expression →
 * exact expected decimal string, no LLM arithmetic).
 */
class ScientificCalculatorTest {

    private fun eval(
        expression: String,
        mode: ScientificCalculator.AngleMode = DEGREES,
        ans: BigDecimal = BigDecimal.ZERO
    ): String = ScientificCalculator.format(
        ScientificCalculator.evaluate(expression, mode, ans)
    )

    @Test
    fun precedenceAndAssociativity() {
        assertEquals("14", eval("2+3*4"))
        assertEquals("20", eval("(2+3)*4"))
        assertEquals("2.5", eval("10/4"))
        assertEquals("1024", eval("2^10"))
        assertEquals("512", eval("2^3^2")) // right-assoc: 2^(3^2) = 2^9
        assertEquals("0.5", eval("2^-1"))
        assertEquals("100", eval("-(10*-10)"))
        assertEquals("7", eval("2+2*3-1"))
        assertEquals("1", eval("50*2-99"))
    }

    @Test
    fun percentIsContextSensitive() {
        assertEquals("55", eval("50+10%")) // 50 + 50*0.10
        assertEquals("45", eval("50-10%")) // 50 - 50*0.10
        assertEquals("20", eval("200×10%")) // 200 * 0.10
        assertEquals("2000", eval("200÷10%")) // 200 / 0.10
        assertEquals("0.1", eval("10%")) // standalone
        assertEquals("60", eval("50+10%+5"))
        assertEquals("0.2", eval("10%×2"))
    }

    @Test
    fun trigonometryGolden() {
        assertEquals("0.5", eval("sin(30)"))
        assertEquals("0", eval("sin(180)"))
        assertEquals("0", eval("cos(90)"))
        assertEquals("1", eval("cos(0)"))
        assertEquals("30", eval("asin(0.5)"))
        assertEquals("45", eval("atan(1)"))
        assertEquals("0.5", eval("sin(pi÷6)", mode = RADIANS))
        assertEquals("1", eval("tan(pi÷4)", mode = RADIANS))
    }

    @Test
    fun logsRootsPowers() {
        assertEquals("2", eval("log(100)"))
        assertEquals("1", eval("ln(e)"))
        assertEquals("3", eval("√9"))
        assertEquals("9", eval("√9^2")) // √ binds before ^
        assertEquals("2", eval("√(2×2)"))
        assertEquals("6", eval("√9×2"))
        assertEquals("5", eval("abs(2-7)"))
    }

    @Test
    fun constantsAndFactorial() {
        assertEquals("3.14159265359", eval("π"))
        assertEquals("2.71828182846", eval("e"))
        assertEquals("120", eval("5!"))
        assertEquals("1", eval("0!"))
        assertEquals("720", eval("(3!)!"))
        assertEquals("3.14159265359", eval("pi"))
    }

    @Test
    fun ansTokenAndChaining() {
        val ans = ScientificCalculator.evaluate("6×7")
        assertEquals("42", ScientificCalculator.format(ans))
        assertEquals("84", eval("ans×2", ans = ans))
    }

    @Test
    fun displayFormattingStripsNoise() {
        // 34-digit engine noise must not leak into the display.
        assertEquals("0.5", eval("1÷2"))
        assertEquals("14", eval("2×7"))
        assertEquals("0.333333333333", eval("1÷3"))
    }

    @Test
    fun errorsAreExplicit() {
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("2+") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("()") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("sin") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("1÷0") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("2.5.1") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("log(0)") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("√-4") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("(-8)^0.5") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("hello") }
        assertThrows(ScientificCalculator.EvaluationException::class.java) { eval("") }
    }
}
