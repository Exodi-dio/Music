package me.misa198.airmedy.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.misa198.airmedy.R
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.MaterialSymbols

internal val SettingsSectionSpacing = 20.dp

@Composable
internal fun SettingsContent(
    onNowPlayingSelected: () -> Unit,
    onLyricsSelected: () -> Unit,
    onQueueSelected: () -> Unit,
    onAudioSelected: () -> Unit,
    onAppearanceSelected: () -> Unit,
    onLibrarySelected: () -> Unit,
    onIntegrationSelected: () -> Unit,
    onAboutSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ActionList(
            items = listOf(
                ActionListItem(
                    R.string.settings_now_playing,
                    leadingSymbol = MaterialSymbols.PlayCircle,
                    onClick = onNowPlayingSelected,
                ),
                ActionListItem(
                    R.string.lyrics_title,
                    leadingSymbol = MaterialSymbols.Mic,
                    onClick = onLyricsSelected,
                ),
                ActionListItem(
                    R.string.settings_queue,
                    leadingSymbol = MaterialSymbols.QueueMusic,
                    onClick = onQueueSelected,
                ),
                ActionListItem(
                    R.string.settings_audio,
                    leadingSymbol = MaterialSymbols.GraphicEq,
                    onClick = onAudioSelected,
                ),
                ActionListItem(
                    R.string.settings_appearance,
                    leadingSymbol = MaterialSymbols.Palette,
                    onClick = onAppearanceSelected,
                ),
                ActionListItem(
                    R.string.settings_sync,
                    leadingSymbol = MaterialSymbols.Library,
                    onClick = onLibrarySelected,
                ),
                ActionListItem(
                    R.string.settings_integration,
                    leadingSymbol = MaterialSymbols.Power,
                    onClick = onIntegrationSelected,
                ),
                ActionListItem(
                    R.string.settings_about,
                    leadingSymbol = MaterialSymbols.Info,
                    onClick = onAboutSelected,
                ),
            ),
            containerStyle = ActionListContainerStyle.Card,
        )
    }
}
