# Platform and Apple Music Rebrand Research

**Status:** Completed by parent agent after two delegated model-service timeouts
**Updated:** 2026-11-30
**Scope:** Android adaptive/themed/light-dark launcher icons, live in-app appearance, and evidence for the requested Apple Music iOS 27 rebrand
**Verification boundary:** documentation and source inspection only; no launcher/device test has been performed

## 1. Executive conclusions

1. The requested Apple Music rebrand is real and publicly documented; it is not merely a concept or rumor. Apple introduced the identity in October 2026, and reporting on the public iOS 27.2 release describes the new Music icon and interface changes.
2. The relevant icon treatment is **black Music note on a white background in light/default mode**, and **white Music note on a black background in dark mode**. Reports also describe a slightly redesigned note, rather than only recoloring the old glyph.
3. Apple Music's iOS 27.2 interface reportedly uses **blue selected-tab/settings highlights**, while Library iconography loses color. The owner explicitly requested monochrome highlights in Music instead. Music should therefore follow the owner's monochrome instruction and record blue-highlight omission as an intentional product deviation, not mistakenly add pink or blue accents.
4. Android 13/API 33+ themed icons are implemented by adding a single `<monochrome>` layer to both regular and round adaptive-icon XML. This is fully supported only when the user enables themed icons and the launcher supports them.
5. Day/night launcher artwork can be supplied with default and `night` resource variants. However, Android does not offer an app-controlled guarantee that every launcher immediately invalidates and redraws cached icons when system night mode changes. Implement night-qualified resources as the platform-supported best effort; do not promise universal instant refresh.
6. Activity aliases can provide manually selected icons but do not solve reliable automatic system-mode switching. Toggling aliases has launcher/shortcut/recent-task side effects and should not run silently on every configuration change. A manual selector may be offered only as a disclosed fallback after the resource-based implementation is evaluated by the owner.

## 2. Apple Music rebrand evidence

### Public-release reporting

- **9to5Mac, 2026-10-27:** [iOS 27.2 adds new app icon for Apple Music, more design updates](https://9to5mac.com/2026/10/27/ios-27-2-adds-new-app-icon-for-apple-music-more-design-updates/)
  - States that iOS 27.2 launched with a new Music icon.
  - Describes a white icon with a black music logo by default and a black icon with a white logo in dark mode.
  - Reports blue selected-tab highlights, monochrome Library list icons, black widgets, and a bolder lowercase wordmark.
- **MacRumors, 2026-10-21:** [Apple Music's New Look is Now Live on Apple's Website](https://www.macrumors.com/2026/10/21/apple-music-website-rebranded/)
  - Reports that Apple officially introduced the new identity on 2026-10-21.
  - Describes black-and-white branding and a distinct new font/wordmark.
- **The Verge, 2026-10-21:** [Apple Music has a new logo](https://www.theverge.com/tech/1015533/apple-music-new-logo)
  - Confirms the official identity announcement and the preceding iOS 27.2 beta icon.
  - Describes sound/water-inspired motion branding; that campaign footage should not be confused with the simpler static app icon.
- **Engadget, 2026-10-14:** [People Are Hating On Apple's Redesigned Black-And-White Logo](https://www.engadget.com/2286289/people-are-hating-on-apple-s-redesigned-black-and-white-logo-130000000.html)
  - Search-indexed reporting describes a more tilted note, more oval note heads, and subtle shadowing in beta assets. These details require comparison with actual public-release artwork before tracing; do not derive exact geometry from this prose alone.
- **MacRumors, 2026-10-13:** [iOS 27.2 Adds New Apple Music Icon](https://www.macrumors.com/2026/10/13/ios-27-2-apple-music-icon/)
  - Beta-period evidence for black-on-white and white-on-black behavior. Final-release reporting above takes precedence.

### Product implications

- Use the new note shape and monochrome black/white icon treatment as the visual target.
- Obtain reference artwork from a public-release image or a legally reusable upstream vector and compare the traced result before claiming parity.
- Do not use the old Airmedy waveform glyph as the Music launcher icon.
- Do not use Apple's campaign wordmark as the Android app name; the owner explicitly chose **Music**.
- Do not claim that Apple supplied or endorsed this Android port.
- Apple icons/fonts/vectors are not assumed redistributable merely because another repository includes them. Provenance and license review remain mandatory. An original vector tracing/reconstruction used for this unofficial UI must be recorded with its reference and source.

## 3. Authoritative Figma icon export (2026-12-01)

The owner subsequently required **only** the artwork from [iOS and iPadOS 27 (Community)](https://www.figma.com/design/76ZkOnp0ccXyl0yzJxgqc8/iOS-and-iPadOS-27--Community-?node-id=507-24673), file last-modified `2026-11-19T11:12:55Z`. Figma API inspection located the actual App Icons components under `App Icons / _System Icons`:

- `2402:803` — **Icon=Music, Mode=Default**: original 256×256, 16-bit RGBA PNG, black Music glyph on white; SHA-256 `8a29c87bb089f5a7b4362607f62838fd2babee181284ef350b87e6461cbe2b3a`.
- `2402:805` — **Icon=Music, Mode=Dark**: original 256×256, 16-bit RGBA PNG, white Music glyph on black; SHA-256 `24e8a8b257ef51fefed244b6898ebebb4d787cfc9f1effbe837b4b2252d17bd1`.

These original exports are stored as `drawable-nodpi/apple_music_light.png` and `apple_music_dark.png`; they are not generated substitutes. `values/apple_music.xml` selects Default for light mode, and `values-night/apple_music.xml` selects Dark for night mode. Both regular/round adaptive launchers and the About screen consume the same `apple_music` alias. The separate Material You layer is a 432×432 alpha mask derived from the Default Figma glyph, stored as `apple_music_monochrome.png` with SHA-256 `27640666610e35a78c6ee6a2e35c705581339e086e72f715ceba27772b090d8e`. The old custom Music-note vectors were removed. Launcher repaint/caching remains subject to the limitation documented below.

## 4. Android adaptive and Material You themed icons

### Official requirements

Primary source: [Android Developers — Adaptive icons](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive) (also available in the Compose documentation path).

- Adaptive icons are supported from Android 8/API 26; Music's minimum API 31 exceeds this baseline.
- Provide separate `background` and `foreground` layers in `res/mipmap-anydpi-v26/ic_launcher.xml`.
- Starting with Android 13/API 33, provide a single `monochrome` layer for themed app icons.
- Themed rendering requires the user to enable themed app icons **and** launcher support. Without either, the normal adaptive icon appears.
- Use 108×108dp layers and keep the logo inside the central 66×66dp safe zone; Android recommends at least 48×48dp for the logo.
- Add the monochrome layer to `ic_launcher_round.xml` as well as `ic_launcher.xml`.
- The manifest must reference the adaptive icons through `android:icon` and optionally `android:roundIcon`.

Additional official reference: [AdaptiveIconDrawable API](https://developer.android.com/reference/android/graphics/drawable/AdaptiveIconDrawable), which documents the optional monochrome drawable and its theme-tinted use.

### Existing Airmedy baseline

Inspected files:

- `mobile/androidApp/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` already contains `background`, `foreground`, and `monochrome` entries.
- `mobile/androidApp/src/main/res/drawable/ic_launcher_monochrome.xml` is an Airmedy waveform vector, not the requested Apple Music note.
- `mobile/androidApp/src/main/res/drawable/ic_launcher_foreground.xml` is the same old brand family and must be replaced.
- Density-specific launcher bitmaps and an About-screen icon also contain old branding and need replacement or removal where redundant.

Therefore, Music needs new artwork but **does not need a new themed-icon mechanism**.

### Implementation resource map

```text
res/
  drawable/
    ic_launcher_foreground.xml          # black note, default/light
    ic_launcher_monochrome.xml          # single-alpha Music note
  drawable-night/
    ic_launcher_foreground.xml          # white note
  values/
    colors.xml or icon colors           # white background, default/light
  values-night/
    colors.xml                          # black background
  mipmap-anydpi-v26/
    ic_launcher.xml                     # bg + fg + monochrome
    ic_launcher_round.xml               # bg + fg + monochrome
```

Keep all default resources present; a night-only resource without its default is incorrect. The normal monochrome layer remains a single-alpha glyph and does not need separate light/dark artwork because the launcher applies its own theme colors.

## 5. Light/dark launcher switching and the caching limitation

### What resource qualifiers provide

Official source: [Android Developers — App resources overview](https://developer.android.com/guide/topics/resources/providing-resources.html).

- `night` and `notnight` are valid configuration qualifiers from API 8.
- Android selects matching resources when a resource is requested, and night mode may change while the process is alive.
- Default resources must always exist.

Using `drawable-night` and `values-night` is therefore the correct declarative way to offer alternate icon layers.

### What they do not guarantee

The launcher, not Music, loads, caches, masks, and displays the launcher icon. Resource support does not give the app control over the launcher's cache invalidation or repaint schedule. A launcher may:

- update immediately after a night-mode change;
- update after its own configuration refresh;
- retain the old bitmap until another launcher/system event;
- require a launcher restart, icon re-add, or app update in unusual implementations.

This means there are two separate acceptance statements:

- **Source complete:** correct default/night adaptive resources and monochrome layers are packaged.
- **Device behavior verified:** a named launcher/Android version updates as desired. Only the owner can supply this evidence under the no-hardware rule.

Do not use a fake in-app preview as evidence that the launcher updated.

### Activity-alias assessment

Manually switching `<activity-alias>` components with `PackageManager` can expose different manifest icons, but:

- it is not a reliable automatic system-dark-mode observer when Music is not running;
- component state changes can remove or alter launcher shortcuts and have recents/task behavior side effects;
- launchers can cache these icons too;
- toggling aliases during every configuration change would be fragile and disruptive.

**Decision:** implement default/night resources first. If owner testing shows unacceptable behavior on a target launcher, expose an explicit **Launcher icon: System / Light / Dark** preference with documented manual-refresh limitations, rather than hidden background component toggling. The preference and aliases should be implemented only with matching UI, persistence, and tests.

## 6. Live in-app appearance

This is separate from launcher behavior and is fully controllable by Music.

- Keep System, Light, Dark, and OLED/AMOLED choices in `ThemePreferences` and expose them through a lifecycle-collected state flow.
- In System mode, Compose's current configuration/`isSystemInDarkTheme()` must drive the palette. Configuration changes should update composition without requiring process restart.
- Light: monochrome dark emphasis on white/neutral surfaces.
- Dark: monochrome light emphasis on dark neutral surfaces.
- OLED/AMOLED: dark foregrounds with true-black base backgrounds and readable elevated surfaces.
- Preserve the existing `MainActivity` configuration/system-bar handling and add host tests for preference restoration and palette invariants.
- Do not use launcher activity aliases to change the in-app theme.

Relevant official background: [Android Developers — Implement dark theme](https://developer.android.com/develop/ui/views/theming/darktheme), which recommends System/Light/Dark choices and night-aware resources.

## 7. Verification plan without hardware

Cloud/static checks:

- Parse every icon XML and verify all referenced drawables/colors exist in default and night configurations.
- Verify both adaptive-icon XML files include the monochrome layer.
- Validate 108×108dp layers and vector bounds/safe-zone geometry.
- Assemble release/debug resources in GitHub Actions and inspect packaged resource names where practical.
- Unit-test icon-preference validation if the manual fallback is implemented.
- Add a repository reference comparison image only if its redistribution terms permit it; otherwise store the vector source and link to public reference URLs.

Owner acceptance checks after release:

1. Android 12: normal adaptive icons work; themed-icon toggle is not expected to provide Android 13 behavior.
2. Android 13+: themed icons use the Music monochrome note on a supporting launcher.
3. Default/light mode shows black note on white.
4. Dark mode shows white note on black.
5. Record launcher name/version and whether the icon updates immediately, after refresh, or not until launcher restart.
6. Confirm in-app System/Light/Dark/AMOLED changes immediately, independently of launcher caching.

## 8. Remaining implementation work

- Acquire/inspect BitChord's requested font/icon/vector assets and determine whether it already contains the new note.
- Produce a clean Music-note vector with documented provenance and a 66dp safe-zone check.
- Replace regular, round, monochrome, density-fallback, and About artwork as needed.
- Replace Airmedy's rose theme tokens with the owner's monochrome semantic tokens.
- Do not describe the visual result as identical until source/reference comparison and owner visual review are complete.
