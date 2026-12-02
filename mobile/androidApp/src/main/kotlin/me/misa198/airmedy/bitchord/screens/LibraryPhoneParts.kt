package me.misa198.airmedy.bitchord.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.ui.graphics.vector.ImageVector

const val SPOTIFY_BROWSE_ID = "app:spotify"
const val CACHE_FOLDER_BROWSE_ID = "local:cache"

/** The device-folder glyph used by Library and Detail placeholders. */
fun deviceFolderIcon(browseId: String): ImageVector? = when (browseId) {
    "local:downloads" -> Icons.Rounded.Download
    "local:all" -> Icons.Rounded.Folder
    CACHE_FOLDER_BROWSE_ID -> Icons.Rounded.Storage
    "webdav" -> Icons.Rounded.Cloud
    "smb" -> Icons.Rounded.Lan
    else -> null
}
