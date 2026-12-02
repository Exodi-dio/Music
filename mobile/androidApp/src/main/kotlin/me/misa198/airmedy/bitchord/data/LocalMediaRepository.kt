package me.misa198.airmedy.bitchord.data

import me.misa198.airmedy.local.localFolderLabel

/** Local SAF labels used by BitChord's Local Music settings. */
object LocalMediaRepository {
    fun selectedFolderLabel(treeUri: String): String =
        if (treeUri.isBlank()) "All device folders" else localFolderLabel(treeUri)
}
