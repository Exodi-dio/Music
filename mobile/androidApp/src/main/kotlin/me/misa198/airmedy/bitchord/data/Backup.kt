package me.misa198.airmedy.bitchord.data

import android.content.Context
import android.net.Uri
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import me.misa198.airmedy.BuildConfig
import me.misa198.airmedy.bitchord.model.SearchHistoryEntity
import me.misa198.airmedy.bitchord.settings.AppSettings

/** Versioned local backup for Music settings and search history. */
object Backup {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    @Serializable
    private data class BackupFile(
        val app: String = "music",
        val schema: Int = 1,
        val versionName: String,
        val exportedAt: String,
        val themeMode: String,
        val appFont: String,
        val liquidGlass: Boolean,
        val history: List<SearchHistoryEntity>,
    )

    data class Summary(val months: Int, val settings: Int, val from: String, val at: String)

    fun suggestedName(): String =
        "music-backup-${DateTimeFormatter.ofPattern("yyyy-MM-dd").format(Instant.now().atZone(ZoneId.systemDefault()))}.json"

    suspend fun exportTo(context: Context, target: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val history = MusicSearchHistory(context).entries.let { flow ->
                kotlinx.coroutines.flow.first(flow)
            }
            val file = BackupFile(
                versionName = BuildConfig.VERSION_NAME,
                exportedAt = Instant.now().toString(),
                themeMode = AppSettings.themeMode.value.name,
                appFont = AppSettings.appFont.value.name,
                liquidGlass = AppSettings.liquidGlass.value,
                history = history,
            )
            context.contentResolver.openOutputStream(target, "wt")?.use { output ->
                output.write(json.encodeToString(BackupFile.serializer(), file).toByteArray())
                output.flush()
            } ?: error("Couldn't open that file for writing")
            0
        }
    }

    suspend fun importFrom(context: Context, source: Uri): Result<Summary> = withContext(Dispatchers.IO) {
        runCatching {
            val file = context.contentResolver.openInputStream(source)?.use { input ->
                json.decodeFromString(BackupFile.serializer(), input.readBytes().decodeToString())
            } ?: error("Couldn't open that file")
            require(file.app == "music" && file.schema == 1) { "That backup is from another app or schema" }
            AppSettings.setThemeMode(me.misa198.airmedy.bitchord.settings.ThemeMode.valueOf(file.themeMode))
            AppSettings.setAppFont(me.misa198.airmedy.bitchord.theme.AppFont.valueOf(file.appFont))
            AppSettings.setLiquidGlass(file.liquidGlass)
            val history = MusicSearchHistory(context)
            history.clear()
            file.history.forEach(history::record)
            Summary(0, file.history.size + 3, file.versionName, file.exportedAt)
        }
    }
}
