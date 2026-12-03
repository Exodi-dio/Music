package me.misa198.airmedy.bitchord.data.stats

import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import me.misa198.airmedy.bitchord.adapter.MusicSongAdapter
import me.misa198.airmedy.player.DailyTrackListeningStat
import me.misa198.airmedy.player.ListeningSession
import me.misa198.airmedy.sync.LibraryTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListeningStatsTest {
    private val adapter = MusicSongAdapter(File("/tmp/music-replay-tests"))
    private val today = LocalDate.of(2026, 12, 2)
    private val first = track(
        id = "local-first",
        title = "First",
        artist = "Artist A",
        album = "Album A",
        albumId = "album-a",
        artistId = "artist-a",
        genre = "Rock",
    )
    private val second = track(
        id = "local-second",
        title = "Second",
        artist = "Artist B",
        album = "Album B",
        albumId = "album-b",
        artistId = "artist-b",
        genre = "Pop",
    )
    private val tracks = listOf(first, second)
    private val daily = listOf(
        stat("local-first", "2026-11-30", 120, 2),
        stat("local-first", "2026-12-01", 60, 1),
        stat("local-second", "2026-12-01", 30, 1),
        stat("local-second", "2026-10-01", 999, 9),
        stat("missing-local-track", "2026-12-01", 500, 5),
        stat("local-first", "2025-12-31", 50, 1),
    )

    @Test
    fun `week aggregates only local tracks and ranks songs artists albums and genres`() {
        val summary = buildReplaySummary(
            ReplayPeriod.THIS_WEEK,
            today,
            tracks,
            daily,
            sessions = listOf(session("local-first", "2026-12-01T22:15:00", 60)),
            adapter = adapter,
        )

        assertEquals(210_000L, summary.totalMs)
        assertEquals(4, summary.totalPlays)
        assertEquals(listOf("local-first", "local-second"), summary.songs.map { it.song.videoId })
        assertEquals(180_000L, summary.songs[0].ms)
        assertEquals(3, summary.songs[0].plays)
        assertEquals("Artist A", summary.artists.single { it.title == "Artist A" }.title)
        assertEquals(180_000L, summary.artists.single { it.title == "Artist A" }.ms)
        assertEquals("Album A", summary.albums.first().title)
        assertEquals("Rock", summary.genres.first().title)
        assertEquals(180_000L, summary.genres.first().ms)
        assertEquals("busiest day was ${summary.busiestDay}", "2026-11-30", summary.busiestDay)
        assertEquals(120_000L, summary.busiestDayMs)
        assertEquals(22, summary.peakHour)
        assertTrue(summary.songs.none { it.song.videoId == "missing-local-track" })
    }

    @Test
    fun `month year and all time retain their exact boundaries`() {
        val month = buildReplaySummary(ReplayPeriod.THIS_MONTH, today, tracks, daily, emptyList(), adapter)
        val year = buildReplaySummary(ReplayPeriod.THIS_YEAR, today, tracks, daily, emptyList(), adapter)
        val all = buildReplaySummary(ReplayPeriod.ALL_TIME, today, tracks, daily, emptyList(), adapter)

        println("REPLAY_DEBUG month=${month.totalMs}, year=${year.totalMs}, all=${all.totalMs}, monthSongs=${month.songs.map { it.song.videoId to it.ms }}")
        assertEquals("month total was ${month.totalMs}", 210_000L, month.totalMs)
        assertEquals("year total was ${year.totalMs}", 1_209_000L, year.totalMs)
        assertEquals("all-time total was ${all.totalMs}", 1_259_000L, all.totalMs)
        assertEquals("2026-10-01", all.busiestDay)
        assertEquals("2025-12", all.since)
        assertEquals(13, year.totalPlays)
        assertEquals(14, all.totalPlays)
    }

    @Test
    fun `empty listening produces an honest empty replay`() {
        val summary = buildReplaySummary(ReplayPeriod.ALL_TIME, today, tracks, emptyList(), emptyList(), adapter)

        assertTrue(summary.isEmpty)
        assertEquals(0L, summary.totalMs)
        assertEquals(0, summary.totalPlays)
        assertNull(summary.busiestDay)
        assertNull(summary.peakHour)
        assertTrue(summary.artists.isEmpty())
        assertTrue(summary.genres.isEmpty())
    }

    private fun track(
        id: String,
        title: String,
        artist: String,
        album: String,
        albumId: String,
        artistId: String,
        genre: String,
    ) = LibraryTrack(
        id = id,
        title = title,
        artists = artist,
        album = album,
        albumId = albumId,
        audioPath = "content://music/$id",
        metadataJson = """{"artists":[{"id":"$artistId","name":"$artist"}],"genres":[{"name":"$genre"}]}""",
    )

    private fun stat(id: String, date: String, seconds: Int, plays: Int) = DailyTrackListeningStat(
        sourceDeviceId = "phone",
        localDate = date,
        trackId = id,
        listenedSeconds = seconds,
        playCount = plays,
    )

    private fun session(id: String, dateTime: String, seconds: Int): ListeningSession {
        val startedAt = LocalDateTime.parse(dateTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return ListeningSession(
            id = "session-$id",
            sourceDeviceId = "phone",
            trackId = id,
            startedAt = startedAt,
            endedAt = startedAt + seconds * 1_000L,
            listenedSeconds = seconds,
            qualifiedPlay = true,
        )
    }
}
