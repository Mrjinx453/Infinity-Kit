<div align="center">

# ♾️ Infinity Kit

**The kit you start and end with, upgrading as you go.**

![Minecraft](https://img.shields.io/badge/Minecraft-26.1.2-brightgreen?style=for-the-badge)
![NeoForge](https://img.shields.io/badge/NeoForge-26.1.2.130-orange?style=for-the-badge)
![Version](https://img.shields.io/badge/Version-0.5.6-blue?style=for-the-badge)

</div>

> [!NOTE]
> Personal, soulbound, worth keeping — not throwaway starter gear.

## 📑 Contents
- [Tiers](#-tiers) · [Starter Kit](#-starter-kit) · [Hoe-Can](#-infinity-hoe-can) · [Commands](#-commands) · [Roadmap](#-roadmap)

## ⚔️ Tiers
| Tier | Armour | Weapons | Tools | Hoe |
|---|---|---|---|---|
| Infinpain | ✅ | ✅ | ✅ | ✅ |
| Infinron | ✅ | ✅ | ✅ | ✅ |
| InfinGold | ✅ | ✅ | ✅ | ✅ |
| Infindia | ✅ | ✅ | ✅ | ✅ |
| Infinrite | ✅ | ✅ | ✅ | ✅ |

Low sprite / High 3D switch: **Numpad 5** · Shield one tier, small centred infinity.

## 🎒 Starter Kit
First join only: chainmail, sword/shield, 16 torches, 2 lanterns, toolbox, infinite cookie.
Soulbound through death, still droppable/storable.

<details>
<summary><b>🍪 Infinite Cookie</b></summary>

Bread value, always edible, rechargeable, sprint Speed II while held.
</details>

## 🌱 Infinity Hoe-Can
| Setting | Value |
|---|---|
| Capacity | 8 buckets |
| Area | 1×1 / 3×3 / 5×5 / 7×7 / 9×9 |
| Cycle area | Numpad 6 |
| Mode | Sneak + right-click |
| Recipe | Iron hoe + bucket + gold ingot |

Refill on water, hydrates, growth chance, spout particles.

## 🔧 Repair & Upgrade
Toolbox repairs cheaper than new. Upgrades need toolbox, never consume it. Smithing or crafting grid. Plain config comments.

## ✨ Abilities
- Gold+ full set: lava immunity
- Powdered snow boots
- Durability ladder, +2 damage weapons

## 💻 Commands
```text
/ik give infinpain
/ik give infinron
/ik give infin_gold
/ik give infindia
/ik give infinrite
/ik missy summon|recall|dismiss
```

## 🐾 Follower Missy
Follows, chats, greeting/tip, sneak sit/stay, spawn egg, amethyst chime, log gift.

## 🔌 Compatibility
JEI / REI / EMI optional · Apotheosis gem-able · FTB Quests optional

## 🗺️ Roadmap
- [ ] Modular split
- [ ] GuideME guide
- [ ] Settings radial menu
- [ ] HUD movable/scalable
- [ ] /fly everyone
- [ ] Scroll of Common Sense

## 🧪 Testing 0.5.6
- [ ] Load clean
- [ ] Kit hoe + hoe-can + shield
- [ ] Armour icons distinct
- [ ] Shield first / third person
- [ ] Hoe-can refill, area, mode, water, till


## ⚙️ Config
<details>
<summary><b>Current config (click to expand)</b></summary>

```toml
[kit]
	#Extra item IDs to add to the Infinity Kit when those items exist.
	#Use full IDs such as "minecraft:torch" or "examplemod:example_item".
	#Missing or invalid items are skipped and logged instead of crashing.
	optional_items = []

[cookie]
	#How many bites the infinite cookie holds before it needs to refill.
	# Default: 8
	# Range: 1 ~ 64
	uses = 8
	#Seconds for one bite of the infinite cookie to come back.
	# Default: 60
	# Range: 1 ~ 86400
	recharge_seconds = 60

```
</details>

---

<details>
<summary><b>Earlier build notes (kept)</b></summary>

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

</details>
