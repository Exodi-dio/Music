package me.misa198.airmedy.bitchord.adapter

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.rememberHazeState
import me.misa198.airmedy.SettingsDestinationModel
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.components.ConfirmationAlert
import me.misa198.airmedy.bitchord.components.LyricsSourcesDialog
import me.misa198.airmedy.bitchord.components.TranslationLanguageDialog
import me.misa198.airmedy.bitchord.screens.SettingsCategory
import me.misa198.airmedy.bitchord.screens.SettingsChoiceKind
import me.misa198.airmedy.bitchord.screens.SettingsChoicePage
import me.misa198.airmedy.bitchord.screens.SettingsScreen
import me.misa198.airmedy.bitchord.screens.SignatureApiEditor
import me.misa198.airmedy.bitchord.screens.SpotifyCanvasAuthScreen
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.bitchord.settings.BitPerfectMode
import me.misa198.airmedy.bitchord.theme.BitChordTheme

/** Mounts only BitChord's player-related settings, never its account/library screens. */
@Composable
internal fun BitChordPlayerSettings(
    section: SettingsCategory,
    contentPadding: PaddingValues,
    settings: SettingsDestinationModel,
    onEqualizer: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val font by AppSettings.appFont.collectAsStateWithLifecycle()
    BitChordTheme(darkTheme = dark, font = font) {
        val hazeState = rememberHazeState()
        var choice by remember { mutableStateOf<SettingsChoiceKind?>(null) }
        var showLyricsSources by remember { mutableStateOf(false) }
        var showTranslationLanguage by remember { mutableStateOf(false) }
        var showSignatureApi by remember { mutableStateOf(false) }
        var showSpotifyCanvas by remember { mutableStateOf(false) }
        var confirmBitPerfect by remember { mutableStateOf<BitPerfectMode?>(null) }
        var confirmFixedVolume by remember { mutableStateOf(false) }

        when {
            showSpotifyCanvas -> SpotifyCanvasAuthScreen(onNavigateUp = { showSpotifyCanvas = false })
            choice != null -> SettingsChoicePage(
                choice = choice!!,
                onChosen = { choice = null },
                onConfirmBitPerfect = { confirmBitPerfect = it },
                contentPadding = contentPadding,
            )
            else -> SettingsScreen(
                windowWidth = LocalConfiguration.current.screenWidthDp.dp,
                signedIn = false,
                account = null,
                lastFmStatus = settings.lastFmStatus,
                localLibrary = settings.localLibrary,
                appUpdateCheckState = settings.appUpdateCheckState,
                onCheckAppUpdate = settings.onCheckAppUpdate,
                onOpenExternalUrl = onOpenExternalUrl,
                onAddAudioFolder = settings.onAddAudioFolder,
                onRemoveAudioFolder = settings.onRemoveAudioFolder,
                onReconcileLocalLibrary = settings.onReconcileLocalLibrary,
                onSignIn = {},
                onSignOut = {},
                onAccountScrobbling = {},
                onEqualizer = onEqualizer,
                onOpenReplay = {},
                onDriveBackup = {},
                onLyricsSources = { showLyricsSources = true },
                onTranslationLanguage = { showTranslationLanguage = true },
                onSources = {},
                onListenTogether = {},
                onWearOs = {},
                onSpotifyCanvasAuth = { showSpotifyCanvas = true },
                onAppLanguage = {},
                onEditSignatureApi = { showSignatureApi = true },
                onConfirmBitPerfect = { confirmBitPerfect = it },
                onConfirmFixedVolume = { confirmFixedVolume = true },
                section = section,
                onOpenChoice = { choice = it },
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (showLyricsSources) LyricsSourcesDialog(hazeState = hazeState, onDismiss = { showLyricsSources = false })
        if (showTranslationLanguage) {
            TranslationLanguageDialog(hazeState = hazeState, onDismiss = { showTranslationLanguage = false })
        }
        if (showSignatureApi) SignatureApiEditor(hazeState = hazeState, onDismiss = { showSignatureApi = false })
        confirmBitPerfect?.let { mode ->
            ConfirmationAlert(
                hazeState = hazeState,
                title = stringResource(R.string.bitchord_android_bit_perfect_confirm_title),
                description = stringResource(R.string.bitchord_android_bit_perfect_confirm_message),
                confirmLabel = stringResource(R.string.bitchord_android_enable),
                onConfirm = {
                    AppSettings.setBitPerfectMode(mode)
                    confirmBitPerfect = null
                },
                onDismiss = { confirmBitPerfect = null },
            )
        }
        if (confirmFixedVolume) {
            ConfirmationAlert(
                hazeState = hazeState,
                title = stringResource(R.string.bitchord_android_usb_allow_fixed_volume_confirm_title),
                description = stringResource(R.string.bitchord_android_usb_allow_fixed_volume_confirm_message),
                confirmLabel = stringResource(R.string.bitchord_android_enable),
                onConfirm = {
                    AppSettings.setUsbAllowFixedVolume(true)
                    confirmFixedVolume = false
                },
                onDismiss = { confirmFixedVolume = false },
            )
        }
    }
}
