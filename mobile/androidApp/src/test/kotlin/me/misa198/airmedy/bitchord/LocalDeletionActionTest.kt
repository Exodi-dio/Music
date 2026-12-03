package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalDeletionActionTest {
    private val song = Song("local-track", "Title", "Artist", null)

    @Test
    fun `presentation and dismissal never delete`() {
        val deleted = mutableListOf<String>()
        confirmTrackDeletion(false, song, deleted::add)
        confirmTrackDeletion(false, null, deleted::add)
        assertEquals(emptyList<String>(), deleted)
    }

    @Test
    fun `confirmation deletes exactly the selected local track`() {
        val deleted = mutableListOf<String>()
        confirmTrackDeletion(true, song, deleted::add)
        assertEquals(listOf("local-track"), deleted)
    }
}
