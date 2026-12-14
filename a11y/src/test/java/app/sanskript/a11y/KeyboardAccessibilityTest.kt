package app.sanskript.a11y

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class KeyboardAccessibilityTest {

    private lateinit var provider: KeyboardAccessibilityProvider

    @Before
    fun setUp() {
        provider = KeyboardAccessibilityProvider()
    }

    @Test
    fun virtualNodesAreRegisteredAndRetrieved() {
        provider.setNodes(
            listOf(
                KeyboardAccessibilityNode(1, "a", "Letter A"),
                KeyboardAccessibilityNode(2, "Space", "Space key")
            )
        )

        assertEquals(2, provider.getNodeCount())
        val nodeA = provider.getNode(1)
        assertNotNull(nodeA)
        assertEquals("Letter A", nodeA?.description)
    }
}
