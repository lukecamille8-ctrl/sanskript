package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalAndLockTest {
    @Test
    fun personalWordBecomesLearnedOnSecondUse() {
        val store = PersonalStore()
        assertFalse(store.isLearned("zayd"))
        assertFalse(store.recordUsage("zayd"))
        assertEquals(1, store.usageCount("zayd"))
        assertTrue(store.recordUsage("zayd"))
        assertTrue(store.isLearned("zayd"))
        assertEquals(2, store.usageCount("zayd"))
        assertTrue(store.addPersonal("Sanskript"))
        assertTrue(store.isLearned("sanskript"))
        assertTrue(store.removePersonal("sanskript"))
        assertFalse(store.isLearned("sanskript"))
    }

    @Test
    fun learnedPersonalWordIsProtectedFromAutocorrect() {
        val decoder = BuiltInLexicon.englishDecoder()
        val context = DecodingContext(
            languages = setOf("en"),
            personalWords = setOf("zayd")
        )
        val result = decoder.decode("zayd", context)
        assertEquals("zayd", result.best)
        assertFalse(result.applied)
    }

    @Test
    fun blacklistIsNeverSuggestedOrApplied() {
        val decoder = BuiltInLexicon.englishDecoder()
        val result = decoder.decode(
            "teh",
            DecodingContext(languages = setOf("en"), blacklist = setOf("the"))
        )
        assertNotEquals("the", result.best)
        assertTrue(result.suggestions.none { it.word == "the" })
    }

    @Test
    fun normalModeKeepsIntentionalSlangAndSwearing() {
        val decoder = BuiltInLexicon.englishDecoder()
        for (word in listOf("lol", "btw", "ngl", "tbh", "damn", "shit", "fuck")) {
            val result = decoder.decode(word, DecodingContext(languages = setOf("en")))
            assertEquals(word, result.best)
            assertFalse(result.applied)
        }
    }

    @Test
    fun mistakeMemoryStoresPatternHashNotRawText() {
        val memory = MistakeMemory()
        memory.record("qwerty", "teh", "the")
        memory.record("qwerty", "teh", "the")
        assertEquals(1, memory.size)
        val entry = memory.entryFor("qwerty", "teh")
        assertNotNull(entry)
        assertNotEquals("teh", entry?.key)
        assertFalse(entry?.key.orEmpty().contains("teh"))
        assertEquals(2, entry?.count)
        assertEquals("the", entry?.correction)
        assertTrue(memory.boost("qwerty", "teh", "the") > 0.0)
        assertEquals(0.0, memory.boost("qwerty", "teh", "ten"), 0.0)
    }

    @Test
    fun mistakeMemoryNeedsTwoRepeatsBeforeBoosting() {
        val memory = MistakeMemory()
        memory.record("qwerty", "teh", "the")
        assertEquals(0.0, memory.boost("qwerty", "teh", "the"), 0.0)
        memory.record("qwerty", "teh", "the")
        assertTrue(memory.boost("qwerty", "teh", "the") > 0.0)
    }

    @Test
    fun mistakeMemoryEvictsLeastRecentlyUsedAtCapacityAndClears() {
        val memory = MistakeMemory(maxEntries = 3)
        for (pattern in listOf("aaa", "bbb", "ccc", "ddd")) {
            memory.record("qwerty", pattern, "word$pattern")
        }
        assertEquals(3, memory.size)
        assertNull(memory.entryFor("qwerty", "aaa"))
        assertNotNull(memory.entryFor("qwerty", "ddd"))
        memory.clear()
        assertEquals(0, memory.size)
    }

    @Test
    fun decoderScoreImprovesWithMistakeMemory() {
        val decoder = BuiltInLexicon.englishDecoder()
        val memory = MistakeMemory()
        memory.record("qwerty", "teh", "the")
        memory.record("qwerty", "teh", "the")
        val without = decoder.decode("teh", DecodingContext(languages = setOf("en")))
        val with = decoder.decode(
            "teh",
            DecodingContext(languages = setOf("en"), mistakeMemory = memory)
        )
        val withoutScore = without.suggestions.first { it.word == "the" }.score
        val withScore = with.suggestions.first { it.word == "the" }.score
        assertTrue(withScore > withoutScore)
    }

    @Test
    fun correctionLockRevertsOnBackspaceAndBlocksRepeat() {
        val lock = CorrectionLock()
        lock.recordApplied("teh", "the", position = 0, timestamp = 1_000)
        assertEquals("teh", lock.onBackspace(timestamp = 1_500, cursorPosition = 3))
        assertTrue(lock.isLocked("teh", "the"))
        assertNull(lock.onBackspace(timestamp = 1_600))

        val decoder = BuiltInLexicon.englishDecoder()
        val result = decoder.decode(
            "teh",
            DecodingContext(languages = setOf("en"), correctionLock = lock)
        )
        assertEquals("teh", result.best)
        assertFalse(result.applied)
        assertTrue(result.suggestions.none { it.word == "the" })
    }

    @Test
    fun correctionLockIgnoresCursorMovesExpiredWindowsAndResets() {
        val lock = CorrectionLock()
        lock.recordApplied("teh", "the", position = 0, timestamp = 1_000)
        assertNull(lock.onBackspace(timestamp = 1_100, cursorPosition = 1))

        lock.recordApplied("teh", "the", position = 0, timestamp = 1_000)
        assertNull(lock.onBackspace(timestamp = 10_000))
        assertFalse(lock.isLocked("teh", "the"))

        lock.recordApplied("teh", "the", position = 0, timestamp = 1_000)
        lock.noteOtherEdit()
        assertNull(lock.onBackspace(timestamp = 1_100))

        lock.recordApplied("teh", "the", position = 0, timestamp = 1_000)
        assertEquals("teh", lock.onBackspace(1_100))
        lock.clear()
        assertFalse(lock.isLocked("teh", "the"))
    }

    @Test
    fun personalStoreClearRemovesLearningAndBlacklist() {
        val store = PersonalStore()
        store.recordUsage("zayd")
        store.recordUsage("zayd")
        store.blacklist("the")
        assertTrue(store.isLearned("zayd"))
        assertTrue(store.isBlacklisted("the"))
        store.clear()
        assertFalse(store.isLearned("zayd"))
        assertFalse(store.isBlacklisted("the"))
    }
}
