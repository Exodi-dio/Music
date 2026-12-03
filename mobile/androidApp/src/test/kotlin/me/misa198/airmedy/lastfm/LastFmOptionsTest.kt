package me.misa198.airmedy.lastfm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LastFmOptionsTest {
    private val track = LastFmTrack(
        id = "track",
        title = "Title",
        artist = "Artist A; Artist B",
        album = "Album",
    )

    @Test
    fun `master and individual switches gate real submission events`() {
        assertFalse(LastFmOptions(enabled = false).permits(LastFmPlaybackEvent.NowPlaying))
        assertFalse(LastFmOptions(nowPlayingEnabled = false).permits(LastFmPlaybackEvent.NowPlaying))
        assertFalse(LastFmOptions(scrobbleEnabled = false).permits(LastFmPlaybackEvent.Scrobble))
        assertTrue(LastFmOptions(nowPlayingEnabled = false).permits(LastFmPlaybackEvent.Scrobble))
        assertTrue(LastFmOptions(scrobbleEnabled = false).permits(LastFmPlaybackEvent.NowPlaying))
    }

    @Test
    fun `primary artist option changes only the submitted artist field`() {
        assertEquals("Artist A", track.withPrimaryArtistOnly(true).artist)
        assertEquals(track, track.withPrimaryArtistOnly(false))
        assertEquals("Title", track.withPrimaryArtistOnly(true).title)
    }
}
