# Infinity Kit

The kit you start with, and the kit you end with.

## Test build 0.3.5

Give commands: `/ik give basic|chain|iron|gold|diamond|netherite [player]`.

## Earlier build notes

Targets Minecraft 26.1.2, NeoForge 26.1.2.130, Java 25.

Implemented:

- One-time starter kit on a player's first login with the mod installed.
- Iron sword, shield, stone axe/shovel/pickaxe, chainmail helmet/chestplate/leggings, leather boots.
- Armour is equipped and the shield goes in the offhand where those slots are empty.
- Every kit item has Mending I and an Infinity Kit soulbound marker.
- Soulbound kit items are kept through death instead of dropping. Dropping and storing them normally is still allowed.
- Optional extra kit items can be listed by item ID in the common config. Missing items are skipped and logged instead of crashing.
- Infinite cookie (new in 0.2.0): never fully eaten, 8 uses by default, one use comes back every 60 seconds in your inventory. Vanilla cookie food value, so it is a snack, not a feast. New players get it in the kit; players who already had the 0.1.0 kit get one once on next login.

Not in this build yet: upgrades, gold lava immunity, repair toolbox, EMI/JEI integration, extra kits.

## Optional items config

After first launch, edit `config/infinitykit-common.toml`:

```toml
[kit]
optional_items = ["minecraft:torch", "examplemod:example_item"]
```

Item IDs that are not present are skipped and logged.

Cookie settings live in the same file:

```toml
[cookie]
uses = 8
recharge_seconds = 60
```

I edited it
