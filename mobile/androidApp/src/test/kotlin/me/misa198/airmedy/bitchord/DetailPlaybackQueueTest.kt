package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.sync.LibraryTrack
import org.junit.Assert.assertEquals
import org.junit.Test

class DetailPlaybackQueueTest {
    @Test
    fun `detail playback contains only visible page tracks in their displayed order`() {
        val localTracks = listOf(
            LibraryTrack("library-first", "Library first", "Artist"),
            LibraryTrack("album-second", "Album second", "Artist"),
            LibraryTrack("album-first", "Album first", "Artist"),
        )
        val visibleSongs = listOf(
            Song("album-first", "Album first", "Artist", null),
            Song("album-second", "Album second", "Artist", null),
            Song("removed-from-library", "Stale row", "Artist", null),
        )

        val queue = detailPlaybackQueue(visibleSongs, localTracks.associateBy { it.id })

        assertEquals(listOf("album-first", "album-second"), queue.map { it.id })
    }
}
