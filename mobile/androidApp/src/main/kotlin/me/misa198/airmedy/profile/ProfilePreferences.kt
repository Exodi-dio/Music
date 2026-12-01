package me.misa198.airmedy.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.File
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.misa198.airmedy.local.LocalImages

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
        mutex.withLock {
            val current = profile.first()
            val newAvatar = avatarUri?.let { uri ->
                runCatching {
                    LocalImages.store(context, uri, AvatarDirectory, "avatar", AvatarAspectRatio, AvatarTargetWidth)
                }.onFailure { error -> Log.w("HomeProfile", "Could not store avatar", error) }.getOrNull()
            }
            val newBanner = bannerUri?.let { uri ->
                runCatching {
                    LocalImages.store(context, uri, BannerDirectory, "banner", BannerAspectRatio, BannerTargetWidth)
                }.onFailure { error -> Log.w("HomeProfile", "Could not store banner", error) }.getOrNull()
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

        val DisplayNameKey = stringPreferencesKey("display_name")
        val AvatarPathKey = stringPreferencesKey("avatar_path")
        val BannerPathKey = stringPreferencesKey("banner_path")
        val BannerEnabledKey = booleanPreferencesKey("banner_enabled")
        val RevisionKey = longPreferencesKey("revision")
    }
}
