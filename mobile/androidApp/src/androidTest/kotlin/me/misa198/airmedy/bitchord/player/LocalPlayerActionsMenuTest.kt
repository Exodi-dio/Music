package me.misa198.airmedy.bitchord.player

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.components.AnchoredPopupMenuHost
import me.misa198.airmedy.ui.theme.AirmedyTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LocalPlayerActionsMenuTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun localActionsUseTuneWordingAndConfirmDeletion() {
        var deleted = false
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            AirmedyTheme(ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    LocalPlayerActionsMenu(
                        song = Song(
                            videoId = "local-1",
                            title = "Local song",
                            artist = "Local artist",
                            thumbnailUrl = null,
                            albumId = "album-1",
                            localUri = "content://local/1",
                        ),
                        anchorBoundsInWindow = Rect(300f, 100f, 348f, 148f),
                        favorite = false,
                        onDismiss = {},
                        onToggleFavorite = {},
                        onAddToPlaylist = {},
                        onFindLyrics = {},
                        onOpenAlbum = {},
                        onOpenArtist = {},
                        onLyricsOffset = {},
                        onDeleteTrack = { deleted = true },
                    )
                }
            }
        }

        compose.onNodeWithText(context.getString(R.string.track_context_find_lyrics)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.track_context_track_info)).assertDoesNotExist()
        compose.onNodeWithText("Saved to Downloads").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.track_context_delete_track)).performClick()
        compose.onNodeWithText(context.getString(R.string.player_delete_track_confirm_title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.track_context_delete_track)).performClick()
        assertTrue(deleted)
    }
}
