# Features (game side)

Mapped from EmpireBot feature ids. These features are private to EmpireBot (PRIV): the bot side is private, the game
side is in this repository. Marks are the owner's of 2026-12-05. Feature 50 needs the game side only for delivery.

| Id | Feature | What the mod, plugin or add-on must do |
|---|---|---|
| 50 | Coins for in-game items and benefits | Receive item kits from the bot, deliver once, acknowledge (see EmpireLink delivery rules) |
| 82 | Staff commands in game | Run announce, kick, ban (also offline players), mute, rename, save and commands on request from the bot; check the credential allows it; return the result |
| 83 | Look inside the game | Answer requests for inventory and ender chest, location, stats (level, health, mode, device), live map data |
| 84 | Chat relay | Send game chat and join, leave, death, start and stop events to the bot; show Discord messages in game with the sender name; both directions |
| 85 | EmpireLink channel | Dial the bot, authenticate with the per-server credential, reconnect, queue, heartbeat; let mods and plugins send notices to Discord |
| 86 | Transfer between servers | Move a player to another community server without leaving the game (proxy or in-game transfer, per platform) |
| 87 | Minecraft player lookup | Provide UUID (online and offline form) and identity data the bot needs |
| 91 | Game identity and account link | Give a joining unlinked player a one-time code and report the confirmation; Bedrock players link once the same way |
| 92 | Whitelist synced with Discord | Apply whitelist changes from the bot; remove a player when the member leaves Discord |
| 93 | Login in game | Hold the player before the world, run the login method of the platform (device key, game password, one-time code), enforce one session per name, show clear messages |
| 94 | Supporter and VIP roles from the site | Apply in-game rank or permission changes the bot pushes (the roles themselves are Discord side) |
| 95 | Delivery of benefits in game | Apply supporter, VIP and shop benefits at most once, acknowledge, handle offline players |

Not game side here: 81 (panel control), 88, 89, 90 (Discord-side features). Features marked OUT (78, 79, 80 status,
alerts and player movement) are not built.
