## 0.3.7a — toolbox grid hotfix, basic kit, fly fade (17 December 2026)

- Crafting-grid upgrade/repair no longer consumes the toolbox. Root cause: with exactly enough material, the crafted-event shrink made the recipe stop matching, vanilla returned the input stacks as remainders and shrank the toolbox away. Now the toolbox is restored after the take if its slot is empty (same shape as the smithing fix), shift-click safe, no dupe.
- `/ik give basic` now gives just cookie, torches, lanterns and toolbox. Chain is the full starter kit.
- /fly fade is Slow Falling by default. Config [commands] fly_fade_effect = "slow_falling" or "levitation", plain comments; fly_fade_levitation_seconds still sets how long.

## 0.3.7 — smithing fix, toggles, starter extras, /fly, weapon buff (17 December 2026)

- Smithing table no longer consumes the toolbox. Root cause: old grow+slot.set was capped back to stack 1 by the container, then vanilla shrank it away. Now toolbox copy is restored after the take; exactly 2 materials consumed, shift-click safe.
- Config [repairs] crafting_grid_repairs / smithing_upgrades, plain comments. Both off = vanilla anvil repair only.
- Upgrading repairs to full, every tier (damaged diamond -> netherite comes out full).
- Starter kit: 16 torches + 2 lanterns (config counts). Config extra_items "itemId|count" with commented-out example.
- /fly: 20 minutes flight (config), 1-minute warning, Levitation 30s fade for soft landing (config). Also /infinitykit fly.
- Weapons: swords and axes +2 attack damage, axes +0.2 attack speed (config). Applies on give/upgrade/repair/login stamp, never stacks.

## 0.3.6 — stone tools upgrade, cookie Speed II (17 December 2026)

- Stone axe/shovel/pickaxe/sword upgrade to iron with toolbox + 2 iron ingots (was iron nuggets, Dennis tested ingots and got no result).
- Cookie sprint is now a real Speed II effect: refreshes while sprinting with cookie in main hand, fades 5 seconds after switching away, no cooldown switching back. Config [cookie] sprint_speed_level / sprint_boost_seconds, plain comments.

## 0.3.5a — toolbox stack/dupe hotfix (17 December 2026)

- Toolbox kept via recipe remainder copy; grow trick removed (duped toolbox to stack of 2 on upgrade). Toolbox max stack 1, stacked toolbox rejected in grid. Shift-click safe, toolbox not consumed in repair/upgrade/smithing.

## 0.3.5 — give commands for every tier (17 December 2026)

- `/ik give basic|chain|iron|gold|diamond|netherite [player]` (also `/infinitykit give ...`): full kit at that tier for testing/replacement. Basic/chain = starter kit, iron = full iron, no lava immunity below gold.
- Includes 0.3.2–0.3.4 fixes: dupe fix, smithing toolbox template, lava no-burning, durability ladder, JEI info, upgrade needs toolbox (not consumed), netherite ingot repair, powdered-snow boots, sprint cookie, config Allthemodium example.

## 0.3.1
- Infinite Cookie shows cracked texture at 0 uses; full texture otherwise/after recharge.
- Merged upstream 0.2.4 chainmail boots in starter kit and 0.2.5 cracked-cookie work.

# Infinity Kit — Changelog

Newest entries first. The current plan and checklist are in [Infinity Kit Plan & Checklist](Infinity%20Kit%20Plan%20%26%20Checklist.md).

## 0.3.0 — upgrades, gold lava immunity, repair toolbox (17 December 2026)

Status: built, compile/audit verified, awaiting in-game test. Jar: `infinitykit-0.3.0-mc26.1.2-neoforge.jar`.

- Tier upgrades: soulbound kit item + 2 of next material in crafting grid (toolbox optional, returned) or smithing table (toolbox template). Armour leather>chain>iron>gold>diamond>netherite; other gear stone>iron (2 iron nuggets)>gold>diamond>netherite. Damage fraction, enchants and soulbound preserved. Modded steps beyond netherite via config `modded_upgrades` (from|material|to).
- Full armour set that passed through gold: lava/fire damage cancelled, no fire ticks, kept after upgrading past gold. Combat wear still applies; gold repairs with gold ingots, not lava.
- Repair Toolbox item (red box texture wired in, cookie texture wired in too): recipe 6 planks down both sides, centre stick/iron ingot/any wool. Grid repair 1 material at half durability or better, 2 near-broken (toolbox required for 2, returned). Shield repairs with planks/log. Plain tooltips explain costs.
- `/infinitykit give` and `/ik give` (self; gamemaster permission to give another player).
- Cookie recharge default corrected to 30s.

## 0.2.3a — cookie stack hotfix (17 December 2026)

Status: passed in-game and log test 17 Dec 2026 — cookie stays at one, zero stack-of-two warnings in latest.log (was 368 in 0.2.3). Jar: `infinitykit-0.2.3a-mc26.1.2-neoforge.jar`.

- Fixed infinite cookie eating creating an illegal stack of two, which spammed the log 368 times in the 0.2.3 test. Cookie now survives a bite as a stack of one; only a use is spent.
- No other gameplay changes. 0.2.3 repair test passed in game: stone tools with cobblestone, iron sword and chainmail with iron ingot, leather boots with leather, shield with planks and log. Cookie eating, uses, recharge and hunger fill also passed.
- Build verified: Gradle jar succeeded, metadata reports 0.2.3a, delivered jar matches build jar.

## 0.2.1 — cookie bread value (16 December 2026)

Status: small retry build completed successfully; awaiting Dennis’s in-game test. Jar: `infinitykit-0.2.1-mc26.1.2-neoforge.jar`.

### Changed

- Infinite cookie food value changed from vanilla cookie to bread, so each bite gives useful hunger and saturation.
- Version bumped to **0.2.1** in gradle properties, mod metadata, manifest and jar filename.
- No other gameplay features were added in this build. The 0.2.0 jar remains the known-good fallback.

### Verified before sending

- Gradle `jar` build succeeded using the cached Minecraft/NeoForge artifacts.
- Jar contents checked; metadata and manifest both report version 0.2.1.
- In-game eating/saturation still needs Dennis’s test.

## 16 December 2026 — support report

- Dennis submitted a Muse support/bug report about the locked Infinity Kit build.
- Bug ID: `1950408369664805`.
- Awaiting a response. No public tracking page for the Bug ID was found in the Muse help docs available to Missy.

## 0.2.0 — infinite cookie (16 December 2026)

Status: built and live-tested by Dennis on 16 December 2026 (see test entry at the end of this file). Version changed from 0.1.0 to **0.2.0** everywhere: gradle properties, mod metadata (`neoforge.mods.toml`), jar filename (`infinitykit-0.2.0-mc26.1.2-neoforge.jar`), plan & checklist, this changelog, and the projects index.

### Added

- Infinite cookie (`infinitykit:infinite_cookie`), using the vanilla cookie texture/model. Never fully eaten: 8 uses by default, eating spends a use instead of the item, and one use comes back every 60 seconds while it is in your inventory as shipped; Dennis then set `recharge_seconds = 30` in the config, tested that as the v1 setting, and 30 seconds is the default from now on.
- Vanilla cookie food value (nutrition 2, low saturation), deliberately not overpowered like infinite ham/steak in some packs.
- Tooltip shows uses remaining ("Uses: 5/8 — slowly refills") and a small bar under the item while it is refilling.
- Soulbound like the rest of the kit, so it stays through death. No Mending — it has no durability to mend.
- New players get it in the starting kit. Players who already received the 0.1.0 kit get one once on next login (separate persistent flag, no duplicates on relog).
- Config: `[cookie] uses` and `recharge_seconds` in `config/infinitykit-common.toml`.
- Also appears in the Food & Drinks creative tab.

### Verified before sending

- Gradle build succeeded; jar contents and metadata checked (version 0.2.0 in `neoforge.mods.toml` and the manifest).
- Headless dedicated server loaded Infinity Kit 0.2.0, reached Done, generated the config with the `[cookie]` section, and summoned the item in game ("Summoned new Infinite Cookie").
- Not yet gameplay-tested: eating/recharge feel, tooltip, and the existing-player hand-over need Dennis's in-game test.

## 0.1.0

Status: first in-game test passed 16 December 2026 — kit arrived on first join in a new single-player world (cheats off), armour equipped, shield in offhand, Mending on all kit items. Relog, death, drop/store and optional-item checks still to do.

### Added in the initial code

- One-time starter kit on a player’s first login with the mod installed.
- Iron sword and shield.
- Stone axe, shovel and pickaxe.
- Chainmail helmet, chestplate and leggings.
- Leather boots.
- Armour equipping, with the shield placed in the offhand where those slots are empty.
- Mending I on the kit items.
- Infinity Kit soulbound marker on the kit items.
- Soulbound kit items are kept through death instead of dropping.
- Normal dropping and storing of kit items remain allowed.
- Optional extra kit items can be listed by item ID in the common config.
- Missing or invalid optional items are skipped and logged instead of crashing.

### Not in 0.1.0 yet

- Material upgrades.
- Gold lava immunity.
- Repair toolbox.
- EMI/JEI integration.
- Extra kits.

## 16 December 2026

- Dennis tested 0.1.0 live in the clean profile: spawned in a jungle with the full kit, armour on, shield in offhand, Mending everywhere.
- New idea from the test: an "infinite cookie" — never fully eaten, about eight uses that slowly recharge, deliberately not overpowered like infinite ham/steak in some packs.

## 15 December 2026

### Project setup

- Chose **Infinity Kit** as the mod name, with **IK** as a possible short name.
- Set the target to Minecraft **26.1.2**, NeoForge **26.1.2.130** and Java **25**.
- Dennis created the clean **The Infinity Kit** test profile.
- Added JEI and Jade to the test profile; JEI also brought in MezzConfig.
- Confirmed the clean profile launches and generated a test world.
- Decided to build and test outside ATM11, from the ground up.
- Started keeping the plan/checklist and changelog as separate documents.

### Design decisions

- The kit is given on first join only, not on every respawn.
- The kit is personal and upgradeable, giving the player a reason to keep improving it.
- Soulbound gear stays with the player through death.
- Soulbound does not block dropping or storing gear.
- Optional items from other mods are included only if that mod is present; otherwise they are ignored safely.
- An optional debug list of ignored items is planned.
- The upgrade path starts with vanilla materials and should extend to modded materials in packs such as ATM and EVO 2.
- Gold should be genuinely useful. A full gold armour set will make the player and gear lava-immune, allowing the player to swim in lava without burning.
- Lava will not damage the gold set’s durability, although normal combat wear still applies.
- Gold gear will be repaired with ingots, not by lava.
- A repair toolbox is planned for crafting-grid repairs using an item’s matching material.
- Repair costs are planned at one ingot from half durability to full, and two ingots from 1 HP to full.
- The repair toolbox visual direction is an old-fashioned red metal workman’s toolbox with a black handle and silver latches.
- EMI and JEI integration are planned to explain the systems in-game.
- Tooltips may appear on any items, with extra information where relevant.
- Two basic kits are planned to start with; the second is still undecided.
- Ranger and creature-handler kits/variants are planned for later.
- Pet protection is planned, such as damage immunity or substantially more HP, after Dennis lost three wolves in three days to creeper AoE damage.
- Upgrades should be cumulative: gold's lava immunity is kept when upgrading onward to diamond, netherite, and beyond, with the armour collecting abilities as new materials are smashed into it. A custom Infinity Kit armour set may be needed to track material tier and unlocked abilities.
- Built and verified the first Infinity Kit 0.1.0 test jar for Minecraft 26.1.2 / NeoForge 26.1.2.130. Clean build and headless server startup passed; Dennis's in-game test is next.

## 16 December 2026 — 0.2.0 live test

- Dennis tested 0.2.0 live: cookie arrived with Infinity Kit tooltip, soulbound death test passed at midnight on hard, cookie eaten three times and recharged at 30 seconds (config).
- Feedback: cookie needs bread-level food value; purple/black missing-texture particle on last bite.
- Requested for 0.3.0: main-hand sprint perk, simple crafting-grid repairs (shield = planks/log), makeshift leaf bed (10 uses, configurable), test commands (double-confirm kit reset, god/fly/heal/feed/hungry), two homes (home/mine), death chest for non-kit items, /back with private clickable coordinates whisper, later map-mod death waypoints and a backpack with optional Curios support.
