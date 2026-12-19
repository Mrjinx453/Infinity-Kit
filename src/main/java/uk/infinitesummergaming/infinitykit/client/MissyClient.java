package uk.infinitesummergaming.infinitykit.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import uk.infinitesummergaming.infinitykit.InfinityKit;

/** Client-only registration for Missy's renderer. */
@EventBusSubscriber(modid = "infinitykit", value = Dist.CLIENT)
final class MissyClient {
   private MissyClient() {
   }

   @SubscribeEvent
   static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(InfinityKit.MISSY.get(), MissyRenderer::new);
   }
}
