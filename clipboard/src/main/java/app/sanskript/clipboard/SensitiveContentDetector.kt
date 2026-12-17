package app.sanskript.clipboard

/**
 * Reason why a clipboard capture was blocked by privacy/sensitive guards (CL09).
 */
enum class SensitivityReason {
    EXTRA_IS_SENSITIVE,
    SECURE_FIELD,
    INCOGNITO_MODE,
    OTP_CODE,
    SECRET_TOKEN,
    PAYMENT_CARD
}

/**
 * Result of evaluating a candidate clip against privacy and sensitive-content guards.
 */
data class SensitivityResult(
    val isSensitive: Boolean,
    val reason: SensitivityReason? = null
)

/**
 * Pure-Kotlin sensitive-content and privacy guard for clipboard capture (CL09, T21, K10).
 *
 * Never logs or transmits inspected text. All checks execute locally in-memory.
 */
object SensitiveContentDetector {

    private val OTP_CONTEXT_REGEX = Regex(
        """(?i)\b(otp|code|pin|passcode|verification|verify|2fa|token|security\s+code)\b"""
    )
    private val STANDALONE_OTP_REGEX = Regex("""^\s*[A-Z0-9]{0,2}-?\d{4,8}\s*$""")
    private val INLINE_OTP_REGEX = Regex("""\b\d{5,8}\b""")

    private val SECRET_TOKEN_REGEX = Regex(
        """(?i)(sk-[a-z0-9_-]{16,}|ghp_[a-z0-9]{20,}|akia[0-9a-z]{16}|bearer\s+[a-z0-9._-]{20,}|eyJ[a-z0-9_-]{10,}\.[a-z0-9_-]{10,}\.[a-z0-9_-]{10,}|(?:password|passwd|pwd|secret|api[_-]?key)\s*[:=]\s*\S+)"""
    )

    private val CARD_CANDIDATE_REGEX = Regex("""\b(?:\d[ -]?){13,19}\b""")

    /**
     * Evaluates whether [text] should be excluded from clipboard history.
     */
    fun inspect(
        text: String,
        extraIsSensitive: Boolean = false,
        isSecureField: Boolean = false,
        isIncognito: Boolean = false,
        excludeSensitive: Boolean = true,
        excludeOtp: Boolean = true
    ): SensitivityResult {
        if (isSecureField) return SensitivityResult(true, SensitivityReason.SECURE_FIELD)
        if (isIncognito) return SensitivityResult(true, SensitivityReason.INCOGNITO_MODE)
        if (extraIsSensitive) return SensitivityResult(true, SensitivityReason.EXTRA_IS_SENSITIVE)

        val trimmed = text.trim()
        if (trimmed.isEmpty()) return SensitivityResult(false)

        if (excludeOtp) {
            if (STANDALONE_OTP_REGEX.containsMatchIn(trimmed) && trimmed.count { it.isDigit() } in 4..8) {
                return SensitivityResult(true, SensitivityReason.OTP_CODE)
            }
            if (OTP_CONTEXT_REGEX.containsMatchIn(trimmed) && INLINE_OTP_REGEX.containsMatchIn(trimmed)) {
                return SensitivityResult(true, SensitivityReason.OTP_CODE)
            }
        }

        if (excludeSensitive) {
            if (SECRET_TOKEN_REGEX.containsMatchIn(trimmed)) {
                return SensitivityResult(true, SensitivityReason.SECRET_TOKEN)
            }
            if (looksLikePaymentCard(trimmed)) {
                return SensitivityResult(true, SensitivityReason.PAYMENT_CARD)
            }
        }

        return SensitivityResult(false)
    }

    private fun looksLikePaymentCard(text: String): Boolean {
        val match = CARD_CANDIDATE_REGEX.find(text) ?: return false
        val digits = match.value.filter { it.isDigit() }
        if (digits.length !in 13..19) return false
        return passesLuhn(digits)
    }

    private fun passesLuhn(digits: String): Boolean {
        var sum = 0
        var alternate = false
        for (i in digits.lastIndex downTo 0) {
            var n = digits[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }
}
