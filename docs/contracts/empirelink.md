# EmpireLink, version 1

How a game server and the bot talk. Both sides build against this page and against the
[example messages](examples/empirelink-v1.json), which the fake bot and the real bot use in their tests. Login has its own
page: [login.md](login.md). Sections 1 to 5 name no game; what exists only in Minecraft is in section 6.

To change something here, open a pull request with the page and the examples, before the code that needs it.

## 1. Connection

- WebSocket, opened by the **game side**. The address comes from the settings. `wss://` always checks the certificate. `ws://` is
  refused unless the address is of this computer or of a private network. Redirects are not followed.
- The opening request carries `Authorization: Bearer <credential>` and the subprotocol `empirelink.v1`. The credential
  never goes in the address.
- One connection per credential. A new one replaces the old. The bot may refuse what a credential has no right to, even if the
  message is right.
- Both sides send a WebSocket ping every 30 seconds. With nothing received for 75 seconds, the connection is dead.

| The bot answers | Meaning | What the game side does |
|---|---|---|
| 101 | accepted | sends `hello` within 10 seconds |
| 401, or close 4001 | credential wrong or revoked | one line in the log; tries again every 5 minutes |
| 400, or close 4003 | version not accepted | one line asking for an update; tries again every 5 minutes |
| 429, or close 4005 | too many attempts or messages | waits the seconds in `Retry-After` or in the close reason |
| close 4002 | replaced by another connection with this credential | one line in the log; tries again in 5 minutes |
| close 4004 | broke this contract | one line in the log; reconnects normally |
| anything else | bot or network away | reconnects normally |

**Reconnecting normally:** waits of 1, 2, 4, 8... seconds up to 60, each one shortened at random by up to a half. The count goes
back to the start after a connection of 60 seconds.

## 2. Messages

Each WebSocket text message is one JSON object in UTF-8:

```json
{
  "type": "chat.from_game",
  "id": "00000000-0000-4000-8000-000000000011",
  "at": "2027-01-01T21:00:00Z",
  "expects": "ack",
  "data": { "player": { "name": "Ana_Builder", "id": "11111111-1111-4111-8111-111111111111", "kind": "java" }, "text": "oi" }
}
```

| Field | Rule |
|---|---|
| `type` | one of the names below |
| `id` | UUID made by who sends; a message sent again keeps its id |
| `at` | when it happened, in UTC |
| `expects` | `ack` in kept messages, `result` in requests; absent in the others |
| `reply_to` | only in answers: the id of the message answered |
| `data` | always an object |

**Each type is one of these:**

- **live**: sent once, lost if the connection falls.
- **kept**: who sends keeps it until the other side answers `ack` with its id. The `ack` goes after the message had its effect.
  After reconnecting, and after `welcome`, whatever has no `ack` is sent again in the same order, before anything new. Who
  receives an id already seen answers `ack` and does nothing else. The ids of the last 24 hours are remembered, in memory.
- **request**: the answer is `result`, with `reply_to`. Without an answer in 10 seconds it has failed for who asked, and who
  received it and has not started yet throws it away. The same id again gets the same `result`, without doing it twice. A
  request is never sent again by itself after reconnecting, except where the table says so.

```json
{ "type": "result", "id": "…", "at": "…", "reply_to": "…", "data": { "ok": false, "error": { "code": "player_offline" } } }
```

With `ok` true comes `value`, an object. With `ok` false comes `error`, with `code`, and sometimes `field` and
`retry_after` in seconds.

| Error | When |
|---|---|
| `invalid` | a field is missing or wrong; `field` says which |
| `unknown_type` | a request this side does not know |
| `not_supported` | the platform cannot do it |
| `off` | the feature is switched off |
| `not_allowed` | this connection may not ask for it |
| `player_offline`, `player_unknown` | the player is not online, or does not exist |
| `too_large`, `too_fast` | over a limit; `retry_after` comes with the second |
| `failed` | tried and did not work; the reason goes to the log of who failed |

**Growing without breaking.** Within version 1 we only add. Who receives ignores fields it does not know. For a type it does not know, it
follows `expects`: answers `ack`, or `result` with `unknown_type`, or nothing. Anything else is version 2, and the bot accepts
both for a time it announces.

## 3. Limits the game side respects

| What | Limit |
|---|---|
| One message | 64 KiB; what does not fit is cut, with `cut` true where the message has it |
| Sending | 20 messages per second, with up to 60 at once |
| Requests waiting for an answer | 50 |
| Waiting to be sent while the bot is away | 1,000 messages or 1 MiB |
| Chat text, reason, output of a command | 1,000, 200 and 4,000 characters |
| Chat waiting | dropped after 5 minutes |

Over the queue limit, the oldest chat goes first, then other events. Answers, `ack` and delivery states never do and are not
counted: there is at most one for each request. Login has its own limits ([login.md](login.md#1-the-conversation)).
The bot has its own limits and may be stricter; it says so with `too_fast` or close 4005.

## 4. Starting

1. The game side sends `hello`: what it is and what it can do.
2. The bot answers `welcome`, with `reply_to`: which features are on, and the settings. Only then does anything else go out.
3. The game side sends `players.online`. The bot sends `punishments`, and the ids kept on each side are sent again.

| Message | From | Kind | `data` |
|---|---|---|---|
| `hello` | game | | `app`, `app_version`, `game`, `game_version`, `platform`, `platform_version`, `role` (`server`, `proxy`), `verifies_accounts` (true in online mode), `can` (features), `commands` (the staff commands it can do), `ways` (ways of login), `language` |
| `welcome` | bot | | `server_id`, `on` (features), `settings` |
| `settings` | bot | kept | `on`, `settings`: replace what came before, without restarting |
| `ack` | both | live | `ids` |

Features: `chat`, `notices`, `commands`, `link`, `access`, `lookup`, `map`, `transfer`, `ranks`, `delivery`. The bot only turns on what is in
`can`. `access` is whitelist and login together, because one without the other protects nothing (GR-22); on a server in online mode
the game has already verified the account, and the bot only says who may enter.

`settings` has `code_hint` (where to type a code), `addresses` (every public address of this server, as players type it),
`offline_after_seconds` and `login_at_proxy` (see [login.md](login.md#6-behind-a-proxy)); the game side refuses the last one if it
does not check the secret of the forwarding.

## 5. Everyday messages

A **player** is `name`, `id` (the one in use on the server) and `kind`. Where the bot refers to one, `name` is enough, unless the
table says id.

**Events and chat**

| Message | From | Kind | `data` |
|---|---|---|---|
| `server.started`, `server.stopping` | game | kept | empty |
| `players.online` | game | kept | `players`: everyone online now, each with `attempt` when `access` is on |
| `player.joined`, `player.left` | game | kept | `player`, always after login; `attempt` when `access` is on |
| `player.died` | game | kept | `player`, `text` as shown in the game |
| `chat.from_game` | game | kept, 5 minutes | `player`, `text` exactly as written (GR-62) |
| `chat.from_discord` | bot | live | `author`, `text` plain (GR-63), `attachments` (how many). Line breaks and control characters become spaces |
| `notice` | game | kept | `source` (mod or plugin), `title`, `text` |

**Staff commands**, requests from the bot. `by` is a reference for the server's log, never shown to players. `until` is the end
of a punishment, or `null` for no end.

| Message | `data` besides `by` | `value` |
|---|---|---|
| `command.announce` | `text` | |
| `command.kick` | `player`, `reason` | |
| `command.ban`, `command.mute` | `player` with id, `reason`, `until` | |
| `command.unban`, `command.unmute` | `player` with id | |
| `command.rename` | `player`, `shown_name` or `null` | |
| `command.save` | | answered when saved, up to 60 seconds |
| `command.run` | `line` | `output`, `cut` |

`punishments` (bot, kept) has every ban and mute in force, `bans` and `mutes`, each with `player`, `reason` and `until`. It
replaces the list from the bot; it does not touch bans made on the server itself. Whoever is refused by it sees the neutral text, not
the reason, because without login nobody has proved who they are. With `access` on, `bans` is empty: the bot decides at the door.

**Link**

| Message | From | Kind | `data` | `value` |
|---|---|---|---|---|
| `link.code` | game | request | `player` | `code`, `expires_at` |
| `link.confirmed` | bot | kept | `player`, `language` | |

**Ranks, transfer and delivery**

| Message | From | Kind | `data` | `value` |
|---|---|---|---|---|
| `ranks.set` | bot | request | `player` with id, `ranks`: all the player has | |
| `player.transfer` | bot | request | `player`, `to`: `server_id`, and `proxy_name` or `host` and `port` | |
| `delivery.apply` | bot | request, sent again until it has a final state | `delivery_id`, `player` with id, `parts` | `state`, `reason` |
| `delivery.state` | game | kept | `delivery_id`, `state`, `reason` | |

`state` is `applied`, `pending` or `failed`; the first and the last are final. `reason` is `player_offline`, `inventory_full`,
`unknown_item`, `login_off`, `interrupted` (the server stopped in the middle and cannot know), `not_supported` or `failed`. A part has `kind`: `item` (`id`, `amount`, `name`), `permission` (`node`,
`until`) or `command` (`line`, prepared by staff).

- The id goes to the disk **before** the first part. An id already applied answers `applied` and delivers nothing (GR-72).
- One attempt at a time per id. `pending` holds nothing back: only a new `delivery.apply` from the bot tries again, with a new message
  `id` and the same `delivery_id`.
- `failed` means that **nothing** was given, except with `interrupted`: part of it may have been, so the bot neither returns nor sends it
  again by itself, and staff decide.

`host` and `port` of a transfer are used and forgotten: not in a file, not in the log.

## 6. Only in Minecraft

- `game` is `minecraft`. `kind` is `java` or `bedrock`. `id` is a UUID with hyphens.
- `platform` is `forge`, `neoforge`, `fabric`, `quilt`, `spigot`, `paper`, `purpur`, `pufferfish`, `folia`, `arclight`, `youer`, `mohist`,
  `velocity` or `bungeecord`.

| Request from the bot | `data` | `value` |
|---|---|---|
| `player.info` | `player` | `player`, `online_id`, `offline_id`, `skin_url`, `client` |
| `player.inventory` | `player`, `which`: `inventory` or `ender_chest` | `items`: `slot`, `id`, `amount`, `name`, `enchantments`; `cut` |
| `player.location` | `player` | `world`, `x`, `y`, `z` |
| `player.stats` | `player` | `level`, `health`, `max_health`, `food`, `mode` |
| `map.watch` | `seconds`, up to 300; 0 stops | |

While it is being watched, `map.positions` (game, live) goes every 2 seconds with `players`: `name`, `world`, `x`, `y`, `z`. The bot
asks again to go on, so it ends by itself.
