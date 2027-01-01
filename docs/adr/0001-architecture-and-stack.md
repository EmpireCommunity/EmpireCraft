# ADR-0001: One universal jar

- **Status:** accepted by the owner, 2027-01-01. Replaces the proposal of 2026-12-05 (one file per loader).
- **Changes to this page** need the owner. How to carry it out is the developer's choice.

## Decision

1. **One published `.jar`** runs on every platform and version in the [roadmap](../../ROADMAP.md): mod loaders, plugin
   servers, hybrids and proxies. It holds everyone's code and the code they share, finds out the loader and version, and
   runs only what belongs there.
2. **Three layers:** a core shared by all, without any Minecraft or loader class; code shared by a family or a range of
   versions; and a thin adapter per platform and version. They are built in that order.
3. **The core is Java 8 bytecode and uses only the Java 8 API**, because Minecraft 1.7.10 and 1.12.2 run on Java 8. So
   no `java.net.http` and no Ed25519 from the JDK. Each adapter uses the Java of its version.
4. **Java and Gradle.** Mod id `empirecraft`, package `org.empirecommunity.empirecraft`.
5. **EmpireLink is JSON over WebSocket**, opened by the game side ([contract](../contracts/empirelink.md)).
6. **Licence GPL-3.0-only.** Every library inside the `.jar` is compatible with it and relocated, so it cannot clash with
   the same library in another mod or plugin.
7. **Published in GitHub Releases.** Any other site is a later decision of the owner.
8. Bedrock Dedicated Server cannot load a `.jar`. Its add-on stays planned as a separate piece, after this one. Until then
   Bedrock players come in through Geyser and Floodgate.

## Why

One file removes the most common mistake of whoever installs it: picking the wrong one. It also means one release, one
changelog and one thing to test. The price is a build that is harder to put together, and that price is paid once.

## How the file is put together

What is fixed is the result, not the recipe:

- Each adapter has its own package, so nothing collides and nothing has to be renamed when joining.
- One entry class per loader, in Java 8 bytecode, that picks the adapter by version without loading the others.
- The platform reads its own descriptor and is not disturbed by those of the others.
- Starts once, also where the same file is seen as mod and as plugin.
- The final file is the one that is signed, attested, tested and published.

**Merging tools:** the developer may use one if the result contains no code under a licence that conflicts with GPL-3.0.
Checked in the source on 2027-01-01: Forgix 2.0.0 `mergeVersions` copies its own classes, under PolyForm Shield 1.0.0,
into the result whenever there is Forge or NeoForge. That file could not be published under the GPL, so it is not used.

## Risks to prove first

The first issues exist to answer these, before any feature is written. The facts behind them are in
[platforms.md](../platforms.md#facts-that-shape-the-file).

1. **Old loaders read every class in the file.** One made for a newer Java can make them refuse the whole `.jar`.
2. **Paper 1.20.5 to 1.21.11 rewrites plugins** and breaks on classes of Java 25, unless the file says it does not need it.
3. **Hybrids may start it twice**, when a copy is in `mods` and another in `plugins`.
4. **Several build tools in one Gradle build.** They need different versions of Gradle and Java.

If one of them cannot be solved, the owner decides what gives way: a version leaves the list, or an old range gets its own
file. The developer brings the evidence, not the decision.
