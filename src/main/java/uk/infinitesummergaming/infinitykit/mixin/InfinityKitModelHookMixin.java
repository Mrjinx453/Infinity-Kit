package uk.infinitesummergaming.infinitykit.mixin;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.infinitesummergaming.infinitykit.InfinityKit;

/** Temporary hook until v0.3.7a source re-pull: starts VMF. */
@Mixin(InfinityKit.class)
public abstract class InfinityKitModelHookMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void infinitykit$modelModules(IEventBus modEventBus,
                                          ModContainer modContainer,
                                          CallbackInfo ci) {
        dev.voidmodel.ModelModules.initCommon(modEventBus, modContainer);
        dev.voidmodel.ModelModules.initClient(modEventBus);
    }
}
