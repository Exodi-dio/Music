package me.misa198.airmedy.bitchord.player

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.misa198.airmedy.bitchord.theme.ArtworkPalette
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdaptivePlayerLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun cardLayoutUsesRealMenuCallback() {
        var opened = false
        compose.setContent {
            TestAdaptiveLayout(fullBleed = false, onOpenMenu = { opened = true })
        }

        compose.onNodeWithTag("adaptive_card_artwork").assertIsDisplayed()
        compose.onNodeWithTag("adaptive_menu").assertIsDisplayed().performClick()
        assertTrue(opened)
    }

    @Test
    fun fullBleedLayoutDoesNotAlsoRenderCardArtwork() {
        compose.setContent { TestAdaptiveLayout(fullBleed = true) }

        compose.onNodeWithTag("adaptive_player").assertIsDisplayed()
        compose.onNodeWithTag("adaptive_card_artwork").assertDoesNotExist()
    }

    @Test
    fun lyricsAndQueueUseTheirExistingPanels() {
        compose.setContent {
            TestAdaptiveLayout(pane = AdaptivePlayerPane.LYRICS)
        }
        compose.onNodeWithTag("adaptive_lyrics_panel").assertIsDisplayed()
        compose.onNodeWithText("Lyrics panel").assertIsDisplayed()
        compose.onNodeWithTag("adaptive_controls").assertIsDisplayed()
        compose.onNodeWithText("Lyrics status").assertIsDisplayed()
        compose.onNodeWithText("Panel actions").assertIsDisplayed()
    }

    @Composable
    private fun TestAdaptiveLayout(
        fullBleed: Boolean = false,
        pane: AdaptivePlayerPane = AdaptivePlayerPane.MAIN,
        onOpenMenu: () -> Unit = {},
    ) {
        val palette = ArtworkPalette(
            background = Color.White,
            wash = Color(0xFFF4F4F4),
            elevated = Color(0xFFE4E4E4),
            accent = Color.Black,
            onBackground = Color.Black,
            onBackgroundVariant = Color.DarkGray,
            divider = Color.LightGray,
        )
        MaterialTheme {
            CompositionLocalProvider(LocalPlayerInk provides palette.onBackground) {
                AdaptivePlayerLayout(
                    palette = palette,
                    pane = pane,
                    fullBleedArtwork = fullBleed,
                    hasArtwork = false,
                    title = "Local song",
                    artist = "Local artist",
                    favorite = false,
                    shuffleEnabled = false,
                    repeatMode = RepeatModes.OFF,
                    controlsVisible = true,
                    reduceMotion = true,
                    artworkScale = 1f,
                    onToggleFavorite = {},
                    onOpenMenu = onOpenMenu,
                    onOpenAlbum = null,
                    onOpenArtist = null,
                    onShowMain = {},
                    onToggleLyrics = {},
                    onToggleQueue = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onOpenOutput = {},
                    artwork = { Box(it) },
                    background = { Box(it) },
                    lyricPreview = null,
                    scrubber = { Text("Scrubber") },
                    transport = { Text("Transport") },
                    volume = null,
                    lyricsPanel = { Text("Lyrics panel", modifier = it) },
                    queuePanel = { Text("Queue panel", modifier = it) },
                    lyricsStatus = { Text("Lyrics status") },
                    panelActions = { Text("Panel actions") },
                )
            }
        }
    }
}
