package app.sanskript.theme

import kotlin.math.pow

object ColorUtils {

    /** Converts a theme color hex value to a packed ARGB integer. */
    fun toArgbInt(hex: String): Int = parseColor(hex).toInt()

    fun parseColor(hex: String): Long {
        val cleanHex = hex.trim().removePrefix("#")
        return when (cleanHex.length) {
            6 -> {
                val rgb = cleanHex.toLong(16)
                0xFF000000L or rgb
            }
            8 -> cleanHex.toLong(16)
            else -> throw IllegalArgumentException("Invalid color hex format: $hex")
        }
    }

    fun calculateLuminance(hex: String): Double {
        val color = parseColor(hex)
        val r = ((color shr 16) and 0xFF) / 255.0
        val g = ((color shr 8) and 0xFF) / 255.0
        val b = (color and 0xFF) / 255.0

        val rL = if (r <= 0.03928) r / 12.92 else ((r + 0.055) / 1.055).pow(2.4)
        val gL = if (g <= 0.03928) g / 12.92 else ((g + 0.055) / 1.055).pow(2.4)
        val bL = if (b <= 0.03928) b / 12.92 else ((b + 0.055) / 1.055).pow(2.4)

        return 0.2126 * rL + 0.7152 * gL + 0.0722 * bL
    }

    fun calculateContrast(hex1: String, hex2: String): Double {
        val l1 = calculateLuminance(hex1)
        val l2 = calculateLuminance(hex2)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }
}
