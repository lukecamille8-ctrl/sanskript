package app.sanskript.enginemath.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.random.Random

/**
 * Deterministic scientific calculator engine (TL01/MF01, docs/23 §9). Pure Kotlin — no
 * Android, no network, no LLM arithmetic (CR-0005).
 *
 * ## Grammar (recursive descent, docs/23 §9)
 * `bitw := add (('and'|'or'|'xor'|'shl'|'shr') add)*` (64-bit integer bitwise, lowest
 * precedence) · `add := term (('+'|'-') term)*` · `term := power (('*'|'/'|'mod') power)*`
 * · `power := postfix ('^' power)?` (right-assoc) · `unary := ('+'|'-') unary | postfix`
 * · `postfix := primary ('!'|'%')*` · `primary := NUMBER | CONST | WORD(args) | '(' expr ')'`.
 *
 * ## Values
 * [evaluate] returns a [Val]: a scalar [Val.Num] (complex pair [CNum] backed by
 * `BigDecimal` in a fixed 34-significant-digit [MathContext]), a [Val.Vec] or a [Val.Mat]
 * (CR-0006, docs/23 §9). Real-only input produces exactly the real results of the earlier
 * real-only engine. `√`/`ln`/log/power of out-of-domain *reals* extend to the complex
 * result (errata D-59: `√-4` = `2i`), while inverse trigonometric/hyperbolic functions of
 * out-of-domain reals remain explicit [EvaluationException]s (docs/25 domain errors).
 *
 * Vector/matrix literals are `[a, b, c]` (vector) and `[a, b; c, d]` (matrix, `;` starts a
 * row); elements are scalar expressions. `+ −` are element-wise on equal shapes, `×` is the
 * cross product for two 3-vectors and the matrix product otherwise (with `Mat×Vec` /
 * `Vec×Mat`), `÷` divides by a scalar; `^ ! %` and the prefix functions stay scalar-only
 * (`inv(m)` inverts a matrix). Formatting round-trips: a literal formats back to a
 * re-parseable literal.
 *
 * ## Extras
 * Percent is context-sensitive (`50+10%` = 55, `200×10%` = 20, `10%` = 0.1); numbers may
 * carry `0x`/`0b`/`0o` radix prefixes; `a b/c` parses as a mixed number (`1 2/3` = 5/3);
 * functions take comma-separated arguments (variadic for statistics); `mod` and the
 * bitwise words are infix; [evaluate] takes an injectable random source so `rand` stays
 * deterministic under test; [format] renders decimals, fractions (`a/b`, mixed) and
 * base-N radix (two's-complement 64-bit) with configurable precision/rounding.
 */
object CalculatorEngine {

    /** Trigonometric angle interpretation. */
    enum class AngleMode { DEGREES, RADIANS }

    /** Display representation for [format] (S⇔D cycling). */
    enum class DisplayForm { DECIMAL, IMPROPER_FRACTION, MIXED_NUMBER }

    /** Stable error classes surfaced to the UI (docs/25 taxonomy). */
    enum class ErrorCode { SYNTAX, UNKNOWN_TOKEN, DOMAIN, DIVIDE_BY_ZERO, OVERFLOW, UNDERFLOW, NEEDS_REAL, ARGUMENT }

    /** Malformed expression or undefined math; [position] feeds the display caret. */
    class EvaluationException(
        val code: ErrorCode,
        message: String,
        val position: Int = -1
    ) : Exception(message)

    /** A complex number with `BigDecimal` components. */
    data class CNum(val re: BigDecimal, val im: BigDecimal) {
        val isReal: Boolean get() = im.signum() == 0
        val isZero: Boolean get() = re.signum() == 0 && im.signum() == 0

        operator fun plus(o: CNum) = CNum(re.add(o.re, MC), im.add(o.im, MC))
        operator fun minus(o: CNum) = CNum(re.subtract(o.re, MC), im.subtract(o.im, MC))
        operator fun unaryMinus() = CNum(re.negate(), im.negate())

        operator fun times(o: CNum): CNum = CNum(
            re.multiply(o.re, MC).subtract(im.multiply(o.im, MC), MC),
            re.multiply(o.im, MC).add(im.multiply(o.re, MC), MC)
        )

        operator fun div(o: CNum): CNum {
            val denom = o.re.multiply(o.re, MC).add(o.im.multiply(o.im, MC), MC)
            if (denom.signum() == 0) throw EvaluationException(ErrorCode.DIVIDE_BY_ZERO, "Division by zero")
            return CNum(
                re.multiply(o.re, MC).add(im.multiply(o.im, MC), MC).divide(denom, MC),
                im.multiply(o.re, MC).subtract(re.multiply(o.im, MC), MC).divide(denom, MC)
            )
        }

        fun conjugate() = CNum(re, im.negate())

        /** Exact-ish magnitude via `BigDecimal.sqrt`. */
        fun magnitude(): BigDecimal {
            val sq = re.multiply(re, MC).add(im.multiply(im, MC), MC)
            if (sq.signum() == 0) return BigDecimal.ZERO
            return sq.sqrt(MathContext(maxOf(MC.precision, 17)))
        }

        /** Principal argument in radians (double precision — phase display only). */
        fun argument(): Double = atan2(im.toDouble(), re.toDouble())

        fun toReal(): BigDecimal {
            require(isReal) { "not real" }
            return re
        }

        /** Double magnitude, or null when too large for double math. */
        fun absDouble(): Double? {
            val d = kotlin.math.hypot(re.toDouble(), im.toDouble())
            return if (d.isInfinite()) null else d
        }
    }

    private val MC = MathContext(34)
    private val HUNDRED = BigDecimal(100)
    private val IMAGINARY_UNIT = CNum(BigDecimal.ZERO, BigDecimal.ONE)

    // ---------------------------------------------------------------------
    // Values (CR-0006): scalar · vector · matrix
    // ---------------------------------------------------------------------

    /**
     * A calculator value: scalar [Num], vector [Vec] or matrix [Mat] (docs/23 §9).
     * Vectors and matrices hold [CNum] elements, so complex literals work everywhere the
     * scalar engine works; formatting is round-trip safe (`[1+i, 2; 3, 4]` re-parses).
     */
    sealed interface Val {
        /** Scalar value (complex-capable). */
        data class Num(val value: CNum) : Val

        /** Ordered list of elements; a1×n/n×1 matrix also converts via `asVector`. */
        data class Vec(val items: List<CNum>) : Val

        /** Rectangular row-major matrix (all rows share one length). */
        data class Mat(val rows: List<List<CNum>>) : Val
    }

    /** Scalar convenience constructor. */
    fun num(value: BigDecimal): Val = Val.Num(CNum(value, BigDecimal.ZERO))

    private val ZERO_C = CNum(BigDecimal.ZERO, BigDecimal.ZERO)

    // 34-significant-digit constants (java.math ships none of these).
    private val PI = BigDecimal("3.141592653589793238462643383279503")
    private val E = BigDecimal("2.718281828459045235360287471352662")
    private val TAU = PI.multiply(BigDecimal(2), MC)
    private val PHI = BigDecimal("1.618033988749894848204586834365638")
    private val GAMMA = BigDecimal("0.577215664901532860606512090082402")
    private val C_LIGHT = BigDecimal("299792458") // exact (SI, m/s)
    private val H_PLANCK = BigDecimal("6.62607015e-34") // exact (SI, J·s)
    private val G_GRAV = BigDecimal("6.67430e-11") // CODATA 2018
    private val N_AVOGADRO = BigDecimal("6.02214076e23") // exact (SI, 1/mol)

    private const val MAX_FACTORIAL = 999
    private const val MAX_POWER_EXPONENT = 999.0
    private const val MAX_CALCULUS_STEPS = 100_000
    private val LAZY_FUNCTIONS = setOf("deriv", "int", "sumx", "prod", "solve", "σ")
    private val SPECIAL_FUNCTION_NAMES = setOf(
        "det", "inv", "transpose", "dot", "cross", "norm", "roots", "linsolve", "linreg", "corr", "pchg",
        "si", "ci", "fv", "pv", "pmt", "bal", "npv", "irr", "round",
        "sum", "count", "mean", "median", "mode", "min", "max", "stdev", "stdevp", "var", "varp"
    )
    private val OVERFLOW_LIMIT = BigDecimal("1e1000")

    /**
     * Evaluates [expression]; [ans] feeds the `ans` token, [random] feeds `rand`,
     * [rounding] selects the rounding mode of `round()` (display rounding is a separate
     * [format] concern). Throws [EvaluationException] with a caret [EvaluationException.position].
     */
    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEGREES,
        ans: Val = Val.Num(ZERO_C),
        random: () -> Double = { Random.Default.nextDouble() },
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): Val {
        if (expression.isBlank()) throw EvaluationException(ErrorCode.SYNTAX, "Empty expression")
        val parser = Parser(expression, angleMode, ans, random, rounding)
        val value = parser.parseBitwise()
        parser.expectEnd()
        checkOverflow(value)
        return value
    }

    /** Convenience overload for real-valued callers. */
    fun evaluateReal(
        expression: String,
        angleMode: AngleMode = AngleMode.DEGREES,
        ans: BigDecimal = BigDecimal.ZERO,
        random: () -> Double = { Random.Default.nextDouble() }
    ): BigDecimal = evaluate(expression, angleMode, Val.Num(CNum(ans, BigDecimal.ZERO)), random)
        .let { (it as? Val.Num)?.value ?: throw EvaluationException(ErrorCode.NEEDS_REAL, "Result is not a number") }
        .toRealChecked()

    private fun CNum.toRealChecked(): BigDecimal {
        if (!isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Result is complex")
        return re
    }

    private fun checkOverflow(value: Val) {
        when (value) {
            is Val.Num -> checkOverflow(value.value)
            is Val.Vec -> value.items.forEach { checkOverflow(it) }
            is Val.Mat -> value.rows.forEach { row -> row.forEach { checkOverflow(it) } }
        }
    }

    // ---------------------------------------------------------------------
    // Formatting
    // ---------------------------------------------------------------------

    /**
     * Renders [value] for the display: up to [precision] significant digits of [value]
     * (default 12, hides 34-digit engine noise), trailing zeros stripped, scientific
     * notation for extreme magnitudes, complex as `a+bi`. [form] selects the fraction
     * representation (S⇔D) and [radix] (10/2/8/16) renders integral reals in base-N
     * (two's-complement 64-bit for non-decimal, programmer convention).
     */
    fun format(
        value: CNum,
        form: DisplayForm = DisplayForm.DECIMAL,
        radix: Int = 10,
        precision: Int = 12,
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): String {
        if (!value.isReal) return formatComplex(value, precision, rounding)
        val re = value.re
        if (radix != 10) return formatRadix(re, radix) ?: format(re, DisplayForm.DECIMAL, 10, precision, rounding)
        return when (form) {
            DisplayForm.DECIMAL -> decimalString(re, precision, rounding)
            DisplayForm.IMPROPER_FRACTION -> fractionString(re, precision, rounding, mixed = false)
            DisplayForm.MIXED_NUMBER -> fractionString(re, precision, rounding, mixed = true)
        }
    }

    /** Convenience overload for real values. */
    fun format(
        value: BigDecimal,
        form: DisplayForm = DisplayForm.DECIMAL,
        radix: Int = 10,
        precision: Int = 12,
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): String = format(CNum(value, BigDecimal.ZERO), form, radix, precision, rounding)

    /**
     * Renders a [Val]: scalars as above, vectors `[a, b, c]` and matrices `[a, b; c, d]`
     * with every element rendered by the same rules — the output re-parses to the same
     * value (CR-0006 round-trip rule), including under base-N and fraction forms.
     */
    fun format(
        value: Val,
        form: DisplayForm = DisplayForm.DECIMAL,
        radix: Int = 10,
        precision: Int = 12,
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): String = when (value) {
        is Val.Num -> format(value.value, form, radix, precision, rounding)
        is Val.Vec -> value.items.joinToString(", ", prefix = "[", postfix = "]") {
            format(it, form, radix, precision, rounding)
        }
        is Val.Mat -> value.rows.joinToString("; ", prefix = "[", postfix = "]") { row ->
            row.joinToString(", ") { format(it, form, radix, precision, rounding) }
        }
    }

    private fun formatComplex(value: CNum, precision: Int, rounding: RoundingMode): String {
        val reText = decimalString(value.re, precision, rounding)
        val imAbs = value.im.abs()
        val imText = decimalString(imAbs, precision, rounding)
        val unit = if (imText == "1") "i" else "${imText}i"
        return when {
            value.re.signum() == 0 && value.im.signum() == 0 -> "0"
            value.re.signum() == 0 -> (if (value.im.signum() < 0) "-" else "") + unit
            value.im.signum() == 0 -> reText
            else -> reText + (if (value.im.signum() < 0) "-" else "+") + unit
        }
    }

    private fun decimalString(value: BigDecimal, precision: Int, rounding: RoundingMode): String {
        if (value.signum() == 0) return "0"
        val rounded = value.round(MathContext(precision, rounding)).stripTrailingZeros()
        val abs = rounded.abs()
        val scientific = abs >= BigDecimal("1000000000000") || abs < BigDecimal("0.000000001")
        return if (scientific) rounded.toString() else rounded.toPlainString()
    }

    private fun formatRadix(value: BigDecimal, radix: Int): String? {
        val stripped = value.stripTrailingZeros()
        if (stripped.scale() > 0) return null // radix display is for integers only
        val long = try {
            stripped.longValueExact()
        } catch (_: ArithmeticException) {
            return null
        }
        return when (radix) {
            2 -> java.lang.Long.toUnsignedString(long, 2)
            8 -> java.lang.Long.toUnsignedString(long, 8)
            16 -> java.lang.Long.toUnsignedString(long, 16).uppercase()
            else -> null
        }
    }

    /**
     * Fraction rendering via continued fractions: finds `p/q` with `q ≤ 10000` matching the
     * [precision]-rounded value to within relative tolerance, else falls back to decimal.
     */
    private fun fractionString(value: BigDecimal, precision: Int, rounding: RoundingMode, mixed: Boolean): String {
        if (value.signum() == 0) return "0"
        val display = value.round(MathContext(precision, rounding))
        val fraction = rationalize(display) ?: return decimalString(value, precision, rounding)
        val (num, den) = fraction
        if (den == BigDecimal.ONE) return num.toBigInteger().toString()
        val negative = num.signum() < 0
        val n = num.abs().toBigInteger()
        val d = den.toBigInteger()
        return buildString {
            if (negative) append('-')
            if (mixed) {
                val whole = n.divide(d)
                val rest = n.remainder(d)
                when {
                    whole.signum() != 0 && rest.signum() != 0 ->
                        append(whole).append(' ').append(rest).append('/').append(d)
                    whole.signum() != 0 -> append(whole)
                    else -> append(rest).append('/').append(d)
                }
            } else {
                append(n).append('/').append(d)
            }
        }
    }

    /** Continued-fraction rationalization with denominator limit 10000. */
    private fun rationalize(value: BigDecimal): Pair<BigDecimal, BigDecimal>? {
        val double = value.toDouble()
        if (!double.isFinite()) return null
        var h0 = 0L; var h1 = 1L
        var k0 = 1L; var k1 = 0L
        var x = double
        var iterations = 0
        while (iterations < 40) {
            val a = x.toLong().let { if (it.toDouble() > x) it - 1 else it } // floor
            val h2 = a * h1 + h0
            val k2 = a * k1 + k0
            if (k2 > 10_000) break
            h0 = h1; h1 = h2
            k0 = k1; k1 = k2
            val candidate = h1.toDouble() / k1.toDouble()
            val relativeError = abs(candidate - double) / maxOf(abs(double), 1e-300)
            if (relativeError < 6e-12) {
                val p = BigDecimal(h1)
                val q = BigDecimal(k1)
                // Verify against the exact decimal to guard double noise: the display
                // value was rounded to `precision` digits, so ~6e-12 relative is the
                // expected rounding envelope (docs/23 §9 denominator limit 10000).
                val reconstructed = p.divide(q, MathContext(20))
                val err = reconstructed.subtract(value).abs()
                val tolerance = value.abs().multiply(BigDecimal("6e-12"), MathContext(20))
                if (err <= tolerance.max(BigDecimal("1e-15"))) return p to q
                return null
            }
            val frac = x - a
            if (abs(frac) < 1e-15) break
            x = 1.0 / frac
            iterations++
        }
        return null
    }

    private fun checkOverflow(value: CNum) {
        val over = value.re.abs() >= OVERFLOW_LIMIT || value.im.abs() >= OVERFLOW_LIMIT
        if (over) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
    }

    // ---------------------------------------------------------------------
    // Parser
    // ---------------------------------------------------------------------

    private class Parsed(val value: Val, val endsWithPercent: Boolean, val percentBase: Val) {
        constructor(value: Val) : this(value, false, value)
    }

    private class Parser(
        private val input: String,
        private val angleMode: AngleMode,
        private val ans: Val,
        private val random: () -> Double,
        private val rounding: RoundingMode,
        /** Free variable for lazy functions (`deriv`/`int`/`Σ`/`∏`/`solve`); null = unbound. */
        private val xBinding: CNum? = null,
        /** Offset of [input] inside the full expression, so sub-expression carets map back. */
        private val baseOffset: Int = 0
    ) {
        private var pos = 0

        // -- bitwise tier (lowest) ------------------------------------------
        fun parseBitwise(): Val {
            var left = parseAdditive()
            while (true) {
                skipWhitespace()
                val op = peekWordOperator() ?: return left
                pos += op.length
                val right = parseAdditive()
                val bits = BigDecimal(bitwise(op, left.asScalar("Bitwise"), right.asScalar("Bitwise")))
                left = Val.Num(CNum(bits, BigDecimal.ZERO))
            }
        }

        private fun peekWordOperator(): String? {
            if (peek().isLetter()) {
                for (op in BITWISE_WORDS) {
                    if (input.length - pos >= op.length &&
                        input.regionMatches(pos, op, 0, op.length, ignoreCase = true) &&
                        !isLetterAt(pos + op.length)
                    ) return op
                }
            }
            return null
        }

        private fun bitwise(op: String, a: CNum, b: CNum): Long {
            val x = longValue(a)
            val y = longValue(b)
            return when (op.lowercase()) {
                "and" -> x and y
                "or" -> x or y
                "xor" -> x xor y
                "shl" -> {
                    requireShift(y)
                    x shl y.toInt()
                }
                "shr" -> {
                    requireShift(y)
                    x shr y.toInt()
                }
                else -> throw EvaluationException(ErrorCode.SYNTAX, "Unknown operator")
            }
        }

        private fun requireShift(y: Long) {
            if (y < 0 || y > 63) throw EvaluationException(ErrorCode.ARGUMENT, "Shift needs 0..63")
        }

        private fun longValue(v: CNum): Long {
            if (!v.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Bitwise needs real integers")
            val stripped = v.re.stripTrailingZeros()
            if (stripped.scale() > 0) throw EvaluationException(ErrorCode.ARGUMENT, "Bitwise needs integers")
            return try {
                stripped.longValueExact()
            } catch (_: ArithmeticException) {
                throw EvaluationException(ErrorCode.OVERFLOW, "Bitwise needs 64-bit integers")
            }
        }

        // -- additive / multiplicative ---------------------------------------
        fun parseAdditive(): Val {
            var left = parseTerm().value
            while (true) {
                skipWhitespace()
                val c = peek()
                if (c != '+' && c != '-' && c != '−') return left
                val op = advance()
                val rightTerm = parseTerm()
                // Context-sensitive percent (docs/23 §9): in +/- context a term ending in
                // `x%` means x/100 OF the accumulated left operand ("50+10%" = 55).
                val right = if (rightTerm.endsWithPercent) {
                    percentOf(left, rightTerm.percentBase)
                } else {
                    rightTerm.value
                }
                left = elementwise(left, right, if (op == '+') '+' else '-')
            }
        }

        /** `+`/`−`: complex addition on scalars, element-wise on equal shapes (CR-0006). */
        private fun elementwise(left: Val, right: Val, op: Char): Val = when {
            left is Val.Num && right is Val.Num ->
                Val.Num(if (op == '+') left.value + right.value else left.value - right.value)
            left is Val.Vec && right is Val.Vec -> {
                requireSameLength(left.items.size, right.items.size)
                Val.Vec(left.items.mapIndexed { i, a ->
                    if (op == '+') a + right.items[i] else a - right.items[i]
                })
            }
            left is Val.Mat && right is Val.Mat -> {
                requireSameShape(left, right)
                Val.Mat(left.rows.mapIndexed { r, row ->
                    row.mapIndexed { c, a ->
                        if (op == '+') a + right.rows[r][c] else a - right.rows[r][c]
                    }
                })
            }
            else -> throw EvaluationException(
                ErrorCode.ARGUMENT,
                if (op == '+') "Can't add these values" else "Can't subtract these values"
            )
        }

        private fun requireSameLength(a: Int, b: Int) {
            if (a != b) throw EvaluationException(ErrorCode.ARGUMENT, "Sizes must match ($a vs $b)")
        }

        private fun requireSameShape(left: Val.Mat, right: Val.Mat) {
            val ok = left.rows.size == right.rows.size &&
                left.rows.indices.all { left.rows[it].size == right.rows[it].size }
            if (!ok) {
                throw EvaluationException(
                    ErrorCode.ARGUMENT,
                    "Matrix shapes must match " +
                        "(${left.rows.size}×${left.rows.firstOrNull()?.size ?: 0} vs " +
                        "${right.rows.size}×${right.rows.firstOrNull()?.size ?: 0})"
                )
            }
        }

        private fun parseTerm(): Parsed {
            var current = parsePower()
            var value = current.value
            var endsWithPercent = current.endsWithPercent
            var percentBase = current.percentBase
            while (true) {
                skipWhitespace()
                val c = peek()
                val isMod = c.isLetter() && wordMatches("mod")
                if (c != '*' && c != '×' && c != '/' && c != '÷' && !isMod) break
                val op = when {
                    isMod -> { consumeWord("mod"); "mod" }
                    else -> advance().toString()
                }
                val right = parsePower()
                value = when (op) {
                    "mod" -> Val.Num(CNum(mod(value.asScalar("mod"), right.value.asScalar("mod")), BigDecimal.ZERO))
                    "*", "×" -> multiply(value, right.value)
                    else -> divide(value, right.value)
                }
                // The % no longer trails the term once the chain continues past it.
                endsWithPercent = false
                percentBase = value
            }
            return Parsed(value, endsWithPercent, percentBase)
        }

        private fun mod(a: CNum, b: CNum): BigDecimal {
            val x = longValue(a)
            val y = longValue(b)
            if (y == 0L) throw EvaluationException(ErrorCode.DIVIDE_BY_ZERO, "Division by zero")
            return BigDecimal(x % y)
        }

        private fun percentOf(left: Val, base: Val): Val {
            val l = left.asScalar("%")
            val b = base.asScalar("%")
            if (!l.isReal || !b.isReal) {
                throw EvaluationException(ErrorCode.NEEDS_REAL, "Percent needs real numbers")
            }
            return Val.Num(CNum(l.re.multiply(b.re, MC).divide(HUNDRED, MC), BigDecimal.ZERO))
        }

        /** `×`: complex product, 3-vector cross product, matrix product, or scalar scaling. */
        private fun multiply(left: Val, right: Val): Val = when {
            left is Val.Num && right is Val.Num -> Val.Num(left.value * right.value)
            left is Val.Num -> scale(right, left.value, reverse = true)
            right is Val.Num -> scale(left, right.value, reverse = false)
            left is Val.Vec && right is Val.Vec ->
                if (left.items.size == 3 && right.items.size == 3) {
                    Val.Vec(crossOf(left.items, right.items))
                } else {
                    throw EvaluationException(
                        ErrorCode.ARGUMENT,
                        "Vector × needs 3 elements (use dot() for the dot product)"
                    )
                }
            left is Val.Mat && right is Val.Mat -> matrixProduct(left, right)
            left is Val.Mat && right is Val.Vec ->
                Val.Vec(left.rows.map { row -> dotOf(row, right.items) })
            left is Val.Vec && right is Val.Mat ->
                Val.Vec(right.rows.firstOrNull()?.indices?.map { column -> dotOf(left.items, right.rows.map { it[column] }) }
                    ?: throw EvaluationException(ErrorCode.ARGUMENT, "Matrix must have columns"))
            else -> throw EvaluationException(ErrorCode.ARGUMENT, "Can't multiply these values")
        }

        private fun scale(value: Val, factor: CNum, reverse: Boolean): Val = when (value) {
            is Val.Num -> Val.Num(if (reverse) factor * value.value else value.value * factor)
            is Val.Vec -> Val.Vec(value.items.map { if (reverse) factor * it else it * factor })
            is Val.Mat -> Val.Mat(value.rows.map { row -> row.map { if (reverse) factor * it else it * factor } })
        }

        private fun matrixProduct(left: Val.Mat, right: Val.Mat): Val {
            val inner = left.rows.firstOrNull()?.size ?: 0
            if (inner != right.rows.size) {
                throw EvaluationException(
                    ErrorCode.ARGUMENT,
                    "Matrix product needs inner sizes to match ($inner vs ${right.rows.size})"
                )
            }
            val cols = right.rows.firstOrNull()?.size ?: 0
            return Val.Mat(left.rows.map { a ->
                (0 until cols).map { c ->
                    (0 until inner).map { k -> a[k] * right.rows[k][c] }.reduce { acc, v -> acc + v }
                }
            })
        }

        /** `÷`: scalar division, or element-wise division by a scalar (CR-0006 table). */
        private fun divide(left: Val, right: Val): Val = when {
            left is Val.Num && right is Val.Num -> Val.Num(left.value / right.value)
            right is Val.Num -> when (left) {
                is Val.Vec -> Val.Vec(left.items.map { it / right.value })
                is Val.Mat -> Val.Mat(left.rows.map { row -> row.map { it / right.value } })
                is Val.Num -> Val.Num(left.value / right.value)
            }
            else -> throw EvaluationException(
                ErrorCode.ARGUMENT,
                "÷ needs a scalar divisor (use inv() for a matrix inverse)"
            )
        }

        // -- power / unary / postfix ------------------------------------------
        private fun parsePower(): Parsed {
            val base = parseUnary()
            skipWhitespace()
            if (peek() == '^') {
                advance()
                val exponent = parsePower() // right-assoc
                return Parsed(Val.Num(power(base.value.asScalar("^"), exponent.value.asScalar("^"))))
            }
            return base
        }

        private fun parseUnary(): Parsed {
            skipWhitespace()
            when (peek()) {
                '-', '−' -> {
                    advance()
                    return Parsed(negate(parseUnary().value))
                }
                '+' -> {
                    advance()
                    return parseUnary()
                }
            }
            return parsePostfix()
        }

        private fun negate(value: Val): Val = when (value) {
            is Val.Num -> Val.Num(value.value.unaryMinus())
            is Val.Vec -> Val.Vec(value.items.map { it.unaryMinus() })
            is Val.Mat -> Val.Mat(value.rows.map { row -> row.map { it.unaryMinus() } })
        }

        private fun parsePostfix(): Parsed {
            var value = parsePrimary()
            var endsWithPercent = false
            var percentBase = value
            while (true) {
                skipWhitespace()
                when {
                    peek() == '!' -> {
                        advance()
                        value = Val.Num(CNum(factorial(value.asScalar("!")), BigDecimal.ZERO))
                        endsWithPercent = false
                        percentBase = value
                    }
                    peek() == '%' -> {
                        advance()
                        val scalar = value.asScalar("%")
                        if (!scalar.isReal) {
                            throw EvaluationException(ErrorCode.NEEDS_REAL, "Percent needs real numbers")
                        }
                        percentBase = value
                        value = Val.Num(CNum(scalar.re.divide(HUNDRED, MC), BigDecimal.ZERO))
                        endsWithPercent = true
                    }
                    // Imaginary-unit suffix: `3i`, `(1+2i)i` — the one implicit
                    // multiplication the grammar allows (docs/23 §9). A following letter
                    // (`im(`) keeps the letter-run function path; on vectors/matrices the
                    // suffix multiplies every element (CR-0006).
                    peek() == 'i' && !isLetterAt(pos + 1) -> {
                        advance()
                        value = scale(value, IMAGINARY_UNIT, reverse = false)
                        endsWithPercent = false
                        percentBase = value
                    }
                    else -> return Parsed(value, endsWithPercent, percentBase)
                }
            }
        }

        private fun parsePrimary(): Val {
            skipWhitespace()
            val c = peek()
            when {
                c == '(' -> {
                    advance()
                    val value = parseBitwise()
                    expect(')')
                    return value
                }
                c == '[' -> return parseLiteral()
                c == 'π' -> {
                    advance()
                    return Val.Num(CNum(PI, BigDecimal.ZERO))
                }
                c == 'τ' -> {
                    advance()
                    return Val.Num(CNum(TAU, BigDecimal.ZERO))
                }
                c == 'φ' -> {
                    advance()
                    return Val.Num(CNum(PHI, BigDecimal.ZERO))
                }
                c == 'γ' -> {
                    advance()
                    return Val.Num(CNum(GAMMA, BigDecimal.ZERO))
                }
                c == '√' -> {
                    advance()
                    return applyNamed("sqrt", listOf(implicitOperand()))
                }
                // ∫ is the integral sign (alias of `int`); ∏ (U+220F) is not a letter,
                // so both take the lazy-expression path right here (CR-0006 §2).
                c == '∫' -> {
                    val start = pos
                    advance()
                    return parseLazyCall(start, "∫")
                }
                c == '∏' -> {
                    val start = pos
                    advance()
                    return parseLazyCall(start, "∏")
                }
                c.isDigit() || c == '.' -> return Val.Num(parseNumber())
                c.isLetter() -> return parseWord()
            }
            throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
        }

        /**
         * Vector/matrix literal (CR-0006): `[a, b, c]` is a vector, `[a, b; c, d]` a
         * matrix; `;` starts a new row, `[]` is a syntax error and rows must share one
         * length (docs/23 §9). Elements are scalar expressions — no nesting.
         */
        private fun parseLiteral(): Val {
            advance() // '['
            skipWhitespace()
            if (peek() == ']') throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
            val rows = mutableListOf<List<CNum>>()
            var row = mutableListOf<CNum>()
            while (true) {
                skipWhitespace()
                if (peek() == '[') throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
                row.add(parseBitwise().asScalar("List element"))
                skipWhitespace()
                when (peek()) {
                    ',' -> advance()
                    ';' -> {
                        advance()
                        rows.add(row)
                        row = mutableListOf()
                    }
                    ']' -> {
                        advance()
                        rows.add(row)
                        return buildLiteral(rows)
                    }
                    else -> throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
                }
            }
        }

        private fun buildLiteral(rows: List<List<CNum>>): Val {
            if (rows.size == 1) return Val.Vec(rows[0])
            val width = rows[0].size
            if (rows.any { it.size != width }) {
                throw EvaluationException(ErrorCode.ARGUMENT, "Matrix rows must be the same length")
            }
            return Val.Mat(rows)
        }

        /**
         * Decimal, `0x`/`0b`/`0o` radix literals, or a mixed number `a b/c` (integer,
         * whitespace, fraction — docs/23 §9). No implicit multiplication, so the
         * whitespace separator is unambiguous.
         */
        private fun parseNumber(): CNum {
            val start = pos
            // Radix-prefixed literals.
            if (peek() == '0' && pos + 1 < input.length && input[pos + 1].lowercaseChar() in RADIX_PREFIX_CHARS) {
                val base = when (input[pos + 1].lowercaseChar()) {
                    'x' -> 16
                    'b' -> 2
                    else -> 8
                }
                pos += 2
                val digitsStart = pos
                while (peek().let { it.isLetterOrDigit() } && Character.digit(peek(), base) >= 0) advance()
                val digits = input.substring(digitsStart, pos)
                if (digits.isEmpty()) throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", start)
                return CNum(BigDecimal(java.math.BigInteger(digits, base)), BigDecimal.ZERO)
            }
            while (peek().isDigit() || peek() == '.') advance()
            // Exponent suffix (`6.62607015E-34`) so formatted output round-trips (CR-0006).
            if ((peek() == 'e' || peek() == 'E') && exponentAhead()) {
                advance()
                if (peek() == '+' || peek() == '-') advance()
                while (peek().isDigit()) advance()
            }
            val text = input.substring(start, pos)
            val value = try {
                BigDecimal(text)
            } catch (_: NumberFormatException) {
                throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", start)
            }
            // Mixed number: `a b/c` requires an explicit space separator.
            if (pos < input.length && input[pos].isWhitespace()) {
                var scan = pos
                while (scan < input.length && input[scan].isWhitespace()) scan++
                if (scan < input.length && input[scan].isDigit()) {
                    pos = scan
                    val numStart = pos
                    while (peek().isDigit()) advance()
                    val numerator = input.substring(numStart, pos)
                    if (peek() == '/') {
                        advance()
                        val denStart = pos
                        while (peek().isDigit()) advance()
                        val denominator = input.substring(denStart, pos)
                        if (denominator.isEmpty()) {
                            throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", denStart)
                        }
                        val whole = value
                        val frac = BigDecimal(numerator).divide(BigDecimal(denominator), MC)
                        return CNum(whole.add(frac, MC), BigDecimal.ZERO)
                    }
                    throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", scan)
                }
            }
            return CNum(value, BigDecimal.ZERO)
        }

        private fun exponentAhead(): Boolean {
            var index = pos + 1
            if (index < input.length && (input[index] == '+' || input[index] == '-')) index++
            return index < input.length && input[index].isDigit()
        }

        private fun parseWord(): Val {
            val start = pos
            while (peek().isLetter()) advance()
            val word = input.substring(start, pos)
            return when (word) {
                "ans" -> ans
                "x" -> Val.Num(xBinding ?: throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown 'x'", start))
                "e" -> Val.Num(CNum(E, BigDecimal.ZERO))
                "i" -> Val.Num(IMAGINARY_UNIT)
                "pi" -> Val.Num(CNum(PI, BigDecimal.ZERO))
                "tau" -> Val.Num(CNum(TAU, BigDecimal.ZERO))
                "phi" -> Val.Num(CNum(PHI, BigDecimal.ZERO))
                "gamma" -> Val.Num(CNum(GAMMA, BigDecimal.ZERO))
                "c" -> Val.Num(CNum(C_LIGHT, BigDecimal.ZERO))
                "h" -> Val.Num(CNum(H_PLANCK, BigDecimal.ZERO))
                "G" -> Val.Num(CNum(G_GRAV, BigDecimal.ZERO))
                "NA" -> Val.Num(CNum(N_AVOGADRO, BigDecimal.ZERO))
                else -> parseFunctionCall(start, word)
            }
        }

        private fun parseFunctionCall(start: Int, word: String): Val {
            val name = word.lowercase()
            if (name == "convert") return parseConvertCall(start)
            if (name in LAZY_FUNCTIONS) return parseLazyCall(start, name)
            val definition = FUNCTIONS[name]
            if (definition == null && name !in SPECIAL_FUNCTION_NAMES) {
                throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown '$word'", start)
            }
            if (name in SPECIAL_FUNCTION_NAMES) {
                return applyExtendedFunction(name, parseFunctionArguments(start), start, angleMode, random, rounding)
            }
            skipWhitespace()
            val arguments = if (peek() == '(') parseFunctionArguments(start) else {
                if (definition!!.minArgs > 1) throw EvaluationException(ErrorCode.ARGUMENT, "$word needs arguments", start)
                listOf(implicitOperand())
            }
            if (arguments.size < definition!!.minArgs || arguments.size > definition.maxArgs) {
                throw EvaluationException(ErrorCode.ARGUMENT, "$word takes ${definition.argLabel}", start)
            }
            return Val.Num(definition.apply(arguments.map { it.asScalar(name) }, angleMode, random))
        }

        /** Direct named application (prefix `√9` form). */
        private fun applyNamed(name: String, arguments: List<Val>): Val {
            val definition = FUNCTIONS[name]
                ?: throw EvaluationException(ErrorCode.SYNTAX, "Unknown function")
            return Val.Num(definition.apply(arguments.map { it.asScalar(name) }, angleMode, random))
        }

        /** Operand for prefix-form functions (√9, sin 30). */
        private fun implicitOperand(): Val {
            skipWhitespace()
            if (peek() == '(') {
                advance()
                val value = parseBitwise()
                expect(')')
                return value
            }
            return parseUnary().value
        }

        private fun Val.asScalar(operation: String): CNum = (this as? Val.Num)?.value
            ?: throw EvaluationException(ErrorCode.ARGUMENT, "$operation needs a scalar value", pos)

        private fun parseFunctionArguments(start: Int): List<Val> {
            expect('(')
            skipWhitespace()
            if (peek() == ')') {
                advance()
                return emptyList()
            }
            val args = mutableListOf(parseBitwise())
            skipWhitespace()
            while (peek() == ',') {
                advance()
                args.add(parseBitwise())
                skipWhitespace()
            }
            if (peek() != ')') throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
            advance()
            if (args.size > MAX_VARIADIC) throw EvaluationException(ErrorCode.ARGUMENT, "Too many arguments", start)
            return args
        }

        private fun parseConvertCall(start: Int): Val {
            expect('(')
            val value = parseBitwise().asScalar("convert")
            expect(',')
            val from = parseUnitName()
            expect(',')
            val to = parseUnitName()
            expect(')')
            return Val.Num(convertUnits(value, from.first, to.first, from.second, to.second))
        }

        private fun parseUnitName(): Pair<String, Int> {
            skipWhitespace()
            val start = pos
            while (peek().isLetterOrDigit() || peek() == '_' || peek() == '²' || peek() == '³') advance()
            if (pos == start) throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown unit", start)
            return input.substring(start, pos).lowercase() to start
        }

        /** Parses an expression argument without evaluating it before the variable is bound. */
        private fun parseLazyCall(start: Int, rawName: String): Val {
            val name = when (rawName) {
                "∫" -> "int"
                "∏" -> "prod"
                "Σ", "σ" -> "sumx"
                else -> rawName.lowercase()
            }
            expect('(')
            val expressionStart = pos
            var parentheses = 0
            var brackets = 0
            while (pos < input.length) {
                when (peek()) {
                    '(' -> parentheses++
                    ')' -> if (parentheses == 0 && brackets == 0) break else parentheses--
                    '[' -> brackets++
                    ']' -> brackets--
                    ',' -> if (parentheses == 0 && brackets == 0) break
                }
                advance()
            }
            val expressionEnd = pos
            val source = input.substring(expressionStart, expressionEnd)
            if (source.isBlank() || peek() != ',') {
                throw EvaluationException(ErrorCode.SYNTAX, "Expected an expression and bounds", expressionStart)
            }
            advance()
            val args = mutableListOf<CNum>()
            skipWhitespace()
            while (peek() != ')' && pos < input.length) {
                args.add(parseBitwise().asScalar(name))
                skipWhitespace()
                if (peek() == ',') advance() else break
            }
            expect(')')
            return Val.Num(when (name) {
                "deriv" -> {
                    requireArgCount(name, args, 1, start)
                    derivative(source, args[0], expressionStart)
                }
                "int" -> {
                    requireArgCount(name, args, 2, start)
                    integrate(source, args[0], args[1], expressionStart)
                }
                "sumx", "prod" -> {
                    requireArgCount(name, args, 2, start)
                    aggregateRange(source, args[0], args[1], expressionStart, product = name == "prod")
                }
                "solve" -> {
                    if (args.size != 0 && args.size != 2) {
                        throw EvaluationException(ErrorCode.ARGUMENT, "solve takes zero or two bounds", start)
                    }
                    val low = args.getOrNull(0) ?: CNum(BigDecimal(-100), BigDecimal.ZERO)
                    val high = args.getOrNull(1) ?: CNum(BigDecimal(100), BigDecimal.ZERO)
                    solveRoot(source, low, high, expressionStart)
                }
                else -> throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown '$rawName'", start)
            })
        }

        private fun requireArgCount(name: String, args: List<CNum>, required: Int, start: Int) {
            if (args.size != required) throw EvaluationException(ErrorCode.ARGUMENT, "$name needs $required arguments", start)
        }

        private fun parseLazyExpression(source: String, x: CNum, sourceOffset: Int): CNum = try {
            val nested = Parser(source, angleMode, ans, random, rounding, x)
            val value = nested.parseBitwise().asScalar("expression")
            nested.expectEnd()
            value
        } catch (error: EvaluationException) {
            if (error.position < 0) throw error
            throw EvaluationException(error.code, error.message ?: "Can't evaluate", sourceOffset + error.position)
        }

        private fun derivative(source: String, at: CNum, sourceOffset: Int): CNum {
            val center = at.toRealChecked().toDouble()
            val h = 1e-5 * maxOf(1.0, kotlin.math.abs(center))
            val before = parseLazyExpression(source, CNum(BigDecimal(center - h, MC), BigDecimal.ZERO), sourceOffset).toRealChecked().toDouble()
            val after = parseLazyExpression(source, CNum(BigDecimal(center + h, MC), BigDecimal.ZERO), sourceOffset).toRealChecked().toDouble()
            return finiteResult((after - before) / (2.0 * h))
        }

        private fun integrate(source: String, lowerValue: CNum, upperValue: CNum, sourceOffset: Int): CNum {
            val lower = lowerValue.toRealChecked().toDouble()
            val upper = upperValue.toRealChecked().toDouble()
            if (!lower.isFinite() || !upper.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Bounds are too large")
            if (lower == upper) return ZERO_C
            val sign = if (lower < upper) 1.0 else -1.0
            val a = minOf(lower, upper)
            val b = maxOf(lower, upper)
            fun f(x: Double): Double = parseLazyExpression(source, CNum(BigDecimal(x, MC), BigDecimal.ZERO), sourceOffset)
                .toRealChecked().toDouble()
            val fa = f(a); val fb = f(b); val mid = (a + b) / 2.0; val fm = f(mid)
            val whole = (b - a) * (fa + 4.0 * fm + fb) / 6.0
            return finiteResult(sign * adaptiveSimpson(::f, a, b, fa, fm, fb, whole, 1e-9, 20))
        }

        private fun aggregateRange(source: String, lowerValue: CNum, upperValue: CNum, sourceOffset: Int, product: Boolean): CNum {
            val lower = lowerValue.toRealChecked().setScale(0, java.math.RoundingMode.CEILING).intValueExact()
            val upper = upperValue.toRealChecked().setScale(0, java.math.RoundingMode.FLOOR).intValueExact()
            if (upper < lower) return if (product) CNum(BigDecimal.ONE, BigDecimal.ZERO) else ZERO_C
            if (upper.toLong() - lower.toLong() > MAX_CALCULUS_STEPS) {
                throw EvaluationException(ErrorCode.ARGUMENT, "Range is too large")
            }
            var total = if (product) CNum(BigDecimal.ONE, BigDecimal.ZERO) else ZERO_C
            for (n in lower..upper) {
                val item = parseLazyExpression(source, CNum(BigDecimal(n), BigDecimal.ZERO), sourceOffset).toRealChecked()
                total = if (product) total * CNum(item, BigDecimal.ZERO) else total + CNum(item, BigDecimal.ZERO)
            }
            return total
        }

        private fun solveRoot(source: String, lowerValue: CNum, upperValue: CNum, sourceOffset: Int): CNum {
            val lower = lowerValue.toRealChecked().toDouble()
            val upper = upperValue.toRealChecked().toDouble()
            if (!lower.isFinite() || !upper.isFinite() || lower >= upper) {
                throw EvaluationException(ErrorCode.ARGUMENT, "Root bounds must be finite and increasing")
            }
            fun f(x: Double): Double = parseLazyExpression(source, CNum(BigDecimal(x, MC), BigDecimal.ZERO), sourceOffset)
                .toRealChecked().toDouble().also { if (!it.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Function overflow") }
            val intervals = 2048
            var a = lower
            var fa = f(a)
            if (fa == 0.0) return CNum(BigDecimal(a, MC), BigDecimal.ZERO)
            for (index in 1..intervals) {
                val b = lower + (upper - lower) * index / intervals
                val fb = f(b)
                if (fb == 0.0) return CNum(BigDecimal(b, MC), BigDecimal.ZERO)
                if ((fa > 0.0 && fb < 0.0) || (fa < 0.0 && fb > 0.0)) {
                    var left = a; var right = b; var fLeft = fa
                    repeat(100) {
                        val mid = left + (right - left) / 2.0
                        val fMid = f(mid)
                        if (kotlin.math.abs(fMid) < 1e-12 || right - left < 1e-12) return CNum(BigDecimal(mid, MC), BigDecimal.ZERO)
                        if ((fLeft > 0.0 && fMid < 0.0) || (fLeft < 0.0 && fMid > 0.0)) right = mid else { left = mid; fLeft = fMid }
                    }
                    return CNum(BigDecimal((left + right) / 2.0, MC), BigDecimal.ZERO)
                }
                a = b; fa = fb
            }
            throw EvaluationException(ErrorCode.DOMAIN, "No root in range", sourceOffset)
        }

        private fun adaptiveSimpson(
            f: (Double) -> Double, a: Double, b: Double, fa: Double, fm: Double, fb: Double,
            whole: Double, tolerance: Double, depth: Int
        ): Double {
            val mid = (a + b) / 2.0
            val leftMid = (a + mid) / 2.0
            val rightMid = (mid + b) / 2.0
            val fl = f(leftMid); val fr = f(rightMid)
            val left = (mid - a) * (fa + 4.0 * fl + fm) / 6.0
            val right = (b - mid) * (fm + 4.0 * fr + fb) / 6.0
            val delta = left + right - whole
            if (depth == 0 || kotlin.math.abs(delta) <= 15.0 * tolerance) return left + right + delta / 15.0
            return adaptiveSimpson(f, a, mid, fa, fl, fm, left, tolerance / 2.0, depth - 1) +
                adaptiveSimpson(f, mid, b, fm, fr, fb, right, tolerance / 2.0, depth - 1)
        }

        private fun finiteResult(value: Double): CNum {
            if (!value.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Result is not finite")
            return CNum(BigDecimal(value, MC), BigDecimal.ZERO)
        }

        // -- helpers -----------------------------------------------------------
        private fun expect(expected: Char) {
            skipWhitespace()
            if (peek() != expected) {
                throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
            }
            advance()
        }

        fun expectEnd() {
            skipWhitespace()
            if (pos < input.length) {
                throw EvaluationException(ErrorCode.SYNTAX, "Can't evaluate", pos)
            }
        }

        private fun peek(): Char = if (pos < input.length) input[pos] else ' '

        private fun advance(): Char = input[pos++]

        private fun isLetterAt(index: Int): Boolean =
            index < input.length && input[index].isLetter()

        private fun wordMatches(word: String): Boolean =
            input.length - pos >= word.length &&
                input.regionMatches(pos, word, 0, word.length, ignoreCase = true) &&
                !isLetterAt(pos + word.length)

        private fun consumeWord(word: String) {
            pos += word.length
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }
    }

    private fun fromPolar(r: Double, theta: Double): CNum =
        CNum(BigDecimal(r * Math.cos(theta), MC), BigDecimal(r * Math.sin(theta), MC))

    /**
     * Power: integer real exponents use exact repeated multiplication; everything else
     * takes the polar double path on the principal branch (errata D-59: a negative real
     * base with a fractional exponent yields the principal complex root).
     */
    private fun power(base: CNum, exponent: CNum): CNum {
        if (exponent.isReal) {
            val expDouble = exponent.re.toDouble()
            if (!expDouble.isInfinite() && expDouble % 1.0 == 0.0 && abs(expDouble) <= MAX_POWER_EXPONENT) {
                return complexIntegerPower(base, expDouble.toInt())
            }
        }
        if (base.isZero) {
            if (exponent.isReal && exponent.re.signum() < 0) {
                throw EvaluationException(ErrorCode.DIVIDE_BY_ZERO, "Division by zero")
            }
            return CNum(BigDecimal.ONE, BigDecimal.ZERO) // 0^0 = 1
        }
        val r = base.absDouble() ?: throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        val theta = base.argument()
        val er = exponent.re.toDouble()
        val ei = exponent.im.toDouble()
        val magnitude = Math.pow(r, er) * Math.exp(-ei * theta)
        val phase = er * theta + ei * Math.log(r)
        if (!magnitude.isFinite() || !phase.isFinite()) {
            throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        }
        if (magnitude == 0.0) throw EvaluationException(ErrorCode.UNDERFLOW, "Result is too small")
        return fromPolar(magnitude, phase)
    }

    private fun complexIntegerPower(base: CNum, n: Int): CNum {
        var result = CNum(BigDecimal.ONE, BigDecimal.ZERO)
        var b = base
        var remaining = abs(n)
        while (remaining > 0) {
            if (remaining and 1 == 1) result = result * b
            b = b * b
            remaining = remaining shr 1
        }
        if (n < 0) {
            if (result.isZero) throw EvaluationException(ErrorCode.DIVIDE_BY_ZERO, "Division by zero")
            return CNum(BigDecimal.ONE, BigDecimal.ZERO) / result
        }
        return result
    }

    private fun factorial(value: CNum): BigDecimal {
        if (!value.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Factorial needs a real integer")
        val asDouble = value.re.toDouble()
        if (asDouble % 1.0 != 0.0 || asDouble < 0 || asDouble > MAX_FACTORIAL) {
            throw EvaluationException(ErrorCode.ARGUMENT, "Factorial needs an integer 0..$MAX_FACTORIAL")
        }
        var result = BigDecimal.ONE
        var i = 2
        val n = asDouble.toInt()
        while (i <= n) {
            result = result.multiply(BigDecimal(i), MC)
            i++
        }
        return result
    }

    // ---------------------------------------------------------------------
    // Function catalog
    // ---------------------------------------------------------------------

    private class FunctionDef(
        val minArgs: Int,
        val maxArgs: Int,
        val apply: (List<CNum>, AngleMode, () -> Double) -> CNum
    ) {
        val argLabel: String
            get() = if (minArgs == maxArgs) "$minArgs argument${if (minArgs == 1) "" else "s"}" else "$minArgs–$maxArgs arguments"
    }

    private fun def(
        minArgs: Int = 1,
        maxArgs: Int = minArgs,
        apply: (List<CNum>, AngleMode, () -> Double) -> CNum
    ) = FunctionDef(minArgs, maxArgs, apply)

    private val FUNCTIONS: Map<String, FunctionDef> = buildMap {
        // Direct trigonometry (real fast path keeps exact DEG zero cases).
        put("sin", def { a, m, _ -> realOrComplexTrig(a[0], m, realSin, ::complexSin) })
        put("cos", def { a, m, _ -> realOrComplexTrig(a[0], m, realCos, ::complexCos) })
        put("tan", def { a, m, _ -> realOrComplexTrig(a[0], m, realTan, ::complexTan) })
        put("asin", def { a, m, _ -> inverseTrig(a[0], m, realAsin) { z -> complexAsin(z, m) } })
        put("acos", def { a, m, _ -> inverseTrig(a[0], m, realAcos) { z -> complexAcos(z, m) } })
        put("atan", def { a, m, _ -> inverseTrig(a[0], m, realAtan) { z -> complexAtan(z, m) } })

        // Reciprocal trigonometry.
        put("sec", def { a, m, _ -> reciprocal(a[0], { realSec(it, m) }, { complexSec(it, m) }) })
        put("csc", def { a, m, _ -> reciprocal(a[0], { realCsc(it, m) }, { complexCsc(it, m) }) })
        put("cot", def { a, m, _ -> reciprocal(a[0], { realCot(it, m) }, { complexCot(it, m) }) })
        put("asec", def { a, m, _ -> reciprocalInverse(a[0], m, realAsec, { z -> complexAsec(z, m) }) })
        put("acsc", def { a, m, _ -> reciprocalInverse(a[0], m, realAcsc, { z -> complexAcsc(z, m) }) })
        put("acot", def { a, m, _ -> reciprocalInverse(a[0], m, realAcot, { z -> complexAcot(z, m) }) })

        // Hyperbolic.
        put("sinh", def { a, _, _ -> hyperbolic(a[0], realSinh, ::complexSinh) })
        put("cosh", def { a, _, _ -> hyperbolic(a[0], realCosh, ::complexCosh) })
        put("tanh", def { a, _, _ -> hyperbolic(a[0], realTanh, ::complexTanh) })
        put("asinh", def { a, _, _ -> hyperbolic(a[0], realAsinh, ::complexAsinh) })
        put("acosh", def { a, _, _ -> hyperbolic(a[0], realAcosh, ::complexAcosh) })
        put("atanh", def { a, _, _ -> hyperbolic(a[0], realAtanh, ::complexAtanh) })
        put("sech", def { a, _, _ -> reciprocal(a[0], realSech, ::complexSech) })
        put("csch", def { a, _, _ -> reciprocal(a[0], realCsch, ::complexCsch) })
        put("coth", def { a, _, _ -> reciprocal(a[0], realCoth, ::complexCoth) })
        put("asech", def { a, _, _ -> reciprocal(a[0], realAsech, ::complexAsech) })
        put("acsch", def { a, _, _ -> reciprocal(a[0], realAcsch, ::complexAcsch) })
        put("acoth", def { a, _, _ -> reciprocal(a[0], realAcoth, ::complexAcoth) })

        // Logs, exponentials, roots.
        put("ln", def { a, _, _ -> logOf(a[0], realLn, ::complexLn) })
        put("log", def { a, _, _ -> logOf(a[0], realLog10, ::complexLog10) })
        put("exp", def { a, _, _ -> expOf(a[0]) })
        put("sqrt", def { a, _, _ -> sqrtOf(a[0]) })
        put("cbrt", def { a, _, _ -> cbrtOf(a[0]) })
        put("root", def(2) { a, _, _ -> nthRoot(a[0], a[1]) })

        // Utility.
        put("abs", def { a, _, _ -> CNum(a[0].magnitude(), BigDecimal.ZERO) })
        put("round", def { a, _, _ -> CNum(roundHalfUp(a[0]), BigDecimal.ZERO) })
        put("floor", def { a, _, _ -> CNum(intFunc(a[0]) { kotlin.math.floor(it) }, BigDecimal.ZERO) })
        put("ceil", def { a, _, _ -> CNum(intFunc(a[0]) { kotlin.math.ceil(it) }, BigDecimal.ZERO) })
        put("trunc", def { a, _, _ -> CNum(intFunc(a[0]) { kotlin.math.truncate(it) }, BigDecimal.ZERO) })
        put("deg", def { a, _, _ -> CNum(angleConvert(a[0], toDegrees = true), BigDecimal.ZERO) })
        put("rad", def { a, _, _ -> CNum(angleConvert(a[0], toDegrees = false), BigDecimal.ZERO) })
        put("rand", def(0, 2) { a, _, r ->
            when (a.size) {
                0 -> CNum(BigDecimal(r(), MC), BigDecimal.ZERO)
                else -> randomInRange(a[0], a[1], r)
            }
        })
        put("gcd", def(2) { a, _, _ -> CNum(gcdLcm(a[0], a[1], gcd = true), BigDecimal.ZERO) })
        put("lcm", def(2) { a, _, _ -> CNum(gcdLcm(a[0], a[1], gcd = false), BigDecimal.ZERO) })
        put("npr", def(2) { a, _, _ -> CNum(arrangements(a[0], a[1], combinations = false), BigDecimal.ZERO) })
        put("ncr", def(2) { a, _, _ -> CNum(arrangements(a[0], a[1], combinations = true), BigDecimal.ZERO) })
        put("not", def { a, _, _ -> CNum(BigDecimal(longValueStatic(a[0]).inv()), BigDecimal.ZERO) })
        put("conj", def { a, _, _ -> a[0].conjugate() })
        put("re", def { a, _, _ -> CNum(a[0].re, BigDecimal.ZERO) })
        put("im", def { a, _, _ -> CNum(a[0].im, BigDecimal.ZERO) })
        put("arg", def { a, _, _ -> CNum(BigDecimal(a[0].argument(), MC), BigDecimal.ZERO) })

        // Statistics (variadic, real-only).
        put("sum", def(1, MAX_VARIADIC) { a, _, _ -> CNum(realList(a, "sum").reduce { x, y -> x.add(y, MC) }, BigDecimal.ZERO) })
        put("count", def(1, MAX_VARIADIC) { a, _, _ -> CNum(BigDecimal(a.size), BigDecimal.ZERO) })
        put("mean", def(1, MAX_VARIADIC) { a, _, _ -> CNum(mean(realList(a, "mean")), BigDecimal.ZERO) })
        put("median", def(1, MAX_VARIADIC) { a, _, _ -> CNum(median(realList(a, "median")), BigDecimal.ZERO) })
        put("mode", def(1, MAX_VARIADIC) { a, _, _ -> CNum(mode(realList(a, "mode")), BigDecimal.ZERO) })
        put("min", def(1, MAX_VARIADIC) { a, _, _ -> CNum(realList(a, "min").min(), BigDecimal.ZERO) })
        put("max", def(1, MAX_VARIADIC) { a, _, _ -> CNum(realList(a, "max").max(), BigDecimal.ZERO) })
        put("stdev", def(2, MAX_VARIADIC) { a, _, _ -> CNum(standardDeviation(realList(a, "stdev"), sample = true), BigDecimal.ZERO) })
        put("stdevp", def(1, MAX_VARIADIC) { a, _, _ -> CNum(standardDeviation(realList(a, "stdevp"), sample = false), BigDecimal.ZERO) })
        put("var", def(2, MAX_VARIADIC) { a, _, _ -> CNum(variance(realList(a, "var"), sample = true), BigDecimal.ZERO) })
        put("varp", def(1, MAX_VARIADIC) { a, _, _ -> CNum(variance(realList(a, "varp"), sample = false), BigDecimal.ZERO) })
    }

    private fun applyExtendedFunction(
        name: String,
        input: List<Val>,
        position: Int,
        angleMode: AngleMode,
        random: () -> Double,
        rounding: RoundingMode
    ): Val {
        fun need(count: Int) {
            if (input.size != count) throw EvaluationException(ErrorCode.ARGUMENT, "$name needs $count arguments", position)
        }
        fun scalar(index: Int): CNum = input.getOrNull(index).asScalar(name, position)
        fun vector(index: Int): List<CNum> = input.getOrNull(index)?.asVector(name, position)
            ?: throw EvaluationException(ErrorCode.ARGUMENT, "$name needs a vector", position)
        fun real(index: Int): BigDecimal = scalar(index).toRealChecked()
        fun number(value: CNum): Val = Val.Num(value)
        fun realNumber(value: BigDecimal): Val = Val.Num(CNum(value, BigDecimal.ZERO))

        when (name) {
            "det" -> {
                need(1)
                return number(determinant(input[0].asMatrix(name, position)))
            }
            "inv" -> {
                need(1)
                return invert(input[0].asMatrix(name, position))
            }
            "transpose" -> {
                need(1)
                return transpose(input[0].asMatrix(name, position))
            }
            "dot" -> {
                need(2)
                return number(dotOf(vector(0), vector(1)))
            }
            "cross" -> {
                need(2)
                return Val.Vec(crossOf(vector(0), vector(1)))
            }
            "norm" -> {
                need(1)
                val sumSquares = vector(0).fold(BigDecimal.ZERO) { sum, element ->
                    sum.add(element.re.multiply(element.re, MC), MC)
                        .add(element.im.multiply(element.im, MC), MC)
                }
                return realNumber(if (sumSquares.signum() == 0) BigDecimal.ZERO else sumSquares.sqrt(MC))
            }
            "roots" -> {
                if (input.size !in 2..9) throw EvaluationException(ErrorCode.ARGUMENT, "roots takes 2..9 coefficients", position)
                return Val.Vec(polynomialRoots(input.mapIndexed { i, _ -> scalar(i) }))
            }
            "linsolve" -> {
                need(2)
                return Val.Vec(linearSolve(input[0].asMatrix(name, position), vector(1)))
            }
            "linreg", "corr" -> {
                need(2)
                val xs = vector(0).map { it.toRealChecked() }
                val ys = vector(1).map { it.toRealChecked() }
                if (xs.size != ys.size || xs.size < 2) throw EvaluationException(ErrorCode.ARGUMENT, "$name needs matching vectors of at least two values", position)
                val xMean = mean(xs)
                val yMean = mean(ys)
                val xx = xs.indices.fold(BigDecimal.ZERO) { sum, i -> sum.add(xs[i].subtract(xMean, MC).pow(2, MC), MC) }
                val yy = ys.indices.fold(BigDecimal.ZERO) { sum, i -> sum.add(ys[i].subtract(yMean, MC).pow(2, MC), MC) }
                if (xx.signum() == 0 || yy.signum() == 0) throw EvaluationException(ErrorCode.DOMAIN, "$name needs non-constant data", position)
                val xy = xs.indices.fold(BigDecimal.ZERO) { sum, i ->
                    sum.add(xs[i].subtract(xMean, MC).multiply(ys[i].subtract(yMean, MC), MC), MC)
                }
                return if (name == "corr") realNumber(xy.divide(xx.multiply(yy, MC).sqrt(MC), MC))
                else Val.Vec(listOf(xy.divide(xx, MC), yMean.subtract(xy.divide(xx, MC).multiply(xMean, MC), MC)).map { CNum(it, BigDecimal.ZERO) })
            }
            "pchg" -> {
                need(2)
                val from = real(0)
                if (from.signum() == 0) throw EvaluationException(ErrorCode.DOMAIN, "Percentage change from zero is undefined", position)
                return realNumber(real(1).subtract(from, MC).multiply(HUNDRED, MC).divide(from, MC))
            }
            "si" -> {
                need(3)
                return realNumber(real(0).multiply(real(1), MC).multiply(real(2), MC).divide(HUNDRED, MC))
            }
            "ci" -> {
                need(4)
                val principal = real(0); val annualRate = real(1).divide(HUNDRED, MC)
                val periods = real(2); val years = real(3)
                if (periods.signum() <= 0) throw EvaluationException(ErrorCode.ARGUMENT, "Compounding periods must be positive", position)
                val perPeriod = annualRate.divide(periods, MC)
                val totalPeriods = periods.multiply(years, MC)
                val growth = power(CNum(BigDecimal.ONE.add(perPeriod, MC), BigDecimal.ZERO), CNum(totalPeriods, BigDecimal.ZERO))
                return realNumber((CNum(principal, BigDecimal.ZERO) * growth).toRealChecked())
            }
            "fv" -> {
                need(3)
                return realNumber(futureValue(real(0), real(1), real(2)))
            }
            "pv" -> {
                need(3)
                return realNumber(presentValue(real(0), real(1), real(2)))
            }
            "pmt" -> {
                need(3)
                return realNumber(payment(real(0), real(1), real(2)))
            }
            "bal" -> {
                need(4)
                return realNumber(balance(real(0), real(1), real(2), real(3)))
            }
            "npv" -> {
                if (input.size !in 2..(MAX_VARIADIC + 1)) throw EvaluationException(ErrorCode.ARGUMENT, "npv needs a rate and cash flows", position)
                return realNumber(netPresentValue(real(0), input.drop(1).mapIndexed { i, _ -> input[i + 1].asScalar(name, position).toRealChecked() }))
            }
            "irr" -> {
                if (input.size !in 2..MAX_VARIADIC) throw EvaluationException(ErrorCode.ARGUMENT, "irr needs at least two cash flows", position)
                return realNumber(internalRate(input.mapIndexed { i, _ -> input[i].asScalar(name, position).toRealChecked() }))
            }
            "round" -> {
                need(1)
                val value = scalar(0)
                if (!value.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "round needs a real number", position)
                return realNumber(value.re.setScale(0, rounding))
            }
        }

        val definition = FUNCTIONS[name] ?: throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown '$name'", position)
        val args = if (input.size == 1 && input[0] is Val.Vec && name in STAT_FUNCTIONS) {
            (input[0] as Val.Vec).items
        } else {
            input.map { it.asScalar(name, position) }
        }
        if (args.size < definition.minArgs || args.size > definition.maxArgs) {
            throw EvaluationException(ErrorCode.ARGUMENT, "$name takes ${definition.argLabel}", position)
        }
        return number(definition.apply(args, angleMode, random))
    }

    private val STAT_FUNCTIONS = setOf("sum", "count", "mean", "median", "mode", "min", "max", "stdev", "stdevp", "var", "varp")

    private fun Val?.asScalar(operation: String, position: Int): CNum = (this as? Val.Num)?.value
        ?: throw EvaluationException(ErrorCode.ARGUMENT, "$operation needs a scalar value", position)

    private fun Val.asVector(operation: String, position: Int): List<CNum> = when (this) {
        is Val.Vec -> items
        is Val.Mat -> when {
            rows.size == 1 -> rows[0]
            rows.all { it.size == 1 } -> rows.map { it[0] }
            else -> throw EvaluationException(ErrorCode.ARGUMENT, "$operation needs a vector", position)
        }
        is Val.Num -> throw EvaluationException(ErrorCode.ARGUMENT, "$operation needs a vector", position)
    }

    private fun Val.asMatrix(operation: String, position: Int): List<List<CNum>> = when (this) {
        is Val.Mat -> rows
        is Val.Vec -> listOf(items)
        is Val.Num -> throw EvaluationException(ErrorCode.ARGUMENT, "$operation needs a matrix", position)
    }

    private fun dotOf(left: List<CNum>, right: List<CNum>): CNum {
        if (left.size != right.size || left.isEmpty()) throw EvaluationException(ErrorCode.ARGUMENT, "Vector sizes must match and be non-empty")
        return left.indices.fold(ZERO_C) { sum, i -> sum + left[i] * right[i] }
    }

    private fun crossOf(left: List<CNum>, right: List<CNum>): List<CNum> {
        if (left.size != 3 || right.size != 3) throw EvaluationException(ErrorCode.ARGUMENT, "Cross product needs two 3-vectors")
        return listOf(
            left[1] * right[2] - left[2] * right[1],
            left[2] * right[0] - left[0] * right[2],
            left[0] * right[1] - left[1] * right[0]
        )
    }

    private fun determinant(source: List<List<CNum>>): CNum {
        val n = source.size
        if (n == 0 || source.any { it.size != n }) throw EvaluationException(ErrorCode.ARGUMENT, "det needs a square matrix")
        val a = source.map { it.toMutableList() }.toMutableList()
        var result = CNum(BigDecimal.ONE, BigDecimal.ZERO)
        var sign = 1
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { a[it][column].absDouble() ?: Double.MAX_VALUE } ?: column
            if (a[pivot][column].isZero) return ZERO_C
            if (pivot != column) { val row = a[column]; a[column] = a[pivot]; a[pivot] = row; sign = -sign }
            val diagonal = a[column][column]
            result *= diagonal
            for (row in column + 1 until n) {
                val factor = a[row][column] / diagonal
                for (c in column + 1 until n) a[row][c] = a[row][c] - factor * a[column][c]
            }
        }
        return if (sign < 0) result.unaryMinus() else result
    }

    private fun invert(source: List<List<CNum>>): Val.Mat {
        val n = source.size
        if (n == 0 || source.any { it.size != n }) throw EvaluationException(ErrorCode.ARGUMENT, "inv needs a square matrix")
        val augmented = source.mapIndexed { r, row ->
            row.toMutableList().apply { addAll((0 until n).map { c -> if (r == c) CNum(BigDecimal.ONE, BigDecimal.ZERO) else ZERO_C }) }
        }.toMutableList()
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { augmented[it][column].absDouble() ?: Double.MAX_VALUE } ?: column
            if (augmented[pivot][column].isZero) throw EvaluationException(ErrorCode.DOMAIN, "Matrix is singular")
            if (pivot != column) { val row = augmented[column]; augmented[column] = augmented[pivot]; augmented[pivot] = row }
            val diagonal = augmented[column][column]
            for (c in 0 until 2 * n) augmented[column][c] = augmented[column][c] / diagonal
            for (r in 0 until n) if (r != column) {
                val factor = augmented[r][column]
                for (c in 0 until 2 * n) augmented[r][c] = augmented[r][c] - factor * augmented[column][c]
            }
        }
        return Val.Mat(augmented.map { it.drop(n) })
    }

    private fun transpose(source: List<List<CNum>>): Val.Mat {
        if (source.isEmpty() || source.first().isEmpty() || source.any { it.size != source.first().size }) {
            throw EvaluationException(ErrorCode.ARGUMENT, "Matrix must be rectangular")
        }
        return Val.Mat(source.first().indices.map { c -> source.map { row -> row[c] } })
    }

    private fun linearSolve(matrix: List<List<CNum>>, rhs: List<CNum>): List<CNum> {
        val n = matrix.size
        if (n == 0 || matrix.any { it.size != n } || rhs.size != n) throw EvaluationException(ErrorCode.ARGUMENT, "linsolve dimensions must match")
        val a = matrix.mapIndexed { index, row -> row.toMutableList().apply { add(rhs[index]) } }.toMutableList()
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { a[it][column].absDouble() ?: Double.MAX_VALUE } ?: column
            if (a[pivot][column].isZero) throw EvaluationException(ErrorCode.DOMAIN, "Linear system is singular")
            if (pivot != column) { val row = a[column]; a[column] = a[pivot]; a[pivot] = row }
            for (row in column + 1 until n) {
                val factor = a[row][column] / a[column][column]
                for (c in column..n) a[row][c] = a[row][c] - factor * a[column][c]
            }
        }
        val solution = MutableList(n) { ZERO_C }
        for (row in n - 1 downTo 0) {
            var value = a[row][n]
            for (c in row + 1 until n) value -= a[row][c] * solution[c]
            solution[row] = value / a[row][row]
        }
        return solution
    }

    private fun polynomialRoots(coefficients: List<CNum>): List<CNum> {
        if (coefficients.any { !it.isReal }) throw EvaluationException(ErrorCode.NEEDS_REAL, "Polynomial coefficients must be real")
        val values = coefficients.map { it.re }.dropWhile { it.signum() == 0 }
        if (values.size < 2 || values.size > 9) throw EvaluationException(ErrorCode.ARGUMENT, "Polynomial degree must be 1..8")
        val degree = values.size - 1
        val leading = values.first()
        if (degree == 1) return listOf(CNum(values[1].negate().divide(leading, MC), BigDecimal.ZERO))
        if (degree == 2) {
            val a = leading; val b = values[1]; val c = values[2]
            val discriminant = b.multiply(b, MC).subtract(BigDecimal(4).multiply(a, MC).multiply(c, MC), MC)
            val root = sqrtOf(CNum(discriminant, BigDecimal.ZERO))
            val denominator = CNum(a.multiply(BigDecimal(2), MC), BigDecimal.ZERO)
            return listOf((CNum(b.negate(), BigDecimal.ZERO) + root) / denominator, (CNum(b.negate(), BigDecimal.ZERO) - root) / denominator)
                .sortedWith(compareBy<CNum>({ it.re }, { it.im }))
        }
        val normalized = values.map { CNum(it.divide(leading, MC), BigDecimal.ZERO) }
        val radius = 1.0 + normalized.drop(1).maxOf { it.re.abs().toDouble() }
        var roots = (0 until degree).map { index ->
            val angle = 2.0 * Math.PI * (index + 0.5) / degree
            fromPolar(radius, angle)
        }
        var converged = false
        for (iteration in 0 until 500) {
            var maxDelta = 0.0
            val next = roots.toMutableList()
            for (i in 0 until degree) {
                var value = normalized.first()
                for (coefficient in normalized.drop(1)) value = value * roots[i] + coefficient
                var denominator = CNum(BigDecimal.ONE, BigDecimal.ZERO)
                for (j in 0 until degree) if (i != j) denominator *= roots[i] - roots[j]
                if (denominator.isZero) continue
                val delta = value / denominator
                next[i] = roots[i] - delta
                maxDelta = maxOf(maxDelta, delta.absDouble() ?: Double.MAX_VALUE)
            }
            roots = next
            if (maxDelta < 1e-13) { converged = true; break }
        }
        if (!converged) throw EvaluationException(ErrorCode.DOMAIN, "Polynomial roots did not converge")
        return roots.sortedWith(compareBy<CNum>({ it.re }, { it.im }))
    }

    private data class UnitDef(val dimension: String, val factor: BigDecimal, val offset: BigDecimal = BigDecimal.ZERO)

    private val UNITS: Map<String, UnitDef> by lazy {
        val units = mutableMapOf<String, UnitDef>()
        fun add(dimension: String, factor: String, vararg names: String, offset: String = "0") {
            val def = UnitDef(dimension, BigDecimal(factor), BigDecimal(offset))
            names.forEach { units[it] = def }
        }
        add("length", "1", "m", "meter", "meters", "metre", "metres")
        add("length", "1000", "km", "kilometer", "kilometers")
        add("length", "0.01", "cm"); add("length", "0.001", "mm"); add("length", "1609.344", "mi", "mile", "miles")
        add("length", "0.3048", "ft", "foot", "feet"); add("length", "0.0254", "in", "inch", "inches"); add("length", "0.9144", "yd", "yard", "yards")
        add("mass", "1", "kg", "kilogram", "kilograms"); add("mass", "0.001", "g", "gram", "grams"); add("mass", "0.000001", "mg")
        add("mass", "0.45359237", "lb", "lbs", "pound", "pounds"); add("mass", "0.028349523125", "oz", "ounce", "ounces"); add("mass", "1000", "tonne", "tonnes", "t")
        add("temperature", "1", "kelvin", "k"); add("temperature", "1", "celsius", "c", offset = "273.15")
        add("temperature", "0.5555555555555555555555555555555556", "fahrenheit", "f", offset = "459.67")
        add("speed", "1", "mps", "m_s"); add("speed", "0.2777777777777777777777777777777778", "kph", "kmh"); add("speed", "0.44704", "mph"); add("speed", "0.5144444444444444444444444444444444", "knot", "knots")
        add("area", "1", "m2", "m²"); add("area", "1000000", "km2", "km²"); add("area", "0.0001", "cm2", "cm²"); add("area", "10000", "ha", "hectare"); add("area", "4046.8564224", "acre", "acres"); add("area", "0.09290304", "ft2", "ft²")
        add("volume", "1", "m3", "m³"); add("volume", "0.001", "l", "liter", "litre"); add("volume", "0.000001", "ml"); add("volume", "0.003785411784", "gal", "gallon", "gallons"); add("volume", "0.0002365882365", "cup", "cups")
        add("pressure", "1", "pa"); add("pressure", "1000", "kpa"); add("pressure", "100000", "bar"); add("pressure", "101325", "atm"); add("pressure", "6894.757293168", "psi")
        add("energy", "1", "j", "joule", "joules"); add("energy", "1000", "kj"); add("energy", "4.184", "cal"); add("energy", "4184", "kcal"); add("energy", "3600", "wh"); add("energy", "3600000", "kwh")
        add("power", "1", "w", "watt", "watts"); add("power", "1000", "kw"); add("power", "745.69987158227", "hp")
        add("data", "0.125", "bit", "bits"); add("data", "1", "byte", "bytes"); add("data", "1000", "kb"); add("data", "1000000", "mb"); add("data", "1000000000", "gb"); add("data", "1000000000000", "tb"); add("data", "1024", "kib"); add("data", "1048576", "mib"); add("data", "1073741824", "gib"); add("data", "1099511627776", "tib")
        add("time", "1", "s", "sec", "second", "seconds"); add("time", "0.001", "ms"); add("time", "60", "min", "minute", "minutes"); add("time", "3600", "h", "hr", "hour", "hours"); add("time", "86400", "day", "days"); add("time", "604800", "week", "weeks")
        add("angle", "1", "rad", "radian", "radians"); add("angle", PI.divide(BigDecimal(180), MC).toPlainString(), "deg", "degree", "degrees"); add("angle", TAU.toPlainString(), "turn", "turns")
        units
    }

    private fun convertUnits(value: CNum, fromName: String, toName: String, fromPosition: Int, toPosition: Int): CNum {
        if (!value.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Unit conversion needs a real value", fromPosition)
        val from = UNITS[fromName] ?: throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown unit '$fromName'", fromPosition)
        val to = UNITS[toName] ?: throw EvaluationException(ErrorCode.UNKNOWN_TOKEN, "Unknown unit '$toName'", toPosition)
        if (from.dimension != to.dimension) throw EvaluationException(ErrorCode.ARGUMENT, "Units must have the same dimension", toPosition)
        val base = value.re.add(from.offset, MC).multiply(from.factor, MC)
        return CNum(base.divide(to.factor, MC).subtract(to.offset, MC), BigDecimal.ZERO)
    }

    private fun futureValue(principal: BigDecimal, percentRate: BigDecimal, periods: BigDecimal): BigDecimal {
        if (periods.signum() < 0) throw EvaluationException(ErrorCode.ARGUMENT, "Periods cannot be negative")
        val factor = power(CNum(BigDecimal.ONE.add(percentRate.divide(HUNDRED, MC), MC), BigDecimal.ZERO), CNum(periods, BigDecimal.ZERO))
        return principal.multiply(factor.toRealChecked(), MC)
    }

    private fun presentValue(future: BigDecimal, percentRate: BigDecimal, periods: BigDecimal): BigDecimal {
        if (periods.signum() < 0) throw EvaluationException(ErrorCode.ARGUMENT, "Periods cannot be negative")
        val factor = power(CNum(BigDecimal.ONE.add(percentRate.divide(HUNDRED, MC), MC), BigDecimal.ZERO), CNum(periods, BigDecimal.ZERO))
        if (factor.isZero) throw EvaluationException(ErrorCode.DIVIDE_BY_ZERO, "Growth factor is zero")
        return future.divide(factor.toRealChecked(), MC)
    }

    private fun payment(principal: BigDecimal, percentRate: BigDecimal, periods: BigDecimal): BigDecimal {
        val n = periods.stripTrailingZeros().intValueExact()
        if (n <= 0) throw EvaluationException(ErrorCode.ARGUMENT, "Payment periods must be positive")
        val rate = percentRate.divide(HUNDRED, MC)
        if (rate.signum() == 0) return principal.divide(BigDecimal(n), MC)
        val growth = power(CNum(BigDecimal.ONE.add(rate, MC), BigDecimal.ZERO), CNum(periods, BigDecimal.ZERO)).toRealChecked()
        val denominator = BigDecimal.ONE.subtract(BigDecimal.ONE.divide(growth, MC), MC)
        if (denominator.signum() == 0) throw EvaluationException(ErrorCode.DOMAIN, "Payment is undefined for this rate")
        return principal.multiply(rate, MC).divide(denominator, MC)
    }

    private fun balance(principal: BigDecimal, percentRate: BigDecimal, periods: BigDecimal, paid: BigDecimal): BigDecimal {
        val n = periods.stripTrailingZeros().intValueExact()
        val k = paid.stripTrailingZeros().intValueExact()
        if (n <= 0 || k !in 0..n) throw EvaluationException(ErrorCode.ARGUMENT, "Payment count must be between 0 and total periods")
        val rate = percentRate.divide(HUNDRED, MC)
        if (rate.signum() == 0) return principal.multiply(BigDecimal(n - k), MC).divide(BigDecimal(n), MC)
        val growth = power(CNum(BigDecimal.ONE.add(rate, MC), BigDecimal.ZERO), CNum(BigDecimal(k), BigDecimal.ZERO)).toRealChecked()
        val pmt = payment(principal, percentRate, periods)
        val annuity = growth.subtract(BigDecimal.ONE, MC).divide(rate, MC)
        return principal.multiply(growth, MC).subtract(pmt.multiply(annuity, MC), MC)
    }

    private fun netPresentValue(percentRate: BigDecimal, cashFlows: List<BigDecimal>): BigDecimal {
        val base = BigDecimal.ONE.add(percentRate.divide(HUNDRED, MC), MC)
        if (base.signum() <= 0) throw EvaluationException(ErrorCode.DOMAIN, "Discount rate must be above −100%")
        var total = BigDecimal.ZERO
        var factor = BigDecimal.ONE
        cashFlows.forEachIndexed { index, cash ->
            if (index > 0) factor = factor.multiply(base, MC)
            total = total.add(cash.divide(factor, MC), MC)
        }
        return total
    }

    private fun internalRate(cashFlows: List<BigDecimal>): BigDecimal {
        if (cashFlows.none { it.signum() < 0 } || cashFlows.none { it.signum() > 0 }) {
            throw EvaluationException(ErrorCode.DOMAIN, "IRR needs positive and negative cash flows")
        }
        // Scan logarithmically in (1+rate), giving stable coverage near −100% and at high rates.
        val minQ = lnDouble(1e-6)
        val maxQ = lnDouble(1e6)
        var priorRate = -99.9999
        var priorValue = netPresentValue(BigDecimal(priorRate, MC), cashFlows)
        for (i in 1..2048) {
            val q = minQ + (maxQ - minQ) * i / 2048.0
            val rate = Math.expm1(q) * 100.0
            val current = netPresentValue(BigDecimal(rate, MC), cashFlows)
            if (current.signum() == 0) return BigDecimal(rate, MC)
            if (priorValue.signum() != current.signum()) {
                var lo = priorRate; var hi = rate; var fLo = priorValue
                repeat(120) {
                    val mid = (lo + hi) / 2.0
                    val fMid = netPresentValue(BigDecimal(mid, MC), cashFlows)
                    if (fMid.abs() < BigDecimal("1e-10") || hi - lo < 1e-10) return BigDecimal(mid, MC)
                    if (fLo.signum() != fMid.signum()) hi = mid else { lo = mid; fLo = fMid }
                }
                return BigDecimal((lo + hi) / 2.0, MC)
            }
            priorRate = rate; priorValue = current
        }
        throw EvaluationException(ErrorCode.DOMAIN, "IRR did not converge")
    }

    private fun lnDouble(value: Double): Double = Math.log(value)

    private const val MAX_VARIADIC = 64

    // -- real scalar implementations (double precision, exact special cases) --

    private val realSin: (Double, AngleMode) -> Double = { x, m ->
        val angle = toRadians(x, m)
        if (m == AngleMode.DEGREES && x % 180.0 == 0.0) 0.0 else Math.sin(angle)
    }
    private val realCos: (Double, AngleMode) -> Double = { x, m ->
        val angle = toRadians(x, m)
        if (m == AngleMode.DEGREES && (x - 90.0) % 180.0 == 0.0) 0.0 else Math.cos(angle)
    }
    private val realTan: (Double, AngleMode) -> Double = { x, m ->
        if (m == AngleMode.DEGREES && (x - 90.0) % 180.0 == 0.0) {
            throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        }
        Math.tan(toRadians(x, m))
    }
    private val realSec: (Double, AngleMode) -> Double = { x, m ->
        val cosine = realCos(x, m)
        if (cosine == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        1.0 / cosine
    }
    private val realCsc: (Double, AngleMode) -> Double = { x, m ->
        val sine = realSin(x, m)
        if (sine == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        1.0 / sine
    }
    private val realCot: (Double, AngleMode) -> Double = { x, m ->
        val tangent = realTan(x, m)
        if (tangent == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        1.0 / tangent
    }

    private val realAsin: (Double, AngleMode) -> Double = { x, m ->
        if (x < -1.0 || x > 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        val r = Math.asin(x)
        if (m == AngleMode.DEGREES) Math.toDegrees(r) else r
    }
    private val realAcos: (Double, AngleMode) -> Double = { x, m ->
        if (x < -1.0 || x > 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        val r = Math.acos(x)
        if (m == AngleMode.DEGREES) Math.toDegrees(r) else r
    }
    private val realAtan: (Double, AngleMode) -> Double = { x, m ->
        val r = Math.atan(x)
        if (m == AngleMode.DEGREES) Math.toDegrees(r) else r
    }
    private val realAsec: (Double, AngleMode) -> Double = { x, m ->
        if (abs(x) < 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        realAcos(1.0 / x, m)
    }
    private val realAcsc: (Double, AngleMode) -> Double = { x, m ->
        if (abs(x) < 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        realAsin(1.0 / x, m)
    }
    private val realAcot: (Double, AngleMode) -> Double = { x, m ->
        // Principal arccot on (0, π): π/2 − atan(x).
        val r = Math.PI / 2.0 - Math.atan(x)
        if (m == AngleMode.DEGREES) Math.toDegrees(r) else r
    }

    private val realSinh: (Double) -> Double = { x -> Math.sinh(x) }
    private val realCosh: (Double) -> Double = { x -> Math.cosh(x) }
    private val realTanh: (Double) -> Double = { x -> Math.tanh(x) }
    private val realSech: (Double) -> Double = { x -> 1.0 / Math.cosh(x) }
    private val realCsch: (Double) -> Double = { x ->
        if (x == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        1.0 / Math.sinh(x)
    }
    private val realCoth: (Double) -> Double = { x ->
        if (x == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        1.0 / Math.tanh(x)
    }
    private val realAsinh: (Double) -> Double = { x -> Math.log(x + Math.sqrt(x * x + 1.0)) }
    private val realAcosh: (Double) -> Double = { x ->
        if (x < 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        Math.log(x + Math.sqrt(x * x - 1.0))
    }
    private val realAtanh: (Double) -> Double = { x ->
        if (abs(x) >= 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        0.5 * Math.log((1.0 + x) / (1.0 - x))
    }
    private val realAsech: (Double) -> Double = { x ->
        if (x <= 0.0 || x > 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        realAcosh(1.0 / x)
    }
    private val realAcsch: (Double) -> Double = { x ->
        if (x == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        realAsinh(1.0 / x)
    }
    private val realAcoth: (Double) -> Double = { x ->
        if (abs(x) <= 1.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        realAtanh(1.0 / x)
    }

    private val realLn: (Double) -> Double = { x ->
        if (x <= 0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        Math.log(x)
    }
    private val realLog10: (Double) -> Double = { x ->
        if (x <= 0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        Math.log10(x)
    }

    private fun toRadians(x: Double, mode: AngleMode): Double =
        if (mode == AngleMode.DEGREES) Math.toRadians(x) else x

    private fun finishReal(result: Double): CNum {
        if (result.isNaN()) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        if (result.isInfinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        return CNum(BigDecimal(result, MC), BigDecimal.ZERO)
    }

    // -- dispatch helpers ----------------------------------------------------

    private fun realOrComplexTrig(
        x: CNum,
        mode: AngleMode,
        real: (Double, AngleMode) -> Double,
        complex: (CNum, AngleMode) -> CNum
    ): CNum = if (x.isReal) finishReal(real(x.re.toDouble(), mode)) else complex(x, mode)

    private fun inverseTrig(
        x: CNum,
        mode: AngleMode,
        real: (Double, AngleMode) -> Double,
        complex: (CNum) -> CNum
    ): CNum = if (x.isReal) finishReal(real(x.re.toDouble(), mode)) else complex(x)

    private fun hyperbolic(x: CNum, real: (Double) -> Double, complex: (CNum) -> CNum): CNum =
        if (x.isReal) finishReal(real(x.re.toDouble())) else complex(x)

    private fun reciprocal(
        x: CNum,
        real: (Double) -> Double,
        complex: (CNum) -> CNum
    ): CNum = if (x.isReal) finishReal(real(x.re.toDouble())) else complex(x)

    private fun reciprocalInverse(
        x: CNum,
        mode: AngleMode,
        real: (Double, AngleMode) -> Double,
        complex: (CNum) -> CNum
    ): CNum = if (x.isReal) finishReal(real(x.re.toDouble(), mode)) else complex(x)

    private fun logOf(x: CNum, real: (Double) -> Double, complex: (CNum) -> CNum): CNum =
        if (x.isReal) finishReal(real(x.re.toDouble())) else complex(x)

    // -- complex core (polar/exponential formulas, principal branch) ----------

    private fun complexExp(z: CNum): CNum {
        val a = z.re.toDouble()
        val b = z.im.toDouble()
        if (!a.isFinite() || !b.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        val magnitude = Math.exp(a)
        if (!magnitude.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        if (magnitude == 0.0) throw EvaluationException(ErrorCode.UNDERFLOW, "Result is too small")
        return fromPolar(magnitude, b)
    }

    private fun complexLn(z: CNum): CNum {
        val magnitude = z.magnitude().toDouble()
        if (magnitude == 0.0) throw EvaluationException(ErrorCode.DOMAIN, "Domain error")
        if (!magnitude.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        return CNum(
            BigDecimal(Math.log(magnitude), MC),
            BigDecimal(z.argument(), MC)
        )
    }

    private fun complexLog10(z: CNum): CNum = complexLn(z) / CNum(Math.log(10.0).toBigDecimal(), BigDecimal.ZERO)

    private fun complexSin(z: CNum, mode: AngleMode): CNum {
        val (a, b) = decompose(z, mode)
        // sin(a+bi) = sin(a)cosh(b) + i cos(a)sinh(b)
        return CNum(
            BigDecimal(Math.sin(a) * Math.cosh(b), MC),
            BigDecimal(Math.cos(a) * Math.sinh(b), MC)
        )
    }

    private fun complexCos(z: CNum, mode: AngleMode): CNum {
        val (a, b) = decompose(z, mode)
        // cos(a+bi) = cos(a)cosh(b) − i sin(a)sinh(b)
        return CNum(
            BigDecimal(Math.cos(a) * Math.cosh(b), MC),
            BigDecimal(-Math.sin(a) * Math.sinh(b), MC)
        )
    }

    private fun complexTan(z: CNum, mode: AngleMode): CNum = complexSin(z, mode) / complexCos(z, mode)
    private fun complexSec(z: CNum, mode: AngleMode): CNum = CNum(BigDecimal.ONE, BigDecimal.ZERO) / complexCos(z, mode)
    private fun complexCsc(z: CNum, mode: AngleMode): CNum = CNum(BigDecimal.ONE, BigDecimal.ZERO) / complexSin(z, mode)
    private fun complexCot(z: CNum, mode: AngleMode): CNum = complexCos(z, mode) / complexSin(z, mode)

    private fun complexSinh(z: CNum): CNum {
        val a = z.re.toDouble()
        val b = z.im.toDouble()
        // sinh(a+bi) = sinh(a)cos(b) + i cosh(a)sin(b)
        return CNum(
            BigDecimal(Math.sinh(a) * Math.cos(b), MC),
            BigDecimal(Math.cosh(a) * Math.sin(b), MC)
        )
    }

    private fun complexCosh(z: CNum): CNum {
        val a = z.re.toDouble()
        val b = z.im.toDouble()
        // cosh(a+bi) = cosh(a)cos(b) + i sinh(a)sin(b)
        return CNum(
            BigDecimal(Math.cosh(a) * Math.cos(b), MC),
            BigDecimal(Math.sinh(a) * Math.sin(b), MC)
        )
    }

    private fun complexTanh(z: CNum): CNum = complexSinh(z) / complexCosh(z)
    private fun complexSech(z: CNum): CNum = CNum(BigDecimal.ONE, BigDecimal.ZERO) / complexCosh(z)
    private fun complexCsch(z: CNum): CNum = CNum(BigDecimal.ONE, BigDecimal.ZERO) / complexSinh(z)
    private fun complexCoth(z: CNum): CNum = complexCosh(z) / complexSinh(z)

    private fun complexAsin(z: CNum, mode: AngleMode): CNum =
        // asin(z) = −i·ln(iz + √(1−z²))
        iTimes(complexLn(iTimes(z) + sqrtOf(CNum(BigDecimal.ONE, BigDecimal.ZERO) - z * z)).unaryMinus())
            .let { wrapAngle(it, mode) }

    private fun complexAcos(z: CNum, mode: AngleMode): CNum {
        val halfPi = if (mode == AngleMode.DEGREES) BigDecimal(90) else PI.divide(BigDecimal(2), MC)
        return CNum(halfPi, BigDecimal.ZERO) - complexAsin(z, mode)
    }

    private fun complexAtan(z: CNum, mode: AngleMode): CNum {
        val i = iTimes(CNum(BigDecimal.ONE, BigDecimal.ZERO))
        val numerator = complexLn(CNum(BigDecimal.ONE, BigDecimal.ZERO) + i * z)
        val denominator = complexLn(CNum(BigDecimal.ONE, BigDecimal.ZERO) - i * z)
        val twoI = i * CNum(BigDecimal(2), BigDecimal.ZERO)
        return wrapAngle(numerator - denominator, mode) / twoI
    }

    private fun complexAsec(z: CNum, mode: AngleMode): CNum = complexAcos(CNum(BigDecimal.ONE, BigDecimal.ZERO) / z, mode)
    private fun complexAcsc(z: CNum, mode: AngleMode): CNum = complexAsin(CNum(BigDecimal.ONE, BigDecimal.ZERO) / z, mode)
    private fun complexAcot(z: CNum, mode: AngleMode): CNum {
        val halfPi = if (mode == AngleMode.DEGREES) BigDecimal(90) else PI.divide(BigDecimal(2), MC)
        return CNum(halfPi, BigDecimal.ZERO) - complexAtan(z, mode)
    }

    private fun complexAsinh(z: CNum): CNum = complexLn(z + sqrtOf(z * z + CNum(BigDecimal.ONE, BigDecimal.ZERO)))
    private fun complexAcosh(z: CNum): CNum = complexLn(z + sqrtOf(z * z - CNum(BigDecimal.ONE, BigDecimal.ZERO)))
    private fun complexAtanh(z: CNum): CNum {
        val one = CNum(BigDecimal.ONE, BigDecimal.ZERO)
        return (complexLn(one + z) - complexLn(one - z)) / CNum(BigDecimal(2), BigDecimal.ZERO)
    }

    private fun complexAsech(z: CNum): CNum = complexAcosh(CNum(BigDecimal.ONE, BigDecimal.ZERO) / z)
    private fun complexAcsch(z: CNum): CNum = complexAsinh(CNum(BigDecimal.ONE, BigDecimal.ZERO) / z)
    private fun complexAcoth(z: CNum): CNum = complexAtanh(CNum(BigDecimal.ONE, BigDecimal.ZERO) / z)

    private fun sqrtOf(z: CNum): CNum {
        if (z.isReal && z.re.signum() >= 0) {
            val d = z.re.toDouble()
            if (d.isInfinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
            return finishReal(Math.sqrt(d))
        }
        // Principal square root via the half-angle form (exact real/imag split).
        val re = z.re.toDouble()
        val im = z.im.toDouble()
        if (!re.isFinite() || !im.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        val magnitude = Math.hypot(re, im)
        val rootRe = Math.sqrt((magnitude + re) / 2.0)
        // im == 0 with re < 0 sits on the branch cut: principal root is +i·√|re|.
        val sign = if (im < 0) -1.0 else 1.0
        val rootIm = sign * Math.sqrt((magnitude - re) / 2.0)
        if (!rootRe.isFinite() || !rootIm.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        return CNum(BigDecimal(rootRe, MC), BigDecimal(rootIm, MC))
    }

    private fun cbrtOf(z: CNum): CNum {
        // Real cube root for real inputs (-8 → -2); principal branch otherwise.
        if (z.isReal) {
            val d = z.re.toDouble()
            return finishReal(Math.cbrt(d))
        }
        return nthRoot(z, CNum(3.toBigDecimal(), BigDecimal.ZERO))
    }

    private fun nthRoot(x: CNum, n: CNum): CNum {
        if (!n.isReal || n.re.stripTrailingZeros().scale() > 0 || n.re.signum() == 0) {
            throw EvaluationException(ErrorCode.ARGUMENT, "Root index needs a nonzero integer")
        }
        if (x.isReal && n.re.abs().toDouble() % 2.0 == 1.0 && x.re.signum() < 0) {
            // Odd real root of a negative real stays real.
            val d = x.re.toDouble()
            val root = -Math.pow(-d, 1.0 / n.re.toDouble())
            return finishReal(root)
        }
        return power(x, CNum(BigDecimal.ONE, BigDecimal.ZERO) / n)
    }

    private fun expOf(z: CNum): CNum {
        if (!z.isReal) return complexExp(z)
        val result = Math.exp(z.re.toDouble())
        if (result == 0.0) throw EvaluationException(ErrorCode.UNDERFLOW, "Result is too small")
        return finishReal(result)
    }

    private fun decompose(z: CNum, mode: AngleMode): Pair<Double, Double> {
        val a = z.re.toDouble()
        val b = z.im.toDouble()
        if (!a.isFinite() || !b.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        val angle = if (mode == AngleMode.DEGREES) Math.toRadians(a) else a
        return angle to b
    }

    private fun wrapAngle(value: CNum, mode: AngleMode): CNum {
        // Inverse trig results honor the angle mode for their real component.
        if (mode == AngleMode.DEGREES) {
            return CNum(value.re.multiply(BigDecimal(180 / Math.PI), MC), value.im.multiply(BigDecimal(180 / Math.PI), MC))
        }
        return value
    }

    private fun iTimes(z: CNum): CNum = CNum(z.im.negate(), z.re)

    private fun toBigDecimal(d: Double): BigDecimal = BigDecimal(d, MC)

    // -- scalar utilities ------------------------------------------------------

    private fun roundHalfUp(v: CNum): BigDecimal {
        if (!v.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Rounding needs real numbers")
        return v.re.setScale(0, RoundingMode.HALF_UP)
    }

    private fun intFunc(v: CNum, op: (Double) -> Double): BigDecimal {
        if (!v.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Rounding needs real numbers")
        val d = v.re.toDouble()
        if (!d.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        val r = op(d)
        return if (Math.abs(r) <= 9.007199254740992e15) BigDecimal(r.toLong()) else BigDecimal(r, MC)
    }

    private fun angleConvert(v: CNum, toDegrees: Boolean): BigDecimal {
        if (!v.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "Angle conversion needs real numbers")
        val d = v.re.toDouble()
        if (!d.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        return if (toDegrees) BigDecimal(Math.toDegrees(d), MC) else BigDecimal(Math.toRadians(d), MC)
    }

    private fun randomInRange(a: CNum, b: CNum, random: () -> Double): CNum {
        val lo = integerArg(a, "rand")
        val hi = integerArg(b, "rand")
        if (lo > hi) throw EvaluationException(ErrorCode.ARGUMENT, "rand needs lo ≤ hi")
        if (hi - lo > 1_000_000_000L) throw EvaluationException(ErrorCode.ARGUMENT, "rand range too large")
        val span = hi - lo + 1
        val value = lo + (random() * span).toLong().coerceAtMost(span - 1)
        return CNum(BigDecimal(value), BigDecimal.ZERO)
    }

    private fun integerArg(v: CNum, what: String): Long {
        if (!v.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "$what needs real integers")
        val stripped = v.re.stripTrailingZeros()
        if (stripped.scale() > 0) throw EvaluationException(ErrorCode.ARGUMENT, "$what needs integers")
        return try {
            stripped.longValueExact()
        } catch (_: ArithmeticException) {
            throw EvaluationException(ErrorCode.OVERFLOW, "$what needs 64-bit integers")
        }
    }

    private fun longValueStatic(v: CNum): Long = integerArg(v, "not")

    private fun gcdLcm(a: CNum, b: CNum, gcd: Boolean): BigDecimal {
        val x = integerArg(a, if (gcd) "gcd" else "lcm").let(::BigIntegerOf)
        val y = integerArg(b, if (gcd) "gcd" else "lcm").let(::BigIntegerOf)
        val result = when {
            gcd -> x.gcd(y)
            x.signum() == 0 || y.signum() == 0 -> java.math.BigInteger.ZERO
            else -> x.divide(x.gcd(y)).multiply(y).abs()
        }
        return BigDecimal(result)
    }

    private fun BigIntegerOf(value: Long): java.math.BigInteger = java.math.BigInteger.valueOf(value)

    private fun arrangements(n: CNum, r: CNum, combinations: Boolean): BigDecimal {
        val nVal = integerArg(n, if (combinations) "nCr" else "nPr")
        val rVal = integerArg(r, if (combinations) "nCr" else "nPr")
        if (nVal < 0 || rVal < 0 || rVal > nVal || nVal > MAX_FACTORIAL) {
            throw EvaluationException(ErrorCode.ARGUMENT, "Needs 0 ≤ r ≤ n ≤ $MAX_FACTORIAL")
        }
        var result = BigDecimal.ONE
        for (i in 0 until rVal.toInt()) {
            val factor = BigDecimal(nVal - i)
            result = result.multiply(factor, MC)
            if (!combinations) continue
            // Divide as we go to keep intermediates small and exact.
            result = result.divide(BigDecimal(i + 1), MC)
        }
        return result
    }

    private fun realList(args: List<CNum>, what: String): List<BigDecimal> = args.map { arg ->
        if (!arg.isReal) throw EvaluationException(ErrorCode.NEEDS_REAL, "$what needs real numbers")
        arg.re
    }

    private fun mean(values: List<BigDecimal>): BigDecimal =
        values.reduce { x, y -> x.add(y, MC) }.divide(BigDecimal(values.size), MC)

    private fun median(values: List<BigDecimal>): BigDecimal {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid]
        else sorted[mid - 1].add(sorted[mid], MC).divide(BigDecimal(2), MC)
    }

    private fun mode(values: List<BigDecimal>): BigDecimal {
        val counts = values.groupingBy { it }.eachCount()
        val maxCount = counts.values.max()
        return counts.entries.filter { it.value == maxCount }.minOf { it.key }
    }

    private fun variance(values: List<BigDecimal>, sample: Boolean): BigDecimal {
        if (sample && values.size < 2) {
            throw EvaluationException(ErrorCode.ARGUMENT, "Sample variance needs ≥ 2 values")
        }
        val mu = mean(values)
        val squared = values.sumOf { v ->
            val d = v.subtract(mu, MC)
            d.multiply(d, MC)
        }
        val denominator = if (sample) values.size - 1 else values.size
        return squared.divide(BigDecimal(denominator), MC)
    }

    private fun standardDeviation(values: List<BigDecimal>, sample: Boolean): BigDecimal {
        val v = variance(values, sample)
        if (v.signum() == 0) return BigDecimal.ZERO
        val d = v.toDouble()
        if (!d.isFinite()) throw EvaluationException(ErrorCode.OVERFLOW, "Overflow")
        return BigDecimal(Math.sqrt(d), MC)
    }

    private val BITWISE_WORDS = listOf("and", "or", "xor", "shl", "shr")
    private val RADIX_PREFIX_CHARS = setOf('x', 'b', 'o')
}
