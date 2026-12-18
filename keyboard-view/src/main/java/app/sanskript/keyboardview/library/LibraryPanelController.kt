package app.sanskript.keyboardview.library

import android.os.Handler
import android.os.Looper
import app.sanskript.symbols.LibraryDatabase
import app.sanskript.symbols.LibraryItem
import app.sanskript.symbols.LibraryRepository
import app.sanskript.symbols.LibraryTab
import app.sanskript.symbols.UserLibraryStore
import java.util.concurrent.ExecutorService

/**
 * Drives [LibraryPanelState] for the UniversalLibraryPanel (CR-0011).
 *
 * The controller owns all database access: result pages load on a background
 * executor and are posted back to the main thread; the view only draws state
 * and forwards user actions. Searches are debounced and generation-tagged so
 * stale results never replace newer ones. Recents record only successful
 * insertions (master spec §23.2).
 *
 * The [repositoryProvider]/[storeProvider] indirection keeps the controller
 * constructible on the JVM for tests (providers return null before the
 * database is installed; the panel then shows its empty state).
 */
class LibraryPanelController(
    private val repositoryProvider: () -> LibraryRepository?,
    private val storeProvider: () -> UserLibraryStore?,
    private val background: ExecutorService,
    private val mainHandler: Handler = Handler(Looper.getMainLooper()),
    private val onStateChanged: () -> Unit,
    private val onInsert: (String) -> Boolean,
    private val onCopy: (String) -> Unit,
    private val nowMs: () -> Long = System::currentTimeMillis,
) {

    var state: LibraryPanelState = LibraryPanelState()
        private set

    private var loadOffset = 0
    private var hasMoreResults = false
    private var loadingPage = false
    private val pendingSearches = mutableSetOf<Int>()
    private val searchDebounce = Runnable { loadResults(replace = true) }

    // --- Public API used by the view ---------------------------------------

    fun dispatch(action: LibraryPanelState.Action) {
        val previous = state
        state = state.reduce(action)
        if (state == previous) return
        when (action) {
            is LibraryPanelState.Action.Open -> {
                cancelPendingSearch()
                loadResults(replace = true)
            }

            is LibraryPanelState.Action.SwitchTab -> {
                cancelPendingSearch()
                loadResults(replace = true)
            }

            is LibraryPanelState.Action.QueryChange -> {
                // Debounced live search (master spec §5.1).
                cancelPendingSearch()
                if (state.query.isNotBlank()) {
                    mainHandler.postDelayed(searchDebounce, SEARCH_DEBOUNCE_MS)
                } else {
                    loadResults(replace = true)
                }
            }

            is LibraryPanelState.Action.CategorySelect -> {
                cancelPendingSearch()
                loadResults(replace = true)
            }

            is LibraryPanelState.Action.UserStateChanged ->
                if (state.results.isNotEmpty()) loadResults(replace = true)

            else -> Unit
        }
        onStateChanged()
    }

    /** Back order (K07): detail sheet → search mode → panel. */
    fun handleBack(): Boolean {
        val (next, consumed) = LibraryPanelState.handleBack(state)
        if (!consumed) return false
        if (next.open != state.open || next.searchMode != state.searchMode) {
            cancelPendingSearch()
            loadResultsIfReopened(next, state)
        }
        state = next
        onStateChanged()
        return true
    }

    /** Search-keyboard key press (compact QWERTY inside the panel). */
    fun onSearchKey(hit: LibraryPanelLayout.SearchKeyHit) {
        when (hit) {
            is LibraryPanelLayout.SearchKeyHit.Letter ->
                dispatch(LibraryPanelState.Action.QueryChange(state.query + hit.letter))

            LibraryPanelLayout.SearchKeyHit.Backspace ->
                if (state.query.isNotEmpty()) {
                    dispatch(
                        LibraryPanelState.Action.QueryChange(
                            state.query.substring(0, state.query.length - 1)
                        )
                    )
                }

            LibraryPanelLayout.SearchKeyHit.Space ->
                dispatch(LibraryPanelState.Action.QueryChange(state.query + " "))

            LibraryPanelLayout.SearchKeyHit.Done ->
                dispatch(LibraryPanelState.Action.SearchDismiss)
        }
    }

    /**
     * Tap on a grid cell. Tap inserts immediately (master spec §6.1/§51.3);
     * the detail sheet opens through [openDetail] from long-press.
     */
    fun insert(item: LibraryItem) {
        val store = storeProvider()
        if (onInsert(item.payload)) {
            store?.recordInsertion(state.activeTab, item.stableId, nowMs())
        }
    }

    fun openDetail(item: LibraryItem) {
        dispatch(LibraryPanelState.Action.DetailOpen(item))
    }

    /** Detail sheet action buttons: 0 = insert, 1 = copy, 2 = favorite toggle. */
    fun onDetailButton(buttonIndex: Int) {
        val item = state.detail ?: return
        when (buttonIndex) {
            0 -> insert(item)
            1 -> onCopy(item.payload)
            2 -> {
                val store = storeProvider() ?: return
                if (store.isFavorite(state.activeTab, item.stableId)) {
                    store.removeFavorite(state.activeTab, item.stableId)
                } else {
                    store.addFavorite(state.activeTab, item.stableId, nowMs())
                }
                dispatch(LibraryPanelState.Action.UserStateChanged(generation = 0))
            }
        }
    }

    fun isFavorite(item: LibraryItem): Boolean =
        storeProvider()?.isFavorite(state.activeTab, item.stableId) ?: false

    /** True when the active library tab has at least one recorded recent item. */
    fun hasRecents(): Boolean =
        storeProvider()?.recents(state.activeTab).orEmpty().isNotEmpty()

    /** Loads the next page when the grid scroll nears the end. */
    fun loadMoreIfNeeded(scrollPx: Float, viewportHeightPx: Float) {
        if (!hasMoreResults || loadingPage || state.query.isNotBlank()) return
        if (scrollPx + viewportHeightPx * 2f < loadOffset * 0f + state.results.size * 0f) return
        // Simple heuristic: request more when the scroll passes half the loaded
        // content height (caller supplies px; controller only compares rows).
        if (scrollPx > (state.results.size - PAGE_AHEAD_ROWS) * APPROX_ROW_PX) {
            loadResults(replace = false)
        }
    }

    /** Recents-only view for the landing category, resolved to live records. */
    fun resolvedRecents(): List<LibraryItem> {
        val repository = repositoryProvider() ?: return emptyList()
        val store = storeProvider() ?: return emptyList()
        return repository.resolve(state.activeTab, store.recents(state.activeTab))
    }

    // --- Loading -------------------------------------------------------------

    private fun loadResultsIfReopened(next: LibraryPanelState, previous: LibraryPanelState) {
        // Panel reopened (back from search dismissed etc.) — nothing to reload;
        // kept for symmetry with future restore logic.
    }

    private fun cancelPendingSearch() {
        mainHandler.removeCallbacks(searchDebounce)
    }

    private fun loadResults(replace: Boolean) {
        val repository = repositoryProvider() ?: run {
            state = state.reduce(
                LibraryPanelState.Action.ResultsLoaded(emptyList(), state.searchGeneration)
            )
            return
        }
        if (replace) {
            loadOffset = 0
            hasMoreResults = true
            state = state.copy(loading = true)
        }
        if (loadingPage) return
        loadingPage = true
        val generation = state.searchGeneration
        val tab = state.activeTab
        val query = state.query
        val categoryId = state.categoryId
        val offset = loadOffset
        val limit = LibraryRepository.PAGE_SIZE
        background.execute {
            val items: List<LibraryItem> = try {
                when {
                    query.isNotBlank() ->
                        if (replace) repository.search(tab, query) else emptyList()

                    categoryId == null -> landingItems(repository, tab, limit)

                    categoryId == "recent" -> repository.resolve(
                        tab,
                        storeProvider()?.recents(tab).orEmpty()
                    )

                    categoryId == "favorites" -> repository.resolve(
                        tab,
                        storeProvider()?.favorites(tab).orEmpty()
                    )

                    tab == LibraryTab.CHARACTERS ->
                        repository.characterPage(categoryId, offset, limit)

                    else -> repository.emojiPage(categoryId, offset, limit)
                }
            } catch (error: RuntimeException) {
                emptyList()
            }
            mainHandler.post {
                loadingPage = false
                if (state.open && state.searchGeneration == generation) {
                    if (replace) {
                        hasMoreResults = items.size >= limit && query.isBlank()
                        loadOffset = items.size
                        dispatch(LibraryPanelState.Action.ResultsLoaded(items, generation))
                    } else {
                        hasMoreResults = items.size >= limit
                        loadOffset += items.size
                        dispatch(LibraryPanelState.Action.ResultsAppended(items))
                    }
                }
            }
        }
    }

    /**
     * Landing (no category selected): Recent when present, otherwise a useful
     * starter category — never an empty screen for new users (§54.2).
     */
    private fun landingItems(repository: LibraryRepository, tab: LibraryTab, limit: Int): List<LibraryItem> {
        val recents = repository.resolve(tab, storeProvider()?.recents(tab).orEmpty())
        if (recents.isNotEmpty()) return recents
        return when (tab) {
            LibraryTab.CHARACTERS -> repository.characterPage("punctuation", 0, limit)
            LibraryTab.VISUALS -> repository.emojiPage(null, 0, limit)
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 150L
        const val PAGE_AHEAD_ROWS = 4
        const val APPROX_ROW_PX = 160f
    }
}
