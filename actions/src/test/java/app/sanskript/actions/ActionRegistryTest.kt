package app.sanskript.actions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ActionRegistryTest {

    private lateinit var registry: ActionRegistry

    @Before
    fun setUp() {
        registry = ActionRegistry()
    }

    @Test
    fun registerActionAndIcon_valid_passesIC03Validation() {
        val copyAction = ActionEntry(
            id = "edit.copy",
            label = "Copy",
            category = "editing",
            doc = "Copies selected text to clipboard",
            reversible = false
        )
        val copyIcon = IconManifestEntry(
            actionId = "edit.copy",
            iconId = "content_copy",
            filledIconId = "content_copy",
            source = "material",
            labelKey = "action_copy_label",
            descKey = "action_copy_desc"
        )

        registry.registerAction(copyAction)
        registry.registerIcon(copyIcon)

        val retrievedAction = registry.getAction("edit.copy")
        assertNotNull(retrievedAction)
        assertEquals("Copy", retrievedAction?.label)

        val retrievedIcon = registry.getIcon("edit.copy")
        assertNotNull(retrievedIcon)
        assertEquals("content_copy", retrievedIcon?.iconId)

        val result = IconManifestValidator.validate(registry)
        assertTrue("Valid action and icon must pass IC03 validation", result is IconValidationResult.Success)
    }

    @Test
    fun actionWithoutIcon_failsIC03Validation() {
        val pasteAction = ActionEntry(
            id = "edit.paste",
            label = "Paste",
            category = "editing"
        )

        registry.registerAction(pasteAction)

        val result = IconManifestValidator.validate(registry)
        assertTrue("Action without icon entry must fail IC03 validation", result is IconValidationResult.Error)
        val error = result as IconValidationResult.Error
        assertTrue(error.missingActions.any { it.contains("edit.paste") })
    }

    @Test
    fun iconWithMissingLabelOrDesc_failsIC03Validation() {
        val deleteAction = ActionEntry(
            id = "delete.glide",
            label = "Glide Delete",
            category = "delete"
        )
        val incompleteIcon = IconManifestEntry(
            actionId = "delete.glide",
            iconId = "backspace",
            labelKey = "", // Blank labelKey
            descKey = "action_delete_desc"
        )

        registry.registerAction(deleteAction)
        registry.registerIcon(incompleteIcon)

        val result = IconManifestValidator.validate(registry)
        assertTrue("Icon with blank labelKey must fail IC03 validation", result is IconValidationResult.Error)
        val error = result as IconValidationResult.Error
        assertTrue(error.invalidIcons.any { it.contains("blank labelKey") })
    }
}
