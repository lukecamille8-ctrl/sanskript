package app.sanskript.a11y

data class KeyboardAccessibilityNode(
    val virtualViewId: Int,
    val label: String,
    val description: String
)

class KeyboardAccessibilityProvider {
    private val nodes = mutableListOf<KeyboardAccessibilityNode>()

    fun setNodes(newNodes: List<KeyboardAccessibilityNode>) {
        nodes.clear()
        nodes.addAll(newNodes)
    }

    fun getNodeCount(): Int = nodes.size

    fun getNode(virtualViewId: Int): KeyboardAccessibilityNode? =
        nodes.find { it.virtualViewId == virtualViewId }
}
