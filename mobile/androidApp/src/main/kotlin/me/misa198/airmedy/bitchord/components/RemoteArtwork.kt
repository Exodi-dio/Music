package me.misa198.airmedy.bitchord.components

import androidx.compose.runtime.Composable
import me.misa198.airmedy.bitchord.model.Song

/** Local and already-cached artwork needs no remote-file extraction. */
@Composable
fun rememberRemoteArtworkUrl(song: Song?): String? = song?.thumbnailUrl
