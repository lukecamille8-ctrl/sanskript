package app.sanskript.ime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackPressHierarchyTest {
    @Test
    fun closesLayersInDocumentedOrderAndStopsAtTheFirstHandledLayer() {
        val calls = mutableListOf<String>()
        val hierarchy = BackPressHierarchy(
            handlers = mapOf(
                ImeBackLayer.POPUP to { calls.add("popup"); false },
                ImeBackLayer.HUB_OR_MODE to { calls.add("hub-or-mode"); false },
                ImeBackLayer.SPANEL to { calls.add("spanel"); true },
                ImeBackLayer.KEYBOARD to { calls.add("keyboard"); true }
            )
        )

        assertTrue(hierarchy.handleBack())
        assertEquals(listOf("popup", "hub-or-mode", "spanel"), calls)
    }

    @Test
    fun fallsThroughToKeyboardWhenNoOverlayHandlesBack() {
        val calls = mutableListOf<String>()
        val hierarchy = BackPressHierarchy(
            handlers = mapOf(
                ImeBackLayer.POPUP to { calls.add("popup"); false },
                ImeBackLayer.HUB_OR_MODE to { calls.add("hub-or-mode"); false },
                ImeBackLayer.SPANEL to { calls.add("spanel"); false },
                ImeBackLayer.KEYBOARD to { calls.add("keyboard"); true }
            )
        )

        assertTrue(hierarchy.handleBack())
        assertEquals(listOf("popup", "hub-or-mode", "spanel", "keyboard"), calls)
    }
}
