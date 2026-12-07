# Music Mobile Agent Guide

## Standalone migration status (2026-11-30)

This is now the Android app for **Tune** (formerly Music), an unofficial standalone derivative of Airmedy. Read root `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/IMPLEMENTATION_PLAN.md`, and the durable audits before editing.

- **Player-only 2026-12-05 scope:** the active branch starts from 2.0.5 `d3c1762` and ports only BitChord Now Playing, Lyrics, Queue and player-related settings/resources. Retro profile card/editor/accent is removed and must not return. Do not add BitChord Home, Library, Replay or detail screens to this slice. The old Airmedy mini player and remaining non-player screens stay intact. Tune 2.0.7 scopes SF Pro to those player panels, uses Tune type/Material switches in Playback settings, exposes BitChord's persisted full-screen-cover preference there, and keeps the player menu local/Tune-themed. Back returns other roots to Home before showing exit confirmation. Tune 2.0.8 consolidates all working player/audio settings into native Appearance, removes the Playback destination, uses native Lyrics settings, and renders Now Playing actions through Tune's anchored `ContextActionMenu` with Find lyrics and confirmed red deletion. Tune 2.0.9 adds the owner-referenced **Adaptive** player style under Appearance → Full-screen player → Player style, with full-bleed/card layouts and one contrast-safe cover palette across Now Playing/Lyrics/Queue; its circular action must remain the existing Tune three-dot menu, and Default/Legacy/Simple must not change. Tune 2.0.10 uses the regular Star/More `CircleGlyph`, removes Adaptive's lyric preview and volume slider, feathers full-bleed artwork, scales lyrics to 78%, and disables every player-specific Appearance switch except Full-screen cover art while Adaptive is selected. Tune 2.0.11 supersedes that lyric scaling: Adaptive Lyrics must retain the regular panel's typography, 30dp gutter/bleed contract, 54dp/60dp header, status and control layout, changing only colors. Adaptive uses a distinct secondary artwork swatch for all foreground controls rather than white/black; main omits origin/output captions and the duplicate footer More. Tune 2.0.12 replaces Adaptive's old deck with the owner-supplied Joi Tunes composition: one Shuffle/Previous/Play/Next/Repeat row, times/quality above a thumbed bar, output/Lyrics/Queue/More footer, and a reference Queue summary/rows. Output must invoke the real local sheet. Adaptive lyric font selection persists in Appearance with SF Pro default and Typewriter/Blackletter assets recorded in `JOI_TUNES_ADAPTIVE_REFERENCE.md`; regular lyric gutter/alignment and Arabic fallback remain intact. Update prompts reappear on every launch until installed; 2.0.12 also selects the highest numeric official release rather than trusting GitHub API order and rejects prereleases. Tune 2.0.13 makes the official Figma Dark launcher/About artwork permanent in default and night resources instead of switching to white in light mode; Material You monochrome remains separate, and the signed workflow rejects mismatched variants. Adaptive lyric fonts now number twelve, with static Regular/Bold instances and packaged OFL texts documented in `TUNE_2_0_13_TOUCHUPS.md`. Tune 2.0.14 keeps Adaptive's background/deck mounted across pane motion, uses a brighter dominant primary plus hue-distinct secondary controls, enables both blur switches, refines footer/card geometry, and adds persisted Appearance → Navigation dock → Show Insights with every other dock destination fixed. It must remain a prerelease while the owner iterates; stable 2.0.13 cannot discover it, so a later official version is required for the in-app update test. Tune 2.0.15 forced/disabled Adaptive's full-screen-cover switch without changing the saved preference for other styles. Tune 2.0.16 introduced a moderate top-aligned crop and a real same-crop 24dp bottom blur, scoped to a dedicated Adaptive hero slot only. Tune 2.0.17 uses the exact sampled lower-edge artwork RGB for Adaptive's background and smoothstep sharp/blur/background masks without an independent Main tint. Adaptive thumbnails/wide cards retain centered artwork; Default, Legacy, Simple, and every non-Adaptive cover retain their existing rendering. Production releases must always use the stable certificate and `me.misa198.airmedy.app`, with no generated-key fallback.

- `local/` owns persisted SAF folder selection, recursive audio scanning, metadata/artwork extraction, canonical local projection, and lifecycle-aware indexing.
- `AndroidSyncRuntime` / `AndroidLibrarySyncStore` and the Room active-snapshot tables are a **temporary compatibility bridge** for existing ViewModels, listening, lyrics, and playback. Do not add new desktop transport behavior. Replace desktop-pending mutations and legacy protocol concepts with local implementations before final completion.
- `MainActivity` no longer constructs the pairing/MQTT/discovery flow. The manifest no longer exposes the transfer service, pairing deep link, LAN/camera/multicast permissions, or cleartext traffic. Legacy transport files remain only where the bridge still references their models.
- Native FFmpeg/AAudio remains the sole decoder. `PlaybackAudioSource.kt` and the `FfmpegDecoder` context/source overloads support both app-private files and persisted `content://` audio descriptors for initial play, restore, and preload. Native `ffmpeg_player.cpp` duplicates the descriptor and reads/seeks it through a custom `AVIOContext` for the decode lifetime rather than reopening `/proc/self/fd`. Do not copy local audio into private storage and do not replace this with Media3 unless the owner explicitly changes the requirement.
- The visible Sync settings journey is replaced by `LocalLibraryContent` and `LocalLibraryUiState`. The legacy `SettingsSync` enum name remains temporarily for test/navigation compatibility and must be renamed in cleanup.
- The app label is Tune in all locales. Existing `music-X.Y.Z` tags and the repository name remain for updater compatibility; release assets are `Tune-X.Y.Z.apk`, with older Music assets still accepted. The inherited rose-primary rule below is superseded: monochrome light/dark/AMOLED is active; no pink/rose accent may return. Official Figma Music Dark adaptive, round, About, and Material You monochrome resources are in `androidApp/src/main/res`; default and night now deliberately share black artwork, so do not restore the white Default variant or replace it with custom note artwork. Source nodes and hashes are in `docs/research/PLATFORM_AND_BRANDING_RESEARCH.md`.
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
reads `Exodi-dio/Tune` `music-X.Y.Z` releases directly, downloads the signed APK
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

- The app shell owns the only bottom navigation: Home, Library, Search, and
  Settings. It floats above the navigation-bar safe area and must not be
  replaced by a standard docked `NavigationBar`.
- It is a true capsule: 72dp high, 36dp outer radius, 4dp inset, and a 64dp
  inner selection pill with 32dp radius. Preserve this radius relationship.
- Use Haze backdrop blur only with a corresponding `hazeSource`. Keep the
  strong 30dp blur scoped to this persistent nav rather than adding expensive
  blur effects to every list item or card.
- Icons are Material Symbols Rounded font glyphs via the `MaterialSymbol` composable (`me.misa198.airmedy.ui.components.MaterialSymbol`), loaded from `res/font/material_symbols_rounded.ttf`, never raw SVGs or legacy Material Icons. Pair each with its text label and provide Compose semantics/content descriptions.
- The selected pill is a single shared layer. It slides between tab slots with
  a soft, non-bouncy spring; it follows horizontal dragging continuously and
  selection changes only when the gesture ends in a tab's slot. Tapping a tab
  remains supported.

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
- Production signing, publishing, CI, and release automation are owner-requested exceptions; use cloud-only `Tune Signed APK` / `Mobile Release`, never commit keys. Releases are published by the owner's GitHub profile with only the normal APK, not by the Actions bot.
