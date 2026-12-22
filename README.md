# SwapFix

Restores vanilla attribute swapping on Paper. One jar for 1.21.4 up to 26.4.1, nothing to configure.

## Install

1. Put `SwapFix-1.0.0.jar` in `plugins/`.
2. Restart the server.

Remove the jar and restart to go back to Paper's behaviour. SwapFix never edits your config files.

## What Paper changed

In vanilla, item attributes (damage, attack speed) are recalculated once per tick. Swap and hit inside the same tick, and
the hit uses the old item's attributes with the new item's enchantments. That is attribute swapping (MC-28289).

| Paper build | What it does |
|---|---|
| 1.21.3 and older | Nothing, swapping works |
| 1.21.4 build 207 | Recalculates attributes on every player action, no way to turn it off |
| 1.21.4 build 208 and newer | Same, behind `unsupported-settings.update-equipment-on-player-actions` |
| 1.21.11 build 109 and newer | Same, and it also resets the attack cooldown the moment you swap |

## How it works

All of those checks read one boolean. SwapFix sets it to `false` in memory at startup, so Paper runs the vanilla code path.

- No tasks, no per-player data, no listeners on hits, movement or slot changes.
- No reflection. It links directly to the field, so the write is a single instruction.
- `/paper reload` rereads the yml and undoes the change, so SwapFix applies it again one tick later. That check only runs
  when somebody executes a command.
- The jar is marked as Mojang mapped, so Paper skips remapping and does not store a second copy of it.

## Build

Needs JDK 21 or newer.

```
./gradlew build
```

The jar ends up in `build/libs/`. `src/stubs` holds a compile-time stand-in for Paper's config class and is not shipped.
