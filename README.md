# EmpireCraft

The Minecraft side of **EmpireBot**, the Discord bot of [EmpireCommunity](https://empirecommunity.org).
EmpireCraft connects game servers and players to the bot: in-game login, account link, whitelist, chat relay, staff
tools, player lookups, transfers between servers and delivery of benefits and items.

**Status: planning.** This repository holds documentation only. There is no code, build or release yet. The
development plan is approved: see [docs/plan.md](docs/plan.md).

## Three pieces

| Piece | What it is | Serves |
|---|---|---|
| Java mods | One mod per loader: Forge, NeoForge, Fabric. Server side, and client side where the design needs it | Modpack and modded servers (Java Edition) |
| Paper plugin | Plugin for Paper and its forks. Works with Geyser and Floodgate | Plugin servers (Java Edition), and Bedrock players who join through Geyser |
| Bedrock add-on | Behavior-pack add-on for the Bedrock Dedicated Server, written with the Script API | Bedrock dedicated servers |

## Supported platforms

Forge, NeoForge, Fabric, Paper (with Geyser and Floodgate for Bedrock players) and Bedrock Dedicated Server.
Minecraft versions are chosen per community project, because each project serves its own audience. See
[docs/platforms.md](docs/platforms.md).

## Relation to EmpireBot

EmpireBot is a private bot used only by EmpireCommunity. EmpireCraft is public. Every piece talks to the bot over
**EmpireLink**: the game side opens a connection to the bot, and each community server has its own credential. RCON is
used only for what only RCON can do. The game-side requirements of the protocol are documented here in
[docs/empirelink.md](docs/empirelink.md); the protocol itself is designed together with the bot.

Bedrock players are authenticated by Xbox. They link their account once with a one-time code and need no password.

EmpireCraft replaces BedrockBridge ("MineBot") for the community.

## Documentation

| Doc | Content |
|---|---|
| [AGENTS.md](AGENTS.md) | Rules for humans and agents working here |
| [docs/plan.md](docs/plan.md) | Plan and roadmap |
| [docs/adr/0001-architecture-and-stack.md](docs/adr/0001-architecture-and-stack.md) | Proposed architecture and stack |
| [docs/empirelink.md](docs/empirelink.md) | EmpireLink requirements, game-side view |
| [docs/platforms.md](docs/platforms.md) | Platform matrix and how a project picks one |
| [docs/features.md](docs/features.md) | Features the game side must provide |
| [docs/project-structure.md](docs/project-structure.md) | Proposed layout, tests, release, Claude Code plugins |

## Distribution

Releases will be published on Modrinth.

## License

[GPL-3.0](LICENSE). Every dependency must be GPL-3.0-compatible.

## Links

- Website: https://empirecommunity.org
- Discord: https://empirecommunity.org/discord
