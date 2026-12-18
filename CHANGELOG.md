# Infinity Kit — Changelog

Newest entries first. The current plan and checklist are in [PLAN.md](PLAN.md).

## 0.4.6c-beta — INF-007 armour stand invisible body fix (17 December 2026)
- INF-007: armour stand body was invisible wearing claimed armour (own Infinpain>Infinrite and vanilla tiers) — 3D armour/toolbox floated with no stand under it. Root cause: the stand's body model (ArmorStandModel) extends the armour-layer model (ArmorStandArmorModel), so VMF's hide-flat-armour mixin also set skipDraw on the stand's own head/body/arms/legs.
- Fix: VMF hides flat armour only, never the stand. applyVanillaVisibility now exempts ArmorStandModel (all parts forced draw) before any hiding; the separate armour-layer model still hides flat pieces under the 3D set, and player/mob skin-hiding is unchanged.
- Audit: build now fails if the ArmorStandModel exemption is missing or moved after the skipDraw hiding.
- Leather + copper Infinity armour purged (DJ): infinity_leather/infinity_royal VMF definitions deleted, leather and copper armour render vanilla again on player and stands. Shared panel textures stay (other sets use them); copper Infinity Blade unchanged.
- Everything else from 0.4.6b-beta unchanged (INF-006 recipe fix, quality defaults LOW, INF-005 shield fix, Infinity Blade High=3D/Low=2D, own armour, fly status, no-burn gold+).
- Compile/JSON/jar audit; client untested by Muse — DJ/DARK confirm stand body visible with own + vanilla-tier armour, flat armour still hidden under 3D set. Play-test ticks not ticked by Muse. Next bug ID INF-008.

## 0.4.6b-beta — INF-006 toolbox recipe parse fix (17 December 2026)
- INF-006: server logged "Couldn't parse data file 'infinitykit:repair_toolbox'" — key P used old {"tag":"minecraft:planks"} ingredient object, which MC 26.1.2 no longer accepts, so the toolbox recipe failed to load (not craftable / missing in JEI).
- Fix: MC 26.1.2 string ingredient format — "#minecraft:planks", "minecraft:iron_ingot", "minecraft:stick", "#minecraft:wool". Pattern/result unchanged: 6 planks sides, centre stick/iron/any wool.
- Audit: every recipe ingredient checked (toolbox, Infinpain armour x4, Infinity Shield, custom kit repair/upgrade/smithing) — toolbox was the only old-format ingredient; build now fails if an ingredient is not a string/array-of-strings or a "#tag"/item string is malformed.
- Model quality now defaults to LOW (2D texture blade) on first install / new config, so weaker computers start fast; an existing saved High/Low choice in infinitykit-models-client.toml is respected and never overwritten. Toggle any time in Controls > Infinity Kit > Toggle model quality.
- Everything else from 0.4.6a-beta unchanged (INF-005 shield fix, Infinity Blade High=3D/Low=2D quality, own armour, fly status, no-burn gold+).
- Compile/JSON/recipe-format/jar audit; client/server untested by Muse — DJ/DARK confirm no recipe parse error, toolbox crafts and shows in JEI. Play-test ticks not ticked by Muse.

## 0.4.6a-beta — INF-005 shield registration crash fix (17 December 2026)
- INF-005: server crashed on load in 0.4.6-beta, "Components not bound yet" at InfinityKit.shieldProps during RegisterEvent. Root cause: shield registration built a vanilla shield ItemStack (Items.SHIELD.getDefaultInstance()) to copy its BLOCKS_ATTACKS/EQUIPPABLE components, but item components are not bound yet while RegisterEvent runs.
- Fix: shields now register exactly like vanilla — equippableUnswappable(OFFHAND) for EQUIPPABLE, and BLOCKS_ATTACKS as a delayed component built with the registry lookup (exact vanilla shield values: 0.25s block delay, 90-degree full block, item-damage threshold 3/base 1/factor 1, bypassed-by-shield damage tag, shield block/break sounds), plus BREAK_SOUND. Infinity Shield 1500 / Infindia Shield 2500 durability unchanged. No ItemStack is created during registration anywhere.
- Audit: every registerItem path checked (toolbox, cookie, 20 armour pieces via humanoidArmor, both shields) — shieldProps was the only getDefaultInstance/ItemStack-during-register; build now fails if getDefaultInstance reappears in mod sources.
- Everything else from 0.4.6-beta unchanged (Infinity Blade High=3D/Low=2D quality, own armour, fly status, no-burn gold+).
- Compile/JSON/jar audit + headless attempt; client/server start untested by Muse — DJ/DARK confirm server starts and shield blocks. Play-test ticks not ticked by Muse.

## 0.4.6-beta — Infinity Blade swords + High/Low quality (17 December 2026)
- Merged Infinity Sword Test into Infinity Kit (one jar; purge the separate infinity-sword-test jar). Vanilla swords stone/copper/iron/gold/diamond/netherite now render as the Infinity Blade: burgundy curved blade, gold infinity guard, purple gem, tier edge colour. Same vanilla sword items, so soulbound/toolbox repair/upgrades are unaffected; no duplicate sword item.
- Quality tick: HIGH = 3D Infinity Blade model, LOW = 2D texture blade (faster for weaker computers). Toggle live with the keybind Controls > Infinity Kit > Toggle model quality (unbound by default), or edit [quality] in config/infinitykit-models-client.toml. Setting is saved and remembered after restart.
- Client-side only: quality changes your screen only. On a server, friends keep their own High/Low setting; the server is unaffected.
- Sword tooltips show current quality. Everything from 0.4.5-beta (own Infinpain>Infinrite armour, shields, fly status, no-burn gold+) unchanged.
- Client untested by Muse; compile/JSON/jar audit only. DJ/DARK confirm exact spots; play-test ticks not ticked by Muse.

## 0.4.5-beta — DARK PDF fix/add list (17 December 2026)
Patch notes vs v0.4.4-beta:
- ALREADY PRESENT in v0.4.4-beta: gold+ lava/fire damage cancelled + fire ticks cleared on damage/tick (visual still reported, see FIX-1); /fly timed flight + Slow Falling/Levitation config fade; cookie/toolbox PNGs in local jar + bundle source; armour-stand 3D layer (INF-003); vanilla-tier upgrades/repair/toolbox/soulbound/cookie/starter extras; VMF 3D definitions for vanilla tiers + Crown special.
- MISSING in v0.4.4-beta, added here: reliable no-burn visual (FIX-1), fade message matching config (FIX-2), /fly on/off/status + timer (FIX-3), own InfinityKit armour tiers + shield (ADD-1/2), PNG textures guaranteed in source zip (FIX-4 route, textures ship in the bundle).
- DEFERRED (ADD-3, keep version small/testable): paxel + tiered bows. Not silently dropped; next version candidate.
- FIX-5 / INF-004: CANCELLED, texture-pack root cause. Own armour VMF definitions added for stands; verify without pack. Do not reintroduce pack.
- FIX-1: full InfinGold/Infindia/Infinrite (and gold-passed vanilla) set clears fire visual+ticks every tick, cumulative diamond/netherite.
- FIX-2: fly on/ended messages name configured fade (Slow Falling default / Levitation).
- FIX-3: /fly toggle, /fly on, /fly off (fade), /fly status, actionbar timer each second.
- ADD-1: own armour Infinpain(chain starter, no leather start) > Infinron > InfinGold > Infindia > Infinrite, JEI search "inf", buffed defence, durability 700/1200/1800/2500/4000, cumulative abilities/enchants via toolbox upgrades, maroon/purple/gold halo/infinity VMF look. Leather>chain tooltip: vanilla only.
- ADD-2: Infinity Shield 1500 > Infindia Shield 2500 (toolbox + diamond), JEI/repair.
- FIX-4: source zip includes all PNG textures binary-intact; repo/Actions route needs the PNGs committed directly.
- Client untested. Compile/JSON/jar audit only. DARK/DJ confirm exact spots; play-test ticks not ticked by Muse.

## 0.4.4-beta — INF-003 armour stand 3D layer (17 December 2026)
- INF-003: armour stands showed only legs/base in all tiers. Root cause: VMF hid flat armour on stands but the render layer was never attached to ArmorStandRenderer. Layer attached; full 3D set now shows on stands.
- INF-004 cancelled: stand infinity symbol looked messed up because of the old demo texture pack, not the mod. Do not reintroduce that pack.

## 0.4.3-beta — INF-002 mixins restored (17 December 2026)
- INF-002: all armour tiers rendered flat vanilla. Root cause: 0.4.2 dropped the `[[mixins]]` registration, so the model hook never started VMF. Registration restored, 3D armour back.
- Version rules adopted from here: version-number every iteration in the filename, Beta while testing, v1.0 only when confirmed working, hotfix letter a/b/c then bump the number, never the same filename with different contents, label matches filename.

## 0.4.2 — Crown special tier + diamond remake (17 December 2026)
- Gold Crown design saved aside as a SPECIAL tier: rename golden armour "Crown" for the Crown design (archived in `designs/SPECIAL-CROWN.md`).
- Diamond set remade: burgundy/red plate, purple trim/gems, gold infinity symbol/accents.
- Tier order chain > iron > gold > diamond > netherite. Tested in multiplayer against 0.3.7a, connected with no crash.

## 0.4.1 — INF-001 infinity symbols refixed (17 December 2026)
- INF-001: chest infinity symbol read as a moustache/bow. Replaced ellipse-ring symbols with a true two-loop lemniscate, dark backing plaque, proud of the plate, on chest and helmet chin, all tiers (netherite orange).

## 0.4.0 — VMF 3D engine merged, one jar (17 December 2026)
- Combined Infinity Kit 0.3.7a + VMF (Void Model Features) 3D model engine + 3D armour definitions into ONE jar, one modid `infinitykit`. No duplicate 3D-test armour items.
- Vanilla armour tiers render as true 3D Infinity sets (burgundy/purple/gold, gold infinity chest + chin, gems, pauldrons).
- Config `infinitykit-models-client.toml` for engine/model toggles.
- JEI/REI/EMI recipe-viewer info pages, optional, no hard dependency.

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
- Stone axe/shovel/pickaxe/sword upgrade to iron with toolbox + 2 iron ingots (was iron nuggets, DARK tested ingots and got no result).
- Cookie sprint is now a real Speed II effect: refreshes while sprinting with cookie in main hand, fades 5 seconds after switching away, no cooldown switching back. Config [cookie] sprint_speed_level / sprint_boost_seconds, plain comments.

## 0.3.5a — toolbox stack/dupe hotfix (17 December 2026)
- Toolbox kept via recipe remainder copy; grow trick removed (duped toolbox to stack of 2 on upgrade). Toolbox max stack 1, stacked toolbox rejected in grid. Shift-click safe, toolbox not consumed in repair/upgrade/smithing.

## 0.3.5 — give commands for every tier (17 December 2026)
- `/ik give basic|chain|iron|gold|diamond|netherite [player]` (also `/infinitykit give ...`): full kit at that tier for testing/replacement. Basic/chain = starter kit, iron = full iron, no lava immunity below gold.
- Includes 0.3.2–0.3.4 fixes: dupe fix, smithing toolbox template, lava no-burning, durability ladder, JEI info, upgrade needs toolbox (not consumed), netherite ingot repair, powdered-snow boots, sprint cookie, config Allthemodium example.

## 0.3.1
- Infinite Cookie shows cracked texture at 0 uses; full texture otherwise/after recharge.
- Merged upstream 0.2.4 chainmail boots in starter kit and 0.2.5 cracked-cookie work.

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
Status: small retry build completed successfully; awaiting DARK's in-game test. Jar: `infinitykit-0.2.1-mc26.1.2-neoforge.jar`.

### Changed

- Infinite cookie food value changed from vanilla cookie to bread, so each bite gives useful hunger and saturation.
- Version bumped to **0.2.1** in gradle properties, mod metadata, manifest and jar filename.
- No other gameplay features were added in this build. The 0.2.0 jar remains the known-good fallback.

### Verified before sending

- Gradle `jar` build succeeded using the cached Minecraft/NeoForge artifacts.
- Jar contents checked; metadata and manifest both report version 0.2.1.
- In-game eating/saturation still needs DARK's test.

## 16 December 2026 — support report
- DARK submitted a Muse support/bug report about the locked Infinity Kit build.
- Bug ID: `1950408369664805`.
- Awaiting a response. No public tracking page for the Bug ID was found in the Muse help docs available to Missy.

## 0.2.0 — infinite cookie (16 December 2026)
Status: built and live-tested by DARK on 16 December 2026 (see test entry at the end of this file). Version changed from 0.1.0 to **0.2.0** everywhere: gradle properties, mod metadata (`neoforge.mods.toml`), jar filename (`infinitykit-0.2.0-mc26.1.2-neoforge.jar`), plan & checklist, this changelog, and the projects index.

### Added

- Infinite cookie (`infinitykit:infinite_cookie`), using the vanilla cookie texture/model. Never fully eaten: 8 uses by default, eating spends a use instead of the item, and one use comes back every 60 seconds while it is in your inventory as shipped; DARK then set `recharge_seconds = 30` in the config, tested that as the v1 setting, and 30 seconds is the default from now on.
- Vanilla cookie food value (nutrition 2, low saturation), deliberately not overpowered like infinite ham/steak in some packs.
- Tooltip shows uses remaining ("Uses: 5/8 — slowly refills") and a small bar under the item while it is refilling.
- Soulbound like the rest of the kit, so it stays through death. No Mending — it has no durability to mend.
- New players get it in the starting kit. Players who already received the 0.1.0 kit get one once on next login (separate persistent flag, no duplicates on relog).
- Config: `[cookie] uses` and `recharge_seconds` in `config/infinitykit-common.toml`.
- Also appears in the Food & Drinks creative tab.

### Verified before sending

- Gradle build succeeded; jar contents and metadata checked (version 0.2.0 in `neoforge.mods.toml` and the manifest).
- Headless dedicated server loaded Infinity Kit 0.2.0, reached Done, generated the config with the `[cookie]` section, and summoned the item in game ("Summoned new Infinite Cookie").
- Not yet gameplay-tested: eating/recharge feel, tooltip, and the existing-player hand-over need DARK's in-game test.

## 16 December 2026 — 0.2.0 live test
- DARK tested 0.2.0 live: cookie arrived with Infinity Kit tooltip, soulbound death test passed at midnight on hard, cookie eaten three times and recharged at 30 seconds (config).
- Feedback: cookie needs bread-level food value; purple/black missing-texture particle on last bite.
- Requested for 0.3.0: main-hand sprint perk, simple crafting-grid repairs (shield = planks/log), makeshift leaf bed (10 uses, configurable), test commands (double-confirm kit reset, god/fly/heal/feed/hungry), two homes (home/mine), death chest for non-kit items, /back with private clickable coordinates whisper, later map-mod death waypoints and a backpack with optional Curios support.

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
- DARK tested 0.1.0 live in the clean profile: spawned in a jungle with the full kit, armour on, shield in offhand, Mending everywhere.
- New idea from the test: an "infinite cookie" — never fully eaten, about eight uses that slowly recharge, deliberately not overpowered like infinite ham/steak in some packs.

## 15 December 2026
### Project setup

- Chose **Infinity Kit** as the mod name, with **IK** as a possible short name.
- Set the target to Minecraft **26.1.2**, NeoForge **26.1.2.130** and Java **25**.
- DARK created the clean **The Infinity Kit** test profile.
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
- Pet protection is planned, such as damage immunity or substantially more HP, after DARK lost three wolves in three days to creeper AoE damage.
- Upgrades should be cumulative: gold's lava immunity is kept when upgrading onward to diamond, netherite, and beyond, with the armour collecting abilities as new materials are smashed into it. A custom Infinity Kit armour set may be needed to track material tier and unlocked abilities.
- Built and verified the first Infinity Kit 0.1.0 test jar for Minecraft 26.1.2 / NeoForge 26.1.2.130. Clean build and headless server startup passed; DARK's in-game test is next.

