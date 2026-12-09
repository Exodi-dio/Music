package me.misa198.airmedy.local

import java.util.UUID
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import me.misa198.airmedy.sync.AndroidLibrarySyncStore

internal data class LocalIndexResult(
    val trackCount: Int,
    val metadataFailures: List<String>,
    val unavailableRoots: List<String>,
    val scanFailures: List<String>,
)

internal class LocalLibraryIndexer(
    private val scanner: LocalAudioTreeScanner,
    private val extractor: LocalMetadataExtractor,
    private val store: AndroidLibrarySyncStore,
    private val artistSeparators: suspend () -> List<String> = { DefaultArtistSeparators },
) {
    suspend fun index(folders: List<LocalAudioFolder>): LocalIndexResult {
        val separators = artistSeparators()
        val scan = scanner.scan(folders)
        if (!scan.canReplaceLibrary) {
            return LocalIndexResult(0, emptyList(), scan.unavailableRoots, scan.failures)
        }
        val projections = mutableListOf<LocalTrackProjection>()
        val metadataFailures = mutableListOf<String>()
        scan.documents.forEach { document ->
            currentCoroutineContext().ensureActive()
            val metadata = try {
                extractor.extract(document)
            } catch (_: Exception) {
                metadataFailures += document.uri
                fallbackLocalMetadata(document)
            }
            projections += localTrackProjection(document, metadata, separators)
        }
        store.replaceLocalLibrary(
            revision = UUID.randomUUID().toString(),
            imports = projections.map(LocalTrackProjection::track),
            assets = projections.flatMap(LocalTrackProjection::assets),
        )
        return LocalIndexResult(projections.size, metadataFailures, emptyList(), scan.failures)
    }
}
