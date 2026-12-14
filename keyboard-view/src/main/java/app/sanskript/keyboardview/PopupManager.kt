package app.sanskript.keyboardview

class PopupManager {
    var isShowing: Boolean = false
        private set
    var activeKeyId: String? = null
        private set
    var currentOptions: List<String> = emptyList()
        private set

    fun showPopup(keyId: String, options: List<String>) {
        if (options.isEmpty()) return
        activeKeyId = keyId
        currentOptions = options
        isShowing = true
    }

    fun selectOption(index: Int): String? {
        if (!isShowing || index !in currentOptions.indices) return null
        val selected = currentOptions[index]
        dismiss()
        return selected
    }

    fun dismiss() {
        isShowing = false
        activeKeyId = null
        currentOptions = emptyList()
    }
}
