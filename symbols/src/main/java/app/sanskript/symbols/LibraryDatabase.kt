package app.sanskript.symbols

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * Opens the generated read-only library database (CR-0011).
 *
 * The SQLite database (with FTS4 search tables) is generated at build time by
 * `tools/unicode_import/generate_library.py` and shipped as an asset
 * (`library/characters.db` + `library/version.json`). On first use the file is
 * copied into [Context.getFilesDir]; a changed `version.json` (new pinned data
 * release) triggers re-extraction. Runtime code never writes to the database,
 * never parses UCD text, and user data (favorites/recents) lives in
 * [UserLibraryStore] so data upgrades cannot lose it (master spec §7.5).
 */
class LibraryDatabase(private val context: Context) {

    data class Version(
        val unicodeVersion: String,
        val emojiVersion: String,
        val cldrVersion: String,
        val schemaVersion: Int,
    )

    private var database: SQLiteDatabase? = null

    /** Extracts the asset when needed and opens it read-only. */
    @Synchronized
    fun open(): SQLiteDatabase {
        database?.let { if (it.isOpen) return it }
        val dbFile = File(context.filesDir, DB_DIR + "/" + DB_FILE)
        val expectedVersion = readAssetVersion()
        val marker = File(context.filesDir, "$DB_DIR/$VERSION_FILE")
        val needsExtract =
            !dbFile.exists() ||
                !marker.exists() ||
                marker.readText().trim() != expectedVersion
        if (needsExtract) {
            dbFile.parentFile?.mkdirs()
            context.assets.open(ASSET_DIR + "/" + DB_FILE).use { input ->
                val tmp = File(dbFile.parentFile, DB_FILE + ".tmp")
                tmp.outputStream().use { output -> input.copyTo(output) }
                if (!tmp.renameTo(dbFile)) {
                    tmp.delete()
                    throw IllegalStateException("Unable to install library database")
                }
            }
            marker.writeText(expectedVersion)
        }
        val opened = SQLiteDatabase.openDatabase(
            dbFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY,
        )
        database = opened
        return opened
    }

    /** Version metadata recorded at generation time (from the database itself). */
    fun version(): Version {
        val db = open()
        val values = mutableMapOf<String, String>()
        db.rawQuery("SELECT key, value FROM meta", null).use { cursor ->
            while (cursor.moveToNext()) {
                values[cursor.getString(0)] = cursor.getString(1)
            }
        }
        return Version(
            unicodeVersion = values["unicode_version"] ?: "unknown",
            emojiVersion = values["emoji_version"] ?: "unknown",
            cldrVersion = values["cldr_version"] ?: "unknown",
            schemaVersion = values["schema_version"]?.toIntOrNull() ?: 0,
        )
    }

    private fun readAssetVersion(): String =
        context.assets.open(ASSET_DIR + "/" + VERSION_FILE).bufferedReader().use {
            it.readText().trim()
        }

    fun close() {
        database?.close()
        database = null
    }

    private companion object {
        const val ASSET_DIR = "library"
        const val DB_DIR = "library"
        const val DB_FILE = "characters.db"
        const val VERSION_FILE = "version.json"
    }
}
