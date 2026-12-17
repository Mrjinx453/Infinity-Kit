package dev.voidmodel;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;

import java.lang.reflect.InvocationTargetException;

/**
 * Single entry point for the Void Model Features engine merged into
 * Infinity Kit v0.4.0 as internal modules of the one
 * {@code infinitykit} mod: Void Model Features v0.2.1
 * ({@code dev.voidmodel}) plus 3D armour definitions only.
 * No duplicate armour items/recipes. The {@code voidmodel}
 * asset namespace is the pack format and stays.
 *
 * <p>Hook for the InfinityKit constructor (exactly 2 lines):
 * <pre>
 * dev.voidmodel.ModelModules.initCommon(modEventBus, modContainer);
 * dev.voidmodel.ModelModules.initClient(modEventBus);
 * </pre>
 * {@code initClient} is dist-guarded and reflective, so the
 * same two lines are safe on a dedicated server: no client
 * class is loaded there.</p>
 */
public final class ModelModules {
    /** Host mod id both modules now live under. */
    public static final String HOST_MODID = "infinitykit";

    private ModelModules() {
    }

    /** Common init, both sides: config + item registration. */
    public static void initCommon(IEventBus modEventBus,
                                  ModContainer modContainer) {
        ModelModulesConfig.register(modContainer);
        VoidModelMod.initCommon(modEventBus);
    }

    /**
     * Client init: render layers + definition reload listener.
     * No-op off the physical client. Reflective so common code
     * never references (and the server never loads) client
     * classes. @EventBusSubscriber handlers in the modules are
     * auto-discovered by FML under modid infinitykit and gate
     * themselves on ModelModulesConfig.
     */
    public static void initClient(IEventBus modEventBus) {
        if (FMLEnvironment.getDist() != Dist.CLIENT) return;
        invokeClientInit(
                "dev.voidmodel.client.VoidModelClient",
                "initClient", modEventBus);
        // 0.4.6-beta: Infinity Blade High/Low quality tick
        // (merged from Infinity Sword Test).
        invokeClientInit(
                "uk.infinitesummergaming.infinitykit.client"
                        + ".QualityToggle",
                "registerKeys", modEventBus);
    }

    private static void invokeClientInit(String className,
                                         String method,
                                         IEventBus modEventBus) {
        try {
            Class.forName(className)
                    .getMethod(method, IEventBus.class)
                    .invoke(null, modEventBus);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(
                    className + "." + method + " failed",
                    e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    className + "." + method + " missing", e);
        }
    }
}
