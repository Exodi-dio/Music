package me.misa198.airmedy.local

import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalTrackFactoryTest {
    @Test
    fun `builds canonical local track and uri assets`() {
        val document = LocalAudioDocument(
            uri = "content://music/tree/one/document/song",
            treeUri = "content://music/tree/one",
            documentId = "song",
            displayName = "song.flac",
            mimeType = "audio/flac",
            sizeBytes = 1234,
            lastModifiedMs = 1_700_000_000_000,
        )
        val metadata = LocalMetadata(
            title = "Title",
            artists = listOf("Artist A", "Artist B"),
            albumArtists = listOf("Album Artist"),
            album = "Album",
            genres = listOf("Genre"),
            composers = listOf("Composer"),
            releaseDate = "2024-03-07",
            durationMs = 65_000,
            trackNumber = 2,
            discNumber = 1,
            artwork = null,
        )

        val projection = localTrackProjection(document, metadata)
        val raw = projection.track.rawJson.jsonObject

        assertEquals("Title", projection.track.title)
        assertEquals("Artist A, Artist B", projection.track.artists)
        assertEquals(65, raw.getValue("duration").jsonPrimitive.content.toInt())
        assertEquals("2024-03-07", raw.getValue("release_date").jsonPrimitive.content)
        assertEquals(document.uri, projection.assets.single().storedPath)
        assertTrue(projection.track.id.startsWith("track-"))
        assertTrue(projection.track.albumId.startsWith("album-"))
    }
}
