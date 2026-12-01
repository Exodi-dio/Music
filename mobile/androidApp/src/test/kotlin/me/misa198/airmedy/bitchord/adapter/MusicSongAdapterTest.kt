package me.misa198.airmedy.bitchord.adapter

import java.io.File
import me.misa198.airmedy.bitchord.model.PlaybackSourceType
import me.misa198.airmedy.bitchord.model.QueueTier
import me.misa198.airmedy.sync.LibraryTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicSongAdapterTest {
    private val adapter = MusicSongAdapter(File("/tmp/music-tests"))

    @Test
    fun `maps local identity metadata queue origin and artwork without streaming ids`() {
        val track = LibraryTrack(
            id = "track-local-1",
            title = "A local song",
            artists = "Artist A, Artist B",
            album = "Local album",
            albumId = "album-local-1",
            audioPath = "content://music/document/1",
            artworkPath = "artwork/cover.webp",
            createdAt = "2026-01-02T03:04:05Z",
            updatedAt = "2026-01-03T03:04:05Z",
            trackNumber = 7,
            duration = 3_725,
            metadataJson = """{"artists":[{"id":"artist-a","name":"Artist A"},{"id":"artist-b","name":"Artist B"}]}""",
        )
        val song = adapter.song(
            track,
            queueTier = QueueTier.USER_QUEUE,
            playbackSource = "Local album",
            playbackSourceType = PlaybackSourceType.BROWSE,
            playbackSourceId = track.albumId,
        )
        assertEquals(track.id, song.videoId)
        assertEquals(track.audioPath, song.localUri)
        assertNull(song.localPath)
        assertEquals("1:02:05", song.durationText)
        assertEquals("Local album", song.albumName)
        assertEquals(listOf("artist-a", "artist-b"), song.artists.map { it.browseId })
        assertEquals(QueueTier.USER_QUEUE, song.queueTier)
        assertEquals(PlaybackSourceType.BROWSE, song.playbackSourceType)
        assertTrue(song.thumbnailUrl!!.startsWith("file:"))
        assertTrue(song.thumbnailUrl!!.contains("cover.webp"))
        assertFalse(song.isVideo)
    }

    @Test
    fun `formats durations and falls back to tagged artist names`() {
        assertNull(formatBitChordDuration(0))
        assertEquals("3:09", formatBitChordDuration(189))
        val song = adapter.song(LibraryTrack(id = "x", title = "", artists = "A; B; A", duration = 1))
        assertEquals("Unknown song", song.title)
        assertEquals(listOf("A", "B"), song.artists.map { it.name })
        assertEquals("0:01", song.durationText)
    }
}
