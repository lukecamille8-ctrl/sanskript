package app.sanskript.clipboard

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Atomic, checksum-verified local file persistence for [ClipboardManager] (CL01, CL02).
 *
 * Uses a versioned binary record format (`SKCLP1`) with SHA-256 integrity verification and
 * atomic temp-file swap so clips and pins survive device reboots and corrupt files recover
 * cleanly without crashing the IME. Never writes to external storage and never logs content.
 */
class ClipboardStore(private val directory: File) {

    private val targetFile: File
        get() = File(directory, FILE_NAME)

    /** Loads persisted clips and last-seen timestamp, returning empty on missing or corrupt files. */
    fun load(): Snapshot {
        val file = targetFile
        if (!file.exists() || !file.isFile) return Snapshot(emptyList(), 0L)
        return try {
            val raw = file.readBytes()
            decode(raw)
        } catch (_: Exception) {
            Snapshot(emptyList(), 0L)
        }
    }

    /** Atomically persists [entries] and [lastKnownTimestampMs] to disk. */
    fun save(entries: List<ClipEntry>, lastKnownTimestampMs: Long) {
        if (!directory.exists()) {
            directory.mkdirs()
        }
        val bytes = encode(entries, lastKnownTimestampMs)
        val tempFile = File(directory, "$FILE_NAME.tmp")
        FileOutputStream(tempFile).use { fos ->
            fos.write(bytes)
            fos.flush()
            try {
                fos.fd.sync()
            } catch (_: Exception) {
                // Best-effort fsync; atomic move still protects against partial writes.
            }
        }
        val dest = targetFile
        if (!tempFile.renameTo(dest)) {
            // Windows/some filesystems cannot rename over an existing file directly.
            if (dest.exists()) dest.delete()
            if (!tempFile.renameTo(dest)) {
                tempFile.copyTo(dest, overwrite = true)
                tempFile.delete()
            }
        }
    }

    /** Deletes the persisted file (used by clear-all / privacy wipe). */
    fun clear() {
        val file = targetFile
        if (file.exists()) {
            file.delete()
        }
    }

    internal fun encode(entries: List<ClipEntry>, lastKnownTimestampMs: Long): ByteArray {
        val payload = ByteArrayOutputStream()
        DataOutputStream(payload).use { out ->
            out.writeInt(entries.size)
            out.writeLong(lastKnownTimestampMs)
            for (entry in entries) {
                writeString(out, entry.id)
                writeString(out, entry.content)
                writeString(out, entry.title)
                writeString(out, entry.htmlText.orEmpty())
                out.writeBoolean(entry.htmlText != null)
                writeString(out, entry.clipType.name)
                out.writeLong(entry.timestampMs)
                out.writeBoolean(entry.expiresAtMs != null)
                out.writeLong(entry.expiresAtMs ?: 0L)
                out.writeBoolean(entry.isPinned)
                out.writeBoolean(entry.pinExpiresAtMs != null)
                out.writeLong(entry.pinExpiresAtMs ?: 0L)
                writeString(out, entry.folder)
                writeString(out, entry.contentHash)
            }
            out.flush()
            val body = payload.toByteArray()
            val checksum = sha256(body)
            val framed = ByteArrayOutputStream(body.size + MAGIC.size + 4 + 32)
            DataOutputStream(framed).use { frame ->
                frame.write(MAGIC)
                frame.writeInt(VERSION)
                frame.write(checksum)
                frame.write(body)
            }
            return framed.toByteArray()
        }
    }

    internal fun decode(raw: ByteArray): Snapshot {
        if (raw.size < MAGIC.size + 4 + 32 + 4) throw IllegalArgumentException("Truncated clipboard store")
        val input = DataInputStream(ByteArrayInputStream(raw))
        val magic = ByteArray(MAGIC.size)
        input.readFully(magic)
        if (!magic.contentEquals(MAGIC)) throw IllegalArgumentException("Invalid magic")
        val version = input.readInt()
        if (version != VERSION) throw IllegalArgumentException("Unsupported version $version")
        val expectedHash = ByteArray(32)
        input.readFully(expectedHash)
        val body = input.readBytes()
        val actualHash = sha256(body)
        if (!actualHash.contentEquals(expectedHash)) throw IllegalArgumentException("Checksum mismatch")

        val bodyIn = DataInputStream(ByteArrayInputStream(body))
        val count = bodyIn.readInt()
        if (count < 0 || count > MAX_RECORDS) throw IllegalArgumentException("Invalid record count")
        val lastKnownTs = bodyIn.readLong()
        val entries = ArrayList<ClipEntry>(count)
        for (i in 0 until count) {
            val id = readString(bodyIn)
            val content = readString(bodyIn)
            val title = readString(bodyIn)
            val htmlRaw = readString(bodyIn)
            val hasHtml = bodyIn.readBoolean()
            val typeName = readString(bodyIn)
            val clipType = try {
                ClipType.valueOf(typeName)
            } catch (_: IllegalArgumentException) {
                ClipType.TEXT
            }
            val timestampMs = bodyIn.readLong()
            val hasExpiry = bodyIn.readBoolean()
            val expiresAt = bodyIn.readLong().let { if (hasExpiry) it else null }
            val isPinned = bodyIn.readBoolean()
            val hasPinExpiry = bodyIn.readBoolean()
            val pinExpiresAt = bodyIn.readLong().let { if (hasPinExpiry) it else null }
            val folder = readString(bodyIn)
            val contentHash = readString(bodyIn)
            entries.add(
                ClipEntry(
                    id = id,
                    content = content,
                    title = title,
                    htmlText = if (hasHtml) htmlRaw else null,
                    clipType = clipType,
                    timestampMs = timestampMs,
                    expiresAtMs = expiresAt,
                    isPinned = isPinned,
                    pinExpiresAtMs = pinExpiresAt,
                    folder = folder,
                    contentHash = contentHash
                )
            )
        }
        return Snapshot(entries, lastKnownTs)
    }

    private fun writeString(out: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        out.writeInt(bytes.size)
        out.write(bytes)
    }

    private fun readString(input: DataInputStream): String {
        val len = input.readInt()
        if (len < 0 || len > MAX_STRING_BYTES) throw IllegalArgumentException("Invalid string length")
        val bytes = ByteArray(len)
        input.readFully(bytes)
        return String(bytes, Charsets.UTF_8)
    }

    private fun sha256(data: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(data)

    data class Snapshot(
        val entries: List<ClipEntry>,
        val lastKnownTimestampMs: Long
    )

    private companion object {
        val MAGIC: ByteArray = "SKCLP1".toByteArray(Charsets.US_ASCII)
        const val VERSION: Int = 1
        const val FILE_NAME: String = "clips.dat"
        const val MAX_RECORDS: Int = 2000
        const val MAX_STRING_BYTES: Int = 2 * 1024 * 1024
    }
}
