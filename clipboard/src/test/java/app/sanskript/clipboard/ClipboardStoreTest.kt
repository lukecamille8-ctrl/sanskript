package app.sanskript.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class ClipboardStoreTest {

    @Test
    fun persistsHistoryAndPinsAcrossStoreReloads() {
        val dir = Files.createTempDirectory("sanskript-clipboard-test").toFile()
        try {
            val store = ClipboardStore(dir)
            var now = 5_000_000L
            val manager = ClipboardManager(clock = { now })
            val pin = manager.addClip("Pinned address: Douala")!!
            manager.togglePin(pin.id)
            now += 1000L
            manager.addClip("<b>Rich</b> note", htmlText = "<b>Rich</b> note", folder = "Work")

            store.save(manager.exportSnapshot(), manager.lastKnownTimestampMs())

            val reloaded = store.load()
            assertEquals(2, reloaded.entries.size)
            assertEquals(5_001_000L, reloaded.lastKnownTimestampMs)

            val restored = ClipboardManager()
            restored.restoreSnapshot(reloaded.entries, reloaded.lastKnownTimestampMs)
            val clips = restored.getClips()
            assertEquals(2, clips.size)
            assertTrue(clips[0].isPinned)
            assertEquals("Pinned address: Douala", clips[0].content)
            assertEquals("<b>Rich</b> note", clips[1].htmlText)
            assertEquals(ClipType.RICH, clips[1].clipType)
            assertEquals("Work", clips[1].folder)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun corruptFileRecoversToEmptySnapshotSafely() {
        val dir = Files.createTempDirectory("sanskript-clipboard-corrupt").toFile()
        try {
            val file = java.io.File(dir, "clips.dat")
            file.writeBytes("corrupted-partial-bytes".toByteArray())
            val store = ClipboardStore(dir)
            val snapshot = store.load()
            assertTrue(snapshot.entries.isEmpty())
            assertEquals(0L, snapshot.lastKnownTimestampMs)
        } finally {
            dir.deleteRecursively()
        }
    }
}
