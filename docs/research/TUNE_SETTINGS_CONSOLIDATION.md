# Tune Settings Consolidation Audit

**Date:** 2026-12-06
**Status:** parent-completed after delegated settings worker `ses_db897f5bbffecW9elRBr4tz4AO` disconnected; implementation cloud-verified in CI `47578625969` and signed run `47580367924`, owner acceptance pending
**Verification boundary:** source/resource inspection only; no local build/test, emulator, device, or Git mutation was used

## Owner requirements mapped

- Remove the Settings → Playback destination and place player/playback controls in Appearance.
- Use Tune's native cards, `ActionList`, `Selection`, typography, and Material switches on every settings route.
- Put BitChord's persisted **Hide lyrics preview** preference in Appearance.
- Fix the vertical Theme text regression without changing the popup's appearance.

## Implementation

- `SettingsContent` no longer exposes Playback. `AppStackPage.SettingsPlayback` remains only as a compatibility alias that renders Appearance for any pre-existing stack.
- `TuneAppearanceSettings` adapts persisted `AppSettings` flows to explicit `PlayerAppearanceState` and `PlayerAppearanceCallbacks` consumed by native `AppearanceContent`.
- Appearance groups Theme/transparency, player presentation, and audio/playback actions. Song transition, volume normalization, and equalizer open Tune's existing native subpages.
- Settings → Integrations → Lyrics uses the original native `LyricsContent` and provider/format cards. The obsolete `BitChordPlayerSettings` route adapter was removed.
- `SelectionValue` no longer assigns a weighted width to its selected text. This reverts the layout change that squeezed the separate ActionList label into a one-character column while retaining single-line ellipsis.

## Persisted controls retained

Full-screen cover art, hide lyrics preview, show total duration, player background, animated cover art and cellular use, blur unfocused lyrics, hide volume bar, hide status bar, hide playing source, reduce animation/dynamic blur/blend effects, swipe-to-play-next, stop on task removal, and sleep-timer fade-out all map to the same existing preferences. No preference reset or migration is needed.

## Deliberately not exposed

The native FFmpeg/AAudio integration does not implement BitChord's skip-silence processor, queue history, best-part analysis, streaming quality/account controls, or model-driven Automix workflow. Those rows were not moved into Tune's native Appearance screen merely to preserve their labels. Existing native song-transition, normalization, equalizer, and sleep-timer behavior remains available instead.

## Modified paths

- `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/bitchord/adapter/TuneAppearanceSettings.kt` (new adapter)
- `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/bitchord/adapter/BitChordPlayerSettings.kt` (removed)
- `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/screens/{AppearanceContent,SettingsContent}.kt`
- `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/navigation/{AppDestinationContent,AppNavigationMetadata}.kt`
- `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/Selection.kt`
- `mobile/androidApp/src/main/res/{values,values-en}/strings.xml`
- `mobile/androidApp/src/androidTest/kotlin/me/misa198/airmedy/{AppNavigationTest,ui/screens/AppearanceContentTest}.kt`

Cloud tests must verify compilation, the one-line Theme regression, Playback's absence from the root, Appearance's new toggles, native subpage navigation, and Lyrics provider settings. Owner visual acceptance remains separate.
