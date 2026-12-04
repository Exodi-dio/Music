package me.misa198.airmedy.bitchord.theme

/** BitChord's three appearance choices. Music's OLED mode remains in playback settings. */
enum class BitChordThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

/**
 * DEFAULT uses BitChord's measured one-cut-lighter SF Pro mapping; LEGACY uses
 * each original cut with its tighter spacing.
 */
enum class AppFont { DEFAULT, LEGACY }
