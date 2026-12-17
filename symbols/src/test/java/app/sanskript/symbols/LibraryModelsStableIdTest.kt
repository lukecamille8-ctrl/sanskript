package app.sanskript.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Stable-ID contract of the library models (CR-0011; master spec §7.3). */
class LibraryModelsStableIdTest {

    @Test
    fun `character stable ids are U plus at least four uppercase hex digits`() {
        assertEquals("U+221E", LibraryItem.Character(infinityEntry()).stableId)
        assertEquals("U+0041", LibraryItem.Character(latinA()).stableId)
    }

    @Test
    fun `emoji stable ids are the hex code point sequence`() {
        val thumbsUp = EmojiEntry(
            sequence = "\uD83D\uDC4D",
            codePoints = "1F44D",
            name = "thumbs up",
            group = "People & Body",
            subgroup = "hand-fingers-open",
            status = "fully-qualified",
            age = "6.0",
        )
        assertEquals("1F44D", LibraryItem.Emoji(thumbsUp).stableId)

        val thumbsUpLight = thumbsUp.copy(
            sequence = "\uD83D\uDC4D\uD83C\uDFFB",
            codePoints = "1F44D 1F3FB",
        )
        assertEquals("1F44D 1F3FB", LibraryItem.Emoji(thumbsUpLight).stableId)
    }

    @Test
    fun `skin tone variants have distinct stable ids`() {
        val base = LibraryItem.Emoji(
            EmojiEntry("x", "1F44D", "thumbs up", "g", "s", "fully-qualified", "6.0")
        )
        val variant = LibraryItem.Emoji(
            EmojiEntry("y", "1F44D 1F3FB", "thumbs up light", "g", "s", "fully-qualified", "6.0")
        )
        assertTrue(base.stableId != variant.stableId)
    }

    @Test
    fun `payload is the exact insert text`() {
        assertEquals("∞", LibraryItem.Character(infinityEntry()).payload)
        val emoji = LibraryItem.Emoji(
            EmojiEntry("\uD83D\uDC4D\uD83C\uDFFB", "1F44D 1F3FB", "t", "g", "s", "fully-qualified", "6.0")
        )
        assertEquals("\uD83D\uDC4D\uD83C\uDFFB", emoji.payload)
    }

    @Test
    fun `stable ids satisfy the user store alphabet`() {
        // Contract with UserLibraryStore.requireValidId: only hex/space/U/+.
        val allowed = "0123456789ABCDEFabcdefU+ "
        val ids = listOf(
            LibraryItem.Character(infinityEntry()).stableId,
            LibraryItem.Character(latinA()).stableId,
            "1F44D 1F3FB",
        )
        for (id in ids) {
            assertTrue(id.all { it in allowed })
        }
    }

    private fun infinityEntry() = CharacterEntry(
        codePoint = 0x221E,
        payload = "∞",
        name = "INFINITY",
        generalCategory = "Sm",
        script = "Zyyy",
        block = "Mathematical Operators",
        aliases = listOf("infinity"),
        age = "1.1",
        cls = CharacterClass.SAFE,
    )

    private fun latinA() = CharacterEntry(
        codePoint = 0x41,
        payload = "A",
        name = "LATIN CAPITAL LETTER A",
        generalCategory = "Lu",
        script = "Latn",
        block = "Basic Latin",
        aliases = emptyList(),
        age = "1.1",
        cls = CharacterClass.SAFE,
    )
}
