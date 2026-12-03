package me.misa198.airmedy.bitchord.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.components.IosSwitch
import me.misa198.airmedy.bitchord.icons.SfIcons
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.lastfm.LastFmStatus
import kotlin.math.roundToInt

/** BitChord's account/scrobbling presentation bound to Music's encrypted Last.fm session. */
@Composable
fun AccountAndScrobblingScreen(
    status: LastFmStatus,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val lastfmEnabled by AppSettings.lastfmEnabled.collectAsStateWithLifecycle()
    val lastfmUsername by AppSettings.lastfmUsername.collectAsStateWithLifecycle()
    val lastfmSessionKey by AppSettings.lastfmSessionKey.collectAsStateWithLifecycle()
    val lastfmScrobbleEnabled by AppSettings.lastfmScrobbleEnabled.collectAsStateWithLifecycle()
    val lastfmNowPlayingEnabled by AppSettings.lastfmNowPlaying.collectAsStateWithLifecycle()
    val lastfmPrimaryArtistOnly by AppSettings.lastfmPrimaryArtistOnly.collectAsStateWithLifecycle()
    val scrobbleMinDuration by AppSettings.scrobbleMinDuration.collectAsStateWithLifecycle()
    val scrobbleDelayPercent by AppSettings.scrobbleDelayPercent.collectAsStateWithLifecycle()
    val scrobbleDelaySeconds by AppSettings.scrobbleDelaySeconds.collectAsStateWithLifecycle()
    val connected = status.connected && lastfmSessionKey.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        SettingsPageTitle(stringResource(R.string.bitchord_android_account_integrations))

        SettingsGroup(
            header = stringResource(R.string.bitchord_android_scrobbling),
            footer = stringResource(R.string.bitchord_android_lastfm_scrobbling_footer),
            topSpacing = 0.dp,
        ) {
            SettingsRow(
                icon = SfIcons.History,
                title = "Last.fm",
                subtitle = when {
                    status.working -> stringResource(R.string.lastfm_connecting)
                    connected -> stringResource(R.string.bitchord_android_signed_in_as, lastfmUsername)
                    !status.configured -> stringResource(R.string.lastfm_not_configured)
                    else -> stringResource(R.string.bitchord_android_tap_to_sign_in)
                },
                enabled = status.configured && !status.working,
                trailing = {
                    IosSwitch(
                        checked = connected && lastfmEnabled,
                        enabled = status.configured && !status.working,
                        onCheckedChange = { checked ->
                            if (!connected) onConnect() else AppSettings.setLastfmEnabled(checked)
                        },
                    )
                },
                onClick = {
                    if (connected) onDisconnect() else onConnect()
                },
            )
            if (connected && lastfmEnabled) {
                RowDivider()
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = stringResource(R.string.bitchord_android_scrobble_tracks),
                    subtitle = stringResource(R.string.bitchord_android_scrobble_tracks_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = lastfmScrobbleEnabled,
                            onCheckedChange = AppSettings::setLastfmScrobbleEnabled,
                        )
                    },
                    onClick = { AppSettings.setLastfmScrobbleEnabled(!lastfmScrobbleEnabled) },
                )
                RowDivider()
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = stringResource(R.string.bitchord_android_scrobble_primary_artist_only),
                    subtitle = stringResource(R.string.bitchord_android_scrobble_primary_artist_only_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = lastfmPrimaryArtistOnly,
                            onCheckedChange = AppSettings::setLastfmPrimaryArtistOnly,
                        )
                    },
                    onClick = { AppSettings.setLastfmPrimaryArtistOnly(!lastfmPrimaryArtistOnly) },
                )
                RowDivider()
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = stringResource(R.string.bitchord_android_now_playing),
                    subtitle = stringResource(R.string.bitchord_android_lastfm_now_playing_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = lastfmNowPlayingEnabled,
                            onCheckedChange = AppSettings::setLastfmNowPlaying,
                        )
                    },
                    onClick = { AppSettings.setLastfmNowPlaying(!lastfmNowPlayingEnabled) },
                )
            }
        }

        if (connected && lastfmEnabled) {
            SettingsGroup(header = stringResource(R.string.bitchord_android_scrobble_timing)) {
                SliderRow(
                    icon = SfIcons.Tune,
                    title = stringResource(R.string.bitchord_android_min_song_duration),
                    subtitle = stringResource(R.string.bitchord_android_min_song_duration_subtitle),
                    value = "${scrobbleMinDuration}s",
                    sliderValue = scrobbleMinDuration.toFloat(),
                    onSliderValue = { AppSettings.setScrobbleMinDuration(it.roundToInt()) },
                    valueRange = 15f..120f,
                    steps = 20,
                )
                RowDivider()
                SliderRow(
                    icon = SfIcons.Tune,
                    title = stringResource(R.string.bitchord_android_scrobble_delay),
                    subtitle = stringResource(R.string.bitchord_android_scrobble_delay_subtitle),
                    value = "${(scrobbleDelayPercent * 100).roundToInt()}%",
                    sliderValue = scrobbleDelayPercent,
                    onSliderValue = AppSettings::setScrobbleDelayPercent,
                    valueRange = 0.1f..1.0f,
                    steps = 8,
                )
                RowDivider()
                SliderRow(
                    icon = SfIcons.Tune,
                    title = stringResource(R.string.bitchord_android_max_delay),
                    subtitle = stringResource(R.string.bitchord_android_max_delay_subtitle),
                    value = "${scrobbleDelaySeconds}s",
                    sliderValue = scrobbleDelaySeconds.toFloat(),
                    onSliderValue = { AppSettings.setScrobbleDelaySeconds(it.roundToInt()) },
                    valueRange = 30f..300f,
                    steps = 26,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
