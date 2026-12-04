package me.misa198.airmedy.bitchord.online

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal enum class ArtistEnrichmentStatus { MATCHED, NOT_FOUND }

/**
 * A durable, source-versioned artist enrichment record. Local tracks remain the
 * source of the artist's songs/albums; these fields only enrich the page header.
 */
@Serializable
internal data class CachedArtistEnrichment(
    val schemaVersion: Int = 1,
    val key: String,
    val artistName: String,
    val status: ArtistEnrichmentStatus,
    val source: String,
    val sourceArtistId: String? = null,
    val fetchedAtMs: Long,
    val heroUrl: String? = null,
    val logoUrl: String? = null,
    val logoAspect: Float = 1f,
    val videoUrl: String? = null,
    val background: Int? = null,
    val accent: Int? = null,
    val keyColor: Int? = null,
    val description: String? = null,
    val subscriberCountText: String? = null,
    val monthlyListenerCount: String? = null,
    val heroFile: String? = null,
    val logoFile: String? = null,
    val signatureUrl: String? = null,
    val signatureAspect: Float = 2.5f,
    val signatureFile: String? = null,
    /** Complete provider response reserved for richer online-detail sections. */
    val onlinePageJson: String? = null,
)

internal enum class ArtistArtworkKind(val fileName: String) {
    Hero("hero"),
    Logo("logo"),
    Signature("signature"),
}

/**
 * Permanent JSON + image storage. There is intentionally no time-based expiry:
 * the last complete match remains available after process death and offline.
 */
internal class PermanentArtistCache(private val root: File) {
    constructor(context: Context) : this(File(context.filesDir, "artist_enrichment"))

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun keyFor(localArtistId: String, artistName: String): String {
        val identity = "${localArtistId.trim()}\u001f${ArtistMetadataMatcher.nameKey(artistName)}"
        val digest = MessageDigest.getInstance("SHA-256").digest(identity.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun read(localArtistId: String, artistName: String): CachedArtistEnrichment? =
        read(keyFor(localArtistId, artistName))

    fun read(key: String): CachedArtistEnrichment? {
        val file = recordFile(key)
        if (!file.isFile) return null
        return runCatching {
            json.decodeFromString<CachedArtistEnrichment>(file.readText())
                .takeIf { it.schemaVersion == 1 && it.key == key }
        }.getOrNull()
    }

    fun onlinePage(record: CachedArtistEnrichment): CachedOnlineArtistPage? {
        val encoded = record.onlinePageJson ?: return null
        return runCatching {
            json.decodeFromString<CachedOnlineArtistPage>(encoded)
                .takeIf { it.schemaVersion == 1 && it.key == record.key }
        }.getOrNull()
    }

    fun write(record: CachedArtistEnrichment): CachedArtistEnrichment {
        require(record.schemaVersion == 1)
        require(record.key.isNotBlank())
        require(record.artistName.isNotBlank())
        val directory = artistDirectory(record.key).apply { mkdirs() }
        val output = recordFile(record.key)
        val temporary = File(directory, "artist.json.tmp")
        temporary.writeText(json.encodeToString(CachedArtistEnrichment.serializer(), record))
        if (!temporary.renameTo(output)) {
            temporary.copyTo(output, overwrite = true)
            temporary.delete()
        }
        return record
    }

    /** Local file URI when downloaded, otherwise the original remote URL. */
    fun artworkLocation(record: CachedArtistEnrichment, kind: ArtistArtworkKind): String? {
        val relative = when (kind) {
            ArtistArtworkKind.Hero -> record.heroFile
            ArtistArtworkKind.Logo -> record.logoFile
            ArtistArtworkKind.Signature -> record.signatureFile
        }
        val local = relative?.let { File(artistDirectory(record.key), it) }
        if (local?.isFile == true) return local.toURI().toString()
        return when (kind) {
            ArtistArtworkKind.Hero -> record.heroUrl
            ArtistArtworkKind.Logo -> record.logoUrl
            ArtistArtworkKind.Signature -> record.signatureUrl
        }
    }

    /** Whether every provider-supplied image has a real permanent local file. */
    fun requiredArtworkCached(record: CachedArtistEnrichment): Boolean =
        ArtistArtworkKind.entries.all { kind ->
            val remote = when (kind) {
                ArtistArtworkKind.Hero -> record.heroUrl
                ArtistArtworkKind.Logo -> record.logoUrl
                ArtistArtworkKind.Signature -> record.signatureUrl
            }
            val relative = when (kind) {
                ArtistArtworkKind.Hero -> record.heroFile
                ArtistArtworkKind.Logo -> record.logoFile
                ArtistArtworkKind.Signature -> record.signatureFile
            }
            remote == null || (relative != null && File(artistDirectory(record.key), relative).isFile)
        }

    /**
     * Commits the structured record only after every supplied image is durable.
     * Partial downloads remain unreferenced, and a previous complete record is
     * never replaced by a refresh whose artwork did not finish.
     */
    suspend fun cacheArtwork(record: CachedArtistEnrichment): CachedArtistEnrichment = withContext(Dispatchers.IO) {
        var updated = record
        ArtistArtworkKind.entries.forEach { kind ->
            val remote = when (kind) {
                ArtistArtworkKind.Hero -> record.heroUrl
                ArtistArtworkKind.Logo -> record.logoUrl
                ArtistArtworkKind.Signature -> record.signatureUrl
            }
            try {
                updated = cacheOne(updated, kind, remote)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the uncommitted state; requiredArtworkCached below rejects it.
            }
        }
        if (requiredArtworkCached(updated)) write(updated)
        updated
    }

    private suspend fun cacheOne(
        record: CachedArtistEnrichment,
        kind: ArtistArtworkKind,
        remoteUrl: String?,
    ): CachedArtistEnrichment {
        val url = remoteUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: return record
        val existingName = when (kind) {
            ArtistArtworkKind.Hero -> record.heroFile
            ArtistArtworkKind.Logo -> record.logoFile
            ArtistArtworkKind.Signature -> record.signatureFile
        }
        if (existingName != null && File(artistDirectory(record.key), existingName).isFile) return record
        val extension = url.substringBefore('?').substringAfterLast('.', "").lowercase()
            .takeIf { it.length in 1..5 && it.all(Char::isLetterOrDigit) } ?: "img"
        val fileName = "${kind.fileName}.$extension"
        val directory = artistDirectory(record.key).apply { mkdirs() }
        val output = File(directory, fileName)
        val temporary = File(directory, "$fileName.part")
        return try {
            download(url, temporary)
            if (!temporary.renameTo(output)) {
                temporary.copyTo(output, overwrite = true)
                temporary.delete()
            }
            when (kind) {
                ArtistArtworkKind.Hero -> record.copy(heroFile = fileName)
                ArtistArtworkKind.Logo -> record.copy(logoFile = fileName)
                ArtistArtworkKind.Signature -> record.copy(signatureFile = fileName)
            }
        } finally {
            temporary.delete()
        }
    }

    private suspend fun download(address: String, output: File) = withContext(Dispatchers.IO) {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", ArtistHttpUserAgent)
        }
        try {
            check(connection.responseCode in 200..299) { "Artist artwork HTTP ${connection.responseCode}" }
            connection.inputStream.use { input ->
                FileOutputStream(output).use { stream ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        stream.write(buffer, 0, read)
                    }
                    stream.fd.sync()
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun artistDirectory(key: String) = File(root, key)
    private fun recordFile(key: String) = File(artistDirectory(key), "artist.json")
}

internal const val ArtistHttpUserAgent =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/141.0 Safari/537.36 Music-Android"
