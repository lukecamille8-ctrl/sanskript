package app.sanskript.keyboardview

class RowCollapseState {
    var isR1Collapsed: Boolean = false
        private set
    var isR2Collapsed: Boolean = false
        private set
    var isR3Collapsed: Boolean = false
        private set

    fun toggleRow(row: Int) {
        when (row) {
            1 -> isR1Collapsed = !isR1Collapsed
            2 -> isR2Collapsed = !isR2Collapsed
            3 -> isR3Collapsed = !isR3Collapsed
        }
    }

    fun collapseAll() {
        isR1Collapsed = true
        isR2Collapsed = true
        isR3Collapsed = true
    }

    fun restoreAll() {
        isR1Collapsed = false
        isR2Collapsed = false
        isR3Collapsed = false
    }

    val isAllCollapsed: Boolean
        get() = isR1Collapsed && isR2Collapsed && isR3Collapsed
}
