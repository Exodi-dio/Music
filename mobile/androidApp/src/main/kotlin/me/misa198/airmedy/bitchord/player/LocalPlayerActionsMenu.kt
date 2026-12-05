package me.misa198.airmedy.bitchord.player

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.playback.SleepTimer
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.ui.components.AirmedyDialog
import me.misa198.airmedy.ui.components.AirmedyPillButtonVariant
import me.misa198.airmedy.ui.components.ContextActionMenu
import me.misa198.airmedy.ui.components.ContextActionMenuEntry
import me.misa198.airmedy.ui.components.MaterialSymbols
import me.misa198.airmedy.ui.components.WindowAnchoredPopupMenu
import me.misa198.airmedy.ui.components.trackContextFavoriteSymbol

private enum class PlayerMenuPage { Root, SleepTimer }

/** The player's local actions in Tune's shared anchored-menu presentation. */
@Composable
internal fun LocalPlayerActionsMenu(
    song: Song?,
    anchorBoundsInWindow: Rect?,
    favorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onFindLyrics: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenArtist: () -> Unit,
    onLyricsOffset: () -> Unit,
    onDeleteTrack: (() -> Unit)?,
) {
    var page by remember(song?.videoId) { mutableStateOf(PlayerMenuPage.Root) }
    var customTimerOpen by remember(song?.videoId) { mutableStateOf(false) }
    var deleteConfirmationOpen by remember(song?.videoId) { mutableStateOf(false) }
    val afterTrack by SleepTimer.afterTrack.collectAsStateWithLifecycle()
    val chosenMinutes by SleepTimer.minutes.collectAsStateWithLifecycle()
    val deadline by SleepTimer.deadline.collectAsStateWithLifecycle()
    val fadeOut by AppSettings.sleepTimerFadeOut.collectAsStateWithLifecycle()

    WindowAnchoredPopupMenu(
        expanded = song != null && !customTimerOpen && !deleteConfirmationOpen,
        anchorBoundsInWindow = anchorBoundsInWindow,
        onDismissRequest = onDismiss,
        width = 252.dp,
    ) {
        if (song == null) return@WindowAnchoredPopupMenu
        val close = onDismiss
        val entries = when (page) {
            PlayerMenuPage.Root -> buildList {
                add(
                    ContextActionMenuEntry.Action(
                        label = stringResource(if (favorite) R.string.track_context_remove_from_favorites else R.string.track_context_add_to_favorites),
                        symbol = trackContextFavoriteSymbol(favorite),
                    ) {
                        onToggleFavorite()
                        close()
                    },
                )
                add(ContextActionMenuEntry.Action(stringResource(R.string.track_context_add_to_playlist), MaterialSymbols.PlaylistAdd) {
                    onAddToPlaylist()
                    close()
                })
                add(ContextActionMenuEntry.Action(stringResource(R.string.track_context_find_lyrics), MaterialSymbols.Search) {
                    onFindLyrics()
                    close()
                })
                add(ContextActionMenuEntry.Divider)
                if (song.albumId != null) {
                    add(ContextActionMenuEntry.Action(stringResource(R.string.track_context_go_to_album), MaterialSymbols.Album) {
                        onOpenAlbum()
                        close()
                    })
                }
                if (song.artistId != null || song.artist.isNotBlank()) {
                    add(ContextActionMenuEntry.Action(stringResource(R.string.player_go_to_artist), MaterialSymbols.Person) {
                        onOpenArtist()
                        close()
                    })
                }
                add(ContextActionMenuEntry.Divider)
                add(ContextActionMenuEntry.Action(stringResource(R.string.bitchord_android_sleep_timer), MaterialSymbols.Schedule) {
                    page = PlayerMenuPage.SleepTimer
                })
                add(ContextActionMenuEntry.Action(stringResource(R.string.bitchord_android_lyrics_offset), MaterialSymbols.Tune) {
                    onLyricsOffset()
                    close()
                })
                if (onDeleteTrack != null) {
                    add(ContextActionMenuEntry.Divider)
                    add(
                        ContextActionMenuEntry.Action(
                            label = stringResource(R.string.track_context_delete_track),
                            symbol = MaterialSymbols.Delete,
                            destructive = true,
                        ) {
                            deleteConfirmationOpen = true
                        },
                    )
                }
            }
            PlayerMenuPage.SleepTimer -> buildList {
                add(ContextActionMenuEntry.Action(stringResource(R.string.bitchord_android_back), MaterialSymbols.ChevronLeft) {
                    page = PlayerMenuPage.Root
                })
                add(ContextActionMenuEntry.Divider)
                add(
                    ContextActionMenuEntry.Action(
                        label = stringResource(R.string.bitchord_android_after_this_song),
                        symbol = MaterialSymbols.MusicNote,
                        selected = afterTrack,
                    ) {
                        SleepTimer.startAfterTrack()
                        close()
                    },
                )
                SleepTimer.PRESETS.forEach { minutes ->
                    add(
                        ContextActionMenuEntry.Action(
                            label = pluralStringResource(R.plurals.bitchord_android_minute_count, minutes, minutes),
                            symbol = MaterialSymbols.Schedule,
                            selected = !afterTrack && chosenMinutes == minutes,
                        ) {
                            SleepTimer.start(minutes)
                            close()
                        },
                    )
                }
                add(ContextActionMenuEntry.Action(stringResource(R.string.bitchord_android_sleep_timer_custom), MaterialSymbols.Tune) {
                    customTimerOpen = true
                })
                add(ContextActionMenuEntry.Divider)
                add(
                    ContextActionMenuEntry.Action(
                        label = stringResource(R.string.bitchord_android_sleep_timer_fade_out),
                        symbol = MaterialSymbols.VolumeDown,
                        selected = fadeOut,
                    ) {
                        AppSettings.setSleepTimerFadeOut(!fadeOut)
                    },
                )
                if (afterTrack || deadline != null) {
                    add(ContextActionMenuEntry.Action(stringResource(R.string.bitchord_android_turn_off_timer), MaterialSymbols.Close) {
                        SleepTimer.cancel()
                        close()
                    })
                }
            }
        }
        ContextActionMenu(entries)
    }

    if (customTimerOpen) {
        var minutes by remember { mutableIntStateOf((chosenMinutes ?: 30).coerceIn(SleepTimer.STEP_MINUTES, SleepTimer.MAX_MINUTES)) }
        AirmedyDialog(
            title = stringResource(R.string.bitchord_android_sleep_timer_custom),
            description = sleepTimerDuration(minutes),
            dismissLabel = stringResource(R.string.cancel),
            onDismiss = {
                customTimerOpen = false
                onDismiss()
            },
            confirmLabel = stringResource(R.string.bitchord_android_start_sleep_timer),
            onConfirm = {
                SleepTimer.start(minutes)
                customTimerOpen = false
                onDismiss()
            },
            content = {
                Slider(
                    value = SleepTimer.fractionOf(minutes),
                    onValueChange = { minutes = SleepTimer.minutesAt(it) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )
    }

    if (deleteConfirmationOpen && song != null && onDeleteTrack != null) {
        AirmedyDialog(
            title = stringResource(R.string.player_delete_track_confirm_title),
            description = stringResource(R.string.player_delete_track_confirm_message, song.title),
            dismissLabel = stringResource(R.string.cancel),
            onDismiss = {
                deleteConfirmationOpen = false
                onDismiss()
            },
            confirmLabel = stringResource(R.string.track_context_delete_track),
            onConfirm = {
                deleteConfirmationOpen = false
                onDeleteTrack?.invoke()
                onDismiss()
            },
            confirmVariant = AirmedyPillButtonVariant.Destructive,
        )
    }
}

@Composable
private fun sleepTimerDuration(minutes: Int): String = if (minutes >= 60) {
    stringResource(R.string.bitchord_android_hours_minutes_short, minutes / 60, minutes % 60)
} else {
    pluralStringResource(R.plurals.bitchord_android_minute_count, minutes, minutes)
}
