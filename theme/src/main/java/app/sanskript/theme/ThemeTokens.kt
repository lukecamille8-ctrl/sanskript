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
    val keySpacing: Double = 4.0,
    val rowSpacing: Double = 6.0,
    val keyBorderWidth: Double = 0.0,
    val keyShadow: Double = 0.0,
    val keyShape: String = "rounded"
)

data class ThemeTypography(
    val fontFamily: String = "system",
    val fontAsset: String = "",
    val keyTextSize: Double = 22.0,
    val weight: Int = 500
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
    val rowHeights: List<Double> = listOf(46.0, 36.0, 50.0, 38.0, 44.0, 44.0, 44.0, 44.0, 30.0),
    val rowGaps: List<Double> = listOf(0.0, 0.0, 4.0, 5.0, 5.0, 5.0, 5.0, 2.0),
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
         * Creates the warm light palette aligned to the owner's supplied reference keyboard
         * (CR-0002): warm beige canvas `#DACDC5`, warm white keycaps `#F0EBE7`, pale rose
         * function keys `#E7DFDA`, near-black warm ink, and a single coral accent `#FF7276`
         * (also the Enter/action color). Keycaps read as full-width-radius stadium shapes.
         */
        fun paper(): ThemeTokens = ThemeTokens(
            id = "sanskript.paper",
            name = "Paper",
            appearance = "light",
            colors = ThemeColors().copy(
                keyboardBackground = "#DACDC5",
                keyBackground = "#F0EBE7",
                keyPressedBackground = "#E3DBD4",
                functionKeyBackground = "#E7DFDA",
                keyText = "#1E1E1E",
                keySecondaryText = "#343433",
                accent = "#FF7276",
                onAccent = "#1E1E1E",
                popupBackground = "#F7F3EF",
                popupText = "#1E1E1E",
                toolbarBackground = "#DACDC5",
                toolbarIcon = "#696461",
                suggestionBackground = "#DACDC5",
                suggestionText = "#1E1E1E",
                spanelBackground = "#DACDC5",
                spanelSurface = "#F5F1ED",
                spanelText = "#1E1E1E",
                spanelSecondaryText = "#5A5756",
                danger = "#FF7276"
            ),
            shape = ThemeShape(keyRadius = 13.0)
        )

        /** Creates the built-in system appearance tokens for the current Android light/dark mode. */
        fun systemDefault(isDark: Boolean): ThemeTokens {
            if (isDark) return ThemeTokens()
            return paper()
        }
    }
}
