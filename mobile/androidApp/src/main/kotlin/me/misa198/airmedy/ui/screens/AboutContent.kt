package me.misa198.airmedy.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.misa198.airmedy.BuildConfig
import me.misa198.airmedy.R
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListDividerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.HeroCard
import me.misa198.airmedy.ui.theme.LocalAirmedyColors
import me.misa198.airmedy.update.AppUpdateCheckStatus

private const val MusicGithubUrl = "https://github.com/Exodi-dio/Music"
private const val MusicLicenseUrl = "https://github.com/Exodi-dio/Music/blob/main/LICENSE"
private const val MusicNoticesUrl = "https://github.com/Exodi-dio/Music/blob/main/NOTICES"

@Composable
internal fun AboutContent(
    onOpenExternalUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
    updateCheckState: AppUpdateCheckStatus = AppUpdateCheckStatus.Idle,
    onCheckUpdates: () -> Unit = {},
) {
    val colors = LocalAirmedyColors.current
    val updateStatus = when (updateCheckState) {
        AppUpdateCheckStatus.Checking -> stringResource(R.string.app_update_checking)
        AppUpdateCheckStatus.UpToDate -> stringResource(R.string.app_update_up_to_date)
        AppUpdateCheckStatus.Failed -> stringResource(R.string.app_update_check_failed)
        AppUpdateCheckStatus.Idle -> null
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing),
    ) {
        HeroCard(
            title = stringResource(R.string.app_name),
            description = stringResource(R.string.about_description),
        ) {
            Image(
                painter = painterResource(R.drawable.apple_music),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
            )
        }
        ActionList(
            items = listOf(
                ActionListItem(
                    labelRes = R.string.about_version,
                    trailingContent = {
                        Text(
                            text = BuildConfig.VERSION_NAME,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textMuted,
                        )
                    },
                ),
                ActionListItem(
                    labelRes = R.string.about_check_updates,
                    onClick = onCheckUpdates,
                    trailingContent = updateStatus?.let { status ->
                        {
                            Text(
                                text = status,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted,
                            )
                        }
                    },
                ),
                ActionListItem(
                    labelRes = R.string.about_github,
                    onClick = { onOpenExternalUrl(MusicGithubUrl) },
                ),
                ActionListItem(
                    labelRes = R.string.about_license,
                    onClick = { onOpenExternalUrl(MusicLicenseUrl) },
                ),
                ActionListItem(
                    labelRes = R.string.about_third_party_licenses,
                    onClick = { onOpenExternalUrl(MusicNoticesUrl) },
                ),
            ),
            containerStyle = ActionListContainerStyle.Card,
            dividerStyle = ActionListDividerStyle.FullWidth,
        )
    }
}
