package app.sanskript.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardManagerTest {

    @Test
    fun addClipStoresAndDeduplicatesText() {
        var now = 1_000_000L
        val manager = ClipboardManager(clock = { now })
        manager.addClip("Hello World")
        now += 1000L
        manager.addClip("Second entry")
        now += 1000L
        manager.addClip("Hello World")

        val clips = manager.getClips()
        assertEquals(2, clips.size)
        assertEquals("Hello World", clips[0].content)
        assertEquals("Second entry", clips[1].content)
    }

    @Test
    fun pinningPreventsFIFOEviction() {
        var now = 1_000_000L
        val manager = ClipboardManager(maxCapacity = 5, clock = { now })
        val entry1 = manager.addClip("Clip 1")!!
        manager.togglePin(entry1.id)

        for (i in 2..10) {
            now += 1000L
            manager.addClip("Clip $i")
        }

        val allClips = manager.getClips()
        assertTrue(allClips.any { it.content == "Clip 1" && it.isPinned })
        assertEquals(6, allClips.size) // 1 pinned + 5 unpinned capacity
    }

    @Test
    fun folderFilteringWorks() {
        val manager = ClipboardManager()
        manager.addClip("Meeting notes", folder = "Work")
        manager.addClip("Funny meme link", folder = "Memes")

        val workClips = manager.getClips(folderFilter = "Work")
        assertEquals(1, workClips.size)
        assertEquals("Meeting notes", workClips[0].content)
    }

    @Test
    fun folderCyclingMovesClipThroughAvailableFolders() {
        val manager = ClipboardManager()
        val clip = manager.addClip("Portable note", folder = "Work")!!

        val next = manager.cycleFolder(clip.id)
        assertNotNull(next)
        assertTrue(next != "Work")
        assertEquals(next, manager.getClips().first { it.id == clip.id }.folder)
    }

    @Test
    fun clearUnpinnedPreservesPinnedItems() {
        val manager = ClipboardManager()
        val item1 = manager.addClip("Keep this")!!
        manager.togglePin(item1.id)
        manager.addClip("Discard this")

        val removed = manager.clearUnpinned()
        assertEquals(1, removed)
        val remaining = manager.getClips()
        assertEquals(1, remaining.size)
        assertEquals("Keep this", remaining[0].content)
    }

    @Test
    fun storesTwoHundredClipsWithoutPrematureEviction() {
        var now = 1_000_000L
        val manager = ClipboardManager(clock = { now })
        for (i in 1..200) {
            now += 10L
            manager.addClip("Clip item #$i")
        }
        assertEquals(200, manager.size())
        assertEquals("Clip item #200", manager.getClips().first().content)
        assertEquals("Clip item #1", manager.getClips().last().content)
    }

    @Test
    fun absoluteWallClockExpiryAndBackwardClockRollbackGuard() {
        var now = 10_000_000L
        val manager = ClipboardManager(
            historyRetentionMs = 3_600_000L, // 1 hour
            clock = { now }
        )
        val clip = manager.addClip("Expires in 1h")!!
        assertEquals(10_000_000L + 3_600_000L, clip.expiresAtMs)

        // Advance 30 minutes -> still valid.
        now += 1_800_000L
        assertEquals(0, manager.pruneExpired(now))
        assertEquals(1, manager.size())

        // Move clock backwards by 2 hours -> rollback guard pauses pruning; clip NOT deleted.
        now -= 7_200_000L
        assertEquals(0, manager.pruneExpired(now))
        assertEquals(1, manager.size())

        // Move clock forward past expiry (2h after creation = 17.2M) -> pruned cleanly.
        now = 17_200_000L
        assertEquals(1, manager.pruneExpired(now))
        assertEquals(0, manager.size())
    }

    @Test
    fun unpinRestoresHistoryExpiryFromOriginalTimestamp() {
        var now = 1_000_000L
        val manager = ClipboardManager(historyRetentionMs = 60_000L, clock = { now })
        val clip = manager.addClip("Pinned then unpinned")!!
        manager.togglePin(clip.id)
        assertTrue(manager.getClips()[0].isPinned)
        assertNull(manager.getClips()[0].expiresAtMs)

        now += 5_000L
        manager.togglePin(clip.id)
        val unpinned = manager.getClips()[0]
        assertFalse(unpinned.isPinned)
        assertEquals(1_000_000L + 60_000L, unpinned.expiresAtMs)
    }

    @Test
    fun searchMatchesContentTitleAndFolder() {
        val manager = ClipboardManager()
        val urlClip = manager.addClip("https://developer.android.com/ime", folder = "Work")!!
        manager.addClip("Buy plantains and ndole", folder = "Personal")

        assertEquals("developer.android.com", urlClip.title)
        assertEquals(ClipType.URL, urlClip.clipType)

        val byDomain = manager.searchClips("android")
        assertEquals(1, byDomain.size)
        assertEquals(urlClip.id, byDomain[0].id)

        val byFolderToken = manager.searchClips("personal")
        assertEquals(1, byFolderToken.size)
        assertEquals("Buy plantains and ndole", byFolderToken[0].content)

        val pinnedOnly = manager.searchClips("", pinnedOnly = true)
        assertTrue(pinnedOnly.all { it.isPinned })
    }

    @Test
    fun renameAndMoveToFolderWork() {
        val manager = ClipboardManager()
        val clip = manager.addClip("Untitled thought")!!
        assertTrue(manager.renameClip(clip.id, "Project idea"))
        assertEquals("Project idea", manager.getClips()[0].title)
        assertTrue(manager.moveToFolder(clip.id, "Work"))
        assertEquals("Work", manager.getClips()[0].folder)
        assertFalse(manager.renameClip(clip.id, "   "))
        assertFalse(manager.moveToFolder(clip.id, "  "))
    }

    @Test
    fun blocksSensitiveAndIncognitoAndSecureFieldCaptures() {
        val manager = ClipboardManager()
        assertNull(manager.addClip("secret123", isSecureField = true))
        assertNull(manager.addClip("incognito text", isIncognito = true))
        assertNull(manager.addClip("482913")) // standalone OTP
        assertNull(manager.addClip("4111 1111 1111 1111")) // Luhn-valid card
        assertNull(manager.addClip("sk-1234567890abcdef123456")) // API key

        val ok = manager.addClip("Safe meeting notes")
        assertNotNull(ok)
        assertEquals(1, manager.size())
        assertFalse(ok!!.isPinned)
    }

    @Test
    fun captureDisabledBlocksEverything() {
        val manager = ClipboardManager()
        manager.captureEnabled = false
        assertNull(manager.addClip("Should not store"))
        assertEquals(0, manager.size())
    }

    @Test
    fun reCopiedClipKeepsPinFolderAndManualTitle() {
        var now = 1_000_000L
        val manager = ClipboardManager(clock = { now })
        val clip = manager.addClip("Repeated content")!!
        manager.togglePin(clip.id)
        manager.renameClip(clip.id, "My label")
        manager.moveToFolder(clip.id, "Work")

        now += 60_000L
        val recaptured = manager.addClip("Repeated content")!!
        assertEquals(clip.id, recaptured.id)
        assertTrue(recaptured.isPinned)
        assertEquals("My label", recaptured.title)
        assertEquals("Work", recaptured.folder)
        assertEquals(1, manager.size())
    }

    @Test
    fun snapshotRoundTripRestoresState() {
        var now = 2_000_000L
        val manager = ClipboardManager(clock = { now })
        val pin = manager.addClip("Pinned entry")!!
        manager.togglePin(pin.id)
        now += 1000L
        manager.addClip("Regular entry", folder = "Work")

        val snapshot = manager.exportSnapshot()
        val restored = ClipboardManager()
        restored.restoreSnapshot(snapshot, manager.lastKnownTimestampMs())

        assertEquals(2, restored.size())
        assertEquals("Pinned entry", restored.getPinnedClips().first().content)
        assertEquals(manager.lastKnownTimestampMs(), restored.lastKnownTimestampMs())
    }

    @Test
    fun classifyTypeDetectsUrlsEmailsPhonesNumbersAndCode() {
        assertEquals(ClipType.URL, ClipboardManager.classifyType("https://sanskript.app/docs"))
        assertEquals(ClipType.EMAIL, ClipboardManager.classifyType("hello@example.com"))
        assertEquals(ClipType.PHONE, ClipboardManager.classifyType("+237 6 78 90 12 34"))
        assertEquals(ClipType.NUMBER, ClipboardManager.classifyType("1,599.00"))
        assertEquals(ClipType.CODE, ClipboardManager.classifyType("fun main() {\n    val x = 1\n}"))
        assertEquals(ClipType.TEXT, ClipboardManager.classifyType("Just a plain sentence."))
    }

    @Test
    fun oversizedClipIsRefusedWithoutTruncation() {
        val manager = ClipboardManager(clock = { 1_000_000L })

        // Over the cap: refused entirely (never silently truncated).
        assertNull(manager.addClip("x".repeat(ClipboardManager.MAX_CLIP_BYTES + 1)))
        assertTrue(manager.getClips().isEmpty())

        // Exactly at the cap: accepted (CL01 forbids a tiny fixed cap).
        val boundary = manager.addClip("x".repeat(ClipboardManager.MAX_CLIP_BYTES))
        assertNotNull(boundary)
        assertEquals(1, manager.size())

        // The store round-trips the at-cap clip — the regression this guards:
        // one oversized record must never make load() reject the whole file.
        val restored = ClipboardManager()
        restored.restoreSnapshot(manager.exportSnapshot(), manager.lastKnownTimestampMs())
        assertEquals(1, restored.size())
    }

    @Test
    fun oversizedHtmlPayloadIsDroppedButPlainClipIsKept() {
        val manager = ClipboardManager(clock = { 1_000_000L })
        val clip = manager.addClip(
            "Plain body",
            htmlText = "<p>" + "y".repeat(ClipboardManager.MAX_CLIP_BYTES + 1) + "</p>"
        )!!

        assertEquals("Plain body", clip.content)
        assertNull(clip.htmlText)
    }
}
