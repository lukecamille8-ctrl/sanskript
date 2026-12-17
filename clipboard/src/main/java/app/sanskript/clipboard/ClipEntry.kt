package app.sanskript.clipboard

/**
 * High-level content classification for clipboard entries (CL08).
 */
enum class ClipType {
    TEXT,
    URL,
    EMAIL,
    PHONE,
    CODE,
    RICH,
    NUMBER
}

/**
 * Represents a saved or history item in the Sanskript Clipboard Manager.
 *
 * User text is sacred: clip content is never logged and is stored locally only when
 * permitted by [SensitiveContentDetector] and active typing privacy policy.
 *
 * @property id Unique stable identifier.
 * @property content Plain-text payload.
 * @property title Human-readable label (auto-generated heuristic or user-renamed, CL04).
 * @property htmlText Optional sanitized HTML representation preserving rich structure (CL06).
 * @property clipType Detected content type (CL08).
 * @property timestampMs Creation/copy epoch timestamp in milliseconds.
 * @property expiresAtMs Absolute wall-clock expiry epoch ms for history entries (`null` = never, CL02).
 * @property isPinned Whether the item is pinned against automatic expiry and FIFO cleanup.
 * @property pinExpiresAtMs Optional absolute wall-clock expiry epoch ms for pins (`null` = forever, CL02).
 * @property folder Folder/collection category (e.g. "General", "Work", "Personal", "Memes", CL07/CL17).
 * @property contentHash Stable SHA-256 hex digest used for deduplication without storing extra copies.
 */
data class ClipEntry(
    val id: String,
    val content: String,
    val title: String = "",
    val htmlText: String? = null,
    val clipType: ClipType = ClipType.TEXT,
    val timestampMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long? = null,
    val isPinned: Boolean = false,
    val pinExpiresAtMs: Long? = null,
    val folder: String = DEFAULT_FOLDER,
    val contentHash: String = ""
) {
    /** Character count of [content]. */
    val charCount: Int
        get() = content.length

    /** Whitespace-delimited word count of [content]. */
    val wordCount: Int
        get() = content.trim().split(WHITESPACE_REGEX).count { it.isNotEmpty() }

    /** Effective title shown in cards and lists. */
    val displayTitle: String
        get() = title.ifBlank { content.lineSequence().firstOrNull()?.trim().orEmpty().take(48) }

    /**
     * Returns true if this entry has passed its absolute wall-clock expiry at [nowMs].
     * Pinned items use [pinExpiresAtMs] (never expire when null); history items use [expiresAtMs].
     */
    fun isExpired(nowMs: Long): Boolean {
        val deadline = if (isPinned) pinExpiresAtMs else expiresAtMs
        return deadline != null && nowMs >= deadline
    }

    companion object {
        const val DEFAULT_FOLDER: String = "General"
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
