package me.misa198.airmedy.update

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AppUpdateDownloadState {
    data object Idle : AppUpdateDownloadState
    data class Downloading(val downloadedBytes: Long, val totalBytes: Long) : AppUpdateDownloadState
    data class Downloaded(val file: File) : AppUpdateDownloadState
    data class Failed(val message: String) : AppUpdateDownloadState
}

internal enum class AppUpdateCheckStatus { Idle, Checking, UpToDate, Failed }

internal class AppUpdateViewModel(
    private val checker: CheckForAppUpdate,
    private val installedVersion: String,
    private val context: Context? = null,
    private val downloader: AppUpdateDownloader? = context?.let(::AppUpdateDownloader),
    private val logFailure: (Exception) -> Unit,
) : ViewModel() {
    private var started = false
    private var checkJob: Job? = null
    private var downloadJob: Job? = null
    private val pending = MutableStateFlow<AppUpdate?>(null)
    val update = pending.asStateFlow()
    private val download = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)
    val downloadState = download.asStateFlow()
    private val checkStatus = MutableStateFlow(AppUpdateCheckStatus.Idle)
    val checkState = checkStatus.asStateFlow()

    /** Every launch offers a newer release again until it is installed; repeated checks in one launch do not. */
    fun checkOnce() {
        if (started) return
        started = true
        runCheck(includeShown = true, reportStatus = false)
    }

    /** A manual About-page check also finds a release whose automatic notice was dismissed. */
    fun checkNow() {
        if (checkJob?.isActive == true) return
        started = true
        runCheck(includeShown = true, reportStatus = true)
    }

    private fun runCheck(includeShown: Boolean, reportStatus: Boolean) {
        checkJob = viewModelScope.launch {
            if (reportStatus) checkStatus.value = AppUpdateCheckStatus.Checking
            try {
                val release = checker.check(installedVersion, includeShown)
                if (release != null) {
                    checker.markShown(release)
                    pending.value = release
                    if (reportStatus) checkStatus.value = AppUpdateCheckStatus.Idle
                } else if (reportStatus) {
                    checkStatus.value = AppUpdateCheckStatus.UpToDate
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                logFailure(error)
                if (reportStatus) checkStatus.value = AppUpdateCheckStatus.Failed
            }
        }
    }

    fun startDownload() {
        val release = pending.value ?: return
        val updateDownloader = downloader ?: run {
            download.value = AppUpdateDownloadState.Failed("Updates are unavailable on this build")
            return
        }
        if (downloadJob?.isActive == true) return
        download.value = AppUpdateDownloadState.Downloading(0L, 0L)
        downloadJob = viewModelScope.launch {
            try {
                val file = updateDownloader.download(release) { downloaded, total ->
                    download.value = AppUpdateDownloadState.Downloading(downloaded, total)
                }
                download.value = AppUpdateDownloadState.Downloaded(file)
                installDownloaded()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                download.value = AppUpdateDownloadState.Failed(error.message ?: "Download failed")
            }
        }
    }

    fun installDownloaded() {
        val file = (download.value as? AppUpdateDownloadState.Downloaded)?.file ?: return
        val appContext = context ?: run {
            download.value = AppUpdateDownloadState.Failed("Updates are unavailable on this build")
            return
        }
        runCatching { installDownloadedUpdate(appContext, file) }.onFailure { error ->
            download.value = AppUpdateDownloadState.Failed(error.message ?: "Unable to open the installer")
        }
    }

    fun dismiss() {
        downloadJob?.cancel()
        downloadJob = null
        download.value = AppUpdateDownloadState.Idle
        pending.value = null
    }

    class Factory(
        private val context: Context,
        private val checker: CheckForAppUpdate,
        private val installedVersion: String,
        private val logFailure: (Exception) -> Unit,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            check(modelClass.isAssignableFrom(AppUpdateViewModel::class.java))
            return AppUpdateViewModel(
                checker = checker,
                installedVersion = installedVersion,
                context = context,
                logFailure = logFailure,
            ) as T
        }
    }
}
