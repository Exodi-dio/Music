package me.misa198.airmedy.bitchord.canvas

import androidx.compose.ui.graphics.Color
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.UiState
import me.misa198.airmedy.bitchord.online.AppleArtistEnrichmentSource
import me.misa198.airmedy.bitchord.online.ArtistArtworkKind
import me.misa198.airmedy.bitchord.online.ArtistEnrichmentStatus
import me.misa198.airmedy.bitchord.online.CachedArtistEnrichment
import me.misa198.airmedy.bitchord.online.PermanentArtistCache
import me.misa198.airmedy.bitchord.theme.ArtworkKeyColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Apple's hero/title artwork and source colors used by BitChord DetailScreen. */
data class AppleArtistArt(
    val heroUrl: String,
    val logoUrl: String?,
    val logoAspect: Float,
    val videoUrl: String?,
    val background: Int,
    val accent: Int,
    val keyColor: Int?,
)

fun AppleArtistArt.keyColors() = ArtworkKeyColors(Color(background), Color(accent))

/** Persistent Music-backed implementation of BitChord's artist-art contract. */
object AppleArtistArtRepository {
    private lateinit var cache: PermanentArtistCache
    private lateinit var source: AppleArtistEnrichmentSource
    private val names = HashMap<String, String>()
    private val updateState = MutableStateFlow(0)
    val updates: StateFlow<Int> = updateState

    fun initialize(context: android.content.Context) {
        if (::cache.isInitialized) return
        cache = PermanentArtistCache(context)
        source = AppleArtistEnrichmentSource(cache)
    }

    fun cached(browseId: String): AppleArtistArt? {
        val name = names[browseId] ?: return null
        return cache.read(browseId, name)?.toAppleArt()
    }

    internal fun cachedEnrichment(browseId: String, artistName: String): CachedArtistEnrichment? =
        cache.read(browseId, artistName)

    internal suspend fun enrichmentFor(browseId: String, artistName: String, page: DetailPage): CachedArtistEnrichment? {
        names[browseId] = artistName
        val result = source.artist(
            localArtistId = browseId,
            artistName = artistName,
            localTitles = page.appleCatalogue(),
            localPage = page,
        )
        updateState.value++
        return result
    }

    suspend fun artFor(
        browseId: String,
        artistName: String,
        catalogue: suspend () -> Collection<String>,
    ): AppleArtistArt? {
        names[browseId] = artistName
        val result = source.artist(browseId, artistName, catalogue())
        updateState.value++
        return result?.toAppleArt()
    }

    internal fun CachedArtistEnrichment.toAppleArt(): AppleArtistArt? {
        if (status != ArtistEnrichmentStatus.MATCHED) return null
        val hero = cache.artworkLocation(this, ArtistArtworkKind.Hero) ?: return null
        return AppleArtistArt(
            heroUrl = hero,
            logoUrl = cache.artworkLocation(this, ArtistArtworkKind.Logo),
            logoAspect = logoAspect,
            videoUrl = videoUrl,
            background = background ?: 0xFF000000.toInt(),
            accent = accent ?: 0xFFFFFFFF.toInt(),
            keyColor = keyColor,
        )
    }
}

/** Song/release titles supplied by the local page as identity evidence. */
fun DetailPage.appleCatalogue(): List<String> =
    (songs as? UiState.Success)?.data.orEmpty().map { it.title } +
        sections.flatMap { it.items }
            .filter { it.browseId?.startsWith("MPRE") == true || it.browseId?.startsWith("album-") == true }
            .map { it.title }
