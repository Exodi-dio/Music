package me.misa198.airmedy.bitchord.adapter

import me.misa198.airmedy.lyrics.Lyric
import me.misa198.airmedy.lyrics.LyricsFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicLyricsAdapterTest {
    @Test fun `plain text stays untimed`() {
        val lines = bitChordLyrics(Lyric("First\nSecond", "local", LyricsFormat.PLAIN_TEXT))!!
        assertEquals(listOf("First", "Second"), lines.map { it.text })
        assertTrue(lines.none { it.timeMs > 0L })
    }

    @Test fun `line synced lrc keeps text and end timing without pretending word sync`() {
        val lines = bitChordLyrics(Lyric("[00:01.00]Hello\n[00:03.00]World", "LRCLIB", LyricsFormat.LRC))!!
        assertEquals(listOf("Hello", "World"), lines.map { it.text })
        assertEquals(1_000L, lines.first().timeMs)
        assertFalse(lines.first().isWordSynced)
    }

    @Test fun `ttml keeps real word and background vocal timing`() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata"
                xmlns:itunes="http://music.apple.com/lyric-ttml-internal" itunes:timing="Word">
              <body><div>
                <p begin="1.000" end="2.000"><span begin="1.000" end="1.500">We</span> <span begin="1.500" end="2.000">talk</span></p>
                <p begin="3.000" end="4.000"><span begin="3.000" end="3.500">Lead</span><span ttm:role="x-bg" begin="3.500" end="4.000"><span begin="3.500" end="4.000">(oh)</span></span></p>
              </div></body>
            </tt>
        """.trimIndent()
        val lines = bitChordLyrics(Lyric(ttml, "lrc.red", LyricsFormat.TTML))!!
        assertTrue(lines.first().isWordSynced)
        assertEquals(listOf("We ", "talk"), lines.first().words.map { it.text })
        assertEquals(1_000L, lines.first().words.first().startMs)
        assertEquals(2_000L, lines.first().words.last().endMs)
        assertEquals("oh", lines[1].background?.text)
    }
}
