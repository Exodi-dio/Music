package me.misa198.airmedy.ui.screens

import me.misa198.airmedy.R
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.components.homeGreetingRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HomeShelvesTest {
    @Test
    fun topShelvesAggregateLocalPlayCountsAndOmitUnplayedItems() {
        val artists = listOf(
            LibraryArtist(id = "a1", name = "First"),
            LibraryArtist(id = "a2", name = "Second"),
            LibraryArtist(id = "a3", name = "Unplayed"),
        )
        val albums = listOf(
            LibraryAlbum(id = "al1", title = "First album"),
            LibraryAlbum(id = "al2", title = "Second album"),
            LibraryAlbum(id = "al3", title = "Unplayed album"),
        )
        val tracks = listOf(
            track(id = "t1", albumId = "al1", artistId = "a1", playCount = 2),
            track(id = "t2", albumId = "al1", artistId = "a1", playCount = 3),
            track(id = "t3", albumId = "al2", artistId = "a2", playCount = 4),
            track(id = "t4", albumId = "al3", artistId = "a3", playCount = 0),
        )

        assertEquals(listOf("a1", "a2"), homeTopArtists(artists, tracks).map(LibraryArtist::id))
        assertEquals(listOf("al1", "al2"), homeTopAlbums(albums, tracks).map(LibraryAlbum::id))
        assertFalse(homeTopArtists(artists, tracks).any { it.id == "a3" })
        assertFalse(homeTopAlbums(albums, tracks).any { it.id == "al3" })
    }

    @Test
    fun recentShelvesUseNewestDatesAndRetroPreviewLimit() {
        val artists = (1..8).map { index ->
            LibraryArtist(
                id = "a$index",
                name = "Artist $index",
                createdAt = "2026-01-0${index}T00:00:00Z",
            )
        }
        val albums = (1..8).map { index ->
            LibraryAlbum(
                id = "al$index",
                title = "Album $index",
                createdAt = "2026-02-0${index}T00:00:00Z",
            )
        }

        assertEquals((8 downTo 4).map { "a$it" }, homeRecentArtists(artists).map(LibraryArtist::id))
        assertEquals((8 downTo 4).map { "al$it" }, homeRecentAlbums(albums).map(LibraryAlbum::id))
        assertEquals(HomeShelfLimit, homeRecentArtists(artists).size)
        assertEquals(HomeShelfLimit, homeRecentAlbums(albums).size)
    }

    @Test
    fun favoriteShelfReadsEmbeddedMetadataAndKeepsPreviewBounded() {
        val tracks = (1..12).map { index ->
            track(
                id = "t$index",
                albumId = "album",
                artistId = "artist",
                playCount = 0,
                favorite = index != 1,
            )
        }

        val favorites = homeFavoriteTracks(tracks)
        assertEquals(HomeFavoriteLimit, favorites.size)
        assertFalse(favorites.any { it.id == "t1" })
        assertEquals("t2", favorites.first().id)
    }

    @Test
    fun greetingUsesStableDayBoundaries() {
        assertEquals(R.string.home_greeting_night, homeGreetingRes(0))
        assertEquals(R.string.home_greeting_night, homeGreetingRes(4))
        assertEquals(R.string.home_greeting_morning, homeGreetingRes(5))
        assertEquals(R.string.home_greeting_morning, homeGreetingRes(11))
        assertEquals(R.string.home_greeting_afternoon, homeGreetingRes(12))
        assertEquals(R.string.home_greeting_afternoon, homeGreetingRes(16))
        assertEquals(R.string.home_greeting_evening, homeGreetingRes(17))
        assertEquals(R.string.home_greeting_evening, homeGreetingRes(21))
        assertEquals(R.string.home_greeting_night, homeGreetingRes(22))
        assertEquals(R.string.home_greeting_night, homeGreetingRes(23))
    }

    private fun track(
        id: String,
        albumId: String,
        artistId: String,
        playCount: Int,
        favorite: Boolean = false,
    ) = LibraryTrack(
        id = id,
        title = id,
        artists = artistId,
        albumId = albumId,
        playCount = playCount,
        metadataJson = """{"artists":[{"id":"$artistId","name":"$artistId"}],"is_favorite":$favorite}""",
    )
}
