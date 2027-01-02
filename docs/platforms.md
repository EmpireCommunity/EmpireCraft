# Platforms

What each platform can do, and the facts that shape the files. The list of versions is in the
[roadmap](../ROADMAP.md). Facts were read in the source or the official documents of each platform on 2027-01-01; check them
again when you get to a version, because loaders change.

## What each one can do

**Yes**: the platform offers it. **Part**: with the limit explained below. **No**: it is reported to the bot as absent.

| Feature | Mods, 1.20.2 and later | Mods, 1.20.1 and older | Paper 1.21.7 and later, and its forks | Spigot, and older Paper | Velocity | BungeeCord |
|---|---|---|---|---|---|---|
| 85 channel | Yes | Yes | Yes | Yes | Yes | Yes |
| 84 chat relay | Yes | Yes | Yes | Yes | Part (1) | Part (1) |
| 82 staff commands | Yes | Yes | Yes | Yes | Part (2) | Part (2) |
| 91 link code | Yes | Yes | Yes | Yes | Yes | Yes |
| 92 whitelist | Yes | Yes | Yes | Yes | Yes | Yes |
| 93 paid and unpaid accounts | Yes | Yes | Yes | Yes | Yes | Yes |
| 93 device key, client mod | Yes | Part (3) | Yes | No (4) | Yes | Part (5) |
| 93 password in a dialog | Part (6) | No | Yes | No | No | No |
| 93 code typed in Discord | Yes | Yes | Yes | Yes | Yes | Yes |
| 93 paid account with nothing to type and no client mod | No | No | No | No | Yes | No (7) |
| 93 Bedrock through Floodgate | Part (8) | No | Yes | Yes | Yes | Yes |
| 87 lookup, 83 look inside | Yes | Yes | Yes | Yes | Part (9) | Part (9) |
| 86 transfer | Part (10) | No (10) | Yes | Part (10) | Yes | Yes |
| 94 ranks, 95 and 50 delivery | Yes | Yes | Yes | Yes | Part (9) | Part (9) |

1. The proxy sees chat, joins and leaves, but not deaths. Modern clients sign their chat, which limits what a proxy may change.
2. Announce, kick and ban. The rest belongs to the server behind it.
3. There is no configuration phase before 1.20.2. Forge 1.16.5 and 1.20.1, and Fabric, can hold the player in the login phase.
   Forge 1.7.10 and 1.12.2 have no official way, only a deeper one in the network code, to be proved.
4. Nothing custom can be exchanged with the client before the world. Put a proxy in front, or use the code.
5. For clients of 1.13 and later. Older ones cannot exchange anything custom at login.
6. The game has dialogs from 1.21.6. Opening one before the world depends on the loader and is to be proved.
7. It could, with a setting per connection, but the rule is Velocity only (GR-35).
8. Floodgate exists for Fabric and NeoForge in the newest versions. There is none for Forge: there, and in older versions, Bedrock players
   come in through a proxy.
9. The proxy knows the connection, not the world. The `.jar` in the server behind it answers.
10. The transfer of the game exists from 1.20.5. In older versions, only behind a proxy.

## With and without the client side

The server side is enough on every platform (GR-34). **Today only the login changes:**

| | With the client mod | Without it |
|---|---|---|
| Player entering | nothing to type, after the first code | game password in the dialog where there is one; otherwise a code typed in Discord at each login |
| Bot away | a registered device still enters, within the limits of GR-51 to GR-53 | waits for the bot |
| Staff entering | registered device, and a code typed in Discord every 12 hours | a code typed in Discord at every entry; never a password (GR-36) |
| Chat, commands, whitelist, lookup, transfer, ranks and delivery | the same | the same |

Bedrock players, and paid accounts behind Velocity, have their own way in and do not need the client mod. Where the platform cannot talk to
the client mod (notes 4 and 5), everyone enters as in the last column.

## Proxies, Folia and hybrids

**With a proxy in front**, login is done at the proxy and the server behind accepts only who comes from it. The `.jar` of its Java
goes in each, each with its own credential. The bot switches each feature on in only one of the two, so nothing arrives twice:
login at the proxy; chat, deaths, lookups and delivery in the server. Velocity's secure forwarding needs help from another mod on Forge, NeoForge and Fabric; Forge 1.20.1 also needs
a plugin on the proxy.

**Folia** has no single main thread: work belongs to a region or to a player. **Hybrids** do what their mod side and their
plugin side do. In `mods` the file is read only as a mod, and in `plugins` only as a plugin; with a copy in each, both start, and
the second has to notice the first.

## Java

| Minecraft | Java |
|---|---|
| 1.7.10, 1.12.2, 1.16.5 | 8 |
| 1.20.1 to 1.20.4 | 17 |
| 1.20.5 to 1.21.11 | 21 |
| 26.1 and later | 25 |

Velocity 3.5 needs Java 21, and 4.x needs 25. BungeeCord needs 17. The names of the game's own classes also change: from 26.1 the game is published
without obfuscation, and before that each loader has its own names at run time. That is why each adapter is compiled for its
version. There is one published file per line of this table, and the Java 8 one is made last
([ADR-0001](adr/0001-architecture-and-stack.md)).

## Facts that shape the files

- **Only for the Java 8 file:** Forge 1.7.10 and 1.12.2 read every `.class` of the file and ignore the whole `.jar` if one cannot be read. They do not
  skip any folder, `META-INF/versions` and `module-info.class` included, and they cannot read classes newer than Java 8. So newer classes cannot be in the open: an inner `.jar`, for
  example, is not read by them. Forge 1.16.5, 1.20.1 and NeoForge only skip the class they cannot read.
- **Only for the Java 8 file:** 1.7.10 also ignores a file whose manifest has `TweakClass` or `FMLCorePlugin`.
- **Forge keeps only one `@Mod` class per id, and NeoForge starts all of them.** One entry class for each of the two annotations,
  which chooses the adapter.
- **Descriptors live together.** Forge, and NeoForge up to 1.20.4, read `META-INF/mods.toml`; NeoForge from 1.20.5 reads
  `META-INF/neoforge.mods.toml`. Neither complains about the other's when its own is there. `loaderVersion` must be open
  (`[1,)`): Forge 26.3 refuses `[2,)`.
- **Paper 1.20.5 to 1.21.11 rewrites plugins**, which removes signatures and breaks on classes of Java 25. The manifest line
  `paperweight-mappings-namespace: mojang` turns that off. When there is a `paper-plugin.yml`, Paper uses it and ignores
  `plugin.yml`.
- **`api-version` in `plugin.yml`** is the oldest version of the file, and the later ones accept it. 1.16.5 refuses one newer than itself. `paper-plugin.yml` has its own.
- **Folia** only loads a plugin with `folia-supported: true`.
- **Velocity** only looks for `velocity-plugin.json`, in the root of the file. **BungeeCord** prefers `bungee.yml` to `plugin.yml`.
- **Arclight 1.20.1 with a copy in `mods` and another in `plugins`:** the plugin loader finds the classes of the mod and
  refuses the plugin copy with an error. The mod copy runs ([issue #9](https://github.com/EmpireCommunity/EmpireCraft/issues/9)).
- **Knowing a hybrid:** Mohist calls itself Cauldron on 1.7.10, so look for a class of each one and not for the name.
- **Inner `.jar` files:** Forge from 1.18.2, NeoForge, Fabric and Quilt load them, each in its own way. Forge 1.16.5 and older, plugin
  servers and proxies do not, so there the file has to open them by itself.
- **Signing** is the last step. Any later change breaks it.
- **Build tools:** the plugins of Forge, NeoForge, Fabric and Paper cannot share a Gradle module, and the current ones together ask
  for Gradle 9.9 or later running on Java 25.
- **The dialog of the game** has no field that hides what is typed.
