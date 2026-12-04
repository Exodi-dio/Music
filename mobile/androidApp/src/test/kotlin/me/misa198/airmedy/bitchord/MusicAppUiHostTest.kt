package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.settings.SongSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicAppUiHostTest {
    @Test
    fun `detail sorts survive their persisted round trip independently`() {
        val sorts = mapOf(
            "album-one" to SongSort.TRACK_NUMBER,
            "playlist-two" to SongSort.DATE_ADDED_DESC,
        )

        assertEquals(sorts, decodeDetailSongSorts(encodeDetailSongSorts(sorts)))
    }

    @Test
    fun `playlist pins preserve order remove entries and enforce the five pin limit`() {
        val first = playlistPinsAfterToggle(listOf("one"), "two")
        assertEquals(listOf("one", "two"), first.playlistIds)
        assertTrue(first.isPinned)

        val removed = playlistPinsAfterToggle(first.playlistIds, "one")
        assertEquals(listOf("two"), removed.playlistIds)
        assertTrue(!removed.isPinned)

        val full = listOf("one", "two", "three", "four", "five")
        assertEquals(full, playlistPinsAfterToggle(full, "six").playlistIds)
    }

    @Test
    fun `unknown or corrupt persisted sorts fall back safely`() {
        assertTrue(decodeDetailSongSorts(null).isEmpty())
        assertTrue(decodeDetailSongSorts("not json").isEmpty())
        assertTrue(decodeDetailSongSorts("""{"album":"NOT_A_SORT"}""").isEmpty())
    }
}
