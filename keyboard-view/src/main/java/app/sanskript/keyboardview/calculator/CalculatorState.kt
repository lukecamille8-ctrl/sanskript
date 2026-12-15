package app.sanskript.keyboardview.calculator

import app.sanskript.enginemath.calculator.CalculatorEngine
import app.sanskript.enginemath.calculator.CalculatorEngine.AngleMode
import app.sanskript.enginemath.calculator.CalculatorEngine.CNum
import app.sanskript.enginemath.calculator.CalculatorEngine.DisplayForm
import app.sanskript.enginemath.calculator.CalculatorEngine.EvaluationException
import app.sanskript.enginemath.calculator.CalculatorEngine.Val
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.random.Random

/**
 * Pure-Kotlin state + reducer for the bimanual calculator panel (CR-0005, TL01/MF01).
 * No Android types — the view renders [CalculatorLayout] placements from this state and
 * forwards taps to [onKey]; every behavior here is unit-testable (docs/18 §12.0).
 *
 * Bimanual contract: shared center numpad, mirrored left/right operator pairs, a
 * right-hand action zone (⌫ C ↵ =), a left-thumb one-shot ⇧ layer, and an fn drawer of
 * secondary pages. Session-scoped only: no persistence, no logging, no network.
 */
data class CalculatorState(
    val expression: String = "",
    val ans: Val = Val.Num(CNum(BigDecimal.ZERO, BigDecimal.ZERO)),
    /** Null until the user first stores something (M chip hidden while null). */
    val memory: BigDecimal? = null,
    val degrees: Boolean = true,
    val shiftLatched: Boolean = false,
    val drawerPage: CalcDrawerPage? = null,
    val displayForm: DisplayForm = DisplayForm.DECIMAL,
    val radix: Int = 10,
    val precision: Int = 12,
    val rounding: RoundingMode = RoundingMode.HALF_UP,
    val history: List<CalcHistoryEntry> = listOf(),
    val error: CalcError? = null,
    /** True right after `=`: a new number replaces the result, an operator continues it. */
    val awaitingNewNumber: Boolean = false,
    /** Injected for deterministic `rand` (docs/23 §9 golden tests). */
    val random: () -> Double = { Random.Default.nextDouble() }
) {

    // ------------------------------------------------------------------
    // Keypad (primary grid + ⇧ layer)
    // ------------------------------------------------------------------

    /** Primary keypad tap. Returns the new state plus any side effect for the view. */
    fun onKey(id: CalcKeyId): CalcResult {
        val (state, effect) = when (id) {
            CalcKeyId.SHIFT -> copy(shiftLatched = !shiftLatched) to null
            CalcKeyId.FN -> copy(drawerPage = if (drawerPage == null) CalcDrawerPage.MATH else null) to null
            CalcKeyId.EQUALS -> onEquals()
            CalcKeyId.ENTER -> onEnter()
            CalcKeyId.CLEAR -> copy(
                expression = "",
                error = null,
                displayForm = DisplayForm.DECIMAL,
                shiftLatched = false,
                awaitingNewNumber = false
            ) to null
            CalcKeyId.BACKSPACE -> copy(
                expression = backspaced(expression),
                error = null,
                awaitingNewNumber = false
            ) to null
            CalcKeyId.PLUS_MINUS -> copy(expression = toggleSign(expression), error = null) to null
            CalcKeyId.SD -> onSd()
            CalcKeyId.ANS -> appendToken("ans") to null
            CalcKeyId.PAREN_OPEN -> appendToken("(") to null
            CalcKeyId.PAREN_CLOSE -> appendToken(")") to null
            CalcKeyId.PLUS -> appendOperator("+") to null
            CalcKeyId.MINUS -> appendOperator("−") to null
            CalcKeyId.TIMES -> appendOperator("×") to null
            CalcKeyId.DIVIDE -> appendOperator("÷") to null
            CalcKeyId.CARET -> appendOperator("^") to null
            CalcKeyId.PERCENT -> appendPostfix("%") to null
            CalcKeyId.SQRT -> appendToken("√(") to null
            CalcKeyId.DOT -> appendDot() to null
            CalcKeyId.DOUBLE_ZERO -> appendDigits("00") to null
            CalcKeyId.RAND -> appendToken("rand()") to null
            // ⇧ layer tokens (one-shot: reverts after the next key)
            CalcKeyId.SQUARE -> appendToken("^2") to null
            CalcKeyId.CUBE -> appendToken("^3") to null
            CalcKeyId.RECIPROCAL -> appendToken("^(-1)") to null
            CalcKeyId.YROOT -> appendToken("^(1÷") to null
            CalcKeyId.CBRT -> appendToken("cbrt(") to null
            CalcKeyId.ABS -> appendToken("abs(") to null
            // Numpad
            CalcKeyId.D0 -> appendDigits("0") to null
            CalcKeyId.D1 -> appendDigits("1") to null
            CalcKeyId.D2 -> appendDigits("2") to null
            CalcKeyId.D3 -> appendDigits("3") to null
            CalcKeyId.D4 -> appendDigits("4") to null
            CalcKeyId.D5 -> appendDigits("5") to null
            CalcKeyId.D6 -> appendDigits("6") to null
            CalcKeyId.D7 -> appendDigits("7") to null
            CalcKeyId.D8 -> appendDigits("8") to null
            CalcKeyId.D9 -> appendDigits("9") to null
        }
        val unshifted = if (state.shiftLatched && id != CalcKeyId.SHIFT && id != CalcKeyId.FN) {
            state.copy(shiftLatched = false)
        } else {
            state
        }
        return unshifted to effect
    }

    /** Secondary (fn drawer) tap. */
    fun onDrawerItem(page: CalcDrawerPage, item: CalcDrawerItem, longPress: Boolean = false): CalcResult =
        when (item) {
            is CalcDrawerItem.Token -> onDrawerToken(item.token)
            is CalcDrawerItem.MemoryAction -> onMemoryOp(item.op)
            is CalcDrawerItem.AngleChip -> copy(degrees = !degrees) to null
            is CalcDrawerItem.BaseChip -> copy(radix = item.radix) to null
            is CalcDrawerItem.DisplayFormChip -> copy(displayForm = item.form, error = null) to null
            is CalcDrawerItem.PrecisionChip -> copy(precision = item.digits) to null
            is CalcDrawerItem.RoundingChip -> copy(rounding = item.mode) to null
            CalcDrawerItem.SdChip -> onSd()
            is CalcDrawerItem.Info -> this to null
            is CalcDrawerItem.HistoryEntry -> onHistoryEntry(item.index, longPress)
        }

    private fun onDrawerToken(token: String): CalcResult = when {
        token.length == 1 && token[0].isDigit() -> appendDigits(token)
        token == "." -> appendDot()
        token in OPERATOR_TOKENS -> appendOperator(token)
        token == "," -> appendToken(",")
        token == " " -> appendMixedSeparator()
        else -> appendToken(token)
    } to null

    private fun onMemoryOp(op: MemoryOp): CalcResult = when (op) {
        MemoryOp.CLEAR -> copy(memory = null) to null
        MemoryOp.RECALL -> appendValueText(memoryText())
        MemoryOp.ADD, MemoryOp.SUBTRACT -> {
            val value = liveResult().value as? Val.Num
            if (value == null || !value.value.isReal) {
                this to null
            } else {
                val delta = value.value.re
                val next = if (op == MemoryOp.ADD) {
                    (memory ?: BigDecimal.ZERO).add(delta, MATH_CONTEXT)
                } else {
                    (memory ?: BigDecimal.ZERO).subtract(delta, MATH_CONTEXT)
                }
                copy(memory = next) to null
            }
        }
    }

    private fun memoryText(): String = CalculatorEngine.format(memory ?: BigDecimal.ZERO)

    private fun onHistoryEntry(index: Int, longPress: Boolean): CalcResult {
        val record = history.getOrNull(index) ?: return this to null
        return if (longPress) {
            copy(expression = record.expression, error = null, awaitingNewNumber = false) to null
        } else {
            appendValueText(record.resultText)
        }
    }

    // ------------------------------------------------------------------
    // Token composition
    // ------------------------------------------------------------------

    private fun appendDigits(digits: String): CalculatorState {
        val candidate = (if (startsFresh()) "" else expression) + digits
        return copy(
            expression = candidate.take(MAX_EXPRESSION_CHARS),
            error = null,
            awaitingNewNumber = false
        )
    }

    /**
     * True right after `=` (or ↵-continue): a new NUMBER replaces the result on screen,
     * an operator continues from it via `ans`. The expression holds the formatted result
     * at that point, so [awaitingNewNumber] alone decides.
     */
    private fun startsFresh(): Boolean = awaitingNewNumber

    private fun appendDot(): CalculatorState {
        if (startsFresh()) return copy(expression = "0.", error = null, awaitingNewNumber = false)
        val trailing = TRAILING_NUMBER.find(expression)
        return when {
            trailing != null && expression.substring(trailing.range).contains('.') -> this
            else -> copy(
                expression = (expression + if (trailing == null) "0." else ".").take(MAX_EXPRESSION_CHARS),
                error = null,
                awaitingNewNumber = false
            )
        }
    }

    /**
     * Transparent implicit multiplication (docs/18 §12.0): a token that can start an
     * operand gets an explicit `×` when the expression ends a number/closing element —
     * nothing is ever silently multiplied (user text is sacred).
     */
    private fun appendToken(token: String): CalculatorState {
        if (startsFresh() && token.first() in OPERAND_START_CHARS) {
            return copy(expression = token.take(MAX_EXPRESSION_CHARS), error = null, awaitingNewNumber = false)
        }
        val needsTimes = expression.isNotEmpty() &&
            expression.last() in TIMES_TRIGGER_CHARS &&
            token.first() in OPERAND_START_CHARS
        val candidate = expression + (if (needsTimes) "×" else "") + token
        return copy(
            expression = candidate.take(MAX_EXPRESSION_CHARS),
            error = null,
            awaitingNewNumber = false
        )
    }

    /** Inserts a computed value (MR, history result) with the same transparency rules. */
    private fun appendValueText(text: String): CalcResult {
        if (startsFresh() || expression.isEmpty()) {
            return copy(expression = text.take(MAX_EXPRESSION_CHARS), error = null, awaitingNewNumber = false) to null
        }
        val needsTimes = expression.last() in TIMES_TRIGGER_CHARS
        val candidate = expression + (if (needsTimes) "×" else "") + text
        return copy(
            expression = candidate.take(MAX_EXPRESSION_CHARS),
            error = null,
            awaitingNewNumber = false
        ) to null
    }

    private fun appendOperator(operator: String): CalculatorState {
        if (startsFresh()) {
            // Continue from the previous result ("ans×").
            return copy(expression = "ans$operator", error = null, awaitingNewNumber = false)
        }
        if (expression.isEmpty()) {
            // Leading × ÷ ^ % make no sense; leading + / − are unary.
            return if (operator == "−" || operator == "+") {
                copy(expression = operator, error = null, awaitingNewNumber = false)
            } else {
                this
            }
        }
        val last = expression.last()
        return when {
            last == '(' -> if (operator == "−" || operator == "+") {
                copy(expression = expression + operator, error = null)
            } else {
                this
            }
            last in OPERATOR_CHARS -> {
                // Replace the trailing operator; allow a unary minus after it ("5×−3").
                if (operator == "−" && last != '−' && last != '+') {
                    copy(expression = expression + operator, error = null)
                } else {
                    copy(expression = expression.dropLast(1) + operator, error = null)
                }
            }
            else -> copy(expression = (expression + operator).take(MAX_EXPRESSION_CHARS), error = null)
        }
    }

    private fun appendPostfix(postfix: String): CalculatorState {
        if (expression.isEmpty()) return this
        val last = expression.last()
        if (last !in POSTFIX_TRIGGER_CHARS) return this
        return copy(expression = (expression + postfix).take(MAX_EXPRESSION_CHARS), error = null)
    }

    private fun appendMixedSeparator(): CalculatorState {
        if (expression.isEmpty() || expression.last() !in POSTFIX_TRIGGER_CHARS) return this
        return copy(expression = (expression + " ").take(MAX_EXPRESSION_CHARS), error = null)
    }

    /**
     * Removes one token: a function opener, an `ans`/word/operator token, a radix
     * prefix, or a single character — longest suffix match wins.
     */
    private fun backspaced(text: String): String {
        if (text.isEmpty()) return text
        val suffix = BACKSPACE_TOKENS.lastOrNull { text.endsWith(it) }
        return if (suffix != null) text.dropLast(suffix.length) else text.dropLast(1)
    }

    private fun toggleSign(text: String): String {
        if (text.isEmpty()) return "−"
        val last = text.last()
        if (last in OPERATOR_CHARS || last == '(') {
            val previous = text.getOrNull(text.length - 2)
            return if (last == '−' && (previous == null || previous in OPERATOR_CHARS || previous == '(')) {
                text.dropLast(1)
            } else {
                text + "−"
            }
        }
        val match = TRAILING_NUMBER.find(text) ?: return text
        val number = match.groupValues[1]
        val before = text.substring(0, match.range.first)
        val prior = before.getOrNull(before.length - 1)
        return if (prior == '−' && (before.length == 1 || before[before.length - 2] in OPERATOR_CHARS || before[before.length - 2] == '(')) {
            // Already negated: remove the unary minus.
            before.dropLast(1) + number
        } else {
            before + "−" + number
        }
    }

    // ------------------------------------------------------------------
    // Evaluation, memory, history
    // ------------------------------------------------------------------

    private fun onEquals(): CalcResult {
        if (expression.isEmpty()) return this to null
        val (value, failure) = evaluateInternal()
        if (value == null || failure != null) return copy(error = failure) to null
        val resultText = formatForDisplay(value)
        val entry = CalcHistoryEntry(expression = expression, result = value, resultText = resultText)
        return copy(
            expression = resultText,
            ans = value,
            history = (listOf(entry) + history).take(MAX_HISTORY),
            error = null,
            displayForm = DisplayForm.DECIMAL,
            awaitingNewNumber = true
        ) to null
    }

    private fun onEnter(): CalcResult {
        val value = if (expression.isEmpty()) {
            ans
        } else {
            val (evaluated, failure) = evaluateInternal()
            if (evaluated == null || failure != null) return copy(error = failure) to null
            evaluated
        }
        val text = formatForDisplay(value)
        return copy(ans = value, error = null) to CalcEffect.InsertAndClose(text)
    }

    private fun onSd(): CalcResult {
        val value = (liveResult().value as? Val.Num)?.value?.takeIf { it.isReal } ?: return this to null
        val currentText = CalculatorEngine.format(value, displayForm, radix = radix, precision = precision, rounding = rounding)
        val forms = listOf(DisplayForm.DECIMAL, DisplayForm.IMPROPER_FRACTION, DisplayForm.MIXED_NUMBER)
        val startIndex = forms.indexOf(displayForm).coerceAtLeast(0)
        for (step in 1..forms.size) {
            val candidate = forms[(startIndex + step) % forms.size]
            val text = CalculatorEngine.format(value, candidate, radix = radix, precision = precision, rounding = rounding)
            // Skip forms that render identically (engine normalizes "0 1/2" to "1/2" and
            // falls back to decimal for irrationals) — S⇔D must always change the display.
            if (text == currentText) continue
            val next = copy(displayForm = candidate, error = null)
            // After `=` the expression IS the displayed result: rewrite it in the new
            // form so the screen and the re-evaluable expression never disagree.
            return if (awaitingNewNumber) {
                next.copy(expression = text.take(MAX_EXPRESSION_CHARS)) to null
            } else {
                next to null
            }
        }
        return this to null
    }

    /**
     * Display text for a result: base-N gets its literal prefix (`0xFF`) so the value
     * stays re-evaluable after `=`; the engine renders base-N unprefixed and falls back
     * to decimal for non-integers, which must not be prefixed.
     */
    private fun formatForDisplay(value: Val): String {
        val safeRadix = if (value is Val.Num) radix else 10
        val text = CalculatorEngine.format(value, DisplayForm.DECIMAL, radix = safeRadix, precision = precision, rounding = rounding)
        if (safeRadix == 10) return text
        val literal = when (radix) {
            16 -> Regex("[0-9A-Fa-f]+").matches(text)
            8 -> Regex("[0-7]+").matches(text)
            2 -> Regex("[01]+").matches(text)
            else -> false
        }
        return when {
            !literal -> text
            radix == 16 -> "0x$text"
            radix == 2 -> "0b$text"
            else -> "0o$text"
        }
    }

    /** Live evaluation for the display, with the error captured for the caret. */
    fun liveResult(): CalcLive {
        if (expression.isEmpty()) return CalcLive(null, null)
        return try {
            CalcLive(CalculatorEngine.evaluate(expression, angleMode(), ans, random, rounding), null)
        } catch (e: EvaluationException) {
            CalcLive(null, CalcError(code = e.code, message = e.message ?: "Can't evaluate", position = e.position))
        }
    }

    private fun evaluateInternal(): Pair<CalculatorEngine.Val?, CalcError?> = try {
        CalculatorEngine.evaluate(expression, angleMode(), ans, random, rounding) to null
    } catch (e: EvaluationException) {
        null to CalcError(code = e.code, message = e.message ?: "Can't evaluate", position = e.position)
    }

    private fun angleMode(): AngleMode = if (degrees) AngleMode.DEGREES else AngleMode.RADIANS

    /** Clears all session state (panel close). Memory/history intentionally reset. */
    fun reset(): CalculatorState = CalculatorState(random = random)

    // ------------------------------------------------------------------
    // Display text helpers (view reads these directly)
    // ------------------------------------------------------------------

    fun format(value: Val?): String? = value?.let {
        CalculatorEngine.format(it, displayForm, radix = if (it is Val.Num) radix else 10, precision = precision, rounding = rounding)
    }

    val isMemorySet: Boolean get() = memory != null

    companion object {
        private val MATH_CONTEXT = MathContext(34)
        const val MAX_EXPRESSION_CHARS = 120
        const val MAX_HISTORY = 50

        /** Chars that end an operand and allow an implicit `×` before an operand-start token. */
        private val TIMES_TRIGGER_CHARS = "0123456789)%!i".toSet() + setOf('π', 'τ', 'φ', 'γ')

        /** Tokens that start an operand (letters, constants, open paren, radical). */
        private val OPERAND_START_CHARS = ('a'..'z').toSet() + setOf('A', 'G', 'N', '(', '√', 'π', 'τ', 'φ', 'γ')

        private val OPERATOR_CHARS = "+−×÷^".toSet()
        private val OPERATOR_TOKENS = setOf("+", "−", "×", "÷", "^", "mod", " and ", " or ", " xor ", " shl ", " shr ")
        private val POSTFIX_TRIGGER_CHARS = "0123456789)%!i".toSet() + setOf('π', 'τ', 'φ', 'γ')
        private val TRAILING_NUMBER = Regex("(\\d+\\.?\\d*)$")

        /** Longest-suffix backspace tokens (function openers + multi-char words). */
        val BACKSPACE_TOKENS: List<String> = listOf(
            "sin(", "cos(", "tan(", "asin(", "acos(", "atan(",
            "sinh(", "cosh(", "tanh(", "asinh(", "acosh(", "atanh(",
            "sec(", "csc(", "cot(", "asec(", "acsc(", "acot(",
            "sech(", "csch(", "coth(", "asech(", "acsch(", "acoth(",
            "ln(", "log(", "exp(", "sqrt(", "cbrt(", "root(",
            "abs(", "round(", "floor(", "ceil(", "trunc(",
            "gcd(", "lcm(", "nPr(", "nCr(", "not(", "rand(",
            "deg(", "rad(", "conj(", "re(", "im(", "arg(",
            "mean(", "median(", "mode(", "stdev(", "stdevp(", "var(", "varp(",
            "sum(", "count(", "min(", "max(",
            "ans", "√(", "0x", "0b", "0o", " mod ", " and ", " or ", " xor ", " shl ", " shr "
        )
    }
}

/** Live evaluation snapshot for the display. */
data class CalcLive(val value: Val?, val error: CalcError?)

/** One recorded calculation (history tape, docs/18 §12.0). */
data class CalcHistoryEntry(
    val expression: String,
    val result: Val,
    val resultText: String
)

/** Error surfaced to the display (docs/25 `AMBIGUOUS_INPUT`: caret at [position]). */
data class CalcError(
    val code: CalculatorEngine.ErrorCode,
    val message: String,
    val position: Int
)

/** Side effect the view must perform outside the reducer (input insertion). */
sealed interface CalcEffect {
    /** Insert [text] into the focused field and close the panel (↵ key). */
    data class InsertAndClose(val text: String) : CalcEffect
}

/** Reducer result: new state + optional effect. */
typealias CalcResult = Pair<CalculatorState, CalcEffect?>

enum class MemoryOp { CLEAR, RECALL, ADD, SUBTRACT }

/** fn drawer pages (left thumb, docs/18 §12.0). */
enum class CalcDrawerPage(val label: String) {
    TRIG("Trig"),
    MATH("Math"),
    STATS("Stats"),
    CALC("Calc"),
    MAT("Mat"),
    FIN("Fin"),
    UNITS("Units"),
    MEMORY("Memory"),
    PROG("Prog"),
    FRAC("Frac"),
    SET("Set"),
    HISTORY("History")
}

/** One tappable cell of the fn drawer. */
sealed interface CalcDrawerItem {
    /** Inserts [token] with the same composition rules as keypad keys. */
    data class Token(val label: String, val token: String) : CalcDrawerItem

    data class MemoryAction(val op: MemoryOp, val label: String) : CalcDrawerItem

    /** DEG/RAD toggle. */
    data object AngleChip : CalcDrawerItem

    /** Display-radix chip (programmer mode). */
    data class BaseChip(val radix: Int, val label: String) : CalcDrawerItem

    /** Direct display-form setter (Frac page). */
    data class DisplayFormChip(val form: DisplayForm, val label: String) : CalcDrawerItem

    /** Direct display precision setter (Set page). */
    data class PrecisionChip(val digits: Int, val label: String) : CalcDrawerItem

    /** Direct display rounding setter (Set page). */
    data class RoundingChip(val mode: RoundingMode, val label: String) : CalcDrawerItem

    /** S⇔D cycle. */
    data object SdChip : CalcDrawerItem

    /** Non-interactive explanation/readout cell. */
    data class Info(val label: String) : CalcDrawerItem

    /** History tape row; [index] resolves against [CalculatorState.history]. */
    data class HistoryEntry(val index: Int, val label: String) : CalcDrawerItem
}

/** Drawer content per page (labels may be words here — the drawer is a menu surface). */
object CalcDrawerContent {

    fun items(page: CalcDrawerPage, state: CalculatorState): List<CalcDrawerItem> = when (page) {
        CalcDrawerPage.TRIG -> listOf(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
            "sec", "csc", "cot", "asec", "acsc", "acot",
            "sech", "csch", "coth", "asech", "acsch", "acoth"
        ).map { CalcDrawerItem.Token(it, "$it(") }

        CalcDrawerPage.MATH -> listOf(
            CalcDrawerItem.Token("ln", "ln("),
            CalcDrawerItem.Token("log", "log("),
            CalcDrawerItem.Token("eˣ", "exp("),
            CalcDrawerItem.Token("10ˣ", "10^("),
            CalcDrawerItem.Token("√", "√("),
            CalcDrawerItem.Token("∛", "cbrt("),
            CalcDrawerItem.Token("π", "π"),
            CalcDrawerItem.Token("e", "e"),
            CalcDrawerItem.Token("τ", "τ"),
            CalcDrawerItem.Token("φ", "φ"),
            CalcDrawerItem.Token("γ", "gamma"),
            CalcDrawerItem.Token("i", "i"),
            CalcDrawerItem.Token("!", "!"),
            CalcDrawerItem.Token("nPr", "nPr("),
            CalcDrawerItem.Token("nCr", "nCr("),
            CalcDrawerItem.Token("mod", " mod "),
            CalcDrawerItem.Token("gcd", "gcd("),
            CalcDrawerItem.Token("lcm", "lcm("),
            CalcDrawerItem.Token("rand", "rand("),
            CalcDrawerItem.Token("round", "round("),
            CalcDrawerItem.Token("floor", "floor("),
            CalcDrawerItem.Token("ceil", "ceil("),
            CalcDrawerItem.Token("trunc", "trunc("),
            CalcDrawerItem.Token(",", ",")
        )

        CalcDrawerPage.STATS -> listOf(
            CalcDrawerItem.Token("sum", "sum("),
            CalcDrawerItem.Token("mean", "mean("),
            CalcDrawerItem.Token("median", "median("),
            CalcDrawerItem.Token("mode", "mode("),
            CalcDrawerItem.Token("stdev", "stdev("),
            CalcDrawerItem.Token("stdevp", "stdevp("),
            CalcDrawerItem.Token("var", "var("),
            CalcDrawerItem.Token("varp", "varp("),
            CalcDrawerItem.Token("count", "count("),
            CalcDrawerItem.Token("min", "min("),
            CalcDrawerItem.Token("max", "max("),
            CalcDrawerItem.Token(",", ","),
            CalcDrawerItem.Token("abs", "abs("),
            CalcDrawerItem.Token("conj", "conj("),
            CalcDrawerItem.Token("re", "re("),
            CalcDrawerItem.Token("im", "im("),
            CalcDrawerItem.Token("arg", "arg("),
            CalcDrawerItem.Token("not", "not(")
        ) + CalcDrawerItem.Info("stdev/var = sample · stdevp/varp = population")

        CalcDrawerPage.CALC -> listOf(
            CalcDrawerItem.Token("x", "x"),
            CalcDrawerItem.Token("deriv", "deriv("),
            CalcDrawerItem.Token("∫", "int("),
            CalcDrawerItem.Token("Σ", "Σ("),
            CalcDrawerItem.Token("∏", "∏("),
            CalcDrawerItem.Token("solve", "solve("),
            CalcDrawerItem.Token("roots", "roots("),
            CalcDrawerItem.Token("linsolve", "linsolve("),
            CalcDrawerItem.Token("linreg", "linreg("),
            CalcDrawerItem.Token("corr", "corr("),
            CalcDrawerItem.Token("pchg", "pchg(")
        ) + CalcDrawerItem.Info("Numerical calculus and root search use bounded iterations")

        CalcDrawerPage.MAT -> listOf(
            CalcDrawerItem.Token("[", "["), CalcDrawerItem.Token("]", "]"),
            CalcDrawerItem.Token(";", ";"), CalcDrawerItem.Token(",", ","),
            CalcDrawerItem.Token("det", "det("), CalcDrawerItem.Token("inv", "inv("),
            CalcDrawerItem.Token("transpose", "transpose("), CalcDrawerItem.Token("dot", "dot("),
            CalcDrawerItem.Token("cross", "cross("), CalcDrawerItem.Token("norm", "norm(")
        ) + CalcDrawerItem.Info("× is cross product for 3-vectors · use dot(a,b) for dot product")

        CalcDrawerPage.FIN -> listOf(
            CalcDrawerItem.Token("si", "si("), CalcDrawerItem.Token("ci", "ci("),
            CalcDrawerItem.Token("fv", "fv("), CalcDrawerItem.Token("pv", "pv("),
            CalcDrawerItem.Token("pmt", "pmt("), CalcDrawerItem.Token("bal", "bal("),
            CalcDrawerItem.Token("npv", "npv("), CalcDrawerItem.Token("irr", "irr(")
        ) + CalcDrawerItem.Info("Rate is percent per period · SI returns interest")

        CalcDrawerPage.UNITS -> listOf(
            CalcDrawerItem.Token("convert", "convert("),
            CalcDrawerItem.Info("Length: m km cm mm mi ft in yd"),
            CalcDrawerItem.Token("m", "m"), CalcDrawerItem.Token("km", "km"), CalcDrawerItem.Token("cm", "cm"), CalcDrawerItem.Token("mm", "mm"), CalcDrawerItem.Token("mi", "mi"), CalcDrawerItem.Token("ft", "ft"),
            CalcDrawerItem.Info("Mass: kg g mg lb oz tonne"),
            CalcDrawerItem.Token("kg", "kg"), CalcDrawerItem.Token("g", "g"), CalcDrawerItem.Token("mg", "mg"), CalcDrawerItem.Token("lb", "lb"), CalcDrawerItem.Token("oz", "oz"), CalcDrawerItem.Token("tonne", "tonne"),
            CalcDrawerItem.Info("Temperature: celsius fahrenheit kelvin"),
            CalcDrawerItem.Token("celsius", "celsius"), CalcDrawerItem.Token("fahrenheit", "fahrenheit"), CalcDrawerItem.Token("kelvin", "kelvin"),
            CalcDrawerItem.Info("Speed: mps kph mph knot · area: m2 km2 cm2 ha acre ft2"),
            CalcDrawerItem.Token("mps", "mps"), CalcDrawerItem.Token("kph", "kph"), CalcDrawerItem.Token("mph", "mph"), CalcDrawerItem.Token("knot", "knot"), CalcDrawerItem.Token("m2", "m2"), CalcDrawerItem.Token("km2", "km2"),
            CalcDrawerItem.Token("cm2", "cm2"), CalcDrawerItem.Token("ha", "ha"), CalcDrawerItem.Token("acre", "acre"), CalcDrawerItem.Token("ft2", "ft2"),
            CalcDrawerItem.Info("Volume, pressure, energy, power, data, time, angle also supported"),
            CalcDrawerItem.Token("l", "l"), CalcDrawerItem.Token("ml", "ml"), CalcDrawerItem.Token("gal", "gal"), CalcDrawerItem.Token("pa", "pa"), CalcDrawerItem.Token("kpa", "kpa"), CalcDrawerItem.Token("bar", "bar"),
            CalcDrawerItem.Token("j", "j"), CalcDrawerItem.Token("kj", "kj"), CalcDrawerItem.Token("cal", "cal"), CalcDrawerItem.Token("kcal", "kcal"), CalcDrawerItem.Token("w", "w"), CalcDrawerItem.Token("kw", "kw"),
            CalcDrawerItem.Token("byte", "byte"), CalcDrawerItem.Token("kb", "kb"), CalcDrawerItem.Token("kib", "kib"), CalcDrawerItem.Token("s", "s"), CalcDrawerItem.Token("min", "min"), CalcDrawerItem.Token("h", "h"),
            CalcDrawerItem.Token("rad", "rad"), CalcDrawerItem.Token("deg", "deg")
        )

        CalcDrawerPage.MEMORY -> listOf(
            CalcDrawerItem.MemoryAction(MemoryOp.CLEAR, "MC"),
            CalcDrawerItem.MemoryAction(MemoryOp.RECALL, "MR"),
            CalcDrawerItem.MemoryAction(MemoryOp.ADD, "M+"),
            CalcDrawerItem.MemoryAction(MemoryOp.SUBTRACT, "M−")
        ) + listOf(
            CalcDrawerItem.Info("M = ${CalculatorEngine.format(state.memory ?: BigDecimal.ZERO)}"),
            CalcDrawerItem.Info("ans = ${state.format(state.ans) ?: "0"}")
        ) + CalcDrawerItem.Info("DEG/RAD chip on the display sets the angle mode")

        CalcDrawerPage.PROG -> listOf(
            CalcDrawerItem.BaseChip(10, "DEC"),
            CalcDrawerItem.BaseChip(16, "HEX"),
            CalcDrawerItem.BaseChip(2, "BIN"),
            CalcDrawerItem.BaseChip(8, "OCT"),
            CalcDrawerItem.Token("AND", " and "),
            CalcDrawerItem.Token("OR", " or "),
            CalcDrawerItem.Token("XOR", " xor "),
            CalcDrawerItem.Token("NOT", "not("),
            CalcDrawerItem.Token("«", " shl "),
            CalcDrawerItem.Token("»", " shr "),
            CalcDrawerItem.Token("0x", "0x"),
            CalcDrawerItem.Token("0b", "0b"),
            CalcDrawerItem.Token("0o", "0o"),
            CalcDrawerItem.Token("A", "A"),
            CalcDrawerItem.Token("B", "B"),
            CalcDrawerItem.Token("C", "C"),
            CalcDrawerItem.Token("D", "D"),
            CalcDrawerItem.Token("E", "E"),
            CalcDrawerItem.Token("F", "F")
        ) + CalcDrawerItem.Info("HEX/BIN/OCT render 64-bit two's complement")

        CalcDrawerPage.FRAC -> listOf(
            CalcDrawerItem.SdChip,
            CalcDrawerItem.Token("a/b", "/"),
            CalcDrawerItem.Token("a b/c", " "),
            CalcDrawerItem.DisplayFormChip(DisplayForm.DECIMAL, "→dec"),
            CalcDrawerItem.DisplayFormChip(DisplayForm.IMPROPER_FRACTION, "→a/b"),
            CalcDrawerItem.DisplayFormChip(DisplayForm.MIXED_NUMBER, "→a b/c")
        ) + CalcDrawerItem.Info("S⇔D switches decimal ↔ fraction ↔ mixed")

        CalcDrawerPage.SET -> listOf(
            6, 10, 12, 15, 20
        ).map { digits -> CalcDrawerItem.PrecisionChip(digits, if (state.precision == digits) "$digits*" else "$digits") } +
            listOf(
                CalcDrawerItem.RoundingChip(RoundingMode.HALF_UP, "Half up"),
                CalcDrawerItem.RoundingChip(RoundingMode.HALF_EVEN, "Half even"),
                CalcDrawerItem.RoundingChip(RoundingMode.DOWN, "Down"),
                CalcDrawerItem.RoundingChip(RoundingMode.UP, "Up")
            ) + CalcDrawerItem.Info("Internal calculations keep 34 significant digits")

        CalcDrawerPage.HISTORY ->
            if (state.history.isEmpty()) {
                listOf(CalcDrawerItem.Info("No calculations yet"))
            } else {
                state.history.take(12).mapIndexed { index, entry ->
                    CalcDrawerItem.HistoryEntry(index, "${entry.expression} = ${entry.resultText}")
                }
            }
    }
}
