package app.sanskript.theme

class ThemeEngine(initialTheme: ThemeTokens = ThemeTokens()) {

    var activeTokens: ThemeTokens = initialTheme
        private set

    fun applyTheme(tokens: ThemeTokens): ValidationResult {
        val result = ThemeSchemaValidator.validateTokens(tokens)
        if (result is ValidationResult.Success) {
            activeTokens = tokens
        }
        return result
    }

    fun applyThemeJson(json: String): ValidationResult {
        val (result, tokens) = ThemeSchemaValidator.parseAndValidateJson(json)
        if (result is ValidationResult.Success && tokens != null) {
            activeTokens = tokens
        }
        return result
    }
}
