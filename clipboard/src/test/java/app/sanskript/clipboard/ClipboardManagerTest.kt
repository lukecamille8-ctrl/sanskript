package app.sanskript.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardManagerTest {

    private val manager = ClipboardManager(maxCapacity = 5)

    @Test
    fun addClipStoresAndDeduplicatesText() {
        val entry1 = manager.addClip("Hello World")
        assertEquals("Hello World", entry1?.content)
        assertEquals(1, manager.getClips().size)

        val entry2 = manager.addClip("Hello World")
        assertEquals(1, manager.getClips().size)
        assertEquals("Hello World", manager.getClips()[0].content)
    }

    @Test
    fun pinningPreventsFIFOEviction() {
        val entry1 = manager.addClip("Clip 1")!!
        manager.togglePin(entry1.id)

        for (i in 2..10) {
            manager.addClip("Clip $i")
        }

        val allClips = manager.getClips()
        assertTrue(allClips.any { it.content == "Clip 1" && it.isPinned })
    }

    @Test
    fun folderFilteringWorks() {
        manager.addClip("Meeting notes", folder = "Work")
        manager.addClip("Funny meme link", folder = "Memes")

        val workClips = manager.getClips(folderFilter = "Work")
        assertEquals(1, workClips.size)
        assertEquals("Meeting notes", workClips[0].content)
    }

    @Test
    fun clearUnpinnedPreservesPinnedItems() {
        val item1 = manager.addClip("Keep this")!!
        manager.togglePin(item1.id)
        manager.addClip("Discard this")

        manager.clearUnpinned()
        val remaining = manager.getClips()
        assertEquals(1, remaining.size)
        assertEquals("Keep this", remaining[0].content)
    }
}
