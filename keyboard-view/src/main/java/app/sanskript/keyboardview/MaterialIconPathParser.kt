package app.sanskript.keyboardview

/**
 * One closed-or-open sub-path of an icon, flattened to absolute cubic Béziers so the
 * Android renderer only needs [android.graphics.Path.cubicTo]. Lines and quadratic
 * segments are elevated to cubics during parsing.
 */
internal data class MaterialIconContour(
    val startX: Float,
    val startY: Float,
    val cubics: FloatArray,
    val closed: Boolean
) {
    override fun equals(other: Any?): Boolean = other is MaterialIconContour &&
        startX == other.startX &&
        startY == other.startY &&
        cubics.contentEquals(other.cubics) &&
        closed == other.closed

    override fun hashCode(): Int = 31 * (31 * startX.hashCode() + startY.hashCode()) +
        31 * cubics.contentHashCode() + closed.hashCode()
}

/** Parsed icon geometry: an ordered list of [MaterialIconContour]s in a 24-unit box. */
internal data class MaterialIconPath(val contours: List<MaterialIconContour>)

/**
 * Minimal SVG path-data parser for the official Material Symbols icon strings
 * (Apache-2.0, fonts.google.com/icons). Pure Kotlin so JVM unit tests verify every
 * embedded toolbar path without Android graphics.
 *
 * Supports the command set the Material Symbols font outlines use — `M/m`, `L/l`,
 * `H/h`, `V/v`, `C/c`, `S/s`, `Q/q`, `T/t`, `Z/z` — with implicit command repetition
 * and compact number literals (`.825.6` = 0.825 0.6, `0-.587` = 0 -0.587). Arcs
 * (`A/a`) are rejected loudly because font-derived outlines never contain them.
 */
internal object MaterialIconPathParser {

    private val COMMAND_ARITY: Map<Char, Int> = mapOf(
        'M' to 2, 'm' to 2,
        'L' to 2, 'l' to 2,
        'H' to 1, 'h' to 1,
        'V' to 1, 'v' to 1,
        'C' to 6, 'c' to 6,
        'S' to 4, 's' to 4,
        'Q' to 4, 'q' to 4,
        'T' to 2, 't' to 2,
        'Z' to 0, 'z' to 0
    )

    fun parse(pathData: String): MaterialIconPath {
        val contours = ArrayList<MaterialIconContour>()
        var pendingStartX = 0f
        var pendingStartY = 0f
        var pendingCubics = ArrayList<Float>()
        var pendingClosed = false
        var hasPending = false

        var x = 0f
        var y = 0f
        var contourStartX = 0f
        var contourStartY = 0f
        var lastCmd = ' '
        var lastCubicControlX = 0f
        var lastCubicControlY = 0f
        var lastQuadControlX = 0f
        var lastQuadControlY = 0f

        var index = 0
        val length = pathData.length

        fun flushPending() {
            if (hasPending && (pendingCubics.isNotEmpty() || pendingClosed)) {
                contours.add(
                    MaterialIconContour(
                        startX = pendingStartX,
                        startY = pendingStartY,
                        cubics = pendingCubics.toFloatArray(),
                        closed = pendingClosed
                    )
                )
            }
            pendingCubics = ArrayList()
            pendingClosed = false
            hasPending = false
        }

        fun skipSeparators() {
            while (index < length) {
                val c = pathData[index]
                if (c.isWhitespace() || c == ',') index++ else break
            }
        }

        fun readNumber(): Float {
            skipSeparators()
            val startIdx = index
            require(startIdx < length) { "Expected a number at offset $startIdx in path data" }
            if (pathData[index] == '+' || pathData[index] == '-') index++
            var seenDot = false
            var seenExponent = false
            while (index < length) {
                val c = pathData[index]
                when {
                    c.isDigit() -> index++
                    c == '.' && !seenDot && !seenExponent -> {
                        seenDot = true
                        index++
                    }
                    (c == 'e' || c == 'E') && !seenExponent && index > startIdx -> {
                        seenExponent = true
                        index++
                        if (index < length && (pathData[index] == '+' || pathData[index] == '-')) index++
                    }
                    else -> break
                }
            }
            require(index > startIdx) { "Expected a number at offset $startIdx in path data" }
            return pathData.substring(startIdx, index).toFloat()
        }

        fun addCubic(c1x: Float, c1y: Float, c2x: Float, c2y: Float, ex: Float, ey: Float) {
            pendingCubics.addAll(
                listOf(c1x, c1y, c2x, c2y, ex, ey)
            )
            x = ex
            y = ey
        }

        fun addLineTo(ex: Float, ey: Float) {
            addCubic(
                x + (ex - x) / 3f,
                y + (ey - y) / 3f,
                x + 2f * (ex - x) / 3f,
                y + 2f * (ey - y) / 3f,
                ex,
                ey
            )
        }

        fun addQuadTo(qx: Float, qy: Float, ex: Float, ey: Float) {
            addCubic(
                x + 2f / 3f * (qx - x),
                y + 2f / 3f * (qy - y),
                ex + 2f / 3f * (qx - ex),
                ey + 2f / 3f * (qy - ey),
                ex,
                ey
            )
        }

        while (index < length) {
            skipSeparators()
            if (index >= length) break
            val c = pathData[index]
            val cmd: Char = if (c.isLetter()) {
                index++
                c
            } else {
                // Implicit repetition; after M/m the SVG spec repeats with L/l.
                when (lastCmd) {
                    'M' -> 'L'
                    'm' -> 'l'
                    else -> lastCmd
                }
            }
            val arity = requireNotNull(COMMAND_ARITY[cmd]) {
                "Unsupported path command '$cmd' at offset $index"
            }
            if (arity == 0 && !c.isLetter()) {
                throw IllegalArgumentException(
                    "Path data repeats a close command with coordinates at offset $index"
                )
            }

            if (arity == 0) {
                require(cmd == 'Z' || cmd == 'z')
                pendingClosed = true
                x = contourStartX
                y = contourStartY
                flushPending()
                lastCmd = cmd
                continue
            }

            if (!hasPending) {
                pendingStartX = x
                pendingStartY = y
                hasPending = true
            }

            when (cmd) {
                'M' -> {
                    flushPending()
                    x = readNumber()
                    y = readNumber()
                    contourStartX = x
                    contourStartY = y
                    pendingStartX = x
                    pendingStartY = y
                    hasPending = true
                }
                'm' -> {
                    flushPending()
                    x += readNumber()
                    y += readNumber()
                    contourStartX = x
                    contourStartY = y
                    pendingStartX = x
                    pendingStartY = y
                    hasPending = true
                }
                'L' -> {
                    val ex = readNumber()
                    val ey = readNumber()
                    addLineTo(ex, ey)
                }
                'l' -> {
                    val ex = x + readNumber()
                    val ey = y + readNumber()
                    addLineTo(ex, ey)
                }
                'H' -> addLineTo(readNumber(), y)
                'h' -> addLineTo(x + readNumber(), y)
                'V' -> addLineTo(x, readNumber())
                'v' -> addLineTo(x, y + readNumber())
                'C' -> {
                    val c1x = readNumber()
                    val c1y = readNumber()
                    val c2x = readNumber()
                    val c2y = readNumber()
                    val ex = readNumber()
                    val ey = readNumber()
                    addCubic(c1x, c1y, c2x, c2y, ex, ey)
                    lastCubicControlX = c2x
                    lastCubicControlY = c2y
                }
                'c' -> {
                    val c1x = x + readNumber()
                    val c1y = y + readNumber()
                    val c2x = x + readNumber()
                    val c2y = y + readNumber()
                    val ex = x + readNumber()
                    val ey = y + readNumber()
                    addCubic(c1x, c1y, c2x, c2y, ex, ey)
                    lastCubicControlX = c2x
                    lastCubicControlY = c2y
                }
                'S', 's' -> {
                    val c1x: Float
                    val c1y: Float
                    if (lastCmd == 'C' || lastCmd == 'c' || lastCmd == 'S' || lastCmd == 's') {
                        c1x = 2f * x - lastCubicControlX
                        c1y = 2f * y - lastCubicControlY
                    } else {
                        c1x = x
                        c1y = y
                    }
                    val c2x: Float
                    val c2y: Float
                    val ex: Float
                    val ey: Float
                    if (cmd == 'S') {
                        c2x = readNumber()
                        c2y = readNumber()
                        ex = readNumber()
                        ey = readNumber()
                    } else {
                        c2x = x + readNumber()
                        c2y = y + readNumber()
                        ex = x + readNumber()
                        ey = y + readNumber()
                    }
                    addCubic(c1x, c1y, c2x, c2y, ex, ey)
                    lastCubicControlX = c2x
                    lastCubicControlY = c2y
                }
                'Q' -> {
                    val qx = readNumber()
                    val qy = readNumber()
                    val ex = readNumber()
                    val ey = readNumber()
                    addQuadTo(qx, qy, ex, ey)
                    lastQuadControlX = qx
                    lastQuadControlY = qy
                }
                'q' -> {
                    val qx = x + readNumber()
                    val qy = y + readNumber()
                    val ex = x + readNumber()
                    val ey = y + readNumber()
                    addQuadTo(qx, qy, ex, ey)
                    lastQuadControlX = qx
                    lastQuadControlY = qy
                }
                'T', 't' -> {
                    val qx: Float
                    val qy: Float
                    if (lastCmd == 'Q' || lastCmd == 'q' || lastCmd == 'T' || lastCmd == 't') {
                        qx = 2f * x - lastQuadControlX
                        qy = 2f * y - lastQuadControlY
                    } else {
                        qx = x
                        qy = y
                    }
                    val ex: Float
                    val ey: Float
                    if (cmd == 'T') {
                        ex = readNumber()
                        ey = readNumber()
                    } else {
                        ex = x + readNumber()
                        ey = y + readNumber()
                    }
                    addQuadTo(qx, qy, ex, ey)
                    lastQuadControlX = qx
                    lastQuadControlY = qy
                }
            }
            lastCmd = cmd
        }
        flushPending()
        return MaterialIconPath(contours)
    }
}
