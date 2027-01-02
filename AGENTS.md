# AGENTS.md

The one source of rules for people and agents working here. Other files explain; this one and
[docs/rules.md](docs/rules.md) bind.

## Read first

| To | Read |
|---|---|
| Understand what we want | [docs/goals.md](docs/goals.md) |
| Know what to do next | [ROADMAP.md](ROADMAP.md) (in Portuguese) and the open issues |
| Build a feature | its section in [docs/features.md](docs/features.md), then [docs/rules.md](docs/rules.md) |
| Support a platform or version | [docs/platforms.md](docs/platforms.md) |
| Talk to the bot | [docs/contracts/empirelink.md](docs/contracts/empirelink.md) and [login.md](docs/contracts/login.md) |
| Touch the build | [docs/adr/0001](docs/adr/0001-architecture-and-stack.md) and [docs/project-structure.md](docs/project-structure.md) |

## How we work

- The documents say **what** and **why**. How is the developer's choice, within the rules. If a document and a rule
  disagree, the rule wins; if something is missing or looks wrong, open an issue instead of guessing.
- Order: what all platforms share, then what a family or a range of versions shares, then one version at a time.
- One subject per pull request, from a fork, as in [CONTRIBUTING.md](CONTRIBUTING.md). We review; only the owner merges.
- Check the current documentation or source of a loader, server or library before using an API from memory, and say in the
  pull request what was checked. Loaders change between versions.
- A feature a platform cannot do goes in the [table](docs/platforms.md) and is reported as absent. Never half done.

## Never

- Write a credential, password, code, key or token in code, tests, documents, issues or logs. Files shipped with the
  `.jar` carry placeholders.
- Put a real address, port, host name, internal path, staff name or detail of a threat model in this repository. It is public.
- Copy text or code from the private EmpireBot repository to here. If something is missing, ask for it in an issue.
- Let a client into the world before login where login is on ([GR-20](docs/rules.md)).
- Wait for the network on the game's main thread ([GR-82](docs/rules.md)).
- Put code in the `.jar` whose licence conflicts with GPL-3.0.
- Publish, tag, or change repository settings. Each of those needs the owner. The version and the dated changelog sections
  change only in a [release pull request](docs/project-structure.md#versions-and-releases) by the maintainers.

If a secret was exposed, stop and tell the owner first: it has to be changed.

## Risk

The riskiest file touched sets the level of the whole change.

| Level | What | What the pull request needs |
|---|---|---|
| **High** | login, device keys, link code, credential and connection, staff commands, delivery, build, dependencies and release | the rules and acceptance tests it meets, tests of the ways it can go wrong, one review each of design and security |
| **Medium** | other behaviour and bug fixes | a regression test per bug, one review |
| **Low** | documents, texts, comments | CI green |

If in doubt, treat it as High and say so.

## Commits

- Branches `type/short-name`; Conventional Commits (`feat fix docs style refactor perf test build ci chore revert`).
- Never push to `main`, never force-push, never rewrite shared history. Merge commits only.
- Run `gitleaks git --pre-commit --staged --redact` before each commit. CHANGELOG line in the same pull request.
- Agent workspace folders (`.maestri/`) and `worktrees/` are never committed.

## Words

Say "contribution" and "supporter role", never donation or donor. Documents and code in English, the roadmap in Portuguese,
texts for players in both.

## Claude Code plugins

`.claude/settings.json` turns them on. Trust this folder when Claude Code asks, or they are not installed.

| Plugin | Use it for |
|---|---|
| `minecraft-modding` | mods: Fabric, Forge and NeoForge |
| `paper-plugin-dev` | plugins: Paper and its forks |
| `headlessmc` | starting servers and clients in tests, without a screen |
| `discord-dev` | whatever reaches Discord: its skill `discord-game-integration` |

- The first three come from `anthropic-plugin-directory`, the directory of Anthropic that Claude Code already knows. `discord-dev` comes from
  our public repository, `EmpireCommunity/discord-development-plugin-cc`, and is required for every agent that loads Claude Code
  plugins. Other agents read the same material there.
- The versions of loaders, mappings and APIs in a skill can be old. Check the current documentation before using them.
- Agents never ask for, read or write a Discord token.
