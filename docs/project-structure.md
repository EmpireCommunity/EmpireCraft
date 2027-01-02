# Project structure

The modules below follow the three layers of [ADR-0001](adr/0001-architecture-and-stack.md). Names and divisions inside
them are the developer's choice; the borders between them are not.

| Folder | Holds | May depend on |
|---|---|---|
| `core/` | settings, texts, queue, EmpireLink client, rules of login, link, delivery and commands | Java 17 and its own relocated libraries |
| `families/` | code for mods, plugins, proxies, hybrids, the client mod, or a range of versions | `core` and an API common to the family |
| `adapters/` | one module per platform and version | its platform, `families`, `core` |
| `bundle/` | joins everything in the published files, one per Java version | all |
| `testing/` | fake bot, and the runs that start real servers and clients | the published `.jar` |
| `docs/` | goals, rules, features, platforms, contracts, decisions | |

- `core` never sees a Minecraft, loader or server class. A check in the build makes it fail if it does.
- Code moves up a layer when a second platform needs it, not before.
- The fake bot answers with the [examples of the contract](contracts/empirelink.md). It is the only bot needed to work here.

## Tests

- `core`: unit tests, no game.
- Platforms: CI starts a real server with the published `.jar`, and a client where the feature needs one, against the fake
  bot. HeadlessMC starts servers and clients of most platforms without a screen.
- The tests that matter are the [acceptance tests](features.md), a regression test per bug, and the rules of login,
  delivery and commands. No tests that depend on the real clock or that only repeat the code.

## Build and supply chain

Needed from the first build file, before anything is published:

- Gradle wrapper checked in CI; dependencies locked and with checksums; no dynamic or `SNAPSHOT` versions.
- Each dependency group comes from one declared repository. No `mavenLocal`.
- Actions pinned by full commit SHA, with `contents: read`. Runs that start a game have no secrets.
- The same commit gives the same files, byte by byte.
- One exception to "no `SNAPSHOT`", decided by the owner in issue #19: `io.papermc.paper:paper-api` of 1.x and
  `com.velocitypowered:velocity-brigadier`, which are published no other way. Always one exact timestamped build, with its
  SHA-256, from `repo.papermc.io` only, to compile and never inside a published file.
- File name: `empirecraft-<version>-java<17, 21, 25 or 8>.jar`.

- `testing/servers.py` starts each server of box A4 with the built files, from downloads pinned by SHA-256
  (`testing/downloads.json`). Running it accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for the test servers.
  BungeeCord and BuildTools publish only their latest build, so their pins need updating when a new one comes out; their
  CI jobs are apart and must not be required. BuildTools itself is pinned, not the sources that it fetches.
  A release tag does not start servers again.

## Versions and releases

- [SemVer 2](https://semver.org/): `1.0.0-beta.1`, `1.0.0-beta.2` and so on, then `1.0.0`. One version for all the files of a
  release. It lives in `gradle.properties`, and the build writes it in the file names and in the descriptor of every platform.
- `1.0.0-beta.1` is the first file useful on a real server: Fabric 1.20.1, server side. A file that only starts is not a release.
- **Changelog:** each pull request adds its lines under Unreleased. A release pull request, made by the maintainers, moves them
  to `## [<version>] - <date>` and sets the version.
- **Before the tag:** on that commit of `main`, the `client` job and the `servers` jobs with `rolling: false` must be
  green. The release workflow does not run them again and does not check them.
- **Tag:** the maintainers tag the merge commit of that pull request `v<version>`, with the owner's OK each time.
  The release workflow refuses a tag that differs from `gradle.properties`, has no changelog section or is not on `main`.
- **What it publishes:** a GitHub Release with the files, their SHA-256 sums and the changelog section as its text, marked as
  pre-release for a beta; and the same files as a Maven package in GitHub Packages. Nowhere else for now. Servers use the
  release page: GitHub asks for a login to download a package, even a public one.
- Building and publishing are separate jobs, and the published files carry an attestation.
- A published version is final. Its tag is never moved, deleted or reused: a mistake is fixed in the next version.
- If the run stops halfway, only "Re-run failed jobs" within 7 days. If that does not solve it, release the next version.
