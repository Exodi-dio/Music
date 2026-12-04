# Music — Full BitChord Experience Migration

**Status:** Stopped by owner decision on 2026-12-05; Music 2.0.5 restored as the stable build
**Created:** 2026-12-02  
**BitChord source:** `kushagrasinghx/BitChord` commit `a085ac6fa7690f017f10ad49a22992c68061cd5f`  
**Reference tree:** `.upstream/src/bitchord`  
**Existing source audit:** [`research/BITCHORD_AUDIT.md`](research/BITCHORD_AUDIT.md)

This document is authoritative for the new milestone. It expands and supersedes the earlier six-screen/Retro-Home plan wherever they conflict. Do not claim completion from compilation alone: source parity, cloud tests and owner device verification are separate states.

## 1. Owner directive

The owner asks for the **whole BitChord experience**, not an Airmedy reskin:

- Replace every existing Music/Airmedy/Retro screen and visual component with BitChord's real UI, 1:1 as reusable source allows.
- Port BitChord's typography, SF-style iconography, liquid glass, blur, gradients, canvas/artwork effects, sheets, dialogs, gestures, transitions, haptics, navigation, settings, options and customization behavior.
- Keep only **Music** product branding and the official owner-provided Music launcher/About artwork. BitChord branding must not replace Music branding; upstream credits remain in notices/licenses.
- Remove the Retro Music profile picture/banner Home experience and its editor/accent work. Do not keep polishing it.
- Keep Music's local/offline skeleton and capabilities: SAF folders, reactive local library, native FFmpeg/AAudio, queue persistence, metadata/artwork, embedded/sidecar/provider lyrics, true word timing, favorites/playlists/history, confirmed deletion, custom artist art, Last.fm and in-app updater. The owner has excluded tag editing, ListenBrainz and Discord.
- Use BitChord's **online** Artist, Album and Playlist presentation (`DetailScreen.kt` and supporting online models/components), not its offline/local-folder detail presentation.
- Add BitChord's online artist sources and other useful online experience enhancements. Artist metadata/artwork and all other enrichment/recommendations must be derived solely from the owner's **local tracks and their embedded metadata**. The local library is canonical; an unrelated streaming account/catalog must not determine the owner's identity or library.
- Online artist detail and assets must be cached **permanently across process restarts and offline use**, not only in memory. A network failure must leave the last complete cached page usable.
- Optimize online-originated screens for local playback and Music's offline identity. Streaming playback, remote downloads, account-only social/party features and unrelated cloud libraries are not product goals.
- **Port the implementation logic with the UI.** The owner explicitly forbids dropping or simplifying Now Playing, Lyrics, Queue or other BitChord behavior. Copy the real supporting state machines, gestures, settings, transitions and helpers. Do not invent replacement controls, strip hard branches for convenience, or keep only a visual approximation. Adapt service/data boundaries to Music while preserving BitChord's behavior and geometry; any genuinely impossible service capability must be recorded explicitly rather than silently omitted.
- Research accurate iOS 27 Apple Music UI/liquid-glass details for polish, but do not replace BitChord's defining layout with a generic Apple imitation or claim official endorsement.
- All builds/tests/releases run on GitHub Actions. No emulator or physical-device testing. Use detailed durable plans because session compaction must not lose this specification. Delegated implementation workers use `nvidia/moonshotai/kimi-k3.1-pro#max`; a separate monitor watches scope and stalls.

## 2. Non-negotiable boundaries

1. **Full surface replacement:** Home, Explore, Radio, Library, Search, history/replay, mini player, fullscreen player, Lyrics, Queue, Artist/Album/Playlist, Settings and every visible sheet/dialog/menu must use BitChord's implementation. A new approximation using Airmedy primitives is a deviation.
2. **Customization is functionality:** port the real `AppSettings` categories, appearance choices, font choices, liquid-glass/blur/performance options, library layout/sort/filter choices, lyrics/player controls and their persisted effects. Do not leave decorative nonfunctional rows.
3. **Local-first behavior:** playback and browsing remain useful with airplane mode. Never replace native FFmpeg with BitChord/Media3 streaming playback. Never copy local audio into app-private storage.
4. **Metadata-anchored networking:** search/enrichment keys come from normalized local track title, artist, album, album artist, duration and existing IDs. Online responses enrich matching local entities only. Do not inject unowned streaming tracks into the local library or require a streaming login.
5. **Permanent cache:** persist structured artist responses plus downloaded images/canvas references and completion state. Use atomic writes, source/version keys, normalized artist identity, stale-cache fallback and explicit refresh only when appropriate. A 64-entry memory LRU is insufficient.
6. **No dead controls:** hide or adapt streaming-only actions while retaining BitChord geometry/motion. Local actions must call Music's actual queue/library/lyrics/update/settings functions.
7. **Honest verification:** host tests and APK assembly are required but do not establish visual parity or prove large-player DEX/ART behavior. The owner performs final device acceptance.

## 3. Source-to-product traceability matrix

| Music surface | BitChord source of truth | Required local adaptation | State |
|---|---|---|---|
| Root tabs and stacked pages | `app/.../MainActivity.kt`, `ui/navigation/AppNavigator.kt`, `ui/components/GlassNavBar.kt`, `FloatingBottomBar.kt`, `floatingtabbar/` | Preserve Music's SAF/library/playback composition root beneath BitChord's five-tab shell; Music labels/branding only | Implemented; persisted visibility/reordering cloud-verified at `4468424` |
| Home | `sharedUi/.../ui/screens/HomeScreen.kt`, `TopPicksShelf.kt`, `ReplayYearButton.kt` | Shelves derive from local recent/top/favorite tracks and matching enrichment; no unrelated remote feed | Local song/collection actions cloud-verified at `8b0ac9d`; Replay Year previously cloud-verified |
| Explore | `sharedUi/.../ui/screens/ExploreScreen.kt`, `MixesScreen.kt` | Local genres/artists/albums/moods; online suggestions only when grounded in local metadata | Local genres open real detail; shared collection actions cloud-verified at `8b0ac9d` |
| Radio / AutoPlay | BitChord radio/startRadio/AutoPlay paths in `MainActivity.kt`, `playback/Autoplay.kt`, player queue UI | Local Mood Radio and metadata-matched recommendations; local tracks remain playable offline | Local queues/eligible Mood Radio and session exclusion cloud-verified at `8b0ac9d`; native tiers verified at `2c6a8ec` |
| Library and Show all | `sharedUi/.../ui/screens/LibraryScreen.kt`, Android `LibraryPhoneParts.kt`, `LocalFolder.kt` only for collection mechanics where needed | Use online detail presentation for release pages; local playlists/favorites/albums/artists/songs/folders and BitChord sort/view options | Sort/routing verified at `7c45b8a`; collection actions/pinning verified at `8b0ac9d`; owner device audit open |
| Search | `sharedUi/.../ui/screens/SearchScreen.kt`, `components/SearchField.kt` | Default to local tracks/artists/albums/playlists; optional online artist enrichment uses local query/history, no streaming playback | Local results/history and real collection actions cloud-verified at `8b0ac9d` |
| History / Replay | Android `HistoryScreen.kt`, `ui/replay/`, shared replay components | Music listening records and local artwork/statistics | Replay/Year previously cloud-verified; Library History and Replay-to-detail routing verified at `aad04b7` |
| Mini player | Android `ui/components/MiniPlayer.kt`, shared player dock/drawer/host | Bind to Music `PlaybackController`, local artwork and fullscreen sheet | Implemented; baseline cloud-verified; gestures require owner verification |
| Now Playing | `sharedUi/.../ui/player/NowPlayingScreen.kt` plus `PlayerControls`, motion, artwork/mesh, Chrome/Frost/Dock | `LibraryTrack`/`PlaybackItem` adapters, local transport/seek/volume/favorite/output; remove remote quality/video/account actions | Original implementation and local actions cloud-verified; destination/queue behavior verified through `aad04b7`; DEX/visual parity requires owner verification |
| Lyrics | `PlayerLyrics.kt`, `SyncedLyricsPanel.kt`, `LyricFocus`, `LyricClock`, provider/offset/share sheets | Convert Music `LyricsTimeline` including true word timing, translations/romanization, existing provider lookup and offsets | Renderer/timing and provider search/selection cloud-verified at `70b5093`; dynamic providers at `fe7ab60`; perceived timing requires owner verification |
| Queue | `PlayerQueue.kt`, `QueueSelection`, `QueueSwipeRow`, side panels | Music persistent queue, reorder/select/remove/clear/save-to-playlist; local AutoPlay only | Native tier identities, insertion, semantic jumps, history replay, upcoming-only Clear, consumption and tiered shuffle cloud-verified at `2c6a8ec` |
| Artist detail | Android online `ui/screens/DetailScreen.kt` (`BrowseType.ARTIST`), `data/canvas/`, online repositories | Build page from local artist albums/top tracks; enrich with matched artist metadata/art/signature; permanent cache | Permanent cache verified at `fb922a2`; artist shelf Show all/back verified at `aad04b7` |
| Album detail | Online `DetailScreen.kt` (`BrowseType.ALBUM`) | Local album/disc/track order/art/date; optional matched release metadata only | Persisted sort/search, collection queue/playlist actions and visible-page playback cloud-verified at `7c45b8a`; owner device audit open |
| Playlist detail | Online `DetailScreen.kt` (`BrowseType.PLAYLIST`) | Music local playlist membership/reorder/artwork; no remote save/download | Rename/delete/remove, original drag reorder and real move mutations cloud-verified at `7c45b8a`; owner device audit open |
| Song menus/info/pickers | `SongActionsMenu.kt`, `SongInfoDialog.kt`, `QueuePlaylistPicker.kt`, `PlaylistPickerSheet.kt`, `IosMenu.kt`, `HeldContextMenu.kt` | Local play next/queue/favorite/playlist/album/artist/delete actions | Song actions/playlist picker and confirmed SAF deletion cloud-verified; owner removed tag editing from scope |
| Settings root and categories | Android `SettingsSheet.kt`, `SettingsCategory`, `SettingsChoiceKind`, `data/settings/AppSettings.kt` | Preserve BitChord UI and real options; map effects to Music preferences/services, omit only meaningless streaming/account infrastructure with documented deviation | SAF/lyrics/navigation previously cloud-verified; Stop on close/session-repeat exclusion and video-only cleanup cloud-verified at `8b0ac9d` |
| Appearance/font/glass/performance | `ui/theme/Theme.kt`, `ArtworkPalette.kt`, `AppSettings`, liquid-glass/backdrop/performance components | Actual SF Pro font files, BitChord palettes, icon mode, blur/liquid-glass/refresh/motion controls; Music branding retained | Font/theme verified at `fe7ab60`; progressive blur, fallback scrims, palette chrome and floating-bar tap guard verified at `8a3664c`; GPU/device appearance requires owner verification |
| Lyrics settings/providers | BitChord lyrics source/settings dialogs and Music retained provider plugins | Keep LRCLIB/lrc.red/plugins and embedded/sidecar sources with BitChord presentation | Built-in settings verified at `70b5093`; dynamic installed-provider selection/matching verified at `fe7ab60` |
| Equalizer/audio/output | `EqualizerScreen.kt`, audio dialogs/output sheets | Music native DSP/equalizer/crossfade/normalization and Android output switcher | Equalizer integrated with native preferences; output/device behavior requires owner verification |
| Integrations | `AccountAndScrobblingScreen.kt`, `SourcesScreen.kt` where applicable | Retain Music Last.fm and useful online metadata providers without requiring streaming accounts | Last.fm route/options cloud-verified; owner permanently excluded ListenBrainz/Discord on 2026-12-03; unrelated streaming Sources hidden |
| About/update | BitChord settings/dialog presentation plus `UpdateAvailableDialog.kt` reference | Music version/license links and existing GitHub in-app APK downloader/installer | Update dialog verified at `70b5093`; About/manual check and Music branding verified through `48b53a0`; owner install verification open |
| Onboarding/folder selection | BitChord onboarding/folder UI references | SAF folder tree selection and local indexing status; no desktop pairing or streaming sign-in requirement | Real SAF roots/indexing/add/remove/reconcile in BitChord Settings cloud-verified at `e66c541`; provider behavior requires owner verification |

## 4. Implementation architecture

### Product packages

Create a BitChord compatibility layer inside `androidApp` without changing Music's application ID or native player:

```text
me.misa198.airmedy.bitchord/
  theme/          real BitChord colors, SF Pro typography, artwork palettes
  icons/          BitChord/SF vectors and icon host
  components/     glass, navigation, rows, shelves, menus, dialogs, haze/backdrop
  screens/        Home, Explore, Library, Search, History, Settings, online DetailScreen
  player/         Now Playing, Lyrics, Queue, dock/drawer, motion, canvas/artwork
  model/          BitChord-compatible Song/Shelf/DetailPage/UI models
  adapter/        Music LibraryTrack/queue/lyrics/settings <-> BitChord models
  settings/       persisted BitChord option state mapped to real Music effects
  online/         metadata-anchored providers, matching, permanent artist cache
```

Keep copied source comments and add concise Music adaptation comments where behavior changes. Do not mechanically rename visible BitChord text to Airmedy; visible product identity is **Music**. Do not create low-quality “similar” components when the real component can be ported.

### Adapter rules

- `Song.videoId` (or copied equivalent) contains the stable Music local track ID; no YouTube ID is required for playback.
- Artwork accepts app-private files and SAF/cache URIs through BitChord's real image pipeline. Remote artwork is an enhancement only.
- Playback position is read from Music's service/controller without recomposing an entire screen unnecessarily.
- Queue indexes always translate through Music's active-order track IDs; preserve shuffle/repeat/reorder invariants.
- Lyrics adapters preserve actual source timing; estimated timing must never be presented as source-accurate.
- Artist cache identity uses normalized artist name plus album-artist disambiguation and track evidence; response matching uses duration/title/album evidence to reduce wrong-artist collisions.
- Streaming-only video, remote download, Listen Together, account library, Spotify/YouTube login and unrelated cloud source screens are excluded unless separately requested. Their absence must not leave blank menu rows or broken navigation.

### Permanent artist cache contract

The implementation worker must refine this against actual provider responses:

```text
filesDir/artist_enrichment/
  index.json or Room records       normalized artist key -> completion/source/entity IDs/timestamps
  artists/<stable-key>.json        complete serializable online page + local-match evidence
  artwork/<stable-key>/...         permanently downloaded hero/logo/signature/album images
```

- Publish a complete cached page immediately, then refresh in the background only when online policy allows.
- Never replace a complete page with a partial failed refresh. New structured data and assets commit atomically after required downloads succeed.
- No automatic expiry is required by the owner; a manual Refresh may fetch again. Corrupt/incompatible records fall back safely and can be re-fetched.
- Cache persists after process death, app restart and offline relaunch. App data clearing is the only implicit removal; an explicit cache-control setting may be added if functional.
- Local custom artist artwork remains the highest-priority owner override. BitChord online art is fallback/enrichment, not an overwrite of that choice.

## 5. Compile-safe execution sequence

Each slice must remain buildable and cloud-tested on `main`; **do not publish a release until the full replacement milestone is ready for owner acceptance**.

1. **Durable audits and foundations:** complete full-screen/online/architecture audits; copy SF Pro resources, BitChord icons, theme, base models, glass/haze primitives and dependency compatibility adapters.
2. **New shell + local core screens:** five-tab BitChord navigation, Home/Explore/Library/Search and their settings/options against local data. Remove Retro Home/PFP/banner UI when the new Home becomes active.
3. **Player vertical slice:** real mini player, Now Playing, Lyrics and Queue with all local transport/artwork/motion/sheets; verify large-file release compilation in cloud.
4. **Online detail + permanent cache:** online `DetailScreen` for local Artist/Album/Playlist, artist source matching, structured/image persistence and offline fallback.
5. **Full settings/customization + supporting screens:** History/Replay, audio/equalizer, lyrics, library, appearance, integrations, About/updater, folder onboarding and every visible dialog/sheet.
6. **UI removal and audit:** delete unreachable Airmedy/Retro screen implementations and stale resources only after call-site analysis. Run the traceability matrix against the active route graph; record unavoidable deviations explicitly.
7. **Cloud verification and release:** full shared/Android host tests, debug/release assembly, signature/manifest/checksum verification, owner install and screen-by-screen acceptance. Fix all regressions through the in-app updater thereafter.

## 6. Required verification

- Pure adapter tests: track/song mapping, queue index/order, artist normalization/matching, cache serialization/offline fallback, settings mapping and lyric timeline conversion.
- BitChord behavior tests copied/adapted where practical: queue edits, lyrics focus/timing, settings validation, sort/filter and detail state.
- Compose tests compile in cloud; run only where cloud host infrastructure supports them without unauthorized emulator/device use.
- Cloud `Mobile CI` must pass shared tests, Android host tests and debug assembly after each integrated slice.
- Signed release workflow must verify production native build, no `testOnly`, stable v1+v2 signature, ARM64 contents, 16 KB alignment and checksums.
- Owner device checklist: every tab, every detail type, mini/full player gestures, Lyrics word timing, Queue edits, offline relaunch with cached artist page, appearance/font/glass choices, SAF reindex, update installation and large-player runtime verification.

## 7. Current status and next action

- The local route migration is implemented and cloud-verified through `aad04b7`: five-tab shell, original player/Lyrics/Queue, online details, permanent artist cache, local collection actions, playlist editing and navigation all have host/build evidence. The final Appearance/effects slice below is new and still requires its own full CI gate. Music 2.0.5 remains the latest owner-test release; no migration APK has been published.
- **First cloud-verified migration checkpoint:** Mobile CI run `46948458388` (`bba82dc`) passed shared tests, all 351 Android host tests, debug assembly and artifact upload. Earlier compiler/host-test/CommonMark failures are resolved. This is not a signed release, owner-device verification or proof of route/visual completeness.
- **Second cloud-verified migration checkpoint:** `70b5093` passed Mobile CI run `46977943061`. The original settings dialogs, retained lyric preference mapping, provider search/selection and BitChord updater presentation all compile and pass host tests. Unreachable Drive/party/streaming-source controls are hidden rather than left as dead destinations; local SAF backup remains.
- **Third cloud-verified migration checkpoint:** `fe7ab60` passed Mobile CI run `47000973676`. Last.fm options/thresholds, dynamic custom lyric providers and selected font/theme all compile and pass their host tests. Streaming/party sections are omitted; the owner later permanently excluded ListenBrainz/Discord as well, leaving Last.fm as the sole scrobbling integration.
- **Fourth cloud-verified migration checkpoint:** `50deb10` passed Mobile CI run `47036649833`, including Replay page/stories/share assembly and aggregation tests. Missing-track day/hour filtering and actual-hour accounting were fixed; the December boundary test was corrected without weakening production totals.
- **Fifth cloud-verified migration checkpoint:** `fb922a2` passed Mobile CI run `47046302049`. Full structured artist page/evidence caching, required-artwork atomic commits and offline metadata/art merging passed host tests and assembly.
- **Sixth cloud-verified migration checkpoint:** `6be4ec0` passed Mobile CI run `47084675848`. Original song menus, playlist membership/favorites, Queue multi-add and explicit-only creation passed host tests and assembly after the call-site/filter/width fixes.
- **Cloud-verified confirmation checkpoint:** `98f52cd` passed Mobile CI run `47088161629`, including exclusive-output confirmation behavior and assembly.
- **Cloud-verified navigation checkpoint:** `4468424` passed Mobile CI run `47097361755`, including persisted tab visibility/reordering, invalid-selection repair and invariant tests.
- **Cloud-verified deletion checkpoint:** confirmed SAF deletion passed at `3ed58c7` / run `47105237959`; the explicit confirmation gate and tests passed at `7bc324e` / run `47109056684`.
- **Cloud-verified owner scope refinement:** `6afb66c` passed Mobile CI run `47124429210`. The tag editor is permanently scrapped, ListenBrainz/Discord are permanently excluded, and Last.fm is the only scrobbling integration. Product-facing colophon/updater strings use Music branding.
- **Cloud-verified cleanup/queue slice:** `d8e10b4` passed Mobile CI run `47165752959`. Earlier model and obsolete-test failures were repaired without removing retained model/playback coverage. Native queue removal, swipe preference and Replay genre navigation are verified.
- **Cloud-verified final settings slice:** `e66c541` passed Mobile CI run `47179561094`. Unsupported controls are removed and real SAF folder/indexing actions work in BitChord Settings.
- **Cloud-verified Replay Year/branding checkpoints:** `4c9fe76` passed Mobile CI run `47199990822`; `48b53a0` passed full Mobile CI run `47205303680`, including localized resources, shared/Android host tests, debug assembly and artifact upload. Music 3.0.0 metadata is prepared but is not itself release evidence.
- **Cancelled production attempt:** signed run `47206449697` was canceled before publication because functional gaps remained. No 3.0.0 APK was published; Music 2.0.5 remains the latest installable release.
- **Cloud-verified Library/playlist slice:** `7c45b8a` passed full Mobile CI run `47282541134`, including shared tests, Android host tests, debug assembly and artifact upload. Earlier `809664f` / `47266956077` failed on the sort menu's upstream Haze package import and was repaired with Music's installed `haze.blur.materials` API. Original browse/frosted-sort/reorder components now use real local callbacks; Library/detail sorting persists, Show all routes correctly, playlist edits/reorder use real mutations, local IDs use `setVideoId ?: videoId`, and detail playback uses only visible page tracks. Host coverage includes sort serialization, queue filtering, null remote IDs, move/projection/reconciliation round trips and mutation ordering. Owner device acceptance remains separate.
- **Cloud-verified native Queue slice:** `2c6a8ec` passed full Mobile CI run `47305519539`. Persistent user/context/autoplay identities, insertion, semantic jumps, history replay, upcoming-only Clear, consumed-user pruning and tiered shuffle passed shared/Android tests and assembly. Earlier `6bfa36f` / `47299294317` exposed a stale bypassed-user marker and was repaired without weakening its assertion. FFmpeg/AAudio is unchanged.
- **Cloud-verified final-route slice:** `8b0ac9d` passed full Mobile CI run `47317771797`. Now Playing opens real destinations; local Radio plays or starts eligible Mood Radio; Home/Library/Show all/Search mount collection actions; playlist cards support pin/rename/delete/reorder. Stop on close and Don't repeat suggestions have real native effects; video-only Smart version alignment is hidden. Tests and assembly passed; owner device acceptance remains separate.
- **Cloud-verified reachability repair:** `aad04b7` passed full Mobile CI run `47322055241`. Library History, Replay-to-detail routing and artist shelf Show all/back all passed tests and assembly. No known active-route gap remains.
- **Cloud-verified Appearance/effects closure:** `8a3664c` passed full Mobile CI run `47345515053`. Real `TopFadeBlur`, `BottomFadeScrim` and `FloatingBarsTapGuard` are mounted with root `hazeSource`, Home/artist scroll alpha, detail-palette chrome and measured bar height. Progressive Blur uses Music's Haze mask API and has a complete preference-gate test. Earlier `47343332357` exposed a constructor ambiguity and was repaired. Owner visual/device acceptance remains separate.
- **Music 3.0.0 published:** signed run `47353320514` succeeded at `92ea5d5` and published https://github.com/Exodi-dio/Music/releases/tag/music-3.0.0 . The minified APK is 32,844,450 bytes, SHA-256 `92b63bc18e57afc0ec14e89322501a42f41daf0a53e0b2d9e02f9745eb71a65d`; the unminified APK is 184,503,845 bytes, SHA-256 `9ff7a30aabc653a559975d9bfdc99c15201563bb68784ce3fff38bcf74fdbac8`. Manifest `versionCode 20` / `3.0.0`, no `testOnly`, stable v1+v2 certificate, ARM64 FFmpeg and 16 KB alignment passed before publication. Downloaded assets passed `sha256sum -c SHA256SUMS`. Earlier `47347491658` released nothing because its expected digest format was wrong.
- **2026-12-05 acceptance blocker:** both release variants close before UI on the owner's Android 14 device after the splash/permission phase. The unminified build fails identically, ruling out minification; native FFmpeg libraries are present. The video does not expose the exception, so the root cause remains unconfirmed and no fix is claimed. A device `FATAL EXCEPTION` stack trace is required before a targeted repair.
- **2026-12-05 owner rollback decision:** the owner explicitly chose to scratch the migration build and remain on Music 2.0.5. No further migration fix or updater is authorized. Music 2.0.5 is again the recommended build; published history and artifacts remain intact, and 3.0.0 is not accepted.
- **Next:** stop migration work. Resume only if the owner explicitly reopens the effort with new requirements. Music 2.0.5 remains available at https://github.com/Exodi-dio/Music/releases/tag/music-2.0.5 with SHA-256 `0932a0139995d6e99195c5a6fb45a23419e5e111ee1f8dabb11f9192e5de263e`.
