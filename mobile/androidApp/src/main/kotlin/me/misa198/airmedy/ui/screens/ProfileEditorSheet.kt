package me.misa198.airmedy.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.misa198.airmedy.R
import me.misa198.airmedy.local.LocalImages
import me.misa198.airmedy.profile.HomeProfile
import me.misa198.airmedy.ui.components.AirmedyBottomSheet
import me.misa198.airmedy.ui.components.AirmedyTextField
import me.misa198.airmedy.ui.components.AirmedyTextFieldSize
import me.misa198.airmedy.ui.components.MaterialSymbol
import me.misa198.airmedy.ui.components.MaterialSymbols
import me.misa198.airmedy.ui.components.rememberArtworkThumbnail
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

private data class ProfileCropRequest(val uri: Uri, val avatar: Boolean)

@Composable
internal fun ProfileEditorSheet(
    profile: HomeProfile,
    onDismiss: () -> Unit,
    onSave: (String, Uri?, Uri?, Boolean, Boolean, Boolean) -> Unit,
) {
    val colors = LocalAirmedyColors.current
    val context = LocalContext.current
    val cropScope = rememberCoroutineScope()
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var bannerUri by remember { mutableStateOf<Uri?>(null) }
    var cropRequest by remember { mutableStateOf<ProfileCropRequest?>(null) }
    var removeAvatar by remember { mutableStateOf(false) }
    var removeBanner by remember { mutableStateOf(false) }
    var showBanner by remember(profile.bannerEnabled) { mutableStateOf(profile.bannerEnabled) }
    val avatarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cropRequest = ProfileCropRequest(uri, avatar = true)
    }
    val bannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cropRequest = ProfileCropRequest(uri, avatar = false)
    }
    fun chooseAvatar() {
        avatarLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    fun chooseBanner() {
        bannerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    cropRequest?.let { request ->
        ProfileImageCropDialog(
            uri = request.uri,
            aspectRatio = if (request.avatar) 1f else 21f / 10f,
            title = stringResource(if (request.avatar) R.string.profile_crop_avatar else R.string.profile_crop_banner),
            onDismiss = { cropRequest = null },
            onConfirm = { crop ->
                cropRequest = null
                cropScope.launch {
                    val cropped = runCatching {
                        LocalImages.cropToCache(
                            context = context,
                            uri = request.uri,
                            aspectRatio = if (request.avatar) 1f else 21f / 10f,
                            targetWidth = if (request.avatar) 512 else 1600,
                            crop = crop,
                        )
                    }.getOrElse { request.uri }
                    if (request.avatar) {
                        avatarUri = cropped
                        removeAvatar = false
                    } else {
                        bannerUri = cropped
                        removeBanner = false
                    }
                }
            },
        )
    }

    // The name is optional: Music lover is used when it is left blank. Saving
    // must also work when the owner only changes the avatar or banner.
    val valid = true
    AirmedyBottomSheet(
        title = {
            Text(
                text = stringResource(R.string.profile_edit_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textMain,
            )
        },
        onDismiss = onDismiss,
        leadingAction = { dismiss ->
            ProfileSheetIconButton(MaterialSymbols.Close, stringResource(R.string.cancel), dismiss)
        },
        trailingAction = {
            ProfileSheetIconButton(
                symbol = MaterialSymbols.Check,
                label = stringResource(R.string.save),
                onClick = {
                    if (valid) onSave(name.trim(), avatarUri, bannerUri, removeAvatar, removeBanner, showBanner)
                },
                enabled = valid,
                primary = true,
                modifier = Modifier.testTag("profile-save-button"),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.62f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ProfilePreview(
                profile = profile,
                avatarUri = avatarUri,
                bannerUri = bannerUri,
                hideAvatar = removeAvatar,
                hideBanner = removeBanner,
                onChooseBanner = ::chooseBanner,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileSheetIconButton(
                    symbol = MaterialSymbols.Image,
                    label = stringResource(R.string.profile_choose_banner),
                    onClick = ::chooseBanner,
                )
                if ((profile.bannerPath != null && !removeBanner) || bannerUri != null) {
                    ProfileSheetIconButton(
                        symbol = MaterialSymbols.Delete,
                        label = stringResource(R.string.profile_remove_banner),
                        onClick = {
                            bannerUri = null
                            removeBanner = true
                        },
                    )
                }
                ProfileSheetIconButton(
                    symbol = MaterialSymbols.Person,
                    label = stringResource(R.string.profile_choose_avatar),
                    onClick = ::chooseAvatar,
                )
                if ((profile.avatarPath != null && !removeAvatar) || avatarUri != null) {
                    ProfileSheetIconButton(
                        symbol = MaterialSymbols.Delete,
                        label = stringResource(R.string.profile_remove_avatar),
                        onClick = {
                            avatarUri = null
                            removeAvatar = true
                        },
                    )
                }
            }
            AirmedyTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = stringResource(R.string.profile_name_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile-name-input"),
                leadingSymbol = MaterialSymbols.Person,
                size = AirmedyTextFieldSize.Medium,
                onDone = {
                    if (valid) onSave(name.trim(), avatarUri, bannerUri, removeAvatar, removeBanner, showBanner)
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_show_banner),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textMain,
                    )
                    Text(
                        text = stringResource(R.string.profile_show_banner_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Switch(checked = showBanner, onCheckedChange = { showBanner = it })
            }
        }
    }
}

@Composable
private fun ProfilePreview(
    profile: HomeProfile,
    avatarUri: Uri?,
    bannerUri: Uri?,
    hideAvatar: Boolean,
    hideBanner: Boolean,
    onChooseBanner: () -> Unit,
) {
    val colors = LocalAirmedyColors.current
    val banner = rememberPickedImage(bannerUri)
    val avatar = rememberPickedImage(avatarUri)
    val existingBanner = rememberArtworkThumbnail(profile.bannerPath.takeUnless { hideBanner }, targetPx = 960)
    val existingAvatar = rememberArtworkThumbnail(profile.avatarPath.takeUnless { hideAvatar }, targetPx = 256)
    val bannerImage = banner ?: existingBanner
    val avatarImage = avatar ?: existingAvatar
    val defaultName = stringResource(R.string.profile_default_name)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 10f)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.buttonSecondary)
            .clickable(role = Role.Button, onClick = onChooseBanner),
    ) {
        if (bannerImage != null) {
            Image(
                bitmap = bannerImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(colors.buttonSecondary, colors.card, colors.background),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                MaterialSymbol(
                    symbol = MaterialSymbols.MusicNote,
                    contentDescription = null,
                    size = 52.dp,
                    tint = colors.textMuted.copy(alpha = 0.45f),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.70f),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.glassElevated)
                    .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarImage != null) {
                    Image(
                        bitmap = avatarImage,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    MaterialSymbol(
                        symbol = MaterialSymbols.Person,
                        contentDescription = null,
                        size = 28.dp,
                        tint = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.profile_welcome),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Text(
                    text = profile.displayName.ifBlank { defaultName },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun rememberPickedImage(uri: Uri?): ImageBitmap? {
    val context = LocalContext.current
    var image by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uri) {
        image = if (uri == null) {
            null
        } else {
            withContext(Dispatchers.IO) { decodePreview(context, uri) }
        }
    }
    return image
}

internal fun decodePreview(context: Context, uri: Uri): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= PreviewMaxWidth &&
        bounds.outHeight / (sampleSize * 2) >= PreviewMaxWidth
    ) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?.asImageBitmap()
}.getOrNull()

private const val PreviewMaxWidth = 1200

@Composable
private fun ProfileSheetIconButton(
    symbol: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
) {
    val colors = LocalAirmedyColors.current
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (primary) if (enabled) colors.primary else colors.buttonSecondary else colors.glassElevated)
            .border(1.dp, if (primary && enabled) colors.primary else colors.borderGlass, CircleShape)
            .semantics { contentDescription = label }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MaterialSymbol(
            symbol = symbol,
            contentDescription = null,
            size = 22.dp,
            tint = if (primary && enabled) colors.onPrimary else if (enabled) colors.textMain else colors.textMuted,
        )
    }
}
