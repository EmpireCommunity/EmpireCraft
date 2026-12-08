# Platforms

Status: proposed. Minecraft versions are chosen per community project and recorded here when a project asks.

## Chosen targets

| Order | Platform and version | Note |
|---|---|---|
| First | **NeoForge 26.3** (modpack): server mod first, then the client mod | Owner decision; needs Java 25 (checked 2026-12-07) |
| Next | Paper with Geyser and Floodgate | Version pinned when the work starts |

Versions are pinned and reviewed at each release.

## Matrix

| Platform | Piece | Side | Login method | Features |
|---|---|---|---|---|
| Fabric | Java mod | Server, plus optional client mod | Client mod: device key (no typing). Without it: password or one-time code | All Java features: login, link, whitelist, chat relay, staff commands, lookups, transfer, delivery |
| Forge | Java mod | Server, plus client mod | Same as Fabric | Same as Fabric |
| NeoForge | Java mod | Server, plus client mod | Same as Fabric | Same as Fabric |
| Paper | Paper plugin | Server | Plugin-only: game password (private dialog before the world) or one-time code; Mojang-verified players can enter without typing (hybrid) | All Java features that need no client code |
| Paper + Geyser + Floodgate | Paper plugin | Server | Bedrock players: Xbox-authenticated, linked once by a one-time code, no password | Same as Paper; Bedrock players recognised through Floodgate |
| Bedrock Dedicated Server | BDS add-on (Script API) | Server | Xbox-authenticated, linked once by a one-time code, no password | Features the Script API allows: login check, link, whitelist, chat relay, staff commands, basic lookups, delivery. Some lookups may be limited (to verify) |

## Notes

- Player identity: Java players by UUID; Bedrock via Floodgate carry their Xbox identity inside the UUID.
- A mod season can require the client mod in the modpack so every player logs in by device key. A plugin season relies
  on the server plugin only. There is always one plugin or one mod.
- EmpireCraft pieces work with the bot only on community servers, including those whose management was handed to
  members. Servers that members create for themselves are not served: no credential and no reduced mode.
- Servers without any EmpireCraft piece fall back to Discord approval (a bot-side feature, not part of this repo).

## How a community project picks its platform

1. What does the audience play? Modpack on a loader, plugin server, or Bedrock.
2. Pick the matching piece from the matrix and the loader (Fabric, Forge or NeoForge) the modpack uses.
3. Need Bedrock players on a Java server: use Paper with Geyser and Floodgate.
4. Pick the Minecraft version; check that the loader, Geyser and Floodgate support it (verify with current docs).
5. Record the choice in this file and give the community server its own EmpireLink credential.
