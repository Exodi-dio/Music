# BitChord UI and Local-Data Porting Audit

**Status:** Parent-completed source audit after delegated model-service timeouts
**Source:** `kushagrasinghx/BitChord` commit `a085ac6fa7690f017f10ad49a22992c68061cd5f`
**Reference tree:** `/root/Music/.upstream/src/bitchord`
**Updated:** 2026-11-30
**Verification boundary:** source inspection only; no BitChord build or device visual comparison was run

## 1. Executive findings

- BitChord is GPLv3. The owner explicitly directs a personal build and says licensing must not bottleneck implementation. Requested code, fonts, vectors, icons, effects, and branding may therefore be ported without holding work for asset-clearance review; origin and modification records will still be maintained.
- The requested Now Playing, Lyrics, and Queue implementation lives mainly in `sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/player/`.
- The requested Artist, Album, and Playlist presentation is unified in Android `app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt` and its supporting components/data models.
- The app font and monochrome color behavior are in `app/src/main/java/com/music/bitchord/ui/theme/Theme.kt`; SF Pro Display OTF files are under `app/src/main/res/font/`.
- This is not a six-file drop-in. The central player/detail files alone exceed 16,000 lines and depend on BitChord models, settings, Canvas/artwork repositories, Coil, Haze, Compose resources, playback position, haptics, icons, and many helpers.
- The correct strategy is a **vertical compatibility port**: import the real visual implementations and their required primitives, adapt `Song`, `DetailPage`, `LyricLine`, `PlaybackPosition`, queue models, settings, and host callbacks to Music's local state, then disable streaming-only branches without redesigning the visuals.

## 2. Now Playing

### Primary entry point

`sharedUi/.../ui/player/NowPlayingScreen.kt` — 4,767 lines.

`NowPlayingScreen` begins at line 854. Its parameter surface includes:

- `Song`, play/pause/loading, `PlaybackPosition`, duration, queue/index, repeat/shuffle/autoplay, account/like state;
- transport, seek/fraction seek, previous behavior, queue jump/remove/move/clear and bulk actions;
- menu/album/artist/source navigation;
- lyrics, provider states, provider selection, unavailable state and offset sheet;
- window width/height, Canvas/fullscreen/ambient transitions, audio output and Listen Together hooks.

The file's own comments describe the intended Apple Music behavior: pause-shrinking artwork, hairline scrubber with elapsed/remaining, oversized transport controls, volume capsule, and Lyrics/AirPlay/Queue footer.

### Player components required by the visual implementation

| Area | Exact source paths under `sharedUi/.../ui/player/` |
| --- | --- |
| Playback/state/host | `PlayerState.kt`, `PlayerHost.kt`, `PlayerPlatformUi.kt`, `PlayerChrome.kt`, `PlayerDock.kt`, `PlayerDrawer.kt` |
| Controls/motion | `PlayerControls.kt`, `PlayerPlayPauseMotion.kt`, `ExpandedPlayPauseMotion.kt`, `PlayerSkipMotion.kt`, `ThinSlider.kt`, `SongInfoTransition.kt` |
| Artwork/background | `ArtworkMeshBackdrop.kt`, `MeshGradient.kt`, `AutoMixCanvas.kt`, `AutoMixCover.kt`, `AutoMixAmbient.kt`, `AutoMixArtworkPreferences.kt`, `MusicVideoLayout.kt` |
| Lyrics | `PlayerLyrics.kt`, `SyncedLyricsPanel.kt`, `LyricFocus.kt`, `LyricClock.kt`, `LyricsControlsGesture.kt`, `LyricsProviderSheet.kt`, `LyricsOffsetSheet.kt` |
| Queue | `PlayerQueue.kt`, `QueueSelection.kt`, `QueueSwipeRow.kt`, `PlayerSidePanels.kt` |
| Output/sheets | `AudioOutputSheet.kt`, `AudioOutputLabels.kt`, `ListenTogetherMembersSheet.kt`, `MixViewPopup.kt`, `LyricsShare.kt` |
| Supporting behavior | `FrameHeuristics.kt`, `AutoMixRevealClock.kt`, `ArtistCredits.kt`, `LyricsShare.kt` |

Android-specific host/effects are in `app/.../ui/player/`: `AndroidPlayerHost.kt`, `CanvasArtworkPlayer.kt`, `AudioOutput.kt`, `MusicVideoPlayer.kt`, `PlayerSheetMotion.kt`, `AndroidAutoMixCanvas.kt`, `AndroidAutoMixReveal.kt`, and lyric-share components.

### Local adaptation boundary

Create Music-side models/adapters rather than passing Airmedy models directly through streaming callbacks:

- `BitChordSongAdapter`: map `LibraryTrack` + `PlaybackItem` to BitChord `Song` with stable `videoId = track.id`, local artwork, title/artist/album/duration/track number, `QueueEntryIdentity`, and local-source markers.
- `MusicPlaybackPosition`: implement the same advancing/read-only playhead semantics over Music's 200ms playback state updates; avoid recomposing the whole player per tick.
- Queue callbacks map indexes to Music's active-order IDs and call `selectQueueTrack`, `removeFromQueue`, `reorderQueue`, `clearQueue`, shuffle/repeat.
- Like callbacks call Music favorites and Last.fm love/unlove. `signedIn` should not hide local favorite functionality; separate Last.fm availability from local `likeStatus`.
- Album/artist callbacks use Music IDs and `AppIntent.OpenAlbumDetails` / `OpenArtistDetails`.
- Streaming-only video/audio-version switching, Spotify/YouTube quality upgrades, autoplay recommendations, Listen Together, remote downloads, and account-specific library actions must be hidden or explicitly disabled without changing layout geometry unnecessarily.
- Canvas hooks can initially use local artwork only. Static local covers still use BitChord's mesh/artwork transitions; do not add remote video lookups to offline playback.

## 3. Lyrics

### Primary files

- `sharedUi/.../ui/player/PlayerLyrics.kt` — 3,330 lines; `LyricsPanel` begins around line 1789.
- `SyncedLyricsPanel.kt`, `LyricFocus.kt`, `LyricClock.kt`, `LyricsControlsGesture.kt`, `LyricsProviderSheet.kt`, `LyricsOffsetSheet.kt`.
- `PlayerSidePanels.kt` provides standalone `LyricsSidePanel` and `QueueSidePanel` used for wide layouts.

Inspected behavior includes:

- active-line focus, spring motion, blur/opacity distance, center-focus scrolling and tap-to-seek;
- word/syllable growth via `GrowingWord` and `CharGrowth` models;
- translation/romanization state and animated transitions;
- RTL detection/text direction, text layout measurement, loading/unavailable states;
- provider selection and lyric offset adjustment;
- reading playhead advancement separately from parent composition to limit recomposition.

### Local lyric adapter

Map Music's prepared `LyricsTimeline` to BitChord `LyricLine`/`GrowingWord` rather than replacing the visuals:

- Music `sharedLogic` already parses LRC, TTML, true word timing, auxiliary translation/romanization, and interlude gaps.
- Convert each timeline row and timed word into BitChord's expected start/end/text/growth representation. Preserve real source timings and seek through Music's `PlaybackController.seekTo`.
- `LyricsSource` values can be namespaced for Local, Embedded, Sidecar, LRCLIB, lrc.red, and user-installed plugins. Provider sheets should show only enabled/configured Music providers.
- BitChord translation helpers that expect network providers must consume Music's local auxiliary tracks first; network translation is not required for offline behavior.
- Keep Airmedy parsing tests and add adapter tests for long lines, duets/background vocals, interludes, RTL, true word timing, plain text, and seek at track end.

## 4. Queue

### Primary files

- `sharedUi/.../ui/player/PlayerQueue.kt` — 1,249 lines.
- `QueueSelection.kt`, `QueueSwipeRow.kt`, `PlayerSidePanels.kt`.
- Android `playback/QueueScreenUndo.kt`, `QueueCoordinator.kt`, `BoundedQueueEdits.kt`, `QueueHistory.kt`, and `QueueShuffle.kt` are behavioral references, not required local UI dependencies.

Inspected behavior includes:

- active index and AutoPlay section boundaries;
- bounded row-placement motion, drag/reorder, selection and multi-select actions;
- swipe actions, undo notices, clear and add-all-to-playlist;
- nested-scroll handling that prevents the modal player from being dismissed by queue scrolling;
- explicit titles/badges/artwork and stable `QueueEntryIdentity`.

Music's queue is simpler than BitChord's tiered streaming queue. Use the real row/panel components with `autoplayEnabled = false` and hide unavailable tiers. Do not invent remote recommendation entries. Preserve local queue persistence and existing shared `PlaybackQueue` invariants.

## 5. Artist, Album, and Playlist

### Primary entry point

`app/.../ui/screens/DetailScreen.kt` — 2,535 lines.

`DetailScreen` starts at line 302 and handles all three page types using `DetailPage.type` (`BrowseType.ARTIST`, `ALBUM`, `PLAYLIST`). It includes:

- `ReleaseHeader`, `ArtistHeader`, `PageBackground`, `ActionRow`, `AboutSection`;
- artist photograph/title-logo/signature support, artwork-derived palette, full-bleed sleeve treatment;
- top releases/sections/shelves, suggested songs, artist statistics;
- track filtering, numbered rows, sorting, local-folder tabs, playlist reorder slot;
- `ArtworkPalette`, `rememberArtworkPalette`, Canvas hero support, `SongRow`, `SectionCard`, and responsive grid behavior.

### Supporting sources

- `app/.../ui/components/`: `SongActionsMenu.kt`, `SongInfoDialog.kt`, `RemoteArtwork.kt`, `CoverPlaceholder.kt`, `LiquidGlass.kt`, `ContinuousCornerShape.kt`, `HeldContextMenu.kt`, `IosMenu.kt`, `QueuePlaylistPicker.kt`, `PlaylistPickerSheet.kt`, `ReorderPlaylistPage.kt`, `MiniPlayer.kt`, and shared row/shelf components.
- `sharedUi/.../ui/components/`: `Common.kt`, `ShelfRow.kt`, `SongText.kt`, `SourceQualityBadge.kt`, `OptimizedHaze.kt`, `BlurredBackdrop.kt`, `SquirclePillShape.kt`, `ContextClick.kt`, and others.
- `app/.../ui/theme/ArtworkPalette.kt` and shared `ui/theme/ArtworkPalette.kt`.
- `app/.../data/model/`: `DetailPage`, `Song`, `ShelfItem`, `HomeShelf`, `BrowseType`, `LibraryState`, `UiState`, queue identity and artwork constants.
- `app/.../data/canvas/`: `AppleArtistArt.kt`, `ArtistSignatures.kt`, `CanvasRepository.kt` for optional online art/canvas behavior.

### Local adaptation boundary

Construct `DetailPage` directly from Music's local repositories:

- Artist: stable local artist ID/name/custom image, local albums and tracks, local listening stats, top release, no subscription button.
- Album: local album ID/title/artist/art/date, ordered disc/track numbers, total duration, no YouTube library-save button.
- Playlist: local playlist ID/name/artwork/track IDs, local reorder/membership callbacks, no remote download/save actions.
- `page.songs = UiState.Success(localSongs)` for loaded local data. Use Loading/Error states for indexing or provider failures.
- `onSongClick`, shuffle/play, play-next/append, menu, reorder, and section clicks call existing Music controllers/intents.
- Custom artist images and retained online artist-art providers can supply `appleArt.heroUrl`/palette inputs, but missing network must never block the page.
- Preserve local file/track badges; hide downloaded badges that would be meaningless for local files.

## 6. Typography, colors, and icons

### Typography

`app/.../ui/theme/Theme.kt` defines:

- dark primary white/onPrimary black; light primary black/onPrimary white;
- dark background black and light background white with neutral surfaces/outlines;
- `SFProDisplay` with Regular, Medium, Semibold, Bold files and deliberate one-step-lighter weight mapping;
- a measured typography scale with adjusted letter spacing and a legacy alternative.

Font files:

- `sf_pro_display_regular.otf`
- `sf_pro_display_medium.otf`
- `sf_pro_display_semibold.otf`
- `sf_pro_display_bold.otf`
- `sf_pro_display_heavy.otf`

Port the actual files and `BitChordTypography` behavior for the requested screen families. Keep Airmedy's Material Symbols shell icons where required, but requested BitChord screens should use their own iconography rather than being flattened into Material icons.

### Icons

- `sharedUi/.../ui/icons/BitChordIcons.kt` and related icon files supply player symbols.
- Android `ui/icons/SfIcons.kt` wraps Jetpack SF Symbols and rebuilds them fully opaque with additional stroke and a shared 31-unit canvas.
- `app/build.gradle.kts` pins `com.github.cosmictaserdev-creator.Jetpack_SF_Symbols:sfsymbols-android:1.1.1` with an exclusion.
- `BrokenHeart.kt` is a custom supplemental vector.

Import the actual vector/dependency path and required notices. Do not claim official Apple endorsement.

## 7. Effects, transitions, sheets, and resources

Required infrastructure includes:

- Haze states/styles and optimized capture behavior (`OptimizedHaze.kt`, `PlayerFrost.kt`, `LiquidGlass.kt`, `BlurredBackdrop.kt`).
- Coil3 `AsyncImage` and image transformations; Music currently uses Airmedy artwork helpers, so local artwork adapters must support BitChord's URL/file model without forcing network access.
- Compose resource files under `sharedUi/src/commonMain/composeResources/`, including strings/drawables and `vazirmatn_regular.ttf` for supported scripts.
- `ui/haptics` and Android haptic host implementations.
- `ui/graphics` fade curves/smoothing helpers.
- Bottom sheets/drawers for queue selection, provider/offset, audio output, song actions, share and related actions.
- `PlayerSheetMotion.kt`, drawer/dock/host motion, and `MainActivity` sheet mounting behavior as references.

A screen that merely copies layout but substitutes generic Airmedy sheets/effects would not satisfy the owner's request. Port these primitives alongside the screens and only remove callbacks for services Music does not provide.

## 8. Build/version constraints

BitChord's `sharedUi/build.gradle.kts` uses:

- Compose Multiplatform 1.10.3, material3 1.7.3, resources, lifecycle-runtime-compose 2.8.4;
- Coil3 3.0.4, Haze 1.3.1, coroutines 1.9.0, serialization 1.7.3;
- a required `project(":shared")` dependency for models/business helpers.

Music currently uses Kotlin 2.4.10, AGP 9.3.1, Compose Multiplatform 1.11.1, material3 1.11.0-alpha07, Haze 2.0.0-alpha03, lifecycle 2.11.0-beta01, coroutines 1.10.2, serialization 1.9.0. API differences must be resolved at the adapter boundary rather than downgrading Airmedy wholesale without testing.

BitChord root build notes a historical AGP 8.10 debug-DEX register-allocation failure in the very large `NowPlayingScreen`; it pins R8 8.13.23 to avoid that issue. Music's AGP 9.3.1 is newer, but host compilation cannot prove runtime DEX/ART correctness. The first owner Now Playing test must explicitly check debug composition/verification, not just release assembly.

## 9. Recommended port sequence

1. Add BitChord resource/font/icon foundations and local model adapters; compile them with Music's versions.
2. Port shared artwork/palette/Haze primitives and `Song`/artwork loading.
3. Port Now Playing main layout/controls with streaming branches disabled, retaining real transitions and sheets.
4. Port Queue and Lyrics panels plus standalone side panels and true word-timed adapter.
5. Port `DetailScreen` and required rows/shelves/menus for Artist, Album, Playlist.
6. Integrate fullscreen shell, mini-player expansion, back gestures, wide/phone layouts, and Music navigation.
7. Run full host tests/native assembly; publish owner-test APK with explicit visual/DEX check list.
8. Compare each screen against BitChord source and owner references before calling it faithful.

## 10. Current status

No BitChord code or assets have yet been copied into Music's product tree. This audit and its exact source revision are the durable port map. Implementation should preserve the real visuals and adapt local state, not substitute a newly designed approximation.
