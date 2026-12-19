package uk.infinitesummergaming.infinitykit.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.infinitesummergaming.infinitykit.InfinityKit;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
   @Shadow
   @Final
   private CraftingContainer craftSlots;
   @Unique
   private int infinitykit$toolboxSlot = -1;
   @Unique
   private ItemStack infinitykit$toolbox = ItemStack.EMPTY;

   @Inject(method = "onTake", at = @At("HEAD"))
   private void infinitykit$onTakeHead(Player var1, ItemStack var2, CallbackInfo var3) {
      this.infinitykit$toolboxSlot = -1;
      this.infinitykit$toolbox = ItemStack.EMPTY;
      if (var1 instanceof ServerPlayer) {
         for (int var4 = 0; var4 < this.craftSlots.getContainerSize(); var4++) {
            ItemStack var5 = this.craftSlots.getItem(var4);
            if (var5.is((Item)InfinityKit.REPAIR_TOOLBOX.get()) && var5.getCount() == 1) {
               this.infinitykit$toolboxSlot = var4;
               this.infinitykit$toolbox = var5.copy();
               this.infinitykit$toolbox.setCount(1);
               break;
            }
         }
      }
   }

   @Inject(method = "onTake", at = @At("TAIL"))
   private void infinitykit$onTakeTail(Player var1, ItemStack var2, CallbackInfo var3) {
      if (this.infinitykit$toolboxSlot >= 0 && !this.infinitykit$toolbox.isEmpty() && this.craftSlots.getItem(this.infinitykit$toolboxSlot).isEmpty()) {
         this.craftSlots.setItem(this.infinitykit$toolboxSlot, this.infinitykit$toolbox.copy());
      }

      this.infinitykit$toolboxSlot = -1;
      this.infinitykit$toolbox = ItemStack.EMPTY;
   }
}
