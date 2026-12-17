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

/** Grid repair: damaged kit item + matching material.
 * 1 material at half durability or better, 2 when near-broken.
 * Toolbox optional in grid and returned; without toolbox only the
 * 1-material repair works and the item must be soulbound kit gear
 * (simple grid repair, as before). With the toolbox in the grid,
 * spawned/non-soulbound gear with a known repair material also
 * repairs (0.3.2: spawned items were rejected in 0.3.1) and comes
 * out soulbound. Material stacks bigger than the cost are accepted
 * and the leftovers are returned (0.3.2: exact-count check meant a
 * stack of ingots never matched). */
public final class KitRepairRecipe extends CustomRecipe {
    public static final KitRepairRecipe INSTANCE = new KitRepairRecipe();
    public static final MapCodec<KitRepairRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KitRepairRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<KitRepairRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private record Match(int kitSlot, ItemStack kit, int cost) {}

    private static Match match(CraftingInput in) {
        int toolboxCount = 0;
        for (int i = 0; i < in.size(); i++) {
            if (in.getItem(i).is(InfinityKit.REPAIR_TOOLBOX.get())) { if (in.getItem(i).getCount() != 1) return null; toolboxCount++; }
        }
        if (toolboxCount > 1) return null;
        boolean toolbox = toolboxCount == 1;

        int kitSlot = -1;
        ItemStack kit = null;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || s.is(InfinityKit.REPAIR_TOOLBOX.get())) continue;
            boolean candidate = s.isDamageableItem() && s.getDamageValue() > 0
                    && KitTiers.hasRepairMaterial(s)
                    && (toolbox || InfinityKit.isSoulbound(s));
            if (candidate) {
                if (kit != null) return null;
                kit = s;
                kitSlot = i;
            }
        }
        if (kit == null) return null;

        int materials = 0;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || i == kitSlot || s.is(InfinityKit.REPAIR_TOOLBOX.get())) continue;
            if (!KitTiers.isRepairMaterial(kit, s)) return null;
            materials += s.getCount();
        }
        int cost = KitTiers.repairCost(kit);
        if (materials < cost) return null;
        if (cost > 1 && !toolbox) return null;
        return new Match(kitSlot, kit, cost);
    }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        return InfinityKit.craftingGridRepairs() && match(in) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput in) {
        Match m = match(in);
        if (m == null) return ItemStack.EMPTY;
        ItemStack out = m.kit().copy();
        out.setCount(1);
        KitTiers.stampDurability(out);
        out.setDamageValue(0);
        InfinityKit.markSoulbound(out);
        return out;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput in) {
        // 0.3.3 dupe fix: vanilla ResultSlot shrinks every slot by 1,
        // then merges a same-item remainder back into that slot.
        // Returning leftovers (8 diamonds, cost 2 -> remainder 6)
        // made 7+6=13. So material remainder is EMPTY here; the
        // extra cost-1 is consumed in ItemCraftedEvent (InfinityKit),
        // vanilla takes its 1, leftovers simply stay in the slot.
        // Toolbox: return a COPY as remainder (0.3.5a). Vanilla
        // shrinks the slot 1->0 then sets the remainder, net kept.
        // Copy is essential: returning the input stack itself lets
        // the shrink mutate the remainder to empty (0.3.3a loss).
        // Grow trick removed: event can fire without a matching
        // shrink (shift-click), duping the toolbox to a stack of 2.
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
    public RecipeSerializer<KitRepairRecipe> getSerializer() {
        return SERIALIZER;
    }
}
