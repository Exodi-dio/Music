package me.misa198.airmedy.bitchord.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.icons.SfIcons
import me.misa198.airmedy.bitchord.wear.WatchAppStatus
import me.misa198.airmedy.bitchord.wear.WatchInstaller

@Composable
internal fun WearOsSettingsRow(onClick: () -> Unit) {
    val context = LocalContext.current
    val watches by WatchInstaller.watches.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { WatchInstaller.refresh(context) }
    val list = watches.orEmpty()
    SettingsRow(
        icon = SfIcons.Watch,
        title = stringResource(R.string.bitchord_android_wear_os_section),
        value = when {
            watches == null -> null
            list.isEmpty() -> stringResource(R.string.bitchord_android_wear_os_value_none)
            list.any { it.status == WatchAppStatus.UPDATE_AVAILABLE } -> stringResource(R.string.bitchord_android_wear_os_update_available)
            list.any { it.status == WatchAppStatus.NOT_INSTALLED } -> stringResource(R.string.bitchord_android_wear_os_value_not_installed)
            list.all { it.status == WatchAppStatus.UP_TO_DATE } -> stringResource(R.string.bitchord_android_wear_os_value_up_to_date)
            else -> null
        },
        onClick = onClick,
    )
}
