# Changelog

All notable changes to this project are documented here. Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Changed

- One source and one `.jar` per Java version (17, 21, 25 and, last, 8), each for every loader, server and proxy of its Minecraft
  versions, with a shared core that starts at Java 17 (ADR-0001, accepted). It replaces one file per loader with NeoForge first.
- The developer chooses which version comes first; the order is shared code, family code, then one version at a time.
- The client mod is optional, always: the server side works alone and never refuses a client without it (GR-34, GR-41).
  Staff without it enter by a code at every entry (GR-36).
- Versions follow SemVer from `1.0.0-beta.1`. Releases go to GitHub Releases and GitHub Packages. Publishing anywhere else is a
  later decision of the owner.
- `AGENTS.md` is the one source of rules; the plan became the roadmap and the features with acceptance tests.
- The Bedrock Dedicated Server add-on is a separate piece for later, since it cannot be part of a `.jar`.
- Only community servers are served: servers that members create for themselves get no credential and there is no
  reduced mode.
- License changed from MIT to GPL-3.0.

### Added

- The files start in Forge, NeoForge, Fabric, Quilt, Paper, Spigot, Folia, Arclight, Velocity and BungeeCord servers, from
  1.20.1 to 26.4.1. Known problem: Arclight with the file in `mods` and in `plugins` refuses the plugin copy with an error.
- Each file finds its platform and versions, loads only the adapter made for them, starts once and says when a version is
  not supported.
- Release workflow: a `v*` tag that matches the version, the changelog and `main` publishes the files, their SHA-256 sums, an
  attestation and a Maven package.
- One `.jar` per Java version (17, 21, 25), checked for unexpected files and for classes newer than its Java.
- Project that builds: a core without any platform class, adapters for Fabric 1.20.1, NeoForge 1.21.1, Paper 26.1 and Velocity 4, and CI.
- Roadmap with every supported platform and version (`ROADMAP.md`).
- EmpireLink and login contracts, version 1, with example messages.
- Goals, rules the game side obeys, and every feature with its acceptance tests (`docs/`).
- What each platform can do, and the facts that shape the files (`docs/platforms.md`).
- Contributing and security guides, code owners, pull request and issue templates.
- Build and supply chain requirements (`docs/project-structure.md`).
- Required Claude Code plugin `discord-dev` (project settings, marketplace, rules in `AGENTS.md`).
