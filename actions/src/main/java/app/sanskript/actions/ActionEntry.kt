package app.sanskript.actions

data class ActionBinding(
    val type: String,
    val key: String? = null,
    val modifier: String? = null,
    val dir: String? = null,
    val page: String? = null,
    val slot: Int? = null
)

data class ActionEntry(
    val id: String,
    val label: String,
    val category: String,
    val impl: String = "",
    val bindings: List<ActionBinding> = emptyList(),
    val doc: String = "",
    val reversible: Boolean = false,
    val network: Boolean = false,
    val flagId: String? = null,
    val minVersion: Int = 1
)
