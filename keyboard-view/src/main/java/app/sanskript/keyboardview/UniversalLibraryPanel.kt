package app.sanskript.keyboardview

import app.sanskript.symbols.CharacterRecord
import app.sanskript.symbols.EmojiRecord
import app.sanskript.symbols.ExpressionRecord
import app.sanskript.symbols.SymbolLibraryRepository

/** Primary top-level categories defined by KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md. */
enum class LibraryTab {
    CHARACTERS_AND_SYMBOLS,
    VISUALS_AND_EXPRESSIONS
}

/**
 * Universal Library Panel providing a searchable, dual-category library overlay
 * that operates strictly within the existing IME surface without changing keyboard height.
 */
class UniversalLibraryPanel(
    private val repository: SymbolLibraryRepository = SymbolLibraryRepository(),
    private val onInsert: (String) -> Unit = {},
    private val onClose: () -> Unit = {}
) {
    var activeTab: LibraryTab = LibraryTab.CHARACTERS_AND_SYMBOLS
        private set

    var searchQuery: String = ""
        private set

    var selectedCategory: String = "All"
        private set

    var isVisible: Boolean = false
        private set

    fun open(initialTab: LibraryTab) {
        activeTab = initialTab
        searchQuery = ""
        selectedCategory = "All"
        isVisible = true
    }

    fun close() {
        isVisible = false
        onClose()
    }

    fun switchTab(tab: LibraryTab) {
        activeTab = tab
        selectedCategory = "All"
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun selectCategory(category: String) {
        selectedCategory = category
    }

    fun getVisibleCharacterItems(): List<CharacterRecord> {
        val catFilter = if (selectedCategory == "All") null else selectedCategory
        return repository.searchCharacters(searchQuery, catFilter)
    }

    fun getVisibleEmojiItems(): List<EmojiRecord> {
        val catFilter = if (selectedCategory == "All") null else selectedCategory
        return repository.searchEmoji(searchQuery, catFilter)
    }

    fun getVisibleExpressionItems(): List<ExpressionRecord> {
        val catFilter = if (selectedCategory == "All") null else selectedCategory
        return repository.searchExpressions(searchQuery, catFilter)
    }

    fun handleItemTap(payload: String) {
        repository.addRecent(payload)
        onInsert(payload)
    }

    fun toggleFavorite(payload: String): Boolean {
        return repository.toggleFavorite(payload)
    }

    fun getRecents(): List<String> = repository.getRecents()

    fun getFavorites(): List<String> = repository.getFavorites()
}
