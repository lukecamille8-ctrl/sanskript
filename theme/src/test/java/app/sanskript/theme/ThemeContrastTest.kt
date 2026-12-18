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
        assertEquals("#DACDC6", tokens.colors.keyboardBackground)
        assertEquals("#F0ECE8", tokens.colors.keyBackground)
        assertEquals("#F3767D", tokens.colors.accent)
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
        // CR-0002, refined CR-0004: the Paper palette tracks the owner's reference
        // keyboard (warm beige canvas, warm white keycaps, warm charcoal ink,
        // toolbar icons one step lighter, single coral accent).
        val colors = ThemeTokens.paper().colors

        assertEquals("#E7DFDA", colors.functionKeyBackground)
        assertEquals("#252321", colors.keyText)
        assertEquals("#343433", colors.keySecondaryText)
        assertEquals("#68615D", colors.toolbarIcon)
        assertEquals("#F3767D", colors.danger)
        assertEquals("#F3767D", colors.accent)
        assertEquals("#E5DCD5", colors.keyPressedBackground)
        // The accent and the danger color share one coral, so the keyboard reads with a
        // single accent like the reference.
        assertEquals(colors.accent, colors.danger)
    }

    @Test
    fun suggestionText_meetsContrastDirectlyOnTheCanvas() {
        // CR-0003/D-51: the suggestion strip paints no background, so its text must
        // pass WCAG on the raw keyboard canvas for both built-in appearances.
        val paper = ThemeTokens.paper()
        val paperContrast = ColorUtils.calculateContrast(paper.colors.suggestionText, paper.colors.keyboardBackground)
        assertTrue("Paper suggestion text contrast $paperContrast must be >= 4.5", paperContrast >= 4.5)

        val graphite = ThemeTokens.systemDefault(isDark = true)
        val graphiteContrast = ColorUtils.calculateContrast(
            graphite.colors.suggestionText,
            graphite.colors.keyboardBackground
        )
        assertTrue("Graphite suggestion text contrast $graphiteContrast must be >= 4.5", graphiteContrast >= 4.5)
    }

    @Test
    fun libraryPanelText_meetsWcagContrastInPaperAndGraphite() {
        listOf(ThemeTokens.paper(), ThemeTokens.systemDefault(isDark = true)).forEach { tokens ->
            val primaryOnBg = ColorUtils.calculateContrast(tokens.colors.spanelText, tokens.colors.spanelBackground)
            val secondaryOnBg = ColorUtils.calculateContrast(tokens.colors.spanelSecondaryText, tokens.colors.spanelBackground)
            val secondaryOnSurface = ColorUtils.calculateContrast(tokens.colors.spanelSecondaryText, tokens.colors.spanelSurface)
            assertTrue("${tokens.name} spanelText/bg $primaryOnBg >= 4.5", primaryOnBg >= 4.5)
            assertTrue("${tokens.name} spanelSecondaryText/bg $secondaryOnBg >= 4.5", secondaryOnBg >= 4.5)
            assertTrue("${tokens.name} spanelSecondaryText/surface $secondaryOnSurface >= 4.5", secondaryOnSurface >= 4.5)
        }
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
