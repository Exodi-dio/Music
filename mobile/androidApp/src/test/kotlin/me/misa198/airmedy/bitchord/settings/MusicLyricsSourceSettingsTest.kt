package me.misa198.airmedy.bitchord.settings

import me.misa198.airmedy.bitchord.lyrics.LyricsSource
import me.misa198.airmedy.lyrics.LyricsFormat
import me.misa198.airmedy.lyrics.LyricsPluginPreferences
import me.misa198.airmedy.lyrics.LyricsProviderPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicLyricsSourceSettingsTest {
    private val preferences = LyricsPluginPreferences(
        providers = listOf(
            LyricsProviderPreference("custom", true),
            LyricsProviderPreference("lrclib", true),
            LyricsProviderPreference("lrc-red", true),
        ),
    )

    @Test
    fun `source toggles update retained providers without removing custom plugins`() {
        val updated = preferences.withBitChordLyricsSources(setOf(LyricsSource.LRCLIB))

        assertEquals(listOf("custom", "lrclib", "lrc-red"), updated.providers.map { it.id })
        assertTrue(updated.providers.first { it.id == "custom" }.enabled)
        assertTrue(updated.providers.first { it.id == "lrclib" }.enabled)
        assertFalse(updated.providers.first { it.id == "lrc-red" }.enabled)
    }

    @Test
    fun `source priority reorders built-ins and leaves custom providers after them`() {
        val updated = preferences.withBitChordLyricsOrder(listOf(LyricsSource.LRCLIB, LyricsSource.LRC_RED))

        assertEquals(listOf("lrclib", "lrc-red", "custom"), updated.providers.map { it.id })
    }

    @Test
    fun `syllable preference changes real format priority`() {
        assertEquals(
            listOf(LyricsFormat.TTML, LyricsFormat.LRC, LyricsFormat.PLAIN_TEXT),
            preferences.withSyllablePriority(true).formats,
        )
        assertEquals(
            listOf(LyricsFormat.LRC, LyricsFormat.TTML, LyricsFormat.PLAIN_TEXT),
            preferences.withSyllablePriority(false).formats,
        )
    }
}
