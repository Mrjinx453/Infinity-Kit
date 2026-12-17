package dev.voidmodel;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;

/**
 * Void Model Features (VMF) + Void Texture Features (VTF):
 * one standalone, original engine that lets resource packs
 * give armour true 3D worn models (boxes rigged to body
 * parts), emissive layers and seed-stable texture variants.
 * Own pack format, own code; technique inspired by the idea
 * of model/texture feature packs, nothing copied.
 * Minecraft 26.1.2 / NeoForge. Works alone, and alongside
 * the 3D Test mod (claimed pieces render once, via VMF).
 *
 * <p>Since Infinity Kit v0.4.0 this is an internal module of
 * the {@code infinitykit} mod, not its own @Mod. MODID stays
 * {@code "voidmodel"}: it is the asset/pack namespace
 * (assets/voidmodel/...), not a registered mod id. Entry
 * point is {@link ModelModules}.</p>
 */
public final class VoidModelMod {
    public static final String MODID = "voidmodel";
    public static final Logger LOGGER = LogUtils.getLogger();

    private VoidModelMod() {
    }

    /** Common module init (was the @Mod constructor). */
    public static void initCommon(IEventBus modEventBus) {
        LOGGER.info("Void Model Features v0.2.1 module loading"
                + " inside Infinity Kit: pack-driven 3D armour"
                + " + emissive/variants");
    }
}
