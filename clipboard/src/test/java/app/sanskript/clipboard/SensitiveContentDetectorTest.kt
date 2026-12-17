package app.sanskript.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveContentDetectorTest {

    @Test
    fun blocksExtraIsSensitiveAndSecureFieldAndIncognito() {
        assertEquals(
            SensitivityReason.EXTRA_IS_SENSITIVE,
            SensitiveContentDetector.inspect("hello", extraIsSensitive = true).reason
        )
        assertEquals(
            SensitivityReason.SECURE_FIELD,
            SensitiveContentDetector.inspect("hello", isSecureField = true).reason
        )
        assertEquals(
            SensitivityReason.INCOGNITO_MODE,
            SensitiveContentDetector.inspect("hello", isIncognito = true).reason
        )
    }

    @Test
    fun blocksOtpCodesWhenEnabledAndAllowsWhenDisabled() {
        val standalone = SensitiveContentDetector.inspect("482910", excludeOtp = true)
        assertTrue(standalone.isSensitive)
        assertEquals(SensitivityReason.OTP_CODE, standalone.reason)

        val withContext = SensitiveContentDetector.inspect("Your verification code is 938471", excludeOtp = true)
        assertTrue(withContext.isSensitive)
        assertEquals(SensitivityReason.OTP_CODE, withContext.reason)

        val allowed = SensitiveContentDetector.inspect("482910", excludeOtp = false)
        assertFalse(allowed.isSensitive)
    }

    @Test
    fun blocksSecretsAndPaymentCardsWhenEnabled() {
        assertEquals(
            SensitivityReason.SECRET_TOKEN,
            SensitiveContentDetector.inspect("ghp_1234567890abcdefghij123456").reason
        )
        assertEquals(
            SensitivityReason.SECRET_TOKEN,
            SensitiveContentDetector.inspect("password=MySuperSecret99").reason
        )
        assertEquals(
            SensitivityReason.PAYMENT_CARD,
            SensitiveContentDetector.inspect("4242 4242 4242 4242").reason
        )
    }

    @Test
    fun allowsOrdinaryTextAndUrlsAndEmails() {
        assertFalse(SensitiveContentDetector.inspect("See you at 14:30 in Douala").isSensitive)
        assertFalse(SensitiveContentDetector.inspect("https://sanskript.app/docs").isSensitive)
        assertFalse(SensitiveContentDetector.inspect("contact@example.com").isSensitive)
    }
}
