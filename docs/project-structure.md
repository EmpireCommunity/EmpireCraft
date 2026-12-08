# Project structure

Status: proposed, to confirm in the development-plan phase. No build files exist yet.

## Layout

```
common/          loader-independent Java: EmpireLink client, messages, login state, link codes, delivery (no Minecraft types)
fabric/          Fabric server and client mod (adapter over common)
forge/           Forge mod
neoforge/        NeoForge mod
paper/           Paper plugin (Floodgate API for Bedrock players)
bedrock-addon/   BDS add-on, TypeScript, Script API (own package.json)
testing/         fake EmpireLink server and HeadlessMC test setups
docs/            adr/, empirelink.md, platforms.md, features.md, project-structure.md
```

## Naming

- Project name: EmpireCraft. Artifacts: `empirecraft-<platform>-<version>-mc<minecraft-version>`.
- Java package root and mod id: to decide in the plan; one id across loaders.
- Branches `type/short-name`; Conventional Commits; CHANGELOG entry in the PR.

## Tests with HeadlessMC

- Unit tests (JUnit) for `common`; no game needed.
- Integration: HeadlessMC starts a headless client and server per loader, against the fake EmpireLink server, to check
  that the mod loads, connects, holds a player until login and applies a delivery once.
- The Bedrock add-on is tested with unit tests plus a BDS run.
- CI runs unit tests first; integration runs are heavier. Versions of HeadlessMC and Minecraft: to verify at the scaffold.

## Release to Modrinth

- Published only from an approved release, with the owner's OK each time; never from a branch build.
- One Modrinth project per piece or one with several files: to decide before the first release.
- Each file states loader and Minecraft versions; the CHANGELOG is the release note source.
- Publishing credentials live in the CI secret store, never in the repository.

## Claude Code plugins (project `enabledPlugins`)

Set in `.claude/settings.json`.

| Plugin | Use |
|---|---|
| `minecraft-modding` | Forge, NeoForge and Fabric modding skills: check loader APIs before assuming |
| `paper-plugin-dev` | Paper plugin development skills: check Paper APIs before assuming |
| `headlessmc` | Run and test Minecraft clients and servers headless |
| `discord-dev` | Required for every agent that loads Claude Code plugins (others read the plugin's public repository): skill `discord-game-integration` for anything that reaches Discord; rules R1 to R19 for Discord-facing code |
