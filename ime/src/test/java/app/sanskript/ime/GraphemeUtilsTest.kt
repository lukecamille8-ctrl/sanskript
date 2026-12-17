package app.sanskript.ime

import org.junit.Assert.assertEquals
import org.junit.Test

class GraphemeUtilsTest {

    @Test
    fun deletesWholeZwjFamilyEmojiAsOneGraphemeCluster() {
        val family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66" // 👨‍👩‍👧‍👦
        val text = "Hi $family"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("Hi ", text.substring(0, start))
        assertEquals(family, GraphemeUtils.lastGraphemeCluster(text))
    }

    @Test
    fun deletesSkinToneEmojiAsOneCluster() {
        val thumbsUp = "\uD83D\uDC4D\uD83C\uDFFD" // 👍🏽
        val text = "ok$thumbsUp"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("ok", text.substring(0, start))
    }

    @Test
    fun deletesRegionalIndicatorFlagAsOneCluster() {
        val flagCm = "\uD83C\uDDE8\uD83C\uDDF2" // 🇨🇲
        val text = "Douala $flagCm"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("Douala ", text.substring(0, start))
    }

    @Test
    fun deletesRainbowFlagZwjWithVariationSelectorAsOneCluster() {
        val rainbowFlag = "\uD83C\uDFF3\uFE0F\u200D\uD83C\uDF08" // 🏳️‍🌈
        val start = GraphemeUtils.previousGraphemeBoundary(rainbowFlag)
        assertEquals(0, start)
    }

    @Test
    fun deletesKeycapSequenceAsOneCluster() {
        val keycapOne = "1\uFE0F\u20E3" // 1️⃣
        val text = "step $keycapOne"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("step ", text.substring(0, start))
    }

    @Test
    fun deletesCombiningAccentsWithBaseLetterAsOneCluster() {
        val decomposedEAcute = "e\u0301" // e + combining acute
        val text = "caf$decomposedEAcute"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("caf", text.substring(0, start))
    }

    @Test
    fun deletesCrlfAsOneCluster() {
        val text = "line1\r\n"
        val start = GraphemeUtils.previousGraphemeBoundary(text)
        assertEquals("line1", text.substring(0, start))
    }

    @Test
    fun precedingWordDeleteLengthHandlesWordAndTrailingSpace() {
        val text = "I love Keyboard "
        val len = GraphemeUtils.precedingWordDeleteLength(text)
        assertEquals("I love ", text.substring(0, text.length - len))
    }

    @Test
    fun precedingWordDeleteLengthHandlesTrailingPunctuationAndSpace() {
        val text = "Hello, "
        val len = GraphemeUtils.precedingWordDeleteLength(text)
        assertEquals("", text.substring(0, text.length - len))
    }

    @Test
    fun precedingWordDeleteLengthHandlesEmojiWordCleanly() {
        val rocket = "\uD83D\uDE80"
        val text = "launch $rocket "
        val len = GraphemeUtils.precedingWordDeleteLength(text)
        assertEquals("launch ", text.substring(0, text.length - len))
    }
}
