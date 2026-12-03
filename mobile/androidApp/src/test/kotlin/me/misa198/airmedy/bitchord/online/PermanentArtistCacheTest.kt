package me.misa198.airmedy.bitchord.online

import java.io.File
import java.nio.file.Files
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.serialization.json.Json
import kotlinx.coroutines.test.runTest
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.UiState

class PermanentArtistCacheTest {
    private lateinit var root: File
    private lateinit var cache: PermanentArtistCache

    @Before fun setUp() {
        root = Files.createTempDirectory("music-artist-cache").toFile()
        cache = PermanentArtistCache(root)
    }

    @After fun tearDown() { root.deleteRecursively() }

    @Test fun `matched record survives reopen and keeps local artwork offline`() {
        val key = cache.keyFor("artist-local", "Kvi Baba")
        val record = CachedArtistEnrichment(
            key = key,
            artistName = "Kvi Baba",
            status = ArtistEnrichmentStatus.MATCHED,
            source = "apple",
            sourceArtistId = "123",
            fetchedAtMs = 100L,
            heroUrl = "https://example.com/hero.jpg",
            heroFile = "hero.jpg",
        )
        cache.write(record)
        File(root, "$key/hero.jpg").writeBytes(byteArrayOf(1, 2, 3))

        val reopened = PermanentArtistCache(root).read("artist-local", "Kvi Baba")
        assertEquals(record, reopened)
        assertTrue(cache.artworkLocation(reopened!!, ArtistArtworkKind.Hero)!!.startsWith("file:"))
        assertEquals("123", reopened.sourceArtistId)
    }

    @Test fun `corrupt or mismatched records never replace the last complete answer`() {
        val key = cache.keyFor("artist-local", "Artist")
        val record = CachedArtistEnrichment(
            key = key,
            artistName = "Artist",
            status = ArtistEnrichmentStatus.NOT_FOUND,
            source = "apple",
            fetchedAtMs = 100L,
        )
        cache.write(record)
        assertEquals(record, cache.read(key))
        File(root, "$key/artist.json").writeText("not json")
        assertNull(cache.read(key))
        cache.write(record)
        assertEquals(record, cache.read(key))
    }

    @Test fun `complete structured page and local evidence survive process reopen`() {
        val key = cache.keyFor("artist-local", "Artist")
        val localPage = DetailPage(
            browseId = "artist-local",
            title = "Artist",
            subtitle = "Artist",
            thumbnailUrl = null,
            songs = UiState.Success(listOf(Song("local-track", "Song", "Artist", null, localUri = "content://track"))),
            type = BrowseType.ARTIST,
        ).toCachedLocalPage()
        val onlinePage = CachedOnlineArtistPage(
            key = key,
            provider = "apple",
            providerArtistId = "123",
            providerResponseJson = "{\"artistName\":\"Artist\"}",
            localTitleEvidence = listOf("Song"),
            providerTitleEvidence = listOf("Song"),
            localPage = localPage,
        )
        val record = CachedArtistEnrichment(
            key = key,
            artistName = "Artist",
            status = ArtistEnrichmentStatus.MATCHED,
            source = "apple",
            sourceArtistId = "123",
            fetchedAtMs = 100L,
            onlinePageJson = Json.encodeToString(CachedOnlineArtistPage.serializer(), onlinePage),
        )
        cache.write(record)

        val reopened = PermanentArtistCache(root)
        val restored = reopened.onlinePage(reopened.read(key)!!)
        assertEquals(onlinePage, restored)
        val restoredSongs = restored?.localPage?.toDetailPage()?.songs as? UiState.Success
        assertEquals("local-track", restoredSongs?.data?.single()?.videoId)
        assertEquals("content://track", restoredSongs?.data?.single()?.localUri)

        val corrupt = record.copy(onlinePageJson = "not json")
        assertEquals(record, cache.read(key))
        assertNull(cache.onlinePage(corrupt))
    }

    @Test fun `partial artwork download never replaces the committed record`() = runTest {
        val key = cache.keyFor("artist-local", "Artist")
        val previous = CachedArtistEnrichment(
            key = key,
            artistName = "Artist",
            status = ArtistEnrichmentStatus.MATCHED,
            source = "apple",
            sourceArtistId = "123",
            fetchedAtMs = 100L,
            heroFile = "hero.jpg",
            onlinePageJson = "{\"complete\":true}",
        )
        cache.write(previous)
        File(root, "$key/hero.jpg").writeBytes(byteArrayOf(1, 2, 3))
        val refreshed = previous.copy(
            fetchedAtMs = 200L,
            heroUrl = "https://127.0.0.1:1/unavailable.jpg",
            heroFile = null,
            onlinePageJson = "{\"complete\":false}",
        )

        val partial = cache.cacheArtwork(refreshed)
        assertFalse(cache.requiredArtworkCached(partial))
        assertEquals(previous, cache.read(key))
    }

    @Test fun `remote artwork remains a fallback before download`() {
        val key = cache.keyFor("artist-local", "Artist")
        val record = CachedArtistEnrichment(
            key = key,
            artistName = "Artist",
            status = ArtistEnrichmentStatus.MATCHED,
            source = "apple",
            fetchedAtMs = 100L,
            heroUrl = "https://example.com/hero.jpg",
        )
        assertEquals(record.heroUrl, cache.artworkLocation(record, ArtistArtworkKind.Hero))
    }
}
