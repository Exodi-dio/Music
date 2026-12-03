package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.model.QueueEntryIdentity

/** Valid, distinct native remove commands for the selected queue entries. */
internal fun queueTrackIdsForRemoval(
    activeTrackIds: List<String>,
    entries: List<QueueEntryIdentity>,
): List<String> = entries.map { it.mediaId }.distinct().filter { it in activeTrackIds }

internal fun addSongToQueue(
    trackId: String,
    playNext: Boolean,
    onPlayNext: (String) -> Unit,
    onAppend: (String) -> Unit,
) {
    if (playNext) onPlayNext(trackId) else onAppend(trackId)
}
