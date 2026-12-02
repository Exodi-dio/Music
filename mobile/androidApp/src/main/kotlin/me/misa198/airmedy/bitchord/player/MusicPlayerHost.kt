package me.misa198.airmedy.bitchord.player

import android.content.Context
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.misa198.airmedy.bitchord.canvas.CanvasArtwork
import me.misa198.airmedy.bitchord.canvas.CanvasCache
import me.misa198.airmedy.bitchord.canvas.CanvasRepository
import me.misa198.airmedy.bitchord.lyrics.LyricLine
import me.misa198.airmedy.bitchord.lyrics.LyricsTranslation
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.playback.AudioRouting
import me.misa198.airmedy.bitchord.playback.AutoMixVisualFeed
import me.misa198.airmedy.bitchord.settings.MusicPlayerSettings

/** Android host boundary for the unmodified BitChord player implementation. */
internal class MusicPlayerHost(
    context: Context,
    override val settings: MusicPlayerSettings,
) : PlayerHost {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())

    init {
        LyricsTranslation.cacheDir = File(app.cacheDir, "lyrics_translation").apply { mkdirs() }
        CanvasCache.init(app)
    }

    override val autoMixVisualState get() = AutoMixVisualFeed.state

    override fun onAutoMixScrubIntent() = AutoMixVisualFeed.cancel()

    @Composable
    override fun autoMixIncomingReveal(
        eased: () -> Float,
        reducedMotion: () -> Boolean,
        generation: Long,
        blur: Boolean,
    ): Modifier = androidAutoMixIncomingReveal(eased, reducedMotion, generation, blur)

    override val supportsAutoMixCanvas: Boolean get() = true

    override fun cachedCanvas(song: Song): CanvasArtwork? = CanvasRepository.cached(song)

    override suspend fun canvasFor(song: Song): CanvasArtwork? = CanvasRepository.canvasFor(song)

    @Composable
    override fun CanvasVideo(spec: CanvasVideoSpec, modifier: Modifier) = AndroidCanvasVideo(spec, modifier)

    @Composable
    override fun rememberRemoteArtworkUrl(song: Song?): String? = song?.thumbnailUrl

    override val volume: SystemVolume by lazy { MusicStreamVolume(app) }

    @Composable
    override fun rememberAudioOutputs(): List<AudioOutputDevice> = rememberAndroidAudioOutputs()

    @Composable
    override fun rememberOutputPicker(onOpen: () -> Unit): () -> Unit = rememberAndroidOutputPicker(onOpen)

    override fun selectAudioOutput(id: Int?) = AudioRouting.select(id)

    override val outputFormat = MutableStateFlow(OutputFormatUi())

    override val party = MutableStateFlow(PartyUi())

    override suspend fun translateLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsTranslationResult = when (val result = LyricsTranslation.translate(trackId, lines, targetLanguageTag)) {
        is LyricsTranslation.Result.Translated -> LyricsTranslationResult.Translated(result.lines)
        is LyricsTranslation.Result.SameLanguage -> LyricsTranslationResult.SameLanguage(result.language)
        LyricsTranslation.Result.Unavailable -> LyricsTranslationResult.Unavailable
    }

    override suspend fun romanizeLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsRomanizationResult = when (val result = LyricsTranslation.romanize(trackId, lines, targetLanguageTag)) {
        is LyricsTranslation.RomanizationResult.Romanized -> LyricsRomanizationResult.Romanized(result.lines)
        LyricsTranslation.RomanizationResult.AlreadyRomanized -> LyricsRomanizationResult.AlreadyRomanized
        LyricsTranslation.RomanizationResult.Unavailable -> LyricsRomanizationResult.Unavailable
    }

    override fun showMessage(message: String) {
        main.post { Toast.makeText(app, message, Toast.LENGTH_SHORT).show() }
    }

    @Composable
    override fun AudioPipelineDialog(hazeState: HazeState, isPlaying: Boolean, onDismiss: () -> Unit) = Unit
}

/** BitChord's music-stream volume behavior, including hardware-key updates. */
private class MusicStreamVolume(context: Context) : SystemVolume {
    private val manager = context.getSystemService(AudioManager::class.java)
    private val mutableLevel = MutableStateFlow(read())
    override val level: StateFlow<Float> = mutableLevel.asStateFlow()

    init {
        context.contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) = refresh()
            },
        )
    }

    private fun max(): Int = manager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15

    private fun read(): Float = (manager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0).toFloat() / max()

    override fun set(level: Float) {
        manager?.setStreamVolume(AudioManager.STREAM_MUSIC, (level * max()).roundToInt(), 0)
    }

    override fun refresh() {
        mutableLevel.value = read()
    }
}
