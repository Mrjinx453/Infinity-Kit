package uk.infinitesummergaming.infinitykit.items;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Tier hoe: vanilla HoeItem tilling, Infinity Kit tooltip. Added 0.5.6. */
public final class InfinityHoeItem extends HoeItem {
   public InfinityHoeItem(ToolMaterial material, float attackDamage, float attackSpeed, Item.Properties properties) {
      super(material, attackDamage, attackSpeed, properties);
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
         Consumer<Component> tooltip, TooltipFlag flag) {
      tooltip.accept(Component.translatable("item.infinitykit.gear.tooltip"));
      tooltip.accept(Component.translatable("item.infinitykit.gear.leather"));
   }
}
