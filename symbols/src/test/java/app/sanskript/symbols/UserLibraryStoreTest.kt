package app.sanskript.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Recents/favorites semantics for the user library store (CR-0011, SY06;
 * master spec §6.5, §7.3, §23.2): FIFO recents capped at 50, per-tab
 * separation, favorites immune to clearRecents, and persistence round-trip.
 */
class UserLibraryStoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun newStore(): UserLibraryStore = UserLibraryStore(tmp.newFolder("store${System.nanoTime()}"))

    // -- recents -----------------------------------------------------------------

    @Test
    fun `insertion records newest first`() {
        val store = newStore()
        store.recordInsertion(LibraryTab.CHARACTERS, "U+221E", 1)
        store.recordInsertion(LibraryTab.CHARACTERS, "U+00B5", 2)
        assertEquals(listOf("U+00B5", "U+221E"), store.recents(LibraryTab.CHARACTERS).map { it.stableId })
    }

    @Test
    fun `reinserting moves an entry to the front without duplicating`() {
        val store = newStore()
        store.recordInsertion(LibraryTab.CHARACTERS, "U+221E", 1)
        store.recordInsertion(LibraryTab.CHARACTERS, "U+00B5", 2)
        store.recordInsertion(LibraryTab.CHARACTERS, "U+221E", 3)
        assertEquals(listOf("U+221E", "U+00B5"), store.recents(LibraryTab.CHARACTERS).map { it.stableId })
        assertEquals(2, store.recents(LibraryTab.CHARACTERS).size)
    }

    @Test
    fun `recents cap at fifty dropping the oldest`() {
        val store = newStore()
        for (i in 0 until UserLibraryStore.RECENTS_CAP + 10) {
            store.recordInsertion(LibraryTab.CHARACTERS, "U+%04X".format(0x100 + i), i.toLong())
        }
        val recents = store.recents(LibraryTab.CHARACTERS)
        assertEquals(UserLibraryStore.RECENTS_CAP, recents.size)
        assertEquals("U+013B", recents.first().stableId) // 0x100 + 59, most recent
        assertEquals("U+010A", recents.last().stableId) // 0x100 + 10, oldest survivor
    }

    @Test
    fun `recents are per tab`() {
        val store = newStore()
        store.recordInsertion(LibraryTab.CHARACTERS, "U+221E", 1)
        store.recordInsertion(LibraryTab.VISUALS, "1F600", 2)
        assertEquals(listOf("U+221E"), store.recents(LibraryTab.CHARACTERS).map { it.stableId })
        assertEquals(listOf("1F600"), store.recents(LibraryTab.VISUALS).map { it.stableId })
    }

    // -- favorites ---------------------------------------------------------------

    @Test
    fun `favorites add once per id and report membership`() {
        val store = newStore()
        assertTrue(store.addFavorite(LibraryTab.CHARACTERS, "U+221E", 1))
        assertFalse(store.addFavorite(LibraryTab.CHARACTERS, "U+221E", 2))
        assertTrue(store.isFavorite(LibraryTab.CHARACTERS, "U+221E"))
        assertFalse(store.isFavorite(LibraryTab.VISUALS, "U+221E"))
    }

    @Test
    fun `removeFavorite returns false when absent`() {
        val store = newStore()
        assertFalse(store.removeFavorite(LibraryTab.CHARACTERS, "U+221E"))
        store.addFavorite(LibraryTab.CHARACTERS, "U+221E", 1)
        assertTrue(store.removeFavorite(LibraryTab.CHARACTERS, "U+221E"))
        assertFalse(store.isFavorite(LibraryTab.CHARACTERS, "U+221E"))
    }

    @Test
    fun `favorites are per tab`() {
        val store = newStore()
        store.addFavorite(LibraryTab.CHARACTERS, "U+221E", 1)
        store.addFavorite(LibraryTab.VISUALS, "1F600", 2)
        assertEquals(listOf("U+221E"), store.favorites(LibraryTab.CHARACTERS).map { it.stableId })
        assertEquals(listOf("1F600"), store.favorites(LibraryTab.VISUALS).map { it.stableId })
    }

    // -- interaction rules ---------------------------------------------------------

    @Test
    fun `clearRecents never touches favorites`() {
        val store = newStore()
        store.addFavorite(LibraryTab.CHARACTERS, "U+221E", 1)
        store.recordInsertion(LibraryTab.CHARACTERS, "U+00B5", 2)
        store.clearRecents(LibraryTab.CHARACTERS)
        assertTrue(store.recents(LibraryTab.CHARACTERS).isEmpty())
        assertTrue(store.isFavorite(LibraryTab.CHARACTERS, "U+221E"))
    }

    @Test
    fun `clearing one tab leaves the other alone`() {
        val store = newStore()
        store.recordInsertion(LibraryTab.CHARACTERS, "U+221E", 1)
        store.recordInsertion(LibraryTab.VISUALS, "1F600", 2)
        store.clearRecents(LibraryTab.CHARACTERS)
        assertEquals(0, store.recents(LibraryTab.CHARACTERS).size)
        assertEquals(1, store.recents(LibraryTab.VISUALS).size)
    }

    // -- integrity -------------------------------------------------------------------

    @Test
    fun `ids outside the stable alphabet are rejected`() {
        val store = newStore()
        assertThrows(IllegalArgumentException::class.java) {
            store.recordInsertion(LibraryTab.CHARACTERS, "hello", 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            store.addFavorite(LibraryTab.VISUALS, "1F600;rm", 1)
        }
    }

    @Test
    fun `state survives a reload from disk`() {
        val directory = tmp.newFolder("persist")
        val first = UserLibraryStore(directory)
        first.load()
        first.addFavorite(LibraryTab.CHARACTERS, "U+221E", 1)
        first.recordInsertion(LibraryTab.CHARACTERS, "U+00B5", 2)
        first.recordInsertion(LibraryTab.VISUALS, "1F600 1F3FB", 3)

        val second = UserLibraryStore(directory)
        second.load()
        assertTrue(second.isFavorite(LibraryTab.CHARACTERS, "U+221E"))
        assertEquals(listOf("U+00B5"), second.recents(LibraryTab.CHARACTERS).map { it.stableId })
        assertEquals(listOf("1F600 1F3FB"), second.recents(LibraryTab.VISUALS).map { it.stableId })
    }

    @Test
    fun `corrupt store degrades to empty instead of crashing`() {
        val directory = tmp.newFolder("corrupt")
        java.io.File(directory, "user_library_store.json").writeText("{not json at all")
        val store = UserLibraryStore(directory)
        store.load()
        assertTrue(store.recents(LibraryTab.CHARACTERS).isEmpty())
        assertTrue(store.favorites(LibraryTab.VISUALS).isEmpty())
    }
}
