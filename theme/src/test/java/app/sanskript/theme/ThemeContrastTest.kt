package app.sanskript.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

    @Test
    fun defaultGraphiteTheme_contrastPasses() {
        val defaultTokens = ThemeTokens()
        val result = ThemeSchemaValidator.validateTokens(defaultTokens)
        assertTrue("Graphite theme should pass contrast validation", result is ValidationResult.Success)
    }

    @Test
    fun systemDefaultLightTheme_usesPaperPaletteAndPassesContrast() {
        val tokens = ThemeTokens.paper()

        assertEquals("light", tokens.appearance)
        assertEquals("#DACDC5", tokens.colors.keyboardBackground)
        assertEquals("#F0EBE7", tokens.colors.keyBackground)
        assertEquals("#FF7276", tokens.colors.accent)
        assertTrue(
            "Paper theme should pass contrast validation",
            ThemeSchemaValidator.validateTokens(tokens) is ValidationResult.Success
        )
        assertTrue(
            "Paper keycaps should remain distinct from the background",
            ColorUtils.calculateContrast(tokens.colors.keyBackground, tokens.colors.keyboardBackground) >= 1.3
        )
    }

    @Test
    fun paperPalette_matchesTheOwnerReferenceSample() {
        // CR-0002: the Paper palette is sampled from the owner's reference keyboard
        // screenshot (warm beige canvas, warm white keycaps, pale rose function keys,
        // single coral accent).
        val colors = ThemeTokens.paper().colors

        assertEquals("#E7DFDA", colors.functionKeyBackground)
        assertEquals("#1E1E1E", colors.keyText)
        assertEquals("#343433", colors.keySecondaryText)
        assertEquals("#696461", colors.toolbarIcon)
        assertEquals("#FF7276", colors.danger)
        assertEquals("#FF7276", colors.accent)
        // The accent and the danger color share one coral, so the keyboard reads with a
        // single accent like the reference.
        assertEquals(colors.accent, colors.danger)
    }

    @Test
    fun systemDefaultDarkTheme_usesGraphitePalette() {
        val tokens = ThemeTokens.systemDefault(isDark = true)

        assertEquals("dark", tokens.appearance)
        assertEquals(ThemeTokens(), tokens)
    }

    @Test
    fun calculateContrast_accurateValues() {
        val white = "#FFFFFF"
        val black = "#000000"
        val contrast = ColorUtils.calculateContrast(white, black)
        assertEquals(21.0, contrast, 0.1)

        val keyText = "#F2F2F7"
        val keyBg = "#2C2C2E"
        val keyContrast = ColorUtils.calculateContrast(keyText, keyBg)
        assertTrue("Key text contrast $keyContrast should be >= 4.5", keyContrast >= 4.5)
    }

    @Test
    fun lowContrastTheme_failsValidation() {
        val invalidTokens = ThemeTokens(
            id = "test.invalid.lowcontrast",
            name = "Low Contrast",
            colors = ThemeColors(
                keyBackground = "#2C2C2E",
                keyText = "#333333" // low contrast on #2C2C2E
            )
        )
        val result = ThemeSchemaValidator.validateTokens(invalidTokens)
        assertTrue("Low contrast theme must fail validation", result is ValidationResult.Error)
        val errorResult = result as ValidationResult.Error
        assertTrue(errorResult.reasons.any { it.contains("keyText contrast") })
    }
}
