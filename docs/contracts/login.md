# Login

> **Being written, arrives right after EmpireLink version 1.** It will say, message by message, how a device is
> registered and recognised, how the password and the code are checked, and what happens while the bot is away.

What login must do is already settled: [feature 93](../features.md#93--login-in-the-game) and the rules
[GR-20 to GR-54](../rules.md). One choice is fixed now, because the core runs on Java 8: the device key is **ECDSA on the
P-256 curve with SHA-256**, which every Java from 8 on can do by itself.
