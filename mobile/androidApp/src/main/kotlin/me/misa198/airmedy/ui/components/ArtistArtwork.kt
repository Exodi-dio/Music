package me.misa198.airmedy.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import me.misa198.airmedy.R
import me.misa198.airmedy.local.ArtistArtworkPreferences

internal data class ArtistArtworkController(
    val paths: Map<String, String>,
    val onChoose: (String) -> Unit,
    val onRemove: (String) -> Unit,
)

/** Shared picker + persistence for artist-list and artist-detail artwork. */
@Composable
internal fun rememberArtistArtwork(): ArtistArtworkController {
    val context = LocalContext.current
    val preferences = remember { ArtistArtworkPreferences(context) }
    val paths by preferences.artwork.collectAsStateWithLifecycle(initialValue = emptyMap())
    val scope = rememberCoroutineScope()
    var pendingArtistId by remember { mutableStateOf<String?>(null) }
    val currentPendingArtistId by rememberUpdatedState(pendingArtistId)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val artistId = currentPendingArtistId
        if (uri != null && artistId != null) {
            scope.launch {
                runCatching { preferences.setArtwork(artistId, uri) }.onFailure {
                    Toast.makeText(context, context.getString(R.string.artist_artwork_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
        pendingArtistId = null
    }
    return ArtistArtworkController(
        paths = paths,
        onChoose = { artistId ->
            pendingArtistId = artistId
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onRemove = { artistId ->
            scope.launch { preferences.clearArtwork(artistId) }
        },
    )
}
