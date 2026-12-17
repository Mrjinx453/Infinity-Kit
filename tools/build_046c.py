#!/usr/bin/env python3
"""Infinity Kit 0.4.6c-beta hotfix build (INF-007 armour stand
invisible body fix): compile vs MC 26.1.2 + NeoForge jars, audit
JSON/TOML + sword quality + no-ItemStack-register audit,
preview/quickstart, jar + source zip + bundle zip.
Exact filenames; never reuse a shipped filename."""
import hashlib, json, math, os, shutil, subprocess, sys
import tomllib, zipfile
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HOME = os.path.expanduser("~")
JDK = os.path.join(HOME, ".local/tools/jdk25")
DEPS = os.path.join(HOME, ".local/neoforge-deps-26.1.2")
OUT = os.path.join(HOME, "workspace/your_files")
BUILD = "/tmp/ik-build-046c"
VER = "0.4.6c-beta"
JAR_NAME = f"infinitykit-{VER}-mc26.1.2-neoforge.jar"
BUNDLE_NAME = f"infinity-kit-{VER}.zip"
SOURCE_NAME = f"infinity-kit-{VER}-source.zip"
QS_NAME = f"infinity-kit-{VER}-quickstart.png"
PV_NAME = f"infinity-kit-{VER}-preview.png"

shutil.rmtree(BUILD, ignore_errors=True)
classes = os.path.join(BUILD, "classes")
os.makedirs(classes)
srcs = [os.path.join(dp, f)
        for dp, _, fs in os.walk(os.path.join(ROOT, "src/main/java"))
        for f in sorted(fs) if f.endswith(".java")]
cp = os.pathsep.join([
    os.path.join(DEPS, "client-26.1.2.jar"),
    os.path.join(DEPS, "neoforge-universal.jar"),
    os.path.join(DEPS, "mc-libs", "*"),
    os.path.join(DEPS, "nf-libs", "*"),
    os.path.join(HOME, ".local/deps", "*"),
    os.path.join(HOME, ".local/neoforge-deps/jei", "*"),
    os.path.join(HOME, ".local/neoforge-deps/rei", "*")])
r = subprocess.run([os.path.join(JDK, "bin/javac"), "-cp", cp,
                    "-d", classes] + srcs,
                   capture_output=True, text=True)
if r.returncode:
    print(r.stdout); print(r.stderr, file=sys.stderr)
    raise SystemExit("javac failed")
if r.stderr.strip():
    print("javac warnings:\n", r.stderr, file=sys.stderr)
nclass = sum(len(fs) for _, _, fs in os.walk(classes))

# JSON + TOML audit
nj = 0
for dp, _, fs in os.walk(os.path.join(ROOT, "src")):
    for f in fs:
        if f.endswith(".json"):
            json.load(open(os.path.join(dp, f))); nj += 1
toml = tomllib.load(open(os.path.join(
    ROOT, "src/main/resources/META-INF/neoforge.mods.toml"), "rb"))
assert toml["mods"][0]["version"] == VER, toml["mods"][0]["version"]
props = open(os.path.join(ROOT, "gradle.properties")).read()
assert f"mod_version={VER}" in props
mixins = [m["config"] for m in toml.get("mixins", [])]
assert mixins == ["voidmodel.mixins.json",
                  "infinitykit.mixins.json"], mixins

# INF-005 audit: no ItemStack/getDefaultInstance in any item
# registration path (components not bound during RegisterEvent).
ik = open(os.path.join(ROOT, "src/main/java/uk/"
    "infinitesummergaming/infinitykit/InfinityKit.java")).read()
assert "getDefaultInstance" not in ik
assert "delayedComponent(DataComponents.BLOCKS_ATTACKS" in ik
assert "equippableUnswappable(EquipmentSlot.OFFHAND)" in ik
for dp, _, fs in os.walk(os.path.join(ROOT, "src/main/java")):
    for f in fs:
        if f.endswith(".java"):
            assert "getDefaultInstance" not in open(
                os.path.join(dp, f)).read(), f

# Sword quality wiring audit: 6 vanilla swords, condition
# property infinitykit:quality_high, HIGH=3D LOW=2D, models
# + textures present, no leftover test namespace.
res = os.path.join(ROOT, "src/main/resources")
tiers = {"stone_sword": "stone", "copper_sword": "copper",
         "iron_sword": "iron", "golden_sword": "gold",
         "diamond_sword": "diamond",
         "netherite_sword": "netherite"}
for item, tier in tiers.items():
    d = json.load(open(os.path.join(
        res, f"assets/minecraft/items/{item}.json")))["model"]
    assert d["type"] == "minecraft:condition", item
    assert d["property"] == "infinitykit:quality_high", item
    assert d["on_true"]["model"] == \
        f"infinitykit:item/infinity_blade_3d_{tier}", item
    assert d["on_false"]["model"] == \
        f"infinitykit:item/infinity_blade_{tier}", item
    for rel in [f"assets/infinitykit/models/item/"
                f"infinity_blade_3d_{tier}.json",
                f"assets/infinitykit/models/item/"
                f"infinity_blade_{tier}.json",
                f"assets/infinitykit/textures/item/"
                f"infinity_blade_{tier}.png",
                f"assets/infinitykit/textures/item/"
                f"edge_{tier}.png"]:
        assert os.path.isfile(os.path.join(res, rel)), rel
for dp, _, fs in os.walk(res):
    for f in fs:
        if f.endswith((".json", ".toml")):
            assert "infinityswordtest" not in \
                open(os.path.join(dp, f)).read(), f
lang = json.load(open(os.path.join(
    res, "assets/infinitykit/lang/en_us.json")))
for k in ["key.infinitykit.toggle_quality",
          "infinitykit.quality.high", "infinitykit.quality.low",
          "infinitykit.quality.tooltip_high",
          "infinitykit.quality.tooltip_low"]:
    assert k in lang, k
assert "your screen only" in lang["infinitykit.quality.high"]

# INF-006 audit: MC 26.1.2 recipe ingredients are strings
# ("#ns:tag" or "ns:item") or arrays of strings; old
# {"tag":...}/{"item":...} objects fail to parse.
import re as _re
_ing = _re.compile(r"^#?[a-z0-9_.-]+:[a-z0-9_/.-]+$")
def _check_ing(v, where):
    if isinstance(v, str):
        assert _ing.match(v), (where, v)
    elif isinstance(v, list):
        assert v and all(isinstance(x, str) and _ing.match(x)
                         for x in v), (where, v)
    else:
        raise AssertionError(f"bad ingredient {where}: {v!r}")
_nrecipes = 0
for dp, _, fs in os.walk(os.path.join(res, "data")):
    if os.path.basename(dp) != "recipe":
        continue
    for f in fs:
        if not f.endswith(".json"):
            continue
        d = json.load(open(os.path.join(dp, f)))
        _nrecipes += 1
        for k, v in d.get("key", {}).items():
            _check_ing(v, f"{f} key {k}")
        for field in ("ingredient", "ingredients", "template",
                      "base", "addition"):
            if field in d:
                v = d[field]
                if isinstance(v, list) and v and \
                        isinstance(v[0], (dict, list)):
                    for i, x in enumerate(v):
                        _check_ing(x, f"{f} {field}[{i}]")
                else:
                    _check_ing(v, f"{f} {field}")
_tb = json.load(open(os.path.join(
    res, "data/infinitykit/recipe/repair_toolbox.json")))
assert _tb["key"] == {"P": "#minecraft:planks",
    "I": "minecraft:iron_ingot", "#": "minecraft:stick",
    "W": "#minecraft:wool"}, _tb["key"]
assert _tb["pattern"] == ["P#P", "PIP", "PWP"]
assert _tb["result"]["id"] == "infinitykit:repair_toolbox"
print(f"recipe ingredient audit OK ({_nrecipes} recipes)")

_cfg = open(os.path.join(ROOT, "src/main/java/dev/voidmodel/"
    "ModelModulesConfig.java")).read()
assert '.defineEnum("quality", Quality.LOW)' in _cfg
assert "Default LOW on first install" in _cfg
assert "existing saved choice" in _cfg
print("quality default LOW audit OK")

# INF-007 audit: VMF hides flat armour only, never the
# stand body. ArmorStandModel (body) must be exempted in
# applyVanillaVisibility before any skipDraw hiding; the
# armour-layer ArmorStandArmorModel still hides flat pieces.
_vmf = open(os.path.join(ROOT, "src/main/java/dev/voidmodel/"
    "client/VmfRenderLayer.java")).read()
assert "instanceof ArmorStandModel" in _vmf
assert "INF-007" in _vmf
_body = _vmf.split("applyVanillaVisibility")[1]
assert _body.index("instanceof ArmorStandModel") < \
    _body.index("model.head.skipDraw = head")
assert _body.count("skipDraw = false") >= 7
print("INF-007 stand-body exemption audit OK")

# Leather/copper purge audit: no VMF definition claims
# leather/copper armour (vanilla look); panel textures are
# shared by remaining sets and stay. Copper sword stays.
import glob as _glob
_defs = _glob.glob(os.path.join(res, "assets/voidmodel/"
    "voidmodel/armour/*.json"))
assert not any(n.endswith(("infinity_leather.json",
    "infinity_royal.json")) for n in _defs)
for _f in _defs:
    _items = json.load(open(_f)).get("items", {})
    for _id in _items.values():
        assert "leather_" not in _id and "copper_" not in _id, (_f, _id)
print(f"leather/copper armour purge audit OK ({len(_defs)} defs)")

# Preview: LOW 2D texture left, HIGH 3D front projection right
prev = Image.new("RGB", (1000, 560), (24, 18, 32))
dr = ImageDraw.Draw(prev)
try:
    font = ImageFont.truetype(
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 32)
    small = ImageFont.truetype(
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 22)
except OSError:
    font = small = ImageFont.load_default()
tex = Image.open(os.path.join(
    res, "assets/infinitykit/textures/item/"
         "infinity_blade_iron.png")).convert("RGBA")
big = tex.resize((380, 380), Image.NEAREST)
prev.paste(big, (50, 110), big)
dr.text((70, 35), "LOW = 2D texture", fill=(255, 255, 255),
        font=font)
dr.text((560, 35), "HIGH = 3D model", fill=(255, 215, 90),
        font=font)
model = json.load(open(os.path.join(
    res, "assets/infinitykit/models/item/"
         "infinity_blade_3d_iron.json")))
cols = {"burgundy": (140, 25, 55), "gold": (240, 190, 70),
        "purple": (170, 100, 240), "dark": (60, 40, 50),
        "edge": (225, 230, 240)}
for depth, shade in ((14, 0.55), (0, 1.0)):
    for e in model["elements"]:
        (x1, y1, _), (x2, y2, _) = e["from"], e["to"]
        cx, cy = e["rotation"]["origin"][:2]
        a = math.radians(e["rotation"]["angle"])
        pts = []
        for x, y in ((x1, y1), (x2, y1), (x2, y2), (x1, y2)):
            dx, dy = x - cx, y - cy
            rx = cx + dx * math.cos(a) - dy * math.sin(a)
            ry = cy + dx * math.sin(a) + dy * math.cos(a)
            pts.append((540 + rx * 24 + depth,
                        530 - ry * 24 - depth))
        name = [k for k, v in model["textures"].items()
                if "#" + k == e["faces"]["north"]["texture"]][0]
        c = tuple(int(v * shade) for v in cols[name])
        dr.polygon(pts, fill=c, outline=(20, 10, 20))
dr.text((50, 515), "Infinity Kit 0.4.6c-beta - quality is "
        "your screen only", fill=(200, 190, 220), font=small)
prev.save(os.path.join(OUT, PV_NAME))

qs = Image.new("RGB", (1000, 560), (24, 18, 32))
d2 = ImageDraw.Draw(qs)
lines = ["Infinity Kit 0.4.6c-beta", "",
         "1. Purge old infinitykit jar",
         "2. New jar -> mods/ server + client",
         "   (MC 26.1.2 NeoForge)",
         "3. Armour stand body visible again",
         "   (own + vanilla-tier armour)",
         "4. Flat armour still hidden under",
         "   the 3D set, toolbox in hand OK",
         "5. Leather + copper armour vanilla",
         "6. Quality defaults LOW (2D),",
         "   saved choice respected"]
for i, line in enumerate(lines):
    d2.text((50, 24 + i * 42), line,
            fill=(255, 215, 90) if i == 0 else (255, 255, 255),
            font=font)
qs.save(os.path.join(OUT, QS_NAME))

def zip_tree(zf, root, prefix=""):
    for dp, dirs, fs in os.walk(root):
        dirs[:] = [d for d in dirs if d not in
                   ("build", ".gradle", "__pycache__")]
        for f in sorted(fs):
            full = os.path.join(dp, f)
            zf.write(full, os.path.join(
                prefix, os.path.relpath(full, root)))

os.makedirs(OUT, exist_ok=True)
jar = os.path.join(OUT, JAR_NAME)
with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
    zip_tree(z, classes)
    zip_tree(z, res)
names = zipfile.ZipFile(jar).namelist()
for need in ["uk/infinitesummergaming/infinitykit/client/"
             "QualityToggle.class",
             "uk/infinitesummergaming/infinitykit/client/"
             "QualityHighProperty.class",
             "assets/minecraft/items/iron_sword.json",
             "assets/infinitykit/models/item/"
             "infinity_blade_3d_iron.json",
             "assets/infinitykit/textures/item/"
             "infinite_cookie.png",
             "META-INF/neoforge.mods.toml"]:
    assert need in names, need
assert sum("_3d_" in n and n.endswith(".json")
           for n in names) == 6
assert not any("infinityswordtest" in n for n in names)
jar_toml = tomllib.loads(zipfile.ZipFile(jar).read(
    "META-INF/neoforge.mods.toml").decode())
assert jar_toml["mods"][0]["version"] == VER

source_zip = os.path.join(OUT, SOURCE_NAME)
with zipfile.ZipFile(source_zip, "w",
                     zipfile.ZIP_DEFLATED) as z:
    zip_tree(z, ROOT)
snames = zipfile.ZipFile(source_zip).namelist()
assert any(n.endswith("textures/item/infinite_cookie.png")
           for n in snames)
assert any(n.endswith("textures/item/infinity_blade_iron.png")
           for n in snames)

bundle = os.path.join(OUT, BUNDLE_NAME)
with zipfile.ZipFile(bundle, "w", zipfile.ZIP_DEFLATED) as z:
    for name in (JAR_NAME, SOURCE_NAME, QS_NAME, PV_NAME):
        z.write(os.path.join(OUT, name), name)
    zip_tree(z, ROOT, "source")

for name in (BUNDLE_NAME, JAR_NAME, SOURCE_NAME, QS_NAME,
             PV_NAME):
    p = os.path.join(OUT, name)
    print(name, os.path.getsize(p), "sha256",
          hashlib.sha256(open(p, "rb").read()).hexdigest())
print(f"sources={len(srcs)} classes={nclass} json={nj} "
      f"jar_entries={len(names)} audit OK")
