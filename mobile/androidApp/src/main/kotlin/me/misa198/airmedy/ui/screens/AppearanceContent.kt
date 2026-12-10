package me.misa198.airmedy.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveBackgroundStyle
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListDivider
import me.misa198.airmedy.ui.components.ActionListDividerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.Card
import me.misa198.airmedy.ui.components.LabeledCard
import me.misa198.airmedy.ui.components.Selection
import me.misa198.airmedy.ui.components.SelectionOption

internal data class PlayerAppearanceState(
    val fullScreenCoverArtAvailable: Boolean = true,
    val fullScreenCoverArt: Boolean = true,
    val fullScreenDetailCover: Boolean = false,
    val lyricsPreviewHidden: Boolean = false,
    val syncedLyricsEnabled: Boolean = true,
    val showTotalDuration: Boolean = false,
    val playerTheme: PlayerTheme = PlayerTheme.DEFAULT,
    val adaptiveLyricsFont: AdaptiveLyricsFont = AdaptiveLyricsFont.DEFAULT,
    val adaptiveBackgroundStyle: AdaptiveBackgroundStyle = AdaptiveBackgroundStyle.MESH,
    val adaptiveBackgroundMotion: Boolean = true,
    val adaptiveDetailedAudioFormat: Boolean = true,
    val adaptiveSharpArtwork: Boolean = false,
    val showQueueHistory: Boolean = false,
    val animatedCoverArt: Boolean = true,
    val animatedCoverOverCellular: Boolean = false,
    val blurUnfocusedLyrics: Boolean = true,
    val hideVolumeBar: Boolean = false,
    val hideStatusBarInPlayer: Boolean = false,
    val hideSongStatus: Boolean = false,
    val reduceAnimation: Boolean = false,
    val reduceDynamicBlur: Boolean = false,
    val disableBlendEffects: Boolean = false,
    val swipeToPlayNext: Boolean = false,
    val stopOnTaskRemoved: Boolean = true,
    val sleepTimerFadeOut: Boolean = true,
)

internal data class PlayerAppearanceCallbacks(
    val onFullScreenCoverArtChanged: (Boolean) -> Unit = {},
    val onFullScreenDetailCoverChanged: (Boolean) -> Unit = {},
    val onHideLyricsPreviewChanged: (Boolean) -> Unit = {},
    val onShowTotalDurationChanged: (Boolean) -> Unit = {},
    val onPlayerThemeSelected: (PlayerTheme) -> Unit = {},
    val onAdaptiveLyricsFontSelected: (AdaptiveLyricsFont) -> Unit = {},
    val onAdaptiveBackgroundStyleSelected: (AdaptiveBackgroundStyle) -> Unit = {},
    val onAdaptiveBackgroundMotionChanged: (Boolean) -> Unit = {},
    val onAdaptiveDetailedAudioFormatChanged: (Boolean) -> Unit = {},
    val onAdaptiveSharpArtworkChanged: (Boolean) -> Unit = {},
    val onShowQueueHistoryChanged: (Boolean) -> Unit = {},
    val onAnimatedCoverArtChanged: (Boolean) -> Unit = {},
    val onAnimatedCoverOverCellularChanged: (Boolean) -> Unit = {},
    val onBlurUnfocusedLyricsChanged: (Boolean) -> Unit = {},
    val onHideVolumeBarChanged: (Boolean) -> Unit = {},
    val onHideStatusBarInPlayerChanged: (Boolean) -> Unit = {},
    val onHideSongStatusChanged: (Boolean) -> Unit = {},
    val onReduceAnimationChanged: (Boolean) -> Unit = {},
    val onReduceDynamicBlurChanged: (Boolean) -> Unit = {},
    val onDisableBlendEffectsChanged: (Boolean) -> Unit = {},
    val onSwipeToPlayNextChanged: (Boolean) -> Unit = {},
    val onStopOnTaskRemovedChanged: (Boolean) -> Unit = {},
    val onSleepTimerFadeOutChanged: (Boolean) -> Unit = {},
    val onSongTransitionSelected: () -> Unit = {},
    val onVolumeNormalizationSelected: () -> Unit = {},
    val onEqualizerSelected: () -> Unit = {},
)

@Composable
internal fun AppearanceContent(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    reduceTransparency: Boolean,
    onReduceTransparencyChanged: (Boolean) -> Unit,
    showInsights: Boolean = true,
    onShowInsightsChanged: (Boolean) -> Unit = {},
    playerState: PlayerAppearanceState = PlayerAppearanceState(),
    playerCallbacks: PlayerAppearanceCallbacks = PlayerAppearanceCallbacks(),
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing),
    ) {
        val adaptivePlayer = playerState.playerTheme == PlayerTheme.ADAPTIVE
        Card {
            Selection(
                labelRes = R.string.appearance_theme_title,
                options = ThemeMode.entries.map { mode ->
                    SelectionOption(value = mode, labelRes = mode.labelRes)
                },
                selectedValue = themeMode,
                onValueSelected = onThemeModeSelected,
                hazeState = hazeState,
            )
            ActionListDivider(style = ActionListDividerStyle.FullWidth)
            ActionList(
                items = buildList {
                    add(switchItem(R.string.appearance_reduce_transparency, reduceTransparency, onReduceTransparencyChanged))
                    if (playerState.fullScreenCoverArtAvailable) {
                        add(
                            switchItem(
                                R.string.bitchord_android_full_screen_cover_art,
                                playerState.fullScreenCoverArt,
                                playerCallbacks.onFullScreenCoverArtChanged,
                            ),
                        )
                    }
                    add(
                        switchItem(
                            R.string.bitchord_android_full_screen_detail_cover,
                            playerState.fullScreenDetailCover,
                            playerCallbacks.onFullScreenDetailCoverChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.appearance_hide_lyrics_preview,
                            playerState.lyricsPreviewHidden,
                            playerCallbacks.onHideLyricsPreviewChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_reduce_animation,
                            playerState.reduceAnimation,
                            playerCallbacks.onReduceAnimationChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_reduce_dynamic_blur,
                            playerState.reduceDynamicBlur,
                            playerCallbacks.onReduceDynamicBlurChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_disable_blend_effects,
                            playerState.disableBlendEffects,
                            playerCallbacks.onDisableBlendEffectsChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
        LabeledCard(label = stringResource(R.string.appearance_navigation_dock)) {
            ActionList(
                items = listOf(
                    switchItem(
                        R.string.appearance_show_insights,
                        showInsights,
                        onShowInsightsChanged,
                    ),
                ),
                containerStyle = ActionListContainerStyle.Plain,
            )
        }
        LabeledCard(label = stringResource(R.string.full_screen_player)) {
            Selection(
                labelRes = R.string.appearance_player_background,
                options = PlayerTheme.entries.map { playerTheme ->
                    SelectionOption(value = playerTheme, labelRes = playerTheme.labelRes)
                },
                selectedValue = playerState.playerTheme,
                onValueSelected = playerCallbacks.onPlayerThemeSelected,
                hazeState = hazeState,
            )
            if (adaptivePlayer) {
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                Selection(
                    labelRes = R.string.adaptive_lyrics_font,
                    options = AdaptiveLyricsFont.entries.map { font ->
                        SelectionOption(value = font, labelRes = font.labelRes)
                    },
                    selectedValue = playerState.adaptiveLyricsFont,
                    onValueSelected = playerCallbacks.onAdaptiveLyricsFontSelected,
                    hazeState = hazeState,
                )
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                Selection(
                    labelRes = R.string.adaptive_background_style,
                    options = AdaptiveBackgroundStyle.entries.map { style ->
                        SelectionOption(value = style, labelRes = style.labelRes)
                    },
                    selectedValue = playerState.adaptiveBackgroundStyle,
                    onValueSelected = playerCallbacks.onAdaptiveBackgroundStyleSelected,
                    hazeState = hazeState,
                )
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                ActionList(
                    items = buildList {
                        add(
                            switchItem(
                                R.string.adaptive_detailed_audio_format,
                                playerState.adaptiveDetailedAudioFormat,
                                playerCallbacks.onAdaptiveDetailedAudioFormatChanged,
                            ),
                        )
                        add(
                            switchItem(
                                R.string.adaptive_sharp_artwork,
                                playerState.adaptiveSharpArtwork,
                                playerCallbacks.onAdaptiveSharpArtworkChanged,
                            ),
                        )
                        if (playerState.adaptiveBackgroundStyle == AdaptiveBackgroundStyle.MESH) {
                            add(
                                switchItem(
                                    R.string.adaptive_background_motion,
                                    playerState.adaptiveBackgroundMotion,
                                    playerCallbacks.onAdaptiveBackgroundMotionChanged,
                                ),
                            )
                        }
                        add(
                            switchItem(
                                R.string.adaptive_show_queue_history,
                                playerState.showQueueHistory,
                                playerCallbacks.onShowQueueHistoryChanged,
                            ),
                        )
                    },
                    containerStyle = ActionListContainerStyle.Plain,
                    dividerStyle = ActionListDividerStyle.FullWidth,
                )
            }
            ActionListDivider(style = ActionListDividerStyle.FullWidth)
            ActionList(
                items = buildList {
                    add(
                        switchItem(
                            R.string.bitchord_android_show_total_duration,
                            playerState.showTotalDuration,
                            playerCallbacks.onShowTotalDurationChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_animated_cover_art,
                            playerState.animatedCoverArt,
                            playerCallbacks.onAnimatedCoverArtChanged,
                        ),
                    )
                    if (playerState.animatedCoverArt) {
                        add(
                            switchItem(
                                R.string.bitchord_android_animated_cover_cellular,
                                playerState.animatedCoverOverCellular,
                                playerCallbacks.onAnimatedCoverOverCellularChanged,
                            ),
                        )
                    }
                    if (playerState.syncedLyricsEnabled) {
                        add(
                            switchItem(
                                R.string.bitchord_android_blur_unfocused_lyrics,
                                playerState.blurUnfocusedLyrics,
                                playerCallbacks.onBlurUnfocusedLyricsChanged,
                            ),
                        )
                    }
                    add(
                        switchItem(
                            R.string.bitchord_android_hide_volume_bar,
                            playerState.hideVolumeBar,
                            playerCallbacks.onHideVolumeBarChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_hide_status_bar_in_player,
                            playerState.hideStatusBarInPlayer,
                            playerCallbacks.onHideStatusBarInPlayerChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.appearance_hide_song_status,
                            playerState.hideSongStatus,
                            playerCallbacks.onHideSongStatusChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
        LabeledCard(label = stringResource(R.string.settings_playback)) {
            ActionList(
                items = listOf(
                    ActionListItem(
                        labelRes = R.string.song_transition_title,
                        onClick = playerCallbacks.onSongTransitionSelected,
                    ),
                    ActionListItem(
                        labelRes = R.string.playback_volume_normalization,
                        onClick = playerCallbacks.onVolumeNormalizationSelected,
                    ),
                    ActionListItem(
                        labelRes = R.string.equalizer_title,
                        onClick = playerCallbacks.onEqualizerSelected,
                    ),
                    switchItem(
                        R.string.bitchord_android_play_next_on_swipe,
                        playerState.swipeToPlayNext,
                        playerCallbacks.onSwipeToPlayNextChanged,
                    ),
                    switchItem(
                        R.string.bitchord_android_stop_music_on_close,
                        playerState.stopOnTaskRemoved,
                        playerCallbacks.onStopOnTaskRemovedChanged,
                    ),
                    switchItem(
                        R.string.appearance_sleep_timer_fade_out,
                        playerState.sleepTimerFadeOut,
                        playerCallbacks.onSleepTimerFadeOutChanged,
                    ),
                ),
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
    }
}

private fun switchItem(
    @StringRes labelRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) = ActionListItem(
    labelRes = labelRes,
    trailingContent = {
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    },
    onClick = if (enabled) {
        { onCheckedChange(!checked) }
    } else {
        null
    },
    enabled = enabled,
)

private val PlayerTheme.labelRes: Int
    @StringRes get() = when (this) {
        PlayerTheme.DEFAULT -> R.string.bitchord_android_player_theme_default
        PlayerTheme.LEGACY -> R.string.bitchord_android_player_theme_legacy
        PlayerTheme.SIMPLE -> R.string.bitchord_android_player_theme_simple
        PlayerTheme.ADAPTIVE -> R.string.bitchord_android_player_theme_adaptive
    }

private val AdaptiveBackgroundStyle.labelRes: Int
    @StringRes get() = when (this) {
        AdaptiveBackgroundStyle.MESH -> R.string.adaptive_background_mesh
        AdaptiveBackgroundStyle.LINEAR -> R.string.adaptive_background_linear
        AdaptiveBackgroundStyle.SOLID -> R.string.adaptive_background_solid
    }

private val AdaptiveLyricsFont.labelRes: Int
    @StringRes get() = when (this) {
        AdaptiveLyricsFont.DEFAULT -> R.string.adaptive_lyrics_font_default
        AdaptiveLyricsFont.SERIF -> R.string.adaptive_lyrics_font_serif
        AdaptiveLyricsFont.TYPEWRITER -> R.string.adaptive_lyrics_font_typewriter
        AdaptiveLyricsFont.BLACKLETTER -> R.string.adaptive_lyrics_font_blackletter
        AdaptiveLyricsFont.INSTRUMENT_SERIF -> R.string.adaptive_lyrics_font_instrument_serif
        AdaptiveLyricsFont.PLAYFAIR_DISPLAY -> R.string.adaptive_lyrics_font_playfair_display
        AdaptiveLyricsFont.DM_SERIF_DISPLAY -> R.string.adaptive_lyrics_font_dm_serif_display
        AdaptiveLyricsFont.CORMORANT_GARAMOND -> R.string.adaptive_lyrics_font_cormorant_garamond
        AdaptiveLyricsFont.SPACE_GROTESK -> R.string.adaptive_lyrics_font_space_grotesk
        AdaptiveLyricsFont.COMFORTAA -> R.string.adaptive_lyrics_font_comfortaa
        AdaptiveLyricsFont.CAVEAT -> R.string.adaptive_lyrics_font_caveat
        AdaptiveLyricsFont.DANCING_SCRIPT -> R.string.adaptive_lyrics_font_dancing_script
        AdaptiveLyricsFont.PIXEL -> R.string.adaptive_lyrics_font_pixel
    }
