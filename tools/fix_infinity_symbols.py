#!/usr/bin/env python3
"""INF-001: replace ellipse-ring infinity badges (read as moustache/bow
in client screenshots) with a true lemniscate of Bernoulli: two full
loops crossing at centre, dense unrotated cubes, dark backing plaque,
proud of the plate. Chest + helmet chin, every armour definition."""
import glob, json, math, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ARM = os.path.join(ROOT, "src/main/resources/assets/voidmodel/voidmodel/armour")

def lemniscate(slot, part, cx, cy, z, a, cube, colour):
    pts, seen = [], set()
    for i in range(160):
        t = 2 * math.pi * i / 160
        d = 1 + math.sin(t) ** 2
        x = cx + a * math.cos(t) / d
        y = cy + a * math.sin(t) * math.cos(t) / d
        key = (round(x / (cube * 0.55)), round(y / (cube * 0.55)))
        if key in seen: continue
        seen.add(key)
        pts.append({"slot": slot, "part": part,
                    "from": [round(x - cube/2, 3), round(y - cube/2, 3), round(z - cube/2, 3)],
                    "to": [round(x + cube/2, 3), round(y + cube/2, 3), round(z + cube/2, 3)],
                    "color": colour, "emissive": True})
    return pts

def plaque(slot, part, cx, cy, z, w, h):
    # dark backing, stepped corners, behind the symbol
    out = []
    for ww, hh in ((w, h * 0.72), (w * 0.88, h)):
        out.append({"slot": slot, "part": part,
                    "from": [round(cx-ww/2,3), round(cy-hh/2,3), round(z-0.18,3)],
                    "to": [round(cx+ww/2,3), round(cy+hh/2,3), round(z+0.18,3)],
                    "color": "#14101F"})
    return out

def is_old(b, slot, cy, z):
    return (b["slot"] == slot and b.get("emissive")
            and b["color"] == "#F2C14E"
            and abs((b["from"][2]+b["to"][2])/2 - z) < 0.3
            and abs((b["from"][1]+b["to"][1])/2 - cy) < 1.3)

for path in sorted(glob.glob(os.path.join(ARM, "*.json"))):
    d = json.load(open(path))
    name = os.path.basename(path)
    colour = "#FF7A1A" if "lava" in name else "#F2C14E"
    before = len(d["boxes"])
    d["boxes"] = [b for b in d["boxes"]
                  if not is_old(b, "helmet", -0.45, -6.4)
                  and not is_old(b, "chestplate", 3.45, -4.95)]
    removed = before - len(d["boxes"])
    assert removed == 66, (name, removed)
    # chest: width 7.2, height ~3.6, proud z=-5.25 (pec front ~-4.5)
    d["boxes"] += plaque("chestplate", "body", 0, 3.5, -4.82, 7.9, 4.15)
    d["boxes"] += lemniscate("chestplate", "body", 0, 3.5, -5.25, 3.6, 0.58, colour)
    # helmet chin: width 3.8, height ~1.9, proud z=-6.6
    d["boxes"] += plaque("helmet", "head", 0, -0.45, -6.28, 4.35, 2.3)
    d["boxes"] += lemniscate("helmet", "head", 0, -0.45, -6.62, 1.9, 0.36, colour)
    json.dump(d, open(path, "w"), indent=1)
    print(name, "removed", removed, "boxes", len(d["boxes"]))
print("INF-001 symbols refixed")
