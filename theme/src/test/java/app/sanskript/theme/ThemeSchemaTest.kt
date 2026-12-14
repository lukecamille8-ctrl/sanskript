package app.sanskript.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeSchemaTest {

    @Test
    fun validateTokens_validGraphiteTheme_returnsSuccess() {
        val result = ThemeSchemaValidator.validateTokens(ThemeTokens())
        assertTrue("Graphite default tokens should be valid", result is ValidationResult.Success)
    }

    @Test
    fun validateTokens_invalidId_returnsError() {
        val tokens = ThemeTokens(id = "INVALID ID!")
        val result = ThemeSchemaValidator.validateTokens(tokens)
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun parseAndValidateJson_validJson_parsesSuccessfully() {
        val json = """
            {
              "id": "sanskript.test.theme",
              "name": "Test Theme",
              "version": 1,
              "colors": {
                "keyboardBackground": "#1C1C1E",
                "keyBackground": "#2C2C2E",
                "keyText": "#FFFFFF",
                "keySecondaryText": "#AAAAAA",
                "accent": "#D6F36A",
                "onAccent": "#111411",
                "spanelSurface": "#242426",
                "spanelText": "#FFFFFF"
              }
            }
        """.trimIndent()

        val (result, tokens) = ThemeSchemaValidator.parseAndValidateJson(json)
        assertTrue("Parsed JSON should pass validation", result is ValidationResult.Success)
        assertNotNull(tokens)
        assertEquals("sanskript.test.theme", tokens?.id)
        assertEquals("Test Theme", tokens?.name)
    }

    @Test
    fun themeEngine_applyTheme_updatesActiveTokens() {
        val engine = ThemeEngine()
        val newTokens = ThemeTokens(id = "sanskript.graphite.light", name = "Light Paper", appearance = "light")
        val result = engine.applyTheme(newTokens)

        assertTrue(result is ValidationResult.Success)
        assertEquals("sanskript.graphite.light", engine.activeTokens.id)
    }
}
