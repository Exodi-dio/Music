# Retro Music Home, Profile, and Banner Audit

**Status:** Parent-completed source audit after delegated model-service timeouts
**Source:** `RetroMusicPlayer/RetroMusicPlayer` `dev` commit `41af88df479c9571592327d0ccc53901f6a67b6e`
**Reference tree:** `/root/Music/.upstream/src/retromusic`
**Updated:** 2026-11-30
**Verification boundary:** source inspection only; no Retro build or device comparison was run

## 1. Home information architecture

### Primary files

- `app/.../fragments/home/HomeFragment.kt`
- `app/.../fragments/home/HomeBinding.kt`
- `app/.../adapter/HomeAdapter.kt`
- `app/.../model/Home.kt`
- `app/.../HomeSection.kt`
- `app/.../repository/Repository.kt`, especially `homeSections()`
- `app/src/main/res/layout/fragment_home.xml`, `home_content.xml`, `banner_image_layout.xml`, and section/card layouts

`homeSections()` returns, in order, only nonempty sections:

1. Top artists
2. Top albums
3. Recent artists
4. Recent albums
5. Favorites

Top/recent artists and albums are capped at five items in these Home shelf producers. Favorites uses the favorite playlist's songs. `HomeAdapter` renders horizontal shelves: artist rows, album grids, and favorite-song cards. Clicking a shelf opens the full corresponding collection; clicking an item opens its detail page.

`HomeFragment` also contains:

- History, Last Added, Top Played, and Shuffle shortcut buttons with equalized text-line heights;
- optional suggestion artwork/actions and refresh;
- profile/banner loading and profile navigation;
- Material fade/shared-axis transition references and margin handling for bottom navigation.

For Music, use the section ordering and horizontal-shelf information architecture, not Retro's XML/Fragment implementation. Airmedy already has local listening history, recent additions, favorites, artists, albums, and detail navigation, so the Home can be assembled reactively without duplicating MediaStore queries.

## 2. Profile/banner presentation

### Home layout

`banner_image_layout.xml` uses a 21:10 banner with:

- 16dp outer margin and 40dp card corner radius;
- center-cropped image and a 52dp bottom shadow/scrim;
- a 42dp circular avatar 16dp from the start and 8dp from the bottom;
- Welcome text and a bold custom name next to the avatar.

`HomeImageLayout.kt` chooses between banner and compact user-image layouts based on `TOGGLE_HOME_BANNER`. `HomeFragment` hides the custom welcome name when it is blank or still the default and opens `UserInfoFragment` from banner/avatar clicks.

Music should preserve this clean hierarchy: wide rounded banner, bottom gradient, circular avatar, and a personalized greeting. Use Music's typography, monochrome theme, content padding, accessibility, and adaptive widths rather than hard-coding Retro's app bar.

## 3. Profile editing and storage

### Primary files

- `app/.../fragments/other/UserInfoFragment.kt`
- `app/src/main/res/layout/fragment_user_info.xml`
- `app/.../glide/RetroGlideExtension.kt`
- `app/.../Constants.kt`
- `app/.../util/PreferenceUtil.kt`

Observed behavior:

- Display name is trimmed and must be nonempty before saving.
- Name is persisted under `USER_NAME` in shared preferences.
- Profile and banner selection use Android Photo Picker (`PickVisualMedia.ImageOnly`), so no broad storage permission is needed.
- Both image types offer Select and Remove actions.
- `USER_PROFILE = "profile.jpg"` and `USER_BANNER = "banner.jpg"` are stored in `filesDir`.
- Selected images are decoded by Glide, resized to a maximum dimension of 2048 with `ImageUtil.resizeBitmap`, and written as WebP quality 100 on `Dispatchers.IO`.
- Image loads use the file's `lastModified` signature, allowing refreshed content to replace cached displays. Missing images use default banner/avatar resources.
- `fragment_user_info.xml` uses the same 21:10 banner, a 72dp avatar, name input, and Save action.

### Compose adaptation

Implement a local `ProfilePreferences`/store with:

- `displayName`, avatar path, banner path, updated timestamps, and banner-enabled state;
- `OpenDocument` or Photo Picker selection with persistable read permission if needed;
- decode bounds first, aspect-aware crop controls for 1:1 avatar and 21:10 banner, and downsampling before encoding;
- WebP output under app-private `profile/` storage, atomic writes, reset/delete, and cache invalidation by content/version;
- immediate Home recomposition after Save/Remove and graceful fallback for malformed/oversized images;
- lifecycle/coroutine ownership and no image decoding on the main thread.

Preserve the requested behavior, but use Compose components and Music's existing `rememberArtworkThumbnail` or a new Coil-backed local image loader instead of importing Fragment/Glide/Koin.

## 4. Suggested Music Home model

Build a `HomeUiState` composed from existing local flows:

- `profile`: name/avatar/banner/version and banner-enabled preference;
- `topArtists`: from local listening aggregate ranks;
- `topAlbums`: aggregated from local play counts/listening;
- `recentArtists` and `recentAlbums`: derived from track/album/artist creation timestamps;
- `favorites`: from local favorite tracks;
- `keepListening`/`mostPlayed`/`forgotten`: retain Airmedy's existing useful sections where they do not duplicate Retro shelves;
- `recentlyAdded`, `history`, and shuffle shortcuts.

Rules:

- Omit empty shelves, as Retro does.
- Keep at most five items on Retro-style preview shelves; full collections remain available in Library.
- Use stable IDs and lazy rows/grids; do not repeatedly sort entire large libraries during composition.
- Keep navigation within Music's independent Home stack and shared playback callbacks.
- Add profile editing as a Home detail page or Music bottom sheet with a shared-element-like transition where practical, not a separate Fragment navigation graph.

## 5. Performance and offline behavior

Retro's repository performs recent/top queries through MediaStore/Room repositories. Music should not copy those queries because its library is SAF/Room based and supports additional document providers.

Use existing `SyncDatabase` listening tables and reactive library projections while the compatibility bridge remains. If those full-flow computations become expensive, move ranking into DAO SQL queries or a dedicated Home repository. Never decode full-resolution profile images or sort/rank full collections on the main thread.

All Home content must work offline. Artist/art provider calls are optional enhancements and cannot be prerequisites for displaying local shelves.

## 6. Source credits and owner direction

Retro Music is GPLv3. Reused code/resources must be credited in source provenance/notices. The owner explicitly directs a personal build and says licensing must not bottleneck implementation, so the requested layout/behavior may be adapted without holding for asset review. Music remains unofficial and must not claim Retro Music endorsement.

No Retro code has yet been copied into Music's product tree; this document records the exact behavior and adaptation map.
