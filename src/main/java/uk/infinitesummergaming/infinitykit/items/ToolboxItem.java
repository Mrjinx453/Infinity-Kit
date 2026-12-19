package uk.infinitesummergaming.infinitykit.items;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

public final class ToolboxItem extends Item {
   public ToolboxItem(Properties var1) {
      super(var1);
   }

   @Deprecated
   public void appendHoverText(ItemStack var1, TooltipContext var2, TooltipDisplay var3, Consumer<Component> var4, TooltipFlag var5) {
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.use").withStyle(ChatFormatting.GOLD));
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.repair").withStyle(ChatFormatting.GRAY));
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.upgrade").withStyle(ChatFormatting.GRAY));
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.shield").withStyle(ChatFormatting.GRAY));
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.smithing").withStyle(ChatFormatting.GRAY));
      var4.accept(Component.translatable("item.infinitykit.repair_toolbox.gold").withStyle(ChatFormatting.GRAY));
   }
}
