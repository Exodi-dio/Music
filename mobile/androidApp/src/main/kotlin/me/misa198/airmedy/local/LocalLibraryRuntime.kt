package me.misa198.airmedy.local

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import me.misa198.airmedy.sync.AndroidSyncRuntime

internal data class LocalLibraryUiState(
    val folders: List<LocalAudioFolder> = emptyList(),
    val indexing: Boolean = false,
    val trackCount: Int = 0,
    val lastCompletedAtMs: Long? = null,
    val artistSeparators: List<String> = DefaultArtistSeparators,
    val error: String? = null,
)

/** Owns local folder observation and indexing only while the app is started. */
internal object LocalLibraryRuntime {
    private lateinit var appContext: Context
    private lateinit var preferences: LocalLibraryPreferences
    private lateinit var indexer: LocalLibraryIndexer
    private val _uiState = MutableStateFlow(LocalLibraryUiState())
    val uiState: StateFlow<LocalLibraryUiState> = _uiState
    private val indexMutex = Mutex()
    private var scope: CoroutineScope? = null
    private var indexJob: Job? = null
    private var observer: ContentObserver? = null

    fun initialize(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
        AndroidSyncRuntime.initialize(appContext)
        preferences = LocalLibraryPreferences(appContext)
        indexer = LocalLibraryIndexer(
            scanner = LocalAudioTreeScanner(appContext.contentResolver),
            extractor = PlatformLocalMetadataExtractor(appContext, LocalArtworkCache(appContext.filesDir)),
            store = AndroidSyncRuntime.syncStore(),
            artistSeparators = { preferences.artistSeparators.first() },
        )
    }

    @Synchronized
    fun start(context: Context) {
        initialize(context)
        if (scope?.isActive == true) return
        val runtimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = runtimeScope
        registerObservers()
        runtimeScope.launch {
            preferences.folders.collect { folders ->
                _uiState.value = _uiState.value.copy(folders = folders)
                registerObservers(folders)
                scheduleIndex()
            }
        }
        runtimeScope.launch {
            preferences.artistSeparators.collect { separators ->
                _uiState.value = _uiState.value.copy(artistSeparators = separators)
                scheduleIndex()
            }
        }
        runtimeScope.launch {
            while (isActive) {
                delay(SafetyReconcileIntervalMs)
                scheduleIndex()
            }
        }
    }

    @Synchronized
    fun stop() {
        indexJob?.cancel()
        indexJob = null
        observer?.let { appContext.contentResolver.unregisterContentObserver(it) }
        observer = null
        scope?.cancel()
        scope = null
    }

    suspend fun addFolder(treeUri: String) = preferences.addFolder(treeUri)

    suspend fun removeFolder(treeUri: String) = preferences.removeFolder(treeUri)

    suspend fun addArtistSeparator(value: String) = preferences.addArtistSeparator(value)

    suspend fun removeArtistSeparator(value: String) = preferences.removeArtistSeparator(value)

    suspend fun deleteTracks(trackIds: Collection<String>): LocalTrackDeletionResult {
        if (trackIds.isEmpty()) return LocalTrackDeletionResult(0, 0)
        val tracks = AndroidSyncRuntime.syncStore().tracks.first().filter { it.id in trackIds }
        var deleted = 0
        var failed = 0
        tracks.forEach { track ->
            val source = track.audioPath
            val success = source != null && deleteLocalAudioSource(appContext, source)
            if (success) deleted++ else failed++
        }
        if (deleted > 0) reconcile()
        return LocalTrackDeletionResult(deleted, failed)
    }

    fun reconcile() = scheduleIndex(delayMs = 0L)

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    @Synchronized
    private fun scheduleIndex(delayMs: Long = 750L) {
        val runtimeScope = scope ?: return
        indexJob?.cancel()
        indexJob = runtimeScope.launch {
            delay(delayMs)
            indexMutex.withLock {
                val folders = preferences.folders.first()
                _uiState.value = _uiState.value.copy(indexing = true, error = null)
                try {
                    val result = indexer.index(folders)
                    val unavailable = result.unavailableRoots.isNotEmpty()
                    val error = when {
                        unavailable -> "A music folder is unavailable. Your previous library was kept; check its permission."
                        result.scanFailures.isNotEmpty() -> "Some files or folders could not be read."
                        result.metadataFailures.isNotEmpty() -> "Some track metadata could not be read; filename fallbacks were used."
                        else -> null
                    }
                    _uiState.value = _uiState.value.copy(
                        indexing = false,
                        trackCount = if (unavailable) AndroidSyncRuntime.syncStore().tracks.first().size else result.trackCount,
                        lastCompletedAtMs = System.currentTimeMillis(),
                        error = error,
                    )
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    _uiState.value = _uiState.value.copy(
                        indexing = false,
                        trackCount = AndroidSyncRuntime.syncStore().tracks.first().size,
                        error = error.message ?: "Local library indexing failed.",
                    )
                }
            }
        }
    }

    private fun registerObservers(folders: List<LocalAudioFolder> = emptyList()) {
        val currentScope = scope ?: return
        observer?.let { appContext.contentResolver.unregisterContentObserver(it) }
        val newObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = scheduleIndex()
            override fun onChange(selfChange: Boolean, uri: Uri?) = scheduleIndex()
        }
        observer = newObserver
        val resolver = appContext.contentResolver
        runCatching { resolver.registerContentObserver(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, newObserver) }
        folders.forEach { folder ->
            runCatching { resolver.registerContentObserver(Uri.parse(folder.treeUri), true, newObserver) }
        }
        if (!currentScope.isActive) stop()
    }

    private const val SafetyReconcileIntervalMs = 5 * 60 * 1_000L
}
