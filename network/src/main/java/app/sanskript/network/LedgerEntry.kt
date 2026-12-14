package app.sanskript.network

data class LedgerEntry(
    val id: String,
    val feature: String,
    val host: String,
    val bytesOut: Long,
    val bytesIn: Long,
    val timestamp: Long,
    val result: String
)
