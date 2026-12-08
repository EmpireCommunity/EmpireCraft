# Plan and roadmap

Status: **approved** on 2026-12-07 by the owner. Feature ids are the EmpireBot ids listed in
[features.md](features.md). Phase and task numbers follow the EmpireBot roadmap, so only the game-side parts appear
here.

## Decisions for this repository

- **First platform: NeoForge on Minecraft Java 26.3** (Java 25), for a modpack season: server mod first, client mod
  with device-key login next. Paper with Geyser and Floodgate follows. Versions are pinned and reviewed at every
  Minecraft or loader release; recording the selected versions in [platforms.md](platforms.md) is part of T-20.
- **Multi-loader approach: option C** of [ADR-0001](adr/0001-architecture-and-stack.md): a `common` module without
  Minecraft types plus a thin adapter per loader. Fabric, Forge and the Bedrock add-on are built when a community
  project needs them.
- **The EmpireLink wire specification will be public here**: T-42 creates `docs/contracts/empirelink.md` with the
  messages, JSON schemas and test vectors. Every piece and the bot test against the same vectors. Server-side authorization, limits and
  deployment addresses are not part of the public specification.
- **Gates.** Every High-risk area (see [AGENTS.md](../AGENTS.md)) gets a short contract and a threat model **before its
  code**; threat models stay out of public text. High-risk work gets architecture, tests and security reviews on the
  final commit, plus a code review.
- **Releases** go to Modrinth only from an approved release, with the owner's OK each time.

## Phases

| Phase | Goal | Features | Depends on | Done when |
|---|---|---|---|---|
| **F3 games** | Server mod for NeoForge: EmpireLink connection, account link by one-time code, whitelist synced with Discord, chat relay, staff commands, player lookups | 82, 84, 85, 87, 91, 92 | EmpireLink contract and its threat model | A community NeoForge server is linked and passes integration runs against the fake bot; the server stays in online mode until F4 |
| **F4 login** | Client mod with device-key login and login hold; Paper plugin with the password dialog, hybrid online check and Bedrock players through Floodgate; look inside the game; transfer between servers | 83, 86, 93 | F3; login contract and its threat model | Every login path tested on NeoForge and Paper; look inside the game (83) and transfer between servers (86) tested end to end |
| **F6 supporters** | Apply the in-game rank and benefit changes the bot pushes; deliver benefits at most once with acknowledgement | 94, 95 | F3; delivery rules in the EmpireLink contract | Delivery tested across reconnects and restarts |
| **F7 economy** | Deliver item kits from the coin exchange | 50 | F6 | Delivery idempotent and acknowledged |

## Tasks

| Ref | Task | Risk | Deliverable |
|---|---|---|---|
| T-20 | Align `empirelink.md` and `platforms.md` with the current rules (servers that members create with their own quota are not served, so there is no reduced mode for them) | Low | Doc PR |
| T-42 | EmpireLink contract: wire spec, JSON schemas, test vectors, version negotiation, delivery rules | High | `docs/contracts/empirelink.md` |
| T-46 | Scaffold (after the EmpireLink threat model): Gradle, `common`, NeoForge 26.3 server mod, fake EmpireLink bot built from the vectors, loader integration runs (mc-runtime-test or HeadlessMC), CI with pinned actions and dependency licenses recorded | High | Repository that builds and tests |
| T-47 | NeoForge server features: EmpireLink client, link code, whitelist, chat relay, staff commands, lookups | High | Server mod |
| T-51 | NeoForge client mod: device key and login hold; NeoForge server side of look inside the game (83) and transfer (86) | High | Client mod, server mod |
| T-52 | Paper plugin: password dialog, hybrid online check, Bedrock players through Floodgate; look inside the game (83) and transfer (86) | High | Paper plugin |
| T-60 | Benefit delivery and rank changes | High | Delivery in the server pieces |
| T-65 | Item kit delivery for the coin exchange | High | Delivery in the server pieces |

## Build hardening (prerequisite of T-46)

In place with the first build files, before anything is released:

| Area | Requirement |
|---|---|
| Gradle | wrapper validated in CI; dependency verification (checksums, signatures where available) and dependency locking; no dynamic or `SNAPSHOT` versions; Gradle plugins pinned |
| Repositories | each dependency group resolved from one declared repository (`exclusiveContent`); no `mavenLocal` |
| Toolchain and CI | JDK pinned by version and distribution; actions pinned by commit SHA; Gradle cache read-only outside `main` and off in the release job |
| Test tools | headless game runs in a job without secrets, tool versions pinned |
| Release | only from a tag; build and publish are separate jobs; reproducible build and attestation of the jars; the publishing token has the minimum scope and lives in a protected environment, used only with the maintainer's OK; any signing key stays outside the common CI; two-factor on the publishing account |

## Order

T-20 and T-42 first; then the owner accepts ADR-0001 (AGENTS.md allows no build files, code or CI before that) and
the ADR is updated to accepted; then T-46 and T-47 (F3). F4 follows F3 (T-51, then T-52). The F6 and F7 deliveries come when the
bot side is ready.

## Backlog (on demand)

Fabric and Forge pieces; Bedrock dedicated server add-on, once the Script API network module is stable (today it is
beta only); a proxy module if transfers need one.
