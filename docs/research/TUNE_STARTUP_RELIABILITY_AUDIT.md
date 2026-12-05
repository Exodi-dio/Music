# Tune Startup Reliability Audit

**Date:** 2026-12-06  
**Verification boundary:** static source audit only. No owner logcat was available, no build/test was run locally, and no emulator or device was used. These are concrete defect fixes, not a claim that owner device verification has already passed.

## Owner symptom

Music 2.0.6 opened successfully once, then closed automatically on subsequent launches. A proper fix must preserve the saved library, queue, settings, and credentials rather than clearing application data or hiding every exception.

## Findings and fixes

### 1. BitChord host installation raced its first settings collectors

`AirmedyApplication.onCreate()` previously called `AppSettings.initialize(this)` and `AutomixModels.install(this)` before `PlayerPlatform.install(bitChordPlayerHost)` and `AppUi.install(bitChordAppUiHost)`.

- `AppSettings.initialize()` immediately launches an IO coroutine that reads `PlayerPlatform.host.settings.prioritizeSpotifyCanvas` and `disableSpotifyCanvas` (`settings/AppSettings.kt`).
- `PlayerPlatform.host` throws `IllegalStateException("PlayerPlatform.install() was never called")` when no host is installed (`player/PlayerHost.kt`).
- `AutomixModels.install()` launches another collector of `AppSettings.smartFadeEnabled`; that getter also resolves `PlayerPlatform.host.settings` (`playback/AutomixModels.kt`, `settings/AppSettings.kt`).
- Persisted state and IO scheduling can change which side wins this race, matching an intermittent startup failure rather than a deterministic resource error.

**Fix:** install `PlayerPlatform` and `AppUi` synchronously before `AppSettings.initialize()` or `AutomixModels.install()` can launch any collector. No data is reset and no exception is swallowed.

### 2. PlaybackService assumed Activity had initialized the library runtime

`PlaybackService.onCreate()` called `AndroidPlaybackRuntime.initialize(applicationContext, AndroidSyncRuntime.syncStore())` without first initializing `AndroidSyncRuntime`.

- `AndroidSyncRuntime.syncStore()` depends on its `lateinit` store, which is created only by `AndroidSyncRuntime.initialize(context)` (`sync/LibrarySyncService.kt`).
- MainActivity normally initializes it first, but Android can recreate a service in a new process before an Activity. In that order, the service crashes before its restored-session error handling begins.

**Fix:** call idempotent `AndroidSyncRuntime.initialize(applicationContext)` at the start of `PlaybackService.onCreate()`, before resolving its store or initializing playback/Last.fm. This covers both Activity-first and service-first process recreation.

### 3. Restored media failures already have a recovery boundary

The saved queue restore path in `PlaybackService` catches restoration failures, logs them, and clears only the restored playback session. `restoreCurrent()` similarly handles unavailable or undecodable media without clearing the local library. Those existing boundaries should remain intact; no broad catch-all or preference deletion was added.

## Verification required

1. **Cloud verification passed:** commit `36cbd6d4f3095f36394b3fcc1b094457ab4b971b` passed shared and Android host tests plus assembly in Mobile CI `47537327235`; signed production run `47538927594` also passed.
2. Owner acceptance should cover cold launch with a saved paused queue, repeated force-close/reopen, launching from the playback notification after process death, and Automix both disabled and previously enabled.
3. If any close still occurs, capture the new `FATAL EXCEPTION` block. The fixes above target the two concrete startup-order defects; they are not presented as device-verified proof that every possible startup cause is exhausted.
