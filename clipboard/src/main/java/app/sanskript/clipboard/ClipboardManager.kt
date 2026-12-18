package app.sanskript.clipboard

import java.security.MessageDigest

/**
 * Manages local clipboard history, pins, retention/expiry, folders, deduplication, and search
 * (CL01, CL02, CL03, CL04, CL07, CL08, CL09, CL13, CL17).
 *
 * Pure Kotlin and thread-safe via internal synchronization; persists across reboots when
 * paired with [ClipboardStore]. Never logs user clip content.
 */
class ClipboardManager(
    private val maxCapacity: Int = DEFAULT_MAX_CAPACITY,
    private val historyRetentionMs: Long? = DEFAULT_HISTORY_RETENTION_MS,
    private val pinRetentionMs: Long? = null,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private val lock = Any()
    private val clips = mutableListOf<ClipEntry>()
    private var idCounter: Long = 0L
    private var lastKnownMaxTimestampMs: Long = 0L

    var captureEnabled: Boolean = true
    var excludeSensitive: Boolean = true
    var excludeOtp: Boolean = true

    /**
     * Captures [text] into clipboard history after running privacy/sensitive checks.
     *
     * Oversized clips are refused, never truncated: persisting content above
     * [MAX_CLIP_BYTES] would exceed the store's read guard and make the next
     * [ClipboardStore.load] reject the whole history file, pins included. An
     * [htmlText] payload above the cap is dropped (the clip falls back to plain
     * text) rather than losing the clip entirely.
     *
     * @return The newly saved [ClipEntry], or `null` if capture is disabled, blocked by
     *   [SensitiveContentDetector], blank, or above [MAX_CLIP_BYTES].
     */
    fun addClip(
        text: String,
        folder: String = ClipEntry.DEFAULT_FOLDER,
        htmlText: String? = null,
        title: String? = null,
        extraIsSensitive: Boolean = false,
        isSecureField: Boolean = false,
        isIncognito: Boolean = false
    ): ClipEntry? = synchronized(lock) {
        if (!captureEnabled) return null

        val sensitivity = SensitiveContentDetector.inspect(
            text = text,
            extraIsSensitive = extraIsSensitive,
            isSecureField = isSecureField,
            isIncognito = isIncognito,
            excludeSensitive = excludeSensitive,
            excludeOtp = excludeOtp
        )
        if (sensitivity.isSensitive) return null

        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.toByteArray(Charsets.UTF_8).size > MAX_CLIP_BYTES) return null
        val safeHtml = htmlText?.takeIf {
            it.isNotBlank() && it.toByteArray(Charsets.UTF_8).size <= MAX_CLIP_BYTES
        }

        val now = clock()
        val hash = sha256Hex(trimmed)
        val resolvedFolder = folder.trim().ifEmpty { ClipEntry.DEFAULT_FOLDER }
        val detectedType = classifyType(trimmed, hasHtml = !htmlText.isNullOrBlank())
        val resolvedTitle = title?.trim().orEmpty().ifEmpty { generateAutoTitle(trimmed, detectedType) }

        // Preserve existing pin or folder if an identical clip is re-copied (CL13 dedup).
        val existing = clips.firstOrNull { it.contentHash == hash || it.content == trimmed }
        val preservedPinned = existing?.isPinned ?: false
        val preservedFolder = if (folder == ClipEntry.DEFAULT_FOLDER && existing != null) {
            existing.folder
        } else {
            resolvedFolder
        }
        val preservedTitle = if (title.isNullOrBlank() && existing != null && existing.title.isNotBlank()) {
            existing.title
        } else {
            resolvedTitle
        }
        val preservedPinExpiry = if (preservedPinned) existing?.pinExpiresAtMs else null

        if (existing != null) {
            clips.removeAll { it.id == existing.id }
        }

        val entry = ClipEntry(
            id = existing?.id ?: nextId(now),
            content = trimmed,
            title = preservedTitle,
            htmlText = safeHtml,
            clipType = detectedType,
            timestampMs = now,
            expiresAtMs = if (preservedPinned || historyRetentionMs == null) null else now + historyRetentionMs,
            isPinned = preservedPinned,
            pinExpiresAtMs = preservedPinExpiry ?: if (preservedPinned && pinRetentionMs != null) now + pinRetentionMs else null,
            folder = preservedFolder,
            contentHash = hash
        )
        clips.add(0, entry)
        if (now > lastKnownMaxTimestampMs) {
            lastKnownMaxTimestampMs = now
        }

        enforceCapacityLocked()
        entry
    }

    /**
     * Prunes expired clips while honoring wall-clock rollback protection (CL02, docs/23 §16).
     * If [nowMs] moves backward more than [CLOCK_SKEW_TOLERANCE_MS], pruning is skipped so
     * clips are never deleted prematurely.
     *
     * @return Number of expired entries removed.
     */
    fun pruneExpired(nowMs: Long = clock()): Int = synchronized(lock) {
        if (lastKnownMaxTimestampMs > 0L && nowMs < lastKnownMaxTimestampMs - CLOCK_SKEW_TOLERANCE_MS) {
            return 0
        }
        if (nowMs > lastKnownMaxTimestampMs) {
            lastKnownMaxTimestampMs = nowMs
        }
        val before = clips.size
        clips.removeAll { it.isExpired(nowMs) }
        before - clips.size
    }

    /** Returns all clips (pinned first, then most recent), optionally filtered by [folderFilter]. */
    fun getClips(folderFilter: String? = null): List<ClipEntry> = synchronized(lock) {
        val list = if (folderFilter.isNullOrEmpty() || folderFilter == "All") {
            clips.toList()
        } else {
            clips.filter { it.folder.equals(folderFilter, ignoreCase = true) }
        }
        list.sortedWith(compareByDescending<ClipEntry> { it.isPinned }.thenByDescending { it.timestampMs })
    }

    /** Returns only pinned clips, newest first (CL03). */
    fun getPinnedClips(): List<ClipEntry> = synchronized(lock) {
        clips.filter { it.isPinned }.sortedByDescending { it.timestampMs }
    }

    /**
     * Searches clipboard history across content, title, and folder (CL03).
     * Supports multi-token case-insensitive prefix/substring matching.
     */
    fun searchClips(
        query: String,
        pinnedOnly: Boolean = false,
        folderFilter: String? = null
    ): List<ClipEntry> = synchronized(lock) {
        val base = when {
            pinnedOnly -> clips.filter { it.isPinned }
            !folderFilter.isNullOrEmpty() && folderFilter != "All" ->
                clips.filter { it.folder.equals(folderFilter, ignoreCase = true) }
            else -> clips.toList()
        }
        val tokens = query.trim().lowercase().split(WHITESPACE_REGEX).filter { it.isNotEmpty() }
        val filtered = if (tokens.isEmpty()) {
            base
        } else {
            base.filter { entry ->
                val haystack = "${entry.title}\n${entry.content}\n${entry.folder}\n${entry.clipType.name}".lowercase()
                tokens.all { haystack.contains(it) }
            }
        }
        filtered.sortedWith(compareByDescending<ClipEntry> { it.isPinned }.thenByDescending { it.timestampMs })
    }

    /** Toggles pin state for clip [id] and updates its pin expiry accordingly (CL02/CL03). */
    fun togglePin(id: String): Boolean = synchronized(lock) {
        val index = clips.indexOfFirst { it.id == id }
        if (index == -1) return false
        val current = clips[index]
        val nowPinned = !current.isPinned
        val now = clock()
        val updated = current.copy(
            isPinned = nowPinned,
            expiresAtMs = if (nowPinned) null else historyRetentionMs?.let { current.timestampMs + it },
            pinExpiresAtMs = if (nowPinned) pinRetentionMs?.let { now + it } else null
        )
        clips[index] = updated
        nowPinned
    }

    /** Moves clip [id] to [folder] (CL07/CL17). */
    fun moveToFolder(id: String, folder: String): Boolean = synchronized(lock) {
        val cleanFolder = folder.trim()
        if (cleanFolder.isEmpty()) return false
        val index = clips.indexOfFirst { it.id == id }
        if (index == -1) return false
        clips[index] = clips[index].copy(folder = cleanFolder)
        true
    }

    /** Cycles clip [id] to the next available folder and returns the new folder name. */
    fun cycleFolder(id: String): String? = synchronized(lock) {
        val index = clips.indexOfFirst { it.id == id }
        if (index == -1) return null
        val folders = getFolders()
        val currentIdx = folders.indexOfFirst { it.equals(clips[index].folder, ignoreCase = true) }
        val nextFolder = folders[(currentIdx + 1) % folders.size]
        clips[index] = clips[index].copy(folder = nextFolder)
        nextFolder
    }

    /** Renames clip [id]'s title manually (CL04). */
    fun renameClip(id: String, newTitle: String): Boolean = synchronized(lock) {
        val cleanTitle = newTitle.trim()
        if (cleanTitle.isEmpty()) return false
        val index = clips.indexOfFirst { it.id == id }
        if (index == -1) return false
        clips[index] = clips[index].copy(title = cleanTitle)
        true
    }

    /** Deletes clip [id]. */
    fun deleteClip(id: String): Boolean = synchronized(lock) {
        clips.removeAll { it.id == id }
    }

    /** Clears all unpinned clips while keeping pinned items intact. */
    fun clearUnpinned(): Int = synchronized(lock) {
        val before = clips.size
        clips.removeAll { !it.isPinned }
        before - clips.size
    }

    /** Clears every clip including pins (user-initiated clear all). */
    fun clearAll() = synchronized(lock) {
        clips.clear()
    }

    /** Returns available folders: built-in defaults plus any custom folders present on clips. */
    fun getFolders(): List<String> = synchronized(lock) {
        val ordered = LinkedHashSet<String>()
        ordered.add("All")
        ordered.add(ClipEntry.DEFAULT_FOLDER)
        ordered.add("Work")
        ordered.add("Personal")
        ordered.add("Memes")
        clips.forEach { ordered.add(it.folder) }
        ordered.toList()
    }

    /** Returns an immutable snapshot of all clips for persistence. */
    fun exportSnapshot(): List<ClipEntry> = synchronized(lock) { clips.toList() }

    /** Returns the latest seen timestamp for clock-rollback continuity across restarts. */
    fun lastKnownTimestampMs(): Long = synchronized(lock) { lastKnownMaxTimestampMs }

    /** Replaces in-memory state from a persisted snapshot. */
    fun restoreSnapshot(entries: List<ClipEntry>, savedMaxTimestampMs: Long = 0L) = synchronized(lock) {
        clips.clear()
        clips.addAll(entries)
        idCounter = entries.size.toLong()
        val maxEntryTs = entries.maxOfOrNull { it.timestampMs } ?: 0L
        lastKnownMaxTimestampMs = maxOf(savedMaxTimestampMs, maxEntryTs)
        enforceCapacityLocked()
    }

    /** Total number of stored clips. */
    fun size(): Int = synchronized(lock) { clips.size }

    private fun enforceCapacityLocked() {
        val unpinned = clips.filter { !it.isPinned }
        if (unpinned.size > maxCapacity) {
            val excess = unpinned.size - maxCapacity
            val toRemove = unpinned.takeLast(excess).map { it.id }.toSet()
            clips.removeAll { it.id in toRemove }
        }
    }

    private fun nextId(now: Long): String {
        idCounter++
        return "clip_${now}_$idCounter"
    }

    companion object {
        const val DEFAULT_MAX_CAPACITY: Int = 250

        /**
         * Refusal cap per clip in UTF-8 bytes. Generous on purpose (CL01 forbids a tiny
         * fixed cap) while staying below [ClipboardStore] `MAX_STRING_BYTES` so the
         * persisted file always round-trips.
         */
        const val MAX_CLIP_BYTES: Int = 1_000_000
        const val DEFAULT_HISTORY_RETENTION_MS: Long = 24L * 60L * 60L * 1000L
        const val CLOCK_SKEW_TOLERANCE_MS: Long = 5L * 60L * 1000L
        private val WHITESPACE_REGEX = Regex("\\s+")
        private val URL_REGEX = Regex("""(?i)^(https?://|www\.)\S+$""")
        private val EMAIL_REGEX = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
        private val PHONE_REGEX = Regex("""^\+?[0-9][0-9\s().-]{6,18}[0-9]$""")
        private val NUMBER_REGEX = Regex("""^[+-]?(?:\d{1,3}(?:[.,]\d{3})+|\d+)(?:[.,]\d+)?%?$""")
        private val CODE_HINT_REGEX = Regex("""(?m)(^|\s)(fun |val |const |class |import |SELECT |def |#include|\{[\s\S]*\}|=>|->)""")

        /** Classifies clipboard text into a [ClipType] (CL08). */
        fun classifyType(text: String, hasHtml: Boolean = false): ClipType {
            val trimmed = text.trim()
            return when {
                URL_REGEX.matches(trimmed) -> ClipType.URL
                EMAIL_REGEX.matches(trimmed) -> ClipType.EMAIL
                NUMBER_REGEX.matches(trimmed) -> ClipType.NUMBER
                PHONE_REGEX.matches(trimmed) && trimmed.count { it.isDigit() } >= 7 -> ClipType.PHONE
                hasHtml -> ClipType.RICH
                CODE_HINT_REGEX.containsMatchIn(trimmed) -> ClipType.CODE
                else -> ClipType.TEXT
            }
        }

        /** Generates a compact offline heuristic title (CL04). */
        fun generateAutoTitle(text: String, type: ClipType): String {
            val firstLine = text.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }.orEmpty()
            return when (type) {
                ClipType.URL -> firstLine
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .removePrefix("www.")
                    .substringBefore('/')
                    .take(40)
                    .ifEmpty { firstLine.take(40) }
                else -> firstLine.take(48)
            }
        }

        internal fun sha256Hex(text: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(digest.size * 2)
            for (b in digest) {
                val v = b.toInt() and 0xFF
                sb.append(HEX_CHARS[v ushr 4])
                sb.append(HEX_CHARS[v and 0x0F])
            }
            return sb.toString()
        }

        private val HEX_CHARS = "0123456789abcdef".toCharArray()
    }
}
