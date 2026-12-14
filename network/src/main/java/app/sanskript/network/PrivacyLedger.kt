package app.sanskript.network

import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

class PrivacyLedger(private val maxEntries: Int = 2000) {

    private val entries = CopyOnWriteArrayList<LedgerEntry>()

    fun logEntry(
        feature: String,
        host: String,
        bytesOut: Long,
        bytesIn: Long,
        result: String,
        timestamp: Long = System.currentTimeMillis()
    ): LedgerEntry {
        val entry = LedgerEntry(
            id = UUID.randomUUID().toString(),
            feature = feature,
            host = host,
            bytesOut = bytesOut,
            bytesIn = bytesIn,
            timestamp = timestamp,
            result = result
        )
        entries.add(entry)
        while (entries.size > maxEntries) {
            entries.removeAt(0)
        }
        return entry
    }

    fun getEntries(): List<LedgerEntry> = entries.toList()

    fun clear() {
        entries.clear()
    }
}
