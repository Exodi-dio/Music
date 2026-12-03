package me.misa198.airmedy.bitchord.replay.year

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.player.FfmpegDecoder

/** Latest-prepare-wins gate, shared with host tests for rapid transitions/close. */
internal class YearDeckLoadGate {
    private var generation = 0L
    fun next(): Long = ++generation
    fun isCurrent(token: Long): Boolean = token == generation
}

/** Two isolated native decks for Replay Year clips; no queue/history side effects. */
class YearClipPlayer(private val context: Context, private val scope: CoroutineScope) {
    class Clip(val key: String, val startMs: Long, val source: String)
    private class Deck(val player: FfmpegDecoder) {
        var key: String? = null
        var fade: Job? = null
        var preparing: Job? = null
        var volume: Float = 0f
        val loadGate = YearDeckLoadGate()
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
        val previous = deck.preparing
        scope.launch {
            previous?.join()
            if (deck.key != clip.key) load(deck, clip)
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
        scope.launch {
            next.preparing?.join()
            if (next.key != clip.key || decks[live] !== next) return@launch
            next.player.setFocusGain(0f)
            next.volume = 0f
            if (!held) next.player.play()
            fade(next, if (muted) 0f else 1f, FADE_IN_MS)
        }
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
            deck.loadGate.next()
            deck.fade?.cancel()
            after.launch {
                // Native prepare cannot be interrupted mid-call. Wait for it to
                // return, then close only after the stale publication is blocked.
                deck.preparing?.join()
                ramp(deck, 0f, FADE_OUT_MS)
                deck.player.close()
            }
        }
    }

    private fun load(deck: Deck, clip: Clip) {
        val token = deck.loadGate.next()
        val previous = deck.preparing
        deck.preparing = scope.launch(Dispatchers.IO) {
            previous?.join()
            if (!deck.loadGate.isCurrent(token)) return@launch
            try {
                deck.player.prepare(context, clip.source)
                deck.player.seekTo(clip.startMs)
                withContext(Dispatchers.Main.immediate) {
                    if (!deck.loadGate.isCurrent(token)) return@withContext
                    deck.player.setFocusGain(0f)
                    deck.volume = 0f
                    deck.key = clip.key
                }
            } catch (_: Exception) {
                // Provider/decoder failure leaves this deck unpublished and silent.
            }
        }
    }

    private fun stop(deck: Deck, millis: Long) {
        deck.loadGate.next()
        deck.preparing?.cancel()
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
