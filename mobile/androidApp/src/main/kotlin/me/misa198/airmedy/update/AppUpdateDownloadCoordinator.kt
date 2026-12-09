package me.misa198.airmedy.update

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Process-wide update download state shared by the dialog, service, and installer. */
internal object AppUpdateDownloadCoordinator {
    private val state = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)
    val downloadState: StateFlow<AppUpdateDownloadState> = state.asStateFlow()

    @Volatile
    private var appInForeground = true

    fun setAppForeground(visible: Boolean) {
        appInForeground = visible
    }

    fun start(context: Context, update: AppUpdate) {
        if (state.value is AppUpdateDownloadState.Downloading) return
        state.value = AppUpdateDownloadState.Downloading(0L, 0L)
        val intent = Intent(context, AppUpdateDownloadService::class.java).apply {
            action = AppUpdateDownloadService.ActionDownload
            putExtra(AppUpdateDownloadService.ExtraVersion, update.version)
            putExtra(AppUpdateDownloadService.ExtraUrl, update.releaseUrl)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun install(context: Context) {
        val file = (state.value as? AppUpdateDownloadState.Downloaded)?.file ?: return
        installDownloadedUpdate(context, file)
    }

    internal fun publishProgress(downloadedBytes: Long, totalBytes: Long) {
        state.value = AppUpdateDownloadState.Downloading(downloadedBytes, totalBytes)
    }

    internal fun publishFailure(message: String) {
        state.value = AppUpdateDownloadState.Failed(message)
    }

    internal fun complete(context: Context, file: java.io.File, version: String) {
        state.value = AppUpdateDownloadState.Downloaded(file)
        if (appInForeground) {
            install(context)
        } else {
            AppUpdateNotifications.showReady(context, file, version)
        }
    }
}
