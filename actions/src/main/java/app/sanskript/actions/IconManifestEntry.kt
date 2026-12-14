package app.sanskript.actions

data class IconManifestEntry(
    val actionId: String,
    val iconId: String,
    val filledIconId: String = iconId,
    val source: String = "material",
    val labelKey: String,
    val descKey: String
)
