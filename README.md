# Music

An unofficial, local-first Android music player derived from [Airmedy](https://github.com/misa198/airmedy), with requested UI adaptations from [BitChord](https://github.com/kushagrasinghx/BitChord) and [Retro Music](https://github.com/RetroMusicPlayer/RetroMusicPlayer).

> **Development status:** the pinned Android source and durable product/implementation documents are imported, and the upstream Android baseline passed [Mobile CI run 46278052852](https://github.com/Exodi-dio/Music/actions/runs/46278052852). The standalone local-library transformation and UI ports are in progress. Do not interpret the requested feature list as a list of completed features. See the implementation plan for exact status.

## Product documents

- [Preserved owner brief and detailed requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Living implementation plan, decisions, verification, and compaction handoff](docs/IMPLEMENTATION_PLAN.md)
- [Exact upstream revisions and archive hashes](docs/UPSTREAM_SOURCES.md)
- [Durable research audits](docs/research/)
- [Agent continuity rules](AGENTS.md)

## Intended product direction

Music will be a standalone offline-capable player with user-selected local audio directories, automatic library synchronization, rich metadata/artwork/lyrics, local tag and artist-artwork tools, configurable navigation, monochrome light/dark/AMOLED themes, adaptive/themed icons, and the requested BitChord/Retro Music screen adaptations. Desktop pairing and PC library sync will be removed; non-PC online lyrics and integrations such as Last.fm will remain optional enhancements.

## Cloud-only build policy

Compilation, automated tests, packaging, and releases are intended to run in GitHub Actions. No emulator or physical-device test is part of this project's development workflow. The owner tests published APKs.

The upstream Android baseline uses JDK 21, Android SDK 37, NDK `30.0.16248370`, CMake 3.22.1, native FFmpeg/AAudio playback, and a checksum-pinned Lua lyrics-plugin sandbox. The relevant workflows are under `.github/workflows/`; their Music-specific naming and release configuration are updated as implementation progresses.

## License and attribution

This modified derivative is distributed under **GNU GPL v3.0**. See [LICENSE](LICENSE), upstream [NOTICES](NOTICES), and [source provenance](docs/UPSTREAM_SOURCES.md). Additional imported code, fonts, vectors, and other assets require their own applicable notices.

Music is unofficial and is not endorsed by Apple, the upstream authors, or referenced service providers. Apple and Apple Music are trademarks of Apple Inc.; Material You and Android are trademarks of Google LLC.
