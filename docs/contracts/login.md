# Login, version 1

Messages of [EmpireLink](empirelink.md) for entering a server. What login must do is in
[feature 93](../features.md#93--login-in-the-game) and in the rules [GR-20 to GR-54](../rules.md). Examples:
[login-v1.json](examples/login-v1.json).

**All of this happens before the world.** The player waits outside until the bot says `allow`.

## 1. The conversation

1. Someone tries to enter. The game side sends `access.check` with a new `attempt`.
2. The bot answers with a **decision**: `allow`, `deny` or `prove`.
3. With `prove`, the game side gets the proof from the player and sends `access.prove`. The bot answers with another
   decision. This repeats until `allow` or `deny`.
4. With a code, the player types it in Discord. If they are still waiting, `access.ready` lets them in. If not, they enter again.

| Message | From | Kind | `data` | `value` |
|---|---|---|---|---|
| `access.check` | game | request | `attempt`, `player` (`name`, `kind`, and `id` only if verified), `ip`, `verified`: `none`, `mojang` or `xbox`, `ways`: what this player can do | decision |
| `access.prove` | game | request | `attempt`, `way`, and the fields of the way | decision |
| `access.ready` | bot | live | `attempt`, decision `allow` or `deny` | |
| `access.end` | bot | kept | `player`, `reason`: `removed`, `elsewhere` or `released` | |
| `access.list` | bot | kept | the list for when the bot is away, section 4 | |

`ip` is used by the bot to limit attempts and to show an approximate region to who approves. It goes in no log of ours.

**Decisions**

| `decision` | Comes with | What the game side does |
|---|---|---|
| `allow` | `id`, `language`, `staff` | lets the player in, with this id (GR-13) |
| `deny` | `text`: `no_access`, `wait`, `wrong`, `try_again` or `update`; `retry_after` | shows our text for it. Never adds a reason (GR-24) |
| `prove` | `way`, `expires_at`, and the fields of the way | asks for it |

An `attempt` lives until its decision or for 5 minutes, and belongs to one connection of one player. An answer that comes after
the player left is ignored.

## 2. Ways

### `device`: the client mod

The bot sends `challenge`, 32 random bytes in base64, used once. The client mod signs this text, in UTF-8, with lines
separated by `\n` and none at the end:

```
empirelink-login-1
<server_id>
<attempt>
<challenge>
<name>
<address the player typed or chose, in lower case, with the port if it was given>
```

- Key: ECDSA P-256, made by the client mod the first time and kept as in GR-37. Signature: SHA-256 with ECDSA, in DER, then base64.
- `access.prove` carries `public_key` (X.509 in DER, then base64), `signature` and `address`.
- **The address is part of what is signed** so that an answer given to one server is worth nothing at another. The client mod
  takes it from its own connection, never from what the server says.
- The client mod signs only this text, only while it is entering a server, and answers once per connection.
- **New computer:** if the signature is right and the bot does not know the key, it answers `prove` with the way `code`. After
  the code, that key is registered.

### `password`: a dialog before the world

`access.prove` carries `password`. A wrong one gets `prove` again or `deny` with `retry_after`. The dialog has the warning of GR-32.
The password is in no other message and is erased from memory after being sent.

### `code`: typed in Discord

The bot sends `code` and `expires_at`. The game side shows it with `code_hint`, where to type it and until when. Nothing goes
back from the game: the player types it in Discord.

- Used for a new computer, for a plain client without the dialog, for staff every 12 hours, and for Bedrock the first time.
- If the platform cannot hold the player long enough, it disconnects them **with the code on the screen**, and they enter
  again after typing it. The code goes on being valid.
- The server usually writes the reason of a disconnection in its log. The code must not appear there (GR-61).

### Verified by others

Mojang, behind Velocity, or Xbox, through Floodgate: the game side says so in `verified`, with the verified `id`. It only says so
for a check made by the platform itself, never for something the client wrote.

## 3. While inside

- `player.joined` is sent only after `allow`. The bot keeps one session per name and ends the other with `access.end` (GR-11).
- With `access.end` the player leaves within 5 seconds. `removed` shows the neutral text; `elsewhere` says they entered from
  another place; `released` also clears what GR-14 lists.
- After a reconnection, `players.online` tells the bot who is inside. It answers `access.end` for who should not be.

## 4. While the bot is away

`access.list` has `version`, `valid_until`, `part`, `parts` and `players`: `name`, `id`, `language` and `public_keys`. Staff and who
has no registered computer are not in it.

- It is used only when the bot has been away for `offline_after_seconds`, and until `valid_until`, by the server's clock that
  measures time passed, not the one that shows the date (GR-51).
- The game side makes the challenge itself and checks the signature as in section 2, with a public key of the list.
- Kept in memory only. A list with a lower `version`, or with a part missing, is refused. A new one replaces it whole.
- `access.end` also takes the player out of the list.

## 5. Between the client mod and the server

Both are the same `.jar`, so the format is the developer's choice. It must:

- work in the phase before the world, in each version that can, and stay silent on servers without EmpireCraft;
- accept nothing bigger or later than expected, and treat everything that comes from the other side as false until checked;
- say which version of EmpireCraft the client has, so an old one receives a clear message to update.
