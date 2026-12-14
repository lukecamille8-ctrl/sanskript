package app.sanskript.actions

sealed class IconValidationResult {
    object Success : IconValidationResult()
    data class Error(
        val missingActions: List<String>,
        val invalidIcons: List<String>
    ) : IconValidationResult()
}

object IconManifestValidator {

    fun validate(registry: ActionRegistry): IconValidationResult {
        val missingActions = mutableListOf<String>()
        val invalidIcons = mutableListOf<String>()

        for (action in registry.getAllActions()) {
            val icon = registry.getIcon(action.id)
            if (icon == null) {
                missingActions.add("Action '${action.id}' is missing an icon manifest entry (IC03 violation)")
            } else {
                if (icon.iconId.isBlank()) {
                    invalidIcons.add("Icon entry for '${action.id}' has a blank iconId")
                }
                if (icon.labelKey.isBlank()) {
                    invalidIcons.add("Icon entry for '${action.id}' has a blank labelKey")
                }
                if (icon.descKey.isBlank()) {
                    invalidIcons.add("Icon entry for '${action.id}' has a blank descKey")
                }
            }
        }

        return if (missingActions.isEmpty() && invalidIcons.isEmpty()) {
            IconValidationResult.Success
        } else {
            IconValidationResult.Error(missingActions, invalidIcons)
        }
    }
}
