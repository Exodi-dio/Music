package me.misa198.airmedy.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import me.misa198.airmedy.ui.theme.AirmedyColors
import me.misa198.airmedy.ui.theme.LocalAirmedyColors
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveBackgroundStyle
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.theme.AirmedyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppearanceContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun selectingOledAppliesBlackBackgroundAndDarkForeground() {
        var mode by mutableStateOf(ThemeMode.Dark)
        lateinit var colors: AirmedyColors
        var materialBackground = Color.Unspecified
        composeTestRule.setContent {
            AirmedyTheme(themeMode = mode) {
                colors = LocalAirmedyColors.current
                materialBackground = MaterialTheme.colorScheme.background
                AppearanceContent(
                    themeMode = mode,
                    onThemeModeSelected = { mode = it },
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeTestRule.onNodeWithText(context.getString(R.string.theme_dark)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.theme_oled)).assertIsDisplayed().performClick()
        composeTestRule.runOnIdle {
            assertEquals(ThemeMode.Oled, mode)
            assertEquals(Color.Black, colors.background)
            assertEquals(Color.Black, colors.playerBackdrop)
            assertEquals(Color.Black, materialBackground)
            assertEquals(Color.White, colors.textMain)
        }
        composeTestRule.onNodeWithText(context.getString(R.string.theme_oled)).assertIsDisplayed()
    }

    @Test
    fun playerAppearanceTogglesCoverAndLyricsPreview() {
        var fullScreen = true
        var lyricsHidden = false
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerState = PlayerAppearanceState(
                        fullScreenCoverArt = fullScreen,
                        lyricsPreviewHidden = lyricsHidden,
                    ),
                    playerCallbacks = PlayerAppearanceCallbacks(
                        onFullScreenCoverArtChanged = { fullScreen = it },
                        onHideLyricsPreviewChanged = { lyricsHidden = it },
                    ),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_full_screen_cover_art)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.appearance_hide_lyrics_preview)).performClick()

        assertEquals(false, fullScreen)
        assertTrue(lyricsHidden)
    }

    @Test
    fun detailCoverCanBeToggledIndependentlyOfAdaptivePlayer() {
        var enabled = false
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerState = PlayerAppearanceState(
                        playerTheme = PlayerTheme.ADAPTIVE,
                        fullScreenDetailCover = enabled,
                    ),
                    playerCallbacks = PlayerAppearanceCallbacks(
                        onFullScreenDetailCoverChanged = { enabled = it },
                    ),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_full_screen_detail_cover)).performClick()

        assertTrue(enabled)
    }

    @Test
    fun adaptivePlayerStyleIsAvailableInFullScreenPlayerSettings() {
        var selected: PlayerTheme? = null
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerCallbacks = PlayerAppearanceCallbacks(onPlayerThemeSelected = { selected = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.appearance_player_background)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_player_theme_adaptive)).performClick()

        assertEquals(PlayerTheme.ADAPTIVE, selected)
    }

    @Test
    fun adaptiveLyricsFontCanBeSelectedInAppearance() {
        var selected: AdaptiveLyricsFont? = null
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                    playerCallbacks = PlayerAppearanceCallbacks(onAdaptiveLyricsFontSelected = { selected = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_lyrics_font)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_lyrics_font_pixel)).performClick()

        assertEquals(AdaptiveLyricsFont.PIXEL, selected)
    }

    @Test
    fun adaptiveStyleKeepsPlayerControlsEnabled() {
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_full_screen_cover_art)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_reduce_animation)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_reduce_dynamic_blur)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_blur_unfocused_lyrics)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.appearance_hide_lyrics_preview)).assertIsNotEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_show_total_duration)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_hide_volume_bar)).assertIsNotEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_style)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_detailed_audio_format)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_sharp_artwork)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_show_queue_history)).assertIsEnabled()
    }

    @Test
    fun adaptiveBackgroundStyleCanBeSelectedInAppearance() {
        var selected: AdaptiveBackgroundStyle? = null
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                    playerCallbacks = PlayerAppearanceCallbacks(onAdaptiveBackgroundStyleSelected = { selected = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_style)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_linear)).performClick()

        assertEquals(AdaptiveBackgroundStyle.LINEAR, selected)
    }

    @Test
    fun navigationDockOnlyOffersTheInsightsVisibilitySwitch() {
        var visible = true
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = {},
                    reduceTransparency = false,
                    onReduceTransparencyChanged = {},
                    showInsights = visible,
                    onShowInsightsChanged = { visible = it },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.appearance_navigation_dock)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.appearance_show_insights)).performClick()

        assertEquals(false, visible)
    }

    @Test
    fun appearanceContentDisplaysThemeAndReduceTransparencyItems() {
        var selectedThemeMode: ThemeMode? = null
        var reduceTransparencyState = false

        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AppearanceContent(
                    themeMode = ThemeMode.Dark,
                    onThemeModeSelected = { selectedThemeMode = it },
                    reduceTransparency = reduceTransparencyState,
                    onReduceTransparencyChanged = { reduceTransparencyState = it },
                )
            }
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.appearance_theme_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.appearance_reduce_transparency)).assertIsDisplayed().performClick()

        assertTrue(reduceTransparencyState)
    }
}
