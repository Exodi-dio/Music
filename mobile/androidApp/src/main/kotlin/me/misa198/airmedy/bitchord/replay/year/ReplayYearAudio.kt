package me.misa198.airmedy.bitchord.replay.year

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.player.FfmpegDecoder

/** Two isolated native decks for Replay Year clips; no queue/history side effects. */
class YearClipPlayer(private val context: Context, private val scope: CoroutineScope) {
    class Clip(val key: String, val startMs: Long, val source: String)
    private class Deck(val player: FfmpegDecoder) {
        var key: String? = null
        var fade: Job? = null
        var volume: Float = 0f
    }

    private val decks = Array(2) { Deck(FfmpegDecoder()) }
    private var live = 0
    private var held = false

    var muted: Boolean = false
        set(value) {
            field = value
            val deck = decks[live]
            if (deck.key != null) fade(deck, if (value) 0f else 1f, MUTE_FADE_MS)
        }

    fun clipFor(song: Song, startMs: Long): Clip? {
        val source = song.localUri?.takeIf(String::isNotBlank) ?: return null
        return Clip("${song.videoId}@$startMs", startMs, source)
    }

    fun prime(clip: Clip?) {
        if (clip == null || decks[live].key == clip.key) return
        val deck = decks[1 - live]
        if (deck.key == clip.key) return
        val fading = deck.fade
        scope.launch {
            fading?.join()
            if (decks[live] !== deck && deck.key != clip.key) load(deck, clip)
        }
    }

    fun play(clip: Clip?) {
        val current = decks[live]
        if (clip != null && current.key == clip.key) {
            if (!held) current.player.play()
            return
        }
        stop(current, FADE_OUT_MS)
        if (clip == null) return
        val next = decks[1 - live]
        if (next.key != clip.key) load(next, clip)
        live = 1 - live
        next.player.setFocusGain(0f)
        next.volume = 0f
        if (!held) next.player.play()
        fade(next, if (muted) 0f else 1f, FADE_IN_MS)
    }

    fun hold(holding: Boolean) {
        if (held == holding) return
        held = holding
        val deck = decks[live]
        if (deck.key == null) return
        if (holding) deck.player.pause() else deck.player.play()
    }

    fun release() {
        val after = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        decks.forEach { deck ->
            deck.fade?.cancel()
            val player = deck.player
            after.launch {
                try {
                    ramp(deck, 0f, FADE_OUT_MS)
                } finally {
                    player.close()
                }
            }
        }
    }

    private fun load(deck: Deck, clip: Clip) {
        deck.fade?.cancel()
        deck.player.stop()
        deck.player.prepare(context, clip.source)
        deck.player.seekTo(clip.startMs)
        deck.player.setFocusGain(0f)
        deck.volume = 0f
        deck.key = clip.key
    }

    private fun stop(deck: Deck, millis: Long) {
        if (deck.key == null) return
        deck.fade?.cancel()
        deck.fade = scope.launch {
            ramp(deck, 0f, millis)
            deck.player.pause()
            deck.player.stop()
            deck.key = null
        }
    }

    private fun fade(deck: Deck, to: Float, millis: Long) {
        deck.fade?.cancel()
        deck.fade = scope.launch { ramp(deck, to, millis) }
    }

    private suspend fun ramp(deck: Deck, to: Float, millis: Long) {
        val from = deck.volume
        val steps = (millis / STEP_MS).coerceAtLeast(1)
        for (i in 1..steps) {
            delay(STEP_MS)
            val t = i.toFloat() / steps
            val eased = if (to > from) kotlin.math.sqrt(t) else t * t
            deck.volume = from + (to - from) * eased
            deck.player.setFocusGain(deck.volume)
        }
        deck.volume = to
        deck.player.setFocusGain(to)
    }

    private companion object {
        const val FADE_IN_MS = 500L
        const val FADE_OUT_MS = 420L
        const val MUTE_FADE_MS = 200L
        const val STEP_MS = 16L
    }
}
