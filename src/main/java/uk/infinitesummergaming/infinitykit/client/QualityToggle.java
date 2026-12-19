package uk.infinitesummergaming.infinitykit.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.voidmodel.ModelModulesConfig;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = "infinitykit", value = Dist.CLIENT)
public final class QualityToggle {
   public static final KeyMapping TOGGLE = new KeyMapping(
      "key.infinitykit.toggle_quality", Type.KEYSYM, -1, Category.register(Identifier.fromNamespaceAndPath("infinitykit", "infinitykit"))
   );
   private static final Set<String> SWORDS = Set.of(
      "minecraft:stone_sword",
      "minecraft:copper_sword",
      "minecraft:iron_sword",
      "minecraft:golden_sword",
      "minecraft:diamond_sword",
      "minecraft:netherite_sword"
   );

   private QualityToggle() {
   }

   public static void registerKeys(IEventBus var0) {
      var0.addListener(var0x -> var0x.register(TOGGLE));
      var0.addListener(var0x -> var0x.register(Identifier.fromNamespaceAndPath("infinitykit", "quality_high"), QualityHighProperty.MAP_CODEC));
   }

   @SubscribeEvent
   public static void onTick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         while (TOGGLE.consumeClick()) {
            boolean var2 = ModelModulesConfig.toggleQuality();
            var1.player.sendSystemMessage(Component.translatable(var2 ? "infinitykit.quality.high" : "infinitykit.quality.low"));
         }
      }
   }

   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent var0) {
      String var1 = BuiltInRegistries.ITEM.getKey(var0.getItemStack().getItem()).toString();
      if (SWORDS.contains(var1)) {
         var0.getToolTip()
            .add(Component.translatable(ModelModulesConfig.qualityHigh() ? "infinitykit.quality.tooltip_high" : "infinitykit.quality.tooltip_low"));
      }
   }
}
