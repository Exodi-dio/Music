package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song

internal fun addSongsToMusicPlaylist(
    playlistId: String,
    favoritesPlaylistId: String,
    songs: List<Song>,
    onMembershipChange: (String, List<String>, Boolean) -> Unit,
    onFavoriteToggle: (String, Boolean) -> Unit,
) {
    val trackIds = songs.map { it.videoId }.filter(String::isNotBlank).distinct()
    if (trackIds.isEmpty()) return
    if (playlistId == favoritesPlaylistId) {
        trackIds.forEach { onFavoriteToggle(it, true) }
    } else {
        onMembershipChange(playlistId, trackIds, true)
    }
}

internal fun createMusicPlaylist(
    rawTitle: String,
    songs: List<Song>,
    onCreate: (String) -> Unit,
    onCreateWithTracks: (String, List<String>) -> Unit,
) {
    val title = rawTitle.trim()
    if (title.isEmpty()) return
    val trackIds = songs.map { it.videoId }.filter(String::isNotBlank).distinct()
    if (trackIds.isEmpty()) onCreate(title) else onCreateWithTracks(title, trackIds)
}

internal data class MusicPlaylistMove(
    val trackId: String,
    val previousTrackId: String?,
    val nextTrackId: String?,
)

/**
 * Converts BitChord's save-the-whole-order editor into Music's real move
 * mutations. Anchors are calculated against the order produced by the previous
 * move, so replaying the returned mutations reaches exactly the saved order.
 */
internal fun musicPlaylistReorderMoves(
    originalTrackIds: List<String>,
    reorderedTrackIds: List<String>,
): List<MusicPlaylistMove> {
    if (originalTrackIds == reorderedTrackIds) return emptyList()
    if (originalTrackIds.size != reorderedTrackIds.size) return emptyList()
    if (originalTrackIds.any(String::isBlank) || reorderedTrackIds.any(String::isBlank)) return emptyList()
    if (originalTrackIds.distinct().size != originalTrackIds.size ||
        reorderedTrackIds.distinct().size != reorderedTrackIds.size ||
        originalTrackIds.toSet() != reorderedTrackIds.toSet()
    ) return emptyList()

    val current = originalTrackIds.toMutableList()
    val moves = mutableListOf<MusicPlaylistMove>()
    reorderedTrackIds.forEachIndexed { targetIndex, trackId ->
        val fromIndex = current.indexOf(trackId)
        if (fromIndex == targetIndex) return@forEachIndexed
        current.add(targetIndex, current.removeAt(fromIndex))
        moves += MusicPlaylistMove(
            trackId = trackId,
            previousTrackId = current.getOrNull(targetIndex - 1),
            nextTrackId = current.getOrNull(targetIndex + 1),
        )
    }
    return moves
}

internal fun reorderMusicPlaylist(
    original: List<Song>,
    reordered: List<Song>,
    onTrackMove: (trackId: String, previousTrackId: String?, nextTrackId: String?) -> Unit,
) {
    musicPlaylistReorderMoves(original.map { it.videoId }, reordered.map { it.videoId }).forEach { move ->
        onTrackMove(move.trackId, move.previousTrackId, move.nextTrackId)
    }
}
