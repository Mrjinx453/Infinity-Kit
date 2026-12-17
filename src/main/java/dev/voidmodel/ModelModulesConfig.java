package dev.voidmodel;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-only toggles for the Void Model Features engine merged into Infinity Kit v0.4.0. Registered as a separate CLIENT config file
 * ({@code infinitykit-models-client.toml}) so the existing
 * Infinity Kit COMMON config is untouched, and never loaded
 * on a dedicated server.
 *
 * <p>Both toggles gate <em>rendering/loading of definitions</em>
 * only. With a toggle off armour renders vanilla.</p>
 *
 * <p>System properties {@code -Dinfinitykit.models.engine},
 * {@code .armour} and {@code .demo} (true/false) override
 * the file, for testing without editing config.</p>
 */
public final class ModelModulesConfig {
    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();

    /** VMF pack engine: pack armour/item definitions render. */
    public static final ModConfigSpec.BooleanValue ENGINE;
    /** Built-in demo definitions (Infinity sets + toolboxes). */
    public static final ModConfigSpec.BooleanValue DEMO;

    /** Infinity Blade model quality (0.4.6-beta, merged from
     * Infinity Sword Test). HIGH = 3D model, LOW = 2D texture.
     * Client-side only: changes your screen only, never other
     * players' screens or the server. */
    public enum Quality { HIGH, LOW }
    public static final ModConfigSpec.EnumValue<Quality> QUALITY;

    static {
        BUILDER.push("models");
        ENGINE = BUILDER
                .comment("Void Model Features engine: resource-pack"
                        + " 3D armour/item definitions render."
                        + " Off = packs' definitions are ignored"
                        + " and armour renders vanilla.")
                .define("engine", true);
        DEMO = BUILDER
                .comment("Built-in demo definitions shipped in the"
                        + " jar (Infinity sets on vanilla materials"
                        + " + named toolbox items). Off = only"
                        + " definitions from enabled resource packs"
                        + " load. Needs engine on; reload resources"
                        + " (F3+T) after changing.")
                .define("demo", true);
        BUILDER.pop();

        BUILDER.push("quality");
        QUALITY = BUILDER
                .comment("Infinity Blade sword model quality."
                        + " HIGH = 3D model. LOW = 2D texture"
                        + " blade, faster for weaker computers."
                        + " Your screen only: other players keep"
                        + " their own setting. Switches live."
                        + " Toggle in game: Controls > Infinity"
                        + " Kit > Toggle model quality."
                        + " Default LOW on first install/new"
                        + " config, so weaker computers start"
                        + " fast; an existing saved choice is"
                        + " always respected.")
                .defineEnum("quality", Quality.LOW);
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private ModelModulesConfig() {
    }

    /** Client-only registration; no-op on a dedicated server. */
    public static void register(ModContainer modContainer) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modContainer.registerConfig(ModConfig.Type.CLIENT,
                    SPEC, "infinitykit-models-client.toml");
        }
    }

    public static boolean engineEnabled() {
        return enabled("engine", ENGINE);
    }

    public static boolean demoEnabled() {
        return enabled("demo", DEMO);
    }

    public static boolean qualityHigh() {
        try {
            return QUALITY.get() == Quality.HIGH;
        } catch (RuntimeException e) {
            // Config not loaded yet: match the LOW default.
            return false;
        }
    }

    /** Flip High/Low, persist to config, return new state. */
    public static boolean toggleQuality() {
        boolean high = !qualityHigh();
        QUALITY.set(high ? Quality.HIGH : Quality.LOW);
        SPEC.save();
        return high;
    }

    private static boolean enabled(
            String key, ModConfigSpec.BooleanValue value) {
        String override = System.getProperty(
                "infinitykit.models." + key);
        if (override != null) {
            return Boolean.parseBoolean(override);
        }
        try {
            return value.get();
        } catch (RuntimeException e) {
            // Config not loaded yet (early client init) or
            // dedicated server: default on.
            return true;
        }
    }
}
