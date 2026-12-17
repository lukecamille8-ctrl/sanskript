package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget
import app.sanskript.keyboardlayouts.KeyboardLayout
import app.sanskript.theme.ThemeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardStackGeometryTest {
    private val tokens = ThemeTokens()
    private val layout = KeyboardLayout.defaultQwerty()

    @Test
    fun allPresetsMatchDocumentedStackHeights() {
        // CR-0004: Balanced hides R2/R3/R9; the other portrait preset baselines stay intact.
        // CR-0012: the gap above the number row grows 5dp -> 8dp (owner request), lifting
        // every preset baseline by 3dp.
        val expected = mapOf(
            KeyboardPreset.COMFORT to 418.0,
            KeyboardPreset.BALANCED to 308.0,
            KeyboardPreset.MINIMAL to 342.0,
            KeyboardPreset.FOCUS to 302.0
        )

        for ((preset, expectedHeight) in expected) {
            val result = KeyboardStackGeometry.measure(widthDp = 411.0, heightDp = 0.0, preset = preset, tokens = tokens)
            assertEquals("$preset stack height", expectedHeight, result.stackHeightDp, 0.001)
        }
    }

    @Test
    fun dynamicHeightRatioScalingScalesProportionally() {
        val result = KeyboardStackGeometry.measure(widthDp = 411.0, heightDp = 914.0, preset = KeyboardPreset.COMFORT, tokens = tokens)
        assertEquals(914.0 * 0.46, result.stackHeightDp, 0.001)
    }

    @Test
    fun portraitStacksRenderAtTheirBaselineOnModernPhones() {
        // CR-0004: on a modern tall phone the portrait presets must size the stack at
        // (or within a few dp of) the docs/01 §3 baseline so letter rows render at
        // their 44dp token height with full gaps instead of being squeezed.
        // CR-0012: Balanced baseline is 308dp after the number-row gap increase.
        val balanced = KeyboardStackGeometry.measure(411.0, 914.0, KeyboardPreset.BALANCED, ThemeTokens.paper())
        assertTrue(
            "BALANCED stack ${balanced.stackHeightDp} should approach its 308dp baseline",
            balanced.stackHeightDp >= 308.0 * 0.99
        )
        val letterRow = balanced.rowHeightsDp[5]
        assertTrue("Letter row $letterRow must stay substantial", letterRow >= 43.0)
    }

    @Test
    fun rowHeightsAndTopsFitWithinStackWithoutOverlapAcrossScreensAndOrientations() {
        val screens = listOf(
            320.0 to 568.0,   // Small SE-class portrait
            568.0 to 320.0,   // Small SE-class landscape
            411.0 to 914.0,   // Standard phone portrait
            914.0 to 411.0,   // Standard phone landscape
            800.0 to 1280.0,  // Large tablet portrait
            1280.0 to 800.0   // Large tablet landscape
        )

        for ((widthDp, heightDp) in screens) {
            val isLandscape = widthDp > heightDp
            for (preset in KeyboardPreset.entries) {
                val m = KeyboardStackGeometry.measure(widthDp, heightDp, preset, tokens)
                assertEquals("${widthDp}x${heightDp} $preset isLandscape", isLandscape, m.isLandscape)
                assertTrue("${widthDp}x${heightDp} $preset stackHeight > 0", m.stackHeightDp > 0.0)
                assertTrue("${widthDp}x${heightDp} $preset keyWidth > 0", m.letterKeyWidthDp > 0.0)

                if (isLandscape) {
                    assertFalse("Landscape hides R2", 1 in m.visibleRows)
                    assertFalse("Landscape hides R3", 2 in m.visibleRows)
                    assertFalse("Landscape hides R9", 8 in m.visibleRows)
                    assertTrue("Landscape keeps typing rows", listOf(3, 4, 5, 6, 7).all(m.visibleRows::contains))
                    if (preset == KeyboardPreset.BALANCED || preset == KeyboardPreset.COMFORT) {
                        assertTrue("Landscape keeps toolbar visible", 0 in m.visibleRows)
                    }
                }

                var prevBottom = m.handleStripHeightDp
                for (row in m.visibleRows) {
                    val top = m.rowTopsDp[row]
                    val rowHeight = m.rowHeightsDp[row]
                    assertTrue("Row $row height > 0 on ${widthDp}x${heightDp}", rowHeight > 0.0)
                    assertTrue("Row $row top >= prevBottom on ${widthDp}x${heightDp}", top + 0.001 >= prevBottom)
                    prevBottom = top + rowHeight
                }
                assertEquals(
                    "Bottom fits stackHeightDp on ${widthDp}x${heightDp} $preset",
                    m.stackHeightDp,
                    prevBottom + m.bottomPaddingDp,
                    0.001
                )
            }
        }
    }

    @Test
    fun keyWidthsAndSpacingsScaleProportionallyFromSmallToLargeScreens() {
        val smallPortrait = KeyboardStackGeometry.measure(320.0, 568.0, KeyboardPreset.COMFORT, tokens)
        val mediumPortrait = KeyboardStackGeometry.measure(411.0, 914.0, KeyboardPreset.COMFORT, tokens)
        val largePortrait = KeyboardStackGeometry.measure(800.0, 1280.0, KeyboardPreset.COMFORT, tokens)
        val largeLandscape = KeyboardStackGeometry.measure(1280.0, 800.0, KeyboardPreset.COMFORT, tokens)

        assertTrue(smallPortrait.letterKeyWidthDp < mediumPortrait.letterKeyWidthDp)
        assertTrue(mediumPortrait.letterKeyWidthDp < largePortrait.letterKeyWidthDp)
        assertTrue(largePortrait.letterKeyWidthDp < largeLandscape.letterKeyWidthDp)
        assertEquals(mediumPortrait.letterKeyWidthDp * (320.0 / 411.0), smallPortrait.letterKeyWidthDp, 0.01)
        assertEquals(mediumPortrait.letterKeyWidthDp * (800.0 / 411.0), largePortrait.letterKeyWidthDp, 0.01)
    }

    @Test
    fun balancedDefaultHasSixRowsInPortraitAndLandscape() {
        val portrait = KeyboardStackGeometry.measure(411.0, 914.0, KeyboardPreset.BALANCED, ThemeTokens.paper())
        val landscape = KeyboardStackGeometry.measure(914.0, 411.0, KeyboardPreset.BALANCED, ThemeTokens.paper())
        val expectedRows = listOf(0, 3, 4, 5, 6, 7)

        assertEquals(expectedRows, portrait.visibleRows)
        assertEquals(expectedRows, landscape.visibleRows)
        assertEquals(308.0, KeyboardStackGeometry.measure(411.0, 0.0, KeyboardPreset.BALANCED, ThemeTokens.paper()).stackHeightDp, 0.001)
    }

    @Test
    fun numberAndStaggeredQwertyCentersShareOnePitchGrid() {
        val paper = ThemeTokens.paper()
        val m = KeyboardStackGeometry.measure(411.0, 0.0, KeyboardPreset.BALANCED, paper)
        val pitch = m.letterKeyWidthDp + m.keySpacingDp
        val top = layout.rows[0]
        val home = layout.rows[1]
        val bottom = layout.rows[2]

        for (index in 0 until 10) {
            val numberCenter = m.contentStartDp + index * pitch + m.letterKeyWidthDp / 2.0
            assertEquals(numberCenter, KeyboardStackGeometry.layoutKeyCenterDp(top[index], m), 0.0001)
        }

        val alignedPairs = listOf("s" to "z", "d" to "x", "f" to "c", "g" to "v", "h" to "b", "j" to "n", "k" to "m")
        for ((homeLabel, bottomLabel) in alignedPairs) {
            val homeKey = home.single { it.label == homeLabel }
            val bottomKey = bottom.single { it.label == bottomLabel }
            assertEquals(
                "$homeLabel and $bottomLabel centers",
                KeyboardStackGeometry.layoutKeyCenterDp(homeKey, m),
                KeyboardStackGeometry.layoutKeyCenterDp(bottomKey, m),
                0.0001
            )
        }

        assertEquals(
            "Shift and Backspace widths are symmetric",
            KeyboardStackGeometry.shiftKeyWidthDp(bottom, m),
            KeyboardStackGeometry.backspaceKeyWidthDp(bottom, m),
            0.0001
        )
    }

    @Test
    fun bottomRowUsesEqualOuterGroupsAndSpaceIsLonger() {
        val oldWeights = listOf(1.8f, 1.0f, 1.2f, 4.5f, 1.2f, 0.9f, 1.9f)
        val m = KeyboardStackGeometry.measure(411.0, 0.0, KeyboardPreset.BALANCED, ThemeTokens.paper())
        val leftGroup = bottomRowWeights.take(3).sum()
        val rightGroup = bottomRowWeights.drop(4).sum()
        val newWidth = KeyboardStackGeometry.bottomRowKeyWidthDp(3, bottomRowWeights, m)
        val oldUnit = (m.contentWidthDp - 6.0 * m.keySpacingDp) / oldWeights.sum()
        val oldWidth = oldWeights[3] * oldUnit

        assertEquals(leftGroup, rightGroup, 0.001f)
        assertTrue("Spacebar must be horizontally longer", newWidth > oldWidth)

        for (index in bottomRowWeights.indices) {
            val center = KeyboardStackGeometry.bottomRowKeyCenterDp(index, bottomRowWeights, m)
            assertEquals(index, KeyboardStackGeometry.bottomRowIndexAtDp(center, bottomRowWeights, m))
        }
    }

    @Test
    fun horizontalWindowInsetsShiftAndConstrainUsableKeyArea() {
        val noInsets = KeyboardStackGeometry.measure(914.0, 411.0, KeyboardPreset.COMFORT, tokens)
        val withInsets = KeyboardStackGeometry.measure(
            widthDp = 914.0,
            heightDp = 411.0,
            preset = KeyboardPreset.COMFORT,
            tokens = tokens,
            leftInsetDp = 48.0,
            rightInsetDp = 32.0
        )

        assertTrue(withInsets.contentStartDp >= 48.0)
        assertTrue(withInsets.contentWidthDp < noInsets.contentWidthDp)
        assertTrue(withInsets.letterKeyWidthDp < noInsets.letterKeyWidthDp)
        assertEquals(914.0 - 48.0 - 32.0, withInsets.contentWidthDp + 2.0 * withInsets.sidePaddingDp, 0.001)
    }

    @Test
    fun touchHitTestingHasNoDeadGapsAcrossRowsAndKeysOnSmallAndLargeScreens() {
        val configs = listOf(
            320.0 to 568.0,
            568.0 to 320.0,
            411.0 to 914.0,
            1280.0 to 800.0
        )
        val bottomWeights = bottomRowWeights

        for ((widthDp, heightDp) in configs) {
            val m = KeyboardStackGeometry.measure(widthDp, heightDp, KeyboardPreset.COMFORT, tokens)
            val firstRow = m.visibleRows.first()
            val lastRow = m.visibleRows.last()
            val yStart = m.rowTopsDp[firstRow] + 0.5
            val yEnd = m.rowTopsDp[lastRow] + m.rowHeightsDp[lastRow] - 0.5
            var y = yStart
            while (y <= yEnd) {
                val hitRow = KeyboardStackGeometry.rowAtYDp(y, m)
                assertTrue("Dead vertical gap at y=$y on ${widthDp}x${heightDp}", hitRow in m.visibleRows)
                y += 1.0
            }

            var x = 0.5
            while (x < widthDp - 0.5) {
                val numHit = KeyboardStackGeometry.numberKeyIndexAtDp(x, m, 10)
                assertTrue("Dead horizontal gap in numbers at x=$x on ${widthDp}x${heightDp}", numHit in 0..9)

                val row4Hit = KeyboardStackGeometry.letterKeyIndexAtDp(x, 4, layout.rows[0], m)
                assertTrue("Dead horizontal gap in row 4 at x=$x on ${widthDp}x${heightDp}", row4Hit in layout.rows[0].indices)

                val row6Hit = KeyboardStackGeometry.letterKeyIndexAtDp(x, 6, layout.rows[2], m)
                assertTrue("Invalid row 6 hit $row6Hit at x=$x on ${widthDp}x${heightDp}", row6Hit in -1..layout.rows[2].size)

                val bottomHit = KeyboardStackGeometry.bottomRowIndexAtDp(x, bottomWeights, m)
                assertTrue("Dead horizontal gap in bottom row at x=$x on ${widthDp}x${heightDp}", bottomHit in bottomWeights.indices)
                x += 2.0
            }
        }
    }

    @Test
    fun enterKeyIsWiderThanBeforeWhileSpaceStaysDominant() {
        assertEquals(1.8f, bottomRowWeights[6], 0.001f)
        assertEquals(5.1f, bottomRowWeights[3], 0.001f)
        assertTrue("Space must remain the widest key", bottomRowWeights[3] > bottomRowWeights[6])
        assertEquals(12.5f, bottomRowWeights.sum(), 0.001f)
    }

    @Test
    fun arrowRowTargetsMeetMinimumFortyEightDpWidth() {
        val m = KeyboardStackGeometry.measure(320.0, 568.0, KeyboardPreset.COMFORT, tokens)
        val leftHit = KeyboardStackGeometry.arrowKeyIndexAtDp(47.0, m)
        val rightHit = KeyboardStackGeometry.arrowKeyIndexAtDp(320.0 - 47.0, m)
        val centerHit = KeyboardStackGeometry.arrowKeyIndexAtDp(160.0, m)

        assertEquals(0, leftHit)
        assertEquals(1, rightHit)
        assertEquals(-1, centerHit)
    }

    @Test
    fun edgeKeysShareOneBalancedWidth() {
        // Owner request: "#", Enter, and both cursor arrows render at the same width.
        val m = KeyboardStackGeometry.measure(411.0, 866.0, KeyboardPreset.COMFORT, tokens)
        val arrowWidth = KeyboardStackGeometry.edgeKeyWidthDp(m)
        val bottomUnit = KeyboardStackGeometry.bottomRowUnitWidthDp(m)
        assertEquals(bottomRowWeights[6] * bottomUnit, arrowWidth, 0.0001)
        assertTrue("Edge keys stay reachable (>= 48dp)", arrowWidth >= 48.0)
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
    fun paperKeyCornerRadiusUsesTheSharedSixteenPercentTokenAndCapsAtHalfWidth() {
        val ratio = ThemeTokens.paper().shape.keyRadiusHeightRatio
        assertEquals(0.16, ratio, 0.0001)
        assertEquals(7.04, KeyboardStackGeometry.keyCornerRadiusPx(13.0, 44.0, 30.0, ratio), 0.0001)
        assertEquals(2.0, KeyboardStackGeometry.keyCornerRadiusPx(13.0, 44.0, 4.0, ratio), 0.0001)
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

    @Test
    fun backspaceZoneOnShiftRowResolvesToDeleteNotShift() {
        // Regression: tapping Backspace with selected text ran the Shift transform branch
        // because the delete zone reported -1 (Shift) in some dispatch paths. The delete
        // zone must always report keys.size so dispatchLetter deletes instead.
        val m = KeyboardStackGeometry.measure(411.0, 914.0, KeyboardPreset.COMFORT, tokens)
        val keys = layout.rows[2]
        val deleteLeft = KeyboardStackGeometry.backspaceLeftDp(keys, m)
        val deleteRight = deleteLeft + KeyboardStackGeometry.backspaceKeyWidthDp(keys, m)
        val step = (deleteRight - deleteLeft) / 8.0
        var x = deleteLeft + 0.2
        while (x < deleteRight - 0.2) {
            assertEquals(
                "x=$x in delete zone must hit Delete",
                keys.size,
                KeyboardStackGeometry.letterKeyIndexAtDp(x, 6, keys, m)
            )
            x += step
        }
        // And the Shift zone must still report -1 (Shift), never a letter.
        val shiftMid = m.contentStartDp + KeyboardStackGeometry.shiftKeyWidthDp(keys, m) / 2.0
        assertEquals(
            -1,
            KeyboardStackGeometry.letterKeyIndexAtDp(shiftMid, 6, keys, m)
        )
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

    override fun moveLeft(): Boolean {
        operations.add("moveLeft")
        return true
    }

    override fun moveRight(): Boolean {
        operations.add("moveRight")
        return true
    }

    override fun moveUp(): Boolean {
        operations.add("moveUp")
        return true
    }

    override fun moveDown(): Boolean {
        operations.add("moveDown")
        return true
    }

}
