# Features

Each feature says what people see, what it must do, how it fails and how we know it works. The ids are those of EmpireBot;
commits, issues and the contract use them. Rules are cited by id from [rules.md](rules.md). What each platform can do is
in [platforms.md](platforms.md).

**How to read the tests:** each line is one automated test against the fake bot, on one platform of each family that has
the feature. "Nothing in the log" means the server's log and console.

## Order

| Step | Features |
|---|---|
| 1 | 85 channel |
| 2 | 84 chat relay, 82 staff commands, 91 link code |
| 3 | 93 login and 92 whitelist, switched on together (GR-22) |
| 4 | 87 lookup, 83 look inside the game, 86 transfer |
| 5 | 94 ranks, 95 benefits, 50 items from coins: when the bot side is ready |

## 85 · EmpireLink channel

Connects the server to the bot and keeps it connected. Other mods and plugins can send a notice to Discord through it.

- Connects when the server starts, without delaying the start. Reconnects by itself, waiting longer each time.
- Says which platform, version and features it has; the bot says which are on for this server.
- While the bot is away, events wait in a limited queue. When it fills, the oldest chat is dropped first, never a delivery
  result or a command result.
- A small API lets another mod or plugin send a notice: a short title and text. The bot chooses the channel.
- **Fails:** wrong credential: one clear line in the log, without the credential, and slow retries. Version the bot no
  longer accepts: one clear line asking for an update.

Tests: `85.1` the server finishes starting with the bot off · `85.2` bot back: reconnects alone and sends the queue in
order · `85.3` full queue: drops old chat, keeps results · `85.4` wrong credential: no tight loop and nothing secret in
the log · `85.5` a notice from another mod or plugin reaches the bot · `85.6` stopping the server closes the connection
and leaves no thread behind · `85.7` nothing waits for the network on the main thread (GR-82).

## 84 · Chat relay

Game chat appears in a Discord channel and the channel appears in the game.

- To Discord: public chat, joins, leaves, deaths, server started and stopped. The bot adds the Discord name and photo of
  linked players, so the game side sends who spoke and the raw text.
- To the game: author's name and text, shown as plain text (GR-63), with a mark that it came from Discord. Attachments
  appear as a short notice.
- Private messages and login lines never leave the server (GR-60, GR-61). A muted player's text is not relayed.
- A message another mod or plugin cancelled is not relayed.
- **Fails:** bot away: the game chat is not affected; what waited too long is dropped, not sent hours later.

Tests: `84.1` public message reaches the bot once, with the right author · `84.2` `/msg` and its equivalents never do ·
`84.3` text from Discord with commands, selectors, colour codes and links is shown as written and does nothing · `84.4`
join, leave, death, start and stop arrive, with the death text · `84.5` accents and emoji survive both ways · `84.6` a
cancelled message is not sent.

## 82 · Staff commands

Staff act from Discord; the game side carries it out and answers (GR-70, GR-71).

| Action | What it does |
|---|---|
| Announce | shows a message to everyone online |
| Kick | removes a player with the reason shown |
| Ban, unban | also for a player who is offline; with a time or without |
| Mute, unmute | the player's public chat stops, in the game and in the relay; with a time or without |
| Rename | changes the name shown in chat and in the player list, never the account's name; or clears it |
| Save | saves the world and answers when it is done |
| Run a command | the free console command, separate permission, answers with the output |

- The bot is the source of bans and mutes. On each connection it sends those in force, and the game side applies the
  difference.
- **Fails:** unknown player, server without support for the action, or invalid field: answers with an error from the
  contract, and changes nothing. Output too long: cut, and says so.

Tests: `82.1` each action answers success and has its effect · `82.2` ban of an offline player holds when they try to
enter · `82.3` timed mute ends by itself, also after a restart · `82.4` names and reasons with quotes, line breaks and
selectors stay text · `82.5` a request the connection may not make is refused · `82.6` the same request twice runs once ·
`82.7` the reason is never executed.

## 91 · Identity and link code

Joins a game name to a Discord member, with proof (GR-12).

- An unlinked player gets a short code, where to type it and how long it lasts. They type it in Discord, and the bot
  confirms. Bedrock players who come through Geyser do the same, once.
- With login on, the code is shown **before the world** (GR-20). With login off, it is shown by a command in the game,
  only to that player.
- The bot creates the code; the game side only shows it.
- **Fails:** expired code: a new one on the next attempt. Bot away: says so, and shows no code.

Tests: `91.1` code shown only to its player and nothing in the log · `91.2` confirmed in Discord: the player is told
without reconnecting, where the platform allows · `91.3` expired code is replaced · `91.4` Bedrock player is recognised
and linked · `91.5` bot away: clear message.

## 92 · Whitelist that follows Discord

Linked members enter; whoever leaves Discord or is banned does not (GR-21).

- The bot decides at each entry. There is no list file to keep.
- When access ends, whoever is online is removed in seconds, with a neutral message (GR-24).
- Names the server already had in its own whitelist are not changed or deleted.
- **Fails:** bot away: GR-50 to GR-53.

Tests: `92.1` linked member enters, unlinked does not · `92.2` access removed: the online player leaves and cannot come
back · `92.3` unknown, banned and blocked names receive the same text · `92.4` switched on without login on an
offline-mode server: refused, with a clear line in the log (GR-22).

## 93 · Login in the game

The player proves who they are **before** receiving anything of the world (GR-20). Paid and unpaid accounts enter on every platform.

| Player | Login |
|---|---|
| Has our mod on the computer | device key, automatic; a code typed in Discord the first time |
| Plain client, platform with a dialog before the world | game password in the dialog, with the warning of GR-32 |
| Plain client, platform without it | one-time code typed in Discord |
| Paid account already linked, without the mod, behind Velocity | verified by Mojang, nothing to type (GR-35) |
| Bedrock through Geyser and Floodgate | Xbox already verified; code once |
| Staff, with our mod | registered device, plus a code typed in Discord every 12 hours (GR-36) |
| Staff, without it | one-time code typed in Discord at every entry; never the password, even where there is a dialog |

- One session per name (GR-11). Up to 5 devices (GR-38). Waiting times after failures come from the bot (GR-39).
- A device removed in Discord stops working at once, or when the bot is back if it was away.
- The client mod is optional (GR-34), and a client without it is never refused for that (GR-41). It works on any server without
  EmpireCraft and does nothing there.
- **Fails:** bot away: GR-51 to GR-53. Player takes too long: leaves with a message that says what to do.

Tests: `93.1` **a client that has not logged in receives no position, inventory, chunk, entity or player list, checked
packet by packet** · `93.2` registered device enters with nothing to type · `93.3` new device asks for the code and enters
after it · `93.4` a copied answer from an earlier login is refused · `93.5` same name twice: one session stays · `93.6`
bot away for 5 minutes: registered device enters, staff and passwords do not, and after 6 hours nobody does · `93.7`
password and code never in the log, chat or another plugin's events · `93.8` staff without a valid code do not enter, with or without
our mod · `93.15` staff without our mod enter only by the code, at every entry, and are never asked for a password ·
`93.9` removed device is refused · `93.11` a signature made for another address is refused · `93.12` after a restart
without the bot nobody enters · `93.13` a typed code lets in only who was shown it · `93.10` the key is in the user's folder and survives changing the
modpack · `93.14` a client of the same modpack without EmpireCraft enters by the code, and the same client with it enters with nothing to
type.

## 87 · Player lookup

Discord shows a player's skin, head and ids. For someone online the game side answers with the name, the id in use, the
online and offline forms of it, the skin and whether they are on Java or Bedrock. The bot looks up everyone else alone.

Tests: `87.1` online player: all fields right · `87.2` offline player: says it is not online, without blocking.

## 83 · Look inside the game

Staff ask from Discord and get an answer now; nothing is recorded.

- Inventory and ender chest: item, amount, name, enchantments, slot. Read only.
- Location: world and coordinates. Stats: level, health, food, game mode, kind of client.
- Live map: while staff is watching, positions of online players every few seconds; it stops when they stop.
- A player offline: inventory, ender chest and last location where the platform can read them without loading the world.
- **Fails:** item from a mod the bot does not know: sends its id and name, never an error.

Tests: `83.1` inventory matches the game, modded items included · `83.2` reading changes nothing · `83.3` live map stops by
itself when nobody watches or the bot goes away · `83.4` refused when the permission is off.

## 86 · Transfer between servers

Staff or the player moves to another community server without leaving the game. Behind a proxy, it changes the server
behind it. Without one, it uses the transfer of the game, where the version has it. The bot says the destination; no
address is kept in files or shown in the log. The player logs in there by the rules of that server.

Tests: `86.1` arrives at the other server · `86.2` destination off or refused: stays where they are, with a message ·
`86.3` a platform that cannot do it says so to the bot.

## 94 · Ranks from Discord

The bot says which ranks a player has; the game side applies them in the permission system the server uses and removes
what the bot no longer says. It touches only the groups the bot manages. Only with login on (GR-74).

Tests: `94.1` rank arrives, and leaves when removed · `94.2` groups given by others stay · `94.3` server without a
permission system: reported as absent.

## 95 and 50 · Benefits and items

95 delivers benefits of supporters and seasons; 50 delivers items a member took with the community's virtual coin. For the
game side both are the same delivery: an id, a player and a list of items, permissions or commands prepared by staff.

- Applied at most once, also after a crash (GR-72); answered with applied or the reason it failed (GR-73).
- Inventory full: nothing falls on the ground; it stays pending, and the player is told how to take it.
- All or nothing: an item that does not exist fails the whole delivery.
- Never says anything about money (GR-75).

Tests: `95.1` same id twice: one delivery · `95.2` server killed in the middle: never two deliveries; if it cannot know whether the first one happened, it answers `interrupted` and staff decide ·
`95.3` full inventory: pending, then delivered · `95.4` unknown item: fails whole, with the reason · `95.5` offline
player: receives on entering · `95.6` refused with login off.

## Nobody loses a feature by accident

Ids with a game side: 50, 82, 83, 84, 85, 86, 87, 91, 92, 93, 94, 95, all above. Turning servers on and off, game wikis,
personal statistics and looking for a group exist only in the bot. Server status pages, alerts and player movement logs
were left out by the owner.
