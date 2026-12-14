package app.sanskript.enginetext

/** Autocorrect strength modes (T14). */
enum class AutocorrectMode(
    /** Ordering rank for "min strength" composition. */
    val rank: Int,
    /** Largest total edit cost this mode may apply or suggest. */
    val maxEditCost: Double,
    /** Extra score required before overriding a correctly typed dictionary word. */
    val realWordMargin: Double,
    /** Score gap required between the top candidate and the runner-up. */
    val candidateMargin: Double,
    /** Whether the suggestion row may show candidates. */
    val allowsSuggestions: Boolean,
    /** Whether candidates may replace committed text automatically. */
    val allowsApply: Boolean
) {
    /** Never suggests and never corrects. */
    OFF(0, 0.0, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, false, false),

    /** Shows candidates only; never replaces text automatically. */
    SUGGEST(1, 2.6, Double.POSITIVE_INFINITY, 0.05, true, false),

    /** One-key slips and transpositions only; conservative word guard. */
    CONSERVATIVE(2, 0.6, 1.2, 0.35, true, true),

    /** Default: two-key slips allowed with solid dictionary/LM support. */
    BALANCED(3, 1.15, 0.6, 0.10, true, true),

    /** Widest edits and lowest margins. */
    AGGRESSIVE(4, 2.6, 0.2, 0.03, true, true);

    /** Returns the weaker of two modes (used for per-language overrides, T15). */
    fun weaker(other: AutocorrectMode): AutocorrectMode =
        if (other.rank < rank) other else this
}

/** Field kinds the keyboard adapts to (K09). */
enum class FieldKind {
    TEXT,
    EMAIL,
    URL,
    SEARCH,
    NUMBER,
    PHONE,
    PASSWORD,
    CODE,
    LONG_FORM,
    CHAT
}

/**
 * Editor description used by the policy resolver.
 *
 * @property fieldKind Type of editor content.
 * @property incognito One-tap incognito mode (T21).
 * @property noPersonalizedLearningFlag Mirrors Android's `IME_FLAG_NO_PERSONALIZED_LEARNING`.
 * @property secureFlag Mirrors platform secure-field detection.
 * @property autoCorrectEnabled Global autocorrect switch.
 */
data class TypingContext(
    val fieldKind: FieldKind = FieldKind.TEXT,
    val packageName: String? = null,
    val incognito: Boolean = false,
    val noPersonalizedLearningFlag: Boolean = false,
    val secureFlag: Boolean = false,
    val autoCorrectEnabled: Boolean = true
)

/**
 * Resolved behavior for the current editor (K09, K10, T14, T21).
 *
 * @property autocorrectMode Effective strength for this field.
 * @property suggestionsEnabled Whether the suggestion row may show candidates.
 * @property learningEnabled Whether usage may update local learning stores.
 * @property personalizationEnabled Whether personal dictionary/LM personalization applies.
 * @property clipboardEnabled Whether clipboard capture is allowed.
 * @property showPrivacyLock True when the visible privacy lock indicator must appear.
 * @property emojiPredictionsEnabled Whether emoji/sticker suggestions may surface.
 */
data class EffectivePolicy(
    val autocorrectMode: AutocorrectMode,
    val suggestionsEnabled: Boolean,
    val learningEnabled: Boolean,
    val personalizationEnabled: Boolean,
    val clipboardEnabled: Boolean,
    val showPrivacyLock: Boolean,
    val emojiPredictionsEnabled: Boolean,
    val fieldKind: FieldKind
) {
    /** True when no user text may be retained or personalized. */
    val restricted: Boolean get() = !learningEnabled && !personalizationEnabled
}

/**
 * Field-type adaptation and privacy policy resolver (K09, K10, T14, T21).
 */
object TypingPolicyResolver {
    /**
     * Resolves effective behavior for [context] and the user's [baseMode].
     */
    fun resolve(
        context: TypingContext,
        baseMode: AutocorrectMode = AutocorrectMode.BALANCED
    ): EffectivePolicy {
        val secure = context.secureFlag || context.fieldKind == FieldKind.PASSWORD
        val noPersonalization = context.noPersonalizedLearningFlag || context.incognito || secure
        val learning = !noPersonalization
        val fieldMode = when (context.fieldKind) {
            FieldKind.PASSWORD, FieldKind.EMAIL, FieldKind.URL,
            FieldKind.CODE, FieldKind.NUMBER, FieldKind.PHONE -> AutocorrectMode.OFF
            FieldKind.SEARCH -> AutocorrectMode.SUGGEST
            FieldKind.LONG_FORM -> AutocorrectMode.CONSERVATIVE
            FieldKind.CHAT -> AutocorrectMode.BALANCED
            FieldKind.TEXT -> baseMode
        }
        val globalMode = if (context.autoCorrectEnabled) fieldMode else AutocorrectMode.OFF
        val mode = if (secure) AutocorrectMode.OFF else globalMode
        val suggestions = when (context.fieldKind) {
            FieldKind.PASSWORD, FieldKind.EMAIL, FieldKind.URL,
            FieldKind.CODE, FieldKind.NUMBER, FieldKind.PHONE -> false
            else -> mode.allowsSuggestions
        }
        return EffectivePolicy(
            autocorrectMode = mode,
            suggestionsEnabled = suggestions,
            learningEnabled = learning,
            personalizationEnabled = !noPersonalization,
            clipboardEnabled = !secure && !context.incognito,
            showPrivacyLock = secure || context.incognito,
            emojiPredictionsEnabled = !secure && context.fieldKind != FieldKind.PASSWORD &&
                context.fieldKind != FieldKind.CODE && context.fieldKind != FieldKind.NUMBER &&
                context.fieldKind != FieldKind.PHONE && context.fieldKind != FieldKind.URL,
            fieldKind = context.fieldKind
        )
    }
}

/**
 * Personal dictionary + never-correct blacklist + two-use learning rule (T06, T29).
 */
class PersonalStore(
    private val learnThreshold: Int = LEARN_THRESHOLD
) {
    init {
        require(learnThreshold >= 1) { "learnThreshold must be at least 1" }
    }

    private val usageCounts = HashMap<String, Int>()
    private val learned = LinkedHashSet<String>()
    private val blacklist = LinkedHashSet<String>()

    /** Words that reached the learning threshold or were added manually. */
    val learnedWords: Set<String> get() = learned.toSet()

    /** Words the decoder must never suggest or correct to. */
    val blacklistWords: Set<String> get() = blacklist.toSet()

    /** Records one committed use of [word]. Returns true when it just became learned. */
    fun recordUsage(word: String): Boolean {
        val normalized = normalize(word) ?: return false
        val count = (usageCounts[normalized] ?: 0) + 1
        usageCounts[normalized] = count
        return if (count >= learnThreshold) learned.add(normalized) else false
    }

    /** Number of committed uses recorded for [word]. */
    fun usageCount(word: String): Int = usageCounts[normalize(word) ?: ""] ?: 0

    /** Adds [word] to the personal dictionary immediately. */
    fun addPersonal(word: String): Boolean {
        val normalized = normalize(word) ?: return false
        return learned.add(normalized)
    }

    /** Removes [word] from the personal dictionary. */
    fun removePersonal(word: String): Boolean = learned.remove(normalize(word) ?: "")

    /** True when [word] is in the personal dictionary. */
    fun isLearned(word: String): Boolean = normalize(word)?.let { it in learned } == true

    /** Adds [word] to the never-correct blacklist. */
    fun blacklist(word: String): Boolean = normalize(word)?.let { blacklist.add(it) } == true

    /** Removes [word] from the blacklist. */
    fun unblacklist(word: String): Boolean = blacklist.remove(normalize(word) ?: "")

    /** True when [word] must never be suggested or corrected to. */
    fun isBlacklisted(word: String): Boolean = normalize(word)?.let { it in blacklist } == true

    /** Clears all personal data (incognito/reset). */
    fun clear() {
        usageCounts.clear()
        learned.clear()
        blacklist.clear()
    }

    private fun normalize(word: String): String? {
        val trimmed = word.trim().lowercase()
        if (trimmed.isEmpty()) return null
        if (trimmed.any { it.isWhitespace() }) return null
        return trimmed
    }

    companion object {
        /** Names and slang become learned on the second committed use (T06). */
        const val LEARN_THRESHOLD = 2
    }
}

/**
 * Gates all on-device learning behind consent, incognito, and secure-field rules
 * (T09, T21, T40). Touch offsets never move rendered key positions.
 */
class LearningController(
    val touchModel: TouchModel,
    val personalStore: PersonalStore,
    val mistakeMemory: MistakeMemory,
    var calibrationConsent: Boolean = false
) {
    /**
     * Learns an invisible touch offset from a confirmed correction.
     *
     * Requires explicit calibration consent (T40), a policy that allows learning,
     * and a non-restricted field.
     */
    fun recordConfirmedTouch(
        policy: EffectivePolicy,
        intended: Char,
        touchX: Double,
        touchY: Double
    ): Boolean {
        if (!calibrationConsent || !policy.learningEnabled || policy.restricted) return false
        touchModel.learnConfirmedTouch(intended, touchX, touchY)
        return true
    }

    /**
     * Records a committed word into the personal dictionary.
     *
     * @return True when this use crossed the learning threshold.
     */
    fun recordCommittedWord(policy: EffectivePolicy, word: String): Boolean {
        if (!policy.learningEnabled || !policy.personalizationEnabled) return false
        return personalStore.recordUsage(word)
    }

    /**
     * Records a confirmed correction into Mistake Memory using only the touch-pattern hash.
     */
    fun recordConfirmedCorrection(
        policy: EffectivePolicy,
        layoutId: String,
        touchKeys: String,
        correction: String
    ): Boolean {
        if (!policy.learningEnabled || policy.restricted) return false
        mistakeMemory.record(layoutId, touchKeys, correction)
        return true
    }

    /** Clears all learned state across stores. */
    fun resetAll() {
        touchModel.clear()
        personalStore.clear()
        mistakeMemory.clear()
    }
}
