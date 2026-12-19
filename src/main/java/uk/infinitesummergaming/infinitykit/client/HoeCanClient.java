package uk.infinitesummergaming.infinitykit.client;
import uk.infinitesummergaming.infinitykit.items.HoeCanPayload;
import uk.infinitesummergaming.infinitykit.items.HoeCanItem;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import uk.infinitesummergaming.infinitykit.HoeCanItem;
import uk.infinitesummergaming.infinitykit.HoeCanPayload;

/**
 * Hoe-can area keybind (default Numpad 6, next to model quality Numpad 5).
 * Only fires while the hoe-can is in the main hand; not a radial menu,
 * so it does not clash with Apotheosis. Rebind in Controls > Infinity Kit.
 */
@EventBusSubscriber(modid = "infinitykit", value = Dist.CLIENT)
public final class HoeCanClient {
   public static final KeyMapping CYCLE_AREA = new KeyMapping(
      "key.infinitykit.hoe_can_area",
      InputConstants.Type.KEYSYM,
      InputConstants.KEY_NUMPAD6,
      KeyMapping.Category.register(Identifier.fromNamespaceAndPath("infinitykit", "infinitykit")));

   private HoeCanClient() {
   }

   @SubscribeEvent
   static void registerKeys(RegisterKeyMappingsEvent event) {
      event.register(CYCLE_AREA);
   }

   @SubscribeEvent
   static void onTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return;
      }
      while (CYCLE_AREA.consumeClick()) {
         if (minecraft.player.getMainHandItem().getItem() instanceof HoeCanItem) {
            ClientPacketDistributor.sendToServer(new HoeCanPayload());
         }
      }
   }
}
