# ADR-0001: Architecture and stack

- **Status:** Proposed (to confirm in the development-plan phase)
- **Author:** Regente (Maestro), 2026-12-05
- **Specs:** `docs/empirelink.md`, `docs/platforms.md`, `docs/features.md`
- **Risk:** High (login, EmpireLink credentials, item delivery, publication)

## Context

EmpireCraft is the game side of EmpireBot for Minecraft. It must serve several platforms, because each community
project (a modpack, a Paper server, a Bedrock server) serves its own audience and picks its own platform and
Minecraft version. In-game login through the mod or plugin is essential for the community; Discord approval is only a
fallback. The game side always dials the bot (EmpireLink); RCON is used only for what only RCON can do.

Decided by the owner: three pieces (Java mods, Paper plugin, Bedrock add-on), GPL-3.0, publication on Modrinth,
Bedrock players linked once by a one-time code (Xbox-authenticated, no password).

## Decision (proposed)

1. **Language and build:** Java and Gradle for mods and the plugin; TypeScript for the Bedrock add-on. The Java
   version follows the target platform (Java 25 for Minecraft 26.3, checked 2026-12-07); `common` compiles for the
   lowest version that the supported platforms require. Versions of Gradle, loaders and later Minecraft targets are
   **verified with current docs** when used ([platforms](../platforms.md)).
2. **Shared core:** a loader-independent `common` module holds EmpireLink client, message model, reconnect and queue,
   login state machine, link-code logic and delivery bookkeeping. It has no Minecraft dependency, so it is
   unit-testable without a game.
3. **Per-platform modules** are thin adapters over `common`: Fabric, Forge, NeoForge, Paper.
4. **Paper plugin** uses the Floodgate API to recognise Bedrock players who join through Geyser. They link by
   one-time code, not password.
5. **Bedrock BDS add-on** uses the Script API and talks to the bot over the add-on's own network access. It is a
   separate TypeScript project and speaks the same EmpireLink messages.
6. **Client side:** a client mod is part of the Forge/NeoForge/Fabric pieces where the login design needs it
   (device key, no typing). Plugin-only servers fall back to a password or one-time code.

### Multi-loader approach: options

| Option | Pros | Cons |
|---|---|---|
| A. Architectury (shared code plus loader modules) | Mature, one common API layer for Fabric/Forge/NeoForge | Extra abstraction; tied to its release cadence; version coverage varies |
| B. Stonecutter (one source tree, many Minecraft versions, with preprocessing) | Good for many Minecraft versions from one source | Preprocessor comments make code harder to read; per-version breakage still manual |
| C. Separate modules per loader over a `common` module, no framework | Plain Gradle, easy to read, no framework lock-in; each loader uses its own docs | More duplicated adapter code; each Minecraft version is its own effort |

**Recommendation: C**, with `common` kept free of Minecraft types so the duplicated part stays small. Start with the
platform of the first community project only. Reconsider B if several Minecraft versions must be supported from the
same code. All claims about these tools are **to verify at the scaffold**.

### Supported Minecraft versions

Not fixed here. They are chosen per community project, recorded in `docs/platforms.md` when a project asks, and
limited to what the loaders and Geyser/Floodgate support at that time.

## Consequences

- One protocol implementation (`common`) to test and review; High-risk code lives there.
- Each new platform or version is an adapter, not a rewrite.
- The TypeScript add-on duplicates the protocol client; keep a shared message specification in `docs/empirelink.md`
  and test both against the same fake bot.
- GPL-3.0 applies: all dependencies must be compatible.
- Open questions, each with the point where it must be answered ([plan](../plan.md)):
  - whether a Velocity or proxy module is needed: before the Paper plugin (T-52);
  - how the client mod stores its device key per operating system: before the client mod (T-51);
  - Modrinth project layout (one project or one per piece): before the first release
    ([project structure](../project-structure.md#release-to-modrinth)).
