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
- **Releases:** only from a tag, with the owner's OK each time. Building and publishing are separate jobs, the published
  file carries an attestation, and the CHANGELOG is the text of the release.
- File name: `empirecraft-<version>-java<17, 21, 25 or 8>.jar`.
