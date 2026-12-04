package me.misa198.airmedy.bitchord.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.downloads.DownloadState
import me.misa198.airmedy.bitchord.downloads.Downloads
import me.misa198.airmedy.bitchord.icons.SfIcons
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.UserPlaylist

/**
 * The album or playlist a long-press is acting on. Every surface describes a
 * release with a different model; this is the small common description the
 * collection-level menu needs.
 */
data class BrowseTarget(
    val browseId: String?,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val type: BrowseType = BrowseType.OTHER,
    /** Tracks already in hand; empty for a card whose page was never opened. */
    val songs: List<Song> = emptyList(),
    /** Set only for a playlist the listener can edit. */
    val playlist: UserPlaylist? = null,
    /** False on the page itself, where Play, Shuffle and Open already exist. */
    val fromCard: Boolean = true,
    val downloadId: String? = null,
)

/**
 * Long-press menu for an album or playlist — the collection-level counterpart
 * to [SongActionsMenu]. Every action is optional; the caller supplies only the
 * operations Music can really perform for the target.
 */
@Composable
fun BrowseActionsMenu(
    target: BrowseTarget,
    onPlayNext: (() -> Unit)?,
    onAddToQueue: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPlay: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null,
    onAddToPlaylists: (() -> Unit)? = null,
    onOpen: (() -> Unit)? = null,
    onDownloadAll: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    isPinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    onRename: ((String) -> Unit)? = null,
    onReorder: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onDeleteDownload: (() -> Unit)? = null,
    onRenameInSheet: (() -> Unit)? = null,
    startRenaming: Boolean = false,
) {
    var renaming by remember { mutableStateOf(startRenaming) }
    var confirmingDelete by remember { mutableStateOf(false) }
    var confirmingDeleteDownload by remember { mutableStateOf(false) }

    val playlist = target.playlist
    if (renaming && playlist != null && onRename != null) {
        RenamePlaylistForm(
            playlist = playlist,
            onBack = { renaming = false },
            onRename = onRename,
            modifier = modifier,
        )
        return
    }

    CompositionLocalProvider(LocalActionRowStyle provides ActionRowStyle.Menu) {
        Column(
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            if (!target.fromCard) {
                onAddToPlaylists?.let {
                    ActionRow(
                        icon = SfIcons.AddToPlaylist,
                        label = stringResource(R.string.bitchord_android_add_to_playlist),
                        onClick = it,
                    )
                }
            }
            onPlay?.let { ActionRow(SfIcons.Play, stringResource(R.string.bitchord_android_play), onClick = it) }
            onShuffle?.let { ActionRow(SfIcons.Shuffle, stringResource(R.string.bitchord_android_shuffle), onClick = it) }
            if (target.fromCard) {
                onAddToPlaylists?.let {
                    ActionRow(
                        icon = SfIcons.AddToPlaylist,
                        label = stringResource(R.string.bitchord_android_add_to_playlist),
                        onClick = it,
                    )
                }
            }
            onPlayNext?.let {
                ActionRow(
                    SfIcons.PlayNext,
                    stringResource(R.string.bitchord_android_play_next),
                    onClick = it,
                )
            }
            onAddToQueue?.let {
                ActionRow(
                    SfIcons.PlayLast,
                    stringResource(R.string.bitchord_android_add_to_queue),
                    onClick = it,
                )
            }
            onDownloadAll?.let { download ->
                val active by Downloads.active.collectAsStateWithLifecycle()
                val requested by Downloads.requested.collectAsStateWithLifecycle()
                val saved by Downloads.saved.collectAsStateWithLifecycle()
                val waiting = target.browseId?.let { requested[it] }.orEmpty().any { id ->
                    when (active[id]) {
                        is DownloadState.Queued, is DownloadState.Running -> true
                        else -> false
                    }
                }
                val ids = remember(target.songs) { target.songs.mapTo(HashSet()) { it.videoId } }
                val downloaded = !waiting && ids.isNotEmpty() && ids.all { it in saved }
                ActionRow(
                    icon = when {
                        waiting -> SfIcons.Clock
                        downloaded -> SfIcons.Downloaded
                        else -> SfIcons.Download
                    },
                    label = stringResource(R.string.bitchord_android_download_all),
                    value = when {
                        waiting -> stringResource(R.string.bitchord_android_downloading)
                        downloaded -> stringResource(R.string.bitchord_android_downloaded)
                        else -> null
                    },
                    onClick = download,
                )
            }
            onOpen?.let {
                ActionRow(
                    SfIcons.Open,
                    target.type.localizedOpenLabel(),
                    onClick = it,
                )
            }
            onShare?.let {
                ActionRow(SfIcons.Share, stringResource(R.string.bitchord_android_share), onClick = it)
            }
            onTogglePin?.let {
                ActionRow(
                    SfIcons.Pin,
                    stringResource(if (isPinned) R.string.bitchord_android_unpin else R.string.bitchord_android_pin),
                    onClick = it,
                )
            }
            if (onRename != null) {
                ActionRow(SfIcons.Pencil, stringResource(R.string.bitchord_android_rename)) {
                    if (onRenameInSheet != null) onRenameInSheet() else renaming = true
                }
            }
            onReorder?.let {
                ActionRow(SfIcons.Reorder, stringResource(R.string.bitchord_android_reorder_songs), onClick = it)
            }
            if (onDelete != null) {
                if (confirmingDelete) {
                    ActionRow(
                        icon = SfIcons.Trash,
                        label = stringResource(R.string.bitchord_android_delete_playlist_confirmation, target.title),
                        tint = MaterialTheme.colorScheme.error,
                        onClick = onDelete,
                    )
                } else {
                    ActionRow(SfIcons.Trash, stringResource(R.string.bitchord_android_delete_playlist)) {
                        confirmingDelete = true
                    }
                }
            }
            if (onDeleteDownload != null) {
                if (confirmingDeleteDownload) {
                    ActionRow(
                        icon = SfIcons.Trash,
                        label = stringResource(R.string.bitchord_android_delete_download_confirmation, target.title),
                        tint = MaterialTheme.colorScheme.error,
                        onClick = onDeleteDownload,
                    )
                } else {
                    ActionRow(SfIcons.Trash, stringResource(R.string.bitchord_android_delete_download)) {
                        confirmingDeleteDownload = true
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseType.localizedOpenLabel(): String = when (this) {
    BrowseType.ALBUM -> stringResource(R.string.bitchord_android_open_album)
    BrowseType.ARTIST -> stringResource(R.string.bitchord_android_open_artist)
    BrowseType.PLAYLIST -> stringResource(R.string.bitchord_android_open_playlist)
    BrowseType.OTHER -> stringResource(R.string.bitchord_android_open)
}
