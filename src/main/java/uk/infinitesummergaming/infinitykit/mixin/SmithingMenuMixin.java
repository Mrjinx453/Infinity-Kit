package uk.infinitesummergaming.infinitykit.mixin;
import uk.infinitesummergaming.infinitykit.items.KitSmithingRecipe;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.infinitesummergaming.infinitykit.InfinityKit;
import uk.infinitesummergaming.infinitykit.KitSmithingRecipe;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
   @Unique
   private ItemStack infinitykit$toolbox = ItemStack.EMPTY;

   @Inject(method = "onTake", at = @At("HEAD"))
   private void infinitykit$onTakeHead(Player var1, ItemStack var2, CallbackInfo var3) {
      this.infinitykit$toolbox = ItemStack.EMPTY;
      if (var1 instanceof ServerPlayer) {
         AbstractContainerMenu var4 = (AbstractContainerMenu)this;
         if (var4.getSlot(3).container instanceof ResultContainer var5) {
            RecipeHolder var10 = var5.getRecipeUsed();
            if (var10 != null && var10.value() instanceof KitSmithingRecipe) {
               ItemStack var7 = var4.getSlot(0).getItem();
               if (var7.is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
                  this.infinitykit$toolbox = var7.copy();
                  this.infinitykit$toolbox.setCount(1);
               }

               ItemStack var8 = var4.getSlot(2).getItem();
               int var9 = InfinityKit.upgradeCostPublic() - 1;
               if (var9 > 0 && !var8.isEmpty()) {
                  var8.shrink(var9);
               }
            }
         }
      }
   }

   @Inject(method = "onTake", at = @At("TAIL"))
   private void infinitykit$onTakeTail(Player var1, ItemStack var2, CallbackInfo var3) {
      if (!this.infinitykit$toolbox.isEmpty()) {
         AbstractContainerMenu var4 = (AbstractContainerMenu)this;
         if (var4.getSlot(0).getItem().isEmpty()) {
            var4.getSlot(0).set(this.infinitykit$toolbox.copy());
         }

         this.infinitykit$toolbox = ItemStack.EMPTY;
      }
   }
}
