package app.sanskript.ime

/** An IME surface that may consume a Back press. */
enum class ImeBackLayer {
    POPUP,
    HUB_OR_MODE,
    SPANEL,
    KEYBOARD
}

/**
 * Dispatches Back to the highest-priority active IME layer.
 *
 * Missing handlers represent UI layers that are not present in the current build.
 *
 * @param handlers Actions available for active layers.
 */
class BackPressHierarchy(
    private val handlers: Map<ImeBackLayer, () -> Boolean>
) {
    /** Returns true when an active layer consumes Back. */
    fun handleBack(): Boolean {
        for (layer in ORDERED_LAYERS) {
            if (handlers[layer]?.invoke() == true) return true
        }
        return false
    }

    private companion object {
        val ORDERED_LAYERS = listOf(
            ImeBackLayer.POPUP,
            ImeBackLayer.HUB_OR_MODE,
            ImeBackLayer.SPANEL,
            ImeBackLayer.KEYBOARD
        )
    }
}
