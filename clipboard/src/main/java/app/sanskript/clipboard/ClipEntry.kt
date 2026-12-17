package app.sanskript.clipboard

/**
 * Represents a saved or history item in the Sanskript Clipboard Manager.
 *
 * @property id Unique stable identifier.
 * @property content Extracted or copied text content.
 * @property timestampMs Creation/copy timestamp.
 * @property isPinned Whether the item is pinned against automatic FIFO cleanup.
 * @property folder Folder category (e.g. "General", "Work", "Personal", "Memes").
 */
data class ClipEntry(
    val id: String,
    val content: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val folder: String = "General"
)
