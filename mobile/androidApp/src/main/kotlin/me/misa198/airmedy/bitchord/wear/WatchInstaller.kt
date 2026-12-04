package me.misa198.airmedy.bitchord.wear

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

/** Music has no bundled Wear package; BitChord's Wear row is hidden. */
object WatchInstaller {
    val watches = MutableStateFlow<List<WatchEntry>?>(null)

    fun available(context: Context): Boolean = false
    fun refresh(context: Context) { watches.value = emptyList() }
}

data class WatchEntry(val name: String, val status: WatchAppStatus)

enum class WatchAppStatus { NOT_INSTALLED, UPDATE_AVAILABLE, UP_TO_DATE }
