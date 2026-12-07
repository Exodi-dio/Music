# Durable Research Audits

These reports are part of the project's context-compaction safety mechanism. Delegated agents write their complete findings here directly; chat messages are only summaries. A report must distinguish inspected facts from proposals and unverified behavior, identify exact source revisions and paths, and avoid claiming builds or visual parity that were not verified.

| Report | Scope | Pinned source / status |
| --- | --- | --- |
| `AIRMEDY_AUDIT.md` | Android architecture, database/playback/lyrics, PC-sync removal and local-library migration | Airmedy `d828bcf0c4d58f35d319e566c917a2c3d51a3092`; complete |
| `BITCHORD_AUDIT.md` | Six requested screen families, assets, motion, dependencies, license and local-data port map | BitChord `a085ac6fa7690f017f10ad49a22992c68061cd5f`; complete |
| `RETRO_MUSIC_AUDIT.md` | Home information architecture, profile/avatar/banner, local history and Compose adaptation | Retro Music `41af88df479c9571592327d0ccc53901f6a67b6e`; complete |
| `PLATFORM_AND_BRANDING_RESEARCH.md` | Adaptive/themed/dark-mode launcher icons, live appearance, verifiable rebrand references | Platform research; complete |
| `TUNE_OLED_INSIGHTS_AUDIT.md` | OLED/shared Insights chart semantics, contrast, labels and responsive layout | Tune 2.0.7 source audit; fixes cloud-verified in CI `47537327235`, owner visual acceptance pending |
| `TUNE_STARTUP_RELIABILITY_AUDIT.md` | BitChord initialization race and service-first process recreation | Tune 2.0.7 source audit; fixes applied, owner device verification pending |
| `TUNE_SETTINGS_CONSOLIDATION.md` | Native settings routes, Appearance player controls, Theme layout and omitted nonfunctional options | Tune 2.0.8 source audit; fixes cloud-verified in CI `47578625969`, owner acceptance pending |
| `TUNE_2_0_13_TOUCHUPS.md` | Permanently black launcher/About resources, twelve-font provenance and updater acceptance boundary | 2.0.13 published; live updater selection verified |
| `JOI_TUNES_ADAPTIVE_REFERENCE.md` | Owner-supplied Joi Now Playing/Lyrics/Queue videos, exact layout/motion/font/output contracts and font provenance | Tune 2.0.12 owner-approved |
| `TUNE_ADAPTIVE_PLAYER.md` | Adaptive reference layout, multi-color artwork palette, regular Lyrics integration and regression coverage | Tune 2.0.11 published; superseded by 2.0.12 Joi overhaul |
| `TUNE_UPDATER_COMPATIBILITY.md` | Every-launch prompt, numeric official-release selection, downloads and stable-signature enforcement | Tune 2.0.12 published; live updater selection verified |

See [`../IMPLEMENTATION_PLAN.md`](../IMPLEMENTATION_PLAN.md) for delegation session IDs and current implementation status.
