package app.sanskript.theme

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val reasons: List<String>) : ValidationResult()
}

object ThemeSchemaValidator {

    private val COLOR_REGEX = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")
    private val ID_REGEX = Regex("^[a-z0-9][a-z0-9._-]{2,63}$")

    fun validateTokens(tokens: ThemeTokens): ValidationResult {
        val errors = mutableListOf<String>()

        if (!ID_REGEX.matches(tokens.id)) {
            errors.add("Invalid theme ID format: '${tokens.id}'")
        }
        if (tokens.name.isBlank()) {
            errors.add("Theme name cannot be blank")
        }
        if (tokens.version < 1) {
            errors.add("Theme version must be >= 1")
        }

        val colorsToValidate = mapOf(
            "keyboardBackground" to tokens.colors.keyboardBackground,
            "keyBackground" to tokens.colors.keyBackground,
            "keyPressedBackground" to tokens.colors.keyPressedBackground,
            "functionKeyBackground" to tokens.colors.functionKeyBackground,
            "keyText" to tokens.colors.keyText,
            "keySecondaryText" to tokens.colors.keySecondaryText,
            "accent" to tokens.colors.accent,
            "onAccent" to tokens.colors.onAccent,
            "keyBorder" to tokens.colors.keyBorder,
            "popupBackground" to tokens.colors.popupBackground,
            "popupText" to tokens.colors.popupText,
            "toolbarBackground" to tokens.colors.toolbarBackground,
            "toolbarIcon" to tokens.colors.toolbarIcon,
            "suggestionBackground" to tokens.colors.suggestionBackground,
            "suggestionText" to tokens.colors.suggestionText,
            "spanelBackground" to tokens.colors.spanelBackground,
            "spanelSurface" to tokens.colors.spanelSurface,
            "spanelText" to tokens.colors.spanelText,
            "spanelSecondaryText" to tokens.colors.spanelSecondaryText,
            "danger" to tokens.colors.danger,
            "success" to tokens.colors.success
        )

        for ((name, hex) in colorsToValidate) {
            if (!COLOR_REGEX.matches(hex)) {
                errors.add("Color '$name' has invalid hex format: '$hex'")
            }
        }

        if (errors.isEmpty()) {
            val keyTextContrast = ColorUtils.calculateContrast(tokens.colors.keyText, tokens.colors.keyBackground)
            if (keyTextContrast < 4.5) {
                errors.add("keyText contrast against keyBackground is $keyTextContrast (must be >= 4.5)")
            }

            val keySecondaryContrast = ColorUtils.calculateContrast(tokens.colors.keySecondaryText, tokens.colors.keyBackground)
            if (keySecondaryContrast < 4.5) {
                errors.add("keySecondaryText contrast against keyBackground is $keySecondaryContrast (must be >= 4.5)")
            }

            val accentContrast = ColorUtils.calculateContrast(tokens.colors.onAccent, tokens.colors.accent)
            if (accentContrast < 4.5) {
                errors.add("onAccent contrast against accent is $accentContrast (must be >= 4.5)")
            }

            val spanelContrast = ColorUtils.calculateContrast(tokens.colors.spanelText, tokens.colors.spanelSurface)
            if (spanelContrast < 4.5) {
                errors.add("spanelText contrast against spanelSurface is $spanelContrast (must be >= 4.5)")
            }
        }

        return if (errors.isEmpty()) ValidationResult.Success else ValidationResult.Error(errors)
    }

    fun parseAndValidateJson(jsonStr: String): Pair<ValidationResult, ThemeTokens?> {
        val extractValue = { key: String ->
            val match = Regex("\"$key\"\\s*:\\s*\"([^\"]+)\"").find(jsonStr)
            match?.groupValues?.get(1)
        }

        val id = extractValue("id") ?: return Pair(ValidationResult.Error(listOf("Missing 'id' field")), null)
        val name = extractValue("name") ?: return Pair(ValidationResult.Error(listOf("Missing 'name' field")), null)

        val getColor = { key: String, defaultHex: String ->
            extractValue(key) ?: defaultHex
        }

        val colors = ThemeColors(
            keyboardBackground = getColor("keyboardBackground", "#1C1C1E"),
            keyBackground = getColor("keyBackground", "#2C2C2E"),
            keyPressedBackground = getColor("keyPressedBackground", "#3A3A3D"),
            functionKeyBackground = getColor("functionKeyBackground", "#38383C"),
            keyText = getColor("keyText", "#F2F2F7"),
            keySecondaryText = getColor("keySecondaryText", "#AEAEB2"),
            accent = getColor("accent", "#D6F36A"),
            onAccent = getColor("onAccent", "#111411"),
            keyBorder = getColor("keyBorder", "#00000000"),
            popupBackground = getColor("popupBackground", "#3A3A3D"),
            popupText = getColor("popupText", "#F2F2F7"),
            toolbarBackground = getColor("toolbarBackground", "#1C1C1E"),
            toolbarIcon = getColor("toolbarIcon", "#F2F2F7"),
            suggestionBackground = getColor("suggestionBackground", "#1C1C1E"),
            suggestionText = getColor("suggestionText", "#F2F2F7"),
            spanelBackground = getColor("spanelBackground", "#242426"),
            spanelSurface = getColor("spanelSurface", "#303034"),
            spanelText = getColor("spanelText", "#F2F2F7"),
            spanelSecondaryText = getColor("spanelSecondaryText", "#AEAEB2"),
            danger = getColor("danger", "#FF6B6B"),
            success = getColor("success", "#7BD88F")
        )

        val tokens = ThemeTokens(
            id = id,
            name = name,
            colors = colors
        )

        val validation = validateTokens(tokens)
        return Pair(validation, if (validation is ValidationResult.Success) tokens else null)
    }
}
