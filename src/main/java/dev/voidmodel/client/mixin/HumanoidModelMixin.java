package dev.voidmodel.client.mixin;

import dev.voidmodel.client.VmfRenderLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state
        .HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback
        .CallbackInfo;

/**
 * After vanilla pose setup, hide flat armour + covered
 * skin for VMF-claimed pieces (restore exact vanilla
 * otherwise). Covers players and humanoid mobs.
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/"
            + "renderer/entity/state/"
            + "HumanoidRenderState;)V",
            at = @At("RETURN"))
    private void voidmodel$visibilityAfterVanilla(
            HumanoidRenderState state, CallbackInfo ci) {
        VmfRenderLayer.applyVanillaVisibility(
                (HumanoidModel<?>) (Object) this, state);
    }
}
