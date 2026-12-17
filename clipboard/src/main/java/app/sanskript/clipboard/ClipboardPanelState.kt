package app.sanskript.clipboard

/**
 * Tabs in the in-IME Clipboard Panel (docs/18 §12: Pins · Recent · Folders).
 */
enum class ClipboardTab {
    RECENT,
    PINS,
    FOLDERS
}

/**
 * Immutable UI state for the in-IME Clipboard Panel (pure reducer, JVM-testable).
 */
data class ClipboardPanelState(
    val open: Boolean = false,
    val activeTab: ClipboardTab = ClipboardTab.RECENT,
    val selectedFolder: String = "All",
    val searchMode: Boolean = false,
    val query: String = "",
    val clips: List<ClipEntry> = emptyList(),
    val folders: List<String> = listOf("All", "General", "Work", "Personal", "Memes"),
    val privacyLocked: Boolean = false,
    val privacyMessage: String? = null,
    val statusBanner: String? = null
) {
    /** Handles Back button hierarchy (K07): exits search mode first, then closes panel. */
    fun handleBack(): ClipboardPanelState? {
        if (!open) return null
        if (searchMode) {
            return copy(searchMode = false, query = "")
        }
        return copy(open = false)
    }
}

/**
 * Pure state reducer and query executor for the Clipboard Panel.
 */
object ClipboardPanelReducer {

    fun open(
        state: ClipboardPanelState,
        manager: ClipboardManager,
        privacyLocked: Boolean = false,
        privacyMessage: String? = null,
        banner: String? = null
    ): ClipboardPanelState {
        val nextState = state.copy(
            open = true,
            privacyLocked = privacyLocked,
            privacyMessage = privacyMessage,
            statusBanner = banner
        )
        return refresh(nextState, manager)
    }

    fun selectTab(
        state: ClipboardPanelState,
        tab: ClipboardTab,
        manager: ClipboardManager
    ): ClipboardPanelState = refresh(
        state.copy(
            activeTab = tab,
            searchMode = false,
            query = ""
        ),
        manager
    )

    fun selectFolder(
        state: ClipboardPanelState,
        folder: String,
        manager: ClipboardManager
    ): ClipboardPanelState = refresh(
        state.copy(activeTab = ClipboardTab.FOLDERS, selectedFolder = folder),
        manager
    )

    fun toggleSearch(state: ClipboardPanelState, manager: ClipboardManager): ClipboardPanelState =
        refresh(
            state.copy(
                searchMode = !state.searchMode,
                query = if (state.searchMode) "" else state.query
            ),
            manager
        )

    fun updateQuery(
        state: ClipboardPanelState,
        query: String,
        manager: ClipboardManager
    ): ClipboardPanelState = refresh(state.copy(query = query), manager)

    fun refresh(state: ClipboardPanelState, manager: ClipboardManager): ClipboardPanelState {
        manager.pruneExpired()
        val folders = manager.getFolders()
        val clips = if (state.privacyLocked) {
            emptyList()
        } else if (state.query.isNotBlank()) {
            manager.searchClips(
                query = state.query,
                pinnedOnly = state.activeTab == ClipboardTab.PINS,
                folderFilter = if (state.activeTab == ClipboardTab.FOLDERS) state.selectedFolder else null
            )
        } else {
            when (state.activeTab) {
                ClipboardTab.RECENT -> manager.getClips()
                ClipboardTab.PINS -> manager.getPinnedClips()
                ClipboardTab.FOLDERS -> manager.getClips(folderFilter = state.selectedFolder)
            }
        }
        return state.copy(
            clips = clips,
            folders = folders
        )
    }
}
