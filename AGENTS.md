# AGENTS.md

Rules for any human or agent working in this repository. Status: planning, no application code. The architecture
proposal is `docs/adr/0001-architecture-and-stack.md`; the game-side protocol requirements are `docs/empirelink.md`.
The bot side lives in the private EmpireBot repository.

## Git and worktrees

- The repository root stays on `main`. **Never write there**: no edits, no commits, no checkouts.
- Work in a worktree created from the root, one per branch:
  `git worktree add worktrees/<type>-<name> -b <type>/<name> <base>`.
  The `worktrees/` folder is ignored by git.
- Branch names are `type/short-name`. Commits follow Conventional Commits
  (`feat fix docs style refactor perf test build ci chore revert`, optional scope). Merge commits.
- Never push to `main`, never force-push, never rewrite shared history. Pushing a branch, opening PRs and merging
  need the owner's OK. Releases, publishing to Modrinth, GitHub settings and anything touching credentials need the
  owner's explicit OK each time.
- Run `gitleaks git --pre-commit --staged --redact` before every commit.
- **`.maestri/` is never committed.** It holds agent workspace data and is in `.gitignore`.

## Public repository

This repository is public. Never put in code, docs, tests, issues or PRs: IP addresses, ports, hostnames, internal
paths, panel details, names of community staff, threat-model details or any credential. Write requirements and rules,
not the infrastructure behind them.

## Secrets

- **Never a real EmpireLink credential** (or any token, key or password) in code, configs, tests, fixtures, docs,
  comments, issues or PRs. Config files shipped with mods, plugins and add-ons carry **placeholders** only; the
  server owner fills in the real value locally.
- Never log a credential, a link code or a password. Do not print them in errors.
- Use `.env.example` for any development variable. Real values never enter the repository.
- An exposed secret blocks everything: rotate it first.

## Risk map (task level follows the riskiest file touched)

| Level | Paths and changes |
|---|---|
| **High** | In-game login and authentication (device keys, passwords, challenge-response, holding a player before login). Account link codes and the Bedrock one-time code flow. EmpireLink credential handling, connection and message authentication. Commands executed on a request from the bot (staff commands, console, whitelist). Item and benefit delivery (idempotency, acknowledgement, anything a player receives). Build, signing and publication to Modrinth. CI, build scripts, dependency manifests and lockfiles (supply chain). |
| **Medium** | Bug fixes and behavior changes outside the High surfaces: chat relay formatting, read-only lookups, transfer between servers, per-platform compatibility fixes. |
| **Low** | Docs without protocol or security claims, copy, assets, version bumps. |

High risk needs a short contract, a threat model on the sensitive surface (kept out of the public text), tests on the
risky paths, and one review each (architecture, tests, security) on the final commit. When in doubt, treat the change
as High and tell the owner.

## Stack rules (proposed in ADR-0001; not accepted yet)

- Java and Gradle for the mods and the Paper plugin (Java 25 for the first target, Minecraft 26.3); TypeScript for the
  Bedrock add-on (Script API).
- Exact Minecraft, loader, Java and tool versions are **to verify with current docs** before use, never guessed.
- Until the ADR is accepted and the scaffold task starts: no build files, no code, no CI.
- Commit the Gradle wrapper and lockfiles; check license and maintenance before adding a dependency.
- **Every dependency must be GPL-3.0-compatible.** Record the license of each new dependency in the PR.

## Check the docs before assuming APIs

Minecraft, loaders and Paper change often. Before using an API from memory, check current documentation. Use the
Claude Code project plugins: the `minecraft-modding` skills for Forge, NeoForge and Fabric, and the
`paper-plugin-dev` skills for Paper. For Geyser, Floodgate and the Bedrock Script API use their official docs
(Context7 or the vendors' sites). Say in the PR what was checked.

## Claude Code plugins

Project plugins are listed in `.claude/settings.json` (`enabledPlugins`; the marketplace is in
`extraKnownMarketplaces`): `minecraft-modding`, `paper-plugin-dev` and `headlessmc` as above, and
**`discord-dev@discord-development-plugin-cc`, required for every agent that loads Claude Code plugins**; other
agents read the same skills and rules in the plugin's public repository (`EmpireCommunity/discord-development-plugin-cc`). Use its skill
`discord-game-integration` whenever a piece touches Discord (chat relay, link codes, notices, EmpireLink messages
that end up on Discord). Its rules R1 to R19 (skill `discord-app-architecture`) apply to anything Discord-facing; a
recorded owner decision wins on a conflict. Agents never ask for, read, print or write a Discord token. Report plugin
errors or gaps to the maintainers instead of working around them.

## Testing

Tests protect behavior. Cover: login and link flows, EmpireLink authentication and reconnection, idempotent delivery,
command authorization, and real bug regressions (one test per bug). Pure rules get unit tests.

- Mods and plugin: unit tests for pure logic; headless runs of a real client and server with **HeadlessMC** for
  loader integration (the `headlessmc` plugin helps). A fake EmpireLink server stands in for the bot in tests.
- Bedrock add-on: unit tests for pure TypeScript logic; a BDS run for integration.
- No tests that depend on the real clock or `sleep`, no snapshot tests of structure.

## CI and supply chain (when CI exists)

- Actions pinned by full commit SHA; workflow permissions `contents: read`.
- Dependency updates by a bot with a cooldown, no auto-merge. Frozen lockfile in CI.
- Releases to Modrinth only from an approved release, never from a branch build, with the owner's OK.
