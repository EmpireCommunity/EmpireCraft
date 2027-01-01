# Login, version 1

Messages of [EmpireLink](empirelink.md) for entering a server. What login must do is in
[feature 93](../features.md#93--login-in-the-game) and in the rules [GR-20 to GR-54](../rules.md). Examples, with a real
signature to test against: [login-v1.json](examples/login-v1.json).

**All of this happens before the world.** The player waits outside until the bot says `allow`.

## 1. The conversation

1. Someone tries to enter. The game side sends `access.check` with a new `attempt`.
2. The bot answers with a **decision**: `allow`, `deny` or `prove`.
3. With `prove`, the game side gets the proof and sends `access.prove`. The bot answers with another decision. This repeats
   until `allow` or `deny`.
4. With a code, the player types it in Discord. If they are still waiting, `access.ready` lets them in. If not, they enter again.

| Message | From | Kind | `data` | `value` |
|---|---|---|---|---|
| `access.check` | game | request | `attempt`, `player` (`name`, `kind`, and `id` only if verified), `ip`, `verified`: `none`, `mojang` or `xbox`, `ways`: what this player can do | decision |
| `access.prove` | game | request | `attempt`, `way`, and the fields of the way | decision |
| `access.ready` | bot | live | `attempt`, and the decision `allow` or `deny` | |
| `access.end` | bot | kept | `player` with id, `reason`: `removed`, `elsewhere` or `released`, and `attempt` with `elsewhere` | |
| `access.list` | bot | kept | the list for when the bot is away, section 4 | |

| `decision` | Comes with | What the game side does |
|---|---|---|
| `allow` | `id`, `language` | lets the player in, with this id (GR-13) |
| `deny` | `text`: `no_access`, `wait`, `wrong_address`, `try_again` or `update`; `retry_after` with `wait` | shows our text for it and never adds a reason (GR-24) |
| `prove` | `way`, `expires_at`, and the fields of the way | asks for it |

**Attempts**

- An attempt belongs to one connection of one player. It ends with `allow`, with `deny`, when the player leaves, or after 5
  minutes. An answer that arrives later is ignored.
- **An attempt without `allow` never affects who is inside.** Typing the name of someone who is playing must not remove them,
  even where the game does that by itself.
- The first `prove` depends only on `ways`, never on the name: `device` if it is there, then `password`, then `code`. Nobody
  learns anything about a name before proving it is theirs. The one exception is `mojang`, explained below.
- At most 3 attempts in course per `ip`, where an IPv6 address counts by its /64, and 20 in all. Over the first limit the game side
  refuses by itself, with `wait`. Over the second, the attempt waiting longest leaves with `wait` and the new one goes on. They do
  not count in the limits of the other messages, so a crowd at the door does not stop the chat.
- `access.check` and `access.prove` are never queued: with the bot away, section 4 applies.

**`ip`** is the player's own address. Behind a proxy it comes from the secure forwarding; if it is not known, the field is left
out. The bot uses it to limit attempts and to show an approximate region to who approves. It goes in no log of ours.

## 2. Ways

### `device`: the client mod

The bot sends `challenge`: 32 random bytes in base64, used once. The client mod signs this text, in UTF-8, lines separated by
`\n` and none at the end. The challenge goes in as the base64 text received:

```
empirelink-login-1
<server_id>
<attempt>
<challenge>
<name>
<address>
```

- **Address** is what the player typed or chose, in lower case, with `:port` unless it is the game's usual port. The client mod takes
  it from its own connection, never from what the server says.
- Key: ECDSA P-256, made by the client mod the first time and kept as in GR-37. Signature: SHA-256 with ECDSA, in DER, then base64.
- `access.prove` carries `public_key` (X.509 in DER, then base64), `signature` and `address`.
- **Who checks builds the text again from its own values** and refuses an `address` that is not exactly in `addresses`, from the
  settings. That is what makes an answer given to one server worthless at another. The refusal is `deny` with `wrong_address`,
  which asks the player to enter by the published address, and never turns into a code.
- Each half of the signature must be between 1 and the order of the curve minus 1. This is checked before the library does it,
  because some versions of Java accept a zero.
- The client mod signs only this text, only while entering a server, once per connection.
- **New computer:** right signature with a key the bot does not know gets `prove` with the way `code`. After the code, that key is
  registered.

### `password`: a dialog before the world

`access.prove` carries `password`, up to 128 characters. A wrong one gets `prove` again, or `deny` with `wait`; for a name that does
not exist it is the same. The dialog has the warning of GR-32 and a second button, **"I have no password"**, which sends
`access.prove` with the way `code` and nothing else. The password is in no other message, in no log, and is erased from memory
after being sent.

### `code`: typed in Discord

The bot sends `code` and `expires_at`, 10 minutes ahead. The game side shows it with `code_hint`, where to type it and until when.
Nothing goes back from the game: the player types it in Discord.

- Used for a new computer, a plain client without the dialog, a name not linked yet, and staff: every 12 hours on a registered
  computer, and at every entry without the client mod. The bot never asks staff for `password`, whatever `ways` says.
- **It is accepted only from the member who owns the name, or who is linking a free one.**
- **Each attempt has its own code, and the code only approves who was shown it:** that attempt, while it waits. After a
  disconnection, the same key if there is a client mod; without one, the next entry with the same name, server and `ip`, once,
  within 2 minutes after the code was typed. Without `ip`, the player has to wait connected.
- If the platform cannot hold the player long enough, it disconnects them **with the code on the screen**, and they enter again.
- The server usually writes the reason of a disconnection in its log. The code must not appear there (GR-61).
- A name that may not enter gets a code like any other. The reason appears only in Discord, to who types it.

### `mojang`: paid account

- **Server in online mode:** the game has already verified the account, so `access.check` says `verified` `mojang`, with the `id`. The bot
  decides by that id, **never by the name**.
- **Behind Velocity:** with `mojang` in `ways`, the bot may ask for it after `device`, and only for a name linked to a paid account,
  because asking disconnects whoever does not have one. The proxy makes the game verify the account and sends `access.prove` with
  `id`. If the verification fails, the connection ends. This lets a stranger learn that the name belongs to a paid account (GR-35).

### Bedrock

Floodgate has already checked Xbox: `verified` is `xbox`, with the `id`. Only the platform's own check counts, never something the
client wrote.

## 3. While inside

- `player.joined` is sent only after `allow`, with the `attempt`. The bot keeps one session per name and ends the other (GR-11).
- With `access.end` the player leaves within 5 seconds. `removed` shows the neutral text, and `released` also clears what GR-14 lists.
  **Both also cancel the attempts in course with that name, and whoever has `allow` but is not inside yet.** `elsewhere` touches only
  its `attempt`, and says they entered from another place.
- After a reconnection, `players.online` tells the bot who is inside, each one with its `attempt`. It answers `access.end` for who should not be.
- When `access` is switched on, whoever entered without `allow` leaves.

## 4. Without the bot

**After a restart.** The game side keeps on disk only whether `access` was on. If it was, nobody enters before `welcome`, also when the
credential or the version is refused. If that record cannot be read, it counts as on. Whoever has the server's files can switch it
off by hand in the settings (GR-4); then `access` also leaves `can`.

**With a list.** `access.list` has `version`, `valid_seconds`, `part`, `parts` and `players`: `name`, `id`, `language` and `public_keys`. Staff
and who has no registered computer are not in it.

- It is used when nothing has come from the bot for `offline_after_seconds`, and until `valid_seconds` after the last thing that came,
  measured in time passed and not by the date (GR-51).
- The game side makes the challenge and checks the signature and the address as in section 2.
- Kept in memory only. A list with a lower `version`, or with a part missing, is refused. A new one replaces it whole.
- `access.end` with `removed` or `released` also takes the player out, including from a list still arriving. A refused credential
  throws the list away.

## 5. Between the client mod and the server

Both use the same `.jar`, so the format is the developer's choice. It must:

- work in the phase before the world, in each version that can, and stay silent on servers without EmpireCraft;
- accept nothing bigger or later than expected, and treat everything from the other side as false until checked;
- say which version of EmpireCraft the client has, so an old one receives a clear message to update.

## 6. Behind a proxy

Login is done at the proxy only if the server behind it checks the secret of the forwarding, as Velocity's modern forwarding does.
Otherwise anyone who reaches that server directly skips the login, so the server does its own. A server that checks it receives
`login_at_proxy` in the settings, and counts as having login on for ranks and delivery (GR-74).
