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

public final class KitUpgradeRecipe extends CustomRecipe {
   public static final KitUpgradeRecipe INSTANCE = new KitUpgradeRecipe();
   public static final MapCodec<KitUpgradeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
   public static final StreamCodec<RegistryFriendlyByteBuf, KitUpgradeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
   public static final RecipeSerializer<KitUpgradeRecipe> SERIALIZER = new RecipeSerializer(MAP_CODEC, STREAM_CODEC);

   static KitUpgradeRecipe.Match match(CraftingInput var0) {
      int var1 = -1;

      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (var0.getItem(var2).is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
            if (var0.getItem(var2).getCount() != 1) {
               return null;
            }

            if (var1 >= 0) {
               return null;
            }

            var1 = var2;
         }
      }

      boolean var9 = var1 >= 0;
      if (!var9) {
         return null;
      }

      int var3 = -1;
      ItemStack var4 = null;
      KitTiers.Step var5 = null;

      for (int var6 = 0; var6 < var0.size(); var6++) {
         ItemStack var7 = var0.getItem(var6);
         if (!var7.isEmpty() && var6 != var1) {
            KitTiers.Step var8 = KitTiers.stepFor(var7);
            if (var8 != null) {
               if (var4 != null) {
                  return null;
               }

               var4 = var7;
               var3 = var6;
               var5 = var8;
            }
         }
      }

      if (var4 != null && var5 != null) {
         int var10 = 0;

         for (int var11 = 0; var11 < var0.size(); var11++) {
            ItemStack var12 = var0.getItem(var11);
            if (!var12.isEmpty() && var11 != var3 && var11 != var1) {
               if (!var12.is(var5.material())) {
                  return null;
               }

               var10 += var12.getCount();
            }
         }

         return var10 < InfinityKit.upgradeCost() ? null : new KitUpgradeRecipe.Match(var3, var4, var5, var1);
      } else {
         return null;
      }
   }

   public boolean matches(CraftingInput var1, Level var2) {
      return InfinityKit.craftingGridRepairs() && match(var1) != null;
   }

   public ItemStack assemble(CraftingInput var1) {
      KitUpgradeRecipe.Match var2 = match(var1);
      return var2 == null ? ItemStack.EMPTY : KitTiers.upgraded(var2.kit(), var2.step());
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

   public RecipeSerializer<KitUpgradeRecipe> getSerializer() {
      return SERIALIZER;
   }

   record Match(int kitSlot, ItemStack kit, KitTiers.Step step, int toolboxSlot) {
   }
}
