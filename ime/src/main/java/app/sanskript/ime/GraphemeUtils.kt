package app.sanskript.ime

/**
 * Pure-Kotlin Unicode grapheme-cluster boundary utilities (UAX #29 subset covering
 * Emoji ZWJ sequences, skin-tone modifiers, variation selectors, keycaps, regional-indicator
 * flags, combining marks, Hangul Jamo, and CRLF) plus word-boundary lookup for Delete Word.
 *
 * Using grapheme boundaries instead of UTF-16 `Char` or single code points ensures
 * backspace never leaves half of a complex emoji or broken combining sequence behind.
 */
object GraphemeUtils {

    /**
     * Returns the UTF-16 start index of the user-perceived grapheme cluster immediately
     * preceding [offset] in [text]. Returns `0` when [offset] is at or before the start.
     */
    fun previousGraphemeBoundary(text: String, offset: Int = text.length): Int {
        val clamped = offset.coerceIn(0, text.length)
        if (clamped == 0) return 0

        var index = clamped

        // 1. Include any trailing Extend / ZWJ / Variation Selector / Modifier / SpacingMark / Tag
        //    characters attached to the cluster, walking backwards across ZWJ chains.
        while (index > 0) {
            val cp = text.codePointBefore(index)
            if (isExtend(cp) || isSpacingMark(cp) || isTagCharacter(cp)) {
                index -= Character.charCount(cp)
                continue
            }
            if (isSkinToneModifier(cp)) {
                index -= Character.charCount(cp)
                continue
            }
            break
        }

        if (index == 0) return 0

        // 2. Step over the base code point (or ZWJ-linked base).
        val lastCp = text.codePointBefore(index)
        index -= Character.charCount(lastCp)

        // 3. CRLF stays one grapheme cluster (UAX #29 GB3).
        if (lastCp == '\n'.code && index > 0 && text[index - 1] == '\r') {
            return index - 1
        }

        // 4. Regional-indicator flag pair: if [lastCp] is a regional indicator, count how many
        //    consecutive regional indicators precede it; pair them from the right so a flag
        //    deletes as a whole pair (2 indicators) without splitting an odd neighbor.
        if (isRegionalIndicator(lastCp)) {
            var riCount = 0
            var scan = index
            while (scan > 0) {
                val prev = text.codePointBefore(scan)
                if (!isRegionalIndicator(prev)) break
                scan -= Character.charCount(prev)
                riCount++
            }
            if (riCount % 2 == 1) {
                index = scan
            }
            return index
        }

        // 5. Walk backwards across ZWJ (U+200D) sequences: `<left> [Extend*] ZWJ <right>`.
        while (index > 0) {
            var probe = index
            while (probe > 0) {
                val ext = text.codePointBefore(probe)
                if (isExtend(ext) || isSkinToneModifier(ext)) {
                    probe -= Character.charCount(ext)
                } else {
                    break
                }
            }
            if (probe > 0 && text.codePointBefore(probe) == ZWJ) {
                probe -= Character.charCount(ZWJ)
                // Emoji ZWJ sequences often have a variation selector (e.g. 🏳️‍🌈, ❤️‍🔥)
                // on the LEFT side of ZWJ; skip any Extend/modifier before the left base.
                while (probe > 0) {
                    val leftExt = text.codePointBefore(probe)
                    if (isExtend(leftExt) || isSkinToneModifier(leftExt)) {
                        probe -= Character.charCount(leftExt)
                    } else {
                        break
                    }
                }
                if (probe > 0) {
                    val linked = text.codePointBefore(probe)
                    if (isExtendedPictographic(linked) || isEmojiLikeBase(linked) || isExtend(lastCp)) {
                        index = probe - Character.charCount(linked)
                        continue
                    }
                }
            }
            break
        }

        // 6. Hangul Jamo composition (L + V? + T?).
        if (isHangulV(lastCp) || isHangulT(lastCp)) {
            while (index > 0) {
                val prev = text.codePointBefore(index)
                if ((isHangulT(lastCp) && (isHangulV(prev) || isHangulL(prev))) ||
                    (isHangulV(lastCp) && isHangulL(prev))
                ) {
                    index -= Character.charCount(prev)
                    if (isHangulL(prev)) break
                } else {
                    break
                }
            }
        }

        // 7. Prepend characters attach to the following base (UAX #29 GB9b).
        while (index > 0) {
            val prev = text.codePointBefore(index)
            if (isPrepend(prev)) {
                index -= Character.charCount(prev)
            } else {
                break
            }
        }

        return index.coerceAtLeast(0)
    }

    /** Returns the last complete grapheme cluster in [text], or empty string if empty. */
    fun lastGraphemeCluster(text: String): String {
        if (text.isEmpty()) return ""
        val start = previousGraphemeBoundary(text, text.length)
        return text.substring(start)
    }

    /** Counts user-perceived grapheme clusters in [text]. */
    fun graphemeCount(text: String): Int {
        var count = 0
        var cursor = text.length
        while (cursor > 0) {
            val next = previousGraphemeBoundary(text, cursor)
            if (next >= cursor) break
            count++
            cursor = next
        }
        return count
    }

    /**
     * Resolves the UTF-16 length of the preceding word and its trailing whitespace
     * immediately before the end of [textBeforeCursor].
     *
     * - If the tail is whitespace-only, deletes that whitespace run.
     * - Otherwise deletes trailing whitespace, optional connector punctuation (`_`),
     *   and the preceding word token (letters/digits/marks/apostrophes inside words).
     * - Returns `0` when there is nothing to delete.
     */
    fun precedingWordDeleteLength(textBeforeCursor: String): Int {
        if (textBeforeCursor.isEmpty()) return 0
        var index = textBeforeCursor.length

        // Skip trailing whitespace (including newlines/tabs).
        while (index > 0) {
            val cp = textBeforeCursor.codePointBefore(index)
            if (!Character.isWhitespace(cp)) break
            index -= Character.charCount(cp)
        }

        // If there was only whitespace, delete the whole whitespace run.
        if (index == 0) return textBeforeCursor.length

        // If the character right before trailing whitespace is punctuation (not word char),
        // consume that punctuation cluster and its attached preceding word (matching
        // "hello world, " -> "hello "), or just the punctuation cluster if preceded by space.
        val anchorCp = textBeforeCursor.codePointBefore(index)
        if (!isWordCodePoint(anchorCp)) {
            val afterPunct = previousGraphemeBoundary(textBeforeCursor, index)
            if (afterPunct == 0) return textBeforeCursor.length
            val beforePunctCp = textBeforeCursor.codePointBefore(afterPunct)
            if (!isWordCodePoint(beforePunctCp)) {
                return textBeforeCursor.length - afterPunct
            }
            index = afterPunct
        }

        // Otherwise scan back across the full word token (including internal apostrophes/hyphens).
        while (index > 0) {
            val cp = textBeforeCursor.codePointBefore(index)
            if (!isWordCodePoint(cp)) break
            index -= Character.charCount(cp)
        }
        return textBeforeCursor.length - index
    }

    private fun isWordCodePoint(cp: Int): Boolean {
        if (cp == '_'.code || cp == '\''.code || cp == '\u2019'.code) return true
        return Character.isLetterOrDigit(cp) || isExtend(cp)
    }

    private const val ZWJ = 0x200D

    private fun isRegionalIndicator(cp: Int): Boolean = cp in 0x1F1E6..0x1F1FF

    private fun isSkinToneModifier(cp: Int): Boolean = cp in 0x1F3FB..0x1F3FF

    private fun isTagCharacter(cp: Int): Boolean = cp in 0xE0020..0xE007F

    private fun isSpacingMark(cp: Int): Boolean = when (cp) {
        0x0903, 0x093B, 0x093E, 0x093F, 0x0940, 0x0949, 0x094A, 0x094B, 0x094C,
        0x0982, 0x0983, 0x09BE, 0x09BF, 0x09C0, 0x09C7, 0x09C8, 0x09CB, 0x09CC,
        0x0A02, 0x0A03, 0x0A3E, 0x0A3F, 0x0A40, 0x0A47, 0x0A48, 0x0A4B, 0x0A4C,
        0x0B02, 0x0B03, 0x0B3E, 0x0B3F, 0x0B40, 0x0B47, 0x0B48, 0x0B4B, 0x0B4C -> true
        else -> false
    }

    private fun isPrepend(cp: Int): Boolean = cp in 0x0600..0x0605 ||
        cp == 0x06DD || cp == 0x070F || cp in 0x0890..0x0891 || cp in 0x08E2..0x08E3

    private fun isExtend(cp: Int): Boolean {
        if (cp == 0x200C) return true // ZWNJ
        if (cp in 0xFE00..0xFE0F) return true // Variation Selectors
        if (cp in 0xE0100..0xE01EF) return true // Variation Selectors Supplement
        if (cp == 0x20E3) return true // Combining Enclosing Keycap
        if (cp in 0x0300..0x036F) return true // Combining Diacritical Marks
        if (cp in 0x1AB0..0x1AFF) return true // Combining Diacritical Marks Extended
        if (cp in 0x1DC0..0x1DFF) return true // Combining Diacritical Marks Supplement
        if (cp in 0x20D0..0x20FF) return true // Combining Diacritical Marks for Symbols
        if (cp in 0xFE20..0xFE2F) return true // Combining Half Marks
        if (cp in 0x0591..0x05BD || cp == 0x05BF || cp in 0x05C1..0x05C2) return true // Hebrew marks
        if (cp in 0x064B..0x065F || cp == 0x0670) return true // Arabic harakat/tashkil
        if (cp in 0x094D..0x094D || cp in 0x0951..0x0957) return true // Devanagari virama/nukta
        val type = Character.getType(cp)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() && cp != 0x093E
    }

    private fun isHangulL(cp: Int): Boolean = cp in 0x1100..0x115F || cp in 0xA960..0xA97C
    private fun isHangulV(cp: Int): Boolean = cp in 0x1160..0x11A7 || cp in 0xD7B0..0xD7C6
    private fun isHangulT(cp: Int): Boolean = cp in 0x11A8..0x11FF || cp in 0xD7CB..0xD7FB

    /**
     * Broad, dependency-free check for emoji / pictographic code points commonly used
     * on the left side of an Emoji ZWJ sequence (e.g. 🏳, ❤, 👨, 👩, 🧑, 🐻, ☠, ✨).
     */
    private fun isExtendedPictographic(cp: Int): Boolean = when (cp) {
        0x00A9, 0x00AE, // © ®
        0x203C, 0x2049, // ‼ ⁉
        0x2122, 0x2139, // ™ ℹ
        in 0x2194..0x21AA, // arrows
        in 0x231A..0x231B, // watch, hourglass
        0x2328, 0x23CF, in 0x23E9..0x23FA,
        0x24C2, // Ⓜ
        in 0x25AA..0x25FE, // geometric shapes
        in 0x2600..0x27BF, // misc symbols & dingbats (☀ ☁ ☂ ☃ ❤ ☠ ✂ ✈ ✉ ✊ ✋ ✨ ...)
        in 0x2934..0x2935,
        in 0x2B05..0x2B55,
        0x3030, 0x303D, 0x3297, 0x3299,
        in 0x1F000..0x1FAFF, // Mahjong, Playing cards, Emoji blocks, Supplemental Symbols
        -> true
        else -> false
    }

    private fun isEmojiLikeBase(cp: Int): Boolean = when (cp) {
        0x0023, 0x002A, in 0x0030..0x0039 -> true // Keycap bases (#, *, 0-9)
        else -> isExtendedPictographic(cp)
    }
}
