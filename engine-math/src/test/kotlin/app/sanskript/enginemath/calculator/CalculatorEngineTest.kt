package app.sanskript.enginemath.calculator

import app.sanskript.enginemath.calculator.CalculatorEngine.CNum
import app.sanskript.enginemath.calculator.CalculatorEngine.AngleMode.DEGREES
import app.sanskript.enginemath.calculator.CalculatorEngine.AngleMode.RADIANS
import app.sanskript.enginemath.calculator.CalculatorEngine.DisplayForm.DECIMAL
import app.sanskript.enginemath.calculator.CalculatorEngine.DisplayForm.IMPROPER_FRACTION
import app.sanskript.enginemath.calculator.CalculatorEngine.DisplayForm.MIXED_NUMBER
import app.sanskript.enginemath.calculator.CalculatorEngine.ErrorCode.DOMAIN
import app.sanskript.enginemath.calculator.CalculatorEngine.ErrorCode.SYNTAX
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.random.Random

/**
 * Golden-file tests for the deterministic calculator grammar (docs/23 §9: expression →
 * exact expected string, no LLM arithmetic). CR-0005 extended the surface — complex
 * values, multi-argument functions, infix `mod`/bitwise words, radix and mixed-number
 * literals, statistics, fractions/radix display — all pinned here.
 */
class CalculatorEngineTest {

    private fun eval(
        expression: String,
        mode: CalculatorEngine.AngleMode = DEGREES,
        ans: BigDecimal = BigDecimal.ZERO,
        random: () -> Double = { 0.5 }
    ): String = CalculatorEngine.format(
        CalculatorEngine.evaluate(expression, mode, CalculatorEngine.Val.Num(CNum(ans, BigDecimal.ZERO)), random)
    )

    private fun code(expression: String): CalculatorEngine.ErrorCode = try {
        CalculatorEngine.evaluate(expression)
        throw AssertionError("Expected failure for '$expression'")
    } catch (e: CalculatorEngine.EvaluationException) {
        e.code
    }

    // ------------------------------------------------------------------
    // Core grammar (pinned behavior from the CR-0004 engine)
    // ------------------------------------------------------------------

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
        val ans = CalculatorEngine.evaluateReal("6×7")
        assertEquals("42", CalculatorEngine.format(ans))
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
        assertEquals(SYNTAX, code("2+"))
        assertEquals(SYNTAX, code("()"))
        assertEquals(SYNTAX, code("sin"))
        assertEquals(CalculatorEngine.ErrorCode.DIVIDE_BY_ZERO, code("1÷0"))
        assertEquals(SYNTAX, code("2.5.1"))
        assertEquals(DOMAIN, code("log(0)"))
        assertEquals(CalculatorEngine.ErrorCode.UNKNOWN_TOKEN, code("hello"))
        assertEquals(SYNTAX, code(""))
    }

    // ------------------------------------------------------------------
    // CR-0005: constants, reciprocal/hyperbolic trig
    // ------------------------------------------------------------------

    @Test
    fun newConstants() {
        assertEquals("6.28318530718", eval("tau"))
        assertEquals("1.61803398875", eval("phi"))
        assertEquals("0.577215664902", eval("gamma"))
        // No implicit multiplication except the imaginary unit suffix (docs/23 §9).
        assertEquals(SYNTAX, code("2pi"))
    }

    @Test
    fun physicalConstants() {
        assertEquals("299792458", eval("c"))
        assertEquals("6.62607015E-34", eval("h"))
        assertEquals("6.6743E-11", eval("G"))
        assertEquals("6.02214076E+23", eval("NA"))
    }

    @Test
    fun reciprocalTrigGolden() {
        assertEquals("1.15470053838", eval("sec(30)")) // 1/cos(30)
        assertEquals("2", eval("csc(30)"))
        assertEquals("1.73205080757", eval("cot(30)"))
        assertEquals("60", eval("asec(2)"))
        assertEquals("30", eval("acsc(2)"))
        assertEquals("45", eval("acot(1)"))
        assertEquals("90", eval("acot(0)")) // principal (0, π): π/2
    }

    @Test
    fun reciprocalTrigPolesError() {
        assertEquals(DOMAIN, code("sec(90)"))
        assertEquals(DOMAIN, code("csc(180)"))
        assertEquals(DOMAIN, code("tan(90)"))
        assertEquals(DOMAIN, code("cot(0)"))
    }

    @Test
    fun hyperbolicGolden() {
        assertEquals("1.17520119364", eval("sinh(1)"))
        assertEquals("1.54308063482", eval("cosh(1)"))
        assertEquals("0.761594155956", eval("tanh(1)"))
        assertEquals("1", eval("asinh(sinh(1))"))
        assertEquals("0", eval("acosh(1)"))
        assertEquals("1", eval("atanh(tanh(1))"))
        assertEquals("0.648054273664", eval("sech(1)"))
        assertEquals("0.850918128239", eval("csch(1)"))
        assertEquals("1.3130352855", eval("coth(1)"))
    }

    @Test
    fun hyperbolicDomainErrors() {
        assertEquals(DOMAIN, code("acosh(0.5)"))
        assertEquals(DOMAIN, code("atanh(1)"))
        assertEquals(DOMAIN, code("asech(0)"))
        assertEquals(DOMAIN, code("csch(0)"))
        assertEquals(DOMAIN, code("coth(0)"))
        assertEquals(DOMAIN, code("acoth(1)"))
    }

    // ------------------------------------------------------------------
    // CR-0005: roots, rounding, combinatorics, number theory
    // ------------------------------------------------------------------

    @Test
    fun cubeRootsAndRounding() {
        assertEquals("2", eval("cbrt(8)"))
        assertEquals("-2", eval("cbrt(-8)")) // real cube root
        assertEquals("3", eval("root(27, 3)"))
        assertEquals("2", eval("root(8, 3)"))
        assertEquals("3", eval("round(2.5)")) // HALF_UP
        assertEquals("-3", eval("round(-2.5)")) // HALF_UP away from zero
        assertEquals("2", eval("floor(2.9)"))
        assertEquals("-3", eval("floor(-2.1)"))
        assertEquals("3", eval("ceil(2.1)"))
        assertEquals("2", eval("trunc(2.9)"))
        assertEquals("-2", eval("trunc(-2.9)"))
    }

    @Test
    fun combinatoricsGolden() {
        assertEquals("720", eval("nPr(6, 6)"))
        assertEquals("60", eval("nPr(5, 3)")) // 5·4·3
        assertEquals("10", eval("nCr(5, 2)"))
        assertEquals("1", eval("nCr(5, 0)"))
        assertEquals("252", eval("nCr(10, 5)"))
    }

    @Test
    fun numberTheoryGolden() {
        assertEquals("1", eval("10 mod 3"))
        assertEquals("-1", eval("-7 mod 3")) // remainder follows the dividend
        assertEquals("0", eval("9 mod 3"))
        assertEquals("6", eval("gcd(18, 42)"))
        assertEquals("1", eval("gcd(17, 9)"))
        assertEquals("126", eval("lcm(18, 42)"))
        assertEquals("4", eval("gcd(12, 18 mod 10)")) // gcd(12, 8) — words compose with grammar
    }

    @Test
    fun randomIsInjected() {
        // rand() in [0,1): seeded supplier 0.5 → 0.5
        assertEquals("0.5", eval("rand()"))
        // rand(a,b) inclusive integers: lo + floor(r·span)
        assertEquals("6", eval("rand(1, 10)", random = { 0.5 }))
        assertEquals("1", eval("rand(1, 10)", random = { 0.0 }))
        assertEquals("10", eval("rand(1, 10)", random = { 0.999999 }))
    }

    @Test
    fun angleConversionFunctions() {
        assertEquals("90", eval("deg(pi÷2)", mode = RADIANS))
        assertEquals("1.57079632679", eval("rad(90)"))
        assertEquals("3.14159265359", eval("rad(180)"))
    }

    // ------------------------------------------------------------------
    // CR-0005: bitwise / programmer mode
    // ------------------------------------------------------------------

    @Test
    fun bitwiseWordsGolden() {
        assertEquals("2", eval("6 and 3")) // 110 ∧ 011 = 010
        assertEquals("7", eval("6 or 3"))
        assertEquals("5", eval("6 xor 3"))
        assertEquals("-7", eval("not(6)")) // ~6
        assertEquals("24", eval("3 shl 3"))
        assertEquals("3", eval("24 shr 3"))
        assertEquals("4", eval("12 and 10 or 3 xor 2 shr 1")) // left-assoc: (((12∧10)∨3)⊕2)>>1
    }

    @Test
    fun radixLiterals() {
        assertEquals("255", eval("0xFF"))
        assertEquals("255", eval("0xff"))
        assertEquals("5", eval("0b101"))
        assertEquals("8", eval("0o10"))
        assertEquals("65", eval("0x41"))
    }

    @Test
    fun bitwiseNeedsIntegers() {
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("6.5 and 3"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("3 shl 64"))
        assertEquals(CalculatorEngine.ErrorCode.NEEDS_REAL, code("(1+2i) and 3"))
    }

    // ------------------------------------------------------------------
    // CR-0005: statistics over comma lists
    // ------------------------------------------------------------------

    @Test
    fun statisticsGolden() {
        assertEquals("10", eval("sum(1, 2, 3, 4)"))
        assertEquals("4", eval("count(1, 2, 3, 4)"))
        assertEquals("2.5", eval("mean(1, 2, 3, 4)"))
        assertEquals("2.5", eval("median(1, 2, 3, 4)"))
        assertEquals("3", eval("median(4, 1, 3, 2, 5)"))
        assertEquals("2", eval("mode(4, 2, 2, 3, 1)")) // ties → smallest
        assertEquals("1", eval("min(3, 1, 2)"))
        assertEquals("3", eval("max(3, 1, 2)"))
        assertEquals("2.1380899353", eval("stdev(2, 4, 4, 4, 5, 5, 7, 9)")) // sample, √(32/7)
        assertEquals("2", eval("stdevp(2, 4, 4, 4, 5, 5, 7, 9)")) // population, √4
        assertEquals("1", eval("var(1, 2, 3)"))
        assertEquals("0.666666666667", eval("varp(1, 2, 3)"))
        assertEquals("0", eval("stdevp(5, 5)"))
    }

    @Test
    fun statisticsNeedRealArguments() {
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("var(1)")) // sample needs ≥2
        assertEquals(CalculatorEngine.ErrorCode.NEEDS_REAL, code("mean(1, 2i)"))
    }

    // ------------------------------------------------------------------
    // CR-0005: complex numbers
    // ------------------------------------------------------------------

    @Test
    fun complexArithmeticGolden() {
        assertEquals("5+7i", eval("(2+3i)+(3+4i)"))
        assertEquals("-1-i", eval("(2+3i)-(3+4i)"))
        assertEquals("-5+10i", eval("(1+2i)*(3+4i)")) // (3−8) + (4+6)i
        assertEquals("i", eval("(1+i)÷(1-i)"))
        assertEquals("2i", eval("√-4")) // errata D-59
        assertEquals("3i", eval("3i")) // imaginary-unit suffix
        assertEquals("-4", eval("2i^2")) // postfix i binds before ^
    }

    @Test
    fun complexPartsGolden() {
        assertEquals("3", eval("re(3+4i)"))
        assertEquals("4", eval("im(3+4i)"))
        assertEquals("5", eval("abs(3+4i)"))
        assertEquals("3-4i", eval("conj(3+4i)"))
        assertEquals("0.927295218002", eval("arg(3+4i)", mode = RADIANS))
    }

    @Test
    fun complexFunctionsGolden() {
        assertEquals("1.17520119364i", eval("sin(i)", mode = RADIANS)) // i·sinh(1)
        assertEquals("-1", eval("i^2", mode = RADIANS))
        assertEquals("2.71828182846", eval("e^1", mode = RADIANS))
        // Out-of-domain REAL inverse trig stays an explicit domain error (docs/25);
        // complex inputs use the complex branch instead.
        assertEquals(DOMAIN, code("asin(2)"))
        val complexInverse = CalculatorEngine.evaluate("asin(2i)", RADIANS)
        assertEquals("1.44363547518i", CalculatorEngine.format(complexInverse))
    }

    @Test
    fun letterRunsStayWords() {
        // A letter run is a word: 'i' only multiplies when it stands alone.
        assertEquals(SYNTAX, code("2in"))
    }

    // ------------------------------------------------------------------
    // CR-0005: mixed numbers and fractions display (S⇔D)
    // ------------------------------------------------------------------

    @Test
    fun mixedNumberLiterals() {
        assertEquals("1.66666666667", eval("1 2/3")) // 1 + 2/3
        assertEquals("-2.75", eval("-1 7/4")) // -(1 + 7/4)
        assertEquals("3.5", eval("2 6/4")) // 2 + 6/4
        assertEquals(SYNTAX, code("1 2")) // fraction part required
    }

    @Test
    fun fractionDisplayForms() {
        val value = CNum(BigDecimal("2.75"), BigDecimal.ZERO)
        assertEquals("2.75", CalculatorEngine.format(value, DECIMAL))
        assertEquals("11/4", CalculatorEngine.format(value, IMPROPER_FRACTION))
        assertEquals("2 3/4", CalculatorEngine.format(value, MIXED_NUMBER))
        assertEquals("-11/4", CalculatorEngine.format(CNum(BigDecimal("-2.75"), BigDecimal.ZERO), IMPROPER_FRACTION))
        assertEquals("-2 3/4", CalculatorEngine.format(CNum(BigDecimal("-2.75"), BigDecimal.ZERO), MIXED_NUMBER))
    }

    @Test
    fun fractionDisplayRoundsThenRationalizes() {
        // 1/3 at display precision is 0.333333333333; rationalization must recover 1/3.
        val third = CalculatorEngine.evaluateReal("1÷3")
        assertEquals("1/3", CalculatorEngine.format(third, IMPROPER_FRACTION))
        assertEquals("2/3", CalculatorEngine.format(CalculatorEngine.evaluateReal("2÷3"), IMPROPER_FRACTION))
        // √2 has no small-denominator fraction → stays decimal.
        val root2 = CalculatorEngine.evaluateReal("√2")
        assertEquals("1.41421356237", CalculatorEngine.format(root2, IMPROPER_FRACTION))
    }

    @Test
    fun integerResultsStayPlainInAllForms() {
        val four = CalculatorEngine.evaluateReal("2×2")
        assertEquals("4", CalculatorEngine.format(four, IMPROPER_FRACTION))
        assertEquals("4", CalculatorEngine.format(four, MIXED_NUMBER))
    }

    // ------------------------------------------------------------------
    // CR-0005: radix display
    // ------------------------------------------------------------------

    @Test
    fun radixDisplay() {
        assertEquals("255", CalculatorEngine.format(CalculatorEngine.evaluateReal("0xFF"), radix = 10))
        assertEquals("FF", CalculatorEngine.format(CalculatorEngine.evaluateReal("255"), radix = 16))
        assertEquals("11111111", CalculatorEngine.format(CalculatorEngine.evaluateReal("255"), radix = 2))
        assertEquals("377", CalculatorEngine.format(CalculatorEngine.evaluateReal("255"), radix = 8))
        // Two's-complement 64-bit for negatives in non-decimal bases.
        assertEquals(
            "FFFFFFFFFFFFFFFF",
            CalculatorEngine.format(CalculatorEngine.evaluateReal("-1"), radix = 16)
        )
        // Non-integers keep decimal display.
        assertEquals("2.5", CalculatorEngine.format(CalculatorEngine.evaluateReal("2.5"), radix = 16))
    }

    // ------------------------------------------------------------------
    // Overflow & caret positions
    // ------------------------------------------------------------------

    @Test
    fun overflowIsExplicit() {
        assertEquals(CalculatorEngine.ErrorCode.OVERFLOW, code("10^1000"))
        assertEquals(CalculatorEngine.ErrorCode.OVERFLOW, code("2^2^30"))
    }

    @Test
    fun syntaxErrorsCarryCaretPositions() {
        val e = assertThrows(CalculatorEngine.EvaluationException::class.java) {
            CalculatorEngine.evaluate("2+*3")
        }
        assertEquals(2, e.position) // caret under '*'
        val e2 = assertThrows(CalculatorEngine.EvaluationException::class.java) {
            CalculatorEngine.evaluate("sin(")
        }
        assertTrue(e2.position >= 0)
    }

    @Test
    fun precisionAndRoundingAreConfigurable() {
        val third = CalculatorEngine.evaluateReal("1÷3")
        assertEquals("0.3333333333", CalculatorEngine.format(third, precision = 10))
        assertEquals("0.34", CalculatorEngine.format(
            CalculatorEngine.evaluateReal("1÷3"),
            precision = 2,
            rounding = java.math.RoundingMode.UP
        ))
    }

    private fun real(expression: String): Double =
        ((CalculatorEngine.evaluate(expression) as CalculatorEngine.Val.Num).value).re.toDouble()

    @Test
    fun typedVectorAndMatrixLiteralsRoundTrip() {
        assertEquals("[1, 2, 3]", eval("[1,2,3]"))
        assertEquals("[1, 2; 3, 4]", eval("[1,2;3,4]"))
        assertEquals("[4, 6]", eval("[1,2]+[3,4]"))
        assertEquals("[1, 2; 3, 4]", CalculatorEngine.format(CalculatorEngine.evaluate(eval("[1,2;3,4]"))))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("[1,2]+[3,4,5]"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("[1,2;3,4]+[1,2,3;4,5,6]"))
    }

    @Test
    fun matrixAndVectorOperations() {
        assertEquals("-2", eval("det([1,2;3,4])"))
        assertEquals("[1, 3; 2, 4]", eval("transpose([1,2;3,4])"))
        assertEquals("[-2, 1; 1.5, -0.5]", eval("inv([1,2;3,4])"))
        assertEquals("[19, 22; 43, 50]", eval("[1,2;3,4]×[5,6;7,8]"))
        assertEquals("[17, 39]", eval("[1,2;3,4]×[5,6]"))
        assertEquals("[7, 10]", eval("[1,2]×[1,2;3,4]"))
        assertEquals("32", eval("dot([1,2,3],[4,5,6])"))
        assertEquals("[-3, 6, -3]", eval("cross([1,2,3],[4,5,6])"))
        assertEquals("5", eval("norm([3,4])"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("det([1,2,3])"))
        assertEquals(CalculatorEngine.ErrorCode.DOMAIN, code("inv([1,2;2,4])"))
    }

    @Test
    fun numericalCalculusAndRootFinding() {
        assertEquals(6.0, real("deriv(x^2,3)"), 1e-6)
        assertEquals(9.0, real("int(x^2,0,3)"), 1e-8)
        assertEquals("5050", eval("Σ(x,1,100)"))
        assertEquals("120", eval("∏(x,1,5)"))
        assertEquals("0", eval("Σ(x,5,3)"))
        assertEquals("1", eval("∏(x,5,3)"))
        assertEquals(2.0, real("solve(x^2−4,1,3)"), 1e-9)
        assertEquals(CalculatorEngine.ErrorCode.DOMAIN, code("solve(x^2+1,-1,1)"))
    }

    @Test
    fun polynomialAndLinearSolvers() {
        assertEquals("[-2, 2]", eval("roots(1,0,-4)"))
        assertEquals("[-1, 1]", eval("roots(1,0,-1)"))
        assertEquals("[0.8, 1.4]", eval("linsolve([2,1;1,3],[3,5])"))
        assertEquals(CalculatorEngine.ErrorCode.DOMAIN, code("linsolve([1,2;2,4],[3,6])"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("linsolve([1,2;3,4],[1])"))
    }

    @Test
    fun vectorStatisticsRegressionAndPercentageChange() {
        assertEquals("6", eval("sum([1,2,3])"))
        assertEquals("2", eval("mean([1,2,3])"))
        assertEquals("2", eval("median([1,2,3])"))
        assertEquals("2", eval("mode([1,2,2,3])"))
        assertEquals("[2, 0]", eval("linreg([1,2,3],[2,4,6])"))
        assertEquals("1", eval("corr([1,2,3],[2,4,6])"))
        assertEquals("50", eval("pchg(100,150)"))
        assertEquals("-50", eval("pchg(100,50)"))
        assertEquals(CalculatorEngine.ErrorCode.DOMAIN, code("pchg(0,1)"))
    }

    @Test
    fun financialFunctionsUsePercentPerPeriod() {
        assertEquals("100", eval("si(1000,5,2)"))
        assertEquals("1102.5", eval("fv(1000,5,2)"))
        assertEquals("1000", eval("pv(1102.5,5,2)"))
        assertEquals(100000.0, real("fv(100000,0,12)"), 1e-8)
        assertEquals(100000.0, real("pv(100000,0,0)"), 1e-8)
        assertEquals(100000.0 / 12.0, real("pmt(100000,0,12)"), 1e-8)
        assertEquals(13.0662386292, real("irr(-100,60,60)"), 1e-5)
        assertTrue(real("npv(10,-100,60,60)") > 4.0)
        assertTrue(real("bal(100000,1,12,1)") < 100000.0)
        assertEquals(CalculatorEngine.ErrorCode.DOMAIN, code("irr(-100,-50,-10)"))
    }

    @Test
    fun dimensionalUnitConversionsAndErrorPositions() {
        assertEquals("0.621371192237", eval("convert(1,km,mi)"))
        assertEquals("212", eval("convert(100,celsius,fahrenheit)"))
        assertEquals("1.024", eval("convert(1,kib,kb)"))
        assertEquals("1000", eval("convert(1,km,m)"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("convert(1,km,kg)"))
        assertEquals(CalculatorEngine.ErrorCode.UNKNOWN_TOKEN, code("convert(1,furlong,m)"))
        val error = assertThrows(CalculatorEngine.EvaluationException::class.java) {
            CalculatorEngine.evaluate("convert(1,furlong,m)")
        }
        assertEquals(10, error.position)
        assertEquals(CalculatorEngine.ErrorCode.SYNTAX, code("(1+2"))
    }

    @Test
    fun everySupportedUnitDimensionHasAConversionPath() {
        assertEquals(1000.0, real("convert(1,kg,g)"), 1e-9)
        assertEquals(16.6666666667, real("convert(60,kph,mps)"), 1e-8)
        assertEquals(1_000_000.0, real("convert(1,km2,m2)"), 1e-6)
        assertEquals(0.001, real("convert(1,l,m3)"), 1e-12)
        assertEquals(100.0, real("convert(1,bar,kpa)"), 1e-9)
        assertEquals(3600.0, real("convert(1,kwh,kj)"), 1e-8)
        assertEquals(1000.0, real("convert(1,kw,w)"), 1e-9)
        assertEquals(60.0, real("convert(1,h,min)"), 1e-9)
        assertEquals(Math.PI, real("convert(180,deg,rad)"), 1e-12)
    }

    @Test
    fun expandedPhysicalConstantsParseAsScalars() {
        assertEquals(299_792_458.0, real("c"), 0.0)
        assertEquals(6.62607015e-34, real("h"), 1e-45)
        assertEquals(6.67430e-11, real("G"), 1e-22)
        assertEquals(6.02214076e23, real("NA"), 1e10)
        assertEquals(0.577215664902, real("γ"), 1e-12)
    }

    @Test
    fun selectedRoundingModeAndUnderflowAreExplicit() {
        assertEquals("2", CalculatorEngine.format(CalculatorEngine.evaluate("round(2.5)", rounding = java.math.RoundingMode.HALF_EVEN)))
        assertEquals("3", CalculatorEngine.format(CalculatorEngine.evaluate("round(2.5)", rounding = java.math.RoundingMode.HALF_UP)))
        assertEquals(CalculatorEngine.ErrorCode.UNDERFLOW, code("exp(-1000)"))
        assertEquals(CalculatorEngine.ErrorCode.UNDERFLOW, code("10^-10000"))
        assertEquals("0", eval("deriv(5,3)"))
        assertEquals("0", eval("int(x,2,2)"))
        assertEquals("6.28318530718", eval("τ"))
        assertEquals("1.61803398875", eval("φ"))
    }

    @Test
    fun combinatoricsAndIntegerUtilitiesAreBoundedAndExact() {
        assertEquals("20", eval("nPr(5,2)"))
        assertEquals("10", eval("nCr(5,2)"))
        assertEquals("1", eval("nCr(5,0)"))
        assertEquals("6", eval("gcd(-54,24)"))
        assertEquals("216", eval("lcm(-54,24)"))
        assertEquals("0", eval("lcm(0,24)"))
        assertEquals("0", eval("lcm(0,0)"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("nCr(5,1.5)"))
        assertEquals(CalculatorEngine.ErrorCode.ARGUMENT, code("nPr(4,5)"))
    }

    @Test
    fun unicodeOperatorsParseDirectly() {
        // Display operators must not shift caret positions (no normalization rewrite).
        val e = assertThrows(CalculatorEngine.EvaluationException::class.java) {
            CalculatorEngine.evaluate("2×÷3")
        }
        assertEquals(2, e.position)
        assertEquals("6", eval("2×3"))
        assertEquals("1.5", eval("3÷2"))
        assertEquals("1", eval("3−2"))
    }
}
