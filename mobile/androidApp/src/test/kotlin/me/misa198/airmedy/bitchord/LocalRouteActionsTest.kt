package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.sync.LibraryTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalRouteActionsTest {
    @Test
    fun `playback source opens only a real album id`() {
        assertEquals("album", playbackAlbumSourceId(LibraryTrack("track", "Song", "Artist", albumId = "album")))
        assertNull(playbackAlbumSourceId(LibraryTrack("track", "Song", "Artist", albumId = "")))
        assertNull(playbackAlbumSourceId(null))
    }

    @Test
    fun `detail back closes its nested shelf before reorder or page`() {
        val shelf = HomeShelf("Albums", emptyList())
        assertEquals(DetailBackAction.CLOSE_SHELF, detailBackAction(shelf, reordering = true))
        assertEquals(DetailBackAction.CLOSE_REORDER, detailBackAction(null, reordering = true))
        assertEquals(DetailBackAction.CLOSE_PAGE, detailBackAction(null, reordering = false))
    }

    @Test
    fun `radio seed follows local candidate order and never uses an ineligible track`() {
        assertEquals(
            "second",
            localMoodRadioSeed(listOf("first", "second", "third"), setOf("second", "third")),
        )
        assertNull(localMoodRadioSeed(listOf("first", "second"), setOf("other")))
        assertNull(localMoodRadioSeed(emptyList(), setOf("first")))
    }
}
