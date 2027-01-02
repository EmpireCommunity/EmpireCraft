# ADR-0001: One source, one file per Java version

- **Status:** accepted by the owner, 2027-01-01. Replaces the single file for everything, accepted earlier the same day, and
  the proposal of 2026-12-05 (one file per loader).
- **Changes to this page** need the owner. How to carry it out is the developer's choice.

## Decision

1. **One source, one published file per Java version**, each compiled for its Java:

   | File | Minecraft | Proxies |
   |---|---|---|
   | `empirecraft-<version>-java17.jar` | 1.20.1 to 1.20.4 | BungeeCord |
   | `empirecraft-<version>-java21.jar` | 1.20.5 to 1.21.11 | BungeeCord, Velocity 3.5 |
   | `empirecraft-<version>-java25.jar` | 26.1 and later | BungeeCord, Velocity 4.x |
   | `empirecraft-<version>-java8.jar`, **the last work of the project** | 1.7.10, 1.12.2, 1.16.5 | |

   A server and its players use the file of their Minecraft version. A proxy uses the file of the Java it runs on.
2. **Each file serves every loader, server and proxy of its row:** mods, plugins, hybrids and proxies. It finds out the
   loader and the version, and runs only what belongs there.
3. **Three layers:** a core shared by all, without any Minecraft or loader class; code shared by a family or a range of
   versions; and a thin adapter per platform and version. They are built in that order.
4. **The core starts at Java 17** and may use its language and API. The limits of Java 8 do not shape it. How it gets to Java 8 is
   decided when that file is made.
5. **Java and Gradle.** Mod id `empirecraft`, package `org.empirecommunity.empirecraft`.
6. **EmpireLink is JSON over WebSocket**, opened by the game side ([contract](../contracts/empirelink.md)).
7. **Licence GPL-3.0-only.** Every library inside the files is compatible with it and relocated, so it cannot clash with
   the same library in another mod or plugin.
8. **Published in GitHub Releases and GitHub Packages**, all the files of a version together
   ([how](../project-structure.md#versions-and-releases)). Any other site is a later decision of the owner.
9. Bedrock Dedicated Server cannot load a `.jar`. Its add-on stays planned as a separate piece, after these. Until then
   Bedrock players come in through Geyser and Floodgate.

## Why

Each server runs at the speed its Java allows, and the code does not stay tied to the oldest one. Whoever installs still has little
to get wrong: the file depends only on the Java, never on the loader. And the old versions, the hardest ones, stop nobody else.

## How a file is put together

What is fixed is the result, not the recipe:

- Each adapter has its own package, so nothing collides and nothing has to be renamed when joining.
- One entry class per loader, that picks the adapter by version without loading the others.
- The platform reads its own descriptor and is not disturbed by those of the others.
- Starts once, also where the same file is seen as mod and as plugin.
- The final file is the one that is signed, attested, tested and published.

**Merging tools:** the developer may use one if the result contains no code under a licence that conflicts with GPL-3.0.
Checked in the source on 2027-01-01: Forgix 2.0.0 `mergeVersions` copies its own classes, under PolyForm Shield 1.0.0,
into the result whenever there is Forge or NeoForge. That file could not be published under the GPL, so it is not used.

## Risks to prove first

The first issues exist to answer these, before any feature is written. The facts behind them are in
[platforms.md](../platforms.md#facts-that-shape-the-files).

1. **Mods, plugins and proxies in one file:** each platform has to accept a file with the descriptors and classes of the others.
2. **Hybrids may start it twice**, when a copy is in `mods` and another in `plugins`.
3. **Several build tools in one Gradle build.** They need different versions of Gradle and Java.
4. **Old loaders read every class in the file**, and one made for a newer Java makes them refuse all of it. Only matters for the
   Java 8 file, at the end.

If one of them cannot be solved, the owner decides what gives way. The developer brings the evidence, not the decision.
