# Goals

## What this is

EmpireCommunity is a free gaming community that runs its own game servers and lives on Discord. **EmpireBot** is its
Discord bot: it knows who each member is, who is staff and who may enter. **EmpireCraft** is the Minecraft half: a
`.jar` that a server owner drops into `mods` or `plugins`, and that connects that server to the bot.

The two talk over **EmpireLink**, a small protocol whose [contract](contracts/empirelink.md) is the border between them.
The EmpireBot side is built by the EmpireBot team. Everything inside the `.jar` is built here.

## What we want

1. **One source, one file per Java version.** Each file runs on every loader, server and proxy of its Minecraft versions
   ([ADR-0001](adr/0001-architecture-and-stack.md)), works out where it is and runs only the code for that place.
2. **Enter without effort, and without impostors.** The server side is enough. A member who also has our mod on the computer enters with nothing to type. **Every platform accepts paid and unpaid
   accounts**, and nobody enters with the name of someone else.
3. **Discord and the game are one place.** Chat goes both ways, staff act from Discord, and leaving the community ends
   access everywhere.
4. **Value arrives once.** A benefit or an item reaches the player exactly as sent, never twice.
5. **The server never suffers.** A slow or absent bot does not freeze the game or remove who is playing.
6. **Modpacks and plugins stay free.** EmpireCraft lives beside other mods and plugins and demands nothing from them. A modpack does not
   need to include it.

## What we do not want

- A login that lets the client into the world first and hides it afterwards ([GR-20](rules.md)).
- A different `.jar` for each loader or server, or a feature that fails in silence where the platform cannot do it.
- A dependency on another login mod, a panel, or RCON.
- Server status pages, join and leave history, or any record of what players write.

## Who decides

| Subject | Who |
|---|---|
| Goals, rules, features, what ships and when | the owner |
| The contract with the bot | the owner. The maintainers write it; the developer proposes changes by pull request |
| Design of the code, libraries, build, and which version comes first in stage C | the developer |
| Review and merge | the maintainers review, the owner merges |

## What "finished" means

- **A version in the roadmap** is finished when the published `.jar` starts on it in CI, every feature the platform allows
  passes its [acceptance tests](features.md), and what it does not allow is in the [table](platforms.md).
- **A feature** is finished when its acceptance tests pass on one platform of each family that can have it.
- **The first usable release**, `1.0.0-beta.1`, has stages A and B, one version of stage C, chat relay (84), staff commands
  (82) and the link code (91). It does not need a ticked version: login and whitelist (93, 92) come next, together, and the
  box waits for them.
