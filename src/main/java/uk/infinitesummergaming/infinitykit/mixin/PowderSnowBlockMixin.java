package uk.infinitesummergaming.infinitykit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;

import uk.infinitesummergaming.infinitykit.InfinityKit;

/** Powdered-snow walking (0.3.4): vanilla only leather boots walk
 * on powdered snow (NeoForge IItemExtension default). Kit boots
 * are vanilla items, so hook the block check instead: chainmail
 * or better soulbound kit boots count as snow boots. */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
    private static void infinitykit$snowBoots(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof LivingEntity living
                && InfinityKit.snowBoots(living.getItemBySlot(EquipmentSlot.FEET))) {
            cir.setReturnValue(true);
        }
    }
}
