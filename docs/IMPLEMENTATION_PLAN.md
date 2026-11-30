# Music — Living Implementation Plan and Session Handoff

**Status:** First standalone local-library slice implemented; cloud verification pending
**Owner:** GitHub user `Exodi-dio`
**Updated:** 2026-11-30
**Requirements:** [`PRODUCT_REQUIREMENTS.md`](PRODUCT_REQUIREMENTS.md)

> **Resume rule:** Read the product requirements, this entire plan, root `AGENTS.md`, upstream `AGENTS.md` files, and the latest repository state before editing. Update this file whenever a meaningful decision, completed task, blocker, source revision, CI result, or new owner instruction occurs. This document is the memory bridge for context compaction. Do not describe a feature as complete unless its code and relevant cloud verification are complete.

## 1. Current handoff summary

- The owner wants an extensive standalone local-first Android transformation of Airmedy, named **Music**, with PC sync removed and retained online lyrics/integrations.
- The exact original brief and a detailed expansion are preserved in `PRODUCT_REQUIREMENTS.md`.
- All builds/tests/releases must use GitHub-hosted cloud infrastructure. No emulator or physical-device testing is allowed; the owner tests releases.
- Every subagent must use `nvidia/moonshotai/kimi-k3.1-pro#max` (or the exact maximum-context/max variant if model identifiers change).
- Four audits were launched for Airmedy, BitChord, Retro Music, and launcher-icon/rebrand feasibility. At the owner's request, every agent must persist its full report directly under `docs/research/`; chat responses are not the durable record. Every original and replacement delegated attempt failed with response-header timeouts despite `#max`; the parent session has taken over the reports. Airmedy and platform reports are complete, BitChord and Retro reports remain pending.
- Initial `git clone` and direct GitHub/API/codeload connections timed out. A first jsDelivr import was rejected because its cached tree hashes did not match current raw/CDN file contents. Do not use that partial mixed-revision import.
- GitHub API and codeload now work by passing `curl --resolve` with an alternate official GitHub address (`api.github.com:443:140.82.114.5`, `codeload.github.com:443:140.82.114.9`). Exact immutable commits have been resolved: Airmedy `d828bcf0c4d58f35d319e566c917a2c3d51a3092`, BitChord `a085ac6fa7690f017f10ad49a22992c68061cd5f`, Retro Music `41af88df479c9571592327d0ccc53901f6a67b6e`.
- The first local-library implementation is present in the working tree but is not yet committed or cloud-verified: persisted SAF folder preferences, recursive scanner, metadata/art extraction, canonical local track projection, atomic Room snapshot replacement, lifecycle/observer indexing, content-URI playback/preload/restore, Local music settings UI, and pairing/service/manifest disconnection.
- The immutable codeload archives have been extracted and SHA-256 recorded in `docs/UPSTREAM_SOURCES.md`. The rejected partial import was replaced with clean Airmedy commit `d828bcf0c4d58f35d319e566c917a2c3d51a3092`; BitChord and Retro Music snapshots are retained only as ignored audit sources.
- Imported Android build inputs now include `mobile/`, the lyrics-plugin bundle, `Packages/NativeLua`, the two required native setup scripts, root license/notices, and upstream mobile workflows. `mobile/gradle/wrapper/gradle-wrapper.jar` is present.
- Root `README.md`, `docs/UPSTREAM_SOURCES.md`, and the durable planning documents are present. Authenticated GitHub REST access works as `Exodi-dio`; `Exodi-dio/Music` returned 404 and is available at the time of the check.
- The owner confirmed public repository creation and initial Git publication. `https://github.com/Exodi-dio/Music` was created through GitHub's authenticated REST API on 2026-11-30; default branch `main`.
- Initial commit `e7c6e085c3826c69feb0567cc05fbe5bbd636c08` (`chore: import pinned Airmedy Android baseline`) was pushed to `main`. Mobile CI run `46278052852` completed **success** at https://github.com/Exodi-dio/Music/actions/runs/46278052852 (completed 2026-11-29T15:34:41Z), verifying the upstream shared-logic host tests, targeted update host tests, native FFmpeg/Lua build, and `assembleDevDebug` on the imported baseline.
- Uncommitted follow-up hygiene removes unused desktop-only `NativeAnalysis`, `NativeSFB`, `NativeTagLib`, an upstream Python cache, and unrelated git-hook script. The next CI version runs the full `testDevDebugUnitTest` suite and uploads `Music-dev-debug-arm64` for 14 days. These changes are not yet committed or cloud-verified.
- The current implementation intentionally uses `AndroidLibrarySyncStore` and its reactive projections as a temporary compatibility bridge. This is not the final architecture: desktop-pending playlist/favorite mutations, sync protocol classes, transport dependencies, legacy names/tests, and runtime service code still require removal or local replacement.
- Local-slice commit `99b4b6fbea90d8e3712e7012f411bb04bee4010e` was pushed. Mobile CI run `46364867974` failed in `compileDevDebugKotlin`: `METADATA_KEY_TRACK_NUMBER` was unresolved (correct Android constant `METADATA_KEY_CD_TRACK_NUMBER`) and `LocalLibraryContent` omitted required `AirmedyPillButtonVariant`. Both are corrected in the working tree; the fix is not yet committed/cloud-verified. The failed job log is preserved locally under ignored `.upstream/api/` and the next run must verify all host tests and assembly.
- Next: commit/push the two compile fixes, rerun full cloud verification, then continue the BitChord/Retro audits and local-only mutation cleanup.
- Before any `git init`, `git commit`, `git push`, repository creation, tag, or release mutation, obtain the required confirmation from the owner.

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
  Compose shell + monochrome/AMOLED themes + configurable navigation
      |-- Home: Retro-derived layout, local history, profile/banner
      |-- Library: redesigned local collection landing page
      |-- Local Artists / Albums / Playlists: BitChord-derived UI adapters
      |-- Search / Folders / Insights / Settings as retained and configured
      |
      +-- Local data layer
      |     SAF trees -> live observer + reconciliation -> metadata/artwork
      |     -> Room entities/relations -> reactive repositories
      |     -> tag editor / custom artist art / deletion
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

- Repository: `kushagrasinghx/BitChord` (capitalization as returned by GitHub search).
- Search results identify an Android app with Now Playing-related source under `app/src/main/java/com/music/bitchord/ui/player`.
- **Pending:** exact commit SHA, license, source acquisition, screen/font/icon/effect/sheet inventory, streaming coupling, and reuse map.
- Do not copy assets until license and provenance are recorded.

### Retro Music

- Repository: `RetroMusicPlayer/RetroMusicPlayer`.
- Search results identify Material You local playback, Home content, and a `TOGGLE_HOME_BANNER`/`TYPE_HOME_BANNER` history.
- **Pending:** default/active branch, exact commit SHA, license, Home and profile/banner implementation paths, resources, and Compose adaptation map.

### Apple Music rebrand references

- **Auditing:** public evidence for the owner's requested iOS 27 rebrand and black/white icons.
- Do not represent rumors or concept art as official Apple assets.
- Apple assets are not automatically cleared for redistribution by their presence in an open-source repository.

## 5. Decision log

| ID | Date | Decision | Rationale | Status |
|---|---|---|---|---|
| D-001 | 2026-11-29 | Base the product on Airmedy Android, not its current macOS desktop. | Owner requested Airmedy mobile transformation; Android Compose code is the relevant base. | Active |
| D-002 | 2026-11-29 | Build a standalone local app and remove the entire PC companion path, while preserving non-PC online integrations. | Explicit owner requirement; avoids retaining dead pairing/sync infrastructure. | Active |
| D-003 | 2026-11-29 | Use a hybrid of general Airmedy shell, BitChord screen experiences, and Retro Home information architecture rather than replacing the whole app with another upstream. | Preserves requested UI identity and reduces unrelated rewrites. | Active |
| D-004 | 2026-11-29 | Treat live folder sync as observation plus periodic reconciliation. | SAF/document providers do not uniformly provide reliable recursive filesystem events; safety reconciliation prevents missed changes without manual scans. | Provisional |
| D-005 | 2026-11-29 | Distinguish true word-timed lyrics from estimated word highlighting. | Timing accuracy and honest UX are required. | Active |
| D-006 | 2026-11-29 | Do not promise automatic launcher-icon switching until Android/launcher capabilities are verified. | Adaptive monochrome icons and in-app dark themes are platform-supported; launcher icon resource refresh varies by Android/launcher. | Auditing |
| D-007 | 2026-11-29 | Use jsDelivr/raw endpoints for source acquisition while GitHub git/codeload endpoints time out. | Verified reachable read-only alternatives; implementation can continue without weakening source provenance. | Active |
| D-008 | 2026-11-29 | Keep requirements and this living plan in `docs/`, with root instructions pointing to them. | Owner requires durable planning across context compaction. | Active |

## 6. Work breakdown and progress

### Phase 0 — Source, governance, and reproducible baseline

- [x] Locate the three requested upstream repositories.
- [x] Preserve the owner's exact request and polished detailed brief.
- [x] Establish this living handoff document.
- [x] Record exact upstream commit SHAs and source-archive hashes.
- [x] Import Airmedy Android source and required root scripts/license/notices without unrelated desktop product code (frozen upstream iOS scaffolding remains untouched inside `mobile/`).
- [x] Read every applicable `AGENTS.md` in imported source; update inherited guides when Music changes their contracts.
- [x] Import license texts and create a third-party provenance register.
- [ ] Complete BitChord and Retro reference audits using the acquired immutable snapshots.
- [ ] Recover normal GitHub CLI/API access or document an authenticated alternative for repository/release operations.
- [ ] Obtain owner confirmation, create the requested GitHub repository, and establish the default branch.
- [x] Reproduce the unmodified Android baseline in GitHub Actions before feature changes: run `46278052852`, success.
- [x] Record baseline build/test failures separately from new regressions: no baseline failure; initial run succeeded.

### Phase 1 — Standalone local core

- [ ] Map every PC-sync type, service, deep link, permission, dependency, UI destination, schema field, and background job.
- [ ] Remove pairing/sync UI and behavior incrementally while retaining useful offline database/playback functionality.
- [ ] Replace desktop snapshot activation with local library repositories and a standalone empty/onboarding flow.
- [ ] Implement persisted SAF audio tree selection and multi-root folder management.
- [ ] Implement initial recursive indexing and incremental live reconciliation.
- [ ] Add local metadata extraction, normalized track/album/artist relations, search, and reactive updates.
- [ ] Verify offline playback, persistent queue, audio focus, notification controls, and large-library lazy loading.
- [ ] Add unit tests for local identity, reconciliation, offline provider behavior, and revoked roots.

### Phase 2 — Brand and design foundations

- [ ] Inventory all Airmedy/pink assets and accent tokens, including hard-coded colors and imported illustrations.
- [ ] Apply Music name/application ID/deep links/notifications/about branding.
- [ ] Implement monochrome light/dark semantic color schemes and eliminate pink highlights.
- [ ] Implement System/Light/Dark/AMOLED settings with immediate state propagation and persistence.
- [ ] Create or legally reuse black/white Music launcher artwork and adaptive/monochrome layers.
- [ ] Implement the verified launcher-mode mechanism or document its limitation and provide a reliable icon selector fallback.
- [ ] Establish shared motion, sheets, icon, font, and reduced-motion behavior needed by ported screens.

### Phase 3 — BitChord UI port

- [ ] Produce a file-by-file port map and dependency allowlist.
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

- [ ] Audit Retro Home and profile/banner sources and license.
- [ ] Implement local listening-history/top/recent queries needed by Home shelves.
- [ ] Build Retro-inspired Home structure in Music Compose components.
- [ ] Implement profile name/avatar and banner selection, cropping, persistence, reset, and responsive rendering.
- [ ] Redesign Library landing information architecture and polished navigation to each collection.
- [ ] Add empty/loading/error/offline states and accessibility.
- [ ] Verify Home and Library at phone/foldable/tablet widths using cloud-feasible tests.

### Phase 5 — Advanced local media features

- [ ] Implement metadata/artwork source precedence and bounded caches.
- [ ] Implement tag editor and immediate reactive refresh after writes.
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
- [ ] Publish an owner-testable GitHub Release with accurate notes and known limitations.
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
2. **GPL/asset compatibility:** inspect licenses before reuse and preserve source/notices; do not assume fonts or Apple vectors are covered by code licenses.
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
| Airmedy Android architecture and PC-sync coupling | Original `ses_dd8dfe64bffeBCf6V0676J4cVh` failed; replacement `ses_dd809a69fffeC202Xr7Tj8jubx` | Kimi K3.1 Pro `#max` | Replacement running; report `research/AIRMEDY_AUDIT.md` |
| BitChord six screen families/assets/licenses | `ses_dd8dfe5f2ffelsucy3mCMFq2pD` | Kimi K3.1 Pro `#max` | Running; report `research/BITCHORD_AUDIT.md` |
| Retro Home/profile/banner | Original `ses_dd8dfe5caffeSiL3kGuRNB506p` failed; replacement `ses_dd80f3f24ffe9nqrODBxVwv5J7` | Kimi K3.1 Pro `#max` | Replacement running; report `research/RETRO_MUSIC_AUDIT.md` |
| Launcher icons and rebrand evidence | Original `ses_dd8dfe2f3ffe24POF0N5aiEpph` failed; replacement `ses_dd7ffcf04ffeIwW3B5iwigAjP9` | Kimi K3.1 Pro `#max` | Replacement running; report `research/PLATFORM_AND_BRANDING_RESEARCH.md` |

New delegates must receive the relevant requirements, current plan section, exact paths, and a non-overlapping scope. They must not commit/push or use hardware. Merge their findings into this document rather than relying on chat history.

## 10. Immediate next actions

1. Save and parse the Airmedy jsDelivr tree; inventory Android source/build files and exact versions.
2. Acquire source through jsDelivr with hashes and provenance; inspect all project instructions.
3. Merge all four audit results and refine the architecture/port map.
4. Establish the baseline Android CI workflow and source build.
5. Ask the owner to confirm creation/publication details immediately before GitHub mutations.
6. Implement phases in vertical, compilable slices; update this handoff after every slice.
