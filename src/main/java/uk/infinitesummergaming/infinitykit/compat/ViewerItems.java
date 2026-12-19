package uk.infinitesummergaming.infinitykit.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ViewerItems {
   private ViewerItems() {
   }

   public static Item item(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         Identifier var1 = Identifier.tryParse(var0);
         return var1 != null && BuiltInRegistries.ITEM.containsKey(var1) ? (Item)BuiltInRegistries.ITEM.getValue(var1) : null;
      } else {
         return null;
      }
   }

   public static ItemStack stack(String var0, int var1) {
      Item var2 = item(var0);
      return var2 != null && var1 > 0 ? new ItemStack(var2, var1) : ItemStack.EMPTY;
   }
}
