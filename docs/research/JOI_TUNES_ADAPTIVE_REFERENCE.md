# Joi Tunes Adaptive Reference Audit

**Date:** 2026-12-07
**Status:** Tune 2.0.12 owner-approved on 2026-12-07 (“you made it PERFECTTTT”)
**Evidence boundary:** owner-supplied screenshots and three MP4 recordings. No IPA was obtained. No emulator, device, or local Android build is used.

## Source material

Owner-uploaded recordings (kept outside source control):

- `/tmp/opencode/uploads/6eb6de8a-3bea-4103-9249-79f80d210091/1000495631.mp4`
- `/tmp/opencode/uploads/947fec29-5dfd-4eff-877c-b3a74a677070/1000495632.mp4`
- `/tmp/opencode/uploads/7f7cbe70-db00-45af-9647-1c109e9ef2e2/1000495633.mp4`

The owner also supplied Joi Now Playing/Lyrics/Queue images and a Queue promotional screenshot. These are the authoritative references for 2.0.12, superseding the earlier approximated Adaptive deck and the temporary request to remove Audio output.

## Confirmed visual contracts from supplied images

### Main player

- Full-bleed artwork occupies the upper region and dissolves into a cover-derived lower background; square/card artwork remains a persisted alternative.
- Left title/artist with two circular actions at the trailing edge. Tune maps these to Star and its real More menu.
- One transport row, left to right: Shuffle, Previous, Play/Pause, Next, Repeat. There is no separate Shuffle/Repeat row.
- Elapsed and remaining time sit above the progress bar, with truthful format/quality information centered in the same row. The progress bar has a narrow vertical thumb.
- Footer: Audio output at the leading edge; Lyrics, Queue, and More in the trailing group. Audio output must invoke Tune's real local output sheet.

### Lyrics

- Compact square artwork at the upper leading edge, title/artist beside it, Star/More discs trailing.
- Large left-aligned lyrics with active-line emphasis and inactive blur/fade. The corrected regular `LyricsPanel` content/gutter behavior is retained; the surrounding deck must remain Adaptive.
- The same single transport row, times/quality/thumbed progress, and four-action footer remain present. No regular-theme output capsule or substituted action deck.
- Font variation is visible in the references: default SF-style text, a typewriter face, and a blackletter face. SF Pro remains default. Selection belongs in native Appearance and must persist.

### Queue

- Compact header and Star/More discs match Lyrics.
- Summary includes total queue duration and current/total track position. Circular actions sit at the summary row's trailing edge.
- A Continue Playing/source section precedes local queue rows. Rows have leading drag handles, square artwork, title/artist, and trailing row menus.
- The same transport/progress/footer deck remains mounted. Local jump/reorder/remove/clear/select behavior must remain connected.

### Color and motion

- The background and controls use separate cover-derived color roles. Supplied examples include blue/cyan, brown/peach, and olive/pink pairings; monochrome white chrome is not an acceptable substitute on multicolor covers.
- Main → Lyrics → Queue keeps the same Adaptive deck. Video timing, easing, artwork collapse, lyric focus, blur, queue-row movement, selected states, and reduced-motion behavior require frame analysis before implementation claims.

## Font provenance

The default remains Tune's bundled SF Pro Display. For the two visibly distinct variants, the implementation acquired redistributable Google Fonts sources directly:

- UnifrakturCook Bold: `google/fonts/ofl/unifrakturcook/UnifrakturCook-Bold.ttf`, SHA-256 `ea002fa9c65f1a612af100e00d87ab65f16381f450020ec3d021f3dbf79a6dcd`; SIL OFL 1.1.
- Courier Prime Regular/Bold: `google/fonts/ofl/courierprime/`, regular SHA-256 `72f793376f8e2841656bf21d77a5de010f2929bd6956a22ee848ad0c7eb978af`, bold SHA-256 `ff1f38786c849d1c41fa8e447960abdb2bd75fdfb0cfcdeb524fad65a5af3638`; SIL OFL 1.1.

Arabic-script lyrics retain the existing Vazirmatn fallback rather than being forced into a Latin display face.

## Implementation and verification status

The 2.0.12 source now implements the unified five-action transport, thumbed progress bar, four-action footer with real output/menu callbacks, shared Main/Lyrics/Queue deck, Queue summary/actions/rows, persisted lyric font selection, and numeric official-release updater selection. Static diff/resource/import checks pass. Mobile CI `47732205567` and signed run `47733519860` passed. Official release `music-2.0.12` is published; both downloaded assets passed `SHA256SUMS` (`Tune-2.0.12.apk`: `889f06dba193737fa7779ab40f0525b37c73c4ef940d46ce5cfdbead781e46e0`). Video-motion tuning and picture-perfect/device parity can only be accepted by the owner after cloud-built APK testing.

## 2.0.14 owner-comparison refinement

The owner's newer comparisons isolate three remaining visual causes:

- The old Adaptive palette reused the detail page's 13% dark or 91% pale background and the shared blurred-cover renderer added another 34–64% black scrim. Adaptive now uses a 36–54% dark-art or 58–74% light-art HSL primary range, bypasses only its own shared black scrim, and keeps the cached blurred artwork visible beneath a primary-color wash. Other player themes keep the original scrim.
- Population-weighted saturation could choose a lighter shade of the dominant hue. The secondary selector now requires real hue separation when a chromatic candidate exists, uses a fourth-root population weight, and only then falls back to distinct neutrals/monochrome tones. The primary remains dominant-driven; the secondary drives `LocalPlayerInk` and `LocalAdaptiveAccent`.
- Crossfading entire Main/Lyrics/Queue screens duplicated and remeasured the transport, scrubber, and footer. Those controls now have one persistent call site. AnimatedContent moves only the changing content, metadata expands/collapses in place, and the blurred background never remounts for pane changes. Reduced motion still snaps.

The card cover uses the regular player's 30dp horizontal gutter and reserves 80dp (20dp title gap + 60dp metadata) instead of centering an undersized image alone. Footer actions are slightly smaller at 48dp targets/22dp icons, with 16dp bottom space; transport Shuffle/Repeat remain at their original size. Adaptive's Reduce dynamic blur and Blur unfocused lyrics settings are interactive again. Host tests cover hue choice, brightness ranges, pane direction, and card sizing. Cloud compilation and owner device comparison remain required; this is not yet a visual-parity claim.

## 2.0.15 clear full-screen artwork correction

The owner's 2.0.14 screenshots show that the remaining softness/tint is in the hero path, not the palette roles. A center-cropped square cover inside a 68%-height viewport enlarges the bitmap horizontally, while the previous 48%-to-100% alpha feather and overlaid primary gradient affect most of the picture. The reference instead keeps the upper artwork clear and uses a much shorter bottom transition.

Adaptive now uses `ContentScale.FillWidth` plus `Alignment.TopCenter` for its raw and AutoMix-decoded hero images. This preserves the existing 1200px request but avoids enlarging square art to fill the viewport height. The optional scale/alignment parameters default to `Crop`/`Center` throughout `AutoMixCover`, `DecodedCover`, `AutoMixIncomingStill`, and `AutoMixPlayerCover`; only Adaptive's call site overrides them, so Default/Legacy/Simple and mini artwork are unchanged.

The primary gradient is painted behind the hero rather than over it. The hero occupies 58% of the player height and remains opaque through 72% of that region, limiting the alpha fade to the final 28% (about 16% of the screen) and leaving the upper art untouched. On phones, Adaptive ignores the saved card preference and always uses this full-screen presentation. Appearance shows Full-screen cover art enabled but noninteractive; the underlying preference is preserved for other player styles. Host coverage asserts the short-fade contract, and Compose coverage expects the Adaptive cover switch to be disabled. Cloud and owner verification are still separate.

## 2.0.16 matching-crop blur correction

Owner device testing showed that 2.0.15's `FillWidth` approach could finish the raw square image before the viewport's fade began, producing a hard edge and a flat purple lower field. The reference instead uses a moderately enlarged cover and progressively blurs its actual bottom pixels.

Tune 2.0.16 therefore restores `ContentScale.Crop` for a dedicated `heroArtwork` slot, aligned to the top inside the shorter 58% viewport. This fills the entire fade region with less enlargement than the original 68% crop. The ordinary `artwork` slot remains Crop/Center for Adaptive thumbnails and wide cards; non-Adaptive call sites are unchanged.

`AdaptiveHeroArtwork` now renders two copies of the same crop: a 24dp `Modifier.blur` copy revealed from 56% to 96%, and the sharp copy opaque through 72% and transparent by 96%. Both use offscreen `DstIn` masks, and the primary wash stays behind them. Thus the bottom transition is a true same-image blur rather than a transparent fade into an independently scaled backdrop. The existing 1200px request is retained. Host tests cover the opaque/blur/fade ordering and short transition contract; cloud and owner visual verification remain separate.

## 2.0.17 exact background and smoothstep settle

Owner testing showed that recoloring the dominant swatch still produced an “off” background, and linear alpha ramps exposed a band. Adaptive's background and wash now use the existing bottom-18% artwork mean (`Seed.edge`) directly, with no HSL saturation/lightness transformation. `adaptiveBackgroundColor` is an identity function covered by a host test so future palette work cannot silently recolor it. Secondary UI ink is still contrast-corrected independently.

Main no longer mounts the independently scaled `FullArtworkBlurBackdrop`; the root's exact lower-edge RGB is the only background behind the hero. Lyrics/Queue retain that shared blur path. Other themes' palettes and backdrop behavior are unchanged.

The hero masks now use 17 sampled smoothstep stops rather than linear ramps. Sharp alpha is 1 through 72% and eases to 0 at 96%. Blur alpha eases from 0 at 48% to 1 at 88%, then eases back to 0 from 96–100%, ending on the exact root background rather than another bitmap or tint. This makes the sharp → blurred → exact-color settle continuous at both ends. Host tests assert exact color identity, smoothstep midpoint, mask ordering, and zero alpha at the final boundary. Cloud and owner visual verification remain separate.
