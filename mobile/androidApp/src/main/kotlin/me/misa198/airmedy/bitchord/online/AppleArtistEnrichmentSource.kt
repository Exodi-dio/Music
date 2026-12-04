package me.misa198.airmedy.bitchord.online

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import me.misa198.airmedy.bitchord.model.DetailPage

/**
 * BitChord's unauthenticated Apple artist source, made persistent and driven by
 * Music's local catalogue evidence rather than a streaming account.
 */
internal class AppleArtistEnrichmentSource(
    private val cache: PermanentArtistCache,
    private val fetch: suspend (String) -> String = ::fetchArtistText,
    private val clock: () -> Long = System::currentTimeMillis,
    private val cacheImages: suspend (CachedArtistEnrichment) -> CachedArtistEnrichment = cache::cacheArtwork,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun artist(
        localArtistId: String,
        artistName: String,
        localTitles: Collection<String>,
        refresh: Boolean = false,
        localPage: DetailPage? = null,
    ): CachedArtistEnrichment? = try {
        loadArtist(localArtistId, artistName, localTitles, refresh, localPage)
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        // Network/schema failures leave the last complete offline page intact.
        cache.read(localArtistId, artistName)
    }

    private suspend fun loadArtist(
        localArtistId: String,
        artistName: String,
        localTitles: Collection<String>,
        refresh: Boolean,
        localPage: DetailPage?,
    ): CachedArtistEnrichment? {
        val key = cache.keyFor(localArtistId, artistName)
        val previous = cache.read(key)
        if (previous != null && !refresh) return cacheImages(previous)
        val nameKey = ArtistMetadataMatcher.nameKey(artistName)
        val evidence = ArtistMetadataMatcher.titleKeys(localTitles)
        if (nameKey.isEmpty() || evidence.isEmpty()) return previous

        val searchUrl = "https://itunes.apple.com/search?term=${artistName.urlEncoded()}" +
            "&entity=musicArtist&limit=5"
        val results = json.parseToJsonElement(fetch(searchUrl)).objectArray("results")
        var match: JsonObject? = null
        var matchedId: Long? = null
        var matchedOnlineTitles: List<String> = emptyList()
        for (candidate in results) {
            val id = candidate.long("artistId") ?: continue
            if (ArtistMetadataMatcher.nameKey(candidate.string("artistName").orEmpty()) != nameKey) continue
            val lookup = json.parseToJsonElement(
                fetch("https://itunes.apple.com/lookup?id=$id&entity=song&limit=200"),
            ).objectArray("results")
            val onlineTitles = lookup.flatMap { row ->
                listOfNotNull(row.string("trackName"), row.string("collectionName"))
            }
            if (ArtistMetadataMatcher.sharesTitle(localTitles, onlineTitles)) {
                match = candidate
                matchedId = id
                matchedOnlineTitles = onlineTitles
                break
            }
        }
        if (match == null || matchedId == null) {
            // A changed provider must not erase a previously complete match.
            if (previous?.status == ArtistEnrichmentStatus.MATCHED) return previous
            return CachedArtistEnrichment(
                key = key,
                artistName = artistName,
                status = ArtistEnrichmentStatus.NOT_FOUND,
                source = SourceName,
                fetchedAtMs = clock(),
            ).also(cache::write)
        }

        val pageUrl = match.string("artistLinkUrl")?.substringBefore('?')?.takeIf(String::isNotBlank)
            ?: "https://music.apple.com/us/artist/$matchedId"
        val art = parseApplePage(fetch(pageUrl)) ?: return previous
        val onlinePage = CachedOnlineArtistPage(
            key = key,
            provider = SourceName,
            providerArtistId = matchedId.toString(),
            providerResponseJson = art.providerResponseJson,
            localTitleEvidence = localTitles.toList(),
            providerTitleEvidence = matchedOnlineTitles,
            localPage = localPage?.toCachedLocalPage(),
        )
        val record = CachedArtistEnrichment(
            key = key,
            artistName = artistName,
            status = ArtistEnrichmentStatus.MATCHED,
            source = SourceName,
            sourceArtistId = matchedId.toString(),
            fetchedAtMs = clock(),
            heroUrl = art.heroUrl,
            logoUrl = art.logoUrl,
            logoAspect = art.logoAspect,
            videoUrl = art.videoUrl,
            background = art.background,
            accent = art.accent,
            keyColor = art.keyColor,
            description = art.description,
            subscriberCountText = art.subscriberCountText,
            monthlyListenerCount = art.monthlyListenerCount,
            onlinePageJson = json.encodeToString(CachedOnlineArtistPage.serializer(), onlinePage),
            heroFile = previous?.takeIf { it.sourceArtistId == matchedId.toString() }?.heroFile,
            logoFile = previous?.takeIf { it.sourceArtistId == matchedId.toString() }?.logoFile,
        )
        val cached = cacheImages(record)
        if (!cache.requiredArtworkCached(cached)) return previous
        cache.write(cached)
        return cached
    }

    private fun parseApplePage(html: String): AppleArt? {
        val marker = html.indexOf("id=\"serialized-server-data\"")
        if (marker < 0) return null
        val start = html.indexOf('>', marker) + 1
        val end = html.indexOf("</script>", start)
        if (start <= 0 || end < 0) return null
        val root = runCatching { json.parseToJsonElement(html.substring(start, end)) }.getOrNull() ?: return null
        val header = findArtistHeader(root) ?: return null
        val logo = header.obj("artistLogo")?.obj("dictionary")
        val hero = (header.obj("artwork") ?: header.obj("colorBackdropArtwork"))
            ?.obj("dictionary") ?: return null
        val heroWidth = hero.int("width")?.takeIf { it > 0 } ?: return null
        val heroHeight = hero.int("height")?.takeIf { it > 0 } ?: return null
        val heroUrl = hero.string("url").fillArtworkUrl(
            HeroWidth,
            (HeroWidth.toLong() * heroHeight / heroWidth).toInt(),
            "jpg",
        ) ?: return null
        val logoWidth = logo?.int("width") ?: 0
        val logoHeight = logo?.int("height") ?: 0
        val logoUrl = if (logo != null && logoWidth > 0 && logoHeight > 0) {
            logo.string("url").fillArtworkUrl(
                LogoWidth,
                (LogoWidth.toLong() * logoHeight / logoWidth).toInt(),
                "png",
            )
        } else null
        val clip = header.obj("videoArtwork")?.obj("dictionary")?.obj("motionArtistSquare1x1")
        val videoUrl = clip?.string("video")?.takeIf { it.startsWith("http") }
        val colors = clip?.obj("previewFrame")?.takeIf { videoUrl != null } ?: hero
        val background = colors.string("bgColor").appleColor()
            ?: hero.string("bgColor").appleColor() ?: return null
        return AppleArt(
            heroUrl = heroUrl,
            logoUrl = logoUrl,
            logoAspect = if (logoUrl != null) logoWidth.toFloat() / logoHeight else 1f,
            videoUrl = videoUrl,
            background = background,
            accent = colors.string("textColor1").appleColor() ?: background,
            keyColor = header.string("keyColor").appleColor(),
            description = header.string("description")
                ?: header.obj("editorialNotes")?.string("standard")
                ?: header.obj("artistBio")?.string("description"),
            subscriberCountText = header.string("subscriberCountText") ?: header.string("subscriberCount"),
            monthlyListenerCount = header.string("monthlyListenerCount") ?: header.string("monthlyListeners"),
            providerResponseJson = root.toString(),
        )
    }

    private fun findArtistHeader(node: JsonElement?): JsonObject? = when (node) {
        is JsonObject -> {
            if ("artistLogo" in node) return node
            node.values.firstNotNullOfOrNull(::findArtistHeader)
        }
        is JsonArray -> node.firstNotNullOfOrNull(::findArtistHeader)
        else -> null
    }

    private fun JsonElement.objectArray(key: String): List<JsonObject> =
        ((this as? JsonObject)?.get(key) as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }

    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.content
    private fun JsonObject.int(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull
    private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.content?.toLongOrNull()

    private companion object {
        const val SourceName = "apple"
        const val HeroWidth = 1200
        const val LogoWidth = 1000
    }
}

private data class AppleArt(
    val heroUrl: String,
    val logoUrl: String?,
    val logoAspect: Float,
    val videoUrl: String?,
    val background: Int,
    val accent: Int,
    val keyColor: Int?,
    val description: String?,
    val subscriberCountText: String?,
    val monthlyListenerCount: String?,
    val providerResponseJson: String,
)

private fun String?.fillArtworkUrl(width: Int, height: Int, format: String): String? {
    if (isNullOrBlank() || !contains("{w}")) return null
    return replace("{w}", width.toString())
        .replace("{h}", height.toString())
        .replace("{c}", "bb")
        .replace("{f}", format)
}

private fun String?.appleColor(): Int? =
    this?.takeIf { it.length == 6 }?.toIntOrNull(16)?.let { 0xFF000000.toInt() or it }

private fun String.urlEncoded(): String = URLEncoder.encode(this, "UTF-8")

private suspend fun fetchArtistText(address: String): String = withContext(Dispatchers.IO) {
    val connection = (URL(address).openConnection() as HttpURLConnection).apply {
        connectTimeout = 12_000
        readTimeout = 20_000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", ArtistHttpUserAgent)
        setRequestProperty("Accept", "application/json,text/html;q=0.9,*/*;q=0.8")
    }
    try {
        check(connection.responseCode in 200..299) { "Artist metadata HTTP ${connection.responseCode}" }
        connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
