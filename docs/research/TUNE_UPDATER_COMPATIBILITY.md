# Tune Updater and Compatibility Audit

**Date:** 2026-12-07
**Status:** Tune 2.0.12 published; live API selection verified as `music-2.0.12` / `Tune-2.0.12.apk`
**Verification boundary:** source/resource and published-workflow inspection only; no local build, emulator, or device install was used

## Owner-visible failures mapped

- **Automatic update notice:** `AppUpdateViewModel.checkOnce` previously called `CheckForAppUpdate(includeShown = false)`, so a release dismissed once was suppressed on later launches. It now includes shown releases, but the `started` guard still permits only one prompt per ViewModel/app launch. `markShown` remains a record, not an automatic-prompt suppression gate. The updated host test verifies one request in the first launch and the same update offered again in a new ViewModel.
- **Prompt wording/actions:** default English resources now show **Please update**, **Update**, and **Cancel**. Download completion still opens Android's package installer through the existing FileProvider grant.
- **Download overhead:** the existing streaming download used 64 KiB reads and published UI state for every read. Tune 2.0.10 uses 256 KiB reads, publishes at 256 KiB or 100 ms boundaries plus completion, requests identity encoding, and retains redirect handling, private temporary files, size validation, and atomic rename.
- **Official releases:** `GitHubAppReleaseSource` does not require `prerelease = true`; it accepts any published, non-draft `music-X.Y.Z` release with an uploaded APK and prefers `Tune-X.Y.Z.apk`. The 2.0.9 API check confirmed this behavior for an official release.

## Signing and in-place installation

The established production application ID is `me.misa198.airmedy.app`. The stable signing certificate SHA-256 is:

`460ec913ae7c98355c3faffc399d9b6ab50d269bdc12b6956e86baab587ca985`

Published 2.0.7, 2.0.8, and 2.0.9 assets used that certificate. Their version codes increase monotonically, so Android permits in-place upgrades between those stable-signed prod packages.

The previous workflow could generate and retain a new signing key if secrets were missing. That fallback is removed. Tune 2.0.10 requires all four stable signing secrets, verifies v1+v2 signatures, asserts the exact certificate digest and production package name on both minified and unminified APKs, and fails before publication if any identity check fails.

Android does not permit an APK signed with certificate B to update an installation signed with certificate A. If an older installation came from an ephemeral/different-key or different-application-ID build, the only platform-supported migration is a one-time uninstall/reinstall (or restoring that original signing key). No new APK or updater can bypass that check. The hard workflow gate prevents new incompatible releases; it does not claim to make differently signed historical packages interchangeable.

## 2.0.12 release-order correction

The 2.0.11 release API check exposed a live ordering failure: the list began with 2.0.9, then 2.0.11 and 2.0.10. `latestAndroidTag` previously used `firstOrNull`, so it could select 2.0.9 despite newer official releases. It now filters malformed versions and selects the highest `AppVersion`. Because the repository also contains the abandoned 3.0.0 prerelease, official-only filtering is required; `prerelease` is deserialized and rejected along with drafts/unpublished entries. Host coverage checks out-of-order 2.0.9 / prerelease 3.0.0 / official 2.0.11 input and prerelease rejection.

## Cloud acceptance boundary

Host tests must pass for the every-launch prompt. Production CI must pass the exact package/certificate gate, normal manifest/version/ARM64/16 KB checks, and official-release publication. The owner must separately verify visual Adaptive corrections, actual download speed, installer behavior, and upgrade from a stable-signed installation.

## 2.0.14 prerelease test boundary

The source now reads the renamed `Exodi-dio/Tune` API directly; legacy `Exodi-dio/Music` URLs still redirect for older installed builds. Official-only selection is intentionally unchanged: drafts and prereleases are rejected, and the highest numeric official `music-X.Y.Z` version wins independent of API order.

Tune 2.0.14 is an owner-test **prerelease** and is not latest. Existing stable 2.0.13 therefore cannot discover it through the in-app updater. This is a platform/API behavior of the already-installed updater, not something the uninstalled 2.0.14 APK can change retroactively. The owner installs 2.0.14 manually for visual testing. After explicit approval, a subsequent official version provides a valid 2.0.14 → official in-app update test. Do not promote 2.0.14 to latest or claim that stable 2.0.13 can see it.

## 2.0.17 official Latest verification

The owner approved the 2.0.17 prerelease and explicitly requested its promotion. On 2026-12-08 the existing release was edited to `prerelease: false` and marked Latest without changing its Exodi-dio author, normal APK, notes, or checksum. GitHub `/releases/latest` returns `music-2.0.17`, and applying the app's highest-numeric official-release filter to the live list selects `music-2.0.17`; its asset is `Tune-2.0.17.apk`. Older stable-signed installations can therefore discover it through the existing updater. An installation already running 2.0.17 does not offer the same version again. Actual older-version → 2.0.17 device installation remains owner verification, distinct from the confirmed API selection.
