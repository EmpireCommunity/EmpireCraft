# EmpireCraft

Connects a Minecraft server to **EmpireBot**, the Discord bot of [EmpireCommunity](https://empirecommunity.org). There is one
file per Java version, and each one works as a mod, a plugin and a proxy plugin, in every loader of the [roadmap](ROADMAP.md).

**Status: starting.** The plan and the documents are ready, the code begins now, and there is nothing to download yet.

## What it does

- **Login in the game**, before the world, with nothing to type for whoever also has the mod on the computer. That side is optional.
- **Chat** between the game and Discord, both ways.
- **Staff commands** from Discord: announce, kick, ban, mute, rename, save.
- **One identity:** the game name belongs to a Discord member, and leaving the community ends access.
- **Player lookup, transfer between servers, and delivery** of ranks, benefits and items.

Details and acceptance tests: [docs/features.md](docs/features.md).

## Where it runs

Forge, NeoForge, Fabric and Quilt; Spigot, Paper, Purpur, Pufferfish and Folia; Arclight, Youer and Mohist; Velocity and
BungeeCord. Paid and unpaid accounts enter everywhere, and Bedrock players enter through Geyser and Floodgate. Not every platform can do everything:
[docs/platforms.md](docs/platforms.md) says what each one can.

It only connects to servers of EmpireCommunity, which receive a credential. Without one it stays quiet and changes nothing.

## Building

You need a JDK 25 (CI uses Temurin 25.0.5.1) and an internet connection. Gradle comes with the repository.

```sh
git clone https://github.com/EmpireCommunity/EmpireCraft.git
cd EmpireCraft
./gradlew build
```

On Windows use `gradlew.bat build`. The build compiles every module and runs the tests. It leaves one file per Java
in `bundle/build/libs/`. They are not ready to install: they only log that they started.

To start real servers with them (needs Python 3.10 and `JAVA17_HOME`, `JAVA21_HOME` and `JAVA25_HOME`, and accepts the
[Minecraft EULA](https://aka.ms/MinecraftEULA) for those test servers):

```sh
python3 testing/servers.py --list
python3 testing/servers.py fabric-1.20.1
```

Dependencies are locked and checksummed. After changing one, update both records and review the difference. Keep the
old `gradle/verification-metadata.xml`: it holds checksums for the other operating systems too. When the Minecraft version
or the mappings of Fabric change, update the two versions under `trusted-artifacts` in it.

```sh
./gradlew build --write-locks --write-verification-metadata sha256
```

## For who develops

| Read | To know |
|---|---|
| [AGENTS.md](AGENTS.md) | the rules, for people and agents |
| [docs/goals.md](docs/goals.md) | what we want, who decides, what finished means |
| [ROADMAP.md](ROADMAP.md) | order of the work and what is done (in Portuguese) |
| [docs/features.md](docs/features.md) | every feature with its acceptance tests |
| [docs/rules.md](docs/rules.md) | rules that cannot be broken |
| [docs/platforms.md](docs/platforms.md) | what each platform can do |
| [docs/project-structure.md](docs/project-structure.md) | modules, tests, build and releases |
| [docs/contracts/empirelink.md](docs/contracts/empirelink.md) | how it talks to the bot |
| [docs/adr/0001](docs/adr/0001-architecture-and-stack.md) | why one file per Java version |
| [CONTRIBUTING.md](CONTRIBUTING.md) | how to send a pull request |
| [SECURITY.md](SECURITY.md) | how to report a vulnerability |

EmpireCraft is developed with the help of AI agents. People review every change before it is merged.

## License

[GPL-3.0](LICENSE).
