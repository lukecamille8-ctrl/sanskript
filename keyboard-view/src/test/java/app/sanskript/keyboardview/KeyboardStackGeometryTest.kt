package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget
import app.sanskript.theme.ThemeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardStackGeometryTest {
    private val tokens = ThemeTokens()

    @Test
    fun allPresetsMatchDocumentedStackHeights() {
        val expected = mapOf(
            KeyboardPreset.COMFORT to 404.0,
            KeyboardPreset.BALANCED to 368.0,
            KeyboardPreset.MINIMAL to 328.0,
            KeyboardPreset.FOCUS to 288.0
        )

        for ((preset, expectedHeight) in expected) {
            val result = KeyboardStackGeometry.measure(widthDp = 411.0, heightDp = 0.0, preset = preset, tokens = tokens)
            assertEquals("$preset stack height", expectedHeight, result.stackHeightDp, 0.001)
        }
    }

    @Test
    fun dynamicHeightRatioScalingScalesProportionally() {
        val result = KeyboardStackGeometry.measure(widthDp = 411.0, heightDp = 914.0, preset = KeyboardPreset.COMFORT, tokens = tokens)
        assertEquals(914.0 * 0.38, result.stackHeightDp, 0.001)
    }

    @Test
    fun tenLetterKeysMeasureThirtySixPointNineDpAtFourElevenWidth() {
        val result = KeyboardStackGeometry.measure(widthDp = 411.0, heightDp = 0.0, preset = KeyboardPreset.COMFORT, tokens = tokens)

        assertEquals(36.9, result.letterKeyWidthDp, 0.5)
    }

    @Test
    fun tenLetterKeysMeasureThirtyOnePointEightDpAtThreeSixtyWidth() {
        val result = KeyboardStackGeometry.measure(widthDp = 360.0, heightDp = 0.0, preset = KeyboardPreset.COMFORT, tokens = tokens)

        assertEquals(31.8, result.letterKeyWidthDp, 0.5)
    }

    @Test
    fun totalHeightReservesNavigationInsetBelowKeyboardRows() {
        assertEquals(832, KeyboardStackGeometry.totalHeightPx(404.0, 2f, 24))
    }

    @Test
    fun inputTargetRecordsOperationsInOrderAndDeletesOneCharacter() {
        val target = RecordingInputTarget()

        assertTrue(target.sendText("a"))
        assertTrue(target.commitSpace())
        assertTrue(target.sendText("b"))
        assertTrue(target.deleteBackward())
        assertTrue(target.commitEnter())

        assertEquals("a b\n", target.receivedText.toString())
        assertEquals("a \n", target.currentText.toString())
        assertEquals(1, target.deleteCount)
        assertEquals(listOf("text", "space", "text", "delete", "enter"), target.operations)
    }

    @Test
    fun inputTargetReportsDeleteOnEmptyTextAsRejected() {
        val target = RecordingInputTarget()

        assertFalse(target.deleteBackward())
        assertEquals(0, target.deleteCount)
    }

    @Test
    fun tenThousandMixedCharactersAreReceivedInOrderWithoutLoss() {
        val target = RecordingInputTarget()
        val expectedReceived = StringBuilder(10_000)
        val expectedCurrent = StringBuilder(10_000)
        var expectedDeletes = 0

        for (index in 0 until 10_000) {
            val character = when {
                index % 97 == 0 -> " "
                index % 89 == 0 -> "\n"
                else -> ('a'.code + index % 26).toChar().toString()
            }
            val accepted = when (character) {
                " " -> target.commitSpace()
                "\n" -> target.commitEnter()
                else -> target.sendText(character)
            }
            assertTrue("input $index was rejected", accepted)
            expectedReceived.append(character)
            expectedCurrent.append(character)

            if (index % 100 == 99) {
                assertTrue(target.deleteBackward())
                expectedCurrent.deleteCharAt(expectedCurrent.lastIndex)
                expectedDeletes++
            }
        }

        assertEquals(10_000, target.receivedText.length)
        assertEquals(expectedReceived.toString(), target.receivedText.toString())
        assertEquals(expectedCurrent.toString(), target.currentText.toString())
        assertEquals(expectedDeletes, target.deleteCount)
        assertTrue(target.operations.contains("space"))
        assertTrue(target.operations.contains("enter"))
        assertTrue(target.operations.contains("delete"))
    }
}

private class RecordingInputTarget : InputTarget {
    val receivedText = StringBuilder()
    val currentText = StringBuilder()
    val operations = mutableListOf<String>()
    var deleteCount = 0
        private set

    override fun sendText(text: String): Boolean {
        operations.add("text")
        receivedText.append(text)
        currentText.append(text)
        return true
    }

    override fun deleteBackward(): Boolean {
        if (currentText.isEmpty()) return false
        operations.add("delete")
        currentText.deleteCharAt(currentText.lastIndex)
        deleteCount++
        return true
    }

    override fun commitEnter(): Boolean {
        operations.add("enter")
        receivedText.append('\n')
        currentText.append('\n')
        return true
    }

    override fun commitSpace(): Boolean {
        operations.add("space")
        receivedText.append(' ')
        currentText.append(' ')
        return true
    }
}
