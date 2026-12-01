package me.misa198.airmedy.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAudioRulesTest {
    @Test
    fun `recognizes supported extensions case-insensitively`() {
        assertTrue(isSupportedLocalAudio("Track.FLAC", "application/octet-stream"))
        assertTrue(isSupportedLocalAudio("Track.opus", "audio/opus"))
        assertTrue(isSupportedLocalAudio("Atmos.eac3", "audio/eac3"))
        assertTrue(isSupportedLocalAudio("Dolby Digital.ac3", "audio/ac3"))
        assertTrue(isSupportedLocalAudio("Cinema.DTS", "audio/vnd.dts"))
        assertTrue(isSupportedLocalAudio("Album.mka", "audio/x-matroska"))
        assertTrue(isSupportedLocalAudio("Voice.amr", "audio/amr"))
        assertFalse(isSupportedLocalAudio("cover.jpg", "image/jpeg"))
        assertFalse(isSupportedLocalAudio("playlist.m3u", "audio/x-mpegurl"))
    }

    @Test
    fun `uses filename only when metadata title is unavailable`() {
        assertEquals("A song", localTrackTitleFromFilename("A song.flac"))
        assertEquals("Unknown song", localTrackTitleFromFilename(".flac"))
    }

    @Test
    fun `normalizes partial dates and numeric tags`() {
        assertEquals("2024", localPartialDate("2024"))
        assertEquals("2024-03-07", localPartialDate("20240307"))
        assertEquals("2024-03-07", localPartialDate("2024-03-07T12:00:00Z"))
        assertEquals(3, localLeadingNumber("3/12"))
        assertEquals(0, localLeadingNumber("not a number"))
    }

    @Test
    fun `splits multi-value tags without splitting ordinary artist punctuation`() {
        assertEquals(listOf("Artist A", "Artist B"), localMetadataNames("Artist A; Artist B"))
        assertEquals(listOf("AC/DC"), localMetadataNames("AC/DC"))
        assertEquals(listOf("Fallback"), localMetadataNames(null, "Fallback"))
    }

    @Test
    fun `folder labels decode document tree names`() {
        assertEquals("Music", localFolderLabel("content://com.android.externalstorage.documents/tree/primary%3AMusic"))
    }

    @Test
    fun `local ids are stable deterministic and namespaced`() {
        val first = stableLocalId("track", "content://music/one")
        assertEquals(first, stableLocalId("track", "content://music/one"))
        assertNotEquals(first, stableLocalId("track", "content://music/two"))
        assertNotEquals(first, stableLocalId("album", "content://music/one"))
        assertTrue(first.startsWith("track-"))
    }
}
