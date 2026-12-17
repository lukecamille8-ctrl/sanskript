package app.sanskript.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolLibraryRepositoryTest {

    private val repository = SymbolLibraryRepository()

    @Test
    fun searchCharactersFindsByGlyphAndNameAndCodePoint() {
        val emDash = repository.searchCharacters("—")
        assertEquals(1, emDash.size)
        assertEquals("EM DASH", emDash[0].name)

        val infinity = repository.searchCharacters("infinity")
        assertEquals(1, infinity.size)
        assertEquals("∞", infinity[0].glyph)

        val omegaHex = repository.searchCharacters("u+03a9")
        assertEquals(1, omegaHex.size)
        assertEquals("Ω", omegaHex[0].glyph)
    }

    @Test
    fun searchCharactersFiltersByCategory() {
        val mathItems = repository.searchCharacters("", category = "Mathematics")
        assertTrue(mathItems.isNotEmpty())
        assertTrue(mathItems.all { it.category == "Mathematics" })

        val currencyItems = repository.searchCharacters("", category = "Currency")
        assertTrue(currencyItems.isNotEmpty())
        assertTrue(currencyItems.all { it.category == "Currency" })
    }

    @Test
    fun searchEmojiFindsByShortNameAndTags() {
        val heart = repository.searchEmoji("red heart")
        assertEquals(1, heart.size)
        assertEquals("❤️", heart[0].sequence)

        val party = repository.searchEmoji("celebrate")
        assertEquals(1, party.size)
        assertEquals("🎉", party[0].sequence)
    }

    @Test
    fun searchExpressionsFindsKaomojiAndEmoticons() {
        val shrug = repository.searchExpressions("shrug")
        assertTrue(shrug.isNotEmpty())
        assertEquals("¯\\_(ツ)_/¯", shrug[0].payload)

        val crying = repository.searchExpressions("crying")
        assertTrue(crying.isNotEmpty())
    }

    @Test
    fun recentsAndFavoritesTrackingWorks() {
        repository.addRecent("—")
        repository.addRecent("∞")
        assertEquals(listOf("∞", "—"), repository.getRecents())

        assertTrue(repository.toggleFavorite("—"))
        assertTrue(repository.getFavorites().contains("—"))
        assertFalse(repository.toggleFavorite("—"))
        assertFalse(repository.getFavorites().contains("—"))
    }
}
