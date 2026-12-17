package uk.infinitesummergaming.infinitykit.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

import uk.infinitesummergaming.infinitykit.InfinityKit;

/** Crafting-grid toolbox restore (0.3.7a, Dennis: diamond ->
 * netherite upgrade consumed the toolbox, starter and normal gear).
 *
 * Root cause: ResultSlot.onTake fires ItemCraftedEvent first, and
 * our handler shrinks the extra material (cost-1) there. Then
 * vanilla re-queries the recipe for the remaining items. With
 * exactly enough material in the grid (e.g. 2 netherite ingots,
 * cost 2) the shrink leaves 1, the upgrade recipe no longer
 * matches, and vanilla falls back to returning the input stacks
 * themselves as remainders. It then removes 1 from every slot,
 * shrinking the toolbox stack 1 -> 0, and the "remainder" is that
 * same now-empty stack. Toolbox gone. With spare material the
 * recipe still matched and the remainder copy kept it, which is
 * why only some upgrades ate it.
 *
 * Fix, same shape as the smithing fix: HEAD remembers the toolbox
 * slot and a copy; TAIL puts the copy back if the slot is empty.
 * If the remainder already kept the toolbox, the slot is not
 * empty and nothing happens, so no dupe. Shift-click calls onTake
 * per craft, so this stays correct per take. No recipe consumes
 * the toolbox as an ingredient, so restoring it is always right.
 *
 * craftSlots is ResultSlot's own field (verified by javap on the
 * patched 26.1.2 jar), unlike the SmithingMenu shadow trap. */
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
    private void infinitykit$onTakeHead(Player player, ItemStack carried, CallbackInfo ci) {
        infinitykit$toolboxSlot = -1;
        infinitykit$toolbox = ItemStack.EMPTY;
        if (!(player instanceof ServerPlayer)) return;
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack s = craftSlots.getItem(i);
            if (s.is(InfinityKit.REPAIR_TOOLBOX.get()) && s.getCount() == 1) {
                infinitykit$toolboxSlot = i;
                infinitykit$toolbox = s.copy();
                infinitykit$toolbox.setCount(1);
                break;
            }
        }
    }

    @Inject(method = "onTake", at = @At("TAIL"))
    private void infinitykit$onTakeTail(Player player, ItemStack carried, CallbackInfo ci) {
        if (infinitykit$toolboxSlot >= 0 && !infinitykit$toolbox.isEmpty()
                && craftSlots.getItem(infinitykit$toolboxSlot).isEmpty()) {
            craftSlots.setItem(infinitykit$toolboxSlot, infinitykit$toolbox.copy());
        }
        infinitykit$toolboxSlot = -1;
        infinitykit$toolbox = ItemStack.EMPTY;
    }
}
