package me.misa198.airmedy.bitchord.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.icons.SfIcons
import me.misa198.airmedy.bitchord.settings.AppSettings

/** Drive is optional and unconfigured in Music, so the settings row says Off. */
internal object DriveBackup {
    data class State(
        val account: String? = null,
        val needsSignIn: Boolean = false,
        val needsDevice: Boolean = false,
        val frequency: BackupFrequency = BackupFrequency.OFF,
    )

    val settings = MutableStateFlow(State())
}

internal enum class BackupFrequency {
    OFF, DAILY, WEEKLY, MONTHLY;

    fun label(): String = when (this) {
        OFF -> "Off"
        DAILY -> "Daily"
        WEEKLY -> "Weekly"
        MONTHLY -> "Monthly"
    }
}

@Composable
internal fun DriveBackupSettingsRow(title: String, onClick: () -> Unit) {
    val settings by DriveBackup.settings.collectAsStateWithLifecycle()
    SettingsRow(
        icon = SfIcons.Cloud,
        title = title,
        subtitle = "Back up this device’s settings and search history",
        value = when {
            settings.account == null -> "Off"
            settings.needsSignIn -> "Sign in again"
            settings.needsDevice -> "Device not set"
            else -> settings.frequency.label()
        },
        onClick = onClick,
    )
}
