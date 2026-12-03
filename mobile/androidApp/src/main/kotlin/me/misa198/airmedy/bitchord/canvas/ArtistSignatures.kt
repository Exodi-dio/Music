package me.misa198.airmedy.bitchord.canvas

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import me.misa198.airmedy.bitchord.online.ArtistArtworkKind
import me.misa198.airmedy.bitchord.online.ArtistEnrichmentStatus
import me.misa198.airmedy.bitchord.online.ArtistHttpUserAgent
import me.misa198.airmedy.bitchord.online.CachedArtistEnrichment
import me.misa198.airmedy.bitchord.online.PermanentArtistCache
import org.json.JSONObject

/** A handwritten artist signature, secondary to Apple's typeset title logo. */
data class ArtistSignature(
    val imageUrl: String,
    val aspect: Float,
    val format: String = "",
)

/** Persistent version of BitChord's custom artist-signature provider. */
object ArtistSignatureRepository {
    const val MAX_BASE_URL_LENGTH = 500
    private lateinit var cache: PermanentArtistCache
    private val updateState = MutableStateFlow(0)
    val updates: StateFlow<Int> = updateState

    fun initialize(context: android.content.Context) {
        if (::cache.isInitialized) return
        cache = PermanentArtistCache(context)
    }

    fun normalizeBaseUrl(raw: String): String = raw.trim().trimEnd('/').take(MAX_BASE_URL_LENGTH)

    fun isValidBaseUrl(baseUrl: String): Boolean {
        val base = normalizeBaseUrl(baseUrl)
        return base.startsWith("http://") || base.startsWith("https://")
    }

    fun effectiveBaseUrl(enabled: Boolean, baseUrl: String): String? {
        if (!enabled) return null
        return normalizeBaseUrl(baseUrl).takeIf { isValidBaseUrl(it) }
    }

    fun cached(artistName: String, baseUrl: String?): ArtistSignature? {
        val key = cacheKey(artistName, baseUrl) ?: return null
        return cache.read(key)?.toSignature()
    }

    suspend fun signatureFor(artistName: String, baseUrl: String?): ArtistSignature? {
        val base = effectiveBaseUrl(!baseUrl.isNullOrEmpty(), baseUrl.orEmpty()) ?: return null
        val key = cacheKey(artistName, base) ?: return null
        cache.read(key)?.let { cached ->
            return cached.toSignature()
        }
        val signature = runCatching { lookup(artistName, base) }.getOrNull() ?: return null
        val record = CachedArtistEnrichment(
            key = key,
            artistName = artistName,
            status = if (signature == null) ArtistEnrichmentStatus.NOT_FOUND else ArtistEnrichmentStatus.MATCHED,
            source = "signature:$base",
            fetchedAtMs = System.currentTimeMillis(),
            signatureUrl = signature?.imageUrl,
            signatureAspect = signature?.aspect ?: 2.5f,
        )
        val downloaded = cache.cacheArtwork(record)
        if (signature == null || cache.requiredArtworkCached(downloaded)) cache.write(downloaded)
        updateState.value++
        return downloaded.toSignature()
    }

    fun clear() { updateState.value++ }

    suspend fun checkHealth(baseUrl: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val base = normalizeBaseUrl(baseUrl)
            if (!isValidBaseUrl(base)) return@runCatching false
            val connection = (URL("$base/v1/health").openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("User-Agent", ArtistHttpUserAgent)
            }
            try {
                connection.responseCode in 200..299
            } finally {
                connection.disconnect()
            }
        }.getOrDefault(false)
    }

    private fun cacheKey(artistName: String, baseUrl: String?): String? {
        if (baseUrl.isNullOrEmpty()) return null
        val normalized = artistName.normalized()
        if (normalized.isEmpty()) return null
        return cache.keyFor("signature:${normalizeBaseUrl(baseUrl)}", normalized)
    }

    private fun lookup(artistName: String, baseUrl: String): ArtistSignature? {
        val base = normalizeBaseUrl(baseUrl)
        val address = "$base/v1/signatures?artist=${URLEncoder.encode(artistName, "UTF-8")}"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 20_000
            setRequestProperty("User-Agent", ArtistHttpUserAgent)
        }
        try {
            if (connection.responseCode !in 200..299) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return parse(body)
        } finally {
            connection.disconnect()
        }
    }

    internal fun parse(body: String): ArtistSignature? {
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return null
        if (!root.has("signatures") && root.has("matches")) return null
        val signatures = root.optJSONArray("signatures") ?: return null
        var best: ArtistSignature? = null
        var bestScore = Int.MIN_VALUE
        var bestArea = -1L
        for (index in 0 until signatures.length()) {
            val signature = signatures.optJSONObject(index) ?: continue
            val url = extractUrl(signature) ?: continue
            val score = rank(signature, url)
            val area = extractArea(signature)
            if (best == null || score > bestScore || (score == bestScore && area > bestArea)) {
                bestScore = score
                bestArea = area
                best = ArtistSignature(url, extractAspect(signature), extractFormat(signature, url))
            }
        }
        return best
    }

    private fun CachedArtistEnrichment.toSignature(): ArtistSignature? {
        if (status != ArtistEnrichmentStatus.MATCHED) return null
        val location = cache.artworkLocation(this, ArtistArtworkKind.Signature) ?: return null
        return ArtistSignature(location, signatureAspect)
    }

    private fun extractFormat(signature: JSONObject, url: String): String {
        signature.optJSONObject("asset")?.optString("format")?.lowercase(Locale.ROOT)
            ?.takeIf { it.isNotBlank() }?.let { return it }
        signature.optString("format").lowercase(Locale.ROOT).takeIf { it.isNotBlank() }?.let { return it }
        return url.substringBefore('?').substringAfterLast('.', "").lowercase(Locale.ROOT)
    }

    private fun rank(signature: JSONObject, url: String): Int {
        val status = signature.optJSONObject("license")?.optString("status").orEmpty().lowercase(Locale.ROOT)
        val license = when (status) {
            "known" -> 2
            "requires_review" -> 1
            else -> 0
        }
        val format = when (extractFormat(signature, url)) {
            "svg" -> 2
            "png" -> 1
            else -> 0
        }
        val verification = when (signature.optString("verification").lowercase(Locale.ROOT)) {
            "artist_verified" -> 3
            "verified" -> 2
            "unverified" -> 1
            else -> 0
        }
        val panoramic = if (extractAspect(signature) >= 1.4f) 1 else 0
        return license * 1000 + format * 100 + verification * 10 + panoramic
    }

    private fun extractUrl(signature: JSONObject): String? {
        signature.optJSONObject("asset")?.optString("url")?.takeIf { it.startsWith("http") }?.let { return it }
        signature.optString("asset").takeIf { it.startsWith("http") }?.let { return it }
        signature.optString("url").takeIf { it.startsWith("http") }?.let { return it }
        signature.optString("original_url").takeIf { it.startsWith("http") }?.let { return it }
        signature.optString("originalUrl").takeIf { it.startsWith("http") }?.let { return it }
        return null
    }

    private fun extractAspect(signature: JSONObject): Float {
        val asset = signature.optJSONObject("asset")
        val width = signature.optInt("width").takeIf { it > 0 } ?: asset?.optInt("width")?.takeIf { it > 0 }
        val height = signature.optInt("height").takeIf { it > 0 } ?: asset?.optInt("height")?.takeIf { it > 0 }
        return if (width != null && height != null && height > 0) width.toFloat() / height else 2.5f
    }

    private fun extractArea(signature: JSONObject): Long {
        val asset = signature.optJSONObject("asset")
        val width = signature.optInt("width").takeIf { it > 0 } ?: asset?.optInt("width")?.takeIf { it > 0 } ?: return 0
        val height = signature.optInt("height").takeIf { it > 0 } ?: asset?.optInt("height")?.takeIf { it > 0 } ?: return 0
        return width.toLong() * height
    }

    private fun String.normalized(): String =
        java.text.Normalizer.normalize(lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
            .filter { it.isLetterOrDigit() }
}
