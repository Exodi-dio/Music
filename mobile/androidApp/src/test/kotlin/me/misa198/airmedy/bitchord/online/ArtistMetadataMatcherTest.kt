package me.misa198.airmedy.bitchord.online

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtistMetadataMatcherTest {
    @Test fun `normalizes artist names like BitChord`() {
        assertEquals("krsna", ArtistMetadataMatcher.nameKey("KR\$NA"))
        assertEquals("beyonce", ArtistMetadataMatcher.nameKey("Beyoncé"))
        assertTrue(ArtistMetadataMatcher.sharesTitle(
            localTitles = listOf("Friends, Family & God"),
            onlineTitles = listOf("Friends, Family & God - Single"),
        ))
    }

    @Test fun `short or unrelated titles cannot prove an artist match`() {
        assertFalse(ArtistMetadataMatcher.sharesTitle(listOf("War"), listOf("War")))
        assertFalse(ArtistMetadataMatcher.sharesTitle(listOf("Local Song"), listOf("Another Song")))
        assertFalse(ArtistMetadataMatcher.sharesTitle(emptyList(), listOf("Another Song")))
    }
}
