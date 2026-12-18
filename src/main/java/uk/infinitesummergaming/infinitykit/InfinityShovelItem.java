package uk.infinitesummergaming.infinitykit;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

/** Infinity Kit shovel: vanilla shovel behaviour (path flattening) plus kit tooltips. */
public final class InfinityShovelItem extends ShovelItem {
   public InfinityShovelItem(ToolMaterial material, float attackDamageBaseline, float attackSpeedBaseline, Properties properties) {
      super(material, attackDamageBaseline, attackSpeedBaseline, properties);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      tooltip.accept(Component.translatable("item.infinitykit.gear.tooltip"));
      tooltip.accept(Component.translatable("item.infinitykit.gear.leather"));
   }
}
