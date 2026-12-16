package app.sanskript.symbols

/** The two primary user-facing libraries (master spec §0; ADR-0010). */
enum class LibraryTab {
    /** Text characters and symbols inserted as text (Unicode-driven). */
    CHARACTERS,

    /** Expressive content: emoji (kaomojis/stickers arrive with later slices). */
    VISUALS,
}

/**
 * Safety class of a character record (master spec §9.4, §20.2).
 * [ADVANCED] records ship in the database but are hidden from ordinary browsing;
 * [EXCLUDED] records are never shipped.
 */
enum class CharacterClass { SAFE, COMBINING, ADVANCED, EXCLUDED }

/** One insertable character record from the pinned Unicode release. */
data class CharacterEntry(
    val codePoint: Int,
    val payload: String,
    val name: String,
    val generalCategory: String,
    val script: String,
    val block: String,
    val aliases: List<String>,
    val age: String,
    val cls: CharacterClass,
)

/** One official RGI emoji record from the pinned Unicode Emoji release. */
data class EmojiEntry(
    /** Exact sequence payload; multi-code-point sequences are kept intact. */
    val sequence: String,
    /** Code points as hex strings (`"1F600 1F3FB"`), the stable identity. */
    val codePoints: String,
    val name: String,
    val group: String,
    val subgroup: String,
    /** emoji-test.txt status (`fully-qualified`, `component`, …). */
    val status: String,
    val age: String,
)

/** A single search/browse result shown in the grid. */
sealed class LibraryItem {
    data class Character(val entry: CharacterEntry) : LibraryItem()

    data class Emoji(val entry: EmojiEntry) : LibraryItem()

    /** Exact payload to commit for this item. */
    val payload: String
        get() = when (this) {
            is Character -> entry.payload
            is Emoji -> entry.sequence
        }

    /** Stable identity surviving data upgrades (master spec §7.3). */
    val stableId: String
        get() = when (this) {
            is Character -> "U+%04X".format(entry.codePoint)
            is Emoji -> entry.codePoints
        }
}

/** A browse category (chip) within one library tab. */
data class LibraryCategory(
    /** Stable category id used for state restoration and persistence. */
    val id: String,
    /** User-facing label. */
    val label: String,
)
