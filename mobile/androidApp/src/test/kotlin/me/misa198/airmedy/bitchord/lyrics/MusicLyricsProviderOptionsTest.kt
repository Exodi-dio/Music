package me.misa198.airmedy.bitchord.lyrics

import me.misa198.airmedy.bitchord.player.providerLyricResult
import me.misa198.airmedy.lyrics.Lyric
import me.misa198.airmedy.lyrics.LyricsProviderPreference
import me.misa198.airmedy.lyrics.LyricsSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class MusicLyricsProviderOptionsTest {
    @Test
    fun `installed custom providers are visible in priority order`() {
        val options = installedLyricsProviderOptions(
            providers = listOf(
                LyricsProviderPreference("lrc-red", true),
                LyricsProviderPreference("custom", true),
                LyricsProviderPreference("lrclib", false),
            ),
            providerNames = mapOf("lrc-red" to "lrc.red", "custom" to "My lyrics"),
        )

        assertEquals(listOf("lrc-red", "custom"), options.map { it.pluginId })
        assertEquals(LyricsSource.LRC_RED, options[0].source)
        assertEquals("My lyrics", options[1].label)
        assertNull(options[1].source)
    }

    @Test
    fun `custom selection matches the stable provider id rather than display name`() {
        val provider = LyricsProviderOption(source = null, pluginId = "custom", label = "My lyrics")
        val other = result("lrc-red", "lrc.red")
        val expected = result("custom", "A renamed provider")

        assertSame(expected, providerLyricResult(listOf(other, expected), provider))
        assertNull(providerLyricResult(listOf(other), provider))
        assertEquals("custom", lyricsProviderIdFromSource("custom-synced"))
    }

    private fun result(id: String, displayName: String) = LyricsSearchResult(
        provider = displayName,
        trackName = "Track",
        artistName = "Artist",
        duration = 100,
        lyric = Lyric("[00:01.00] lyric", "$id-synced"),
        providerId = id,
    )
}
