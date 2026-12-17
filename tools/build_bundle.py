#!/usr/bin/env python3
import json,os,shutil,subprocess,sys,tomllib,zipfile,hashlib
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__))); HOME=os.path.expanduser("~")
JDK=os.path.join(HOME,".local/tools/jdk25"); DEPS=os.path.join(HOME,".local/neoforge-deps-26.1.2")
OUT=os.path.join(HOME,"workspace/your_files"); BUILD="/tmp/ik-build"; VER="0.4.0"
def run(c):
 r=subprocess.run(c,capture_output=True,text=True)
 if r.returncode: print(r.stdout);print(r.stderr,file=sys.stderr);raise SystemExit(1)
 return r.stdout
shutil.rmtree(BUILD,ignore_errors=True); classes=os.path.join(BUILD,"classes"); os.makedirs(classes)
srcs=[os.path.join(dp,f) for dp,_,fs in os.walk(os.path.join(ROOT,"src/main/java")) for f in sorted(fs) if f.endswith(".java")]
cp=os.pathsep.join([os.path.join(DEPS,"client-26.1.2.jar"),os.path.join(DEPS,"neoforge-universal.jar"),os.path.join(DEPS,"mc-libs","*"),os.path.join(DEPS,"nf-libs","*"),os.path.join(HOME,".local/deps","*"),os.path.join(HOME,".local/neoforge-deps/jei","*"),os.path.join(HOME,".local/neoforge-deps/rei","*")])
run([os.path.join(JDK,"bin/javac"),"-cp",cp,"-d",classes]+srcs)
# logic checks on tier table via source audit
tiers=open(os.path.join(ROOT,"src/main/java/uk/infinitesummergaming/infinitykit/KitTiers.java")).read()
assert tiers.count("s(Items.")==36, tiers.count("s(Items.")
for need in ["GOLDEN_HELMET","NETHERITE_PICKAXE","IRON_NUGGET","repairCost"]:
 assert need in tiers,need
nj=0
for dp,_,fs in os.walk(os.path.join(ROOT,"src")):
 for f in fs:
  if f.endswith(".json"): json.load(open(os.path.join(dp,f))); nj+=1
toml=tomllib.load(open(os.path.join(ROOT,"src/main/resources/META-INF/neoforge.mods.toml"),"rb"))
assert toml["mods"][0]["version"]==VER
for rel in ["assets/infinitykit/textures/item/infinite_cookie.png","assets/infinitykit/textures/item/infinite_cookie_cracked.png","assets/infinitykit/models/item/infinite_cookie_cracked.json","assets/infinitykit/textures/item/repair_toolbox.png",
 "assets/infinitykit/models/item/repair_toolbox.json","data/infinitykit/recipe/repair_toolbox.json",
 "data/infinitykit/recipe/kit_upgrade.json","data/infinitykit/recipe/kit_smithing_upgrade.json"]:
 assert os.path.isfile(os.path.join(ROOT,"src/main/resources",rel)),rel
os.makedirs(OUT,exist_ok=True)
jar=os.path.join(OUT,f"infinitykit-{VER}-mc26.1.2-neoforge.jar")
with zipfile.ZipFile(jar,"w",zipfile.ZIP_DEFLATED) as z:
 for dp,_,fs in os.walk(classes):
  for f in fs: z.write(os.path.join(dp,f),os.path.relpath(os.path.join(dp,f),classes))
 res=os.path.join(ROOT,"src/main/resources")
 for dp,_,fs in os.walk(res):
  for f in fs: z.write(os.path.join(dp,f),os.path.relpath(os.path.join(dp,f),res))
bundle=os.path.join(OUT,f"infinity-kit-{VER}.zip")
extras=[jar,os.path.join(OUT,"infinity-kit-0.4.0-quickstart.png"),os.path.join(OUT,"infinity-kit-0.4.0-preview.png")]
with zipfile.ZipFile(bundle,"w",zipfile.ZIP_DEFLATED) as z:
 for e in extras: z.write(e,os.path.basename(e))
 for dp,_,fs in os.walk(ROOT):
  if "/tools" in dp: continue
  for f in fs:
   full=os.path.join(dp,f); z.write(full,"source/"+os.path.relpath(full,ROOT))
for f in [jar,bundle]+extras[1:]:
 print(os.path.basename(f),os.path.getsize(f),hashlib.sha256(open(f,'rb').read()).hexdigest()[:12])
print("json",nj,"classes",sum(len(fs) for _,_,fs in os.walk(classes)))
