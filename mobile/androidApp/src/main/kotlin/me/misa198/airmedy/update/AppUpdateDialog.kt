package me.misa198.airmedy.update

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import me.misa198.airmedy.R
import me.misa198.airmedy.ui.components.AirmedyDialog
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

@Composable
internal fun AppUpdateDialog(
    update: AppUpdate,
    downloadState: AppUpdateDownloadState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = LocalAirmedyColors.current
    val confirmLabel: String?
    val onConfirm: () -> Unit
    when (downloadState) {
        AppUpdateDownloadState.Idle -> {
            confirmLabel = stringResource(R.string.app_update_action)
            onConfirm = onDownload
        }
        is AppUpdateDownloadState.Downloading -> {
            confirmLabel = null
            onConfirm = {}
        }
        is AppUpdateDownloadState.Downloaded -> {
            confirmLabel = stringResource(R.string.app_update_install)
            onConfirm = onInstall
        }
        is AppUpdateDownloadState.Failed -> {
            confirmLabel = stringResource(R.string.app_update_retry)
            onConfirm = onDownload
        }
    }
    AirmedyDialog(
        title = stringResource(R.string.app_update_title),
        description = stringResource(R.string.app_update_version, update.version),
        dismissLabel = stringResource(if (downloadState is AppUpdateDownloadState.Downloading) R.string.cancel else R.string.app_update_later),
        onDismiss = onDismiss,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        content = {
            ReleaseNotesMarkdown(
                markdown = update.notes.ifBlank { stringResource(R.string.app_update_no_notes) },
                version = update.version,
                onOpenUrl = onOpenUrl,
            )
            when (val state = downloadState) {
                is AppUpdateDownloadState.Downloading -> {
                    val fraction = if (state.totalBytes > 0L) {
                        (state.downloadedBytes.toFloat() / state.totalBytes.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    if (state.totalBytes > 0L) {
                        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(
                                R.string.app_update_progress,
                                state.downloadedBytes / 1_048_576f,
                                state.totalBytes / 1_048_576f,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(R.string.app_update_progress_unknown, state.downloadedBytes / 1_048_576f),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                }
                is AppUpdateDownloadState.Downloaded -> Text(
                    text = stringResource(R.string.app_update_ready),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMain,
                )
                is AppUpdateDownloadState.Failed -> Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMain,
                )
                AppUpdateDownloadState.Idle -> Unit
            }
        },
    )
}
