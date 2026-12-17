package app.sanskript.theme

data class ThemeColors(
    val keyboardBackground: String = "#1C1C1E",
    val keyBackground: String = "#2C2C2E",
    val keyPressedBackground: String = "#3A3A3D",
    val functionKeyBackground: String = "#38383C",
    val keyText: String = "#F2F2F7",
    val keySecondaryText: String = "#AEAEB2",
    val accent: String = "#D6F36A",
    val onAccent: String = "#111411",
    val keyBorder: String = "#00000000",
    val popupBackground: String = "#3A3A3D",
    val popupText: String = "#F2F2F7",
    val toolbarBackground: String = "#1C1C1E",
    val toolbarIcon: String = "#F2F2F7",
    val suggestionBackground: String = "#1C1C1E",
    val suggestionText: String = "#F2F2F7",
    val spanelBackground: String = "#242426",
    val spanelSurface: String = "#303034",
    val spanelText: String = "#F2F2F7",
    val spanelSecondaryText: String = "#AEAEB2",
    val danger: String = "#FF6B6B",
    val success: String = "#7BD88F"
)

data class ThemeShape(
    val keyRadius: Double = 8.0,
    val keyRadiusHeightRatio: Double = 0.16,
    // CR-0012 (owner request): tighter gaps so keycaps occupy more of the row. The
    // former hard-coded 0.88 geometry multiplier is now expressed as tokens.
    val keySpacing: Double = 3.5,
    val rowSpacing: Double = 6.0,
    val keyBorderWidth: Double = 0.0,
    val keyShadow: Double = 0.0,
    val keyShape: String = "rounded"
)

data class ThemeTypography(
    val fontFamily: String = "system",
    val fontAsset: String = "",
    val keyTextSize: Double = 22.0,
    // CR-0012 (owner request): less-bold key ink. Consumed by KeyboardView to build the
    // legend typeface (API 28+ exact weight; older APIs fall back to regular sans-serif).
    val weight: Int = 400
)

data class ThemeSPanel(
    val alpha: Double = 0.88,
    val blurRadius: Double = 24.0,
    val cornerRadius: Double = 18.0
)

data class ThemeEffects(
    val pressAnim: String = "tone",
    val popupStyle: String = "balloon"
)

data class ThemeExperience(
    val soundPackId: String = "soft-tap",
    val hapticProfileId: String = "default"
)

/**
 * Keyboard stack dimensions, in dp, and key-unit counts used by keyboard views.
 *
 * @property handleStripHeight Handle-strip height.
 * @property handleWidth Handle pill width.
 * @property handleThickness Handle pill thickness.
 * @property rowHeights R1 through R9 heights in dp.
 * @property rowGaps Gaps between consecutive rows in dp.
 * @property sidePadding Horizontal stack padding.
 * @property bottomPadding Space after R9.
 * @property letterColumns Letter-row width in key units.
 * @property iconSize Standard icon size.
 * @property compactIconSize Icon size in compact toolbar rows.
 */
data class ThemeKeyboardGeometry(
    val handleStripHeight: Double = 14.0,
    val handleWidth: Double = 28.0,
    val handleThickness: Double = 3.0,
    // docs/01 §3 row budget: R1 40, R2 36, R3 40, R4 38, R5–R7 44, R8 44, R9 30.
    val rowHeights: List<Double> = listOf(40.0, 36.0, 40.0, 38.0, 44.0, 44.0, 44.0, 44.0, 30.0),
    // Vertical breathing room (CR-0004, refined CR-0012): 7dp between key rows, 8dp
    // above the number row (owner request: slightly more air between toolbar/suggestions
    // and the digits), 4dp before the sparse arrow row. Comfort ≈ 418dp.
    val rowGaps: List<Double> = listOf(0.0, 0.0, 8.0, 7.0, 7.0, 7.0, 7.0, 4.0),
    val sidePadding: Double = 3.0,
    val bottomPadding: Double = 4.0,
    val letterColumns: Int = 10,
    val iconSize: Double = 24.0,
    val compactIconSize: Double = 22.0
)

data class ThemeTokens(
    val id: String = "sanskript.graphite.dark",
    val name: String = "Graphite",
    val version: Int = 1,
    val author: String = "Sanskript",
    val license: String = "proprietary",
    val category: String = "core",
    val appearance: String = "dark",
    val colors: ThemeColors = ThemeColors(),
    val shape: ThemeShape = ThemeShape(),
    val typography: ThemeTypography = ThemeTypography(),
    val spanel: ThemeSPanel = ThemeSPanel(),
    val effects: ThemeEffects = ThemeEffects(),
    val experience: ThemeExperience = ThemeExperience(),
    val keyboardGeometry: ThemeKeyboardGeometry = ThemeKeyboardGeometry()
) {
    companion object {
        /**
         * Creates the warm light palette aligned to the owner's reference keyboard
         * (CR-0002, refined CR-0004): warm beige canvas `#DACDC6`, warm white keycaps
         * `#F0ECE8`, subtle pressed surface `#E5DCD5`, warm charcoal ink `#252321`,
         * toolbar icons `#68615D`, and a single coral accent `#F3767D` (also the
         * Enter/action color). Keycaps use soft 13dp-rounded rectangles with 5dp key
         * gaps; row heights and gaps follow the docs/01 §3 budget exactly
         * (R1 40, R2 36, R3 40, R4 38, R5–R7 44, R8 44, R9 30, 14dp handle).
         */
        fun paper(): ThemeTokens = ThemeTokens(
            id = "sanskript.paper",
            name = "Paper",
            appearance = "light",
            colors = ThemeColors().copy(
                keyboardBackground = "#DACDC6",
                keyBackground = "#F0ECE8",
                keyPressedBackground = "#E5DCD5",
                functionKeyBackground = "#E7DFDA",
                keyText = "#252321",
                keySecondaryText = "#343433",
                accent = "#F3767D",
                onAccent = "#252321",
                popupBackground = "#F7F3EF",
                popupText = "#252321",
                toolbarBackground = "#DACDC6",
                toolbarIcon = "#68615D",
                suggestionBackground = "#DACDC6",
                suggestionText = "#252321",
                spanelBackground = "#DACDC6",
                spanelSurface = "#F5F1ED",
                spanelText = "#252321",
                spanelSecondaryText = "#5A5756",
                danger = "#F3767D"
            ),
            shape = ThemeShape(keyRadius = 13.0, keySpacing = 4.5),
            typography = ThemeTypography(keyTextSize = 24.0, weight = 300)
        )

        /** Creates the built-in system appearance tokens for the current Android light/dark mode. */
        fun systemDefault(isDark: Boolean): ThemeTokens {
            if (isDark) return ThemeTokens()
            return paper()
        }
    }
}
