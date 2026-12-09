package com.findtrack.app.ui.theme

/**
 * User choice for the app colors. SYSTEM follows the phone's dark mode switch;
 * LIGHT and DARK keep the choice no matter what the system does.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}
