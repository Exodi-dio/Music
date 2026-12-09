package me.misa198.airmedy.update

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Keeps an APK download alive after the update window or app leaves the foreground. */
internal class AppUpdateDownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var downloadJob: kotlinx.coroutines.Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        AppUpdateNotifications.createChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (downloadJob?.isActive == true) return START_NOT_STICKY
        val version = intent?.getStringExtra(ExtraVersion)?.takeIf(String::isNotBlank) ?: return START_NOT_STICKY
        val url = intent.getStringExtra(ExtraUrl)?.takeIf(String::isNotBlank) ?: return START_NOT_STICKY
        AppUpdateNotifications.showProgress(this, version, 0L, 0L)
        startForeground(NotificationId, android.app.Notification.Builder(this, "app_update_downloads")
            .setSmallIcon(me.misa198.airmedy.R.drawable.apple_music_monochrome)
            .setContentTitle("Downloading Tune update")
            .setContentText(version)
            .setOngoing(true)
            .build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        downloadJob = scope.launch {
            try {
                val file = AppUpdateDownloader(applicationContext).download(AppUpdate(version, "", url)) { downloaded, total ->
                    AppUpdateDownloadCoordinator.publishProgress(downloaded, total)
                    AppUpdateNotifications.showProgress(applicationContext, version, downloaded, total)
                }
                AppUpdateDownloadCoordinator.complete(applicationContext, file, version)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                AppUpdateDownloadCoordinator.publishFailure(error.message ?: "Download failed")
            } finally {
                AppUpdateNotifications.cancelProgress(applicationContext)
                stopForeground(STOP_FOREGROUND_DETACH)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        downloadJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ActionDownload = "me.misa198.airmedy.update.DOWNLOAD"
        const val ExtraVersion = "version"
        const val ExtraUrl = "url"
        private const val NotificationId = 24017
    }
}
