# Upstream Source Provenance

This file records the exact source snapshots used for Music. Reference archives and extracted third-party trees under `.upstream/` are local audit inputs and are excluded from version control. Code or assets copied into the product must additionally be recorded in the relevant audit and in the repository's third-party notices.

## Airmedy — product base

- Repository: https://github.com/misa198/airmedy
- Requested branch: `master`
- Immutable commit: [`d828bcf0c4d58f35d319e566c917a2c3d51a3092`](https://github.com/misa198/airmedy/commit/d828bcf0c4d58f35d319e566c917a2c3d51a3092)
- Commit date: 2026-11-29T10:30:18Z
- Commit subject: `Merge pull request #257 from misa198/fix/website-gallery-layout`
- Codeload archive SHA-256: `1906146e698547dbb187c8554a379f8f26831884bcb2eba258e157814f483932`
- License supplied upstream: GPL-3.0; see root `LICENSE` and `NOTICES`.
- Imported product inputs:
  - `mobile/` — Android app, shared logic, tests, Gradle wrapper, resources, and mobile documentation.
  - `Airmedy/Resources/LyricsPlugins.bundle/` — bundled LRCLIB and lrc.red provider plugins required by the Android build.
  - `Packages/NativeLua/` — native Lua sandbox bridge and license required by Android lyrics plugins.
  - `scripts/build-ffmpeg-android.sh` and `scripts/fetch-lua.sh` — checksum-pinned native dependency setup.
  - `.github/workflows/mobile-*.yml` — upstream mobile build/release starting points.
  - Root `LICENSE`, `NOTICES`, and `.gitignore`.
- Not imported as product source: macOS app, legacy Wails frontend/backend, website, desktop release automation, and unrelated desktop analysis/tagging packages.

## BitChord — requested UI source

- Repository: https://github.com/kushagrasinghx/BitChord
- Requested branch: `main`
- Immutable commit: [`a085ac6fa7690f017f10ad49a22992c68061cd5f`](https://github.com/kushagrasinghx/BitChord/commit/a085ac6fa7690f017f10ad49a22992c68061cd5f)
- Commit date: 2026-11-28T20:09:20Z
- Commit subject: `Merge pull request #2044 from ciaranwhiteside/docs/security-policy`
- Codeload archive SHA-256: `f64100de8513c9591ae31fa0f5845074497eedac6addf14d3677831bf1cf6129`
- License supplied upstream: GPL-3.0; root `LICENSE` and README license section inspected.
- Current use: authoritative source for the full Music experience migration—every screen, Now Playing, Lyrics, Queue, online Artist/Album/Playlist detail UI, typography, icons, effects, transitions, sheets, options, customization logic and metadata-anchored online enrichment. Binding plan: `docs/BITCHORD_FULL_MIGRATION.md`.
- Porting status (2026-12-02): `Models.kt`, `TopPicks.kt`, `BitChordIcons.kt`, `SfIcons.kt`, `BrokenHeart.kt`, `Theme.kt`, `ArtworkPalette.kt`, `ColorUtils.kt` and Android artwork-pixel helpers were copied into `me.misa198.airmedy.bitchord` with package/host-boundary adaptations. The five original `sf_pro_display_{regular,medium,semibold,bold,heavy}.otf` resources are bundled unchanged with `bitchord_` filename prefixes. Coil3 3.0.4, AndroidX Palette and Jetpack SF Symbols 1.1.1 support those original implementations. Full screen integration is still in progress; do not describe the migration as complete.
- Additional asset credits and licenses must be preserved where applicable; the README credits `binimum/am-lyrics` and multiple lyrics projects/providers. Jetpack SF Symbols is retrieved from the upstream-pinned JitPack artifact `com.github.cosmictaserdev-creator.Jetpack_SF_Symbols:sfsymbols-android:1.1.1`; its transitive Compose upgrade is excluded because Music supplies its own newer Compose runtime.

## Retro Music — requested Home/profile/banner source

- Repository: https://github.com/RetroMusicPlayer/RetroMusicPlayer
- Requested branch: `dev`
- Immutable commit: [`41af88df479c9571592327d0ccc53901f6a67b6e`](https://github.com/RetroMusicPlayer/RetroMusicPlayer/commit/41af88df479c9571592327d0ccc53901f6a67b6e)
- Commit date: 2026-11-20T07:14:28Z
- Commit subject: `perf: count genre songs with one query on Android 11+ (#2080)`
- Codeload archive SHA-256: `4b0b122762ea4acf892f7922766e9e49de62a45ca67788c4df9bbbf2d4caa400`
- License supplied upstream: GPL-3.0; root `LICENSE.md` inspected.
- Current use: read-only reference snapshot for Home layout and profile/banner behavior.
- Porting status: audit in progress. No source/assets have yet been copied into the product from this snapshot.

## Integrity incident and resolution

An initial `git clone` attempt failed because the environment's default GitHub route timed out. A subsequent jsDelivr `@master` listing did not match the bytes served by raw GitHub/jsDelivr: many text-file SHA-256 values differed and several listed files returned 404. That partial import was rejected and replaced.

The final snapshots were obtained from GitHub codeload at immutable commit URLs after resolving the branch heads through GitHub's official REST API. Raw GitHub and CDN spot checks matched each other but were not used as a substitute for the immutable archives. The SHA-256 values above identify the exact downloaded archives; source provenance does not depend on a moving branch or mixed mirror cache.

## Modification notice

Music is an unofficial, modified derivative and is not the upstream Airmedy, BitChord, or Retro Music product. Modifications began on 2026-11-29. The app must retain prominent access to its license and third-party notices. It must not claim endorsement by the upstream authors, Apple, Google, or any other referenced service.
