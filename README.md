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
Features are toggleable / editable in config where set — plain comments explain each option.

<details>
<summary><b>infinitykit-common.toml</b></summary>

```toml
#Extra item IDs to add to the Infinity Kit when those items exist.
#Use full IDs such as "minecraft:torch" or "examplemod:example_item".
#Missing or invalid items are skipped and logged instead of crashing.
optional_items = []
#How many bites the infinite cookie holds before it needs to refill.
# Default: 8
# Range: 1 ~ 64
uses = 8
#Seconds for one bite of the infinite cookie to come back.
# Default: 30
# Range: 1 ~ 86400
recharge_seconds = 30
#How many of the next material one kit upgrade costs.
# Default: 2
# Range: 1 ~ 64
upgrade_cost = 2
#Full armour set that passed through gold makes the player lava/fire immune, kept after upgrading past gold.
gold_lava_immunity = true
#Extra modded upgrade steps beyond netherite, each as fromItemId|materialItemId|toItemId.
#Example: minecraft:netherite_chestplate|examplemod:example_ingot|examplemod:example_chestplate
#ATM11 Allthemodium example (check exact item IDs in JEI first, names may differ):
#modded_upgrades = [
#  "minecraft:netherite_helmet|allthemodium:allthemodium_ingot|allthemodium:allthemodium_helmet",
#  "minecraft:netherite_chestplate|allthemodium:allthemodium_ingot|allthemodium:allthemodium_chestplate",
#  "minecraft:netherite_leggings|allthemodium:allthemodium_ingot|allthemodium:allthemodium_leggings",
#  "minecraft:netherite_boots|allthemodium:allthemodium_ingot|allthemodium:allthemodium_boots",
#  "minecraft:netherite_sword|allthemodium:allthemodium_ingot|allthemodium:allthemodium_sword",
#  "minecraft:netherite_axe|allthemodium:allthemodium_ingot|allthemodium:allthemodium_axe",
#  "minecraft:netherite_shovel|allthemodium:allthemodium_ingot|allthemodium:allthemodium_shovel",
#  "minecraft:netherite_pickaxe|allthemodium:allthemodium_ingot|allthemodium:allthemodium_pickaxe"
#]
modded_upgrades = []
#Chainmail-or-better Infinity Kit boots walk on powdered snow, like leather boots do.
#Set to false to turn this off.
powdered_snow_boots = true
#Hold the infinite cookie in your main hand and sprint to get a Speed boost.
#The boost refreshes while you keep sprinting with the cookie held.
#Switch away and it fades. Switch back and it starts again, no cooldown.
#Set to false to turn this off. Fighting is still allowed.
sprint_enabled = true
#Old percent bonus, kept so old config files still load. Not used now Speed level does the job.
# Default: 20
# Range: 0 ~ 100
sprint_speed_bonus_percent = 20
#Speed level while sprinting with the cookie.
#Example: 2 means Speed II. 1 means Speed I.
# Default: 2
# Range: 1 ~ 5
sprint_speed_level = 2
#Seconds the Speed boost lasts before it needs refreshing.
#Example: 5 means the boost fades 5 seconds after you stop or switch away.
# Default: 5
# Range: 1 ~ 60
sprint_boost_seconds = 5
#Repair and upgrade kit gear in a crafting grid (toolbox + material).
#Set to false to turn grid repair/upgrade off.
crafting_grid_repairs = true
#Upgrade kit gear in a smithing table (toolbox as template + 2 material).
#Set to false to turn smithing-table upgrades off.
#Turn BOTH this and crafting_grid_repairs off and only vanilla anvil repair is left.
smithing_upgrades = true
#Torches in the starter kit. Example: 16 gives 16 torches. Set 0 for none.
# Default: 16
# Range: 0 ~ 64
starter_torches = 16
#Lanterns in the starter kit. Example: 2 gives 2 lanterns. Set 0 for none.
# Default: 2
# Range: 0 ~ 64
starter_lanterns = 2
#Extra items for the starter kit, each as itemId|count.
#Leave the list empty for no extras. Missing items are skipped and logged.
#Example only, commented out so it does nothing until you copy it:
## extra_items = ["minecraft:bread|16", "minecraft:oak_log|8"]
#To use it: delete the # at the start of that example line,
#change the items/counts to what you want, and remove the empty list below.
extra_items = []
#Allow the /fly shortcut command. Set to false to turn /fly off for everyone.
fly_enabled = true
#Minutes of flight one /fly gives. Example: 20 means 20 minutes.
# Default: 20
# Range: 1 ~ 1440
fly_minutes = 20
#Seconds the fade effect lasts when /fly runs out.
#Example: 30 means 30 seconds to drift down. Set 0 for no fade (you just fall).
# Default: 30
# Range: 0 ~ 300
fly_fade_levitation_seconds = 30
#Effect when /fly runs out, for a soft landing.
#Write slow_falling to drift down slowly, or levitation to float up gently.
#Example: fly_fade_effect = "slow_falling"
fly_fade_effect = "slow_falling"
#Extra attack damage on Infinity Kit swords and axes.
#Example: 2.0 means +2 damage on top of vanilla. Set 0 to turn off.
# Default: 2.0
# Range: 0.0 ~ 20.0
weapon_damage_bonus = 2.0
#Extra attack speed on Infinity Kit axes only (slight).
#Example: 0.2 is a small speed-up. Set 0 to turn off.
# Default: 0.2
# Range: 0.0 ~ 2.0
axe_speed_bonus = 0.2
#Install the Infinity Kit quest chapter into FTB Quests, if FTB Quests is installed.
#Example: true means first start adds an Infinity Kit chapter to the quest book.
#Set to false and the mod never touches the quest book at all.
#Only our own chapter files are ever written. Other chapters are left alone.
install_quests = true
#When the mod updates, update the Infinity Kit quest chapter to match the new mod version.
#Example: true means an older chapter is backed up into a timestamped folder
#inside config/ftbquests/quests/ first, then replaced with the new chapter.
#Set to false to keep your existing chapter exactly as it is, edits and all.
#Deleting the chapter still stays deleted either way.
update_quests = true
#Missy the follower: walking quest book and general guide.
#Example: true means /ik missy summon and her spawn egg work.
#Set to false to turn summoning her off. Existing Missys stay.
missy_enabled = true
#How far away Missy can be before she hurries to catch up, in blocks.
#Example: 3.0 means she follows close. Bigger means she hangs back more.
#Far enough away and she teleports to you, like a tamed wolf.
# Default: 3.0
# Range: 2.0 ~ 16.0
missy_follow_distance = 3.0
#How often Missy says idle lines on her own. Right-click chat always works.
#0 = silent unless clicked. 1 = now and then. 2 = chatty. 3 = very chatty.
#Example: missy_chattiness = 1
# Default: 1
# Range: 0 ~ 3
missy_chattiness = 1
#Missy shows what she says above her head for about 10 seconds,
#like a chat bubble, as well as in your own chat (only yours,
#never server chat). Example: true means bubbles on.
#Set to false for chat only. Her nameplate stays Missy either way.
missy_chat_bubbles = true
#How far away you can get before Missy teleports to catch up,
#in blocks. Works however you travelled: walking, flying,
#/tp, Waystones, portals. Example: 32.0 is a good default.
#She never teleports while sitting/staying.
# Default: 32.0
# Range: 8.0 ~ 256.0
missy_teleport_distance = 32.0
#How much health Missy has. Example: 150.0 is her normal tough-guide health.
#Lower it to test her death/respawn, raise it to make her harder to kill.
#Change it live with: /ik admin config missy_hp 150
#She keeps her current health percentage when this changes.
# Default: 150.0
# Range: 1.0 ~ 1000.0
missy_max_health = 50.0
#Old god mode, OFF by default since 0.5.3-beta: Missy takes damage
#like a normal pet, just with lots of health (see missy_max_health).
#Set to true only if you want her unhurtable again.
#Void and /kill still work either way.
#Note: this is a new setting name on purpose, so an old config with
#missy_invulnerable = true does not silently keep god mode on.
missy_invulnerable_opt_in = false
#Extra Infinity Kit debug lines in the game log (latest.log).
#Example: true means Missy summon/dismiss/death/teleport and config
#changes print a line starting with [InfinityKit debug].
#Set to false for a quiet log. Change it live with:
#/ik admin config debug_log true
debug_log = true

```
</details>

<details>
<summary><b>infinitykit-models-client.toml</b></summary>

```toml
[models]
	#Void Model Features engine: resource-pack 3D armour/item definitions render. Off = packs' definitions are ignored and armour renders vanilla.
	engine = true
	#Built-in demo definitions shipped in the jar (Infinity sets on vanilla materials + named toolbox items). Off = only definitions from enabled resource packs load. Needs engine on; reload resources (F3+T) after changing.
	demo = true

[quality]
	#Infinity Blade sword model quality. HIGH = 3D model. LOW = 2D texture blade, faster for weaker computers. Your screen only: other players keep their own setting. Switches live. Toggle in game: Controls > Infinity Kit > Toggle model quality. Default LOW on first install/new config, so weaker computers start fast; an existing saved choice is always respected.
	#Allowed Values: HIGH, LOW
	quality = "LOW"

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
