package me.misa198.airmedy.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.io.File
import me.misa198.airmedy.R

internal object AppUpdateNotifications {
    private const val ProgressChannel = "app_update_downloads"
    private const val ReadyChannel = "app_update_ready"
    private const val NotificationId = 24017

    fun showProgress(context: Context, version: String, downloadedBytes: Long, totalBytes: Long) {
        val percent = if (totalBytes > 0L) {
            (downloadedBytes.toDouble() * 100.0 / totalBytes.toDouble()).toInt().coerceIn(0, 100)
        } else {
            -1
        }
        val notification = NotificationCompat.Builder(context, ProgressChannel)
            .setSmallIcon(R.drawable.apple_music_monochrome)
            .setContentTitle("Downloading Tune update")
            .setContentText(if (percent >= 0) "$version · $percent%" else version)
            .setProgress(100, percent.coerceAtLeast(0), percent < 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()
        notify(context, notification)
    }

    fun showReady(context: Context, file: File, version: String) {
        val installIntent = downloadedUpdateIntent(context, file)
        val pendingIntent = PendingIntent.getActivity(
            context,
            version.hashCode(),
            installIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, ReadyChannel)
            .setSmallIcon(R.drawable.apple_music_monochrome)
            .setContentTitle("Install update")
            .setContentText("Tune $version is ready to install")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .build()
        notify(context, notification)
    }

    fun cancelProgress(context: Context) {
        NotificationManagerCompat.from(context).cancel(NotificationId)
    }

    private fun notify(context: Context, notification: android.app.Notification) {
        val manager = NotificationManagerCompat.from(context)
        runCatching {
            if (manager.areNotificationsEnabled()) manager.notify(NotificationId, notification)
        }
    }

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(ProgressChannel, "Tune update downloads", NotificationManager.IMPORTANCE_LOW),
        )
        manager.createNotificationChannel(
            NotificationChannel(ReadyChannel, "Tune updates ready", NotificationManager.IMPORTANCE_HIGH),
        )
    }
}
