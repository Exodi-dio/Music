package me.misa198.airmedy.bitchord.replay.year

import java.time.LocalDate
import me.misa198.airmedy.bitchord.data.stats.RankedSong
import me.misa198.airmedy.bitchord.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayYearModelTest {
    @Test
    fun `year badge is December-only`() {
        assertEquals(2026, ReplayYear.yearShown(LocalDate.of(2026, 12, 4)))
        assertNull(ReplayYear.yearShown(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun `listening personality follows dominant hours`() {
        val hours = LongArray(24) { 0 }
        hours[23] = 80
        hours[2] = 40
        assertEquals(ListeningPersonality.NIGHT_OWL, ReplayYear.personalityOf(hours.toList()))
        hours.fill(0)
        hours[8] = 90
        assertEquals(ListeningPersonality.EARLY_BIRD, ReplayYear.personalityOf(hours.toList()))
        hours.fill(0)
        hours[18] = 90
        assertEquals(ListeningPersonality.GOLDEN_HOUR, ReplayYear.personalityOf(hours.toList()))
        hours.fill(0)
        hours[12] = 90
        assertEquals(ListeningPersonality.DAYTIME, ReplayYear.personalityOf(hours.toList()))
        assertNull(ReplayYear.personalityOf(LongArray(24).toList()))
    }

    @Test
    fun `top song matches lead artist and avoids claimed ids`() {
        val songs = listOf(
            RankedSong(Song("one", "One", "Artist A; Guest", null), 100, 3),
            RankedSong(Song("two", "Two", "Artist B", null), 90, 2),
            RankedSong(Song("three", "Three", "Artist A", null), 80, 1),
        )

        assertEquals("one", ReplayYear.topSongBy(songs, "Artist A", emptySet())?.videoId)
        assertEquals("three", ReplayYear.topSongBy(songs, "Artist A", setOf("one"))?.videoId)
        assertNull(ReplayYear.topSongBy(songs, "Missing", emptySet()))
    }

    @Test
    fun `rapid transitions and close only publish the latest deck preparation`() {
        val gate = YearDeckLoadGate()
        val first = gate.next()
        val second = gate.next()
        val latest = gate.next()

        assertEquals(false, gate.isCurrent(first))
        assertEquals(false, gate.isCurrent(second))
        assertEquals(true, gate.isCurrent(latest))
        gate.next() // close during preparation
        assertEquals(false, gate.isCurrent(latest))
    }

    @Test
    fun `best part fallback stays within the song`() {
        assertEquals(BestPartStart(36_000, BestPartStart.Source.FALLBACK), BestPart.pick(null, emptyList(), 120_000))
        assertEquals(45_000L, BestPart.fallbackMs(0))
        assertEquals(0L, BestPart.fallbackMs(30_000))
    }
}
