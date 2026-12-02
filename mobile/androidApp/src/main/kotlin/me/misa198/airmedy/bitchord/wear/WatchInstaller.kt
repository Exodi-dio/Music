package me.misa198.airmedy.bitchord.wear

import android.content.Context

/** Music has no bundled Wear package; BitChord's Wear row is hidden. */
object WatchInstaller {
    fun available(context: Context): Boolean = false
}
