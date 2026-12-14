package app.sanskript.actions

import java.util.concurrent.ConcurrentHashMap

class ActionRegistry {

    private val actions = ConcurrentHashMap<String, ActionEntry>()
    private val icons = ConcurrentHashMap<String, IconManifestEntry>()

    fun registerAction(action: ActionEntry) {
        actions[action.id] = action
    }

    fun registerIcon(icon: IconManifestEntry) {
        icons[icon.actionId] = icon
    }

    fun getAction(id: String): ActionEntry? = actions[id]

    fun getIcon(actionId: String): IconManifestEntry? = icons[actionId]

    fun getAllActions(): List<ActionEntry> = actions.values.toList()

    fun getAllIcons(): List<IconManifestEntry> = icons.values.toList()

    fun clear() {
        actions.clear()
        icons.clear()
    }
}
