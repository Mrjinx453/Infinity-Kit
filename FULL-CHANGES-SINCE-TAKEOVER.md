# Infinity Kit — Full change & bug-fix list since DJ's Muse took over

Target: Minecraft 26.1.2 / NeoForge 26.1.2.130 / Java 25.
Current version: **0.4.6c-beta** (`infinitykit-0.4.6c-beta-mc26.1.2-neoforge.jar`).
Takeover point: v0.2.3a scan (17 Dec 2026). Dennis's own upstream work to v0.3.7a
(/fly, cookie Speed II, starter extras, weapon buffs, toolbox hotfixes) was merged,
never overwritten. This list covers DJ/Muse versions v0.3.0 → v0.4.6c-beta.
Honest testing note: compile/JSON/jar audits by Muse; client/server confirmation
is DJ/Dennis in game. Play-test ticks are never ticked by Muse.

## v0.3.0 — upgrades, gold lava immunity, repair toolbox
- Tier upgrades: soulbound kit item + 2 of next material, crafting grid or smithing
  (toolbox template, never consumed). Armour leather>chain>iron>gold>diamond>netherite;
  gear stone>iron>gold>diamond>netherite. Damage/enchants/soulbound preserved.
  Modded beyond-netherite steps via config `modded_upgrades`.
- Full gold-passed armour set: lava/fire damage cancelled, no burning, kept past gold.
  Combat wear still applies; gold repairs with ingots, not lava.
- Repair Toolbox item + recipe (6 planks sides, centre stick/iron/any wool).
  Grid repair: 1 material at half durability+, 2 near-broken. Shield: planks/log.
- Cookie + toolbox textures wired into jar. Plain-English tooltips.
- `/infinitykit give` + `/ik give`. Cookie recharge default fixed to 30s.

## v0.3.1 — cracked cookie
- Infinite Cookie shows cracked texture at 0 uses; full texture otherwise/recharged.
  Syncs on bite, recharge, give, inventory tick; old 0-use cookies fix themselves.
- Merged Dennis upstream 0.2.4 chainmail starter boots + 0.2.5 cracked-cookie work.
- Pushed to Mrjinx453/Infinity-Kit (commit 2212b75) + HANDOVER-0.3.1.md
  (3 PNG textures could not travel via text-only connector; in bundle zip).

## Dennis upstream merged (not Muse work, preserved)
- 0.3.5a toolbox stack/dupe hotfix; 0.3.6 stone tools→iron, cookie Speed II;
  0.3.7 smithing toolbox fix, repair toggles, upgrade repairs full, starter
  torches/lanterns, /fly, weapon +2 damage; 0.3.7a toolbox grid hotfix,
  `/ik give basic`, fly Slow Falling fade. Head ae61838.

## v0.4.0 — one jar: Kit + Void Model Features engine
- Combined Infinity Kit v0.3.7a + VMF 3D model engine + 3D armour definitions
  into ONE jar, one modid `infinitykit`. No duplicate 3D-Test armour items.
- Vanilla armour tiers render true 3D Infinity sets (burgundy/purple/gold,
  gold ∞ chest + chin, gems, pauldrons): leather/chain/copper/iron/gold/
  gold-Crown/diamond/netherite definitions in `assets/voidmodel/voidmodel/armour/`.
- Config `infinitykit-models-client.toml` (engine/demo toggles).
- JEI/REI/EMI recipe-viewer info pages, optional, no hard dependency.

## v0.4.1 — INF-001 infinity symbols refixed
- INF-001: chest ∞ read as moustache/bow. Replaced ellipse-ring symbols with true
  two-loop lemniscate ∞, dark backing plaque, proud of plate, chest + helmet chin,
  all tiers (netherite orange).

## v0.4.2 — Crown special tier + diamond remake
- Gold Crown design saved aside as SPECIAL tier: rename golden armour "Crown"
  for Crown design; archived `designs/SPECIAL-CROWN.md`.
- Diamond remade burgundy/red plate, purple trim/gems, gold ∞/accents.
  Tier order chain > iron > gold > diamond > netherite.

## v0.4.3-beta — INF-002 all armour 3D gone
- INF-002: all tiers flat vanilla. Root cause: v0.4.2 dropped `[[mixins]]`
  registration, model hook never started VMF. Registration restored.
- Infinity Kit version rules from here: version-number every iteration in
  filename, Beta while testing, v1.0 only when confirmed, hotfix letter a/b/c
  then bump number, never same filename different contents, label = filename.

## v0.4.4-beta — INF-003 armour stands only legs
- INF-003: stands showed only legs/base all tiers (not a Voidframe clash).
  Root cause: VMF hiding mixin hid flat armour on stands but render layer was
  never attached to ArmorStandRenderer. Layer attached; full 3D set on stands.

## INF-004 — CANCELLED (texture pack)
- Stand ∞ looked messed up; root cause was old demo texture pack overriding
  definitions. Pack purged. No patch. Do not reintroduce that pack.

## v0.4.5-beta — Dennis PDF fix/add list
- FIX-1: reliable no-burn visual + fire ticks every tick for full
  InfinGold/Infindia/Infinrite and gold-passed vanilla sets, cumulative.
- FIX-2: /fly fade message matches config (Slow Falling / Levitation).
- FIX-3: `/fly` toggle, `/fly on`, `/fly off`, `/fly status`, actionbar timer.
- FIX-4: all PNG textures guaranteed in source zip binary-intact.
- ADD-1: own armour Infinpain (chain starter, no leather start) > Infinron >
  InfinGold > Infindia > Infinrite. JEI search `inf`, buffed defence,
  durability 700/1200/1800/2500/4000, cumulative abilities/enchants via
  toolbox upgrades, maroon/purple/gold halo/∞ VMF look, stands included.
  Leather>chain upgrade tooltip: vanilla armour only.
- ADD-2: Infinity Shield (1500) > Infindia Shield (2500).
- ADD-3 deferred: paxel + tiered bows (keep version small/testable).

## v0.4.6-beta — Infinity Blade + High/Low quality
- Vanilla swords stone/copper/iron/gold/diamond/netherite render Infinity Blade:
  burgundy curved blade, gold ∞ guard, purple gem, tier edge colour.
  Same vanilla items — soulbound/toolbox/upgrades unaffected, no duplicate sword.
- Quality tick: HIGH = 3D model, LOW = 2D texture (weaker computers).
  Keybind Controls > Infinity Kit > Toggle model quality, or config
  `[quality]` in `infinitykit-models-client.toml`. Saved, switches live.
- Client-side only: your screen only; server friends keep their own setting.

## v0.4.6a-beta — INF-005 shield registration crash (hotfix)
- INF-005: server crashed on load, "Components not bound yet" in shieldProps
  during RegisterEvent (ItemStack built during registration).
- Fix: vanilla-style shield registration, `equippableUnswappable(OFFHAND)` +
  delayed BLOCKS_ATTACKS component (exact vanilla values) + BREAK_SOUND.
  Audit: no ItemStack during registration anywhere; build guard added.

## v0.4.6b-beta — INF-006 toolbox recipe parse (hotfix)
- INF-006: `repair_toolbox` recipe failed to parse — old `{"tag":...}`
  ingredient objects rejected by MC 26.1.2.
- Fix: string ingredients `"#minecraft:planks"`, `"minecraft:iron_ingot"`,
  `"minecraft:stick"`, `"#minecraft:wool"`. All 9 recipes audited; build guard.
- Model quality defaults LOW on first install/new config; saved choice respected.

## v0.4.6c-beta — INF-007 invisible armour stand (hotfix, current)
- INF-007: stand body invisible wearing claimed armour, armour floated.
  Root cause: stand body model extends armour-layer model, hide-flat-armour
  hid the stand itself. Fix: ArmorStandModel exempted, flat armour still hidden.
- Leather + copper Infinity armour definitions purged; vanilla look again.
  Copper Infinity Blade unchanged.

## Concept art (17 Dec 2026)
- `infinity-armour-concept-art.png` — 7-set lineup Chain/Iron/Gold/Diamond/
  Crown/Netherite/Infinity. sha256 2f9e743069c4e47705a63938dccd8fea3f1098aeb2c9a95c481bb22f05cfe6d4
- `infinity-display-concept-art.png` — Infinpain/Infinron/InfinGold/Infindia/
  Infinrite display with matching blades. sha256 f4f724276873a830a69f25650ada39dc1c30baf5f7a4b190c14ee794532ebb33
- Jar sha256: 995a4bb15f86c7735ac4a6ecf74a5e4ae5ed11e8f16ca3537a9951d5fe2ed473

## Bug log summary
- INF-001 ∞ moustache — Fixed v0.4.1. INF-002 all 3D gone — Fixed v0.4.3-beta.
- INF-003 stand legs only — Fixed v0.4.4-beta. INF-004 CANCELLED (texture pack).
- INF-005 shield crash — Fixed v0.4.6a-beta. INF-006 recipe parse — Fixed v0.4.6b-beta.
- INF-007 invisible stand — Fixed v0.4.6c-beta. Next: INF-008.
- All Fixed = shipped, pending DJ/Dennis client confirmation at exact spots.

## Known limits / deferred
- Paxel + tiered bows deferred. Breast-plate option design note only.
- Binary files (jar, PNG textures, concept art) cannot travel through the
  text-only GitHub connector snapshot; they ship in the bundle/source zips
  and need a manual GitHub Release upload or direct commit by Dennis/DJ.
  Hashes above verify exact files.
