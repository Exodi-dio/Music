# Tune 2.0.13 Touch-up Audit

**Date:** 2026-12-07
**Status:** Tune 2.0.13 republished by Exodi-dio with only the normal APK; owner launcher/font/updater acceptance pending
**Boundary:** Source/resource inspection and font metadata validation only; no local Android build, emulator, device, launcher, or updater UI test

## Permanently black default icon

The owner superseded the earlier light/dark launcher behavior. `values/apple_music.xml` and `values-night/apple_music.xml` now both select the official Figma Dark asset. Both adaptive background aliases are `#FF000000`. Every `mipmap-<density>/ic_launcher{,_round}.png` is byte-identical to its `mipmap-night-<density>` counterpart, so legacy launchers also receive black artwork in light mode. About consumes the same `apple_music` alias and therefore uses Dark artwork as well.

`mipmap-anydpi-v26/ic_launcher{,_round}.xml` retain the separate `apple_music_monochrome` layer for Material You. The signed workflow now fails if either alias ceases to select Dark/black, any default/night bitmap differs, or the monochrome layer disappears. Source PNG inspection at xxxhdpi confirms matching dark center pixels in default and night variants. Launcher caching/appearance still requires owner device acceptance.

## Expanded Adaptive font library

The selector now contains twelve persisted values: SF Pro, Serif, Typewriter, Blackletter, Instrument Serif, Playfair Display, DM Serif Display, Cormorant Garamond, Space Grotesk, Comfortaa, Caveat, and Dancing Script. SF Pro remains default. Selection affects lyrics only; metadata and other player themes keep their existing typography, and Arabic-script lines retain Vazirmatn.

All font families below come from the corresponding `google/fonts/ofl/<family>` directory. Their SIL Open Font License texts are packaged under `mobile/androidApp/src/main/assets/fonts/`.

| Choice | Upstream family | Android assets |
|---|---|---|
| Typewriter | `courierprime` | Existing static Regular/Bold |
| Blackletter | `unifrakturcook` | Existing static Bold |
| Instrument Serif | `instrumentserif` | Static Regular |
| Playfair Display | `playfairdisplay` | `wght=400/700` static instances |
| DM Serif Display | `dmserifdisplay` | Static Regular |
| Cormorant Garamond | `cormorantgaramond` | `wght=400/700` static instances |
| Space Grotesk | `spacegrotesk` | `wght=400/700` static instances |
| Comfortaa | `comfortaa` | `wght=400/700` static instances |
| Caveat | `caveat` | `wght=400/700` static instances |
| Dancing Script | `dancingscript` | `wght=400/700` static instances |

Variable fonts were instantiated locally with fontTools 4.69.1 using `updateFontNames=True`, rather than relying on platform variable-font weight resolution. A second metadata audit confirmed every generated file is static (`fvar` absent) and reports the intended Regular/Bold names. Cormorant Garamond and Space Grotesk initially exposed their upstream Light default metadata before this correction; both now report Regular/Bold correctly.

## Updater acceptance boundary

`GitHubAppReleaseSource` in 2.0.12 selects the highest numeric official `music-X.Y.Z` release and rejects prereleases. It is therefore the supported baseline for the 2.0.12 → 2.0.13 in-app updater test. The 2.0.11 APK used first-compatible API order and could report no update when that entry was older; 2.0.13 cannot retroactively repair an installed 2.0.11. Upgrading from 2.0.11 requires one manual install of 2.0.12 or newer.

Post-publication verification confirmed official `music-2.0.13`, `Tune-2.0.13.apk`, versionCode 27, the stable package/certificate, both checksums, and numeric updater selection despite GitHub API ordering and the abandoned 3.0.0 prerelease. Signed run `47768007847` also printed the black-resource/Material You gate. `Tune-2.0.13.apk` SHA-256 is `06fca024ea415588543f9da56d04e09eac35bcd452458dda62144b20bdb60b18`; unminified SHA-256 is `bcc73fbac48d6334d3ccbe667601b93f9fcb87daa63f982c5805e05bae4ba648`. The release was subsequently recreated by **Exodi-dio** at https://github.com/Exodi-dio/Tune/releases/tag/music-2.0.13 with only the normal APK and a single-entry checksum. Its notes contain only What's new and Bug fixes. The legacy repository API redirect returns HTTP 200. Owner launcher, font, and actual in-app update acceptance remain separate.
