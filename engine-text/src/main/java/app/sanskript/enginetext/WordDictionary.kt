package app.sanskript.enginetext

/**
 * One lexicon entry.
 *
 * @property word Lowercase word.
 * @property language ISO 639-1 language code.
 * @property frequency Relative usage count used as the unigram prior.
 */
data class WordEntry(
    val word: String,
    val language: String = "en",
    val frequency: Long = 1L
) {
    init {
        require(word.isNotBlank()) { "Word must not be blank" }
        require(word == word.lowercase()) { "Dictionary words are stored lowercase" }
        require(frequency > 0) { "Frequency must be positive" }
        require(language.isNotBlank()) { "Language must not be blank" }
    }
}

/**
 * Trie node used by the decoder's prefix walk.
 *
 * @property children Child nodes keyed by character.
 * @property entry Completed word entry when this node terminates a word.
 */
class TrieNode internal constructor() {
    val children: Map<Char, TrieNode> get() = childMap
    internal val childMap: MutableMap<Char, TrieNode> = sortedMapOf()
    var entry: WordEntry? = null
        internal set

    /** True when this node ends a known word. */
    val isWord: Boolean get() = entry != null

    /** Returns the child for [char], or null. */
    fun child(char: Char): TrieNode? = childMap[char]

    /** Number of children, used by bounded decoders. */
    val childCount: Int get() = childMap.size
}

/**
 * Lowercase word dictionary with frequency-ranked entries and a prefix trie.
 *
 * The dictionary is immutable after construction so decoding is deterministic.
 * Personal words and blacklists are supplied separately to [WordDecoder].
 */
class WordDictionary(entries: Iterable<WordEntry>) {
    private val byWord = HashMap<String, WordEntry>()
    val root: TrieNode = TrieNode()

    init {
        for (entry in entries) {
            val normalized = entry.copy(word = entry.word.lowercase())
            val existing = byWord[normalized.word]
            if (existing == null || normalized.frequency > existing.frequency) {
                byWord[normalized.word] = normalized
                insert(normalized)
            }
        }
    }

    /** Number of distinct words. */
    val size: Int get() = byWord.size

    /** Returns the entry for [word], or null. */
    fun entry(word: String): WordEntry? = byWord[word.lowercase()]

    /** True when [word] exists in this dictionary. */
    fun contains(word: String): Boolean = byWord.containsKey(word.lowercase())

    /** All entries, sorted for stable iteration. */
    fun words(): List<WordEntry> = byWord.values.sortedBy(WordEntry::word)

    /** Entries for one language. */
    fun words(language: String): List<WordEntry> = words().filter { it.language == language }

    /** Returns a new dictionary containing only entries in [languages]. */
    fun filterLanguages(languages: Set<String>): WordDictionary =
        WordDictionary(byWord.values.filter { it.language in languages })

    /**
     * Walks [prefix] from the root.
     *
     * @return Terminal node for the prefix, or null when no word starts with it.
     */
    fun nodeFor(prefix: String): TrieNode? {
        var node = root
        for (char in prefix.lowercase()) {
            node = node.child(char) ?: return null
        }
        return node
    }

    private fun insert(entry: WordEntry) {
        var node = root
        for (char in entry.word) {
            node = node.childMap.getOrPut(char) { TrieNode() }
        }
        node.entry = entry
    }

    companion object {
        /**
         * Builds a dictionary from tab-separated `word<TAB>language<TAB>frequency` lines.
         * Blank lines and lines starting with `#` are ignored.
         */
        fun fromTsv(source: String): WordDictionary {
            val entries = source.lineSequence()
                .map(String::trim)
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .map { line ->
                    val parts = line.split('\t')
                    require(parts.size >= 2) { "Lexicon line must have word and language: $line" }
                    WordEntry(
                        word = parts[0].lowercase(),
                        language = parts[1],
                        frequency = parts.getOrNull(2)?.toLongOrNull() ?: 1L
                    )
                }
                .toList()
            return WordDictionary(entries)
        }
    }
}
