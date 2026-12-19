package uk.infinitesummergaming.infinitykit.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uk.infinitesummergaming.infinitykit.InfinityKit;

@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
   @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
   private static void infinitykit$snowBoots(Entity var0, CallbackInfoReturnable<Boolean> var1) {
      if (var0 instanceof LivingEntity var2 && InfinityKit.snowBoots(var2.getItemBySlot(EquipmentSlot.FEET))) {
         var1.setReturnValue(true);
      }
   }
}
