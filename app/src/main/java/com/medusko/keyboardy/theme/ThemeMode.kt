package com.medusko.keyboardy.theme

enum class ThemeMode(val title: String, val description: String) {
    SYSTEM(
        title = "System Default",
        description = "Follows Android system-wide dark or light mode setting"
    ),
    DARK(
        title = "Dark Mode",
        description = "Dark Obsidian surfaces with Cobalt Blue accents"
    ),
    OLED(
        title = "Dark OLED",
        description = "True pitch-black (#000000) surfaces and keyboard tray for OLED screens"
    ),
    LIGHT(
        title = "Light Mode",
        description = "High-contrast clean surfaces with preserved status bar icons"
    );

    fun nextCycle(isSystemCurrentlyDark: Boolean): ThemeMode {
        return when (this) {
            SYSTEM -> if (isSystemCurrentlyDark) OLED else DARK
            DARK -> OLED
            OLED -> LIGHT
            LIGHT -> DARK
        }
    }
}
