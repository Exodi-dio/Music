# Airmedy Android Architecture and Local-First Migration Audit

**Status:** Parent-completed source audit after two delegated model-service timeouts
**Source:** `misa198/airmedy` commit `d828bcf0c4d58f35d319e566c917a2c3d51a3092`
**Working source:** `/root/Music/mobile`
**Updated:** 2026-11-30
**Verification boundary:** source inspection and successful upstream baseline CI; no local build, emulator, or device test

## 1. Verified build and module boundaries

Airmedy Android uses:

- `mobile/androidApp`: native Android Compose UI, ViewModels, Android services/adapters, Room, resources, and native playback/JNI.
- `mobile/sharedLogic`: platform-neutral queue, listening, lyrics, sync/update, and related business rules.
- JDK 21, compile/target SDK 37, minimum SDK 31, AGP/Kotlin/Compose versions centralized in `mobile/gradle/libs.versions.toml`.
- Native FFmpeg 9.0.2 and AAudio playback, ARM64 only, built by `scripts/build-ffmpeg-android.sh`.
- Lua 5.4.7 lyrics-plugin sandbox through `Packages/NativeLua` and `mobile/androidApp/src/main/cpp/lyrics_plugin_jni.cpp`.
- Bundled LRCLIB and lrc.red plugins from `Airmedy/Resources/LyricsPlugins.bundle`.

The immutable imported baseline passed GitHub Actions run `46278052852`, including native dependency compilation, shared host tests, targeted Android update tests, and `assembleDevDebug`. This validates the source subset but not local-device runtime behavior.

Mandatory inherited rules are in `mobile/AGENTS.md`; UI contracts are in `mobile/catalog/ui/README.md`; playback details are in `mobile/catalog/player/README.md`. Music changes must update those documents when their contracts change.

## 2. Application composition and current desktop dependency

### Entry points

- `AirmedyApplication.kt` lazily creates the shared lyrics-plugin service.
- `MainActivity.kt` is the Android composition root. It constructs pairing/sync, Last.fm, playback, lyrics, library ViewModels, settings, and all immutable models supplied to Compose.
- `App.kt` owns the Compose shell, theme, floating navigation, page stacks, sheets, mini player, and fullscreen player.
- `MainViewModel.kt` owns theme/navigation/page state. It is independent of desktop sync except for intents that open sync pages.

### Desktop pairing/sync wiring in `MainActivity.kt`

Lines/sections inspected in the pinned source:

- Imports at the top cover `AndroidNetworkChanges`, pairing use cases/transports, `HiveMqSyncSession`, pairing preferences/discovery, sync runtime/service, and playlist reconciliation.
- `syncViewModel` constructs `MobilePairingUseCase`, MQTT, discovery, transfer/reconciliation callbacks, unpair cleanup, analysis state, local-network gating, and abort handling.
- `networkChanges`, `onStart`, `onStop`, `onResume`, and local-network permission methods exist specifically for desktop pairing/reconnection.
- `onCreate` initializes `AndroidSyncRuntime`, Last.fm with its store, pairing intents, and playback with the same store.
- Settings models pass pairing, scanner, unpair, and sync-screen callbacks.
- `handlePairingIntent` accepts `airmedy://pair/v2?...`.
- `onDismissSyncFailure` connects the shell to sync-runtime errors.

These are primary removal points. Last.fm and lyrics initialization use the library store but are independently online and must remain.

### Android manifest

`mobile/androidApp/src/main/AndroidManifest.xml` contains:

- Desktop/transfer-related: CAMERA, ACCESS_LOCAL_NETWORK, ACCESS_NETWORK_STATE, CHANGE_WIFI_MULTICAST_STATE, FOREGROUND_SERVICE_DATA_SYNC, WAKE_LOCK, cleartext traffic, `LibrarySyncService`, and `airmedy://pair/v2` deep link.
- Retained playback/integration: INTERNET, FOREGROUND_SERVICE, FOREGROUND_SERVICE_MEDIA_PLAYBACK, POST_NOTIFICATIONS, `PlaybackService`, and `airmedy://lastfm/auth` deep link.

The final standalone product should remove all items in the first group unless a retained feature independently needs them. SAF folder access uses persistable URI grants and does not require broad storage permission for user-selected trees.

## 3. Room/library architecture

### Central files

- `sync/SyncDatabase.kt` (~1,500 lines) contains Room entities/DAO, active snapshot store, domain projections, playlist mutation projection, listening history, search indexing, lyrics storage, and metadata mappers.
- `sync/LibrarySyncService.kt` contains `AndroidSyncRuntime`, the foreground desktop-transfer service, MQTT handoff, transfer progress, storage-capacity checks, and removal reconciliation.
- `sync/AndroidLibrarySyncPuller.kt` implements authenticated desktop HTTP asset downloads.
- `sync/AndroidPlaylistReconciliation.kt` and shared `PlaylistSync.kt` implement desktop mutation transport/acknowledgement.
- `sync/PlaylistArtworkStorage.kt` stages local playlist artwork for desktop reconciliation.

### Room schema (version 13)

Inspected entities:

- Snapshot transfer: `sync_plans`, `sync_assets`, `sync_tracks`, `sync_playlists`, `sync_documents`.
- Search: FTS4 `library_search_fts`.
- Desktop mutation staging: `playlist_mutations`, `local_playlists`, `playlist_artwork_staging`.
- Retained local functionality: `provider_lyrics`, `listening_sessions`, `playback_attempts`, `daily_track_listening_stats`, `daily_playback_attempt_stats`.

`SyncDatabase.create` opens `library-sync.db`, supplies migrations 2→13, and has a destructive fallback. A final Music schema should preserve or deliberately migrate useful local data rather than inheriting destructive reset behavior without disclosure.

### Reactive public projections consumed by UI/playback

`AndroidLibrarySyncStore` exposes:

- `tracks: Flow<List<LibraryTrack>>`
- `artists`, `albums`, `genres`, `composers`, `playlists`
- `artworkPaths`, search candidates, lyrics, provider lyrics
- listening statistics/history and analysis/Mood Radio state
- mutation methods for favorites, playlists, artwork, listening, and provider lyrics

`LibraryTrack` retains desktop-canonical `metadataJson`, plus `audioPath` and `artworkPath`. `LibraryArtist`, `LibraryAlbum`, `LibraryGenre`, `LibraryComposer`, and `LibraryPlaylist` are already suitable UI-facing models.

Mapper functions in the same file (`libraryArtistsFrom`, `libraryAlbumsFrom`, `libraryGenresFrom`, `libraryComposersFrom`, and search indexing) derive collections from track JSON. This means a local metadata producer can preserve the ViewModels if it produces equivalent JSON and stable IDs.

### ViewModels depending on the concrete store

Inspected direct dependencies include:

- `LibraryTracksViewModel`, `LibraryArtistsViewModel`, `LibraryAlbumsViewModel`, `LibraryGenresViewModel`, `LibraryComposersViewModel`, `LibraryPlaylistsViewModel`, `LibrarySearchViewModel`
- `AlbumDetailsViewModel`, `ArtistDetailsViewModel`, `GenreDetailsViewModel`, `ComposerDetailsViewModel`, `PlaylistDetailsViewModel`
- `InsightViewModel`, `AndroidLyricsService`, `AndroidPlaybackRuntime`, `PlaybackService`, and Last.fm runtime

**Migration implication:** introducing a local store with the same projection surface is substantially safer than rewriting every ViewModel. A compatibility bridge is acceptable during migration, but old sync transport and staging must be removed or renamed before final completion.

## 4. Playback and SAF feasibility

### Verified native descriptor support

`player/FfmpegDecoder.kt` opens a `ParcelFileDescriptor` for a `File`, calls `nativePrepare`/`nativePreload`, and passes `descriptor.detachFd()` to native code. FFmpeg therefore owns the detached descriptor. The native implementation does not require a pathname at the JNI boundary.

`player/PlaybackService.kt` currently calls:

- `prepare(File(item.audioPath), ...)` when starting a track;
- the same method for paused restoration;
- `preload(File(item.audioPath), ...)` for gapless/crossfade preloading.

### Current app-private path assumptions

`player/AndroidPlaybackRuntime.kt`:

- resolves `track.audioPath` through `resolveSyncedAudioFile(filesDir, storedPath)`;
- requires `File.isFile`;
- returns only an absolute path in `PlaybackItem`;
- filters restored queue entries with `availableSyncedTrackIds`, which also requires `File.isFile`.

Artwork uses the same app-private path resolver and UI artwork code expects file paths.

### Local implementation recommendation

- Store local audio as a persisted `content://` document URI in `LibraryTrack.audioPath`.
- Add descriptor-opening overloads that accept a `ContentResolver`/context and source string. Use `ContentResolver.openFileDescriptor(Uri, "r")` for content URIs and existing `ParcelFileDescriptor.open` for files. Continue detaching exactly once into native ownership.
- Update all three playback call sites, including preloading; do not fix only initial playback and leave gapless/crossfade broken.
- Update resolver and restored-queue validation to accept accessible content URIs. Handle `SecurityException`, revoked grants, missing providers, and non-seekable descriptors as recoverable failures.
- Keep embedded/folder artwork in a bounded app-owned image cache so existing file-based rendering remains usable. Do not copy audio into private storage.
- Preserve the existing pure path helpers for host tests and add URI-policy tests separately; native decoding itself remains owner-device verification.

## 5. Existing local-capable features worth preserving

### Lyrics

`sharedLogic/.../lyrics` contains `LrcLyricsParser`, `TtmlLyricsParser`, `LyricsTimeline`, `LyricsAuxiliaryTracks`, `PrepareLyrics`, matching, and plugin service.

`mobile/README.md` and source confirm:

- TTML, LRC, and plain-text handling;
- true word-timed TTML karaoke sweep; word-synced LRC remains line-timed;
- translations/romanizations, interlude dots, follow/browse behavior, seek interaction, glow, and provider credits;
- independent online provider lookup and offline provider cache;
- desktop lyrics currently have a separate source path.

For Music, embedded/sidecar lyrics should feed the existing `desktopLyrics` source concept renamed to **Local lyrics**, while provider lyrics remain separate. The word-timed renderer can be ported into BitChord's visual presentation rather than implementing a second parser.

### Listening and insights

Room listening entities and `ListeningTracker` already record actual playing time, attempts, qualified plays, daily aggregates, and per-track play counts. `InsightViewModel` currently takes `PairingPreferences` for device/source filtering. Standalone Music needs an app-owned stable local device ID and a simplified local-only source filter, not a desktop identity.

### Last.fm

`LastFmService` independently handles browser authorization, encrypted session persistence, Now Playing, scrobbling, and love/unlove. It depends on the library store for track data, not on a desktop connection. Preserve it and change only the callback scheme/branding and store construction.

### Themes and player effects

System/Light/Dark/OLED, living artwork, adaptive player layouts, queue/lyrics panels, audio focus, becoming-noisy pause, crossfade/gapless behavior, equalizer preferences, normalization, and persistent sessions already exist. They should be retained and connected to local data. The user's monochrome theme requirement explicitly overrides the inherited rose-primary rule.

### Mood Radio and analysis

Current analysis documents and the enable flag come from desktop snapshots. Android has no verified local analysis producer in the inspected app. Standalone behavior must disable/hide Mood Radio and normalization availability until local analysis is implemented; do not leave controls enabled against empty data.

## 6. Recommended migration sequence

### Slice A — Local runtime and ingestion compatibility bridge

1. Keep `AndroidLibrarySyncStore` and its reactive projections temporarily.
2. Add an app-owned local runtime that initializes the same database/store without MQTT or a desktop service.
3. Add persisted SAF tree selection and recursive `DocumentsContract` enumeration.
4. Extract common tags/duration/artwork behind a `LocalMetadataExtractor` interface. Use platform metadata APIs only behind that interface so a richer TagLib/BitChord adapter can replace or supplement them.
5. Generate stable track/album/artist/genre/composer IDs and canonical metadata JSON.
6. Insert local audio URI and cached artwork assets into a local active snapshot; preserve provider lyrics/listening by stable track ID.
7. Reconcile changes atomically and do not purge the library when a root is temporarily unavailable.

This bridge is a migration mechanism, not permission to retain PC functionality in the final app.

### Slice B — SAF playback and basic folder settings

1. Implement content-URI prepare/preload/restore validation.
2. Replace Sync settings with local Folders settings and directory add/remove/reconcile actions.
3. Remove pairing deep link, scanner, sync callbacks, network lifecycle, and transfer service registration.
4. Make empty/onboarding states direct users to folder selection.

### Slice C — Live synchronization and local mutations

1. Add lifecycle-aware `ContentObserver` coverage plus WorkManager safety reconciliation and event coalescing.
2. Implement immediate local favorites/playlist/artwork operations rather than indefinite desktop-pending mutations.
3. Preserve local playlists and favorites across snapshot replacement; clean deleted tracks from queue/playlists deterministically.
4. Add offline/provider-failure and revoked-root tests.

### Slice D — Remove obsolete code and schema concepts

1. Delete HiveMQ, camera/barcode, pairing/discovery, EdDSA, HTTP transfer, and reconciliation dependencies after call sites are gone.
2. Remove shared pairing/coordinator protocols or extract only neutral JSON/domain types still used by local projections.
3. Rename legacy sync runtime/store/schema concepts and provide explicit migrations.
4. Remove desktop-only strings, settings, tests, notifications, permissions, cleartext traffic, and documentation.
5. Update module guides/catalogs and verify no `airmedy://pair`, MQTT, desktop-discovery, or PC-sync journey remains.

## 7. Testing map

Existing relevant host tests include:

- `sync/LibrarySyncServiceTest`, `SyncViewModelTest`, `LibraryArtistMapperTest`, `ListeningPersistenceTest`, `PlaylistReconciliationHostTest`, `ProviderLyricsStoreTest`, and metadata fallback tests.
- `player/AndroidPlaybackRuntimeTest`, `PlaybackModelsTest`, `PlaybackService`-adjacent pure policy tests, and shared `PlaybackQueueTest`/`ListeningTrackerTest`.
- Extensive lyrics parser/timeline/provider tests and library ViewModel/search/sort tests.
- Theme, navigation, fullscreen player, queue, and Compose tests (Compose execution requires device/emulator authorization and therefore will not be run; host tests and compilation remain allowed).

New tests should cover:

- stable local IDs and canonical JSON projection;
- incremental diff/reconciliation and temporarily unavailable roots;
- content-URI versus file-source policy without invoking native code;
- artwork precedence/cache identity and duplicate detection;
- local favorite/playlist behavior across rescans;
- deletion/revocation and restored queue filtering;
- settings migration/navigation validation.

## 8. Risks and non-goals for the bridge

- **Do not copy audio** merely to satisfy existing path code; descriptor support makes that unnecessary.
- **Do not keep pending desktop mutations forever.** They must become immediate local operations before release.
- **Do not expose a manual-rescan-only implementation.** Live observer plus periodic safety reconciliation is required.
- **Do not claim embedded lyrics support from `MediaMetadataRetriever` alone.** It can bootstrap common tags/artwork but does not expose every format's lyrics/tag fields; richer metadata remains required.
- **Do not delete all shared sync files blindly.** `SyncDatabase.kt` currently uses their JSON serializers and mutation types. Extract neutral local models first, then delete transport code.
- **Do not treat a successful local compile as runtime SAF/codec verification.** The owner must test provider behavior, playback, live updates, and upgrade paths on device.
