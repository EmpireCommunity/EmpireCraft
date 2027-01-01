# Rules the game side obeys

These rules come from decisions of EmpireCommunity. Contracts, features and tests cite them by id (`GR-1`). If code,
another document or an issue disagrees with a rule here, the rule wins until the owner changes it.

Words used here: **bot** is EmpireBot; **game side** is EmpireCraft (mod, plugin or proxy plugin); **player** is whoever
connects to a game server; **member** is someone in the community's Discord; **staff** is a member the bot marks as staff.

State: **decided** by the owner; **decided, default**, where the bot can send another value, so a change is a setting and
not a new release; or **proposed**: build it like this, the owner still has to
confirm it.

## Who decides

| Id | Rule | State |
|---|---|---|
| GR-1 | The bot decides everything about identity, access, permissions and delivery. The game side asks, applies the answer and reports. It never declares its own permissions or server type | decided |
| GR-2 | The game side opens the connection to the bot. It never listens on a port for the bot | decided |
| GR-3 | Each community server has its own credential, which ships as a placeholder. It never appears in the repository, a log, an error, a crash report or a command's output | decided |
| GR-4 | Only servers of the community get a credential. There is no reduced mode without one: the game side logs one clear line, stays disconnected and changes nothing. But it remembers on disk that login was switched on: from then on, without the bot and without a valid list, nobody enters, also after a restart. Whoever has the server's files can switch it off by hand in the settings | decided |
| GR-5 | RCON is not used for anything EmpireLink can do | decided |
| GR-6 | The game side does no hardening of other mods or plugins, and never depends on a third-party login mod or plugin | decided |

## Identity

| Id | Rule | State |
|---|---|---|
| GR-10 | The Discord account is the player's identity. A game name belongs to one member, and all Minecraft servers share the same names | decided |
| GR-11 | One session per name at a time, across every community server. The bot says which session stays; the game side ends the other with a clear message | decided |
| GR-12 | A name is linked with proof: a one-time code shown in the game and typed in Discord, or the reverse. Nobody links a name by only typing it | decided |
| GR-13 | The bot gives the unique id (UUID) the player uses on the server. The game side never derives it from the typed name when login is on. A name that changes hands comes with another UUID, so the new holder inherits no inventory, position or permission | decided, default |
| GR-14 | When the bot reports that a name was released, the game side ends its session and clears what the server keeps by name and not by UUID: whitelist, operator list, permissions and pending actions. World and player files are kept, never deleted | decided, default |
| GR-15 | Bedrock players are authenticated by Xbox. They link once with a code and never have a password | decided |

## Access

| Id | Rule | State |
|---|---|---|
| GR-20 | **A client that has not finished the login receives nothing of the world: no position, inventory, chunk, entity or list of players.** Holding the player frozen or blind inside the world does not meet this rule. It is a required test on every platform where login is on | decided |
| GR-21 | A linked member may enter. Leaving Discord, a ban or a revoked link removes access on every community server at once, including whoever is online | decided |
| GR-22 | On a server in offline mode, whitelist and login are switched on together. A whitelist alone protects nothing there, because anyone can type a member's name | decided |
| GR-23 | The order on a server is: chat relay and staff commands first, whitelist and login together later. Each one is switched on by the bot, separately | decided |
| GR-24 | Before proving who they are, nobody learns whether a name is known, linked, banned or blocked: the game asks and answers the same for any name, and points to Discord. The reason is given only there | decided, default |

## Login

| Id | Rule | State |
|---|---|---|
| GR-30 | Login happens in the game, through the mod or plugin. Approval in Discord is for platforms with no other way | decided |
| GR-31 | With the client mod, login is automatic: the computer has a device key, registered once with a code typed in Discord. Nothing else is typed | decided |
| GR-32 | Without the client mod, on a server whose platform can open a dialog before the world, login is a game password typed in that dialog. The bot generates it (four words); one chosen by the player has 15 characters or more. The dialog of the game does not hide what is typed, so it warns the player that the password shows on the screen | decided |
| GR-33 | Without the client mod and without that dialog, the way in is a one-time code typed in Discord. A password is never typed in chat or in a command, where logs and other plugins see it | decided |
| GR-34 | The server side alone always works, on every platform. The client mod is optional, always: an extra that makes login need nothing typed. We put it in our own modpacks when we can; a downloaded modpack may not have it | decided |
| GR-41 | A server with EmpireCraft never refuses a client for not having it, and asks nothing of a plain client: no item, block, registry entry or required channel. Where the loader compares mod lists (Forge, NeoForge), EmpireCraft is set to accept its absence, on both sides | decided |
| GR-35 | Every platform accepts paid and unpaid accounts. Only one thing is limited to Velocity: a paid account already linked entering with nothing to type **and** without the client mod, verified by Mojang. With the client mod it enters by device key, also with nothing to type, on any platform that can. The cost: a stranger who tries the name learns that it belongs to a paid account | decided |
| GR-36 | With the client mod, staff enter with a registered device plus a code typed in Discord, valid for 12 hours. Without it, with a one-time code typed in Discord at every entry. Staff never enter with a password | decided |
| GR-37 | The device key is kept in the player's user folder, outside the modpack, and never leaves the computer. Only its public half is sent | decided |
| GR-38 | At most 5 devices per person, each removable from Discord. The limit is checked by the bot | decided, default |
| GR-39 | After repeated failures the bot suspends the name for some time and warns the staff. The game side only obeys the answer and the waiting time in it | decided, default |
| GR-40 | The password is never stored, cached or logged by the game side. It stays in memory only until it is sent | decided |

## When the bot is away

| Id | Rule | State |
|---|---|---|
| GR-50 | Whoever is already playing goes on playing | decided |
| GR-51 | After 5 minutes without the bot, a player with a registered device may enter from the last list the bot sent, until 6 hours after the last contact with the bot | decided |
| GR-52 | Staff never enter from the list. Neither does a player who logs in with a password | decided |
| GR-53 | The list lives in memory only. It has a version, and an older one is refused. A server that restarted without the bot has no list, so new players wait | decided |
| GR-54 | The game side never tries again in a tight loop, and obeys the waiting time the bot sends | decided |

## Text that crosses between game and Discord

| Id | Rule | State |
|---|---|---|
| GR-60 | Private messages (`/msg`, `/tell`, `/w`, `/r` and the equivalents of other mods and plugins) are never sent to the bot | decided |
| GR-61 | Login commands, passwords and codes never go to the chat relay, the server's log or another plugin | decided |
| GR-62 | Text from the game is data. The bot publishes it with no mentions, no active markdown and no link previews; the game side sends it raw and does not try to clean it for Discord | decided |
| GR-63 | Text from Discord is data too. The game side shows it as plain text: no command, click action, selector or colour code inside it has effect | decided |
| GR-64 | The relay keeps nothing on disk. What waits while the bot is away stays in memory, limited, and is dropped once the bot confirms it | decided |
| GR-65 | No personal data, chat text or message content in the server's log beyond what the game already writes | decided |

## Commands and delivery

| Id | Rule | State |
|---|---|---|
| GR-70 | A staff command arrives already authorized by the bot, with a reference to who gave it. The reference goes to the server's log and is never shown to players. The game side checks that the message type is allowed for this connection and that every field is valid, runs it and returns the result | decided |
| GR-71 | Parameters are typed values, never pieces of text put together into a command line. The free command has its own message and its own permission | decided |
| GR-72 | Each delivery has a unique id and is applied at most once, also after a crash or a restart. The ids already applied are kept on disk | decided |
| GR-73 | Every delivery is answered: applied, or failed with a reason from the list in the contract. If the player is offline, it waits in the bot | decided |
| GR-74 | Benefits, items and permissions are delivered only on servers with login on | decided |
| GR-75 | The game side never learns about money. It receives what to deliver, not why. In texts say "contribution" and "supporter role", never donation or donor | decided |

## Player experience

| Id | Rule | State |
|---|---|---|
| GR-80 | The player always knows what is happening: waiting, what to type and where, and how long a code lasts | decided |
| GR-81 | Every message exists in Portuguese (pt-BR, the base) and English, chosen by the member's preference in the bot, then the language of the client, then the server's default. Before login, only the last two | decided |
| GR-82 | The bot being slow never freezes the server. Nothing waits for the network on the game's main thread | decided |
| GR-83 | Each feature can be switched off on its own, and a feature a platform cannot do is reported as absent, never half done | decided |

## Left out of the first version on purpose

An encrypted channel of our own on top of the game's, a daily summary by message, benefits pulled from Discord by the
player, and server status, alerts and player movement logs.
