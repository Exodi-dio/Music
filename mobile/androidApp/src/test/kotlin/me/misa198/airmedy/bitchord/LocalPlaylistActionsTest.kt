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

    @Test
    fun `saved local order becomes anchored moves using track ids`() {
        val original = listOf(
            Song("a", "A", "Artist", null),
            Song("b", "B", "Artist", null),
            Song("c", "C", "Artist", null),
        )
        val calls = mutableListOf<Triple<String, String?, String?>>()

        reorderMusicPlaylist(original, listOf(original[1], original[2], original[0])) { id, previous, next ->
            calls += Triple(id, previous, next)
        }

        assertEquals(
            listOf(
                Triple("b", null, "a"),
                Triple("c", "b", "a"),
            ),
            calls,
        )
    }

    @Test
    fun `reversed move sequence reproduces the exact requested order`() {
        val original = listOf("a", "b", "c", "d")
        val target = original.reversed()
        val moves = musicPlaylistReorderMoves(original, target)
        val projected = original.toMutableList()

        moves.forEach { move ->
            projected.remove(move.trackId)
            val nextIndex = move.nextTrackId?.let(projected::indexOf)?.takeIf { it >= 0 }
            val previousIndex = move.previousTrackId?.let(projected::indexOf)?.takeIf { it >= 0 }?.plus(1)
            projected.add((nextIndex ?: previousIndex ?: projected.size).coerceIn(0, projected.size), move.trackId)
        }

        assertEquals(target, projected)
    }

    @Test
    fun `invalid or unchanged permutations perform no mutation`() {
        assertTrue(musicPlaylistReorderMoves(listOf("a", "b"), listOf("a", "b")).isEmpty())
        assertTrue(musicPlaylistReorderMoves(listOf("a", "b"), listOf("a", "missing")).isEmpty())
        assertTrue(musicPlaylistReorderMoves(listOf("a", "a", "b"), listOf("a", "b", "a")).isEmpty())
        assertTrue(musicPlaylistReorderMoves(listOf("a", "b"), listOf("a")).isEmpty())
    }
}
