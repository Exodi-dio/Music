package me.misa198.airmedy.bitchord.components

import me.misa198.airmedy.bitchord.model.Song
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReorderPlaylistPageTest {
    private val songs = listOf(
        Song("one", "One", "Artist", null),
        Song("two", "Two", "Artist", null),
    )

    @Test
    fun `local track ids enable Save after reordering without remote set ids`() {
        assertTrue(songs.all { it.setVideoId == null })
        assertTrue(reorderPlaylistOrderChanged(songs, songs.reversed()))
        assertFalse(reorderPlaylistOrderChanged(songs, songs.toList()))
    }

    @Test
    fun `remote set ids remain the preferred row identity`() {
        val remote = songs.mapIndexed { index, song -> song.copy(setVideoId = "set-$index") }
        assertTrue(reorderPlaylistOrderChanged(remote, remote.reversed()))
        assertFalse(reorderPlaylistOrderChanged(remote, remote.toList()))
    }
}
