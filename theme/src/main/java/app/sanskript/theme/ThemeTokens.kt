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
    val experience: ThemeExperience = ThemeExperience()
)
