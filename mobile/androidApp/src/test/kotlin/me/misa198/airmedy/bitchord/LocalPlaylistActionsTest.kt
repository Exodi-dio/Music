package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPlaylistActionsTest {
    private val songs = listOf(
        Song("one", "One", "Artist", null),
        Song("two", "Two", "Artist", null),
        Song("one", "One duplicate", "Artist", null),
    )

    @Test
    fun `existing playlist receives distinct local track ids once`() {
        val calls = mutableListOf<Triple<String, List<String>, Boolean>>()
        var favorites = 0
        addSongsToMusicPlaylist(
            playlistId = "existing",
            favoritesPlaylistId = "favorites",
            songs = songs,
            onMembershipChange = { id, tracks, add -> calls += Triple(id, tracks, add) },
            onFavoriteToggle = { _, _ -> favorites++ },
        )

        assertEquals(listOf(Triple("existing", listOf("one", "two"), true)), calls)
        assertEquals(0, favorites)
    }

    @Test
    fun `liked songs uses real favorite toggles without a membership mutation`() {
        val favorites = mutableListOf<Pair<String, Boolean>>()
        var memberships = 0
        addSongsToMusicPlaylist(
            playlistId = "favorites",
            favoritesPlaylistId = "favorites",
            songs = songs,
            onMembershipChange = { _, _, _ -> memberships++ },
            onFavoriteToggle = { id, loved -> favorites += id to loved },
        )

        assertEquals(listOf("one" to true, "two" to true), favorites)
        assertEquals(0, memberships)
    }

    @Test
    fun `creation is explicit and only includes tracks when the transaction has them`() {
        val emptyCreations = mutableListOf<String>()
        val trackCreations = mutableListOf<Pair<String, List<String>>>()
        createMusicPlaylist(
            rawTitle = "  My playlist  ",
            songs = emptyList(),
            onCreate = emptyCreations::add,
            onCreateWithTracks = { title, ids -> trackCreations += title to ids },
        )
        createMusicPlaylist(
            rawTitle = "  My playlist  ",
            songs = songs,
            onCreate = emptyCreations::add,
            onCreateWithTracks = { title, ids -> trackCreations += title to ids },
        )
        createMusicPlaylist(
            rawTitle = "   ",
            songs = songs,
            onCreate = emptyCreations::add,
            onCreateWithTracks = { title, ids -> trackCreations += title to ids },
        )

        assertEquals(listOf("My playlist"), emptyCreations)
        assertEquals(listOf("My playlist" to listOf("one", "two")), trackCreations)
    }

    @Test
    fun `empty selection performs no write`() {
        var writes = 0
        addSongsToMusicPlaylist(
            playlistId = "existing",
            favoritesPlaylistId = "favorites",
            songs = emptyList(),
            onMembershipChange = { _, _, _ -> writes++ },
            onFavoriteToggle = { _, _ -> writes++ },
        )
        assertTrue(writes == 0)
    }
}
