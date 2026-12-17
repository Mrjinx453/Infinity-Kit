package uk.infinitesummergaming.infinitykit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

/** Smithing upgrade take (server only). Vanilla shrinks template,
 * base and addition by 1 each.
 *
 * 0.3.7 fix (Dennis: smithing consumed the toolbox): the old HEAD
 * grow(1) + slot.set() never worked — SimpleContainer.setItem
 * limitSize()s the stack to its max stack size (toolbox = 1), so
 * the grow was undone before vanilla shrank it to 0. Now: HEAD
 * remembers the toolbox copy and consumes the extra addition
 * (cost-1); TAIL, after vanilla has shrunk everything, puts the
 * toolbox copy back in the template slot. Net: toolbox kept,
 * exactly cost materials consumed. Shift-click calls onTake per
 * craft, so this stays correct per take.
 *
 * No @Shadow fields: inputSlots/resultSlots live on the parent
 * ItemCombinerMenu, not SmithingMenu. Menu slots: 0 template,
 * 1 base, 2 addition, 3 result. */
@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Unique
    private ItemStack infinitykit$toolbox = ItemStack.EMPTY;

    @Inject(method = "onTake", at = @At("HEAD"))
    private void infinitykit$onTakeHead(Player player, ItemStack carried, CallbackInfo ci) {
        infinitykit$toolbox = ItemStack.EMPTY;
        if (!(player instanceof ServerPlayer)) return;
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (!(menu.getSlot(SmithingMenu.RESULT_SLOT).container instanceof ResultContainer result)) return;
        var used = result.getRecipeUsed();
        if (used == null || !(used.value() instanceof KitSmithingRecipe)) return;
        ItemStack template = menu.getSlot(SmithingMenu.TEMPLATE_SLOT).getItem();
        if (template.is(InfinityKit.REPAIR_TOOLBOX.get())) {
            infinitykit$toolbox = template.copy();
            infinitykit$toolbox.setCount(1);
        }
        ItemStack addition = menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).getItem();
        int extra = InfinityKit.upgradeCostPublic() - 1;
        if (extra > 0 && !addition.isEmpty()) {
            addition.shrink(extra); // mutate in place, no slot.set limitSize trap
        }
    }

    @Inject(method = "onTake", at = @At("TAIL"))
    private void infinitykit$onTakeTail(Player player, ItemStack carried, CallbackInfo ci) {
        if (infinitykit$toolbox.isEmpty()) return;
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (menu.getSlot(SmithingMenu.TEMPLATE_SLOT).getItem().isEmpty()) {
            menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(infinitykit$toolbox.copy());
        }
        infinitykit$toolbox = ItemStack.EMPTY;
    }
}
