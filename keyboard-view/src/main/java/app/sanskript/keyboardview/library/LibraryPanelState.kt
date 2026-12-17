package app.sanskript.keyboardview.library

import app.sanskript.symbols.LibraryItem
import app.sanskript.symbols.LibraryTab

/**
 * Pure state + reducer for the UniversalLibraryPanel (CR-0011/ADR-0010).
 *
 * The two primary tabs each keep their own session — query, category, scroll —
 * so switching libraries never loses the user's place (master spec §2.1, §35.2).
 * No Android imports: the reducer is JVM-unit-testable and the view only draws
 * the state and forwards user actions.
 */
data class LibraryPanelState(
    val open: Boolean = false,
    val activeTab: LibraryTab = LibraryTab.CHARACTERS,
    /** Per-tab sessions keyed by tab (query + category + scroll are preserved). */
    val sessions: Map<LibraryTab, TabSession> = emptyMap(),
    /** Current result rows for the active session (replaced or appended). */
    val results: List<LibraryItem> = emptyList(),
    /** True while a database page is loading (never blocks drawing). */
    val loading: Boolean = false,
    /** True when the compact search keyboard is shown for typing the query. */
    val searchMode: Boolean = false,
    /** Non-null shows the detail sheet for that item (overlay ownership, ADR-0008). */
    val detail: LibraryItem? = null,
    /** Search request counter; the view re-queries when it changes. */
    val searchGeneration: Int = 0,
) {

    data class TabSession(
        val query: String = "",
        val categoryId: String? = null,
        val scrollPx: Float = 0f,
    )

    val session: TabSession
        get() = sessions[activeTab] ?: TabSession()

    val query: String
        get() = session.query

    val categoryId: String?
        get() = session.categoryId

    val scrollPx: Float
        get() = session.scrollPx

    // --- Actions -------------------------------------------------------------

    sealed class Action {
        /** Opens the panel from one of the two bottom-row keys. */
        data class Open(val tab: LibraryTab) : Action()

        object Close : Action()

        data class SwitchTab(val tab: LibraryTab) : Action()

        /** Activates search input mode (keyboard rows appear inside the panel). */
        object SearchActivate : Action()

        /** Leaves search input mode (results for the typed query stay visible). */
        object SearchDismiss : Action()

        data class QueryChange(val query: String) : Action()

        data class CategorySelect(val categoryId: String?) : Action()

        /** Replaces the result list after a (re)query. */
        data class ResultsLoaded(val results: List<LibraryItem>, val generation: Int) : Action()

        /** Appends a page for infinite scroll. */
        data class ResultsAppended(val results: List<LibraryItem>) : Action()

        data class ScrollTo(val scrollPx: Float) : Action()

        data class DetailOpen(val item: LibraryItem) : Action()

        object DetailClose : Action()

        /** Bumped after favorites/recents change so grids re-resolve badges. */
        data class UserStateChanged(val generation: Int) : Action()
    }

    fun reduce(action: Action): LibraryPanelState = when (action) {
        is Action.Open -> copy(
            open = true,
            activeTab = action.tab,
            searchMode = false,
            detail = null,
        )

        Action.Close -> copy(
            open = false,
            searchMode = false,
            detail = null,
            results = emptyList(),
        )

        is Action.SwitchTab -> if (action.tab == activeTab) {
            this
        } else {
            copy(activeTab = action.tab, searchMode = false, detail = null, results = emptyList())
        }

        Action.SearchActivate -> copy(searchMode = true)

        Action.SearchDismiss -> copy(searchMode = false)

        is Action.QueryChange -> {
            if (query == action.query) {
                this
            } else {
                copy(
                    sessions = sessions + (activeTab to session.copy(query = action.query)),
                    searchGeneration = searchGeneration + 1,
                    detail = null,
                )
            }
        }

        is Action.CategorySelect -> {
            if (session.categoryId == action.categoryId && !action.categoryId.isNullOrEmpty()) {
                this
            } else {
                copy(
                    sessions = sessions + (activeTab to session.copy(categoryId = action.categoryId)),
                    searchGeneration = searchGeneration + 1,
                    detail = null,
                )
            }
        }

        is Action.ResultsLoaded ->
            if (action.generation == searchGeneration) {
                copy(results = action.results, loading = false)
            } else {
                this // stale response for a superseded query
            }

        is Action.ResultsAppended -> copy(results = results + action.results)

        is Action.ScrollTo ->
            copy(sessions = sessions + (activeTab to session.copy(scrollPx = action.scrollPx)))

        is Action.DetailOpen -> if (detail == action.item) this else copy(detail = action.item)

        Action.DetailClose -> copy(detail = null)

        is Action.UserStateChanged -> copy(searchGeneration = searchGeneration + 1)
    }

    companion object {
        /** Closes detail first, then search mode, then the panel (back order, K07). */
        fun handleBack(state: LibraryPanelState): Pair<LibraryPanelState, Boolean> = when {
            state.detail != null -> state.reduce(Action.DetailClose) to true
            state.searchMode -> state.reduce(Action.SearchDismiss) to true
            state.open -> state.reduce(Action.Close) to true
            else -> state to false
        }
    }
}
