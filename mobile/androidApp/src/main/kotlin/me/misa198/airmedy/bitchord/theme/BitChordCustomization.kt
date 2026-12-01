package me.misa198.airmedy.bitchord.theme

/** BitChord's three appearance choices. Music's OLED mode remains in playback settings. */
enum class BitChordThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

/**
 * DEFAULT uses BitChord's measured one-cut-lighter SF Pro mapping; LEGACY uses
 * each original cut with its tighter spacing.
 */
enum class AppFont { DEFAULT, LEGACY }

enum class LocalMusicSort { TITLE_ASC, TITLE_DESC, DATE_ADDED, DATE_MODIFIED }

enum class SongSort { DEFAULT, TRACK_NUMBER, TITLE_ASC, TITLE_DESC, DATE_ADDED_ASC, DATE_ADDED_DESC }

enum class EqualizerMode { DYNAMIC, MANUAL }
