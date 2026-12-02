package me.misa198.airmedy.bitchord.playback

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cache management for Music's artwork, canvas and lyric downloads. */
object AudioCache {
    suspend fun clear(context: Context, onComplete: () -> Unit = {}) = withContext(Dispatchers.IO) {
        listOf("canvas", "lyrics_translation", "profile_crops", "updates").forEach { name ->
            File(context.cacheDir, name).deleteRecursively()
        }
        withContext(Dispatchers.Main) { onComplete() }
    }
}
