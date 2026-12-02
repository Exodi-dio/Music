package me.misa198.airmedy.bitchord.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import me.misa198.airmedy.bitchord.model.SearchHistoryEntity

private val Context.bitChordSearchDataStore by preferencesDataStore(name = "bitchord_search")

/** Bounded local search history, independent of any online account. */
internal class MusicSearchHistory(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val key = stringPreferencesKey("history")

    val entries: Flow<List<SearchHistoryEntity>> = context.bitChordSearchDataStore.data.map { preferences ->
        runCatching {
            json.decodeFromString<List<SearchHistoryEntity>>(preferences[key].orEmpty())
        }.getOrDefault(emptyList()).sortedByDescending { it.timestamp }
    }

    suspend fun record(entry: SearchHistoryEntity) {
        context.bitChordSearchDataStore.edit { preferences ->
            val current = runCatching {
                json.decodeFromString<List<SearchHistoryEntity>>(preferences[key].orEmpty())
            }.getOrDefault(emptyList())
            val updated = buildList {
                add(entry.copy(timestamp = System.currentTimeMillis()))
                current.filterNot { it.id == entry.id }.take(29).forEach(::add)
            }
            preferences[key] = json.encodeToString(updated)
        }
    }

    suspend fun remove(id: String) {
        context.bitChordSearchDataStore.edit { preferences ->
            val current = runCatching {
                json.decodeFromString<List<SearchHistoryEntity>>(preferences[key].orEmpty())
            }.getOrDefault(emptyList())
            preferences[key] = json.encodeToString(current.filterNot { it.id == id })
        }
    }

    suspend fun clear() {
        context.bitChordSearchDataStore.edit { it.remove(key) }
    }
}
