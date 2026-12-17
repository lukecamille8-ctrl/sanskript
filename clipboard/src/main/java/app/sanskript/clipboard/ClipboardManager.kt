package app.sanskript.clipboard

/**
 * Manages local clipboard history, pinned items, and folder organization.
 */
class ClipboardManager(
    private val maxCapacity: Int = 50
) {
    private val clips = mutableListOf<ClipEntry>()

    fun addClip(text: String, folder: String = "General"): ClipEntry? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null

        // Deduplicate existing identical clip
        clips.removeAll { it.content == trimmed && !it.isPinned }

        val newEntry = ClipEntry(
            id = "clip_" + System.currentTimeMillis() + "_" + clips.size,
            content = trimmed,
            timestampMs = System.currentTimeMillis(),
            isPinned = false,
            folder = folder
        )
        clips.add(0, newEntry)

        // Enforce max capacity for unpinned clips
        val unpinned = clips.filter { !it.isPinned }
        if (unpinned.size > maxCapacity) {
            val toRemove = unpinned.last()
            clips.remove(toRemove)
        }
        return newEntry
    }

    fun getClips(folderFilter: String? = null): List<ClipEntry> {
        val list = if (folderFilter.isNullOrEmpty() || folderFilter == "All") {
            clips
        } else {
            clips.filter { it.folder.equals(folderFilter, ignoreCase = true) }
        }
        // Pinned first, then by timestamp descending
        return list.sortedWith(compareByDescending<ClipEntry> { it.isPinned }.thenByDescending { it.timestampMs })
    }

    fun togglePin(id: String): Boolean {
        val index = clips.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = clips[index]
            val updated = current.copy(isPinned = !current.isPinned)
            clips[index] = updated
            return updated.isPinned
        }
        return false
    }

    fun deleteClip(id: String): Boolean {
        return clips.removeAll { it.id == id }
    }

    fun clearUnpinned() {
        clips.removeAll { !it.isPinned }
    }

    fun getFolders(): List<String> {
        val set = mutableSetOf("General", "Work", "Personal", "Memes")
        set.addAll(clips.map { it.folder })
        return set.toList()
    }
}
