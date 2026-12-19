package uk.infinitesummergaming.infinitykit.mixin;

import dev.voidmodel.ModelModules;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.infinitesummergaming.infinitykit.InfinityKit;

@Mixin(InfinityKit.class)
public abstract class InfinityKitModelHookMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void infinitykit$modelModules(IEventBus var1, ModContainer var2, CallbackInfo var3) {
      ModelModules.initCommon(var1, var2);
      ModelModules.initClient(var1);
   }
}
