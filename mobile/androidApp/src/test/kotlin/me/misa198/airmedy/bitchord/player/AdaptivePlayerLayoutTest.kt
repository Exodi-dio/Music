package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.bitchord.theme.adaptiveArtworkUsesDark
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
}
