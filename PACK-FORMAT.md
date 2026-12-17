# VMF Pack Format v1 (Void Model Features + Void Texture Features)

Original format. Resource packs define true-3D armour; the VMF mod renders it.
No EMF/ETF/GeckoLib code, assets or format files are used — techniques only
(see RESEARCH.md for lessons and licences).

## Where files go

```
your-pack.zip
  pack.mcmeta
  assets/<your-namespace>/voidmodel/armour/<set-name>.json
  assets/<your-namespace>/textures/...png
```

Enable the pack in Options → Resource Packs. **F3+T** reloads definitions.
Broken JSON is logged and skipped — it never crashes the game. If two packs
define the same file path, the higher-priority pack wins.

## Definition file

```json
{
  "format": 1,
  "items": {
    "helmet": "minecraft:golden_helmet",
    "chestplate": "minecraft:golden_chestplate",
    "leggings": "minecraft:golden_leggings",
    "boots": "minecraft:golden_boots"
  },
  "texture": "yourns:textures/panel.png",
  "emissive_texture": "yourns:textures/panel_emissive.png",
  "texture_variants": ["yourns:textures/panel_a.png",
                       "yourns:textures/panel_b.png"],
  "boxes": [ ... ]
}
```

- `items` — which existing items this set claims, per slot. Any item id
  works (vanilla or another mod's). Claimed pieces render 3D; everything
  else stays vanilla. If 3D Test is installed and a pack claims its
  Infinity pieces, VMF renders them and 3D Test skips its own model —
  never double-rendered.
- `texture` — base texture every box samples (tinted by box `color`).
- `emissive_texture` — texture for `"emissive": true` boxes; drawn full-bright.
- `texture_variants` (VTF) — optional list; each wearer gets one variant,
  seed-stable (players: entity id), so it does not flicker between frames.

## Boxes

```json
{"slot": "chestplate", "part": "body",
 "from": [-4.5, 0.2, -3.5], "to": [4.5, 6.8, -2.7],
 "color": "#7A1E2B", "emissive": false,
 "rotation": [0, 0, 14], "uv": [0, 0, 1, 1],
 "animation": {"type": "bob", "axis": "y", "speed": 1.0,
               "amplitude": 0.5, "phase": 0.0}}
```

- `slot`: `helmet | chestplate | leggings | boots` — which worn piece the
  box belongs to. Only boxes for worn, claimed pieces draw.
- `part`: `head | body | right_arm | left_arm | right_leg | left_leg` —
  the body part the box is rigged to; it follows every vanilla animation.
- `from`/`to`: model pixels in part-local space, front = **-Z**, y down.
  Vanilla part origins: head x[-4,4] y[-8,0] z[-4,4]; body x[-4,4]
  y[0,12] z[-2,2]; right arm x[-3,1] y[-2,10] z[-2,2] (left mirrored);
  legs x[-2,2] y[0,12] z[-2,2]. Make shells slightly larger than the part
  so skin never clips. Same geometry serves Steve and Alex (slim arms are
  inside the shell).
- `color`: `#RRGGBB` tint over the texture. Face shading is automatic.
- `emissive`: full-bright, uses `emissive_texture`.
- `rotation`: degrees around the box centre, `[x, y, z]`.
- `uv`: `[u0, v0, u1, v1]` in 0..1 texture space, same rect every face.
- `animation` (optional): `type` = `bob` (translate, amplitude in pixels),
  `sway` (rotate, amplitude in degrees) or `spin` (continuous rotate,
  speed = degrees/second); `axis` = `x|y|z`; `speed` cycles/second for
  bob/sway; `phase` in cycles. Driven by entity age — deterministic,
  no packets, other players see the same motion.
- Max 1024 boxes per definition; coordinates beyond ±64 are rejected.

Extra definition fields (v0.2):
- `"match": {"name_contains": "Crown"}` — CIT-style: only stacks whose
  custom name contains the text match; name-matched definitions outrank
  plain ones. `"priority": 10` breaks remaining ties (higher wins).
- `"texture_frames": [...]` + `"frame_time_ticks": 16` — animated
  texture cycling by entity age (Animatica-style).
- `"emissive_blink": {"period_ticks": 60, "duty": 0.75}` — emissive
  boxes blink on/off deterministically (ETF-style).
- Connected pieces: a box with `"slot": "chestplate+leggings"` draws
  only when every listed piece is worn and claimed (Continuity-style
  continuity between pieces; connected *blocks* are roadmap).

Held items (CIT-style): `assets/<ns>/voidmodel/item/<name>.json` with
`{"item": "minecraft:chest", "match": {"name_contains":
"Infinity Toolbox"}, "texture": ..., "boxes": [...]}` — boxes are
item-local pixels drawn in hand around the vanilla item. Demo:
rename a chest "Infinity Toolbox", trapped chest/shulker "Toolbox".

Covered skin and the flat vanilla armour layer are hidden for claimed
pieces (no clipping). Humanoid mobs that wear armour (zombie, skeleton,
piglin families…) get the same treatment.

## Honest v0.1 limits / roadmap to parity

| Feature | v0.1 core | Later |
|---|---|---|
| 3D armour from packs (players + humanoid mobs) | ✅ | — |
| Emissive layers, seed-stable variants | ✅ | random entity textures for all mobs |
| Per-box bob/sway/spin animation | ✅ | keyframe clips + state triggers (walk/attack/hurt) |
| Custom models for whole entities | ❌ armour only | entity part replacement |
| Brand-new items/armour authored from data | ❌ claims existing items | data-driven item registry phase |
| Held-item 3D models from packs | ✅ in-hand CIT boxes | inventory/ground display contexts |
| Armour trims under 3D pieces | ❌ hidden (flat layer) | trim decal pass |
| First-person gauntlets | via 3D Test | native VMF |
| OptiFine/EMF format (.jem/.properties) import | ❌ own format only | converter tool, if licences allow |

## Demo pack

`void-model-features-demo-pack-0.2.1.zip` — gold armour becomes the
burgundy Infinity set in 3D, and (if 3D Test is installed) its Infinity
pieces render through VMF. Copy it as the starting point for your own set:
rename the namespace, change `items`, edit boxes, F3+T, look.
