package me.misa198.airmedy.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val Context.profileDataStore by preferencesDataStore(name = "home_profile")

data class HomeProfile(
    val displayName: String = "",
    val avatarPath: String? = null,
    val bannerPath: String? = null,
    val bannerEnabled: Boolean = true,
    val revision: Long = 0L,
) {
    val hasName: Boolean get() = displayName.isNotBlank()
}

/**
 * Persists the Retro-style Home identity locally. Images are decoded, center-cropped
 * and re-encoded into app-private storage so the Home banner never depends on a
 * temporary photo-picker grant.
 */
class ProfilePreferences(private val context: Context) {
    private val mutex = Mutex()

    val profile: Flow<HomeProfile> = context.profileDataStore.data
        .map { preferences ->
            HomeProfile(
                displayName = preferences[DisplayNameKey].orEmpty(),
                avatarPath = preferences[AvatarPathKey],
                bannerPath = preferences[BannerPathKey],
                bannerEnabled = preferences[BannerEnabledKey] ?: true,
                revision = preferences[RevisionKey] ?: 0L,
            )
        }
        .distinctUntilChanged()

    suspend fun update(
        displayName: String,
        avatarUri: Uri? = null,
        bannerUri: Uri? = null,
        removeAvatar: Boolean = false,
        removeBanner: Boolean = false,
        bannerEnabled: Boolean = true,
    ) {
        val trimmedName = displayName.trim()
        require(trimmedName.isNotEmpty()) { "Profile name must not be blank" }
        mutex.withLock {
            val current = profile.first()
            val newAvatar = avatarUri?.let { uri ->
                storeImage(uri, AvatarDirectory, "avatar", AvatarAspectRatio, AvatarTargetWidth)
            }
            val newBanner = bannerUri?.let { uri ->
                storeImage(uri, BannerDirectory, "banner", BannerAspectRatio, BannerTargetWidth)
            }
            val avatarPath = when {
                newAvatar != null -> newAvatar
                removeAvatar -> null
                else -> current.avatarPath
            }
            val bannerPath = when {
                newBanner != null -> newBanner
                removeBanner -> null
                else -> current.bannerPath
            }
            val revision = max(current.revision + 1L, System.currentTimeMillis())
            context.profileDataStore.edit { preferences ->
                preferences[DisplayNameKey] = trimmedName
                if (avatarPath == null) preferences.remove(AvatarPathKey) else preferences[AvatarPathKey] = avatarPath
                if (bannerPath == null) preferences.remove(BannerPathKey) else preferences[BannerPathKey] = bannerPath
                preferences[BannerEnabledKey] = bannerEnabled
                preferences[RevisionKey] = revision
            }
            withContext(Dispatchers.IO) {
                pruneStoredImages(avatarPath, bannerPath)
            }
        }
    }

    private suspend fun storeImage(
        uri: Uri,
        directory: String,
        baseName: String,
        aspectRatio: Float,
        targetWidth: Int,
    ): String = withContext(Dispatchers.IO) {
        val folder = File(context.filesDir, directory).apply { mkdirs() }
        val bitmap = decodeCropped(uri, aspectRatio, targetWidth)
        val fileName = "$baseName-${UUID.randomUUID()}.webp"
        val output = File(folder, fileName)
        val temporary = File(folder, "$fileName.tmp")
        try {
            FileOutputStream(temporary).use { stream ->
                check(bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, ImageQuality, stream)) {
                    "Could not encode profile image"
                }
            }
            if (!temporary.renameTo(output)) {
                temporary.copyTo(output, overwrite = true)
                temporary.delete()
            }
        } finally {
            bitmap.recycle()
            temporary.delete()
        }
        "$directory/$fileName"
    }

    private fun decodeCropped(uri: Uri, aspectRatio: Float, targetWidth: Int): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val sourceWidth = info.size.width
            val sourceHeight = info.size.height
            require(sourceWidth > 0 && sourceHeight > 0) { "Image has no pixels" }
            val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
            val cropWidth: Int
            val cropHeight: Int
            if (sourceAspect > aspectRatio) {
                cropHeight = sourceHeight
                cropWidth = (sourceHeight * aspectRatio).roundToInt().coerceAtMost(sourceWidth)
            } else {
                cropWidth = sourceWidth
                cropHeight = (sourceWidth / aspectRatio).roundToInt().coerceAtMost(sourceHeight)
            }
            val left = (sourceWidth - cropWidth) / 2
            val top = (sourceHeight - cropHeight) / 2
            decoder.setCrop(Rect(left, top, left + cropWidth, top + cropHeight))
            val width = min(cropWidth, targetWidth).coerceAtLeast(1)
            val height = (width / aspectRatio).roundToInt().coerceAtLeast(1)
            decoder.setTargetSize(width, height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }

    private fun pruneStoredImages(avatarPath: String?, bannerPath: String?) {
        val keep = setOfNotNull(avatarPath, bannerPath)
        listOf(AvatarDirectory, BannerDirectory).forEach { directory ->
            File(context.filesDir, directory).listFiles()?.forEach { file ->
                val relative = "$directory/${file.name}"
                if (relative !in keep) file.delete()
            }
        }
    }

    private companion object {
        const val AvatarDirectory = "profile/avatars"
        const val BannerDirectory = "profile/banners"
        const val AvatarAspectRatio = 1f
        const val BannerAspectRatio = 21f / 10f
        const val AvatarTargetWidth = 512
        const val BannerTargetWidth = 1600
        const val ImageQuality = 92

        val DisplayNameKey = stringPreferencesKey("display_name")
        val AvatarPathKey = stringPreferencesKey("avatar_path")
        val BannerPathKey = stringPreferencesKey("banner_path")
        val BannerEnabledKey = booleanPreferencesKey("banner_enabled")
        val RevisionKey = longPreferencesKey("revision")
    }
}
