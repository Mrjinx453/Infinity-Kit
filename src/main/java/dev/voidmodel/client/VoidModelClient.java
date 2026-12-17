package dev.voidmodel.client;

import dev.voidmodel.VoidModelMod;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event
        .AddClientReloadListenersEvent;

/**
 * Physical-client module entry point. Was a client @Mod;
 * now called reflectively by dev.voidmodel.ModelModules
 * .initClient on the physical client only.
 */
public final class VoidModelClient {
    private VoidModelClient() {
    }

    public static void initClient(IEventBus modEventBus) {
        modEventBus.addListener(
                (net.neoforged.neoforge.client.event
                        .EntityRenderersEvent.AddLayers e) ->
                        VmfRenderLayer.addLayers(e));
        modEventBus.addListener(
                VoidModelClient::addReloadListeners);
    }

    private static void addReloadListeners(
            AddClientReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(
                        VoidModelMod.MODID, "armour_defs"),
                DefRegistry.INSTANCE);
    }
}
