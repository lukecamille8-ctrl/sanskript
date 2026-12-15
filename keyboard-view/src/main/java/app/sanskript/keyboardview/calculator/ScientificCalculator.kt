package app.sanskript.keyboardview.calculator

import java.math.BigDecimal
import java.math.MathContext

/**
 * Deterministic scientific calculator engine (TL01/MF01, docs/23 §9).
 *
 * Recursive-descent grammar with the standard precedence:
 * `expr := term (('+'|'-') term)*` · `term := factor (('*'|'/') factor)*` ·
 * `factor := unary ('^' factor)?` (right-assoc) · `unary := ('+'|'-') unary | postfix` ·
 * `postfix := primary ('!' | '%')*` · `primary := NUMBER | CONSTANT | FUNC '(' expr ')' |
 * FUNC operand | '(' expr ')'`.
 *
 * Arithmetic uses [BigDecimal] with a fixed 34-significant-digit [MathContext] so results are
 * reproducible and free of float error; transcendentals (sin, ln, …) are computed in double,
 * re-wrapped, then display-rounded by [format].
 *
 * Percent is context-sensitive per spec: `50 + 10%` = `50 + 50·0.10` (= 55),
 * `200 × 10%` = `200·0.10` (= 20), a standalone `x%` = `x/100`.
 *
 * Never routes through any LLM/network — pure local arithmetic.
 */
object ScientificCalculator {

    /** Angle interpretation for trigonometric functions. */
    enum class AngleMode { DEGREES, RADIANS }

    /** Thrown for malformed expressions or mathematically undefined results. */
    class EvaluationException(message: String) : Exception(message)

    private val MATH_CONTEXT = MathContext(34)
    private val DISPLAY_CONTEXT = MathContext(12)

    // 34-significant-digit constants (no java.math constant exists for these).
    private val PI = BigDecimal("3.141592653589793238462643383279503")
    private val E = BigDecimal("2.718281828459045235360287471352662")

    private val FUNCTIONS = setOf(
        "sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "sqrt", "abs"
    )
    private const val MAX_FACTORIAL = 999
    private val HUNDRED = BigDecimal(100)

    /**
     * Evaluates [expression] and returns the exact value. Input may use the keyboard's
     * display operators (`×`, `÷`, `−`, `√`, `π`), which are normalized first.
     *
     * @throws EvaluationException on syntax errors, unknown tokens, or undefined math.
     */
    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEGREES,
        ans: BigDecimal = BigDecimal.ZERO
    ): BigDecimal {
        val normalized = normalize(expression)
        if (normalized.isBlank()) throw EvaluationException("Empty expression")
        val parser = Parser(normalized, angleMode, ans)
        val value = parser.parseExpression()
        parser.expectEnd()
        return value
    }

    /**
     * Renders a value for the display: up to 12 significant digits (hides 34-digit engine
     * noise), trailing zeros stripped, scientific notation for extreme magnitudes.
     */
    fun format(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        val rounded = value.round(DISPLAY_CONTEXT).stripTrailingZeros()
        val abs = rounded.abs()
        val scientific = abs >= BigDecimal("1000000000000") || abs < BigDecimal("0.000000001")
        return if (scientific) rounded.toEngineeringString() else rounded.toPlainString()
    }

    /** Normalizes display operators and implicit constants to engine tokens. */
    private fun normalize(expression: String): String = expression
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("π", "(pi)")
        .replace("√", "sqrt")

    /** A parsed factor chain: value, whether it ends with `%`, and the pre-percent base. */
    private class Parsed(val value: BigDecimal, val endsWithPercent: Boolean, val percentBase: BigDecimal) {
        constructor(value: BigDecimal) : this(value, false, value)
    }

    private class Parser(
        private val input: String,
        private val angleMode: AngleMode,
        private val ans: BigDecimal
    ) {
        private var pos = 0

        fun parseExpression(): BigDecimal {
            var left = parseTerm().value
            while (peek() == '+' || peek() == '-') {
                val op = advance()
                val rightTerm = parseTerm()
                // Context-sensitive percent (docs/23 §9): in +/- context, a term ending in
                // `x%` means x/100 OF the accumulated left operand ("50 + 10%" = 55).
                val right = if (rightTerm.endsWithPercent) {
                    left.multiply(rightTerm.percentBase, MATH_CONTEXT).divide(HUNDRED, MATH_CONTEXT)
                } else {
                    rightTerm.value
                }
                left = if (op == '+') left.add(right, MATH_CONTEXT) else left.subtract(right, MATH_CONTEXT)
            }
            return left
        }

        private fun parseTerm(): Parsed {
            var current = parseFactor()
            var value = current.value
            var endsWithPercent = current.endsWithPercent
            var percentBase = current.percentBase
            while (peek() == '*' || peek() == '/') {
                val op = advance()
                val right = parseFactor()
                if (op == '*') {
                    value = value.multiply(right.value, MATH_CONTEXT)
                } else {
                    if (right.value.signum() == 0) throw EvaluationException("Division by zero")
                    value = value.divide(right.value, MATH_CONTEXT)
                }
                // The % no longer trails the term once the chain continues past it.
                endsWithPercent = false
                percentBase = value
            }
            return Parsed(value, endsWithPercent, percentBase)
        }

        private fun parseFactor(): Parsed {
            val base = parseUnary()
            if (peek() == '^') {
                advance()
                val exponent = parseFactor().value // right-assoc
                return Parsed(power(base.value, exponent))
            }
            return base
        }

        private fun parseUnary(): Parsed {
            when (peek()) {
                '-' -> {
                    advance()
                    return Parsed(parseUnary().value.negate())
                }
                '+' -> {
                    advance()
                    return parseUnary()
                }
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Parsed {
            var value = parsePrimary()
            var endsWithPercent = false
            var percentBase = value
            while (true) {
                when (peek()) {
                    '!' -> {
                        advance()
                        value = factorial(value)
                        endsWithPercent = false
                        percentBase = value
                    }
                    '%' -> {
                        advance()
                        percentBase = value
                        value = value.divide(HUNDRED, MATH_CONTEXT)
                        endsWithPercent = true
                    }
                    else -> return Parsed(value, endsWithPercent, percentBase)
                }
            }
        }

        private fun parsePrimary(): BigDecimal {
            skipWhitespace()
            val c = peek()
            when {
                c == '(' -> {
                    advance()
                    val value = parseExpression()
                    expect(')')
                    return value
                }
                c.isDigit() || c == '.' -> return parseNumber()
                c.isLetter() -> return parseWord()
            }
            throw EvaluationException("Unexpected '$c' at position $pos")
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            while (peek().isDigit() || peek() == '.') advance()
            val text = input.substring(start, pos)
            return try {
                BigDecimal(text)
            } catch (_: NumberFormatException) {
                throw EvaluationException("Malformed number '$text'")
            }
        }

        private fun parseWord(): BigDecimal {
            val start = pos
            while (peek().isLetter()) advance()
            return when (val word = input.substring(start, pos)) {
                "ans" -> ans
                "e" -> E
                "pi" -> PI
                else -> parseFunctionCall(word)
            }
        }

        private fun parseFunctionCall(word: String): BigDecimal {
            val name = word.lowercase()
            if (name !in FUNCTIONS) throw EvaluationException("Unknown '$word'")
            skipWhitespace()
            // Explicit parentheses (sin(x)) or an implicit operand (√9): both allowed.
            val argument: BigDecimal = if (peek() == '(') {
                advance()
                val value = parseExpression()
                expect(')')
                value
            } else {
                parseUnary().value
            }
            return applyFunction(name, argument)
        }

        private fun applyFunction(name: String, argument: BigDecimal): BigDecimal {
            val asDouble = argument.toDouble()
            if (asDouble.isNaN() || asDouble.isInfinite()) {
                throw EvaluationException("Argument out of range")
            }
            val angle = if (angleMode == AngleMode.DEGREES) Math.toRadians(asDouble) else asDouble
            val result = when (name) {
                "sin" -> if (angleMode == AngleMode.DEGREES && asDouble % 180.0 == 0.0) 0.0 else Math.sin(angle)
                "cos" -> if (angleMode == AngleMode.DEGREES && (asDouble - 90.0) % 180.0 == 0.0) 0.0 else Math.cos(angle)
                "tan" -> Math.tan(angle)
                "asin" -> {
                    if (asDouble < -1.0 || asDouble > 1.0) throw EvaluationException("Domain error")
                    val r = Math.asin(asDouble)
                    if (angleMode == AngleMode.DEGREES) Math.toDegrees(r) else r
                }
                "acos" -> {
                    if (asDouble < -1.0 || asDouble > 1.0) throw EvaluationException("Domain error")
                    val r = Math.acos(asDouble)
                    if (angleMode == AngleMode.DEGREES) Math.toDegrees(r) else r
                }
                "atan" -> {
                    val r = Math.atan(asDouble)
                    if (angleMode == AngleMode.DEGREES) Math.toDegrees(r) else r
                }
                "log" -> {
                    if (asDouble <= 0) throw EvaluationException("Domain error")
                    Math.log10(asDouble)
                }
                "ln" -> {
                    if (asDouble <= 0) throw EvaluationException("Domain error")
                    Math.log(asDouble)
                }
                "sqrt" -> {
                    if (asDouble < 0) throw EvaluationException("Domain error")
                    Math.sqrt(asDouble)
                }
                "abs" -> return argument.abs(MATH_CONTEXT)
                else -> throw EvaluationException("Unknown function")
            }
            if (result.isNaN() || result.isInfinite()) throw EvaluationException("Can't evaluate")
            return BigDecimal(result, MATH_CONTEXT)
        }

        private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            val expDouble = exponent.toDouble()
            if (base.signum() == 0 && expDouble < 0) throw EvaluationException("Division by zero")
            if (base.signum() < 0 && expDouble % 1.0 != 0.0) throw EvaluationException("Complex result")
            if (Math.abs(expDouble) > 10_000.0) throw EvaluationException("Exponent too large")
            // Integer exponents use exact BigDecimal powering; fractional use double math.
            return if (expDouble % 1.0 == 0.0 && Math.abs(expDouble) <= 999.0) {
                val n = expDouble.toInt()
                var result = BigDecimal.ONE
                var b = base
                var remaining = Math.abs(n)
                while (remaining > 0) {
                    if (remaining and 1 == 1) result = result.multiply(b, MATH_CONTEXT)
                    b = b.multiply(b, MATH_CONTEXT)
                    remaining = remaining shr 1
                }
                if (n < 0) {
                    if (result.signum() == 0) throw EvaluationException("Division by zero")
                    BigDecimal.ONE.divide(result, MATH_CONTEXT)
                } else {
                    result
                }
            } else {
                val r = Math.pow(base.toDouble(), expDouble)
                if (r.isNaN() || r.isInfinite()) throw EvaluationException("Can't evaluate")
                BigDecimal(r, MATH_CONTEXT)
            }
        }

        private fun factorial(value: BigDecimal): BigDecimal {
            val asDouble = value.toDouble()
            if (asDouble % 1.0 != 0.0 || asDouble < 0 || asDouble > MAX_FACTORIAL) {
                throw EvaluationException("Factorial needs an integer 0..$MAX_FACTORIAL")
            }
            var result = BigDecimal.ONE
            var i = 2
            val n = asDouble.toInt()
            while (i <= n) {
                result = result.multiply(BigDecimal(i), MATH_CONTEXT)
                i++
            }
            return result
        }

        private fun expect(expected: Char) {
            skipWhitespace()
            if (peek() != expected) {
                throw EvaluationException("Expected '$expected' at position $pos")
            }
            advance()
        }

        fun expectEnd() {
            skipWhitespace()
            if (pos < input.length) {
                throw EvaluationException("Unexpected '${input[pos]}' at position $pos")
            }
        }

        private fun peek(): Char = if (pos < input.length) input[pos] else ' '

        private fun advance(): Char = input[pos++]

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }
    }
}
