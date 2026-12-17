# Infinity Kit — Plan & Checklist

Last updated: 16 December 2026

This is the living plan for the mod. The dated record of decisions and changes is in [Infinity Kit Changelog](Infinity%20Kit%20Changelog.md).

## Status

- The December 2026 build stop is temporarily fixed/bypassed, not necessarily cleared: work resumed in small versioned pieces and 0.2.3a passed in game and in the log on 17 December 2026.
- Support report Bug ID `1950408369664805` remains open for any follow-up; it is no longer treated as a blocker.

## Target setup

- Minecraft **26.1.2**
- NeoForge **26.1.2.130**
- Java **25**
- Clean test profile: **The Infinity Kit**
- Test mods: **JEI** and **Jade**
- Testing is outside ATM11, building from the ground up.

## Core idea

The kit you start with is the kit you keep and upgrade, rather than throw away.

- Given once on first join, not on every respawn.
- Personal to the player.
- Soulbound through death.
- Soulbound must not block normal dropping or storing.
- Upgradeable through vanilla and, later, modded materials.
- “IK” is a possible short name.

## Starting kit

- [x] Iron sword
- [x] Shield
- [x] Stone axe
- [x] Stone shovel
- [x] Stone pickaxe
- [x] Chainmail helmet
- [x] Chainmail chestplate
- [x] Chainmail leggings
- [x] Leather boots
- [x] Mending on the kit items for now
- [x] Infinite cookie (added in 0.2.0; soulbound, no Mending — it has no durability)

## Version 0.1.0 — first test build

### Code drafted

- [x] Give the kit once on first login.
- [x] Equip armour and put the shield in the offhand where those slots are empty.
- [x] Add Mending and the Infinity Kit soulbound marker to kit items.
- [x] Keep soulbound kit items through death.
- [x] Allow kit items to be dropped and stored normally.
- [x] Support optional extra kit items by item ID in the common config.
- [x] Skip and log optional items that are missing or invalid instead of crashing.

### Still to finish

- [x] Build the 0.1.0 jar successfully.
- [x] Dennis tests the jar in the clean profile (first spawn test passed 16 December 2026).
- [ ] Fix anything found during that first test.

### First-test checklist

- [x] The kit arrives on first join.
- [x] Armour is equipped and the shield is in the offhand.
- [x] Every kit item has Mending.
- [ ] Logging out and back in does not give a second kit.
- [x] Dying keeps the soulbound kit items (tested 16 December 2026; note armour returned in inventory/hotbar rather than re-equipped, and gear briefly vanished then came back).
- [ ] Kit items can still be dropped normally.
- [ ] Kit items can still be stored in a chest.
- [ ] A missing optional item is skipped without crashing.
- [ ] The optional-item skip is visible in the log.

## Version 0.2.0 — infinite cookie

- [x] Build the 0.2.0 jar successfully (version bumped from 0.1.0 in gradle properties, mod metadata, jar filename, plan, changelog and projects index).
- [x] Headless dedicated server loads Infinity Kit 0.2.0, generates the config with the `[cookie]` section, and `infinitykit:infinite_cookie` summons in game.
- [x] Dennis tests the 0.2.0 jar in the clean profile (live test 16 December 2026; see test results below).

## Later features

### Upgrades

- [x] Upgrade through vanilla materials (0.3.0, awaiting test), including iron, gold, diamond and netherite.
- [x] Make the upgrade path extensible (0.3.0 config) for modded materials in packs such as ATM and EVO 2.
- [ ] Continue progression beyond netherite where suitable modded materials exist.
- [ ] Decide the exact upgrade method and costs.
- [ ] Make upgrades cumulative: abilities unlocked at earlier material tiers are kept when upgrading further, rather than being replaced.
- [ ] Consider a custom Infinity Kit armour set that tracks its current material tier and collected abilities as new materials are smashed into the existing armour.

### Gold and lava

- [ ] Make gold genuinely useful, rather than a step to skip.
- [x] A full gold armour set (0.3.0, awaiting test) makes both the player and the gold gear lava-immune.
- [ ] The player can swim in lava without burning.
- [ ] Lava causes no durability damage to the gold set.
- [ ] Normal combat wear still applies.
- [ ] Repair uses ingots; lava does not repair the gear.
- [ ] Lava immunity is retained after upgrading beyond gold.

### Repair toolbox

- [x] Add a repair-kit item (0.3.0, awaiting test) based on an old-fashioned metal workman’s toolbox.
- [ ] Visual direction: cartoon-style red box, black handle and silver latches.
- [ ] Make it usable in the crafting grid to repair an item with its matching material.
- [ ] One ingot repairs from half durability to full.
- [ ] Two ingots repair from 1 HP to full.
- [ ] Keep repairs cheaper than crafting a replacement item.
- [ ] Decide the toolbox recipe.
- [ ] Decide whether the toolbox can also be placed as a block later.
- [ ] Dennis idea 17 Dec 2026: make it a repair and upgrade kit, both in one item — same toolbox repairs kit gear and upgrades it to the next material tier.
- Upgrade paths (Dennis, 17 Dec 2026): armour leather > chain > iron > gold > diamond > netherite; other gear leather > iron nugget > iron > gold > diamond > netherite. Each upgrade takes 2 of the next material, in smithing table OR crafting grid with the item to upgrade, maybe using the repair/upgrade kit.
- Repair/upgrade kit recipe: 6 any planks (# = any type) down both sides, centre column stick / iron ingot / any wool (# = any colour/type).

### Help and tooltips

- [ ] Add JEI integration explaining the mod’s systems.
- [ ] Add EMI integration explaining the mod’s systems.
- [ ] Tooltips may appear on any items, with extra information where relevant.
- [ ] Explain gold lava immunity in the relevant tooltips/help pages.

### More kits

- [ ] Decide and add the second basic kit.
- [ ] Add a ranger kit/variant later.
- [ ] Add a creature-handler kit/variant later.
- [ ] Add pet protection, such as damage immunity or substantially more HP, so tamed pets are not repeatedly lost to creeper AoE damage.

### Infinite cookie (idea from first test, 16 December 2026 — built in 0.2.0)

- [x] Add an "infinite cookie": a small food item that is never fully eaten, with a limited number of uses (Dennis suggested about eight) that slowly come back over time.
- [x] Keep it deliberately not overpowered, unlike infinite ham/steak items in some mod packs.
- [x] Decide exact hunger/saturation, uses, and recharge time: vanilla cookie food value (nutrition 2, low saturation), 8 uses, one use back every 30 seconds in the inventory (Dennis set and tested 30 in the config as the v1 setting; 30 is the default from now on — the shipped 0.2.0 jar defaulted to 60); uses and recharge seconds are in the common config under `[cookie]`.
- [x] Give it in the starting kit, and once to existing 0.1.0 kit owners on next login (separate persistent flag, no duplicates on relog).
- [x] Dennis tests the cookie in game (eat it, uses drop, item stays, uses refill).

### Creeper peace (idea, 16 December 2026)

- [ ] Optional ability to switch creepers off for the player: they still spawn, but ignore the player, do not creep up, and do not explode on them — essentially passive toward that player.
- [ ] Joke variant Dennis suggested: replace creepers with parrots.

### Optional modded items

- [ ] Include optional items only when their mod is present.
- [ ] Ignore missing optional items safely.
- [ ] Decide how the optional debug list of ignored items should be shown.

## Open decisions

- [ ] What is the second basic kit?
- [ ] Is “IK” the final short name?
- [ ] What are the exact upgrade steps and costs?
- [ ] How are modded upgrade materials defined?
- [ ] What is the repair toolbox recipe?
- [ ] Can the repair toolbox be placed as a block?
- [ ] How should ignored optional items be reported in debug mode?
- [ ] Should pet protection be full damage immunity, extra HP, AoE resistance, or a combination?

## Test results 16 December 2026 (0.2.0, live with Dennis)

- [x] Cookie arrived, tooltip "Never quite finished — slowly refills" with Infinity Kit branding; Dennis liked it — first custom item.
- [x] Soulbound death test passed: died at midnight on hard (creeper/skeletons), all kit gear and cookie stayed; armour took a little durability damage. Gear briefly vanished then came back, with armour in inventory/hotbar rather than re-equipped — worth smoothing out.
- [x] Cookie eaten three times, uses dropped, item stayed, recharge message appeared at 0 uses.
- [x] Cookie recharge set to 30 seconds in config by Dennis.
- [x] Cookie food value too low / no saturation felt — changed to bread value in 0.2.1; awaiting Dennis’s in-game test.
- [ ] Purple/black missing-texture flake particle on last bite of cookie eating animation — fix; Dennis suggested a cracked-cookie look while recharging.

## Version 0.3.0 — requested 16 December 2026

- [ ] Cookie: bread food value; fix eating particles; main-hand-only sprint perk (faster, no/limited hunger drain while holding, cannot fight with it; no offhand use), configurable.
- [ ] Simple repair first: kit item + matching ingot in normal crafting grid repairs it; shield repairs with planks or a log. Repair toolbox requirement comes later.
- [ ] Makeshift leaf bed: crafting-table recipe, two rows of leaves over a row of slabs; 10 uses, configurable; not infinite. Dennis first pictured stacked leaves/slabs, then simplified it: six leaves spread across the two rows and plain slabs along the bottom, no multi-item stacks per slot.
- [ ] Next after 0.2.3a hotfix test (Dennis, 17 Dec 2026): admin command `/infinitykit give` with `/ik give` as short alias to give the starter kit, to save world creation when testing, especially in the pack. One small piece only; other test commands later and separate: /god and /fly; /heal, /feed, /hungry.
- [ ] Homes (normal mod feature, not test-only): two homes, "home" and "mine" — set and teleport commands.
- [ ] Death chest: kit stays soulbound; non-kit items drop into a chest at death spot instead of scattering. Chest blast-proof/unbreakable but accessible, vanishes when empty or after 1 hour, no free chests.
- [ ] /back to death location; private whisper to the dead player only with printed coordinates and a clickable teleport link in chat.
- [ ] Later: death waypoint integration with Xaero's Map / JourneyMap / FTB Chunks death markers.
- [ ] Later, as its own version after the next jar (so any problems can be isolated to the backpack): backpack with Curios API support; Dennis's preferred design is its own locked slot on the character sheet, maybe above the shield, where the backpack stays put and opens with a key press. Research/mock-up first. Dennis always wants a backpack (and a sleeping bag) for the extra space, especially in modded Minecraft.
- [ ] Keep the infinite cookie a secret from Mister Smiles for now — Dennis wants it to turn up unannounced in his ATM10 world.
- [ ] 16 December 2026: Dennis loading ATM11 with Infinity Kit 0.2.0 installed to test it in the modpack.

## Extra notes 16 December 2026

- Backpack: Dennis always wants one (extra space, especially modded). Idea: its own slot on the character sheet, maybe above the shield slot; backpack locks in that slot and does not move; press a key to open it. Curios API support to research; backpack comes after 0.3.0 features.
- Leaf bed simplification option Dennis suggested: no multi-stacks — six leaves spread over two rows, plain slabs (or planks) along the bottom.
- [x] ATM11 test 16 December 2026: kit worked in the modpack. A grave mod swallowed the dropped items on death — that is the grave mod's intended behaviour, so fine; note for our own death-chest design to avoid double-handling when a grave mod is present.

## Build order agreed 16 December 2026
Missy picks the order, one small testable piece at a time,
Dennis tests before the next piece stacks on.
1. 0.2.1 cookie bread value - built, awaiting Dennis test
2. Repair (kit item + matching material in crafting grid;
   shield with planks or log)
3. Upgrade modules (kit grows iron -> gold -> diamond ->
   netherite, abilities cumulative)
Commands and other features after those earn their place.
Bug note from Mister Smiles, 16 December 2026: eating the
infinite cookie shows purple/black missing-texture particles.
Known from Dennis's 0.2.0 test too. Fix with repair piece.

Play-test update 16 December 2026 evening: Dennis tested
Infinity Kit 0.2.1 in The Infinity Pack alpha, world Kit Test.
Log shows 0.2.1 loaded, clean save back to main menu, no
Infinity Kit errors. Only known issue: purple/black cookie
eating particles (Mister Smiles bug report, already known).
0.2.1 is now tested, not awaiting play-test.

Leaf bed concept shown by Dennis 16 December 2026: wool-less
bed, not a sleeping bag (pack already has sleeping bag mod).
Screenshots: leaf-topped bed block, crafting grid with leaf
blocks across middle row and planks bottom left. Limited uses
planned, not infinite.
Order confirmed 16 December 2026: cookie texture 0.2.2 test,
then repairs, then leaf bed using Mister Smiles screenshots.
- Infinity Kit 0.2.2a test 16 Dec 2026: cookie eats (0 uses message shown), but eating particles still purple/black missing texture. Dennis: ignore for now, will fix with own textures later.
- Cookie recharge changed 17 Dec 2026: 1 use every 5 seconds (was 30), Mister Smiles feedback too slow/less useful. Existing config overrides default, set recharge_seconds = 5.

## Test checklist 0.2.3 repair
- [x] Damage iron sword, craft with 1 iron ingot: full repair, soulbound + Mending kept — passed 17 Dec 2026
- [x] Chainmail piece + iron ingot — passed 17 Dec 2026, all armour repaired fine, no issues
- [x] Stone tool + cobblestone — passed 17 Dec 2026, stone axe repaired 113/131 to full; stone shovel and stone pickaxe also repaired with cobblestone, one item at a time (not two at once)
- [x] Leather boots + leather — passed 17 Dec 2026
- [x] Shield + planks, and shield + log — both passed 17 Dec 2026
- [ ] Undamaged kit item + material: no recipe
- [ ] Non-kit iron sword + iron ingot: no recipe
- [x] Cookie: eat at full hunger, uses drop, 1 use back in 5s (config), hunger rises when hungry — passed 17 Dec 2026; earlier “hunger not draining” was hidden saturation not shown in vanilla, cookie not broken; second test confirmed eating properly and uses coming back as they should, now a helpful tool
- Hunger test vanilla: /effect give @s minecraft:hunger 30 10
- Damage offhand item on MC 26.1.2: /item modify entity @s weapon.offhand {function:"minecraft:set_damage",damage:0.5f} (26.1 uses `function`, not `type`)
- Log issue 17 Dec 2026 (0.2.3 latest.log): cookie stack-size warning repeated 368 times, game tried to create infinite cookie count 2 but max is 1. No crash. Repairs do not log, so in-game repair results stand. Hotfix 0.2.3a passed 17 Dec 2026: cookie stays at one in game and latest.log has zero stack-of-two warnings (was 368 in 0.2.3).
- 📌 Possible: mob-ignore plugin conversion (Dennis, 17 Dec 2026): friend made Dennis a plugin where switching it on gives a rank/in-game team; chosen mob types such as creepers then ignore the player and behave passive. Convert later.
- 📌 Possible: KubeJS recipe replacement (Dennis, 17 Dec 2026): replace vanilla iron sword crafting with Infinity sword so remaking it is possible if truly lost. Crafting recipe only, not loot. Also possible Infinity Pack quest-book emergency items category: emergency sapling, maybe 4 steak, and replace starter kit.
- 📌 Possible: universal tool repair (Dennis, 17 Dec 2026): maybe all tools/armour can repair in crafting grid with matching material, not only soulbound kit items. Repair material matches the item material where possible, e.g. steel sword repairs with steel. Optional modded materials must be ignored safely if that mod is not installed; use tags/config-style optional entries, never hard dependencies. Prefer common item tags (for example c:ingots/steel and tool/armour tags) over adding a library dependency; research Puzzle/Collective only if tags are not enough. Dennis: libraries as reference only; repair should work for any associated tool/armour made of material X, repaired with X. The Infinity Pack includes FTB Materials, which likely provides material consolidation/tags to reference when designing this. Needs material rules by tier and balance check; later version, after kit repair test.
- Repair design notes 17 Dec 2026: chainmail repair stays 1 iron ingot (not nuggets, simpler for players). Dennis noted kit sword mended itself via XP, helpful but makes repair testing harder; removing Mending is a possible later decision.
- 📌 Possible: own kit icons/textures (Dennis, 17 Dec 2026): make Infinity versions of sword, stone axe and other kit bits, overriding/simulating vanilla basics so kit gear looks distinct. Later, after core systems work.
- 📌 Possible: own Infinity armour set (Dennis, 17 Dec 2026): a custom armour set so the Infinity Kit is truly our own, not vanilla stand-ins; also the natural home for gold lava immunity. Design: base it on Missy's avatar uniform, same sort of colours — maroon base, purple accents, infinity motif. Tiers: starter = chainmail-equivalent (tier 1), then iron-equivalent, gold, diamond, netherite; leather tier skipped; each tier gets a tiny buff over the vanilla equivalent so Infinity armour is best at every stage. Dennis likes all three concept designs as tiered looks. Mapping (annotated picture, 17 Dec 2026): chainmail = dark chainmail/maroon sash/purple gems; iron = maroon plate/purple trim/big gold infinity; gold = maroon + heavy gold trim Iron Man-like, glowing lava boots; diamond = maroon uniform, purple shoulder pads; netherite = molten lava cracks. Middle mostly-gold royal concept pinned as future smithing template trim. Resource pack test: Infinity-Kit-v0.2.3a (one pack, version matches mod; armour + gold infinity-heart cookie) tested in game 17 Dec 2026, armour look marked good/fine by Dennis after viewing all sets. Keep as reference, bake into mod later as custom kit armour; cracked cookie at zero uses is mod switching work. Boots walk on powdered snow like leather boots at every tier. Pinned in the workshop checklist under Own kit icons & textures, with workshop notes.
- 📌 Possible: saturation display idea (Dennis, 17 Dec 2026): show hidden saturation automatically on HUD, since clean test instance has no saturation-display mod. Client-side overlay, own small version after repair test; config toggle likely. Dennis prefers golden carrot icons for saturation instead of little tiny meat chunks/outlines.
- Live test 17 Dec 2026: fresh world spawned birch biome beside oak forest. Dennis first thought cookie was not eating, then confirmed he can eat it: config 10 uses, uses dropped to 9, recharge comes back reasonably fast. Hunger restoration not yet visible/confirmed; testing with hunger effect next. Dennis then reported hunger not draining while running/with hunger effect and suspected the mod broke hunger. Code check 17 Dec: no hunger/exhaustion code in mod; cookie is nutrition 5, saturation modifier 0.6, alwaysEdible, so eating at full hunger likely filled hidden saturation, keeping visible hunger bars full until saturation drains.
