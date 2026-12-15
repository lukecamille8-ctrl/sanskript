package app.sanskript.keyboardview

import app.sanskript.keyboardview.longpress.NumberContext

class PopupManager {
    var isShowing: Boolean = false
        private set
    var activeKeyId: String? = null
        private set
    var currentOptions: List<String> = emptyList()
        private set
    var selectedIndex: Int = -1
        private set
    var activeContext: NumberContext = NumberContext.ORDINARY
        private set

    fun showPopup(
        keyId: String,
        options: List<String>,
        initialIndex: Int = 0,
        context: NumberContext = NumberContext.ORDINARY
    ) {
        if (options.isEmpty()) return
        activeKeyId = keyId
        currentOptions = options
        activeContext = context
        // -1 means "nothing highlighted yet": the finger is still on the base key, so a
        // plain release cancels instead of committing the first alternative.
        selectedIndex = if (initialIndex in options.indices) initialIndex else -1
        isShowing = true
    }

    fun updateSelection(index: Int) {
        if (isShowing) {
            selectedIndex = if (index in currentOptions.indices) index else -1
        }
    }

    fun selectOption(index: Int): String? {
        if (!isShowing || index !in currentOptions.indices) return null
        val selected = currentOptions[index]
        dismiss()
        return selected
    }

    fun selectCurrentOption(): String? {
        if (!isShowing || selectedIndex !in currentOptions.indices) {
            dismiss()
            return null
        }
        val selected = currentOptions[selectedIndex]
        dismiss()
        return selected
    }

    fun dismiss() {
        isShowing = false
        activeKeyId = null
        currentOptions = emptyList()
        selectedIndex = -1
    }
}
