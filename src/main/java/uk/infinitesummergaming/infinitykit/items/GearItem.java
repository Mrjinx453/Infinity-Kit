package uk.infinitesummergaming.infinitykit.items;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

public final class GearItem extends Item {
   public GearItem(Properties var1) {
      super(var1);
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, TooltipDisplay var3, Consumer<Component> var4, TooltipFlag var5) {
      var4.accept(Component.translatable("item.infinitykit.gear.tooltip"));
      var4.accept(Component.translatable("item.infinitykit.gear.leather"));
   }
}
