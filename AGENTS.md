# Tune — Agent Continuity and Engineering Rules

## Start every session here

1. Read [`docs/PRODUCT_REQUIREMENTS.md`](docs/PRODUCT_REQUIREMENTS.md) in full. It contains the owner's verbatim request, polished brief, acceptance criteria, and source/asset rules.
2. Read [`docs/IMPLEMENTATION_PLAN.md`](docs/IMPLEMENTATION_PLAN.md) in full. It is the living task board, decision log, audit register, risk register, and context-compaction handoff.
3. Read any additional `AGENTS.md` files inherited from upstream or located below the directory you edit. Their scoped rules apply.
4. Read the durable audits in [`docs/research/`](docs/research/) relevant to the task. Delegated research must be written there directly by the subagent; a chat-only report is insufficient for compaction safety.
5. Inspect current source and CI state rather than assuming checklist status is accurate.

## Non-negotiable owner requirements

- App name: **Tune** (renamed from Music for 2.0.7). Standalone local-first Android player derived from Airmedy.
- Remove PC/desktop pairing and sync, but preserve Airmedy's non-PC online lyrics/integrations.
- Faithfully port the requested BitChord screens/assets/motion and adapt Retro Music Home/profile/banner as documented.
- Monochrome accents, light/dark/AMOLED, adaptive and Material You themed icons, live appearance updates.
- Local folders with automatic live synchronization, metadata/art/lyrics/word karaoke, navigation settings, tag editing, custom artist images, deletion, and useful offline-player options.
- All compilation, tests, and APK packaging run on GitHub-hosted cloud infrastructure. Never use a local emulator or physical device. The owner tests published APKs. Releases are published through the owner's GitHub profile with only the normal APK; do not use the Actions bot or publish an unminified build.
- Keep the requirements and living plan in GitHub. Update the plan after meaningful decisions/work so a compacted session can resume without chat history.
- Use Kimi K3.1 Pro subagents with the `max` variant and maximum available context for delegated work.

## Engineering discipline

- Preserve applicable upstream credits, license notices, and source provenance. The owner explicitly directs a personal build and says licensing is not a bottleneck; do not defer requested fonts/icons/brand assets pending clearance, but never claim official endorsement.
- Make minimal coherent changes within each vertical slice; do not replace working local playback architecture with unrelated frameworks.
- Do not expose nonfunctional settings or claim feature/visual completion without evidence.
- Separate implementation, cloud verification, and owner device verification in status reports.
- Never commit secrets, signing keys, API credentials, personal media, or generated build outputs that do not belong in source control.
- Do not run git mutations without the required explicit confirmation. Repository creation, commits, pushes, tags, and releases follow the owner's authorization and environment-policy confirmation flow.
- Do not test on hardware. Use host tests, static checks, resource validation, and GitHub Actions.

## Handoff update protocol

Before ending a work segment or when context is nearing compaction:

1. Update the current handoff summary, completed checkboxes, decisions, blockers, source revisions, and next actions in `docs/IMPLEMENTATION_PLAN.md`.
2. Record exact modified paths and relevant CI run/release links.
3. Record any new owner instruction in `docs/PRODUCT_REQUIREMENTS.md` without deleting the original verbatim brief.
4. Leave a clean, build-oriented next action; do not rely on unrecorded conversation context.
