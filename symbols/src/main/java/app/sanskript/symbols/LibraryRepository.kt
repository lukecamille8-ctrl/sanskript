package app.sanskript.symbols

import android.database.Cursor

/**
 * Query engine over the generated library database (SY01/SY02/SY05).
 *
 * All searches are offline and local; nothing here performs network I/O. The
 * database is read-only. Results are paged so large categories never materialize
 * fully in memory (master spec §8: virtualized, incremental).
 *
 * Category definitions (Characters tab) are derived from General_Category,
 * script and name patterns of the pinned UCD release — never a hand-typed
 * character list (master spec §3.2, §20.1).
 */
class LibraryRepository(
    private val database: LibraryDatabase,
    private val userStore: UserLibraryStore,
) {

    // --- Characters browsing -------------------------------------------------

    /** Safe browse categories for the Characters & Symbols tab, in display order. */
    fun characterCategories(): List<LibraryCategory> = CHARACTER_CATEGORIES

    /** Safe emoji group categories for the Visuals & Expressions tab. */
    fun emojiGroups(): List<LibraryCategory> {
        val db = database.open()
        val groups = mutableListOf<LibraryCategory>()
        db.rawQuery(
            "SELECT group_name FROM emoji_groups ORDER BY position",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(0)
                if (name.equals("component", ignoreCase = true)) continue
                groups.add(LibraryCategory(id = "group:" + name, label = name))
            }
        }
        return groups
    }

    /**
     * Loads one page of a category. [offset]/[limit] page through the category in
     * stable order; returns an empty list past the end.
     */
    fun characterPage(categoryId: String, offset: Int, limit: Int): List<LibraryItem> {
        val (selection, args) = characterCategoryQuery(categoryId)
        val sql = buildString {
            append("SELECT cp, payload, name, gc, script, block, alias, age, cls FROM characters")
            if (selection != null) append(" WHERE ").append(selection)
            append(" ORDER BY cp LIMIT ? OFFSET ?")
        }
        val fullArgs = (args ?: emptyList()) + listOf(limit.toString(), offset.toString())
        val entries = mutableListOf<LibraryItem>()
        database.open().rawQuery(sql, fullArgs.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                entries.add(LibraryItem.Character(cursor.toCharacterEntry()))
            }
        }
        return entries
    }

    /** Loads one page of emoji, optionally filtered to a group. */
    fun emojiPage(groupId: String?, offset: Int, limit: Int): List<LibraryItem> {
        val selection: String?
        val args: List<String>
        if (groupId == null) {
            selection = "status != 'component'"
            args = emptyList()
        } else {
            selection = "group_name = ? AND status != 'component'"
            args = listOf(groupId.removePrefix("group:"))
        }
        val entries = mutableListOf<LibraryItem>()
        database.open().rawQuery(
            "SELECT seq, cps, name, group_name, subgroup, status, age FROM emoji" +
                " WHERE $selection ORDER BY id LIMIT ? OFFSET ?",
            (args + listOf(limit.toString(), offset.toString())).toTypedArray(),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                entries.add(LibraryItem.Emoji(cursor.toEmojiEntry()))
            }
        }
        return entries
    }

    // --- Search ----------------------------------------------------------------

    /**
     * Searches one library (no cross-library mixing by default, master spec
     * §5.1). Characters: exact code point / pasted glyph / FTS on name, alias.
     * Emoji: FTS on CLDR name + keywords.
     */
    fun search(
        tab: LibraryTab,
        query: String,
        limit: Int = SEARCH_LIMIT,
    ): List<LibraryItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return when (tab) {
            LibraryTab.CHARACTERS -> searchCharacters(trimmed, limit)
            LibraryTab.VISUALS -> searchEmoji(trimmed, limit)
        }
    }

    private fun searchCharacters(query: String, limit: Int): List<LibraryItem> {
        val results = mutableListOf<LibraryItem>()

        // 1. Pasted glyph: exact code point first.
        if (FtsQueryBuilder.isPastedGlyph(query)) {
            lookupByCodePoint(query.codePointAt(0))?.let { results.add(it) }
        }

        // 2. Code point query (U+221E, 221E).
        val cp = FtsQueryBuilder.codePointQuery(query)
        if (cp > 0) {
            lookupByCodePoint(cp)?.let { entry ->
                if (results.none { it.stableId == entry.stableId }) results.add(entry)
            }
        }

        // 3. FTS on name/alias.
        val match = FtsQueryBuilder.build(query)
        if (match != null) {
            database.open().rawQuery(
                "SELECT c.cp, c.payload, c.name, c.gc, c.script, c.block, c.alias, c.age, c.cls" +
                    " FROM characters c JOIN char_fts f ON c.cp = f.docid" +
                    " WHERE char_fts MATCH ? AND c.cls != 'ADVANCED'" +
                    " ORDER BY length(c.name), c.cp LIMIT ?",
                arrayOf(match, limit.toString()),
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val item = LibraryItem.Character(cursor.toCharacterEntry())
                    if (results.none { it.stableId == item.stableId }) {
                        results.add(item)
                    }
                }
            }
        }
        return results.take(limit)
    }

    private fun searchEmoji(query: String, limit: Int): List<LibraryItem> {
        // Exact pasted emoji: match its code-point sequence.
        val results = mutableListOf<LibraryItem>()
        if (FtsQueryBuilder.isPastedGlyph(query)) {
            val key = query.codePoints().toArray().joinToString(" ") { "%04X".format(it) }
            lookupEmojiByCodePoints(key)?.let { results.add(it) }
        }
        val match = FtsQueryBuilder.build(query) ?: return results.take(limit)
        database.open().rawQuery(
            "SELECT seq, cps, name, group_name, subgroup, status, age FROM emoji" +
                " JOIN emoji_fts f ON emoji.id = f.docid" +
                " WHERE emoji_fts MATCH ? AND status != 'component'" +
                " ORDER BY id LIMIT ?",
            arrayOf(match, limit.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val item = LibraryItem.Emoji(cursor.toEmojiEntry())
                if (results.none { it.stableId == item.stableId }) {
                    results.add(item)
                }
            }
        }
        return results.take(limit)
    }

    /** Exact record for a code point, or null (unassigned/absent). */
    fun lookupByCodePoint(codePoint: Int): LibraryItem.Character? {
        database.open().rawQuery(
            "SELECT cp, payload, name, gc, script, block, alias, age, cls FROM characters WHERE cp = ?",
            arrayOf(codePoint.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) return LibraryItem.Character(cursor.toCharacterEntry())
        }
        return null
    }

    private fun lookupEmojiByCodePoints(cps: String): LibraryItem.Emoji? {
        database.open().rawQuery(
            "SELECT seq, cps, name, group_name, subgroup, status, age FROM emoji WHERE cps = ?",
            arrayOf(cps),
        ).use { cursor ->
            if (cursor.moveToFirst()) return LibraryItem.Emoji(cursor.toEmojiEntry())
        }
        return null
    }

    /** Resolves recents/favorite stable IDs to live records, dropping missing ones. */
    fun resolve(tab: LibraryTab, ids: List<UserLibraryStore.Record>): List<LibraryItem> {
        val items = mutableListOf<LibraryItem>()
        for (record in ids) {
            val item: LibraryItem? = if (record.stableId.startsWith("U+")) {
                record.stableId.removePrefix("U+").toIntOrNull(16)
                    ?.let { lookupByCodePoint(it) }
            } else {
                lookupEmojiByCodePoints(record.stableId)
            }
            item?.let { items.add(it) }
        }
        return items
    }

    // --- Category queries -------------------------------------------------------
    // Safe classes only; ADVANCED (control/format/private-use/separators) stays
    // out of ordinary browsing (master spec §9.4).

    private fun characterCategoryQuery(categoryId: String): Pair<String?, List<String>?> =
        when (categoryId) {
            "punctuation" -> "cls IN ('SAFE','COMBINING') AND gc IN ('Pc','Pd','Ps','Pe','Pi','Pf','Po')" to null
            "math" -> "cls IN ('SAFE','COMBINING') AND gc = 'Sm'" to null
            "currency" -> "cls IN ('SAFE','COMBINING') AND gc = 'Sc'" to null
            "modifier" -> "cls IN ('SAFE','COMBINING') AND gc = 'Sk'" to null
            "other_symbols" -> "cls IN ('SAFE','COMBINING') AND gc = 'So'" to null
            "numbers" -> "cls IN ('SAFE','COMBINING') AND gc IN ('Nd','Nl','No')" to null
            "marks" -> "cls IN ('SAFE','COMBINING') AND gc IN ('Mn','Mc','Me')" to null
            "arrows" -> "cls IN ('SAFE','COMBINING') AND (gc = 'Sm' OR gc = 'So') AND name LIKE '%ARROW%'" to null
            "latin" -> "cls IN ('SAFE','COMBINING') AND script = 'Latin' AND gc IN ('Lu','Ll','Lt','Lm','Lo')" to null
            "greek" -> "cls IN ('SAFE','COMBINING') AND script = 'Greek'" to null
            "cyrillic" -> "cls IN ('SAFE','COMBINING') AND script = 'Cyrillic'" to null
            "hebrew" -> "cls IN ('SAFE','COMBINING') AND script = 'Hebrew'" to null
            "arabic" -> "cls IN ('SAFE','COMBINING') AND script = 'Arabic'" to null
            "devanagari" -> "cls IN ('SAFE','COMBINING') AND script = 'Devanagari'" to null
            "han" -> "cls IN ('SAFE','COMBINING') AND script = 'Han'" to null
            "hiragana" -> "cls IN ('SAFE','COMBINING') AND script = 'Hiragana'" to null
            "katakana" -> "cls IN ('SAFE','COMBINING') AND script = 'Katakana'" to null
            "hangul" -> "cls IN ('SAFE','COMBINING') AND script = 'Hangul'" to null
            "all" -> "cls IN ('SAFE','COMBINING')" to null
            else -> if (categoryId.startsWith("block:")) {
                "cls IN ('SAFE','COMBINING') AND block = ?" to listOf(categoryId.removePrefix("block:"))
            } else {
                "cls IN ('SAFE','COMBINING')" to null
            }
        }

    private fun Cursor.toCharacterEntry(): CharacterEntry = CharacterEntry(
        codePoint = getInt(0),
        payload = getString(1),
        name = getString(2),
        generalCategory = getString(3),
        script = getString(4),
        block = getString(5),
        aliases = (getString(6) ?: "").split('|').filter { it.isNotEmpty() },
        age = getString(7) ?: "",
        cls = when (getString(8)) {
            "ADVANCED" -> CharacterClass.ADVANCED
            "COMBINING" -> CharacterClass.COMBINING
            "EXCLUDED" -> CharacterClass.EXCLUDED
            else -> CharacterClass.SAFE
        },
    )

    private fun Cursor.toEmojiEntry(): EmojiEntry = EmojiEntry(
        sequence = getString(0),
        codePoints = getString(1),
        name = getString(2),
        group = getString(3),
        subgroup = getString(4),
        status = getString(5),
        age = getString(6) ?: "",
    )

    companion object {
        const val SEARCH_LIMIT = 120
        const val PAGE_SIZE = 200

        private val CHARACTER_CATEGORIES = listOf(
            LibraryCategory("recent", "Recent"),
            LibraryCategory("favorites", "Favorites"),
            LibraryCategory("punctuation", "Punctuation"),
            LibraryCategory("math", "Mathematics"),
            LibraryCategory("currency", "Currency"),
            LibraryCategory("modifier", "Modifiers"),
            LibraryCategory("other_symbols", "Other symbols"),
            LibraryCategory("numbers", "Numbers"),
            LibraryCategory("marks", "Accents & marks"),
            LibraryCategory("arrows", "Arrows"),
            LibraryCategory("latin", "Latin"),
            LibraryCategory("greek", "Greek"),
            LibraryCategory("cyrillic", "Cyrillic"),
            LibraryCategory("hebrew", "Hebrew"),
            LibraryCategory("arabic", "Arabic"),
            LibraryCategory("devanagari", "Devanagari"),
            LibraryCategory("han", "Han"),
            LibraryCategory("hiragana", "Hiragana"),
            LibraryCategory("katakana", "Katakana"),
            LibraryCategory("hangul", "Hangul"),
            LibraryCategory("all", "All characters"),
        )

        /** Category ids in display order (readable by the view for chips). */
        val CHARACTER_CATEGORIES_IDS: List<String> =
            CHARACTER_CATEGORIES.map { it.id }

        /** Category labels in display order (readable by the view for chips). */
        val CHARACTER_CATEGORIES_LABELS: List<String> =
            CHARACTER_CATEGORIES.map { it.label }
    }
}
