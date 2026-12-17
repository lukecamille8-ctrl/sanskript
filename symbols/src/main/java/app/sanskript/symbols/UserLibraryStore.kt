package app.sanskript.symbols

import java.io.File

/**
 * User-owned library state: favorites and recents (SY06), kept strictly
 * separate per library (master spec §6.5) with stable IDs that survive data
 * upgrades (§7.3).
 *
 * Semantics (master spec §23.2 / §37.2):
 *  - recents record successful insertions only, newest first, capped at 50;
 *  - favorites persist across restarts and are never touched by recents
 *    clearing;
 *  - payloads are never stored here — only stable IDs — so an upgrade can
 *    re-resolve or gracefully drop missing entries.
 *
 * Storage is a single JSON file in the caller-provided directory (no Room yet
 * in this project; docs/24 migrations apply to Room tables, not this file).
 * The persisted shape is `{"schema":1,"favorites":{<section>:[…]},"recents":{…}}`
 * where each record is `{"id":"<stable-id>","ts":<millis>}`. Stable IDs are
 * restricted to `U+XXXX` code points and hex code-point sequences
 * ([LibraryItem.stableId]), so plain serialization without a JSON library is
 * sufficient and keeps the store JVM-unit-testable.
 */
class UserLibraryStore(private val directory: File) {

    data class Record(val stableId: String, val timestamp: Long)

    private data class State(
        val favorites: Map<String, List<Record>>,
        val recents: Map<String, List<Record>>,
    )

    private var state: State = State(emptyMap(), emptyMap())
    private var loaded = false

    /** Loads state once; subsequent calls are no-ops. */
    @Synchronized
    fun load() {
        if (loaded) return
        loaded = true
        val file = storageFile()
        if (!file.exists()) return
        runCatching {
            val text = file.readText()
            if (!text.contains("\"schema\":$SCHEMA")) return
            state = State(
                favorites = readSections(text, "favorites"),
                recents = readSections(text, "recents"),
            )
        }.onFailure { state = State(emptyMap(), emptyMap()) }
    }

    /** Favorites for [tab], insertion order first. */
    @Synchronized
    fun favorites(tab: LibraryTab): List<Record> =
        state.favorites[section(tab)].orEmpty()

    /** Recents for [tab], newest first, capped at [RECENTS_CAP]. */
    @Synchronized
    fun recents(tab: LibraryTab): List<Record> =
        state.recents[section(tab)].orEmpty()

    /** Records a successful insertion of [stableId] into [tab]'s recents. */
    @Synchronized
    fun recordInsertion(tab: LibraryTab, stableId: String, timestamp: Long) {
        requireValidId(stableId)
        val key = section(tab)
        val current = state.recents[key].orEmpty().toMutableList()
        current.removeAll { it.stableId == stableId }
        current.add(0, Record(stableId, timestamp))
        while (current.size > RECENTS_CAP) current.removeAt(current.size - 1)
        state = state.copy(recents = state.recents + (key to current))
        persist()
    }

    /** Adds [stableId] to [tab]'s favorites; no-op when already present. */
    @Synchronized
    fun addFavorite(tab: LibraryTab, stableId: String, timestamp: Long): Boolean {
        requireValidId(stableId)
        val key = section(tab)
        val current = state.favorites[key].orEmpty().toMutableList()
        if (current.any { it.stableId == stableId }) return false
        current.add(Record(stableId, timestamp))
        state = state.copy(favorites = state.favorites + (key to current))
        persist()
        return true
    }

    /** Removes [stableId] from [tab]'s favorites. */
    @Synchronized
    fun removeFavorite(tab: LibraryTab, stableId: String): Boolean {
        val key = section(tab)
        val current = state.favorites[key].orEmpty()
        if (current.none { it.stableId == stableId }) return false
        state = state.copy(
            favorites = state.favorites + (key to current.filterNot { it.stableId == stableId })
        )
        persist()
        return true
    }

    @Synchronized
    fun isFavorite(tab: LibraryTab, stableId: String): Boolean =
        state.favorites[section(tab)].orEmpty().any { it.stableId == stableId }

    /** Clears recents for [tab] only; favorites are never affected. */
    @Synchronized
    fun clearRecents(tab: LibraryTab) {
        val key = section(tab)
        state = state.copy(recents = state.recents + (key to emptyList()))
        persist()
    }

    private fun persist() {
        val file = storageFile()
        runCatching {
            file.parentFile?.mkdirs()
            val json = buildString {
                append("{\"schema\":")
                append(SCHEMA)
                append(",\"favorites\":")
                append(writeSections(state.favorites))
                append(",\"recents\":")
                append(writeSections(state.recents))
                append("}")
            }
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(json)
            if (!tmp.renameTo(file)) {
                file.writeText(json)
                tmp.delete()
            }
        }
    }

    private fun storageFile(): File = File(directory, FILE_NAME)

    private fun readSections(text: String, section: String): Map<String, List<Record>> {
        val result = mutableMapOf<String, List<Record>>()
        for (key in listOf("characters", "visuals")) {
            val records = readRecords(text, section, key)
            if (records.isNotEmpty()) result[key] = records
        }
        return result
    }

    private fun readRecords(text: String, section: String, key: String): List<Record> {
        val sectionMarker = "\"$section\":"
        val sectionStart = text.indexOf(sectionMarker)
        if (sectionStart < 0) return emptyList()
        val keyMarker = "\"$key\":["
        val keyStart = text.indexOf(keyMarker, sectionStart)
        if (keyStart < 0) return emptyList()
        val arrayStart = keyStart + keyMarker.length
        // Each section ends with "]}" or "]},": find the closing bracket of this array.
        val arrayEnd = text.indexOf(']', arrayStart)
        if (arrayEnd < 0) return emptyList()
        val arrayText = text.substring(arrayStart, arrayEnd)
        val records = mutableListOf<Record>()
        for (match in RECORD_REGEX.findAll(arrayText)) {
            val id = match.groupValues[1]
            val ts = match.groupValues[2].toLongOrNull() ?: 0L
            if (id.isNotEmpty()) records.add(Record(id, ts))
        }
        return records
    }

    private fun writeSections(sections: Map<String, List<Record>>): String = buildString {
        append("{")
        var firstSection = true
        for (key in listOf("characters", "visuals")) {
            val records = sections[key].orEmpty()
            if (!firstSection) append(",")
            firstSection = false
            append("\"")
            append(key)
            append("\":[")
            records.forEachIndexed { index, record ->
                if (index > 0) append(",")
                append("{\"id\":\"")
                append(record.stableId)
                append("\",\"ts\":")
                append(record.timestamp)
                append("}")
            }
            append("]")
        }
        append("}")
    }

    private fun section(tab: LibraryTab): String =
        when (tab) {
            LibraryTab.CHARACTERS -> "characters"
            LibraryTab.VISUALS -> "visuals"
        }

    private fun requireValidId(stableId: String) {
        // Defense in depth: keep the simple serializer safe by construction.
        require(stableId.all { it in VALID_ID_CHARS }) {
            "Unsupported stable id: $stableId"
        }
    }

    companion object {
        const val RECENTS_CAP = 50
        const val SCHEMA = 1
        private const val FILE_NAME = "user_library_store.json"

        /** `U+0041`, `1F600 1F3FB` — hex digits, spaces, plus signs. */
        private const val VALID_ID_CHARS = "0123456789ABCDEFabcdefU+ "

        private val RECORD_REGEX = Regex("""\{"id":"([^"]*)","ts":(\d+)\}""")
    }
}
