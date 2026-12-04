# Music Mobile Agent Guide

## Standalone migration status (2026-11-30)

This is now the Android app for **Music**, an unofficial standalone derivative of Airmedy. Read root `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/IMPLEMENTATION_PLAN.md`, and the durable audits before editing.

- `local/` owns persisted SAF folder selection, recursive audio scanning, metadata/artwork extraction, canonical local projection, and lifecycle-aware indexing.
- `AndroidSyncRuntime` / `AndroidLibrarySyncStore` and the Room active-snapshot tables are a **temporary compatibility bridge** for existing ViewModels, listening, lyrics, and playback. Do not add new desktop transport behavior. Replace desktop-pending mutations and legacy protocol concepts with local implementations before final completion.
- `MainActivity` no longer constructs the pairing/MQTT/discovery flow. The manifest no longer exposes the transfer service, pairing deep link, LAN/camera/multicast permissions, or cleartext traffic. Legacy transport files remain only where the bridge still references their models.
- Native FFmpeg/AAudio remains the sole decoder. `PlaybackAudioSource.kt` and the `FfmpegDecoder` context/source overloads support both app-private files and persisted `content://` audio descriptors for initial play, restore, and preload. Native `ffmpeg_player.cpp` duplicates the descriptor and reads/seeks it through a custom `AVIOContext` for the decode lifetime rather than reopening `/proc/self/fd`. Do not copy local audio into private storage and do not replace this with Media3 unless the owner explicitly changes the requirement.
- `PlaybackQueue`/`PlaybackQueueTimeline` own BitChord's persistent user/context/autoplay identities, insertion, tier-aware jumps, history replay, upcoming-only user Clear, consumed-user pruning and tiered shuffle. `MusicNowPlaying` reads the snapshot markers; do not infer tiers from the global Mood Radio toggle or move these rules into Compose.
- The visible Sync settings journey is replaced by `LocalLibraryContent` and `LocalLibraryUiState`. The legacy `SettingsSync` enum name remains temporarily for test/navigation compatibility and must be renamed in cleanup.
- The app label is Music in all locales. The inherited rose-primary rule below is superseded: monochrome light/dark/AMOLED is active; no pink/rose accent may return. Official Figma Music Default/Dark adaptive, night-aware, round, About, and Material You monochrome resources are in `androidApp/src/main/res`; do not replace them with custom note artwork. Source nodes and hashes are in `docs/research/PLATFORM_AND_BRANDING_RESEARCH.md`.
- Cloud-only verification remains mandatory: no emulator or physical-device tests. See root requirements and CI for full host tests and APK assembly.

## Scope and current phase

`mobile/` is Airmedy's Kotlin Multiplatform mobile application. It is an
independent application: do not assume or add an integration with the desktop
Wails app, its SQLite database, or its Remote/WebSocket server unless a task
explicitly requests it.

The project is **Android-first**. Work only on Android unless the task explicitly
authorizes iOS work. The existing `iosApp` directory and iOS KMP targets are
frozen scaffolding: do not edit, build, test, or extend them.

Read `README.md` in this directory before changing mobile code. From the
repository root, use `./mobile/gradlew`; from this directory, use `./gradlew`.

## Architecture

The mobile app shares business logic but never shares UI:

```text
androidApp (Android Compose UI, ViewModels, navigation, Android adapters)
    -> sharedLogic (common models, use cases, ports, validation)
```

- `sharedLogic/src/commonMain` contains platform-neutral domain models, use
  cases, repository/service interfaces (ports), validation, and reusable
  business rules. It must not import Android, iOS, Compose, navigation, or UI
  state APIs.
- `androidApp` owns every Android screen, composable, ViewModel, navigation
  graph, Android resource, lifecycle binding, and implementation of shared
  ports. Android code calls shared use cases; it must not duplicate their
  business rules.
- A future iOS app will use native SwiftUI and implement the same `sharedLogic`
  ports. Do not introduce Compose Multiplatform UI, common composables, shared
  navigation, shared ViewModels, or shared UI resources to prepare for it.
- Keep dependency direction inward: UI/adapters depend on `sharedLogic`;
  `sharedLogic` depends only on its own contracts and multiplatform libraries.
  Construct dependencies at the Android composition root. Prefer constructor
  injection; do not add a DI framework without a task-level reason.
- Android audio playback is an `androidApp` native adapter: FFmpeg performs
  demux/decode and AAudio receives float PCM. Do not add a Media3/MediaCodec
  decoder fallback unless a task explicitly changes that policy. Build its
  generated Android libraries first with `bash ../scripts/build-ffmpeg-android.sh arm64-v8a`.

Lyric parsing ports the macOS parsers into shared logic: `PrepareLyrics`,
`LrcLyricsParser`, `TtmlLyricsParser`, `LyricsTimeline` and
`LyricsAuxiliaryTracks`. Keep them behaviorally aligned with
`Airmedy/Infrastructure/Lyrics` and `Airmedy/Application/Lyrics`; Android owns
only presentation. Romanization comes from lyric content, not an offline engine.

Lyrics plugin management and lookup live in the shared `LyricsPluginService`.
Android owns ZIP and file I/O, DataStore, Lua JNI and HTTP. Its build packages the
macOS plugin bundle and compiles the shared `NativeLua` sandbox. Both automatic
playback lookup and Find Lyrics use this service.
Android prepares the returned content through the shared parser and persists
the chosen variant with its explicit format and credit.

Update notices use the shared `AppReleaseSource` and `UpdateNoticeStore` ports
and `CheckForAppUpdate` use case. Android owns GitHub HTTP access, DataStore
history and presentation; do not move those effects into common logic. Music
reads `Exodi-dio/Music` `music-X.Y.Z` releases directly, downloads the signed APK
with progress, and installs through its update `FileProvider`. Automatic notices
remain at-most-once; About's manual `checkNow` may include an already dismissed
release. Profile crop is interactive before private WebP persistence, and the
owner-requested muted banner/avatar hue blends only into theme surfaces, never
primary/text tokens.

## Mobile UI philosophy

The mobile app should feel calm, tactile, and intentionally lightweight: dark
or light content lives behind a small number of translucent glass controls.
Prefer visual hierarchy, motion, and spacing over dense chrome or decorative
surfaces. Do not copy desktop implementation details; preserve the same visual
intent using native Android Compose.

### Theme and colour

- `androidApp/ui/theme/AirmedyTheme.kt` and `AirmedyColors` are the single
  source of truth for app colours. Feature composables must consume these
  tokens rather than introducing raw `Color(...)` values.
- The supported modes are `System`, `Light`, `Dark`, and `Oled`; persist the choice
  through `ThemePreferences`. OLED inherits Dark foregrounds with pure black
  backgrounds and darker surfaces. Do not add dynamic artwork colours unless
  the task explicitly asks for them.
- Primary is monochrome: near-black `#0A0A0A` in light, white in dark, pure-white
  in AMOLED; `onPrimary` is inverted. Quality/selected accents are neutral, not rose.
  Inactive controls retain the normal theme foreground rather than adding a hue.
- Glass uses a translucent themed tint with a subtle `borderGlass`; it must
  remain legible in both modes.

### Glass navigation

- The active shell is the full BitChord five-tab interface: Home, Explore,
  Radio, Library, and Search. Visibility and order are persisted through
  `AppSettings.navigationTabIds`; invalid or empty selections are repaired, and
  Settings remains reachable from the top bar. Do not restore Airmedy's old
  four-tab navigation or Retro profile/banner UI.
- Library Show all uses BitChord's persisted sort menu and resolves the correct
  local detail type. Album/playlist details use the original search, frosted
  sort, collection menu and drag-reorder page; normal local playlist edits call
  the real membership/move callbacks, while Favorites cannot be manually
  reordered. Detail playback queues only the visible page's local tracks.
  Per-page and Library sorting persist through `AppUi.host`.
- Home, Library, Show all and Search share the original collection menu over
  local detail adapters. Normal playlists support five-entry pins and direct
  reorder. Now Playing dismisses before opening destinations; Radio uses real
  local queues or eligible Mood Radio seeds. Session-repeat exclusion and Stop
  on close are native playback behavior, not cosmetic preferences.
- Library's top bar opens History. Opening details clears covering special
  routes. Artist Show all uses `activeShelf`; back closes shelf, then reorder,
  then page. Do not leave ported screens without a reachable route.
- Use BitChord's own `GlassNavBar`/`FloatingBottomBar`, SF icons, labels,
  semantics, blur, motion, and selection behavior rather than Airmedy capsules
  or Material Symbol substitutes.
- Use Haze backdrop blur only with a corresponding `hazeSource`. Keep expensive
  blur scoped to the intended BitChord chrome rather than every row or card.
- `TopFadeBlur` uses the installed Haze mask API and respects Liquid Glass,
  Progressive Blur and reduced-blur settings. Home/artist lists supply scroll
  alpha and details publish `ArtworkPalette` for chrome. `BottomFadeScrim`
  follows mini-player state, and `FloatingBarsTapGuard` uses measured bar height
  (zero under Now Playing) so near-miss touches cannot reach underlying tracks.

### Interaction and accessibility

- Prefer restrained 200–300ms colour and state transitions; no abrupt selected
  states, colour flashes, or bouncy motion.
- Preserve 48dp minimum touch targets, system insets, resource-backed strings,
  and selected semantics so Compose UI tests and assistive technologies can
  identify every destination.
- New screens should compose inside the existing shell and preserve the
  selected destination; do not put app navigation state into `sharedLogic`.

## Kotlin and Android conventions

- Use the Gradle version catalog in `gradle/libs.versions.toml`; do not hardcode
  dependency or plugin versions in module build files.
- Keep the existing Android SDK policy unless a task explicitly changes it:
  `minSdk 31`, `compileSdk 37`, and `targetSdk 37`.
- Android 17+ LAN operations require `ACCESS_LOCAL_NETWORK`. Keep permission
  requests in the Android host and Sync UI; gate pairing, discovery, MQTT and
  sync service entry points. Denial must preserve pairing and offline playback.
- Expose asynchronous shared work as `suspend` functions and `Flow` where state
  updates are needed. Use structured concurrency and propagate cancellation;
  common code must not rely on `Dispatchers.Main`.
- Keep mutable UI state in Android ViewModels. Collect flows with lifecycle-aware
  Android APIs, and release listeners, jobs, and platform resources when their
  lifecycle ends.
- Put strings, icons, themes, and accessibility semantics in Android resources
  or Android UI code. Do not copy desktop Vue/Tailwind conventions into Compose.
- Add a test with each feature or fix: common business rules in `sharedLogic`
  common tests, Android adapter/ViewModel behaviour in Android host tests, and
  Compose UI behaviour in Android UI tests when UI is introduced.
- Long-running library downloads use an Android `dataSync` foreground service,
  with a user-visible progress notification and cancellation. The service owns
  MQTT only while a transfer is active; from a reconciliation request it may also
  keep the app-owned session awake, bounded, while the desktop prepares a plan.
  Do not introduce an always-on background connection without an explicit
  product requirement.

## Workflow and verification

1. Inspect the relevant module and this guide before editing. Keep iOS untouched.
2. Add or update tests with the change, using `kotlin.test` for shared logic.
3. Run the narrowest relevant Gradle task first. The baseline Android checks are:

   ```bash
   ./gradlew :sharedLogic:testAndroidHostTest
   ./gradlew :androidApp:assembleDebug
   ```

4. Run any Android-specific test task added by the feature. `task verify` at the
   repository root currently validates the desktop app only and does not replace
   these mobile checks.
   Never run tests on a physical Android device or emulator. Limit verification
   to host-side Gradle test, compile, and build tasks unless the user explicitly
   authorizes device or emulator testing.
5. Update this README and this guide whenever the mobile module graph, shared
   contracts, platform boundary, commands, or supported targets change.

## Mobile UI catalog maintenance

`mobile/catalog/ui/README.md` is the living catalog for Android Compose UI.

- Read it before changing Android navigation, themes, shared composables,
  screen layout, accessibility semantics, or Android UI tests.
- Update it in the same task whenever those areas change. Record the affected
  component contract, Home/navigation integration, or verification pattern so
  future agents do not need to rediscover it from source.
- Do not update the desktop `catalog/ui/README.md` for Android-only work.

## Out of scope until explicitly requested

- iOS implementation, Xcode project changes, and iOS test/build commands.
- Shared UI code or a cross-platform design system.
- Desktop backend, database, remote-control protocol, and Wails bindings.
- Production signing, publishing, CI, and release automation are owner-requested exceptions; use cloud-only `Music Signed APK` / `Mobile Release`, never commit keys.
