package uk.infinitesummergaming.infinitykit.items;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class KitRepairRecipe extends CustomRecipe {
   public static final KitRepairRecipe INSTANCE = new KitRepairRecipe();
   public static final MapCodec<KitRepairRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
   public static final StreamCodec<RegistryFriendlyByteBuf, KitRepairRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
   public static final RecipeSerializer<KitRepairRecipe> SERIALIZER = new RecipeSerializer(MAP_CODEC, STREAM_CODEC);

   private static KitRepairRecipe.Match match(CraftingInput var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (var0.getItem(var2).is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
            if (var0.getItem(var2).getCount() != 1) {
               return null;
            }

            var1++;
         }
      }

      if (var1 > 1) {
         return null;
      }

      boolean var8 = var1 == 1;
      int var3 = -1;
      ItemStack var4 = null;

      for (int var5 = 0; var5 < var0.size(); var5++) {
         ItemStack var6 = var0.getItem(var5);
         if (!var6.isEmpty() && !var6.is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
            boolean var7 = var6.isDamageableItem() && var6.getDamageValue() > 0 && KitTiers.hasRepairMaterial(var6) && (var8 || InfinityKit.isSoulbound(var6));
            if (var7) {
               if (var4 != null) {
                  return null;
               }

               var4 = var6;
               var3 = var5;
            }
         }
      }

      if (var4 == null) {
         return null;
      }

      int var9 = 0;

      for (int var10 = 0; var10 < var0.size(); var10++) {
         ItemStack var12 = var0.getItem(var10);
         if (!var12.isEmpty() && var10 != var3 && !var12.is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
            if (!KitTiers.isRepairMaterial(var4, var12)) {
               return null;
            }

            var9 += var12.getCount();
         }
      }

      int var11 = KitTiers.repairCost(var4);
      if (var9 < var11) {
         return null;
      } else {
         return var11 > 1 && !var8 ? null : new KitRepairRecipe.Match(var3, var4, var11);
      }
   }

   public boolean matches(CraftingInput var1, Level var2) {
      return InfinityKit.craftingGridRepairs() && match(var1) != null;
   }

   public ItemStack assemble(CraftingInput var1) {
      KitRepairRecipe.Match var2 = match(var1);
      if (var2 == null) {
         return ItemStack.EMPTY;
      }

      ItemStack var3 = var2.kit().copy();
      var3.setCount(1);
      KitTiers.stampDurability(var3);
      var3.setDamageValue(0);
      InfinityKit.markSoulbound(var3);
      return var3;
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput var1) {
      NonNullList var2 = NonNullList.withSize(var1.size(), ItemStack.EMPTY);

      for (int var3 = 0; var3 < var1.size(); var3++) {
         if (var1.getItem(var3).is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
            ItemStack var4 = var1.getItem(var3).copy();
            var4.setCount(1);
            var2.set(var3, var4);
         }
      }

      return var2;
   }

   public RecipeSerializer<KitRepairRecipe> getSerializer() {
      return SERIALIZER;
   }

   private record Match(int kitSlot, ItemStack kit, int cost) {
   }
}
