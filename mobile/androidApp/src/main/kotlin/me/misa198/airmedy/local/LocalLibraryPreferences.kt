package me.misa198.airmedy.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.localLibraryDataStore by preferencesDataStore(name = "local_library")

internal data class LocalAudioFolder(val treeUri: String)

internal class LocalLibraryPreferences(private val context: Context) {
    val folders: Flow<List<LocalAudioFolder>> = context.localLibraryDataStore.data
        .map { preferences ->
            preferences[FolderTreesKey].orEmpty().sorted().map(::LocalAudioFolder)
        }
        .distinctUntilChanged()

    suspend fun addFolder(treeUri: String) {
        require(treeUri.isNotBlank()) { "Folder URI is blank" }
        context.localLibraryDataStore.edit { preferences ->
            preferences[FolderTreesKey] = preferences[FolderTreesKey].orEmpty() + treeUri
        }
    }

    suspend fun removeFolder(treeUri: String) {
        context.localLibraryDataStore.edit { preferences ->
            preferences[FolderTreesKey] = preferences[FolderTreesKey].orEmpty() - treeUri
        }
    }

    private companion object {
        val FolderTreesKey = stringSetPreferencesKey("audio_folder_trees")
    }
}
