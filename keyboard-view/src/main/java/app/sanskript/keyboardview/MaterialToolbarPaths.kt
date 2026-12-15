package app.sanskript.keyboardview

/**
 * Official Material Symbols icon path data (Apache-2.0, fonts.google.com/icons) for the
 * tools row, in the 24-unit Material box. Kept in one internal object so both the
 * painter and the JVM parser tests share the exact strings shipped in the app.
 */
internal object MaterialToolbarPaths {
    /** Material Symbols `apps`. */
    const val APPS: String =
        "m4 8h4V4H4v4zm0 6h4v-4H4v4zm6 6h4v-4h-4v4zm-6 0h4v-4H4v4zm6-6h4v-4h-4v4zm0-10v4h4V4h-4zm6 4h4V4h-4v4zm0 6h4v-4h-4v4zm0 6h4v-4h-4v4z"

    /** Material Symbols `content_paste`. */
    const val CLIPBOARD: String =
        "M5 21q-.825 0-1.412-.587T3 19V5q0-.825.588-1.412T5 3h4.175q.275-.875 1.075-1.437T12 1q1 0 1.788.563T14.85 3H19q.825 0 1.413.588T21 5v14q0 .825-.587 1.413T19 21zm0-2h14V5h-2v3H7V5H5zm7.713-14.288Q13 4.425 13 4t-.288-.712T12 3t-.712.288T11 4t.288.713T12 5t.713-.288"

    /** Material `translate` (outlined cut, matching the reference's lighter stroke weight). */
    const val TRANSLATE: String =
        "M12.87 15.07l-2.54-2.51.03-.03C12.07 10.6 13.11 8.77 13.84 6.41H16V4h-7V2H7v2H1v2h11.17C11.5 7.92 10.44 9.75 9 11.35 8.07 10.32 7.3 9.19 6.69 8h-2c.73 1.63 1.73 3.17 2.98 4.56l-5.09 5.02L4 19l5-5 3.11 3.11.76-2.04zM18.5 10h-2L12 22h2l1.12-3h4.75L21 22h2l-4.5-12zm-2.62 7l1.62-4.33L19.12 17h-3.24z"

    /** Material Symbols `calculate`. */
    const val CALCULATOR: String =
        "M8 18h1.5v-2h2v-1.5h-2v-2H8v2H6V16h2zm5-.75h5v-1.5h-5zm0-2.5h5v-1.5h-5zM6.25 9.2h5V7.7h-5zM5 21q-.825 0-1.412-.587T3 19V5q0-.825.588-1.412T5 3h14q.825 0 1.413.588T21 5v14q0 .825-.587 1.413T19 21zm9.1-10.05l1.4-1.4l1.4 1.4l1.05-1.05l-1.4-1.45l1.4-1.4L16.9 6l-1.4 1.4L14.1 6l-1.05 1.05l1.4 1.4l-1.4 1.45z"

    /** Material Symbols `search`. */
    const val SEARCH: String =
        "m19.6 21l-6.3-6.3q-.75.6-1.725.95T9.5 16q-2.725 0-4.612-1.888T3 9.5t1.888-4.612T9.5 3t4.613 1.888T16 9.5q0 1.1-.35 2.075T14.7 13.3l6.3 6.3zM9.5 14q1.875 0 3.188-1.312T14 9.5t-1.312-3.187T9.5 5T6.313 6.313T5 9.5t1.313 3.188T9.5 14"

    /** Material Symbols `mic`. */
    const val MIC: String =
        "M9.875 13.125Q9 12.25 9 11V5q0-1.25.875-2.125T12 2t2.125.875T15 5v6q0 1.25-.875 2.125T12 14t-2.125-.875M11 21v-3.075q-2.6-.35-4.3-2.325T5 11h2q0 2.075 1.463 3.538T12 16t3.538-1.463T17 11h2q0 2.625-1.7 4.6T13 17.925V21z"

    /** Material Symbols `auto_awesome` — the standard AI sparkles icon. */
    const val AUTO_AWESOME: String =
        "m19 9l-1.25-2.75L15 5l2.75-1.25L19 1l1.25 2.75L23 5l-2.75 1.25L19 9Zm0 14l-1.25-2.75L15 19l2.75-1.25L19 15l1.25 2.75L23 19l-2.75 1.25L19 23ZM9 20l-2.5-5.5L1 12l5.5-2.5L9 4l2.5 5.5L17 12l-5.5 2.5L9 20Z"

    /** Material Icons Round `emoji_symbols`, redrawn as the Symbols Library key mark. */
    val EMOJI_SYMBOLS: List<String> = listOf(
        "M10 5H4C3.45 5 3 5.45 3 6c0 .55.45 1 1 1h2v3c0 .55.45 1 1 1s1-.45 1-1V7h2c.55 0 1-.45 1-1C11 5.45 10.55 5 10 5Z",
        "M10 2H4C3.45 2 3 2.45 3 3s.45 1 1 1h6c.55 0 1-.45 1-1S10.55 2 10 2Z",
        "M20.89 13.11c-.39-.39-1.02-.39-1.41 0l-6.36 6.36c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0l6.36-6.36c.39-.39.39-1.02 0-1.41Z",
        "M15.5 11c1.38 0 2.5-1.12 2.5-2.5V4h2V2h-2c-.55 0-1 .45-1 1v3.51C16.58 6.19 16.07 6 15.5 6 14.12 6 13 7.12 13 8.5s1.12 2.5 2.5 2.5Z",
        "M10.45 18.09c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0l-.71.71-.71-.71.35-.35c.98-.98.98-2.56 0-3.54h0c-.49-.49-1.13-.73-1.77-.73-.64 0-1.28.24-1.77.73-.98.98-.98 2.56 0 3.54l.35.35-1.06 1.06c-.98.98-.98 2.56 0 3.54C4.22 21.76 4.86 22 5.5 22s1.28-.24 1.77-.73l1.06-1.06.71.71c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41l-.71-.71v0L10.45 18.09zM5.85 14.2c.12-.12.26-.15.35-.15s.23.03.35.15c.19.2.19.51 0 .71l-.35.35-.35-.36c-.19-.19-.15-.51 0-.71zM5.85 19.85C5.73 19.97 5.59 20 5.5 20s-.23-.03-.35-.15c-.19-.19-.19-.51 0-.71l1.06-1.06.71.71L5.85 19.85z"
    )
}
