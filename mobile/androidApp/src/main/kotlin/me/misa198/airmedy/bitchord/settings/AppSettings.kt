package me.misa198.airmedy.bitchord.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.misa198.airmedy.BuildConfig
import me.misa198.airmedy.bitchord.AppUi
import me.misa198.airmedy.bitchord.player.PlayerPlatform
import me.misa198.airmedy.bitchord.theme.AppFont
import me.misa198.airmedy.player.NormalizationPreferences
import me.misa198.airmedy.player.PlaybackPreferences

private val Context.bitChordAppDataStore by preferencesDataStore(name = "bitchord_app")

/** BitChord-compatible settings facade used by its unmodified UI sources. */
object AppSettings {
    private lateinit var store: Store
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val effectivePriority = MutableStateFlow(false)

    const val DEFAULT_CACHE_LIMIT_BYTES = 512L * 1024 * 1024
    const val MAX_CACHE_LIMIT_BYTES = 10L * 1024 * 1024 * 1024
    const val UNLIMITED_CACHE_LIMIT_BYTES = Long.MAX_VALUE

    fun initialize(context: Context) {
        if (::store.isInitialized) return
        store = Store(context.applicationContext)
        scope.launch {
            combine(
                PlayerPlatform.host.settings.prioritizeSpotifyCanvas,
                PlayerPlatform.host.settings.disableSpotifyCanvas,
            ) { prioritize, disable -> prioritize && !disable }.collect { effectivePriority.value = it }
        }
    }

    val reduceDynamicBlur get() = player().reduceDynamicBlur
    val disableBlendEffects get() = player().disableBlendEffects
    val reduceAnimation get() = player().reduceAnimation
    val liquidGlass get() = store.liquidGlass
    val glassPerformance get() = store.glassPerformance
    val progressiveBlur get() = store.progressiveBlur
    val sleepTimerFadeOut get() = store.sleepTimerFadeOut
    val lyricsSourceOrder get() = player().lyricsSourceOrder
    val lyricsSources get() = player().lyricsSources
    val preferUsbDac get() = player().preferUsbDac
    val swipeToPlayNext get() = AppUi.host.swipeToPlayNext
    val pinnedPlaylists get() = AppUi.host.pinnedPlaylists
    val canvasOverCellular get() = player().canvasOverCellular
    val disableSpotifyCanvas get() = player().disableSpotifyCanvas
    val effectivePrioritizeSpotifyCanvas get() = effectivePriority
    val spotifySpdcToken get() = store.spotifySpdcToken
    val signatureApiEnabled get() = store.signatureApiEnabled
    val signatureApiUrl get() = store.signatureApiUrl
    val animatedCanvas get() = player().animatedCanvas
    val fullBleedDetailArtwork get() = store.fullBleedDetailArtwork
    val appFont get() = store.appFont
    val themeMode get() = store.themeMode
    val audioQualityWifi get() = player().audioQualityWifi
    val audioQualityCellular get() = player().audioQualityCellular
    val meteredConnection get() = player().meteredConnection
    val downloadQuality get() = store.downloadQuality
    val crossfadeSeconds get() = store.crossfadeSeconds
    val smartFadeEnabled get() = player().smartFadeEnabled
    val automixPerformanceMode get() = store.automixPerformanceMode
    val skipSilence get() = store.skipSilence
    val dolbyAtmos get() = store.dolbyAtmos
    val spatialAudio get() = store.spatialAudio
    val directSourceStream get() = store.directSourceStream
    val convertForLimitedDac get() = store.convertForLimitedDac
    val outputPcmMode get() = store.outputPcmMode
    val bitPerfectMode get() = store.bitPerfectMode
    val usbAllowFixedVolume get() = store.usbAllowFixedVolume
    val audioSessionId get() = store.audioSessionId
    val loudnessNormalization get() = store.loudnessNormalization
    val loudnessOffOnSpeaker get() = store.loudnessOffOnSpeaker
    val audioCacheLimitBytes get() = store.audioCacheLimitBytes
    val lastfmEnabled get() = store.lastfmEnabled
    val lastfmScrobbleEnabled get() = store.lastfmScrobbleEnabled
    val lastfmNowPlaying get() = store.lastfmNowPlaying
    val lastfmUsername get() = store.lastfmUsername
    val lastfmSessionKey get() = store.lastfmSessionKey
    val lastfmApiKey get() = store.lastfmApiKey
    val lastfmSecret get() = store.lastfmSecret
    val listenBrainzEnabled get() = store.listenBrainzEnabled
    val listenBrainzToken get() = store.listenBrainzToken
    val scrobbleMinDuration get() = store.scrobbleMinDuration
    val scrobbleDelayPercent get() = store.scrobbleDelayPercent
    val scrobbleDelaySeconds get() = store.scrobbleDelaySeconds
    val wifiOnlyDownloads get() = store.wifiOnlyDownloads
    val exportDownloads get() = store.exportDownloads
    val syncDownloadedPlaylists get() = store.syncDownloadedPlaylists
    val downloadLikedSongs get() = store.downloadLikedSongs
    val showCacheFolder get() = store.showCacheFolder
    val replayGenres get() = store.replayGenres
    val filterNonMusicAudio get() = store.filterNonMusicAudio
    val localMusicFolderUri get() = store.localMusicFolderUri
    val stopOnTaskRemoved get() = store.stopOnTaskRemoved
    val dontRepeatSuggestions get() = store.dontRepeatSuggestions
    val preferMusicOnly get() = store.preferMusicOnly
    val hideRecents get() = store.hideRecents
    val hideHomeVideos get() = store.hideHomeVideos
    val hideTopPicks get() = store.hideTopPicks
    val hideHomeMoods get() = store.hideHomeMoods
    val squareVideoThumbnails get() = store.squareVideoThumbnails
    val smartVersionAlignment get() = store.smartVersionAlignment
    val highPerformanceMode get() = store.highPerformanceMode
    val performanceRefreshRate get() = store.performanceRefreshRate
    val hideSongStatus get() = player().hideSongStatus
    val hideLyricsPreview get() = player().hideLyricsPreview
    val hideVolumeBar get() = player().hideVolumeBar
    val hideStatusBarInPlayer get() = player().hideStatusBar
    val showQueueHistory get() = player().showQueueHistory
    val showTotalDuration get() = player().showTotalDuration
    val fullBleedArtwork get() = player().fullBleedArtwork
    val playerTheme get() = player().playerTheme
    val lyricsBlur get() = player().lyricsBlur
    val syncedLyrics get() = player().syncedLyrics
    val translationLanguage get() = player().translationLanguage
    val showNerdStats get() = player().showNerdStats
    val showBestPart get() = player().showBestPart
    val showListenTogetherButton get() = player().showListenTogetherButton
    val autoMixArtwork get() = player().autoMixArtwork

    fun setSleepTimerFadeOut(value: Boolean) { store.sleepTimerFadeOut.value = value }
    fun setSpotifySpdcToken(value: String) { store.spotifySpdcToken.value = value }
    fun setLiquidGlass(value: Boolean) { store.liquidGlass.value = value }
    fun setGlassPerformance(value: Boolean) { store.glassPerformance.value = value }
    fun setProgressiveBlur(value: Boolean) { store.progressiveBlur.value = value }
    fun setAppFont(value: AppFont) { store.appFont.value = value }
    fun setThemeMode(value: ThemeMode) { store.themeMode.value = value }
    fun setAudioQualityWifi(value: AudioQuality) { player().audioQualityWifi.value = value }
    fun setAudioQualityCellular(value: AudioQuality) { player().audioQualityCellular.value = value }
    fun setDownloadQuality(value: DownloadQuality) { store.downloadQuality.value = value }
    fun setCrossfadeSeconds(value: Int) { store.setCrossfadeSeconds(value) }
    fun setAutomixPerformanceMode(value: AutomixPerformanceMode) { store.automixPerformanceMode.value = value }
    fun setSkipSilence(value: Boolean) { store.skipSilence.value = value }
    fun setDolbyAtmos(value: Boolean) { store.dolbyAtmos.value = value }
    fun setSpatialAudio(value: Boolean) { store.spatialAudio.value = value }
    fun setDirectSourceStream(value: Boolean) { store.directSourceStream.value = value }
    fun setConvertForLimitedDac(value: Boolean) { store.convertForLimitedDac.value = value }
    fun setOutputPcmMode(value: OutputPcmMode) { store.outputPcmMode.value = value }
    fun setBitPerfectMode(value: BitPerfectMode) { store.bitPerfectMode.value = value }
    fun setUsbAllowFixedVolume(value: Boolean) { store.usbAllowFixedVolume.value = value }
    fun setLoudnessNormalization(value: Boolean) { store.setLoudnessNormalization(value) }
    fun setLoudnessOffOnSpeaker(value: Boolean) { store.loudnessOffOnSpeaker.value = value }
    fun setAudioCacheLimitBytes(value: Long) { store.audioCacheLimitBytes.value = value }
    fun setLastfmEnabled(value: Boolean) { store.lastfmEnabled.value = value }
    fun setLastfmScrobbleEnabled(value: Boolean) { store.lastfmScrobbleEnabled.value = value }
    fun setLastfmNowPlaying(value: Boolean) { store.lastfmNowPlaying.value = value }
    fun setLastfmUsername(value: String) { store.lastfmUsername.value = value }
    fun setLastfmSessionKey(value: String) { store.lastfmSessionKey.value = value }
    fun setLastfmApiKey(value: String) { store.lastfmApiKey.value = value }
    fun setLastfmSecret(value: String) { store.lastfmSecret.value = value }
    fun setListenBrainzEnabled(value: Boolean) { store.listenBrainzEnabled.value = value }
    fun setListenBrainzToken(value: String) { store.listenBrainzToken.value = value }
    fun setScrobbleMinDuration(value: Int) { store.scrobbleMinDuration.value = value }
    fun setScrobbleDelayPercent(value: Float) { store.scrobbleDelayPercent.value = value }
    fun setScrobbleDelaySeconds(value: Int) { store.scrobbleDelaySeconds.value = value }
    fun setWifiOnlyDownloads(value: Boolean) { store.wifiOnlyDownloads.value = value }
    fun setExportDownloads(value: Boolean) { store.exportDownloads.value = value }
    fun setSyncDownloadedPlaylists(value: Boolean) { store.syncDownloadedPlaylists.value = value }
    fun setDownloadLikedSongs(value: Boolean) { store.downloadLikedSongs.value = value }
    fun setShowCacheFolder(value: Boolean) { store.showCacheFolder.value = value }
    fun setReplayGenres(value: Boolean) { store.replayGenres.value = value }
    fun setFilterNonMusicAudio(value: Boolean) { store.filterNonMusicAudio.value = value }
    fun setLocalMusicFolderUri(value: String) { store.localMusicFolderUri.value = value }
    fun setStopOnTaskRemoved(value: Boolean) { store.stopOnTaskRemoved.value = value }
    fun setDontRepeatSuggestions(value: Boolean) { store.dontRepeatSuggestions.value = value }
    fun setPreferMusicOnly(value: Boolean) { store.preferMusicOnly.value = value }
    fun setHideRecents(value: Boolean) { store.hideRecents.value = value }
    fun setHideHomeVideos(value: Boolean) { store.hideHomeVideos.value = value }
    fun setHideTopPicks(value: Boolean) { store.hideTopPicks.value = value }
    fun setHideHomeMoods(value: Boolean) { store.hideHomeMoods.value = value }
    fun setSquareVideoThumbnails(value: Boolean) { store.squareVideoThumbnails.value = value }
    fun setSmartVersionAlignment(value: Boolean) { store.smartVersionAlignment.value = value }
    fun setHighPerformanceMode(value: Boolean) { store.highPerformanceMode.value = value }
    fun setPerformanceRefreshRate(value: Int) { store.performanceRefreshRate.value = value }
    fun setHideSongStatus(value: Boolean) { player().hideSongStatus.value = value }
    fun setHideLyricsPreview(value: Boolean) { player().hideLyricsPreview.value = value }
    fun setHideVolumeBar(value: Boolean) { player().hideVolumeBar.value = value }
    fun setHideStatusBarInPlayer(value: Boolean) { player().hideStatusBar.value = value }
    fun setShowQueueHistory(value: Boolean) { player().showQueueHistory.value = value }
    fun setShowTotalDuration(value: Boolean) { player().showTotalDuration.value = value }
    fun setFullBleedArtwork(value: Boolean) { player().fullBleedArtwork.value = value }
    fun setFullBleedDetailArtwork(value: Boolean) { store.fullBleedDetailArtwork.value = value }
    fun setPlayerTheme(value: PlayerTheme) { player().playerTheme.value = value }
    fun setLyricsBlur(value: Boolean) { player().lyricsBlur.value = value }
    fun setSyncedLyrics(value: Boolean) { player().syncedLyrics.value = value }
    fun setTranslationLanguage(value: String) { player().translationLanguage.value = value }
    fun setShowNerdStats(value: Boolean) { player().showNerdStats.value = value }
    fun setShowBestPart(value: Boolean) { player().showBestPart.value = value }
    fun setShowListenTogetherButton(value: Boolean) { player().showListenTogetherButton.value = value }
    fun setSmartFadeEnabled(value: Boolean) { player().smartFadeEnabled.value = value }
    fun setSignatureApiEnabled(value: Boolean) { store.signatureApiEnabled.value = value }
    fun setSignatureApiUrl(value: String) { store.signatureApiUrl.value = value }
    fun setSwipeToPlayNext(value: Boolean) { AppUi.host.swipeToPlayNext.value = value }
    fun setReduceAnimation(value: Boolean) { player().reduceAnimation.value = value }
    fun setReduceDynamicBlur(value: Boolean) { player().reduceDynamicBlur.value = value }
    fun setDisableBlendEffects(value: Boolean) { player().disableBlendEffects.value = value }

    private fun player() = PlayerPlatform.host.settings as MusicPlayerSettings

    private class Store(context: Context) {
        private val app = context.applicationContext
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val liquidGlass = persisted("liquidGlass", false)
        val glassPerformance = persisted("glassPerformance", false)
        val progressiveBlur = persisted("progressiveBlur", false)
        val sleepTimerFadeOut = persisted("sleepTimerFadeOut", true)
        val spotifySpdcToken = persistedString("spotifySpdcToken", "")
        val signatureApiEnabled = persisted("signatureApiEnabled", false)
        val signatureApiUrl = persistedString("signatureApiUrl", "")
        val fullBleedDetailArtwork = persisted("fullBleedDetailArtwork", false)
        val appFont = persistedEnum("appFont", AppFont.DEFAULT)
        val themeMode = persistedEnum("themeMode", ThemeMode.SYSTEM)
        val downloadQuality = persistedEnum("downloadQuality", DownloadQuality.LOSSLESS)
        val crossfadeSeconds = persistedInt("crossfadeSeconds", 0)
        val automixPerformanceMode = persistedEnum("automixPerformanceMode", AutomixPerformanceMode.BALANCED)
        val skipSilence = persisted("skipSilence", false)
        val dolbyAtmos = persisted("dolbyAtmos", true)
        val spatialAudio = persisted("spatialAudio", false)
        val directSourceStream = persisted("directSourceStream", false)
        val convertForLimitedDac = persisted("convertForLimitedDac", false)
        val outputPcmMode = persistedEnum("outputPcmMode", OutputPcmMode.PCM_16)
        val bitPerfectMode = persistedEnum("bitPerfectMode", BitPerfectMode.OFF)
        val usbAllowFixedVolume = persisted("usbAllowFixedVolume", false)
        val audioSessionId = persistedInt("audioSessionId", 0)
        val loudnessNormalization = persisted("loudnessNormalization", true)
        val loudnessOffOnSpeaker = persisted("loudnessOffOnSpeaker", true)
        val audioCacheLimitBytes = persistedLong("audioCacheLimitBytes", DEFAULT_CACHE_LIMIT_BYTES)
        val lastfmEnabled = persisted("lastfmEnabled", false)
        val lastfmScrobbleEnabled = persisted("lastfmScrobbleEnabled", false)
        val lastfmNowPlaying = persisted("lastfmNowPlaying", false)
        val lastfmUsername = persistedString("lastfmUsername", "")
        val lastfmSessionKey = persistedString("lastfmSessionKey", "")
        val lastfmApiKey = persistedString("lastfmApiKey", BuildConfig.LASTFM_API_KEY)
        val lastfmSecret = persistedString("lastfmSecret", BuildConfig.LASTFM_API_SECRET)
        val listenBrainzEnabled = persisted("listenBrainzEnabled", false)
        val listenBrainzToken = persistedString("listenBrainzToken", "")
        val scrobbleMinDuration = persistedInt("scrobbleMinDuration", 30)
        val scrobbleDelayPercent = persistedFloat("scrobbleDelayPercent", 0.5f)
        val scrobbleDelaySeconds = persistedInt("scrobbleDelaySeconds", 180)
        val wifiOnlyDownloads = persisted("wifiOnlyDownloads", true)
        val exportDownloads = persisted("exportDownloads", false)
        val syncDownloadedPlaylists = persisted("syncDownloadedPlaylists", false)
        val downloadLikedSongs = persisted("downloadLikedSongs", false)
        val showCacheFolder = persisted("showCacheFolder", false)
        val replayGenres = persisted("replayGenres", true)
        val filterNonMusicAudio = persisted("filterNonMusicAudio", true)
        val localMusicFolderUri = persistedString("localMusicFolderUri", "")
        val stopOnTaskRemoved = persisted("stopOnTaskRemoved", true)
        val dontRepeatSuggestions = persisted("dontRepeatSuggestions", false)
        val preferMusicOnly = persisted("preferMusicOnly", false)
        val hideRecents = persisted("hideRecents", false)
        val hideHomeVideos = persisted("hideHomeVideos", false)
        val hideTopPicks = persisted("hideTopPicks", false)
        val hideHomeMoods = persisted("hideHomeMoods", false)
        val squareVideoThumbnails = persisted("squareVideoThumbnails", false)
        val smartVersionAlignment = persisted("smartVersionAlignment", true)
        val highPerformanceMode = persisted("highPerformanceMode", false)
        val performanceRefreshRate = persistedInt("performanceRefreshRate", 120)

        fun setCrossfadeSeconds(value: Int) {
            crossfadeSeconds.value = value
            scope.launch { PlaybackPreferences(app).setCrossfadeSeconds(value) }
        }

        fun setLoudnessNormalization(value: Boolean) {
            loudnessNormalization.value = value
            scope.launch { NormalizationPreferences(app).update { it.copy(enabled = value) } }
        }

        private fun persisted(name: String, default: Boolean): MutableStateFlow<Boolean> {
            val flow = MutableStateFlow(default)
            val key = booleanPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value } }
            }
            return flow
        }

        private fun persistedInt(name: String, default: Int): MutableStateFlow<Int> {
            val flow = MutableStateFlow(default)
            val key = intPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value } }
            }
            return flow
        }

        private fun persistedLong(name: String, default: Long): MutableStateFlow<Long> {
            val flow = MutableStateFlow(default)
            val key = longPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value } }
            }
            return flow
        }

        private fun persistedFloat(name: String, default: Float): MutableStateFlow<Float> {
            val flow = MutableStateFlow(default)
            val key = floatPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value } }
            }
            return flow
        }

        private fun persistedString(name: String, default: String): MutableStateFlow<String> {
            val flow = MutableStateFlow(default)
            val key = stringPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value } }
            }
            return flow
        }

        private inline fun <reified T : Enum<T>> persistedEnum(name: String, default: T): MutableStateFlow<T> {
            val flow = MutableStateFlow(default)
            val key = stringPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key]
                    ?.let { saved -> enumValues<T>().firstOrNull { it.name == saved } } ?: default
                flow.drop(1).collect { value -> app.bitChordAppDataStore.edit { it[key] = value.name } }
            }
            return flow
        }
    }
}
