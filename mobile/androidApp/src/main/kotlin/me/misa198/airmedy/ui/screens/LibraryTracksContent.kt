package me.misa198.airmedy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.R
import me.misa198.airmedy.player.PlaybackQueueSnapshot
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.components.HeroCard
import me.misa198.airmedy.ui.components.LibraryPlaybackActions
import me.misa198.airmedy.ui.components.LibraryTextFilter
import me.misa198.airmedy.ui.components.LibraryVirtualList
import me.misa198.airmedy.ui.components.MaterialSymbol
import me.misa198.airmedy.ui.components.MaterialSymbols
import me.misa198.airmedy.ui.components.TrackContextArtist
import me.misa198.airmedy.ui.components.TrackContextBottomSheetRequest
import me.misa198.airmedy.ui.components.TrackContextMenu
import me.misa198.airmedy.ui.components.TrackContextMenuActions
import me.misa198.airmedy.ui.components.TrackRow
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

@Composable
internal fun LibraryTracksContent(
    uiState: LibraryTracksUiState,
    onSortOptionSelected: (TrackSortOption) -> Unit,
    onToggleSortOrder: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = remember(uiState.sortOption, uiState.sortOrder) { LazyListState() },
    contentPadding: PaddingValues = PaddingValues(),
    onTrackClick: ((LibraryTrack) -> Unit)? = null,
    onTrackMoreClick: ((LibraryTrack) -> Unit)? = null,
    playbackQueue: PlaybackQueueSnapshot = PlaybackQueueSnapshot(),
    onTrackPlayNext: (LibraryTrack) -> Unit = {},
    onTrackAddToQueue: (LibraryTrack) -> Unit = {},
    onTrackFavoriteToggle: (LibraryTrack, Boolean) -> Unit = { _, _ -> },
    onTrackAlbumClick: (LibraryTrack) -> Unit = {},
    onTrackArtistClick: (TrackContextArtist) -> Unit = {},
    hazeState: HazeState? = null,
    onPlayAll: (Boolean) -> Unit = {},
    onFilterQueryChange: (String) -> Unit = {},
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit = {},
    onDeleteTrack: (LibraryTrack) -> Unit = {},
    onDeleteTracks: (Set<String>) -> Unit = {},
) {
    var contextTrack by remember { mutableStateOf<LibraryTrack?>(null) }
    var selectedTrackIds by remember { mutableStateOf(setOf<String>()) }
    val selectionMode = selectedTrackIds.isNotEmpty()
    val colors = LocalAirmedyColors.current
    val listPadding = remember(contentPadding) {
        PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding(),
            start = 0.dp,
            end = 0.dp,
        )
    }
    LibraryVirtualList(
        items = uiState.tracks,
        isLoaded = uiState.isLoaded,
        key = { track -> track.id.ifBlank { "${track.title}_${track.artists}" } },
        contentType = "track_row",
        listState = listState,
        contentPadding = listPadding,
        modifier = modifier,
        dividerTestTag = "track-row-divider",
        filterKey = "tracks",
        filterActive = uiState.filterQuery.isNotBlank(),
        filterContent = {
            LibraryTextFilter(
                value = uiState.filterQuery,
                onValueChange = onFilterQueryChange,
                placeholder = stringResource(R.string.filter_placeholder_search),
            )
        },
        leadingContent = {
            if (selectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { selectedTrackIds = emptySet() }) {
                        MaterialSymbol(
                            symbol = MaterialSymbols.Close,
                            contentDescription = stringResource(R.string.selection_clear),
                            tint = colors.textMain,
                        )
                    }
                    Text(
                        text = stringResource(R.string.tracks_selection_count, selectedTrackIds.size),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textMain,
                    )
                    IconButton(
                        onClick = {
                            onDeleteTracks(selectedTrackIds)
                            selectedTrackIds = emptySet()
                        },
                    ) {
                        MaterialSymbol(
                            symbol = MaterialSymbols.Delete,
                            contentDescription = stringResource(R.string.tracks_delete_selected),
                            tint = colors.textMain,
                        )
                    }
                }
            } else {
                LibraryPlaybackActions(
                    playLabel = stringResource(R.string.player_play),
                    shuffleLabel = stringResource(R.string.player_shuffle),
                    onPlay = { onPlayAll(false) },
                    onShuffle = { onPlayAll(true) },
                    hazeState = hazeState,
                )
            }
        },
        alphabeticalIndexKey = when (uiState.sortOption) {
            TrackSortOption.Name -> { track -> track.sortTitle.ifBlank { track.title } }
            TrackSortOption.Artist -> { track -> track.sortArtists.ifBlank { track.artists } }
            else -> null
        },
        emptyContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HeroCard(
                    title = stringResource(if (uiState.filterQuery.isBlank()) R.string.tracks_empty_title else R.string.tracks_no_match_title),
                    description = stringResource(if (uiState.filterQuery.isBlank()) R.string.tracks_empty_description else R.string.filter_no_match_description),
                    symbol = MaterialSymbols.MusicNote,
                )
            }
        },
    ) { track ->
        val onItemMoreClick = remember(onTrackMoreClick, track) {
            { onTrackMoreClick?.invoke(track); contextTrack = track }
        }
        TrackContextMenu(
            track = track,
            expanded = contextTrack?.id == track.id,
            onDismiss = { if (contextTrack?.id == track.id) contextTrack = null },
            actions = TrackContextMenuActions(deleteTrack = true),
            playbackQueue = playbackQueue,
            onPlayNext = onTrackPlayNext,
            onAddToQueue = onTrackAddToQueue,
            onFavoriteChange = onTrackFavoriteToggle,
            onGoToAlbum = onTrackAlbumClick,
            onGoToArtist = onTrackArtistClick,
            onBottomSheetRequested = onTrackContextBottomSheet,
            onDeleteTrack = onDeleteTrack,
        ) {
            TrackRow(
                title = track.title,
                artist = track.artists,
                artworkPath = track.artworkPath,
                onClick = {
                    if (selectionMode) {
                        selectedTrackIds = selectedTrackIds.toMutableSet().apply {
                            if (!add(track.id)) remove(track.id)
                        }
                    } else {
                        onTrackClick?.invoke(track)
                    }
                },
                onMoreClick = onItemMoreClick,
                onLongClick = {
                    selectedTrackIds = selectedTrackIds + track.id
                },
                trailingContent = if (selectionMode) {
                    {
                        val selected = track.id in selectedTrackIds
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (selected) colors.primary else Color.Transparent)
                                .border(1.dp, if (selected) colors.primary else colors.textMuted, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                MaterialSymbol(
                                    symbol = MaterialSymbols.Check,
                                    contentDescription = null,
                                    size = 16.dp,
                                    tint = colors.onPrimary,
                                )
                            }
                        }
                    }
                } else {
                    null
                },
            )
        }
    }
}
