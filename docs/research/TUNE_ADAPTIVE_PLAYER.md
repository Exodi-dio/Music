# Tune Adaptive Player Audit

**Date:** 2026-12-06
**Status:** Tune 2.0.10 published; Tune 2.0.11 lyrics/palette/layout repairs implemented, cloud verification pending
**Verification boundary:** source/resource inspection only; no local build/test, emulator, or device was used

## Reference mapping

The owner supplied four references and clarified that the circular tick position beside Favorite is Tune's existing three-dot menu position. Adaptive applies only to the unified Now Playing/Lyrics/Queue player, not to the rest of Tune.

- Appearance → Full-screen player → Player style exposes Adaptive as a fourth persisted `PlayerTheme`. Default, Legacy, and Simple keep their original rendering branches.
- Full-screen cover art selects the full-bleed top hero or the square/card layout. Both use the existing `PlayerArtwork`/AutoMix cover pipeline.
- Title and artist lead the metadata row; Favorite and the circular three-dot action sit at its trailing edge. The menu calls the original `onOpenMenu` through `menuAnchor`, so Tune's 2.0.8 `AnchoredPopupMenu` and all local actions remain unchanged.
- The existing `TransportRow`, `PlayerScrubber`, quality label, volume row, output sheet, current-lyric strip, and panel callbacks are reused. Shuffle and Repeat have their own row; Audio output, Lyrics, and Queue form the footer.
- Lyrics and Queue retain their existing imported components and local behavior. No new Queue layout was inferred from the absent reference. Their compact artwork/header, palette, controls, and background belong to the same Adaptive presentation.

## Integration architecture

`AdaptivePlayerLayout.kt` is a dedicated composition inside the existing `NowPlayingScreen` host. It is not another playback screen or service. The parent continues to own playback state, queue selection/editing, lyrics preparation/translation/sharing, sheets, back handling, output selection, and menu state.

`rememberAdaptiveArtworkPalette` reuses the existing cached 128-pixel artwork decode. Unlike detail pages, Adaptive chooses its light/dark conversion from the cover's dominant relative luminance rather than Tune's global theme. A shared gradient/scrim protects foregrounds, and full-bleed status icons additionally use the existing top-band luminance sample.

`LocalPlayerInk` is null by default, preserving every existing theme's white controls. Adaptive supplies the contrast-corrected `ArtworkPalette.onBackground`; shared player controls, lyric rows, and queue rows consume it through `playerInk`/`chromeWhite`. `LocalAdaptiveAccent` similarly scopes selected Shuffle/Repeat/footer states to Adaptive's cover accent.

The existing pre-blurred artwork movable content supplies card and panel backgrounds. Reduced motion switches pane crossfades to snaps, while the existing reduced-animation/dynamic-blur settings continue to govern shared controls and lyrics.

## Regression coverage

- Android host tests cover persisted enum identity/order, panel selection, and luminance decisions.
- Compose test source covers card vs full-bleed structure, the real menu callback, and Lyrics panel/control mounting.
- `AppearanceContentTest` covers choosing Adaptive from Player style.
- Existing player/menu/settings tests continue to guard the other themes and local actions.

Mobile CI `47603706626` passed shared tests, Android host tests, and assembly. Signed run `47605115994` passed production builds, manifest/stable-signature/ARM64/16 KB checks, and published the official `music-2.0.9` release. Downloaded checksums and direct local-header alignment checks also passed.

## 2.0.10 owner-feedback repairs

The owner's current/reference screenshots exposed a hard full-bleed seam, oversized lyrics, an unwanted lyric preview and volume slider, and custom heart/menu buttons inconsistent with Tune. Adaptive now uses the regular `CircleGlyph` Star/More controls, removes preview/volume from its composition, scales lyric text to 78%, and applies an offscreen `DstIn` alpha feather to the hero artwork. The footer also exposes the reference's More action through the same anchored menu.

`ActionListItem.enabled` now controls click semantics, disabled accessibility state, and label opacity. Under Adaptive, Full-screen cover art remains interactive while player-specific preview/duration/animation/blur/volume/status switches are visibly disabled. App theme/transparency and nonvisual playback actions remain available; the other player themes keep every previous option.

These 2.0.10 changes passed Mobile CI `47667306650` and signed run `47670012641` and were published as official release `music-2.0.10`. The owner's subsequent visual feedback is handled below; earlier verification is not evidence for 2.0.11.

## 2.0.11 regular Lyrics and multi-color palette repair

The 78% lyric scale was a deviation and is removed. Adaptive uses the same 34sp/41sp synced and 30sp/38sp plain lyric styles as the regular player. The layout root cause was the missing 30dp parent gutter: `LyricsPanel` and `InlineQueue` deliberately bleed that gutter outward before applying their own content padding, so omitting it shifted the panels. Adaptive now restores that container, the regular 54dp artwork/60dp header, compact 16sp metadata, lyrics status slot, regular no-volume transport spacing, and the existing `playerActions` row. Lyrics behavior remains in `NowPlayingScreen`.

`ArtworkPalette` keeps separate dominant and Adaptive-accent seeds. `selectAdaptiveAccent` prefers a saturated swatch at least 0.18 normalized RGB distance from the dominant swatch, preventing a large green population from eliminating a smaller red detail. Only Adaptive maps that accent to `onBackground`, `onBackgroundVariant`, `accent`, and divider; existing detail palettes and other player themes are unchanged. Lightness is adjusted toward 4.5:1 against the generated background while retaining hue. Thus green/red artwork can produce a green background and red title, lyric, transport, scrubber, timestamp, mode, and footer foregrounds. A monochrome cover uses its available neutral swatch.

Adaptive main no longer mounts origin or output captions and has no duplicate footer More. Its footer is Audio output/Lyrics/Queue with SpaceBetween placement; the regular metadata Star/More menu remains. The Lyrics panel intentionally uses the regular `playerActions`, including its own output behavior. Host tests cover green/red accent selection and monochrome fallback; Compose source asserts regular Lyrics status/actions. Fresh CI and owner visual acceptance are required.
