package me.misa198.airmedy.local

import org.junit.Assert.assertEquals
import org.junit.Test

class ArtistSeparatorsTest {
    @Test
    fun defaultDelimitersSplitTrimAndDeduplicateArtists() {
        assertEquals(
            listOf("A", "B", "C"),
            splitArtistNames("A, B & C & A", DefaultArtistSeparators),
        )
    }

    @Test
    fun customDelimitersUseLiteralTextAndLongestMatchFirst() {
        assertEquals(
            listOf("One", "Two", "Three"),
            splitArtistNames("One feat. Two and Three", listOf(" feat. ", "and", "and ")),
        )
        assertEquals(listOf("AC/DC"), splitArtistNames("AC/DC", DefaultArtistSeparators))
    }

    @Test
    fun blankInputDoesNotInventAnArtist() {
        assertEquals(emptyList<String>(), splitArtistNames(" , & ", DefaultArtistSeparators))
    }
}
