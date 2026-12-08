# EmpireLink: game-side requirements

Status: requirements, written from the game side. The protocol is **designed in the development-plan phase together
with EmpireBot**. This page says what the game side needs, not how bytes look. No addresses or ports belong here.

## Connection model

- The **game side dials the bot**. The game server never exposes a port for the bot.
- Each community server has **its own credential**, tied to that server. The bot cannot trust the network source, so
  the credential is the identity. The credential is read from a local config file or environment value that ships as a
  placeholder; it is never in the repository.
- Only community servers get a credential: the official ones and community servers whose management was handed to
  members, and both are served in full. Servers that members create for themselves, with their own resource quota, are
  **not served**: they get no credential and there is no reduced mode.
- The bot decides what each credential may do. The game side never declares its own permissions.
- The connection is long-lived and bidirectional.
- The Bedrock add-on and the Java side use the same message set.

## Reconnection and offline behavior

| Topic | Requirement |
|---|---|
| Reconnect | Automatic, exponential backoff with jitter, capped. Never a tight loop; respect rate-limit replies from the bot |
| Outgoing queue while offline | Bounded, in memory only, oldest dropped first for low-value events; discarded after sending |
| Players already online | Keep playing |
| New logins while the bot is unreachable | Wait with a clear message, with a limited exception: players with a registered device key may enter from a short-lived list the bot pushed earlier. Staff never use the local list |
| Local list | Memory only, never written to disk, versioned so an older list is refused, expires after a limit set by the bot's policy |
| Credential rejected | Stop retrying quickly, log a clear non-secret error for the server owner |

## Message types needed

| Area | Direction | Purpose |
|---|---|---|
| Handshake | both | Authenticate with the server credential, protocol version, server id, capabilities |
| Login check | game to bot, answer back | Ask whether a joining player may enter; hold the player until answered; uniform refusal reasons |
| Login challenge | both | Device-key challenge and response for client-mod players; password or code check for plugin-only servers |
| Link code | both | Issue a one-time code to a joining unlinked player; bot confirms when the player enters it in Discord; Bedrock players use the same flow |
| Whitelist sync | bot to game | Full list and changes; member leaves Discord, player leaves whitelist |
| Chat relay | both | Game chat to Discord and back; join, leave, death, server start and stop events; sender identity shown |
| Staff commands | bot to game | Announce, kick, ban (also offline players), mute, rename, save, run command; result returned |
| Player lookups | bot to game, answer back | Inventory and ender chest, location, stats (level, health, mode, device), live map data |
| Transfer | bot to game | Send a player to another community server |
| Benefit and item delivery | bot to game, ack back | See below |
| Permission sync | bot to game | Role-based in-game permissions and ranks from the bot |
| Heartbeat and status | both | Liveness; version and mod/plugin info |

## Delivery of benefits and items

Delivery is High risk (a player receives value).

- Every delivery has a **unique id**. The game side applies it **at most once**, even after reconnects or restarts,
  by remembering applied ids.
- The game side sends an **acknowledgement** (applied, or failed with a reason). The bot retries until acknowledged.
- If the player is offline, the delivery stays pending on the bot and is offered when the player joins.
- Anything given in-game is logged by id, never with secrets.
- Delivery only happens on servers whose credential allows it.

## Cross-cutting requirements

- Message size limits and rate limits on both sides, applied before heavy work.
- Authorization by message type is decided by the bot from the credential, never from what the client claims.
- No credential, password, link code or personal data in logs.
- Protocol version negotiation, so an older mod keeps working with a newer bot for a defined period.
- All messages are testable with a fake bot, without a real server.
