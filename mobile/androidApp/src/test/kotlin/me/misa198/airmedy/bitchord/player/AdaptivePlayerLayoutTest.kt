package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.graphics.Swatch
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.bitchord.theme.adaptiveArtworkUsesDark
import me.misa198.airmedy.bitchord.theme.artworkColorDistance
import me.misa198.airmedy.bitchord.theme.selectAdaptiveAccent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptivePlayerLayoutTest {
    @Test
    fun adaptiveIsAStablePersistedPlayerTheme() {
        assertEquals(PlayerTheme.ADAPTIVE, enumValueOf<PlayerTheme>("ADAPTIVE"))
        assertEquals(PlayerTheme.ADAPTIVE, PlayerTheme.entries.last())
    }

    @Test
    fun panelSelectionKeepsLyricsAndQueueMutuallyExclusive() {
        assertEquals(AdaptivePlayerPane.MAIN, adaptivePlayerPane(lyricsOpen = false, queueOpen = false))
        assertEquals(AdaptivePlayerPane.LYRICS, adaptivePlayerPane(lyricsOpen = true, queueOpen = false))
        assertEquals(AdaptivePlayerPane.QUEUE, adaptivePlayerPane(lyricsOpen = false, queueOpen = true))
        assertEquals(AdaptivePlayerPane.LYRICS, adaptivePlayerPane(lyricsOpen = true, queueOpen = true))
    }

    @Test
    fun artworkLuminanceChoosesReadableForegroundWithoutFollowingAppTheme() {
        assertTrue(adaptiveArtworkUsesDark(0f))
        assertTrue(adaptiveArtworkUsesDark(0.20f))
        assertFalse(adaptiveArtworkUsesDark(0.80f))
        assertFalse(adaptiveArtworkUsesDark(1f))
    }

    @Test
    fun adaptiveAccentUsesDistinctArtworkColourInsteadOfBackgroundColour() {
        val green = Swatch(0xFF176B3A.toInt(), population = 800)
        val lightGreen = Swatch(0xFF3D8B57.toInt(), population = 120)
        val red = Swatch(0xFFC9343C.toInt(), population = 36)

        val selected = selectAdaptiveAccent(green, listOf(green, lightGreen, red))

        assertEquals(red.rgb, selected.rgb)
        assertTrue(artworkColorDistance(selected.rgb, green.rgb) >= 0.18f)
    }

    @Test
    fun monochromeArtworkStillHasAStableFallback() {
        val charcoal = Swatch(0xFF242424.toInt(), population = 600)
        val grey = Swatch(0xFF888888.toInt(), population = 100)

        assertEquals(grey.rgb, selectAdaptiveAccent(charcoal, listOf(charcoal, grey)).rgb)
    }

    @Test
    fun adaptiveLyricsFontDefaultsToSfAndOffersReferenceVariants() {
        assertEquals(AdaptiveLyricsFont.DEFAULT, AdaptiveLyricsFont.entries.first())
        assertEquals(12, AdaptiveLyricsFont.entries.size)
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.TYPEWRITER))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.BLACKLETTER))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.INSTRUMENT_SERIF))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.PLAYFAIR_DISPLAY))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.DM_SERIF_DISPLAY))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.CORMORANT_GARAMOND))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.SPACE_GROTESK))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.COMFORTAA))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.CAVEAT))
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.DANCING_SCRIPT))
    }

    @Test
    fun queueDurationUsesReferenceHourAndMinuteShape() {
        assertEquals("1 hr, 35 min", adaptiveQueueDurationLabel(95L * 60_000L))
        assertEquals("42 min", adaptiveQueueDurationLabel(42L * 60_000L))
        assertEquals("0 min", adaptiveQueueDurationLabel(0L))
    }
}
