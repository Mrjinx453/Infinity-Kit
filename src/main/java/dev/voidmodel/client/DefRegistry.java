package dev.voidmodel.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.voidmodel.ModelModulesConfig;
import dev.voidmodel.VoidModelMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Loads VMF armour definitions from every enabled resource
 * pack on each resource reload (F3+T works). Files live at
 * assets/&lt;namespace&gt;/voidmodel/armour/*.json; when two
 * packs define the same file, the higher-priority pack
 * wins (ResourceManager already resolves that). Broken
 * definitions are logged and skipped, never crash.
 */
public final class DefRegistry
        implements PreparableReloadListener {
    private DefRegistry() {
    }

    public static final DefRegistry INSTANCE = new DefRegistry();
    private static final Gson GSON = new Gson();
    private static final int MAX_BOXES = 1024;

    /** item id -> claims, highest priority first (CIT-style
     *  name-matched definitions outrank plain ones). */
    private static volatile Map<String, List<Claim>> claims =
            Map.of();
    private static volatile int definitionCount;
    private static volatile List<ItemDef> itemDefs = List.of();

    /** Best CIT-style held-item definition for a stack. */
    public static ItemDef itemDefFor(String itemId,
                                     String hoverName) {
        ItemDef fallback = null;
        for (ItemDef def : itemDefs) {
            if (!def.item().equals(itemId)) continue;
            if (def.nameContains() == null) {
                fallback = def;
            } else if (hoverName != null
                    && hoverName.toLowerCase().contains(
                            def.nameContains().toLowerCase())) {
                return def;
            }
        }
        return fallback;
    }

    public record Claim(ArmourDef def, String slot) {
    }

    public static Claim claimFor(String itemId) {
        return claimFor(itemId, null, null);
    }

    /** Best claim for an item + slot + custom name. A
     *  definition with name_contains only matches stacks
     *  whose hover name contains it (case-insensitive),
     *  CIT-style; plain definitions match any stack. */
    public static Claim claimFor(String itemId, String slot,
                                 String hoverName) {
        if (itemId == null) return null;
        for (Claim claim : claims.getOrDefault(itemId,
                List.of())) {
            if (slot != null
                    && !claim.slot().equals(slot)) {
                continue;
            }
            String needle = claim.def().nameContains();
            if (needle != null && (hoverName == null
                    || !hoverName.toLowerCase().contains(
                            needle.toLowerCase()))) {
                continue;
            }
            return claim;
        }
        return null;
    }

    public static Set<String> claimedItems() {
        return claims.keySet();
    }

    public static int definitionCount() {
        return definitionCount;
    }

    @Override
    public CompletableFuture<Void> reload(
            SharedState sharedState, Executor backgroundExecutor,
            PreparationBarrier barrier, Executor gameExecutor) {
        return CompletableFuture.supplyAsync(
                        () -> load(sharedState.resourceManager()),
                        backgroundExecutor)
                .thenCompose(barrier::wait)
                .thenAcceptAsync(loaded -> {
                    claims = loaded.claims();
                    itemDefs = loaded.items();
                    definitionCount = loaded.count();
                    VoidModelMod.LOGGER.info(
                            "VMF: {} armour definition(s), "
                                    + "{} claimed item(s)",
                            definitionCount, claims.size());
                }, gameExecutor);
    }

    /**
     * Built-in demo definitions shipped in the Infinity Kit
     * jar carry {@code "infinitykit_demo": true}; pack
     * definitions (including a pack overriding a demo file
     * without the marker) are never demo-gated.
     */
    private static boolean isDemo(JsonObject json) {
        return json != null && json.has("infinitykit_demo")
                && json.get("infinitykit_demo").getAsBoolean();
    }

    private record Loaded(Map<String, List<Claim>> claims,
                          int count, List<ItemDef> items) {
    }

    private static Loaded load(ResourceManager manager) {
        if (!ModelModulesConfig.engineEnabled()) {
            // Engine off: no claims at all, so 3D Test's
            // handshake and both visibility passes fall back
            // to vanilla / code geometry cleanly.
            return new Loaded(Map.of(), 0, List.of());
        }
        Map<String, List<Claim>> map = new HashMap<>();
        int count = 0;
        Map<Identifier, Resource> files = manager.listResources(
                "voidmodel/armour",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<Identifier, Resource> entry
                : files.entrySet()) {
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonObject json = GSON.fromJson(reader,
                        JsonObject.class);
                if (isDemo(json)
                        && !ModelModulesConfig.demoEnabled()) {
                    continue;
                }
                ArmourDef def = parse(entry.getKey(), json);
                if (def == null) continue;
                count++;
                for (String slot : ArmourDef.SLOTS) {
                    String item = def.items().get(slot);
                    if (item != null) {
                        map.computeIfAbsent(item,
                                k -> new ArrayList<>())
                                .add(new Claim(def, slot));
                    }
                }
            } catch (Exception e) {
                VoidModelMod.LOGGER.warn(
                        "VMF: skipping broken definition {}: {}",
                        entry.getKey(), e.toString());
            }
        }
        map.values().forEach(list -> list.sort(
                (a, b) -> Integer.compare(
                        b.def().priority(),
                        a.def().priority())));
        return new Loaded(Map.copyOf(map), count,
                loadItems(manager));
    }

    private static List<ItemDef> loadItems(
            ResourceManager manager) {
        List<ItemDef> out = new ArrayList<>();
        Map<Identifier, Resource> files = manager.listResources(
                "voidmodel/item",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<Identifier, Resource> entry
                : files.entrySet()) {
            try (Reader reader = entry.getValue()
                    .openAsReader()) {
                JsonObject json = GSON.fromJson(reader,
                        JsonObject.class);
                if (json == null || !json.has("item")) {
                    continue;
                }
                if (isDemo(json)
                        && !ModelModulesConfig.demoEnabled()) {
                    continue;
                }
                String nameContains = null;
                if (json.has("match")) {
                    JsonObject match = json.getAsJsonObject(
                            "match");
                    if (match.has("name_contains")) {
                        nameContains = match.get(
                                "name_contains").getAsString();
                    }
                }
                List<ArmourDef.BoxDef> boxes = new ArrayList<>();
                if (json.has("boxes")) {
                    for (JsonElement el : json
                            .getAsJsonArray("boxes")) {
                        if (boxes.size() >= MAX_BOXES) break;
                        ArmourDef.BoxDef box = parseBox(
                                el.getAsJsonObject(), true);
                        if (box != null) boxes.add(box);
                    }
                }
                if (!boxes.isEmpty()) {
                    out.add(new ItemDef(entry.getKey(),
                            json.get("item").getAsString(),
                            nameContains,
                            textureId(json, "texture",
                                    "voidmodel:textures/"
                                            + "panel.png"),
                            textureId(json, "emissive_texture",
                                    "voidmodel:textures/"
                                            + "panel_emissive.png"),
                            List.copyOf(boxes)));
                }
            } catch (Exception e) {
                VoidModelMod.LOGGER.warn(
                        "VMF: skipping broken item def {}: {}",
                        entry.getKey(), e.toString());
            }
        }
        return List.copyOf(out);
    }

    static ArmourDef parse(Identifier id, JsonObject json) {
        if (json == null) return null;
        int format = json.has("format")
                ? json.get("format").getAsInt() : 1;
        if (format != 1) {
            VoidModelMod.LOGGER.warn(
                    "VMF: {} uses format {}, this build reads 1",
                    id, format);
            return null;
        }
        Map<String, String> items = new HashMap<>();
        if (json.has("items")) {
            JsonObject obj = json.getAsJsonObject("items");
            for (String slot : ArmourDef.SLOTS) {
                if (obj.has(slot)) {
                    items.put(slot,
                            obj.get(slot).getAsString());
                }
            }
        }
        if (items.isEmpty()) {
            VoidModelMod.LOGGER.warn(
                    "VMF: {} claims no items, skipped", id);
            return null;
        }
        Identifier texture = textureId(json, "texture",
                "voidmodel:textures/panel.png");
        Identifier emissive = textureId(json,
                "emissive_texture",
                "voidmodel:textures/panel_emissive.png");
        List<Identifier> variants = new ArrayList<>();
        if (json.has("texture_variants")) {
            for (JsonElement el : json
                    .getAsJsonArray("texture_variants")) {
                Identifier v = Identifier.tryParse(
                        el.getAsString());
                if (v != null) variants.add(v);
            }
        }
        List<ArmourDef.BoxDef> boxes = new ArrayList<>();
        if (json.has("boxes")) {
            JsonArray array = json.getAsJsonArray("boxes");
            for (JsonElement el : array) {
                if (boxes.size() >= MAX_BOXES) break;
                ArmourDef.BoxDef box = parseBox(
                        el.getAsJsonObject());
                if (box != null) boxes.add(box);
            }
        }
        if (boxes.isEmpty()) {
            VoidModelMod.LOGGER.warn(
                    "VMF: {} has no valid boxes, skipped", id);
            return null;
        }
        int priority = json.has("priority")
                ? json.get("priority").getAsInt() : 0;
        String nameContains = null;
        if (json.has("match")) {
            JsonObject match = json.getAsJsonObject("match");
            if (match.has("name_contains")) {
                nameContains = match.get("name_contains")
                        .getAsString();
                priority += 100;
            }
        }
        List<Identifier> frames = new ArrayList<>();
        if (json.has("texture_frames")) {
            for (JsonElement el : json
                    .getAsJsonArray("texture_frames")) {
                Identifier f = Identifier.tryParse(
                        el.getAsString());
                if (f != null) frames.add(f);
            }
        }
        int frameTime = json.has("frame_time_ticks")
                ? Math.max(1, json.get("frame_time_ticks")
                        .getAsInt()) : 10;
        int blinkPeriod = 0;
        double blinkDuty = 0.5;
        if (json.has("emissive_blink")) {
            JsonObject blink = json.getAsJsonObject(
                    "emissive_blink");
            blinkPeriod = blink.has("period_ticks")
                    ? Math.max(2, blink.get("period_ticks")
                            .getAsInt()) : 40;
            blinkDuty = blink.has("duty")
                    ? Math.max(0.05, Math.min(0.95,
                            blink.get("duty").getAsDouble()))
                    : 0.5;
        }
        return new ArmourDef(id, Map.copyOf(items), texture,
                emissive, List.copyOf(variants),
                List.copyOf(boxes), priority, nameContains,
                List.copyOf(frames), frameTime, blinkPeriod,
                blinkDuty);
    }

    private static Identifier textureId(JsonObject json,
                                        String key,
                                        String fallback) {
        if (json.has(key)) {
            Identifier parsed = Identifier.tryParse(
                    json.get(key).getAsString());
            if (parsed != null) return parsed;
        }
        return Identifier.parse(fallback);
    }

    private static ArmourDef.BoxDef parseBox(JsonObject obj) {
        return parseBox(obj, false);
    }

    private static ArmourDef.BoxDef parseBox(JsonObject obj,
                                             boolean item) {
        try {
            String slot = item ? "chestplate"
                    : obj.get("slot").getAsString();
            boolean connected = slot.contains("+")
                    && java.util.Arrays.stream(slot.split(
                            "\\+")).allMatch(
                            ArmourDef.SLOTS::contains);
            if (!ArmourDef.SLOTS.contains(slot)
                    && !connected) return null;
            ArmourDef.Part part = item
                    ? ArmourDef.Part.BODY
                    : ArmourDef.Part.parse(
                            obj.get("part").getAsString());
            if (part == null) return null;
            float[] from = vec3(obj, "from");
            float[] to = vec3(obj, "to");
            if (from == null || to == null) return null;
            int colour = 0xFFFFFFFF;
            if (obj.has("color")) {
                String hex = obj.get("color").getAsString()
                        .replace("#", "");
                colour = 0xFF000000
                        | (int) Long.parseLong(hex, 16);
            }
            boolean emissive = obj.has("emissive")
                    && obj.get("emissive").getAsBoolean();
            float[] rot = obj.has("rotation")
                    ? vec3(obj, "rotation")
                    : new float[]{0, 0, 0};
            float[] uv = new float[]{0, 0, 1, 1};
            if (obj.has("uv")) {
                JsonArray a = obj.getAsJsonArray("uv");
                if (a.size() == 4) {
                    for (int i = 0; i < 4; i++) {
                        uv[i] = clamp01(
                                a.get(i).getAsFloat());
                    }
                }
            }
            ArmourDef.Anim anim = null;
            if (obj.has("animation")) {
                JsonObject a = obj.getAsJsonObject(
                        "animation");
                String type = a.has("type")
                        ? a.get("type").getAsString() : "bob";
                if (type.equals("bob")
                        || type.equals("sway")
                        || type.equals("spin")) {
                    anim = new ArmourDef.Anim(type,
                            a.has("axis")
                                    ? a.get("axis")
                                            .getAsString()
                                    : "y",
                            a.has("speed")
                                    ? a.get("speed")
                                            .getAsFloat()
                                    : 1f,
                            a.has("amplitude")
                                    ? a.get("amplitude")
                                            .getAsFloat()
                                    : 0.5f,
                            a.has("phase")
                                    ? a.get("phase")
                                            .getAsFloat()
                                    : 0f);
                }
            }
            return new ArmourDef.BoxDef(slot, part,
                    Math.min(from[0], to[0]),
                    Math.min(from[1], to[1]),
                    Math.min(from[2], to[2]),
                    Math.max(from[0], to[0]),
                    Math.max(from[1], to[1]),
                    Math.max(from[2], to[2]),
                    colour, emissive,
                    rot[0], rot[1], rot[2], uv, anim);
        } catch (Exception e) {
            return null;
        }
    }

    private static float[] vec3(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        JsonArray a = obj.getAsJsonArray(key);
        if (a.size() != 3) return null;
        float[] out = new float[3];
        for (int i = 0; i < 3; i++) {
            out[i] = a.get(i).getAsFloat();
            if (!Float.isFinite(out[i])
                    || Math.abs(out[i]) > 64f) {
                return null;
            }
        }
        return out;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    /**
     * VTF-lite variant pick: same entity seed always picks
     * the same texture variant (stable across frames and
     * relogs for players, whose seed is their entity id).
     */
    /** Animated frames (Animatica-style): cycles texture
     *  frames by entity age; falls back to variant pick. */
    public static Identifier frameTexture(ArmourDef def,
                                          long seed,
                                          float ageInTicks) {
        if (!def.textureFrames().isEmpty()) {
            int index = (int) Math.floorMod(
                    (long) (ageInTicks
                            / def.frameTimeTicks()),
                    def.textureFrames().size());
            return def.textureFrames().get(index);
        }
        return variantTexture(def, seed);
    }

    /** Blinking emissive (ETF-style): on for duty fraction
     *  of each period, deterministic from entity age. */
    public static boolean emissiveOn(ArmourDef def,
                                     float ageInTicks) {
        if (def.blinkPeriodTicks() <= 0) return true;
        double phase = (ageInTicks
                % def.blinkPeriodTicks())
                / def.blinkPeriodTicks();
        return phase < def.blinkDuty();
    }

    public static Identifier variantTexture(ArmourDef def,
                                            long seed) {
        if (def.textureVariants().isEmpty()) {
            return def.texture();
        }
        long mixed = seed * 0x9E3779B97F4A7C15L;
        mixed ^= mixed >>> 33;
        int index = (int) Math.floorMod(mixed,
                def.textureVariants().size());
        return def.textureVariants().get(index);
    }
}
