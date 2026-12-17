package uk.infinitesummergaming.infinitykit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

import uk.infinitesummergaming.infinitykit.InfinityKit;
import uk.infinitesummergaming.infinitykit.KitSmithingRecipe;

/** On smithing take (server only): vanilla will shrink template,
 * base and addition by 1 each. For our recipe, first consume the
 * extra addition (cost-1) and grow the toolbox template by 1, so
 * net effect is toolbox kept, exactly cost materials consumed.
 * Shift-click calls onTake per craft, so this stays correct.
 *
 * No @Shadow fields: inputSlots/resultSlots live on the parent
 * ItemCombinerMenu, not SmithingMenu, so shadowing them here
 * fails MixinApplyError. Use menu slots instead:
 * 0 template, 1 base, 2 addition, 3 result. */
@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void infinitykit$onTake(Player player, ItemStack carried, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) return;
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (!(menu.getSlot(SmithingMenu.RESULT_SLOT).container instanceof ResultContainer result)) return;
        var used = result.getRecipeUsed();
        if (used == null || !(used.value() instanceof KitSmithingRecipe)) return;
        ItemStack addition = menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).getItem();
        int extra = InfinityKit.upgradeCostPublic() - 1;
        if (extra > 0 && !addition.isEmpty()) {
            addition.shrink(extra);
            menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(addition);
        }
        ItemStack template = menu.getSlot(SmithingMenu.TEMPLATE_SLOT).getItem();
        if (template.getCount() == 1) {
            template.grow(1);
            menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(template);
        }
    }
}
