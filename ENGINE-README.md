# Void Model Features (VMF) + Void Texture Features (VTF)

One standalone engine mod: resource packs give armour **true 3D worn
models** (boxes rigged to body parts), **emissive layers**, **seed-stable
texture variants** and **per-box animation** (bob/sway/spin).

- Minecraft **26.1.2 / NeoForge**, client-side rendering (install on
  clients; servers don't need it, but harmless there).
- **Standalone**: demo pack turns gold armour into the burgundy Infinity
  set in 3D. No other mod required.
- **Works with 3D Test**: install both jars. Pack-claimed pieces render
  once, via VMF; 3D Test keeps first-person gauntlets. Mixed sets fine.
- Own pack format — see **PACK-FORMAT.md**. Research lessons/licences:
  **RESEARCH.md**. Original code and art; no EMF/ETF/GeckoLib code,
  assets or format files copied.
- Steve + Alex + mannequins + humanoid mobs (zombie/skeleton/piglin…).
- F3+T reloads pack definitions. Broken JSON logs + skips, never crashes.

Install order: VMF jar (+ 3D Test jar if wanted) in `mods/`, demo pack
zip in `resourcepacks/`, enable pack, wear gold armour.

Honest v0.1 limits: armour only (not whole entities), claims existing
items (no brand-new data items yet), trims hidden under 3D pieces,
keyframe/state animation later. Full parity table in PACK-FORMAT.md.

Bug IDs: VMF-001… in `Void-Model-Features-Bug-Log.md`.
