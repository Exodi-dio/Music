package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.settings.ThemeMode as BitChordThemeMode
import me.misa198.airmedy.settings.ThemeMode as MusicThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BitChordThemeSelectionTest {
    @Test
    fun `BitChord explicit choices override the legacy shell selection`() {
        assertFalse(resolveBitChordDarkTheme(BitChordThemeMode.LIGHT, MusicThemeMode.Oled, systemDark = true))
        assertTrue(resolveBitChordDarkTheme(BitChordThemeMode.DARK, MusicThemeMode.Light, systemDark = false))
    }

    @Test
    fun `system choice follows Music system and AMOLED behavior`() {
        assertTrue(resolveBitChordDarkTheme(BitChordThemeMode.SYSTEM, MusicThemeMode.System, systemDark = true))
        assertFalse(resolveBitChordDarkTheme(BitChordThemeMode.SYSTEM, MusicThemeMode.System, systemDark = false))
        assertTrue(resolveBitChordDarkTheme(BitChordThemeMode.SYSTEM, MusicThemeMode.Oled, systemDark = false))
        assertFalse(resolveBitChordDarkTheme(BitChordThemeMode.SYSTEM, MusicThemeMode.Light, systemDark = true))
    }
}
