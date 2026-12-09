package me.misa198.airmedy.local

import java.time.Instant
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import me.misa198.airmedy.sync.LocalAssetImport
import me.misa198.airmedy.sync.LocalTrackImport

internal data class LocalTrackProjection(
    val track: LocalTrackImport,
    val assets: List<LocalAssetImport>,
)

internal fun localTrackProjection(
    document: LocalAudioDocument,
    metadata: LocalMetadata,
    separators: List<String> = DefaultArtistSeparators,
): LocalTrackProjection {
    val trackId = stableLocalId("track", document.uri)
    val artists = metadata.artists.flatMap { splitArtistNames(it, separators) }.ifEmpty { listOf("Unknown artist") }
    val albumArtists = metadata.albumArtists.flatMap { splitArtistNames(it, separators) }.ifEmpty { artists }
    val albumArtistIdentity = albumArtists.joinToString(";").ifBlank { "Unknown artist" }
    val albumId = stableLocalId("album", albumArtistIdentity, metadata.album)
    val artworkKey = metadata.artwork?.key
    val createdAt = if (document.lastModifiedMs > 0L) {
        Instant.ofEpochMilli(document.lastModifiedMs).toString()
    } else {
        ""
    }
    val rawJson = buildJsonObject {
        put("id", trackId)
        put("title", metadata.title)
        put("sort_title", metadata.title)
        put("artists", localPeopleJson(artists, "artist", createdAt))
        put("album_artists", localPeopleJson(albumArtists, "artist", createdAt))
        put("composers", localPeopleJson(metadata.composers, "composer", createdAt))
        put("genres", localPeopleJson(metadata.genres, "genre", createdAt))
        put("album", buildJsonObject {
            put("id", albumId)
            put("title", metadata.album)
            put("sort_title", metadata.album)
            put("created_at", createdAt)
            put("release_date", metadata.releaseDate)
            put("original_date", metadata.releaseDate)
            artworkKey?.let { put("artwork_key", it) }
        })
        put("duration", (metadata.durationMs / 1_000L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt())
        put("disc_number", metadata.discNumber)
        put("track_number", metadata.trackNumber)
        put("created_at", createdAt)
        put("updated_at", createdAt)
        put("play_count", 0)
        put("is_favorite", false)
        put("release_date", metadata.releaseDate)
        put("original_date", metadata.releaseDate)
        put("raw_album_artist_names", albumArtists.joinToString(", "))
        put("raw_composer_names", metadata.composers.joinToString(", "))
        artworkKey?.let { put("artwork_key", it) }
    }
    val assets = buildList {
        add(
            LocalAssetImport(
                id = "audio:$trackId",
                kind = "audio",
                sha256 = localIdentityHash(document.uri),
                sizeBytes = document.sizeBytes,
                storedPath = document.uri,
            ),
        )
        metadata.artwork?.let { artwork ->
            add(
                LocalAssetImport(
                    id = "artwork:${artwork.key}",
                    kind = "artwork",
                    sha256 = artwork.sha256,
                    sizeBytes = artwork.sizeBytes,
                    storedPath = artwork.relativePath,
                ),
            )
        }
    }
    return LocalTrackProjection(
        track = LocalTrackImport(
            id = trackId,
            title = metadata.title,
            artists = artists.joinToString(", "),
            album = metadata.album,
            albumId = albumId,
            artworkKey = artworkKey,
            createdAt = createdAt,
            discNumber = metadata.discNumber,
            trackNumber = metadata.trackNumber,
            rawJson = rawJson,
        ),
        assets = assets,
    )
}

private fun localPeopleJson(names: List<String>, kind: String, createdAt: String): JsonArray = buildJsonArray {
    names.forEach { name ->
        add(
            buildJsonObject {
                put("id", stableLocalId(kind, name))
                put("name", name)
                put("sort_name", name)
                put("normalization_key", name.lowercase())
                put("created_at", createdAt)
            },
        )
    }
}
