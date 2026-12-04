# Music — Living Implementation Plan and Session Handoff

**Status:** Music 2.0.5 restored as owner-selected stable; 3.0.0 migration stopped by owner decision
**Owner:** GitHub user `Exodi-dio`
**Updated:** 2026-12-04
**Requirements:** [`PRODUCT_REQUIREMENTS.md`](PRODUCT_REQUIREMENTS.md)

> **Resume rule:** Read the product requirements, this entire plan, root `AGENTS.md`, upstream `AGENTS.md` files, and the latest repository state before editing. Update this file whenever a meaningful decision, completed task, blocker, source revision, CI result, or new owner instruction occurs. This document is the memory bridge for context compaction. Do not describe a feature as complete unless its code and relevant cloud verification are complete.

## 1. Current handoff summary

- The owner wants an extensive standalone local-first Android transformation of Airmedy, named **Music**, with PC sync removed and retained online lyrics/integrations.
- The exact original brief and a detailed expansion are preserved in `PRODUCT_REQUIREMENTS.md`.
- All builds/tests/releases must use GitHub-hosted cloud infrastructure. No emulator or physical-device testing is allowed; the owner tests releases.
- The owner now explicitly authorizes commits and pushes without repeated permission prompts and is waiting for a **signed APK** to test. Signing material must be supplied only through GitHub Secrets; never generate or commit release credentials in the source tree.
- Every subagent must use `nvidia/moonshotai/kimi-k3.1-pro#max` (or the exact maximum-context/max variant if model identifiers change). The configured delegation path repeatedly failed with response-header timeouts; the parent session completed all four audits directly and wrote them under `docs/research/`.
- Exact immutable upstream revisions are Airmedy `d828bcf0c4d58f35d319e566c917a2c3d51a3092`, BitChord `a085ac6fa7690f017f10ad49a22992c68061cd5f`, and Retro Music `41af88df479c9571592327d0ccc53901f6a67b6e`. Archive hashes and provenance are in `docs/UPSTREAM_SOURCES.md`.
- Public repository `https://github.com/Exodi-dio/Music` exists with default branch `main`. Baseline commit `e7c6e08` passed mobile CI run `46278052852`.
- Local-foundation commit `99b4b6f` added persisted SAF folder preferences, recursive scanning, metadata/artwork extraction, canonical local track projection, atomic Room snapshot replacement, lifecycle/observer indexing, content-URI playback/preload/restore, Local music settings, and pairing/service/manifest disconnection.
- CI run `46364867974` failed at compilation; both errors were fixed in `572993d` (`METADATA_KEY_CD_TRACK_NUMBER`, explicit `AirmedyPillButtonVariant.Primary`).
- CI run `46374067041` compiled successfully and ran **325 tests with exactly one failure**: `AndroidPlaybackRuntimeTest > recognizes content uri audio without treating ordinary paths as uris` at line 32. Root cause: host tests stub `android.net.Uri`, so the test returned false for a valid `content://` source; production behavior on a device was not the cause.
- The content-URI host-test fix is committed in `dd0d7b4`; commit `7d9bc7e` (documentation/audit handoff) passed GitHub Actions run `46405531711`, including all **325 host tests** and `assembleDevDebug`.
- Durable audits are complete: `BITCHORD_AUDIT.md` maps the 16,000+ line player/detail port and its real dependencies; `RETRO_MUSIC_AUDIT.md` maps Home shelves and profile/banner behavior; `AIRMEDY_AUDIT.md` maps sync removal; `PLATFORM_AND_BRANDING_RESEARCH.md` covers adaptive/monochrome/night icons and appearance limits.
- The owner explicitly directs a personal build and states licensing must not be a bottleneck. Requested BitChord fonts, vectors, effects, and Apple-style branding may be ported without holding for asset clearance; accurate upstream credits/modification records remain required, and Music must never claim Apple endorsement.
- The current implementation intentionally uses `AndroidLibrarySyncStore` and its reactive projections as a temporary compatibility bridge. Desktop-pending playlist/favorite mutations, sync protocol classes, transport dependencies, legacy names/tests, and runtime service code still require removal or local replacement.
- **Cloud-verified `8112354` slice:** monochrome light/dark/AMOLED accents, neutral quality badges, Figma Default/Dark adaptive/monochrome/night launcher resources, About/notification branding cleanup, Retro-style Home banner/quick actions/top/recent/favorite shelves, and local profile name/avatar/banner editing. New host tests cover shelf aggregation/limits/favorites/greeting. XML resource parsing passes locally; Kotlin compilation and tests passed in GitHub Actions run `46437653992`.
- Home profile images use the Android Photo Picker, `ImageDecoder` center-cropping (1:1 avatar, 21:10 banner), bounded WebP encoding, versioned app-private files, and DataStore metadata. The editor supports remove/reset and a compact-Home toggle; no broad storage permission is added.
- Commit `a9faff7` adds `Music Signed APK` cloud workflow and Music `2.0.0` version `14`. GitHub Actions run `46462619673` passed APK signature/ARM64 verification and uploaded artifact `Music-signed-arm64-v8a`: https://github.com/Exodi-dio/Music/actions/artifacts/15399864048/zip .
- The owner explicitly authorizes commits/pushes without repeated prompts and no local compilation or hardware testing.
- New Figma correction committed as `80d57bf` and cloud-verified in run `46522677964`: exact Default `2402:803` and Dark `2402:805` artwork for launcher/round/About, with a Figma-derived Material You mask and notification glyph. Old custom note resources are removed; source IDs/hashes are recorded in `PLATFORM_AND_BRANDING_RESEARCH.md`. CI compiled and tested the updated resources successfully.
- Commit `6a8fda0` bumped Music to `2.0.1` (`versionCode 15`). Cloud run `46544201579` passed signature, `aapt2` manifest, and ARM64 verification. Published release: https://github.com/Exodi-dio/Music/releases/tag/music-2.0.1 ; raw APK: https://github.com/Exodi-dio/Music/releases/download/music-2.0.1/Music-2.0.1.apk ; SHA-256 `386bf18d0de0a9d01612be5ace26193e5fd52abf6279ad1e6815021b07958f2f`.
- Signing-secret retention was attempted but the repository secret list remained empty afterward; this release used a cloud-generated key. Do not claim a persistent update signature until stable secrets are configured. Users upgrading from a differently signed test build may need to uninstall it first.
- Commit `6a8fda0` produced signed release `music-2.0.1` in run `46544201579` (success): https://github.com/Exodi-dio/Music/releases/tag/music-2.0.1 . Raw asset `Music-2.0.1.apk` is 21,030,675 bytes with SHA-256 `386bf18d0de0a9d01612be5ace26193e5fd52abf6279ad1e6815021b07958f2f`; `SHA256SUMS` is attached.
- The cloud workflow generated an ephemeral signing key, but GitHub secret retention did not persist (secret list remains empty). A previous build signed with another ephemeral key must be uninstalled before installing this one. Future updates need stable signing credentials.
- Commit `17e6881` produced release `music-2.0.2` in successful run `46613750061`. It corrects adaptive-icon safe-zone cropping, converts Figma artwork to 8-bit RGBA, adds default/night legacy icons, enables v1/v2 signing, and publishes both `Music-2.0.2.apk` (21,188,906 bytes, SHA-256 `50b7d087726dd5db046e5596e1ecf7f9fec3bc2bf0bb606207a616e06703ba45`) and unminified fallback `Music-2.0.2-unminified.apk` (73,042,067 bytes, SHA-256 `1cb9540c8b30448d510a1f30975b3540df410b496616c1c03a33d746a62acebd`). Release: https://github.com/Exodi-dio/Music/releases/tag/music-2.0.2 .
- **2026-12-01 install root cause found:** the published `2.0.2` APK contains `android:testOnly="true"`, so Android rejects it outside `adb install -t` with the generic “invalid package” message. The old workflow gate searched for `testOnly='-1'`, missed the actual value, and published the test-only artifact. The APK is correctly 16 KB ZIP/ELF aligned, so alignment was not the cause; v2-only signing is valid for the API 31 minimum. Fix: `android.injected.testOnly=false` in `mobile/gradle.properties` and on every Gradle build command, plus a `^testOnly=` badging gate. A stable PKCS12 signing key was also generated and stored in repository Actions secrets (`MOBILE_KEYSTORE_BASE64`, `MOBILE_KEYSTORE_PASSWORD`, `MOBILE_KEY_ALIAS`, `MOBILE_KEY_PASSWORD`); certificate SHA-256 fingerprint `46:0E:C9:13:AE:7C:98:35:5C:3F:AF:FC:39:9D:9B:6A:B5:0D:26:9B:DC:12:B6:95:6E:86:BA:AB:58:7C:A9:85`. The build workflow re-signs both APKs explicitly with `apksigner` v1+v2 using that key and verifies with `--min-sdk-version 21`. `2.0.3` (`versionCode 17`) is the first release built this way. The owner must uninstall any previous test-only/ephemeral-signed Music build once before installing `2.0.3`; later updates will share the stable signature.
- **2026-12-01 `2.0.3` published:** successful run `46632561771`; release https://github.com/Exodi-dio/Music/releases/tag/music-2.0.3 . `Music-2.0.3.apk` is 21,179,440 bytes, SHA-256 `0a13f01ffdf148c976983f5e4888b8ccff564fcb0845dcecbc3cc19a3670a615`; `Music-2.0.3-unminified.apk` is 73,228,345 bytes, SHA-256 `18c49ae477b20f984d196f211d21faccce92d7078f0566eb35f6fd187ecb840c`; `SHA256SUMS` is attached. Verified from the published asset: `versionCode 17`, `versionName 2.0.3`, no `testOnly`, v1 JAR signature present, v2 signature verified by CI, certificate fingerprint matches the stable key, native libraries remain 16 KB aligned, and `resources.arsc` is uncompressed and 4-byte aligned.
- Next: owner installs/verifies `2.0.3`, then redesign the Library landing and begin the BitChord screen port.
- **2026-12-01 owner verified `2.0.3` installs; `2.0.4` slice in progress:** the owner reported profile name/avatar/banner saves not registering, desktop-sync empty-state copy, tapped tracks showing the mini player then disappearing, and requested track deletion/selection, custom artist art, and an in-app updater. Changes made: `values-en`/`values` empty-state copy now points to choosing a device music folder; profile save allows a blank optional name and uses a robust shared `BitmapFactory` crop/scale pipeline so one bad image cannot abort the whole save; playback now logs/opens asset-descriptor fallbacks, continues when audio focus is denied, and surfaces `PlaybackState.Failed` in a toast instead of silently hiding the mini player; `LocalLibraryRuntime.deleteTracks` deletes SAF documents/files and reconciles, with three-dot delete plus long-press multi-select in `LibraryTracksContent`; `ArtistArtworkPreferences` + picker support custom artist art on artist list/detail screens; `GitHubAppReleaseSource` now reads `Exodi-dio/Music` releases, and the update dialog downloads the APK with byte progress, shows release notes, and launches the package installer through `FileProvider` (`REQUEST_INSTALL_PACKAGES`). Version is `2.0.4` (`versionCode 18`). Cloud compilation/tests and owner device verification are pending.
- **2026-12-01 `2.0.4` published and owner-installed:** Mobile CI run `46663184540` passed shared/Android host tests and debug assembly at `f76f0e5`; signed release run `46667176196` succeeded. Release https://github.com/Exodi-dio/Music/releases/tag/music-2.0.4 ; `Music-2.0.4.apk` is 21,216,360 bytes, SHA-256 `9c4076cdfdb7a601522cf111bb54bd48b40b3020bc68759ccc4a623ee830c355`, `versionCode 18`, stable certificate, no `testOnly`, v1+v2 signatures and 16 KB native alignment verified from the published asset. Owner confirms installation, profile image/name saves, and the playback error toast is now visible.
- **2026-12-02 `2.0.5` (`versionCode 19`) implementation, cloud verification pending:** owner reported a playback error on track tap and requested all music formats including Dolby, in-app delivery of these fixes, About → Check for updates, interactive PFP/banner crop/resize, and restrained profile-image color adaptation. `ffmpeg_player.cpp` now duplicates each open SAF descriptor and feeds FFmpeg through custom `AVIOContext` read/seek callbacks instead of reopening `/proc/self/fd`, retains the descriptor for the decode lifetime, supports nonseekable providers, and includes FFmpeg error detail. `LocalAudioRules.kt` adds AC3/EAC3/EC3/AC4, DTS/TrueHD/MLP, Matroska/WebM, AMR, AIFF/WAV variants, tracker and other decoder-supported audio extensions (not DRM-protected M4P or MIDI synthesis). `ProfileImageCropDialog.kt` + `LocalImages.cropToCache` provide drag/pinch/slider crop geometry before normal private WebP persistence. `ProfileAccent.kt` extracts a muted dominant hue from banner/avatar; `AirmedyTheme.withProfileAccent` blends only 3.5–9% into background/glass/surfaces and preserves monochrome primary/text. `AppUpdateViewModel.checkNow` uses shared `CheckForAppUpdate(includeShown=true)`, and About exposes checking/up-to-date/failure status while retaining the existing release-notes/download-progress/APK-install dialog. Tests added for formats, crop geometry and dismissed-release manual recheck. Modified paths also include `App.kt`, `AppDestinationModels.kt`, `MainActivity.kt`, `AppDestinationContent.kt`, `AboutContent.kt`, `ProfileEditorSheet.kt`, string resources, `music-signed-build.yml`, and mobile docs. Owner device verification is required for actual codec/provider playback and installer behavior.
- **2026-12-02 `2.0.5` cloud-verified and published:** commit `d3c1762` passed Mobile CI run `46744595811` (shared tests, Android host tests including new format/crop/manual-update tests, native compile, debug assembly). Signed run `46746265701` succeeded and published https://github.com/Exodi-dio/Music/releases/tag/music-2.0.5 with rendered “What's new” notes. Verified from the downloaded release asset: `Music-2.0.5.apk` is 21,285,992 bytes, SHA-256 `0932a0139995d6e99195c5a6fb45a23419e5e111ee1f8dabb11f9192e5de263e`; unminified APK is 73,420,932 bytes, SHA-256 `7c2d6dc3799bf3b08073c6d6851d6c1b4c48223e44d3b406735a58eb2d89da9d`. Manifest is `versionCode 19` / `2.0.5`, no `testOnly`; stable certificate fingerprint matches, v1+v2 signing and ARM64 FFmpeg libraries are present. The 2.0.4 updater should discover this release automatically; the new manual About check becomes available after installing 2.0.5. Actual SAF/provider playback, crop gestures, tint appearance and package-install flow still require owner device verification.
- **2026-12-02 new authoritative milestone — FULL BitChord experience migration:** the owner replaced the previous limited UI-port direction. Read [`BITCHORD_FULL_MIGRATION.md`](BITCHORD_FULL_MIGRATION.md) before any UI work. Every active screen, font, icon, effect, sheet, option and customization must come from BitChord's real implementation; only Music branding stays. Retro Home PFP/banner/editor/profile-accent work is superseded and must be removed during shell replacement. Use BitChord ONLINE Artist/Album/Playlist detail presentation, never its offline detail layout. Add useful online features, but every artist metadata/image/recommendation lookup must be anchored solely in local tracks/embedded metadata. Artist structured data and images require persistent offline caching, not memory LRU. Keep Music's native FFmpeg/AAudio, SAF/local library, lyrics, queue, metadata, integrations and updater; no streaming playback dependency. A dedicated monitor (`ses_dcc58f551ffee2OSJsOAraTmYR`) watches scope/continuity. Workers for full UI, online enrichment and architecture were spawned with the required max model; initial provider 429/overload failures are being retried. Full source audits and foundations are next; no partial approximation or release will be represented as the requested migration.
- The owner has explicitly authorized commits and pushes without repeated permission prompts; all builds/tests remain cloud-only.
- **2026-12-03 migration recovery:** the BitChord source port is active under `mobile/androidApp/.../bitchord` (five-tab shell, original player/Lyrics/Queue, online detail, theme/resources, permanent artist cache, settings and adapters), but it remains functionally incomplete. Mobile CI run `46899794257` at `b7dde1e` failed in `compileDevDebugKotlin`; repairs through `16da3a4` restored Kotlin compilation and all 351 Android host tests, and `bba82dc` removed the CommonMark packaging collision. **Cloud-verified checkpoint:** Mobile CI run `46948458388` at `bba82dc` passed shared tests, all Android host tests, `assembleDevDebug`, and debug artifact upload. This is not a signed release or visual/functional parity evidence; Music 2.0.5 at `d3c1762` remains the latest installable release.
- **Cloud-verified settings/dialog slice:** `70b5093` passed Mobile CI run `46977943061`, including shared tests, Android host tests (with lyric-preference mapping coverage), debug assembly and artifact upload. Original Lyrics Sources, Translation Language, Signature API and Spotify Canvas dialogs are routed; lrc.red/LRCLIB settings map to the real plugin service; Now Playing can fetch/select providers; BitChord's updater presentation uses Music's downloader/installer. Dead Drive/party/streaming-source controls are hidden rather than left as no-op destinations.
- **Cloud-verified Account/provider/appearance slice:** `fe7ab60` passed Mobile CI run `47000973676`, including shared tests, Android host tests, debug assembly and artifact upload. Last.fm options/thresholds feed actual submissions; installed custom lyric providers are visible/selectable by stable ID; selected font/theme drives the mounted theme. The Account screen intentionally omits streaming-account/party sections and currently has no real ListenBrainz/Discord backend, so it is not being called 1:1 complete.
- **Cloud-verified Replay slice:** `50deb10` passed Mobile CI run `47036649833`, including shared tests, Android host tests, debug assembly and artifact upload. Original Replay page/stories/poster sharing uses Room listening history and local navigation. Earlier host failures fixed missing-track day/hour contamination and actual zoned-hour accounting; the final assertion correction recognizes that November 30 belongs to the current week but not December. Temporary debug output was removed.
- **Cloud-verified permanent artist cache:** `fb922a2` passed Mobile CI run `47046302049`, including shared tests, Android host tests, debug assembly and artifact upload. Complete provider/local page/evidence JSON, metadata merging, stable-ID recomposition and required-artwork atomic commits are verified. The earlier `initialPage`/internal-visibility compile failures were fixed before the green run.
- **Cloud-verified song-action slice:** `6be4ec0` passed Mobile CI run `47084675848`, including shared tests, Android host tests, debug assembly and artifact upload. Original song menus and playlist picker now use real local actions/membership/favorites, multi-song/Queue selections and explicit-only creation. Earlier call-site/filter/width compile failures were corrected before this green run.
- **Cloud-verified confirmation slice:** `98f52cd` passed Mobile CI run `47088161629`, including shared tests, Android host tests, debug assembly and artifact upload. Bit-perfect and fixed-volume actions now use BitChord confirmations and real preference writes.
- **Cloud-verified navigation slice:** `4468424` passed Mobile CI run `47097361755`, including shared tests, Android host tests, debug assembly and artifact upload. Persisted tab visibility/reordering changes the real shell immediately and repairs hidden selections; invariant tests pass.
- **Cloud-verified delete slice:** confirmed SAF deletion passed at `3ed58c7` / run `47105237959`; the explicit `LocalDeletionAction` gate and its tests passed at `7bc324e` / run `47109056684`. Presentation/dismissal performs no write and confirmation deletes only the selected ID, with provider errors surfaced by the existing host.
- **Cloud-verified owner scope refinement:** `6afb66c` passed Mobile CI run `47124429210`. The owner explicitly scrapped the tag editor and excluded ListenBrainz/Discord; uncommitted tag codec/test files were deleted. ListenBrainz preferences/dialog and the Discord route are removed, Last.fm is the sole scrobbling integration, and Settings/updater locales use Music identity.
- **Cloud-verified consolidated cleanup/queue slice:** `d8e10b4` passed Mobile CI run `47165752959`, including shared tests, Android host tests, debug assembly and artifact upload. Earlier `47148635492` (shared models/preview) and `47160718572` (obsolete Airmedy UI tests) were repaired without deleting retained model/playback coverage. Queue removal uses real native transitions, swipe honors Play Next preference, and Replay genres open local detail.
- **Cloud-verified final settings slice:** `e66c541` passed Mobile CI run `47179561094`, including shared tests, Android host tests, debug assembly and artifact upload. Unsupported streaming/output/performance controls are removed; Local Music uses real SAF roots, indexing/errors, add/remove and reconciliation.
- **Cloud-verified Replay Year and branding checkpoints:** `4c9fe76` passed Mobile CI run `47199990822`; the corrected localized-resource commit `48b53a0` then passed full Mobile CI run `47205303680`, including shared tests, Android host tests, debug assembly and artifact upload. Earlier Replay Year badge/lead-artist failures were repaired without changing expected behavior. All nine original year sources use local history and isolated native FFmpeg decks. Home mood opens Explore, party controls stay excluded, About exposes manual updates, and Music 3.0.0 (`versionCode 20`) metadata is prepared.
- **Release gate corrected:** signed run `47206449697` at `48b53a0` was canceled before publication because the route/functional audit was still open. It did not publish a 3.0.0 APK; Music 2.0.5 remains the latest owner-installable release. A green compile alone is not a release gate.
- **Cloud-verified Library/playlist slice:** `7c45b8a` passed full Mobile CI run `47282541134`, including shared tests, Android host tests, debug assembly and artifact upload. The earlier `809664f` / `47266956077` run failed only at the ported menu's Haze package import and was repaired with Music's installed `haze.blur.materials` API. Implemented behavior includes visible persisted Library sorting, independent album/playlist sorting, original detail search/frosted-sort/browse menus, local playlist rename/delete/remove/reorder, correct Show all routing and local-content visibility. The original reorder editor uses `setVideoId ?: videoId`, real `onTrackMove` calls with monotonic timestamps, and playlist-scoped removal; detail playback queues only displayed local tracks. Production paths and tests are listed in commit `809664f`; coverage includes sort serialization, visible queues, null remote IDs, move/projection/reconciliation round trips and invalid permutations. Owner device acceptance remains separate.
- **Cloud-verified native Queue parity slice:** `2c6a8ec` passed full Mobile CI run `47305519539`, including shared tests, Android host tests, debug assembly and artifact upload. Earlier `6bfa36f` / `47299294317` found a stale bypassed-user marker; `retainTiers()` after semantic jumps fixed it without weakening the assertion. Shared `PlaybackQueue`/`PlaybackQueueTimeline` now preserve user/context/autoplay identities, insertion, semantic jumps, history replay, upcoming-only Clear, consumed-user pruning and tiered shuffle. `MusicNowPlaying` uses persisted markers and scoped user Clear; FFmpeg/AAudio is unchanged. Owner device acceptance remains separate.
- **Cloud-verified final-route slice:** `8b0ac9d` passed full Mobile CI run `47317771797`, including shared tests, Android host tests, debug assembly and artifact upload. Now Playing opens real album/artist/playback-source destinations; Radio plays local queues or eligible Mood Radio; Home, Library, Show all and Search mount real collection actions. Playlist cards support five-entry pins, rename/delete and direct reorder. Stop on close reaches `PlaybackService.onTaskRemoved`, and Don't repeat suggestions excludes session-played plus active-queue IDs. Video-only Smart version alignment is hidden. Source/seed/pin/task/exclusion tests passed; owner device acceptance remains separate.
- **Cloud-verified reachability audit repair:** `aad04b7` passed full Mobile CI run `47322055241`, including shared tests, Android host tests, debug assembly and artifact upload. Library exposes its original History route, opening a detail clears covering special routes, and artist shelf Show all/back uses real nested state with tested shelf/reorder/page priority. No known active-route gap remains; owner device acceptance is still required and is not implied by host verification.
- **Cloud-verified Appearance/effects closure:** `8a3664c` passed full Mobile CI run `47345515053`, including shared tests, Android host tests, debug assembly and artifact upload. Earlier `47343332357` failed on an ambiguous Haze constructor and was repaired with an explicit no-tint list. Real `TopFadeBlur`, `BottomFadeScrim` and `FloatingBarsTapGuard` are mounted with root `hazeSource`, Home/artist scroll alpha, detail-palette chrome and measured bar height. Progressive Blur uses Music's Haze mask API and has a complete preference-gate test. Owner visual/device acceptance remains separate.
- **2026-12-05 owner rollback decision:** the owner explicitly chose to scratch the migration build and remain on Music 2.0.5. Further 3.0.0 migration work is stopped. Music 2.0.5 is again the recommended installable build: https://github.com/Exodi-dio/Music/releases/tag/music-2.0.5 with APK SHA-256 `0932a0139995d6e99195c5a6fb45a23419e5e111ee1f8dabb11f9192e5de263e`. Published history is preserved; no claim is made that 3.0.0 was fixed or accepted.
- **2026-12-05 acceptance blocker under diagnosis:** the owner reports that both `Music-3.0.0.apk` and the unminified build close before showing UI on Android 14, after the splash/notification-permission phase. The supplied recording shows the close but no exception text. Native FFmpeg libraries and their dependencies are present, and minification is ruled out by the identical unminified failure. No root cause has been established and no code fix has been claimed. The next required evidence is the device `FATAL EXCEPTION` stack trace; 3.0.0 is not owner-accepted.
- **Music 3.0.0 published for owner acceptance:** signed run `47353320514` succeeded at `92ea5d5` after the digest-format correction in `92ea5d5` itself. Release https://github.com/Exodi-dio/Music/releases/tag/music-3.0.0 . `Music-3.0.0.apk` is 32,844,450 bytes with SHA-256 `92b63bc18e57afc0ec14e89322501a42f41daf0a53e0b2d9e02f9745eb71a65d`; `Music-3.0.0-unminified.apk` is 184,503,845 bytes with SHA-256 `9ff7a30aabc653a559975d9bfdc99c15201563bb68784ce3fff38bcf74fdbac8`. The workflow verified `versionCode 20` / `3.0.0`, no `testOnly`, stable certificate `460ec913ae7c98355c3faffc399d9b6ab50d269bdc12b6956e86baab587ca985`, v1+v2 signatures, ARM64-only FFmpeg and 16 KB alignment before publication. Both assets were downloaded afterward and `sha256sum -c SHA256SUMS` passed. Earlier `47347491658` stopped before publication only because the expected digest used colons; it released nothing. Owner device/visual acceptance is now the remaining gate.

## 2. Status vocabulary

- **Planned:** desired work, not started.
- **Auditing:** source or platform behavior is being investigated.
- **In progress:** implementation has started but is not verified.
- **Implemented:** code is present; verification may remain.
- **Cloud-verified:** the stated GitHub Actions check passed for the relevant commit.
- **Owner-verified:** the owner confirmed behavior on their device.
- **Blocked:** a concrete dependency prevents progress; record evidence and workaround.
- **Deviation:** implementation differs from the requested/reference behavior; record why and seek owner review where needed.

## 3. End-state architecture (provisional until audits complete)

```text
GitHub Actions (tests, lint, native dependencies, APK, release)
                              |
                              v
Music Android app (standalone, local first)
  BitChord five-tab shell + monochrome/AMOLED themes + configurable navigation
      |-- Home / Explore / Radio / Library / Search: BitChord UI + local data
      |-- Online Artist / Album / Playlist detail: BitChord UI adapters
      |-- Replay / History / Settings: BitChord UI + Music services
      |
      +-- Local data layer
      |     SAF trees -> live observer + reconciliation -> metadata/artwork
      |     -> Room entities/relations -> reactive repositories
      |     -> metadata reading / custom artist art / confirmed deletion
      |
      +-- Playback layer
      |     Native FFmpeg/AAudio service + persistent local queue + audio focus
      |     SAF/document descriptors + app-private synced-file compatibility
      |     -> BitChord-derived Now Playing / Queue / Lyrics UI
      |
      +-- Lyrics layer
      |     embedded + sidecar + retained providers
      |     -> line timing + true word timing parser/renderer
      |
      +-- Optional integrations
            retained lyrics/artwork providers + Last.fm/scrobbling
            (no desktop pairing, MQTT, PC transfer, or PC discovery)
```

### Design constraints

- Preserve Airmedy's module boundaries unless PC-sync removal or local-first architecture makes a boundary obsolete.
- Prefer adapting existing metadata/playback code over introducing parallel implementations.
- Port UI separately from upstream streaming/network models. Create explicit local adapters rather than leaking BitChord API models into Music's database.
- Use stable track identity based on persisted document URI plus provider/file identity where available; do not assume a path remains sufficient after moves.
- Maintain reactive single sources of truth for library, queue, appearance, navigation, and profile state.
- Expose no placeholder settings. Either wire a setting to behavior or leave it out until implemented.

## 4. Upstream audit register

### Airmedy

- Repository: `misa198/airmedy`, default branch `master`.
- Verified from upstream README through `raw.githubusercontent.com`:
  - GPL-3.0 license; copyright misa198; third-party notices exist.
  - Current desktop is native macOS; Android app is under `mobile/`.
  - Android 12/API 31 minimum; compile/target API 37.
  - JDK 21, Gradle wrapper 9.5.0, AGP 9.3.1, Kotlin Multiplatform 2.4.10, Compose Multiplatform 1.11.1, Room 2.8.4.
  - Android playback has native FFmpeg/AAudio components and lyrics plugins/Lua.
  - CI has separate `mobile-ci.yml`, `mobile-build.yml`, and `mobile-release.yml` workflows.
  - Android is presently a companion using signed desktop sync/MQTT, but its Compose app is independently structured.
  - Desktop supports tag/artwork editing and rich lyrics; Android feature parity must be audited, not assumed.
- `mobile/README.md` confirms native Jetpack Compose UI, `androidApp` Android adapters/UI, and `sharedLogic` platform-neutral business logic. It explicitly describes PC sync components targeted for removal.
- **Pending:** exact commit SHA, file inventory, local scanner/metadata capabilities, build scripts, license texts, sync coupling, and test/build baseline.

### BitChord

- Repository: `kushagrasinghx/BitChord`, commit `a085ac6fa7690f017f10ad49a22992c68061cd5f`, GPLv3.
- Complete port map in `docs/research/BITCHORD_AUDIT.md`.
- Player sources: `sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/player/` (`NowPlayingScreen.kt` 4,767 lines, `PlayerLyrics.kt` 3,330, `PlayerQueue.kt` 1,249, plus controls, motion, artwork, sheets, side panels, and host adapters).
- Detail sources: Android `app/.../ui/screens/DetailScreen.kt` (2,535 lines) handles Artist, Album, and Playlist through `DetailPage`.
- Typography/colors: `app/.../ui/theme/Theme.kt` and five SF Pro Display OTFs. Icons: `ui/icons/SfIcons.kt`, shared `BitChordIcons`, and Jetpack SF Symbols dependency.
- Infrastructure required with the screens: Haze/LiquidGlass, Coil artwork, synced word-growth lyrics, queue selection/reorder, player sheet motion, haptics, and Compose resources.
- Adaptation boundary: map local tracks/queue/lyrics into BitChord-shaped models; hide streaming-only branches without redesigning the visuals. The large `NowPlayingScreen` requires an owner device check for DEX/ART verification despite passing host compilation.

### Retro Music

- Repository: `RetroMusicPlayer/RetroMusicPlayer`, commit `41af88df479c9571592327d0ccc53901f6a67b6e`, GPLv3.
- Complete Home/profile map in `docs/research/RETRO_MUSIC_AUDIT.md`.
- Home shelves order: Top artists, Top albums, Recent artists, Recent albums, Favorites; empty shelves omitted and previews capped at five.
- Profile/banner: 21:10 rounded banner, 52dp scrim, circular avatar, welcome/name text; `UserInfoFragment` uses Photo Picker and saves 2048px-max WebP as `banner.jpg`/`profile.jpg`, with the name in preferences.
- Adapt in Compose against Music's SAF/Room projections; do not import Retro Fragments, Glide, or MediaStore repositories.

### Apple Music rebrand references

- Research in `docs/research/PLATFORM_AND_BRANDING_RESEARCH.md`.
- The owner requests the iOS 27-style black/white rebrand and explicitly directs a personal build; use faithful Apple-style typography, vectors, and monochrome treatment without claiming Apple endorsement.
- Adaptive launcher icons support a monochrome layer for Material You; night-qualified resources can select light/dark artwork, but launcher caching means immediate switching cannot be promised on every device. Provide an in-app icon/appearance path and document the limit.

## 5. Decision log

| ID | Date | Decision | Rationale | Status |
|---|---|---|---|---|
| D-001 | 2026-11-29 | Base the product on Airmedy Android, not its current macOS desktop. | Owner requested Airmedy mobile transformation; Android Compose code is the relevant base. | Active |
| D-002 | 2026-11-29 | Build a standalone local app and remove the entire PC companion path, while preserving non-PC online integrations. | Explicit owner requirement; avoids retaining dead pairing/sync infrastructure. | Active |
| D-003 | 2026-11-29 | Use a hybrid of general Airmedy shell, BitChord screen experiences, and Retro Home information architecture rather than replacing the whole app with another upstream. | Preserves requested UI identity and reduces unrelated rewrites. | Superseded 2026-12-02: full BitChord shell replacement; Retro profile/banner removed |
| D-004 | 2026-11-29 | Treat live folder sync as observation plus periodic reconciliation. | SAF/document providers do not uniformly provide reliable recursive filesystem events; safety reconciliation prevents missed changes without manual scans. | Provisional |
| D-005 | 2026-11-29 | Distinguish true word-timed lyrics from estimated word highlighting. | Timing accuracy and honest UX are required. | Active |
| D-006 | 2026-11-29 | Do not promise automatic launcher-icon switching until Android/launcher capabilities are verified. | Adaptive monochrome icons and in-app dark themes are platform-supported; launcher icon resource refresh varies by Android/launcher. | Resolved: adaptive/monochrome/night resources plus documented caching limit; selector fallback if device testing requires it |
| D-007 | 2026-11-29 | Use jsDelivr/raw endpoints for source acquisition while GitHub git/codeload endpoints time out. | Verified reachable read-only alternatives; implementation can continue without weakening source provenance. | Superseded: `--resolve` workaround restores API/codeload access |
| D-008 | 2026-11-29 | Keep requirements and this living plan in `docs/`, with root instructions pointing to them. | Owner requires durable planning across context compaction. | Active |
| D-009 | 2026-11-30 | Treat licensing/provenance as a recording duty, not a gate, for this personal build. | Owner explicitly said licensing must not bottleneck implementation and requested faithful BitChord/Apple assets. | Active; never claim official endorsement |
| D-010 | 2026-11-30 | Detect content audio sources with a pure scheme-prefix check, not `android.net.Uri`. | The URI class is stubbed in host tests; production and tests must make the same decision. | Active |

## 6. Work breakdown and progress

### Phase 0 — Source, governance, and reproducible baseline

- [x] Locate the three requested upstream repositories.
- [x] Preserve the owner's exact request and polished detailed brief.
- [x] Establish this living handoff document.
- [x] Record exact upstream commit SHAs and source-archive hashes.
- [x] Import Airmedy Android source and required root scripts/license/notices without unrelated desktop product code (frozen upstream iOS scaffolding remains untouched inside `mobile/`).
- [x] Read every applicable `AGENTS.md` in imported source; update inherited guides when Music changes their contracts.
- [x] Import license texts and create a third-party provenance register.
- [x] Complete BitChord and Retro reference audits using the acquired immutable snapshots.
- [x] Recover normal GitHub CLI/API access or document an authenticated alternative for repository/release operations. (`--resolve` workaround documented below.)
- [x] Obtain owner confirmation, create the requested GitHub repository, and establish the default branch.
- [x] Reproduce the unmodified Android baseline in GitHub Actions before feature changes: run `46278052852`, success.
- [x] Record baseline build/test failures separately from new regressions: no baseline failure; initial run succeeded.

### Phase 1 — Standalone local core

- [x] Map every PC-sync type, service, deep link, permission, dependency, UI destination, schema field, and background job. (`AIRMEDY_AUDIT.md`)
- [ ] Remove pairing/sync UI and behavior incrementally while retaining useful offline database/playback functionality. (Manifest and composition root disconnected; dead code and bridge cleanup remain.)
- [ ] Replace desktop snapshot activation with local library repositories and a standalone empty/onboarding flow. (Atomic local snapshot replacement works through the compatibility bridge; standalone repositories/onboarding remain.)
- [x] Implement persisted SAF audio tree selection and multi-root folder management.
- [x] Implement initial recursive indexing and incremental live reconciliation.
- [x] Add local metadata extraction, normalized track/album/artist relations, search, and reactive updates. (Initial platform extractor + existing reactive projections; richer tag/relation work remains.)
- [ ] Verify offline playback, persistent queue, audio focus, notification controls, and large-library lazy loading. (Content-URI playback path implemented; owner device verification pending.)
- [x] Add unit tests for local identity, reconciliation, offline provider behavior, and revoked roots.

### Phase 2 — Brand and design foundations

- [ ] Inventory all Airmedy/pink assets and accent tokens, including hard-coded colors and imported illustrations. (Visible theme/launcher/About assets audited; legacy sync strings and internal package names remain.)
- [ ] Apply Music name/application ID/deep links/notifications/about branding. (Visible app label, launcher, About links/artwork, and notification small icon updated in working tree; package/deep-link cleanup remains.)
- [ ] Implement monochrome light/dark semantic color schemes and eliminate pink highlights. (Implemented in working tree; cloud verification pending.)
- [ ] Implement System/Light/Dark/AMOLED settings with immediate state propagation and persistence. (Existing settings retained; OLED palette already present and monochrome update pending CI.)
- [ ] Create or legally reuse black/white Music launcher artwork and adaptive/monochrome layers. (Original Music-note vector, night colors, and monochrome layer implemented in working tree.)
- [ ] Implement the verified launcher-mode mechanism or document its limitation and provide a reliable icon selector fallback. (Night-qualified resources and caching limitation documented; owner device verification pending.)
- [ ] Establish shared motion, sheets, icon, font, and reduced-motion behavior needed by ported screens.

### Phase 3 — BitChord UI port

- [x] Produce a file-by-file port map and dependency allowlist. (`BITCHORD_AUDIT.md`)
- [ ] Port typography and licensed/reusable vector/icon/font assets with provenance.
- [ ] Port shared sheets, transitions, effects, gestures, and accessibility behavior.
- [ ] Port Now Playing and connect it to Music's local queue/player state.
- [ ] Port Queue and implement all visible local queue controls.
- [ ] Port Lyrics and connect embedded/sidecar/provider lyrics.
- [ ] Port Artist and connect local artist metadata, albums, tracks, and custom art.
- [ ] Port Album and connect local album tracks/metadata/art.
- [ ] Port Playlist and connect local playlists/favorites/reordering.
- [ ] Remove or deliberately adapt streaming-only controls without leaving dead actions.
- [ ] Add state/reducer/parser tests and cloud-feasible screenshot checks.

### Phase 4 — Retro Home, profile, and redesigned Library

- [x] Audit Retro Home and profile/banner sources and license. (`RETRO_MUSIC_AUDIT.md`)
- [ ] Implement local listening-history/top/recent queries needed by Home shelves. (Reactive aggregation over existing local flows implemented in working tree with bounded pure-function tests.)
- [ ] Build Retro-inspired Home structure in Music Compose components. (21:10 profile/banner, quick actions, five Retro shelves, and retained Airmedy track sections implemented in working tree.)
- [ ] Implement profile name/avatar and banner selection, cropping, persistence, reset, and responsive rendering. (Photo Picker + `ImageDecoder` crop + private WebP + DataStore implemented in working tree; owner device verification pending.)
- [ ] Redesign Library landing information architecture and polished navigation to each collection.
- [ ] Add empty/loading/error/offline states and accessibility. (Home loaded/empty states and action semantics added; broader error/accessibility audit remains.)
- [ ] Verify Home and Library at phone/foldable/tablet widths using cloud-feasible tests.

### Phase 5 — Advanced local media features

- [ ] Implement metadata/artwork source precedence and bounded caches.
- [x] Owner explicitly removed the tag editor on 2026-12-03; keep metadata reading and confirmed deletion, with no tag-writing surface.
- [ ] Implement custom artist image selection/crop/reset.
- [ ] Implement safe track deletion and associated library/queue/playlist cleanup.
- [ ] Implement embedded and sidecar lyrics source priority.
- [ ] Implement line-synced karaoke and seek behavior.
- [ ] Implement true word-timed parsing and word-for-word karaoke, seeking, and playback-speed behavior.
- [ ] Add comprehensive malformed-input, timing, Unicode, and provider-offline tests.

### Phase 6 — Navigation, settings, and offline-player polish

- [ ] Add validated show/hide/reorder navigation configuration with immediate updates.
- [ ] Audit all existing settings and remove companion-only settings.
- [ ] Implement the useful missing settings listed in the product brief by category.
- [ ] Add storage/cache management, ignore/filter rules, playback/audio behavior, sleep timer, and lyrics/artwork preferences.
- [ ] Add settings/schema migrations and restoration-safe defaults.
- [ ] Audit accessibility, reduced motion, contrast, large fonts, and TalkBack semantics.
- [ ] Profile architecture statically and through host benchmarks where possible; no hardware profiling.

### Phase 7 — Cloud verification and releases

- [ ] Run host unit tests in GitHub Actions.
- [ ] Run Android lint/static analysis in GitHub Actions.
- [ ] Assemble debug/release APKs entirely in GitHub Actions.
- [ ] Generate checksums and provenance/build metadata.
- [ ] Publish an owner-testable GitHub Release with a cloud-signed APK, accurate notes, and known limitations; signing credentials stay exclusively in GitHub Secrets.
- [ ] Update this plan with workflow/run/release URLs and results.
- [ ] Convert owner device feedback into new checklist entries and repeat cloud verification.

## 7. Verification matrix

| Area | Cloud host tests | Cloud build/static checks | Owner device verification later |
|---|---|---|---|
| Local indexing | identity, diff/reconcile, malformed tags, filters | lint + unit test task | real SAF providers, large libraries |
| Live sync | event coalescing and reconciliation logic | WorkManager/lint checks | provider-specific event timing |
| Playback | queue reducers, persistence, restore logic | service/manifest/lint | codecs, Bluetooth, interruptions |
| Lyrics | embedded/sidecar/word parsers and timing | unit tests + screenshot tests if stable | perceived motion/readability |
| UI port | navigation/state tests, optional screenshot goldens | Compose compile/lint | visual parity, gestures, sheets |
| Themes/icons | resource validation and settings tests | `assemble`/resource lint | launcher caching and themed icon rendering |
| Tags/deletion | validation, errors, precedence | lint/unit tests | write permission and codec coverage |
| Release | checksums, workflow provenance | APK assembly | installation and upgrade |

## 8. Risks and mitigations

1. **Very large cross-codebase UI port:** isolate adapters and shared design primitives; port screen families incrementally with working builds.
2. **Source/asset records:** preserve upstream credits, revisions, and modification notices. The owner explicitly directs a personal build and says licensing must not bottleneck implementation, so incomplete proprietary-asset review is not a reason to defer requested screens, fonts, vectors, or branding.
3. **FFmpeg/native CI complexity:** reuse Airmedy's pinned scripts/workflows and checksums; cache dependencies only when reproducible.
4. **SAF live-event inconsistency:** combine observers, lifecycle resumes, and WorkManager reconciliation; test logic in host tests and disclose provider dependence.
5. **Launcher icon dark-mode limitations:** research real resource/alias behavior, avoid fake claims, and include an in-app selector fallback.
6. **Word-timed source availability:** support real enhanced LRC/word metadata where present; label any estimation and never degrade into false precision.
7. **Tag-write corruption/provider denial:** restrict supported formats, use safe writes where possible, surface errors, and test parser/validation logic.
8. **Network acquisition/access:** raw/jsDelivr mirrors provide source reads; exact revisions/hashes are mandatory. GitHub mutations require working authenticated access.
9. **Unverified visual claims:** no hardware screenshots are generated locally. Use source comparisons and cloud screenshot tests where possible; owner verifies final on-device appearance.

## 9. Delegation register

| Audit | Session | Model requirement | State |
|---|---|---|---|
| Airmedy Android architecture and PC-sync coupling | Original `ses_dd8dfe64bffeBCf6V0676J4cVh`; replacement `ses_dd809a69fffeC202Xr7Tj8jubx` failed | Kimi K3.1 Pro `#max` | Complete by parent; `research/AIRMEDY_AUDIT.md` |
| BitChord six screen families/assets/licenses | `ses_dd8dfe5f2ffelsucy3mCMFq2pD` failed | Kimi K3.1 Pro `#max` | Complete by parent; `research/BITCHORD_AUDIT.md` |
| Retro Home/profile/banner | Original `ses_dd8dfe5caffeSiL3kGuRNB506p`; replacement `ses_dd80f3f24ffe9nqrODBxVwv5J7` failed | Kimi K3.1 Pro `#max` | Complete by parent; `research/RETRO_MUSIC_AUDIT.md` |
| Launcher icons and rebrand evidence | Original `ses_dd8dfe2f3ffe24POF0N5aiEpph`; replacement `ses_dd7ffcf04ffeIwW3B5iwigAjP9` failed | Kimi K3.1 Pro `#max` | Complete by parent; `research/PLATFORM_AND_BRANDING_RESEARCH.md` |

New delegates must receive the relevant requirements, current plan section, exact paths, and a non-overlapping scope. They must not commit/push or use hardware. Merge their findings into this document rather than relying on chat history. If the configured model service still fails at response headers, continue the work in the parent session rather than blocking.

## 10. Immediate next actions

1. Use Music 2.0.5 as the owner-selected stable build; do not ship further 3.0.0 migration updates or ask the owner to continue diagnosing them.
2. Preserve the published source/history and the 2.0.5 download/checksum. If Android refuses the downgrade, back up needed data before uninstalling 3.0.0 and reinstalling 2.0.5.
3. Resume migration work only if the owner explicitly reopens it with new requirements. Preserve direct-descriptor FFmpeg playback and do not reintroduce tag editing, ListenBrainz, Discord, Retro profile/banner UI, local compilation or emulator/device testing.
