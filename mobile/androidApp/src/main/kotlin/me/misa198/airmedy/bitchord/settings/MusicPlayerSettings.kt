package me.misa198.airmedy.bitchord.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.misa198.airmedy.bitchord.lyrics.LyricsSource
import me.misa198.airmedy.bitchord.player.AutoMixArtworkPreferences
import me.misa198.airmedy.bitchord.player.PlayerSettingsSource

private val Context.bitChordPlayerDataStore by preferencesDataStore(name = "bitchord_player")

/**
 * Music's persisted implementation of BitChord's complete player-settings
 * contract. Defaults and runtime-only Automix states mirror AppSettings.
 */
internal class MusicPlayerSettings(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : PlayerSettingsSource {
    override val animatedCanvas = persistedBoolean("animatedCanvas", true)
    override val audioQualityCellular = persistedEnum("audioQualityCellular", AudioQuality.LOSSLESS)
    override val audioQualityWifi = persistedEnum("audioQualityWifi", AudioQuality.LOSSLESS)
    override val canvasOverCellular = persistedBoolean("canvasOverCellular", false)
    override val fullBleedArtwork = persistedBoolean("fullBleedArtwork", true)
    override val showTotalDuration = persistedBoolean("showTotalDuration", false)
    override val hideSongStatus = persistedBoolean("hideSongStatus", false)
    override val hideLyricsPreview = persistedBoolean("hideLyricsPreview", false)
    override val showQueueHistory = persistedBoolean("showQueueHistory", false)
    override val hideVolumeBar = persistedBoolean("hideVolumeBar", false)
    override val hideStatusBar = persistedBoolean("hideStatusBarInPlayer", false)
    override val lastPlayerScreen = persistedEnum("lastPlayerScreen", LastPlayerScreen.MAIN)
    override val playerTheme = persistedEnum("playerTheme", PlayerTheme.DEFAULT)
    override val lyricsBlur = persistedBoolean("lyricsBlur", true)
    override val lyricsOffsetMs = persistedInt("lyricsOffsetMs", 0)
    override val lyricsSourceOrder = MutableStateFlow(LyricsSource.offered)
    val lyricsSources = MutableStateFlow(LyricsSource.offered.toSet())
    override val meteredConnection = MutableStateFlow<Boolean?>(null)
    override val streamCeilingOverride = MutableStateFlow<AudioQuality?>(null)
    override val preferUsbDac = persistedBoolean("preferUsbDac", false)
    override val disableSpotifyCanvas = persistedBoolean("disableSpotifyCanvas", false)
    override val prioritizeSpotifyCanvas = persistedBoolean("prioritizeSpotifyCanvas", false)
    override val reduceAnimation = persistedBoolean("reduceAnimation", false)
    override val reduceDynamicBlur = persistedBoolean("reduceDynamicBlur", false)
    override val disableBlendEffects = persistedBoolean("disableBlendEffects", false)
    override val showNerdStats = persistedBoolean("showNerdStats", false)
    override val showBestPart = persistedBoolean("showBestPart", true)
    override val showListenTogetherButton = persistedBoolean("showListenTogetherButton", false)
    override val smartAnalysis = MutableStateFlow(SmartAnalysis())
    override val automixDetail = MutableStateFlow<String?>(null)
    override val smartFadeEnabled = persistedBoolean("smartFadeEnabled", false)
    override val autoMixArtwork = MutableStateFlow(AutoMixArtworkPreferences())
    override val smartMixInProgress = MutableStateFlow(false)
    override val smartMixBlend = MutableStateFlow<MixBlend?>(null)
    override val smartMixView = MutableStateFlow<MixTransitionView?>(null)
    override val smartMixProgress = MutableStateFlow(0f)
    override val smartMixPreview = MutableStateFlow<MixTransitionView?>(null)
    override val smartTransitionWindow = MutableStateFlow<TransitionWindow?>(null)
    override val spotifyCanvasAutoHide = persistedBoolean("spotifyCanvasAutoHide", true)
    override val syncedLyrics = persistedBoolean("syncedLyrics", true)
    override val translationLanguage = persistedString("translationLanguage", "")
    override val versionAlignmentInProgress = MutableStateFlow(false)

    init {
        scope.launch {
            val key = stringPreferencesKey("lyricsSourceOrder")
            val saved = context.bitChordPlayerDataStore.data.first()[key].orEmpty()
            if (saved.isNotEmpty()) {
                lyricsSourceOrder.value = LyricsSource.ordered(saved.split(',').mapNotNull { name ->
                    LyricsSource.entries.firstOrNull { it.name == name }
                })
            }
            lyricsSourceOrder.drop(1).collect { sources ->
                context.bitChordPlayerDataStore.edit { it[key] = sources.joinToString(",") { source -> source.name } }
            }
        }
        scope.launch {
            val key = stringPreferencesKey("lyricsSources")
            val saved = context.bitChordPlayerDataStore.data.first()[key]
            if (saved != null) {
                lyricsSources.value = saved.split(',').mapNotNull { name ->
                    LyricsSource.entries.firstOrNull { it.name == name }
                }.toSet()
            }
            lyricsSources.drop(1).collect { sources ->
                context.bitChordPlayerDataStore.edit { it[key] = sources.joinToString(",") { source -> source.name } }
            }
        }
    }

    override fun setLastPlayerScreen(value: LastPlayerScreen) {
        lastPlayerScreen.value = value
    }

    override fun setLyricsOffsetMs(value: Int) {
        lyricsOffsetMs.value = value.coerceIn(-5_000, 5_000)
    }

    override fun setMixViewOpen(open: Boolean) {
        if (!open) smartMixPreview.value = null
    }

    fun setAutoMixArtworkPreferences(preferences: AutoMixArtworkPreferences) {
        autoMixArtwork.value = preferences
    }

    private fun persistedBoolean(name: String, default: Boolean): MutableStateFlow<Boolean> {
        val flow = MutableStateFlow(default)
        val key = booleanPreferencesKey(name)
        scope.launch {
            flow.value = context.bitChordPlayerDataStore.data.first()[key] ?: default
            flow.drop(1).collect { value ->
                context.bitChordPlayerDataStore.edit { it[key] = value }
            }
        }
        return flow
    }

    private fun persistedInt(name: String, default: Int): MutableStateFlow<Int> {
        val flow = MutableStateFlow(default)
        val key = intPreferencesKey(name)
        scope.launch {
            flow.value = context.bitChordPlayerDataStore.data.first()[key] ?: default
            flow.drop(1).collect { value ->
                context.bitChordPlayerDataStore.edit { it[key] = value }
            }
        }
        return flow
    }

    private fun persistedString(name: String, default: String): MutableStateFlow<String> {
        val flow = MutableStateFlow(default)
        val key = stringPreferencesKey(name)
        scope.launch {
            flow.value = context.bitChordPlayerDataStore.data.first()[key] ?: default
            flow.drop(1).collect { value ->
                context.bitChordPlayerDataStore.edit { it[key] = value }
            }
        }
        return flow
    }

    private inline fun <reified T : Enum<T>> persistedEnum(name: String, default: T): MutableStateFlow<T> {
        val flow = MutableStateFlow(default)
        val key = stringPreferencesKey(name)
        scope.launch {
            flow.value = context.bitChordPlayerDataStore.data.first()[key]
                ?.let { saved -> enumValues<T>().firstOrNull { it.name == saved } } ?: default
            flow.drop(1).collect { value ->
                context.bitChordPlayerDataStore.edit { it[key] = value.name }
            }
        }
        return flow
    }
}
