package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.graphics.Swatch
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import me.misa198.airmedy.bitchord.theme.adaptiveArtworkUsesDark
import me.misa198.airmedy.bitchord.theme.adaptiveBackgroundColor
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
    fun adaptiveAccentRejectsAPopularShadeOfThePrimaryHue() {
        val purple = Swatch(0xFF56358A.toInt(), population = 500)
        val lightPurple = Swatch(0xFF7654AC.toInt(), population = 1_200)
        val orange = Swatch(0xFFE07A32.toInt(), population = 42)

        assertEquals(orange.rgb, selectAdaptiveAccent(purple, listOf(purple, lightPurple, orange)).rgb)
    }

    @Test
    fun adaptiveBackgroundUsesTheExactLowerEdgeArtworkColor() {
        val edge = Color(0xFF2AA98B)
        assertEquals(edge, adaptiveBackgroundColor(edge))
    }

    @Test
    fun monochromeArtworkStillHasAStableFallback() {
        val charcoal = Swatch(0xFF242424.toInt(), population = 600)
        val grey = Swatch(0xFF888888.toInt(), population = 100)

        assertEquals(grey.rgb, selectAdaptiveAccent(charcoal, listOf(charcoal, grey)).rgb)
    }

    @Test
    fun paneMotionFollowsPlayerOrderWithoutRebuildingTheDeck() {
        assertEquals(1, adaptivePaneDirection(AdaptivePlayerPane.MAIN, AdaptivePlayerPane.LYRICS))
        assertEquals(1, adaptivePaneDirection(AdaptivePlayerPane.LYRICS, AdaptivePlayerPane.QUEUE))
        assertEquals(-1, adaptivePaneDirection(AdaptivePlayerPane.QUEUE, AdaptivePlayerPane.MAIN))
    }

    @Test
    fun cardArtworkUsesRegularPlayerWidthAndTitleReservation() {
        assertEquals(300.dp, adaptiveCardArtworkSide(300.dp, 500.dp))
        assertEquals(280.dp, adaptiveCardArtworkSide(500.dp, 360.dp))
        assertEquals(54.dp, adaptiveCardArtworkSide(300.dp, 80.dp))
    }

    @Test
    fun heroKeepsTheUpperArtworkClearAndUsesAShortBottomFade() {
        assertTrue(ADAPTIVE_HERO_OPAQUE_FRACTION >= 0.70f)
        assertTrue(ADAPTIVE_HERO_BLUR_START_FRACTION < ADAPTIVE_HERO_OPAQUE_FRACTION)
        assertTrue(ADAPTIVE_HERO_TRANSITION_END_FRACTION > ADAPTIVE_HERO_OPAQUE_FRACTION)
        assertTrue(ADAPTIVE_HERO_BLUR_VISIBLE_FRACTION - ADAPTIVE_HERO_BLUR_START_FRACTION <= 0.40f)
        assertEquals(0f, adaptiveHeroBlurAlpha(0f), 0f)
        assertEquals(0f, adaptiveHeroBlurAlpha(1f), 0f)
        assertEquals(1f, adaptiveHeroSharpAlpha(ADAPTIVE_HERO_OPAQUE_FRACTION), 0f)
        assertEquals(0f, adaptiveHeroSharpAlpha(ADAPTIVE_HERO_TRANSITION_END_FRACTION), 0f)
        assertEquals(0.5f, adaptiveSmoothstep(0f, 1f, 0.5f), 0f)
    }

    @Test
    fun adaptiveLyricsFontDefaultsToSfAndOffersReferenceVariants() {
        assertEquals(AdaptiveLyricsFont.DEFAULT, AdaptiveLyricsFont.entries.first())
        assertEquals(13, AdaptiveLyricsFont.entries.size)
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
        assertTrue(AdaptiveLyricsFont.entries.contains(AdaptiveLyricsFont.PIXEL))
    }

    @Test
    fun cutoutGeometryIsDeterministicAndBounded() {
        repeat(40) { index ->
            assertEquals(adaptiveCutoutAngle(123, index), adaptiveCutoutAngle(123, index))
            assertTrue(adaptiveCutoutAngle(123, index) in -9f..9f)
        }
    }

    @Test
    fun queueDurationUsesReferenceHourAndMinuteShape() {
        assertEquals("1 hr, 35 min", adaptiveQueueDurationLabel(95L * 60_000L))
        assertEquals("42 min", adaptiveQueueDurationLabel(42L * 60_000L))
        assertEquals("0 min", adaptiveQueueDurationLabel(0L))
    }
}
