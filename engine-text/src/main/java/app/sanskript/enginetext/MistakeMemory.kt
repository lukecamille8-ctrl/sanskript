package app.sanskript.enginetext

import java.security.MessageDigest
import kotlin.math.ln
import kotlin.math.min

/**
 * User-specific typo fast path (T08, AL05, `docs/23_ALGORITHMS.md §6`).
 *
 * Entries are keyed by a hash of the touch-key sequence rather than the literal
 * mistyped string, so the store never keeps raw keystroke text and generalizes
 * across similar slips. At most [maxEntries] entries live in an LRU map; a
 * repeated correction (count >= 2) boosts that candidate on the next decode.
 *
 * @property maxEntries Hard cap on stored entries (never below 1).
 */
class MistakeMemory(private val maxEntries: Int = DEFAULT_MAX_ENTRIES) {
    init {
        require(maxEntries > 0) { "maxEntries must be positive" }
    }

    /**
     * Stored mistake record.
     *
     * @property key Hashed touch-pattern key.
     * @property count Confirmed correction count.
     * @property correction Accepted correction, lowercased.
     */
    data class Entry(val key: String, val count: Int, val correction: String)

    private val lru = object : LinkedHashMap<String, Entry>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?): Boolean =
            size > maxEntries
    }

    /** Number of stored entries. */
    val size: Int get() = lru.size

    /**
     * Records a confirmed correction for the pattern derived from [layoutId] and [touchKeys].
     *
     * @param layoutId Active layout id.
     * @param touchKeys Top key characters of the touch sequence; only the hash is stored.
     * @param correction Accepted word.
     */
    fun record(layoutId: String, touchKeys: String, correction: String) {
        val normalized = correction.trim().lowercase()
        if (normalized.isEmpty() || touchKeys.isEmpty()) return
        val key = patternKey(layoutId, touchKeys)
        val previous = lru[key]
        lru[key] = Entry(
            key = key,
            count = (previous?.count ?: 0) + 1,
            correction = normalized
        )
    }

    /**
     * Boost for candidate [candidate] when the same touch pattern has been corrected
     * at least twice. Proportional to `ln(count)`, capped at [MAX_BONUS].
     *
     * @return Non-negative bonus, zero when no qualifying entry exists.
     */
    fun boost(layoutId: String, touchKeys: String, candidate: String): Double {
        val entry = lru[patternKey(layoutId, touchKeys)] ?: return 0.0
        if (entry.count < MIN_REPEAT_COUNT) return 0.0
        if (entry.correction != candidate.lowercase()) return 0.0
        return min(MAX_BONUS, BONUS_PER_LOG * ln(entry.count.toDouble()))
    }

    /** Returns the stored record for a touch pattern, for diagnostics and tests. */
    fun entryFor(layoutId: String, touchKeys: String): Entry? = lru[patternKey(layoutId, touchKeys)]

    /**
     * Returns the remembered correction when the pattern has been confirmed at least
     * [MIN_REPEAT_COUNT] times, enabling the decoder's constant-time fast path.
     */
    fun preferredCorrection(layoutId: String, touchKeys: String): String? {
        val entry = lru[patternKey(layoutId, touchKeys)] ?: return null
        return if (entry.count >= MIN_REPEAT_COUNT) entry.correction else null
    }

    /** All stored entries, ordered most-recently-used first. */
    fun entries(): List<Entry> = lru.values.toList().asReversed()

    /** Removes every learned mistake; called on incognito or reset (T21). */
    fun clear() {
        lru.clear()
    }

    companion object {
        /** Default LRU cap from `docs/23_ALGORITHMS.md §6`. */
        const val DEFAULT_MAX_ENTRIES: Int = 2000

        /** A pattern must be confirmed at least this many times before it boosts. */
        const val MIN_REPEAT_COUNT: Int = 2

        /** Bonus scaling constant (natural-log units). */
        const val BONUS_PER_LOG: Double = 1.2

        /** Largest possible mistake-memory bonus. */
        const val MAX_BONUS: Double = 1.5

        /**
         * Stable SHA-256 based pattern key for a touch-key sequence on a layout.
         * The returned key is hex text and never contains the raw typed string.
         */
        fun patternKey(layoutId: String, touchKeys: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("$layoutId|$touchKeys".toByteArray(Charsets.UTF_8))
            return digest.take(KEY_BYTES).joinToString("") { byte -> "%02x".format(byte) }
        }

        private const val KEY_BYTES = 12
    }
}

/**
 * Correction Lock (T31, AL06, `docs/23_ALGORITHMS.md §7`).
 *
 * Remembers the most recent autocorrect. A backspace immediately afterwards reverts
 * to the original text and locks that `(original, corrected)` pair for this input
 * session so the decoder never re-applies it.
 */
class CorrectionLock {
    /**
     * Most recently applied correction.
     *
     * @property original Text before autocorrect.
     * @property corrected Text after autocorrect.
     * @property position Start index of the edited word in the composing region.
     * @property timestamp Millisecond clock at application.
     */
    data class Applied(
        val original: String,
        val corrected: String,
        val position: Int,
        val timestamp: Long
    )

    private var lastApplied: Applied? = null
    private val lockedPairs = HashSet<Pair<String, String>>()
    private val lockedWords = HashSet<String>()

    /** Most recent applied correction, or null. */
    val last: Applied? get() = lastApplied

    /** Number of session-locked pairs. */
    val lockedCount: Int get() = lockedPairs.size

    /**
     * Records an autocorrect application. Any previous unlockable pending state is
     * replaced, matching "within 1 keypress" semantics.
     */
    fun recordApplied(original: String, corrected: String, position: Int, timestamp: Long) {
        lastApplied = Applied(
            original = original.lowercase(),
            corrected = corrected.lowercase(),
            position = position,
            timestamp = timestamp
        )
    }

    /** Clears pending revert state after a cursor move or unrelated edit. */
    fun noteOtherEdit() {
        lastApplied = null
    }

    /**
     * Handles a backspace immediately after an autocorrect.
     *
     * @param timestamp Current millisecond clock.
     * @param cursorPosition Optional cursor index; when supplied it must still sit at
     *   the end of the corrected word.
     * @return The original word to restore, or null when there is nothing to revert.
     */
    fun onBackspace(timestamp: Long, cursorPosition: Int? = null): String? {
        val applied = lastApplied ?: return null
        lastApplied = null
        if (timestamp - applied.timestamp > REVERT_WINDOW_MS) return null
        if (cursorPosition != null && cursorPosition != applied.position + applied.corrected.length) {
            return null
        }
        lockedPairs.add(applied.original to applied.corrected)
        lockedWords.add(applied.original)
        return applied.original
    }

    /**
     * True when `(original → corrected)` was reverted in this session and must not be
     * offered by the decoder again.
     */
    fun isLocked(original: String, corrected: String): Boolean =
        (original.lowercase() to corrected.lowercase()) in lockedPairs

    /**
     * True when [original] was restored by an undo and must not be auto-corrected to a
     * different word while the user is still composing it.
     */
    fun isWordLocked(original: String): Boolean = original.lowercase() in lockedWords

    /** Clears all session locks and pending state. */
    fun clear() {
        lastApplied = null
        lockedPairs.clear()
        lockedWords.clear()
    }

    companion object {
        /** A revert is only offered shortly after the correction (single-ish keypress window). */
        const val REVERT_WINDOW_MS: Long = 5_000L
    }
}

/**
 * Suggestion policy (T19, AL07, `docs/23_ALGORITHMS.md §8`).
 *
 * - Freezes visible suggestions while a pointer is down anywhere on the keyboard.
 * - Shows lexically diverse candidates (no duplicates, at minimum edit distance 1).
 * - Suppresses a candidate the user dismissed for the remainder of the word.
 */
class SuggestionPolicy(private val maxVisible: Int = 3) {
    private var frozen = false
    private var current: List<String> = emptyList()
    private var pending: List<String>? = null
    private val dismissed = LinkedHashSet<String>()

    /** True while the suggestion row is frozen. */
    val isFrozen: Boolean get() = frozen

    /** Currently visible suggestions. */
    fun visible(): List<String> = current

    /** Called on `ACTION_DOWN` anywhere on the keyboard. */
    fun onPointerDown() {
        frozen = true
    }

    /** Called on `ACTION_UP`/`ACTION_CANCEL`; applies the latest queued candidates. */
    fun onPointerUp() {
        frozen = false
        val queued = pending
        pending = null
        if (queued != null) {
            current = filter(queued)
        }
    }

    /**
     * Publishes freshly ranked candidates.
     *
     * @return The visible list after applying freeze/diversity/dismissal rules.
     */
    fun update(candidates: List<String>): List<String> {
        if (frozen) {
            pending = candidates
            return current
        }
        current = filter(candidates)
        return current
    }

    /** Suppresses [word] for the rest of the current word. */
    fun dismiss(word: String) {
        val normalized = word.lowercase()
        dismissed.add(normalized)
        current = current.filter { it.lowercase() != normalized }
        pending = pending?.filter { it.lowercase() != normalized }
    }

    /** Resets dismissal memory at a new word. */
    fun beginWord() {
        dismissed.clear()
        current = emptyList()
        pending = null
    }

    /** Clears all state. */
    fun reset() {
        frozen = false
        current = emptyList()
        pending = null
        dismissed.clear()
    }

    private fun filter(candidates: List<String>): List<String> {
        val result = ArrayList<String>(maxVisible)
        val seen = HashSet<String>()
        for (candidate in candidates) {
            val normalized = candidate.lowercase()
            if (normalized in dismissed) continue
            if (normalized in seen) continue
            if (result.any { lexicalDistance(it.lowercase(), normalized) < MIN_DIVERSITY }) continue
            seen.add(normalized)
            result.add(candidate)
            if (result.size >= maxVisible) break
        }
        return result
    }

    private fun lexicalDistance(first: String, second: String): Int {
        if (first == second) return 0
        if (first.isEmpty()) return second.length
        if (second.isEmpty()) return first.length
        var previous = IntArray(second.length + 1) { it }
        for (i in 1..first.length) {
            val current = IntArray(second.length + 1)
            current[0] = i
            for (j in 1..second.length) {
                val cost = if (first[i - 1] == second[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[second.length]
    }

    private companion object {
        /** Any two visible candidates must differ by at least this edit distance. */
        const val MIN_DIVERSITY = 1
    }
}
