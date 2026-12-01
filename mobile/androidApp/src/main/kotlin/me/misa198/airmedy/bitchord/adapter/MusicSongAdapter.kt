package me.misa198.airmedy.bitchord.adapter

import androidx.core.net.toUri
import java.io.File
import java.time.Instant
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import me.misa198.airmedy.bitchord.model.ArtistRef
import me.misa198.airmedy.bitchord.model.PlaybackSourceType
import me.misa198.airmedy.bitchord.model.QueueTier
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.sync.metadataObject

/**
 * Converts Music's canonical local tracks into BitChord's UI model. `videoId`
 * is only a BitChord compatibility name: it always contains the stable local
 * track id and is never used to resolve streaming playback.
 */
internal class MusicSongAdapter(private val filesDir: File) {
    fun song(
        track: LibraryTrack,
        queueTier: QueueTier = QueueTier.CONTEXT,
        playbackSource: String? = null,
        playbackSourceType: PlaybackSourceType? = null,
        playbackSourceId: String? = null,
    ): Song {
        val artists = track.creditedArtists()
        return Song(
            videoId = track.id,
            title = track.title.ifBlank { "Unknown song" },
            artist = track.artists.ifBlank { "Unknown artist" },
            thumbnailUrl = artworkUrl(track.artworkPath),
            durationText = formatBitChordDuration(track.duration),
            artistId = artists.firstOrNull()?.browseId,
            artists = artists,
            albumId = track.albumId.takeIf(String::isNotBlank),
            albumName = track.album.takeIf(String::isNotBlank),
            isVideo = false,
            isVideoOrigin = false,
            queueTier = queueTier,
            queueEntryId = track.id,
            localUri = track.audioPath,
            localPath = track.audioPath
                ?.takeUnless { it.startsWith("content://", ignoreCase = true) }
                ?.let(::resolveStoredFile)
                ?.absolutePath,
            localDateAddedSeconds = track.createdAt.epochSeconds(),
            localDateModifiedSeconds = track.updatedAt.epochSeconds(),
            trackNumber = track.trackNumber.takeIf { it > 0 },
            playbackSource = playbackSource,
            playbackSourceType = playbackSourceType,
            playbackSourceId = playbackSourceId,
        )
    }

    fun artworkUrl(storedPath: String?): String? {
        if (storedPath.isNullOrBlank()) return null
        if (storedPath.startsWith("content://", ignoreCase = true) ||
            storedPath.startsWith("file://", ignoreCase = true) ||
            storedPath.startsWith("https://", ignoreCase = true) ||
            storedPath.startsWith("http://", ignoreCase = true)
        ) return storedPath
        return resolveStoredFile(storedPath).takeIf(File::isFile)?.toUri()?.toString()
            ?: resolveStoredFile(storedPath).toUri().toString()
    }

    private fun resolveStoredFile(path: String): File = File(path).let { stored ->
        if (stored.isAbsolute) stored else File(filesDir, path)
    }

    private fun LibraryTrack.creditedArtists(): List<ArtistRef> {
        val jsonArtists = (metadataObject()?.get("artists") as? JsonArray).orEmpty().mapNotNull { entry ->
            val artist = entry as? JsonObject ?: return@mapNotNull null
            val name = artist["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            ArtistRef(
                name = name,
                browseId = artist["id"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank),
            )
        }
        if (jsonArtists.isNotEmpty()) return jsonArtists
        return artists.split(',', ';')
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinctBy(String::lowercase)
            .map { ArtistRef(name = it, browseId = null) }
    }
}

internal fun formatBitChordDuration(durationSeconds: Int): String? {
    if (durationSeconds <= 0) return null
    val hours = durationSeconds / 3_600
    val minutes = (durationSeconds % 3_600) / 60
    val seconds = durationSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

private fun String.epochSeconds(): Long? = runCatching {
    if (isBlank()) return null
    Instant.parse(this).epochSecond
}.getOrNull()
