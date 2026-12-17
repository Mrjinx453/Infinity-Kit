package uk.infinitesummergaming.infinitykit;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Crafting-grid upgrade: kit item + 2 of next material, toolbox
 * optional and returned. Without the toolbox the item must be
 * soulbound kit gear; with the toolbox, spawned/non-soulbound gear
 * also upgrades (0.3.2) and comes out soulbound. Material stacks
 * bigger than the cost are accepted, leftovers returned.
 * Smithing-table upgrade dropped for now (Dennis, 17 Dec 2026):
 * crafting grid only, no smithing recipe registered, so no
 * "empty ingredients" log warning. */
public final class KitUpgradeRecipe extends CustomRecipe {
    public static final KitUpgradeRecipe INSTANCE = new KitUpgradeRecipe();
    public static final MapCodec<KitUpgradeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KitUpgradeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<KitUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    record Match(int kitSlot, ItemStack kit, KitTiers.Step step, int toolboxSlot) {}

    static Match match(CraftingInput in) {
        int toolboxSlot = -1;
        for (int i = 0; i < in.size(); i++) {
            if (in.getItem(i).is(InfinityKit.REPAIR_TOOLBOX.get())) {
                if (in.getItem(i).getCount() != 1) return null;
                if (toolboxSlot >= 0) return null;
                toolboxSlot = i;
            }
        }
        boolean toolbox = toolboxSlot >= 0;
        // 0.3.4 (Dennis): upgrade NEEDS the toolbox. Repair without
        // it stays a feature; upgrade without it was a bug.
        if (!toolbox) return null;

        int kitSlot = -1;
        ItemStack kit = null;
        KitTiers.Step step = null;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || i == toolboxSlot) continue;
            KitTiers.Step candidate = KitTiers.stepFor(s);
            if (candidate != null) {
                if (kit != null) return null;
                kit = s;
                kitSlot = i;
                step = candidate;
            }
        }
        if (kit == null || step == null) return null;

        int materials = 0;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || i == kitSlot || i == toolboxSlot) continue;
            if (!s.is(step.material())) return null;
            materials += s.getCount();
        }
        if (materials < InfinityKit.upgradeCost()) return null;
        return new Match(kitSlot, kit, step, toolboxSlot);
    }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        return InfinityKit.craftingGridRepairs() && match(in) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput in) {
        Match m = match(in);
        return m == null ? ItemStack.EMPTY : KitTiers.upgraded(m.kit(), m.step());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput in) {
        // 0.3.3 dupe fix: vanilla ResultSlot shrinks every slot by 1,
        // then merges a same-item remainder back into that slot.
        // Returning leftovers (8 diamonds, cost 2 -> remainder 6)
        // made 7+6=13. So material remainder is EMPTY here; the
        // extra cost-1 is consumed in ItemCraftedEvent (InfinityKit),
        // vanilla takes its 1, leftovers simply stay in the slot.
        // Toolbox: return a COPY as remainder (0.3.5a), see
        // KitRepairRecipe. Grow trick duped it on shift-click.
        NonNullList<ItemStack> remaining = NonNullList.withSize(in.size(), ItemStack.EMPTY);
        for (int i = 0; i < in.size(); i++) {
            if (in.getItem(i).is(InfinityKit.REPAIR_TOOLBOX.get())) {
                ItemStack copy = in.getItem(i).copy();
                copy.setCount(1);
                remaining.set(i, copy);
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<KitUpgradeRecipe> getSerializer() {
        return SERIALIZER;
    }
}
