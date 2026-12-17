# Infinity Kit v0.4.0 handover (friend + friend's AI scan)

One jar, one modid `infinitykit`: Infinity Kit v0.3.7a (ae61838: /fly Slow Falling fade, cookie Speed II, starter extras/basic kit, weapon buffs, toolbox grid/smithing fixes) + Void Model Features engine + 3D armour definitions only.
DEDUPE: no threedtest:infinity_* items/recipes/tab. Kit armour itself (leather/chain/iron/copper/gold/diamond/netherite) renders 3D via built-in definitions in assets/voidmodel/voidmodel/armour/. Existing threedtest:infinity_* stacks will be removed by missing-registry prompt.
Install: infinitykit-0.4.0 jar -> mods/. REMOVE old infinitykit, 3d-test, void-model-features jars + demo pack.
MC 26.1.2 / NeoForge 26.1.2.130 / Java 25. Config infinitykit-models-client.toml [models] engine/demo.
Pack format PACK-FORMAT.md, engine ENGINE-README.md. Recipe viewers JEI+REI info, EMI data, NEI standard; install one, none required.
SOURCE NOTE: GitHub pull hit HTTP 429 after 12/41 files; kit classes in this jar are the exact uploaded v0.3.7a jar, VMF/compat/mixin-hook source in bundle. Re-pull ae61838 source sequentially after cooldown, replace kit source, move hook into InfinityKit constructor (ModelModules.initCommon/initClient), rebuild. GitHub push + Workshop update pending that re-pull (429 hard stop this run). PNG textures in jar/bundle only.
