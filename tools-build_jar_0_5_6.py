#!/usr/bin/env python3
"""Assemble Infinity Kit 0.5.6 jar from 0.5.5-beta jar + recompiled classes.
Original textures drawn here; armour icons from armour-icons-v0.1-beta.
"""
import hashlib, io, json, pathlib, zipfile
from PIL import Image, ImageDraw

home = pathlib.Path.home()
repo = home / "workspace/projects/infinity-kit/repo-0.5.6"
src_jar = home / "workspace/your_files/infinitykit-0.5.5-beta-mc26.1.2-neoforge.jar"
out_jar = home / "workspace/your_files/infinitykit-0.5.6-mc26.1.2-neoforge.jar"
icons = home / "workspace/your_files/infinity-kit/armour-icons-v0.1-beta"

entries = {}
with zipfile.ZipFile(src_jar) as z:
    for name in z.namelist():
        entries[name] = z.read(name)

toml = entries["META-INF/neoforge.mods.toml"].decode()
assert 'version = "0.5.5-beta"' in toml
toml = toml.replace('version = "0.5.5-beta"', 'version = "0.5.6"')
toml = toml.replace("Missy the follower:",
    "0.5.6: tier hoes, one Infinity Hoe-Can (8 buckets, area 1/3/5/7/9 on Numpad 6, "
    "sneak-click toggles hoe/water), tier-name kit commands, equipped armour icons, "
    "one-tier shield with small centred infinity, bigger third-person / smaller "
    "first-person shield. Missy the follower:")
entries["META-INF/neoforge.mods.toml"] = toml.encode()

for p in (repo / "build/classes-0.5.6").rglob("*.class"):
    entries[str(p.relative_to(repo / "build/classes-0.5.6"))] = p.read_bytes()

TIERS = [
    ("infinpain", "Infinpain", "minecraft:cobblestone", (150, 150, 150)),
    ("infinron", "Infinron", "minecraft:iron_ingot", (216, 216, 216)),
    ("infin_gold", "InfinGold", "minecraft:gold_ingot", (250, 200, 60)),
    ("infindia", "Infindia", "minecraft:diamond", (90, 220, 220)),
    ("infinrite", "Infinrite", "minecraft:netherite_ingot", (90, 70, 80)),
]
BURGUNDY = (110, 25, 45, 255)
GOLD = (230, 180, 60, 255)
PURPLE = (150, 80, 220, 255)
DARK = (35, 25, 35, 255)

def png_bytes(img):
    buf = io.BytesIO(); img.save(buf, "PNG"); return buf.getvalue()

def hoe_texture(colour):
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    # diagonal handle bottom-left to top-right
    for i in range(20):
        x, y = 6 + i, 27 - i
        d.rectangle([x, y, x + 2, y + 2], fill=(120, 80, 45, 255))
        d.point((x, y), fill=(160, 110, 65, 255))
    # hoe blade: horizontal bar + downward tooth at top
    c = colour + (255,); dark = tuple(max(0, v - 60) for v in colour) + (255,)
    d.rectangle([16, 3, 29, 6], fill=c, outline=dark)
    d.rectangle([26, 6, 29, 12], fill=c, outline=dark)
    d.rectangle([18, 4, 27, 4], fill=(255, 255, 255, 160))
    # small purple infinity-ish gem on handle
    d.rectangle([13, 17, 15, 19], fill=PURPLE)
    return img

def hoe_can_texture():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    # can body burgundy with gold trim
    d.rectangle([7, 12, 22, 27], fill=BURGUNDY, outline=GOLD)
    d.rectangle([7, 12, 22, 14], fill=GOLD)
    d.rectangle([9, 18, 20, 24], fill=(70, 140, 200, 255))  # water window
    d.rectangle([9, 18, 20, 19], fill=(170, 220, 255, 255))
    # spout to the right with rose head
    d.polygon([(22, 20), (29, 14), (30, 16), (23, 24)], fill=(150, 150, 160, 255), outline=DARK)
    d.ellipse([27, 11, 31, 16], fill=GOLD, outline=DARK)
    for x, y in [(28, 18), (30, 20), (27, 21)]:
        d.point((x, y), fill=(120, 200, 255, 255))
    # handle on top
    d.arc([9, 4, 20, 15], 180, 360, fill=GOLD, width=2)
    # hoe blade on the back (left): bar + tooth
    d.rectangle([1, 6, 8, 9], fill=(216, 216, 216, 255), outline=DARK)
    d.rectangle([1, 9, 4, 15], fill=(216, 216, 216, 255), outline=DARK)
    d.rectangle([5, 9, 7, 20], fill=(120, 80, 45, 255))
    # small centred infinity on body
    d.ellipse([11, 20, 15, 24], outline=PURPLE, width=1)
    d.ellipse([15, 20, 19, 24], outline=PURPLE, width=1)
    return img

def shield_texture():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    # shield outline: flat top, curved sides to bottom point
    outline = [(6, 3), (25, 3), (25, 16), (21, 24), (16, 29), (10, 24), (6, 16)]
    d.polygon(outline, fill=BURGUNDY, outline=GOLD)
    inner = [(8, 5), (23, 5), (23, 15), (20, 22), (16, 26), (11, 22), (8, 15)]
    d.polygon(inner, outline=GOLD)
    # small infinity, centred only — not all over
    d.ellipse([11, 12, 16, 17], outline=PURPLE, width=2)
    d.ellipse([16, 12, 21, 17], outline=PURPLE, width=2)
    d.point((16, 14), fill=GOLD)
    return img

# Armour equipped icons (basic placeholders, one per piece/tier)
for tier, *_ in TIERS:
    for piece in ("helmet", "chestplate", "leggings", "boots"):
        src = icons / f"{tier}_{piece}.png"
        img = Image.open(src).convert("RGBA").resize((32, 32), Image.NEAREST)
        entries[f"assets/infinitykit/textures/item/{tier}_{piece}.png"] = png_bytes(img)

# Shield: one design, small centred infinity; both shield ids share it
shield = png_bytes(shield_texture())
entries["assets/infinitykit/textures/item/infinity_shield.png"] = shield
entries["assets/infinitykit/textures/item/infindia_shield.png"] = shield
shield_model = {
    "parent": "minecraft:item/generated",
    "textures": {"layer0": "infinitykit:item/infinity_shield"},
    "display": {
        # Massive/visible in third person (playing-card shield love),
        # smaller and offset in first person so it is not most of the screen.
        "thirdperson_righthand": {"rotation": [0, -90, 0], "translation": [0, 2, 0], "scale": [1.7, 1.7, 1.7]},
        "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [0, 2, 0], "scale": [1.7, 1.7, 1.7]},
        "firstperson_righthand": {"rotation": [0, -90, 0], "translation": [1.5, 0.5, 1.5], "scale": [0.62, 0.62, 0.62]},
        "firstperson_lefthand": {"rotation": [0, 90, 0], "translation": [1.5, 0.5, 1.5], "scale": [0.62, 0.62, 0.62]},
        "ground": {"translation": [0, 2, 0], "scale": [0.7, 0.7, 0.7]},
        "gui": {"scale": [1, 1, 1]},
        "fixed": {"rotation": [0, 180, 0], "scale": [1, 1, 1]},
    },
}
for name in ("infinity_shield", "infindia_shield"):
    entries[f"assets/infinitykit/models/item/{name}.json"] = json.dumps(shield_model).encode()

# Tier hoes + hoe-can resources
lang = json.loads(entries["assets/infinitykit/lang/en_us.json"])
for tier, label, material, colour in TIERS:
    entries[f"assets/infinitykit/textures/item/{tier}_hoe.png"] = png_bytes(hoe_texture(colour))
    entries[f"assets/infinitykit/items/{tier}_hoe.json"] = json.dumps(
        {"model": {"type": "minecraft:model", "model": f"infinitykit:item/{tier}_hoe"}}).encode()
    model = json.loads(entries[f"assets/infinitykit/models/item/{tier}_shovel.json"])
    model["textures"]["layer0"] = f"infinitykit:item/{tier}_hoe"
    entries[f"assets/infinitykit/models/item/{tier}_hoe.json"] = json.dumps(model).encode()
    entries[f"data/infinitykit/recipe/{tier}_hoe.json"] = json.dumps({
        "type": "minecraft:crafting_shaped",
        "pattern": ["XX ", " S ", " S "],
        "key": {"X": material, "S": "minecraft:stick"},
        "result": {"id": f"infinitykit:{tier}_hoe", "count": 1},
    }).encode()
    lang[f"item.infinitykit.{tier}_hoe"] = f"{label} Hoe"

entries["assets/infinitykit/textures/item/infinity_hoe_can.png"] = png_bytes(hoe_can_texture())
entries["assets/infinitykit/items/infinity_hoe_can.json"] = json.dumps(
    {"model": {"type": "minecraft:model", "model": "infinitykit:item/infinity_hoe_can"}}).encode()
entries["assets/infinitykit/models/item/infinity_hoe_can.json"] = json.dumps({
    "parent": "minecraft:item/handheld",
    "textures": {"layer0": "infinitykit:item/infinity_hoe_can"},
}).encode()
entries["data/infinitykit/recipe/infinity_hoe_can.json"] = json.dumps({
    "type": "minecraft:crafting_shapeless",
    "ingredients": ["minecraft:iron_hoe", "minecraft:bucket", "minecraft:gold_ingot"],
    "result": {"id": "infinitykit:infinity_hoe_can", "count": 1},
}).encode()

lang.update({
    "item.infinitykit.infinity_hoe_can": "Infinity Hoe-Can",
    "item.infinitykit.infinity_hoe_can.use": "Hoe + watering can in one. Holds 8 buckets. Right-click water to refill.",
    "item.infinitykit.infinity_hoe_can.state": "Mode: %s | Area: %sx%s | Water: %s/8 buckets",
    "item.infinitykit.infinity_hoe_can.keys": "Sneak + right-click air: hoe/water mode. Numpad 6: change area (Controls > Infinity Kit).",
    "key.infinitykit.hoe_can_area": "Hoe-can: change watering/tilling area",
    "infinitykit.hoe_can.area": "Hoe-can area: %sx%s",
    "infinitykit.hoe_can.mode_water": "Hoe-can mode: WATER",
    "infinitykit.hoe_can.mode_hoe": "Hoe-can mode: HOE",
    "infinitykit.hoe_can.full": "Hoe-can full: 8 buckets",
    "infinitykit.hoe_can.empty": "Hoe-can is empty — right-click water to refill",
    "infinitykit.hoe_can.watered": "Watered: %s crop(s) helped, %s buckets left",
})
entries["assets/infinitykit/lang/en_us.json"] = json.dumps(lang, indent=1).encode()

# Tags + Apotheosis pins
def add_tag(path, values):
    data = json.loads(entries[path]) if path in entries else {"values": []}
    for v in values:
        if v not in data["values"]:
            data["values"].append(v)
    entries[path] = json.dumps(data, indent=1).encode()

hoes = [f"infinitykit:{t}_hoe" for t, *_ in TIERS]
add_tag("data/minecraft/tags/item/hoes.json", hoes)
add_tag("data/minecraft/tags/item/enchantable/mining.json", hoes)
add_tag("data/minecraft/tags/item/enchantable/durability.json", hoes + ["infinitykit:infinity_hoe_can"])
add_tag("data/apotheosis/tags/item/cannot_be_duplicated.json", hoes + ["infinitykit:infinity_hoe_can"])
apoth = json.loads(entries["data/apotheosis/data_maps/item/loot_category_overrides.json"])
for h in hoes:
    apoth["values"][h] = "apotheosis:breaker"
apoth["values"]["infinitykit:infinity_hoe_can"] = "apotheosis:none"
entries["data/apotheosis/data_maps/item/loot_category_overrides.json"] = json.dumps(apoth, indent=1).encode()

with zipfile.ZipFile(out_jar, "w", zipfile.ZIP_DEFLATED) as z:
    for name in sorted(entries):
        z.writestr(name, entries[name])
data = out_jar.read_bytes()
print(out_jar, len(data), "bytes", len(entries), "files")
print("sha256", hashlib.sha256(data).hexdigest())
